package de.ark.jurassic;

import java.lang.reflect.Proxy;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import org.bukkit.Material;
import org.bukkit.generator.ChunkGenerator.ChunkData;
import static org.bukkit.Material.*;

/** Records real chunk-local placement calls without starting a server. */
public final class StructureTest {
    private record Point(int x,int y,int z) {}
    private static final Terrain TERRAIN = new Terrain();

    private static void check(boolean condition,String message) {
        if (!condition) throw new AssertionError(message);
    }

    private static Map<Point,Material> paint(String id,int radius,boolean reverse) {
        Terrain.Site site = java.util.Arrays.stream(TerrainData.SITES)
                .filter(s -> id.equals(s.id())).findFirst().orElseThrow();
        int ground = Math.clamp(TERRAIN.height(site.x(),site.z()),-62,288);
        Map<Point,Material> result = new HashMap<>();
        for (int j=-radius;j<=radius;j++) for (int i=-radius;i<=radius;i++) {
            int cx = (site.x()>>4)+(reverse ? -i:i), cz = (site.z()>>4)+(reverse ? -j:j);
            var data = (ChunkData)Proxy.newProxyInstance(ChunkData.class.getClassLoader(),
                    new Class<?>[]{ChunkData.class}, (proxy,method,a) -> {
                switch (method.getName()) {
                    case "getMinHeight": return -64;
                    case "getMaxHeight": return 320;
                    case "setBlock", "setRegion":
                        boolean box = a.length == 7;
                        int x=(int)a[0], y=(int)a[1], z=(int)a[2];
                        int ex=box?(int)a[3]:x+1, ey=box?(int)a[4]:y+1, ez=box?(int)a[5]:z+1;
                        check(x>=0 && ex<=16 && z>=0 && ez<=16 && y>=-64 && ey<=320
                                && x<ex && y<ey && z<ez, id+" invalid placement");
                        for(int wx=x;wx<ex;wx++) for(int wz=z;wz<ez;wz++) for(int wy=y;wy<ey;wy++) {
                            Point p=new Point(cx*16+wx-site.x(),wy-ground,cz*16+wz-site.z());
                            check(Math.abs(p.x())<=site.width()/2 && Math.abs(p.z())<=site.depth()/2,
                                    id+" exceeds its reserved footprint");
                            Material material=(Material)a[a.length-1];
                            if (material == AIR) result.remove(p);
                            else result.put(p,material);
                        }
                        return null;
                    default: throw new AssertionError("Unexpected call "+method);
                }
            });
            Structures.paint(new JurassicGenerator.Painter(cx,cz,data),TERRAIN,site);
        }
        return result;
    }

    private static void connected(Map<Point,Material> blocks) {
        var todo=new ArrayDeque<Point>();
        var seen=new HashSet<Point>();
        todo.add(new Point(0,0,-74));
        while(!todo.isEmpty()) {
            Point p=todo.remove();
            int x=p.x(), z=p.z();
            if (!blocks.containsKey(p) || blocks.get(p)==WATER || blocks.containsKey(new Point(x,1,z))
                    || blocks.containsKey(new Point(x,2,z)) || !seen.add(p)) continue;
            todo.add(new Point(x-1,0,z)); todo.add(new Point(x+1,0,z));
            todo.add(new Point(x,0,z-1)); todo.add(new Point(x,0,z+1));
        }
        for (Point target : new Point[]{new Point(0,0,0), new Point(50,0,30),
                new Point(-50,0,30), new Point(-5,0,50)}) {
            check(seen.contains(target),"No two-block-high path from the forecourt to "+target);
        }
    }

    public static void main(String[] args) {
        var center=paint("nublar_visitor_center",6,false);
        connected(center);
        check(center.get(new Point(0,9,5))==BONE_BLOCK,"Missing central skeleton");
        check(center.get(new Point(57,2,30))==SMOKER,"Missing east kitchen range");
        check(center.get(new Point(-56,3,30))==LIME_STAINED_GLASS,"Missing west control desk");
        check(center.get(new Point(1,2,50))==TINTED_GLASS
                && center.get(new Point(1,1,50))==SEA_LANTERN,"Missing illuminated lab incubator");
        check(center.equals(paint("nublar_visitor_center",6,true)), "Chunk order changes visitor center");
        var gate=paint("nublar_main_gate",2,false);
        for(int z=-17;z<=17;z++) for(int x=-5;x<=5;x++) for(int y=1;y<=7;y++)
            check(!gate.containsKey(new Point(x,y,z)), "Gate obstructs the tour road");
        var landing=paint("nublar_arrival_falls",5,false);
        check(landing.containsValue(WHITE_CONCRETE) && landing.containsValue(WATER), "Missing pad or waterfall");
        for (int y=0;y<=14;y++) check(landing.get(new Point(-12,y,-36))==WATER,"Disconnected cascade at "+y);
        for (var site : TerrainData.SITES) {
            if (!Terrain.builtKind(site.kind()) && !site.kind().equals("nest")
                    && !site.id().equals("sorna_forest_falls") && !site.id().equals("nublar_nedry_route")
                    && !site.id().equals("sorna_crash_route")) continue;
            int radius=Math.max(site.width(),site.depth())/32+2;
            var set=paint(site.id(),radius,false);
            check(!set.isEmpty(),site.id()+" has no blocks");
            if (site.kind().equals("nest")) {
                check(set.get(new Point(0,0,0))==BROWN_TERRACOTTA
                        && set.get(new Point(0,1,0))==TURTLE_EGG,"Missing nest at "+site.id());
            }
            int aboveWater=TerrainData.SEA+1-TERRAIN.height(site.x(),site.z());
            if (site.kind().equals("dock")) {
                check(aboveWater>0 && set.get(new Point(0,aboveWater,0))==OAK_PLANKS,
                        "Pier must stand above water at "+site.id());
                for(int[] access : site.access()) {
                    int dx=Integer.signum(access[0]-site.x()), dz=Integer.signum(access[1]-site.z());
                    int end=dx==0 ? site.depth()/2 : site.width()/2;
                    for(int i=1;i<=end;i++) {
                        check(set.get(new Point(dx*i,aboveWater,dz*i))==OAK_PLANKS,
                                "Pier gap toward shore at "+site.id());
                    }
                }
            }
            if (site.kind().equals("aviary")) {
                for (int x=-200;x<=200;x++) {
                    int z=-x*3/4, h=Math.min(24,aboveWater+(200-Math.abs(x))/2);
                    check(set.get(new Point(x,h,z))==DARK_OAK_PLANKS,"Walk missing at "+x);
                    check(!set.containsKey(new Point(x,h+1,z)) && !set.containsKey(new Point(x,h+2,z)),
                            "Walk blocked at "+x);
                }
            }
        }
        System.out.println("StructureTest: footprints, connected rooms, chunk order, road, cascade, docks, nests and aviary passed");
    }
}
