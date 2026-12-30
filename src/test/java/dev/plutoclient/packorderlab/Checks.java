package dev.plutoclient.packorderlab;

import java.util.*;
import java.util.zip.*;
import java.nio.file.*;
import static dev.plutoclient.packorderlab.Core.*;

public class Checks {
    static Path zip(Path file,int id) throws Exception {
        try(var out=new ZipOutputStream(Files.newOutputStream(file))) {
            for(String p:List.of("pack.mcmeta","assets/demo/lang/en_us.json","assets/demo/a.png",
                "assets/demo/same.png","assets/demo/../bad.png")) {
                out.putNextEntry(new ZipEntry(p));
                out.write(p.contains("same")?1:id);
                out.closeEntry();
            }
        }
        return file;
    }
    public static void main(String[] args) throws Exception {
        Path a=Files.createTempFile("first",".zip"), b=Files.createTempFile("next",".zip");
        try {
            var packs=append(List.of(),List.of(zip(a,1),zip(b,2)));
            var rows=report(packs);
            assert rows.size()==3;
            assert packs.getFirst().skipped()==1;
            assert rows.get(0).kind().equals("Different");
            assert rows.get(1).kind().equals("Check merge");
            assert rows.get(2).kind().equals("Likely same");
            assert report(packs.reversed()).getFirst().first().endsWith(b.getFileName().toString());
        } finally { Files.deleteIfExists(a);Files.deleteIfExists(b); }
    }
}
