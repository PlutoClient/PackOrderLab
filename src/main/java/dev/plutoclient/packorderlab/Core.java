package dev.plutoclient.packorderlab;

import java.util.*;
import java.nio.file.*;
import java.io.*;
import java.util.zip.*;
import java.util.regex.Pattern;

final class Core {
    record Fingerprint(long length,long crc) {}
    record Pack(String name,Map<String,Fingerprint> files,int skipped) {}
    record Clash(String path,String kind,String first,String order) {}
    static final Pattern VALID=Pattern.compile("assets/[a-z0-9_.-]+/[a-z0-9_./-]+");
    static final Pattern MERGE=Pattern.compile("assets/[^/]+/(lang/|font/|atlases/|sounds\\.json$|blockstates/).*");
    static final Fingerprint DUPLICATE=new Fingerprint(-1,-1);
    static Pack read(Path file) throws IOException {
        if(!Files.isRegularFile(file) || Files.size(file)>134217728 || !file.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".zip"))
            throw new IOException("Choose a .zip up to 128 MiB.");
        var paths=new HashMap<String,Fingerprint>();
        int entries=0,skipped=0;
        try(ZipFile zip=new ZipFile(file.toFile())) {
            if(zip.getEntry("pack.mcmeta")==null) throw new IOException("Missing root pack.mcmeta in "+file.getFileName());
            var e=zip.entries();
            while(e.hasMoreElements()) {
                var part=e.nextElement();
                if(++entries>45000) throw new IOException("Limit 45,000 entries per ZIP.");
                if(part.isDirectory()) continue;
                String path=part.getName();
                if(!path.startsWith("assets/")) continue;
                if(path.length()>2048 || !VALID.matcher(path).matches() || path.contains("//") ||
                        path.contains("/./") || path.contains("/../")) {skipped++;continue;}
                paths.merge(path,new Fingerprint(part.getSize(),part.getCrc()),(a,b)->DUPLICATE);
            }
        }
        return new Pack(file.getFileName().toString(),Map.copyOf(paths),skipped);
    }
    static List<Pack> append(List<Pack> base,List<Path> files) throws IOException {
        if(base.size()+files.size()>12) throw new IOException("Maximum 12 ZIPs. Clear the stack or add fewer packs.");
        var copy=new ArrayList<>(base);
        int total=base.stream().mapToInt(p->p.files.size()).sum();
        for(Path path:files) {
            Pack p=read(path);
            total+=p.files.size();
            if(total>100000) throw new IOException("Limit 100,000 assets.");
            copy.add(p);
        }
        return List.copyOf(copy);
    }
    static List<Clash> report(List<Pack> packs) {
        var paths=new TreeSet<String>();
        for(Pack pack:packs) paths.addAll(pack.files.keySet());
        var result=new ArrayList<Clash>();
        for(String path:paths) {
            var names=new ArrayList<String>();
            Fingerprint first=null;
            boolean duplicate=false,same=true;
            for(int i=0;i<packs.size();i++) {
                Pack p=packs.get(i);
                var stamp=p.files.get(path);
                if(stamp==null) continue;
                if(first==null) first=stamp;
                if(stamp.equals(DUPLICATE)) duplicate=true;
                if(!first.equals(stamp)) same=false;
                names.add("#"+(i+1)+" "+p.name);
            }
            if(!duplicate && names.size()<2) continue;
            boolean merged=MERGE.matcher(path).matches();
            String kind=duplicate?"Ambiguous":merged?"Check merge":same?"Likely same":"Different";
            result.add(new Clash(path,kind,duplicate || merged?"Review":names.getFirst(),String.join(" > ",names)));
        }
        return List.copyOf(result);
    }
}
