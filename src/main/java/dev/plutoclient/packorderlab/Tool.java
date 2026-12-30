package dev.plutoclient.packorderlab;

import java.util.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import static dev.plutoclient.packorderlab.Core.*;

public final class Tool extends Panel {
    private List<Pack> packs=List.of();
    private List<Clash> clashes=List.of();
    int selected;
    public Tool() { super("Drop pack ZIPs or scan active ZIPs. Type an asset path, then Enter to filter.",""); }
    @Override void controls() {
        action("Active",6,this::active);
        action("Up",6,()->shift(-1));
        action("Down",6,()->shift(1));
        action("Remove",6,()->shift(0));
        action("Clear",6,()->{packs=List.of();clashes=List.of();selected=0;input("");renderList();});
        action("CSV",6,this::export);
    }
    @Override void start() { renderList(); }
    void active() {
        Path root=client.getResourcePackDir().toAbsolutePath().normalize();
        var files=new ArrayList<Path>();
        for(String id:client.getResourcePackManager().getEnabledIds()) {
            if(!id.startsWith("file/") || !id.toLowerCase(Locale.ROOT).endsWith(".zip")) continue;
            var path=root.resolve(id.substring(5)).normalize();
            if(root.equals(path.getParent())) files.addFirst(path);
        }
        require(!files.isEmpty(),"No active local ZIP packs. Drop one or more ZIPs manually.");
        scan(List.of(),files);
    }
    @Override void dropped(List<Path> files) { scan(packs,files); }
    record Analysis(List<Pack> stack,List<Clash> rows) {}
    void scan(List<Pack> base,List<Path> files) {
        job("Reading ZIP directories...",()->{
            var next=append(base,files);
            return new Analysis(next,report(next));
        },r->{packs=r.stack; clashes=r.rows; selected=0;input("");renderList();});
    }
    void shift(int delta) {
        require(!packs.isEmpty(),"Select a pack first.");
        int to=selected+delta;
        require(to>=0 && to<packs.size(),"Already at this end of the stack.");
        var list=new ArrayList<>(packs);
        if(delta==0) list.remove(selected);
        else Collections.swap(list,selected,to);
        job("Recalculating priority...",()->report(list),r->{
            packs=List.copyOf(list);clashes=r;
            selected=Math.max(0,Math.min(to,list.size()-1));renderList();
        });
    }
    @Override void enter() { renderList(); }
    void renderList() {
        String q=input().toLowerCase(Locale.ROOT);
        reset(packs.size()+" packs  /  "+clashes.size()+" flagged paths  /  top first");
        for(int i=0;i<packs.size();i++) {
            Pack p=packs.get(i);
            lines.add("#"+(i+1)+"  "+p.name()+"   "+p.files().size()+" assets   "+p.skipped()+" skipped");
        }
        lines.add("------- Asset conflicts -------");
        for(Clash r:clashes)
            if(r.path().contains(q) || r.kind().toLowerCase(Locale.ROOT).contains(q))
                lines.add(r.kind()+"  |  "+r.path()+"  |  "+r.order());
        if(packs.isEmpty()) {
            lines.add("Active reads enabled local ZIPs in priority order.");
            lines.add("Drop files onto Minecraft to add them to this simulation.");
            lines.add("Select a pack row to move it. Game settings stay unchanged.");
        }
        info("Base assets only. Filters, overlays, folders and built-ins are excluded.");
    }
    @Override int rowColor(int i) { return i==selected && i<packs.size()?ACCENT:i==packs.size()?MUTED:INK; }
    @Override void onRow(int i) {
        if(i<packs.size()) {selected=i;info("Selected "+packs.get(i).name());}
        else if(i>packs.size()) { client.keyboard.setClipboard(lines.get(i));info("Copied the priority chain."); }
    }
    void export() {
        require(!packs.isEmpty(),"Add packs first.");
        List<Clash> rows=clashes;
        save(timed("conflicts","csv"),()->{
            StringBuilder out=new StringBuilder(csv("Path","Status","First match","Order"));
            for(var r:rows) out.append(csv(r.path(),r.kind(),r.first(),r.order()));
            return out.toString().getBytes(StandardCharsets.UTF_8);
        });
    }
}
