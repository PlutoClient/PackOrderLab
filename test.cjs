const test=require('node:test'),assert=require('node:assert/strict');
const {readZip,pack,report}=require('./engine.js');
const key='assets/test/textures/block/ore.png';
const build=(name,crc)=>pack(name,[{path:'pack.mcmeta'},{path:key,crc,size:72}]);
test('priority reverses the first matching source',()=>{
    const order=[build('red',1),build('blue',2)];
    assert.equal(report(order).rows[0].first,'#1 red');
    assert.equal(report(order.reverse()).rows[0].first,'#1 blue');
    assert.equal(report(order).rows[0].kind,'Different');
});
test('CRC hints do not assert equality or resolve merges',()=>{
    const source=build('a',4), other=build('b',4);
    assert.equal(report([source,other]).rows[0].kind,'Likely same');
    for(const p of [source,other]) p.files.set('assets/test/lang/en_us.json',{size:2,crc:44});
    assert.equal(report([source,other]).rows[0].kind,'Review merge');
});
test('detect nested, malformed and duplicate paths',()=>{
    assert.throws(()=>pack('wrap',[{path:'folder/pack.mcmeta'}]),/inside/);
    const result=pack('a',[{path:'pack.mcmeta'},{path:key},{path:key},{path:'assets/x/../a'}]);
    assert.equal(result.warnings.length,2);
    assert.equal(report([result]).rows[0].kind,'Ambiguous');
});
test('reject short, empty garbage and fake central directories',()=>{
    assert.throws(()=>readZip(Buffer.alloc(1)));
    assert.throws(()=>readZip(Buffer.alloc(25)));
    const end=Buffer.alloc(22);
    end.writeUInt32LE(0x06054b50);
    assert.deepEqual(readZip(end),[]);
    end.writeUInt16LE(1,8);
    end.writeUInt16LE(1,10);
    assert.throws(()=>readZip(end),/Truncated/);
});
test('read a stored ZIP directory and a trailing comment',()=>{
    const name=Buffer.from('pack.mcmeta');
    const header=Buffer.alloc(30);
    header.writeUInt32LE(0x04034b50);
    header.writeUInt16LE(name.length,26);
    const record=Buffer.alloc(46);
    record.writeUInt32LE(0x02014b50);
    record.writeUInt16LE(name.length,28);
    const end=Buffer.alloc(22);
    end.writeUInt32LE(0x06054b50);
    end.writeUInt16LE(1,8);
    end.writeUInt16LE(1,10);
    end.writeUInt32LE(record.length+name.length,12);
    end.writeUInt32LE(header.length+name.length,16);
    end.writeUInt16LE(3,20);
    const data=Buffer.concat([header,name,record,name,end,Buffer.from('abc')]);
    assert.equal(readZip(data)[0].path,'pack.mcmeta');
});
