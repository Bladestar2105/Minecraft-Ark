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
        // The meadow pass runs before structures and may leave grass in the tent.
        if (id.equals("nublar_triceratops")) result.put(new Point(12,1,2), SHORT_GRASS);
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
                new Point(-50,0,30), new Point(-5,0,50), new Point(-70,0,-27), new Point(70,0,-27)}) {
            check(seen.contains(target),"No two-block-high path from the forecourt to "+target);
        }
    }

    private static void arrivalAreas() {
        check(ArrivalProtection.safeColumn(GRASS_BLOCK,AIR,AIR),"Grass landing rejected");
        check(ArrivalProtection.safeColumn(DIRT,AIR,AIR),"Dirt landing rejected");
        for (Material hazard : new Material[]{FIRE,SOUL_FIRE,LAVA,WATER,POWDER_SNOW,CACTUS,MAGMA_BLOCK}) {
            check(!ArrivalProtection.safeColumn(hazard,AIR,AIR),"Unsafe support accepted: "+hazard);
            check(!ArrivalProtection.safeColumn(GRASS_BLOCK,hazard,AIR),"Unsafe feet accepted: "+hazard);
            check(!ArrivalProtection.safeColumn(DIRT,AIR,hazard),"Unsafe headroom accepted: "+hazard);
        }
        check(!ArrivalProtection.safeColumn(AIR,AIR,AIR),"Unsupported landing accepted");
        int ground=TERRAIN.height(8192,3072);
        for (int x=8190;x<=8194;x++) for (int z=3070;z<=3074;z++) {
            check(TERRAIN.height(x,z)==ground,"Spawn landing pad no longer level");
            for (int y=ground;y<=ground+2;y++) {
                check(ArrivalProtection.landing(x,y,z),"Spawn floor or headroom unprotected");
                check(ArrivalProtection.sheltered(x,y,z),"Spawn outside shelter");
            }
        }
        check(!ArrivalProtection.landing(8195,ground,3072),"Spawn block lock leaked outside pad");
        check(!ArrivalProtection.sheltered(8192,ground-20,3072),"Cave below spawn sheltered");
        check(!ArrivalProtection.sheltered(8192,ground+1,3030),"Herd route sheltered");
        int floor=TERRAIN.height(8200,5000);
        for (Point location : new Point[]{new Point(8200,1,4921), new Point(8200,1,5000),
                new Point(8227,1,4996),new Point(8255,1,5016),new Point(8150,1,5030),
                new Point(8195,1,5050)}) {
            check(ArrivalProtection.sheltered(location.x(),floor+location.y(),location.z()),
                    "Unprotected visitor route at "+location);
        }
        check(ArrivalProtection.sheltered(8200,92,4906) && ArrivalProtection.sheltered(8200,92,4916),
                "Unprotected tour boarding bays");
        check(!ArrivalProtection.sheltered(8200,91,4900) && !ArrivalProtection.sheltered(8206,92,4916),
                "Boarding shelter extends outside the stop");
        check(!ArrivalProtection.sheltered(8250,floor+1,4950),"Forest beside approach sheltered");
    }

    private static void newApproaches() {
        for (String id : new String[]{"nublar_brachiosaurus","nublar_triceratops","nublar_raptor_pen",
                "nublar_east_dock","nublar_rex_breakout","sorna_airstrip","sorna_collection_camp","sorna_worker_village",
                "sorna_ingen_lab","matanceros_bay","muerta_mangrove_station","tacano_basin_trail","pena_cliff_landing"}) {
            var blocks = paint(id,5,false);
            check(blocks.equals(paint(id,5,true)), "Chunk order changes " + id);
            switch (id) {
                case "nublar_brachiosaurus" -> {
                    check(blocks.get(new Point(-29,-3,-4)) == WATER, "Missing lagoon");
                    check(blocks.get(new Point(-29,-6,-4)) == CLAY, "Missing lagoon bed");
                }
                case "nublar_triceratops" -> {
                    check(blocks.get(new Point(11,4,-8)) == RED_CONCRETE, "Missing field clinic");
                    check(blocks.get(new Point(12,0,2)) == SPRUCE_PLANKS
                            && !blocks.containsKey(new Point(12,1,2)), "Grass through clinic floor");
                    clear(blocks, id, -5,5,-14,-14,5);
                }
                case "nublar_raptor_pen" -> clear(blocks,id,-3,3,20,24,6);
                case "nublar_rex_breakout" -> clear(blocks,id,-7,7,-80,80,6);
                case "sorna_airstrip" -> clear(blocks,id,-20,20,-28,28,8);
                case "tacano_basin_trail" -> {
                    clear(blocks,id,-4,4,22,38,5);
                    for (int side : new int[]{-1,1}) {
                        for (int x=24;x<=26;x++) for (int z=21;z<=31;z++) {
                            int ground=TERRAIN.height(1300+side*x,-8100+z)-70;
                            for(int y=ground;y<=0;y++)
                                check(blocks.containsKey(new Point(side*x,y,z)), "Unsupported bridge approach");
                            check(blocks.get(new Point(side*x,0,z))==COARSE_DIRT, "Missing bank path");
                        }
                        clear(blocks,id,side*25-1,side*25+1,21,31,3);
                    }
                    for(int i=0;i<4;i++) check(blocks.get(new Point(14,5+i,36+i))==SPRUCE_PLANKS,
                            "Missing lookout step");
                }
                case "pena_cliff_landing" -> clear(blocks,id,-15,15,-15,15,12);
            }
        }
    }

    private static void clear(Map<Point,Material> blocks,String id,int x0,int x1,int z0,int z1,int height) {
        for (int x=x0;x<=x1;x++) for (int z=z0;z<=z1;z++) for (int y=1;y<=height;y++)
            check(!blocks.containsKey(new Point(x,y,z)), "Obstructed access at " + id);
    }

    // Follow straight runs from the registered trail entrance. Sloping runs change one block per step.
    private static void walk(Terrain.Site site, Map<Point,Material> blocks, Point... corners) {
        int[] entry=site.access()[0];
        Point start=new Point(entry[0]-site.x(),0,entry[1]-site.z());
        int grade=TERRAIN.height(site.x(),site.z());
        for (Point end : corners) {
            int dx=end.x()-start.x(), dy=end.y()-start.y(), dz=end.z()-start.z();
            int distance=Math.abs(dx)+Math.abs(dz);
            check((dx==0 || dz==0) && (dy==0 || Math.abs(dy)==distance),
                    site.id()+" invalid walking segment "+start+" to "+end);
            for (int i=0;i<=distance;i++) {
                int x=start.x()+i*Integer.signum(dx), y=start.y()+i*Integer.signum(dy);
                int z=start.z()+i*Integer.signum(dz);
                Point floor=new Point(x,y,z);
                Material support=blocks.get(floor);
                // The fixture only paints structures. Short stretches cross the graded clearing.
                boolean ground=support==null && y==0 && TERRAIN.height(site.x()+x,site.z()+z)==grade;
                check(ground || (support!=null && support!=WATER),site.id()+" missing floor at "+floor);
                // A step also needs clearance above the lower tread while moving to the higher one.
                int clearance=(dy>0 && i<distance) || (dy<0 && i>0) ? 3 : 2;
                for (int h=1;h<=clearance;h++)
                    check(!blocks.containsKey(new Point(x,y+h,z)),site.id()+" route blocked at "+floor);
            }
            start=end;
        }
    }

    private static void districtRoutes(Terrain.Site site, Map<Point,Material> blocks) {
        Point fork=new Point(0,0,16), plaza=new Point(0,0,0);
        switch (site.id()) {
            case "nublar_perimeter" -> {
                walk(site,blocks,new Point(0,0,-31));
                walk(site,blocks,fork,new Point(-21,0,16),new Point(-21,0,7),
                        new Point(-21,10,-3),new Point(-21,10,-6));
                walk(site,blocks,fork,new Point(23,0,16),new Point(23,0,-1),
                        new Point(23,12,-13),new Point(23,12,-19));
            }
            case "sorna_high_hide" -> {
                walk(site,blocks,fork,new Point(4,0,16),new Point(4,0,13),
                        new Point(4,11,2),new Point(4,11,-4),new Point(0,11,-4));
                walk(site,blocks,fork,new Point(-24,0,16),new Point(-24,0,12));
                walk(site,blocks,fork,new Point(19,0,16),new Point(19,0,-2));
            }
            case "sorna_refuge" -> {
                walk(site,blocks,fork,new Point(-23,0,16),new Point(-23,0,12),
                        new Point(-23,2,10),new Point(-23,2,0));
                walk(site,blocks,fork,new Point(20,0,16),new Point(20,0,9),
                        new Point(20,3,6),new Point(20,3,-12));
            }
            case "matanceros_resort" -> {
                walk(site,blocks,new Point(0,0,-28));
                walk(site,blocks,plaza,new Point(-43,0,0),new Point(-43,0,-27));
                walk(site,blocks,plaza,new Point(29,0,0),new Point(29,0,-16),
                        new Point(29,-6,-22),new Point(29,-6,-39));
                walk(site,blocks,plaza,new Point(-38,0,0),new Point(-38,0,24));
            }
            case "pena_evacuation" -> {
                walk(site,blocks,new Point(0,0,-26));
                walk(site,blocks,plaza,new Point(-43,0,0),new Point(-43,0,-25));
                walk(site,blocks,plaza,new Point(33,0,0),new Point(33,0,-25));
                walk(site,blocks,plaza,new Point(43,0,0),new Point(43,0,24));
            }
            case "tacano_sanctuary" -> {
                walk(site,blocks,new Point(0,0,-28));
                walk(site,blocks,plaza,new Point(-38,0,0),new Point(-38,0,-25));
                walk(site,blocks,plaza,new Point(36,0,0),new Point(36,0,-25));
                walk(site,blocks,plaza,new Point(43,0,0),new Point(43,0,32));
            }
            case "muerta_research" -> {
                walk(site,blocks,new Point(0,0,-28));
                walk(site,blocks,plaza,new Point(-43,0,0),new Point(-43,0,-25));
                walk(site,blocks,plaza,new Point(43,0,0),new Point(43,0,-39));
                walk(site,blocks,plaza,new Point(-43,0,0),new Point(-43,0,39),new Point(-49,0,39));
            }
        }
    }

    public static void main(String[] args) {
        arrivalAreas();
        newApproaches();
        var center=paint("nublar_visitor_center",6,false);
        connected(center);
        check(center.get(new Point(0,9,5))==BONE_BLOCK,"Missing central skeleton");
        check(center.get(new Point(57,2,30))==SMOKER,"Missing east kitchen range");
        check(center.get(new Point(-56,3,30))==LIME_STAINED_GLASS,"Missing west control desk");
        check(center.get(new Point(1,2,50))==TINTED_GLASS
                && center.get(new Point(1,1,50))==SEA_LANTERN,"Missing illuminated lab incubator");
        check(center.equals(paint("nublar_visitor_center",6,true)), "Chunk order changes visitor center");
        var gate=paint("nublar_main_gate",2,false);
        check(gate.get(new Point(0,0,12))==CUT_SANDSTONE && gate.get(new Point(-19,7,0))==DARK_OAK_LOG,
                "Missing gate approach or cable posts");
        check(gate.equals(paint("nublar_main_gate",2,true)), "Chunk order changes gate approach");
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
            if (site.kind().equals("district")) districtRoutes(site,set);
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
                for (int x=201;x<=216;x++) {
                    check(set.get(new Point(x,aboveWater,-150))==(x<212 ? DARK_OAK_PLANKS : OAK_PLANKS),
                            "Missing aviary berth at "+x);
                    check(!set.containsKey(new Point(x,aboveWater+1,-150))
                            && !set.containsKey(new Point(x,aboveWater+2,-150)), "Obstructed aviary berth at "+x);
                }
                for (int x=-200;x<=200;x++) {
                    int z=-x*3/4, h=Math.min(24,aboveWater+(200-Math.abs(x))/2);
                    check(set.get(new Point(x,h,z))==DARK_OAK_PLANKS,"Walk missing at "+x);
                    check(!set.containsKey(new Point(x,h+1,z)) && !set.containsKey(new Point(x,h+2,z)),
                            "Walk blocked at "+x);
                }
            }
        }
        System.out.println("StructureTest: footprints, connected rooms, district routes, chunk order, road, cascade, docks, nests and aviary passed");
    }
}
