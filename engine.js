'use strict';
const PackLab=(()=>{
    // Walk the central directory only. Never extract or execute an archive entry.
    function readZip(bytes) {
        const v=new DataView(bytes.buffer,bytes.byteOffset,bytes.length);
        const word=p=>v.getUint16(p,true);
        const uint=p=>v.getUint32(p,true);
        let end=bytes.length-22;
        const first=Math.max(0,end-65535);
        while(end>=first && (uint(end)!==0x06054b50 || end+22+word(end+20)!==bytes.length)) end--;
        if(end<first) throw Error('Missing ZIP end record. Choose a complete .zip file.');
        const count=word(end+10), length=uint(end+12);
        let pos=uint(end+16);
        if(word(end+4)||word(end+6)||word(end+8)!==count || count===65535 ||
           length===0xffffffff || pos===0xffffffff) throw Error('Split and ZIP64 archives are unsupported.');
        if(pos+length!==end || count>45000) throw Error('Invalid or oversized directory (45,000 entries per pack).');
        const decoder=new TextDecoder('utf-8',{fatal:true});
        const entries=[];
        for(let i=0;i<count;i++) {
            if(pos+46>end || uint(pos)!==0x02014b50) throw Error('Truncated directory entry.');
            const n=word(pos+28), next=pos+46+n+word(pos+30)+word(pos+32);
            if(next>end || word(pos+34)!==0) throw Error('Broken ZIP entry length or disk number.');
            if(word(pos+8)&1) throw Error('Encrypted ZIPs cannot be read by this tool.');
            if(uint(pos+24)===0xffffffff || uint(pos+42)===0xffffffff) throw Error('ZIP64 entry unsupported.');
            if(n>2048) throw Error('Entry name exceeds 2,048 bytes.');
            const path=decoder.decode(bytes.subarray(pos+46,pos+46+n));
            if(!path.endsWith('/')) entries.push({path,size:uint(pos+24),crc:uint(pos+16)});
            pos=next;
        }
        if(pos!==end) throw Error('Inconsistent ZIP entry count.');
        return entries;
    }

    function pack(name,entries) {
        const warnings=[], files=new Map();
        let invalid=0,duplicates=0,subdirs=false;
        if(!entries.some(e=>e.path==='pack.mcmeta')) {
            if(entries.some(e=>e.path.endsWith('/pack.mcmeta'))) throw Error('pack.mcmeta is inside a folder. Re-zip its contents at the root.');
            throw Error('No pack.mcmeta at the ZIP root.');
        }
        for(const entry of entries) {
            const p=entry.path;
            if(!p.startsWith('assets/')) {
                if(p.includes('/assets/')) subdirs=true;
                continue;
            }
            if(!/^assets\/[a-z0-9_.-]+\/[a-z0-9_./-]+$/.test(p) || p.split('/').some(x=>x==='..'||x==='.'||!x)) {
                invalid++;
                continue;
            }
            if(files.has(p)) {
                duplicates++;
                files.set(p,null);
            } else files.set(p,entry);
        }
        if(invalid) warnings.push(invalid+' invalid asset paths omitted');
        if(duplicates) warnings.push(duplicates+' duplicate entries marked ambiguous');
        if(subdirs) warnings.push('nested assets or overlays skipped');
        if(!files.size) warnings.push('no base assets found');
        return {name,files,warnings};
    }

    function report(packs) {
        const paths=new Map();
        packs.forEach((pack,i)=>{
            for(const [path,entry] of pack.files) {
                if(!paths.has(path)) paths.set(path,[]);
                paths.get(path).push({name:pack.name,rank:i+1,entry});
            }
        });
        const rows=[];
        for(const [path,items] of paths) {
            if(items.length===1 && items[0].entry) continue;
            const ambiguous=items.some(v=>v.entry===null);
            const merged=/^assets\/[^/]+\/(lang\/|font\/|atlases\/|sounds\.json$|blockstates\/)/.test(path);
            let kind='Different';
            if(ambiguous) kind='Ambiguous';
            else if(merged) kind='Review merge';
            else if(items.every(i=>i.entry.size===items[0].entry.size && i.entry.crc===items[0].entry.crc)) kind='Likely same';
            const order=items.map(i=>'#'+i.rank+' '+i.name);
            rows.push({path,kind,first:ambiguous || merged?'Check rules':order[0],chain:order.join(' → ')});
        }
        rows.sort((a,b)=>a.path.localeCompare(b.path));
        return {rows,unique:paths.size};
    }
    return {readZip, pack, report};
})();
if(typeof module!=='undefined') module.exports=PackLab;
