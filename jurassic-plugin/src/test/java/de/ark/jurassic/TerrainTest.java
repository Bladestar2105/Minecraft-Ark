package de.ark.jurassic;

import java.nio.file.Path;

public final class TerrainTest {
    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
    private static void offshore(Terrain terrain, Terrain.Island island) {
        int[][] coast = island.polygon();
        int wet = 0;
        for (int i = 0; i < coast.length; i++) {
            int[] a = coast[i], b = coast[(i + 1) % coast.length];
            int dx = b[0] - a[0], dz = b[1] - a[1];
            double length = Math.hypot(dx, dz);
            for (int d = 0; d < length; d += 64) {
                int x = a[0] + (int)Math.round(dx * d / length);
                int z = a[1] + (int)Math.round(dz * d / length);
                for (Terrain.Island other : TerrainData.ISLANDS) if (island != other)
                    check(Terrain.coastDistance(x, z, other) < -512,
                            island.id()+" too close to "+other.id()+" at "+x+","+z);
            }
            // Sample outside the noisy shoreline, skipping normals that hit a headland.
            for (int offset : new int[]{-320, 320}) {
                int x = (a[0] + b[0]) / 2 + (int)Math.round(offset * dz / length);
                int z = (a[1] + b[1]) / 2 - (int)Math.round(offset * dx / length);
                if (Terrain.coastDistance(x, z, island) > -250) continue;
                check(terrain.island(x,z) == null && terrain.height(x,z) <= TerrainData.SEA - 2,
                        island.id()+" expected open water at "+x+","+z);
                wet++;
            }
        }
        check(wet > 0, "missing offshore samples for "+island.id());
    }

    private static void dockApproach(Terrain terrain, Terrain.Site site, int[] access) {
        int dx = Integer.signum(access[0] - site.x()), dz = Integer.signum(access[1] - site.z());
        int shore = (dx == 0 ? site.depth() : site.width()) / 2;
        int end = Math.abs(access[0] - site.x()) + Math.abs(access[1] - site.z());
        check(dx * dz == 0 && end >= shore, site.id()+" access must reach beyond the pier");
        int last = TerrainData.SEA + 1; // deck
        for (int d = shore; d <= end; d++) {
            int x = site.x() + dx * d, z = site.z() + dz * d, h = terrain.height(x,z);
            check(h > TerrainData.SEA && Math.abs(h - last) <= 1, site.id()+" shore step at "+x+","+z);
            last = h;
        }
    }

    private static void trailProfile(Terrain terrain, int[][] trail, boolean dry) {
        int last=0;
        for (int i=1;i<trail.length;i++) {
            int[] a=trail[i-1], b=trail[i];
            int dx=b[0]-a[0], dz=b[1]-a[1], steps=Math.max(Math.abs(dx),Math.abs(dz));
            for (int j=i==1 ? 0 : 1; j<=steps; j++) {
                int x=a[0]+(int)Math.round(dx*(double)j/steps);
                int z=a[1]+(int)Math.round(dz*(double)j/steps);
                int ground=Math.min(288,terrain.height(x,z)), h=Terrain.roadHeight(x,z,ground);
                check(terrain.road(x,z) && (!dry || ground>TerrainData.SEA) && (j==0 || Math.abs(h-last)<=1),
                      "Missing, wet or steep trail at "+x+","+z);
                if (trail==TerrainData.TRAILS[1] || trail==TerrainData.TRAILS[2] ||
                        (trail==TerrainData.TRAILS[0] && i>=7)) {
                    for (int offset=-2;offset<=2;offset++) {
                        int u=x+(Math.abs(dz)>=Math.abs(dx) ? offset : 0);
                        int v=z+(Math.abs(dz)<Math.abs(dx) ? offset : 0);
                        check(terrain.road(u,v) && Math.abs(terrain.height(u,v)-h)<=1,
                                "Narrow or tilted tour road at "+u+","+v);
                    }
                }
                last=h;
            }
        }
    }

    // Terrain-only routes from open water beside the piers to sea. Roads at sea level
    // become boardwalks, so depth alone cannot establish that the lane is clear.
    private static void channel(Terrain terrain, int[][] route) {
        for (int i = 1; i < route.length; i++) {
            int[] a = route[i - 1], b = route[i];
            int dx = b[0] - a[0], dz = b[1] - a[1], steps = Math.max(Math.abs(dx), Math.abs(dz));
            for (int k = 0; k <= steps; k++) for (int u = -2; u <= 2; u++) for (int v = -2; v <= 2; v++) {
                int x = a[0] + dx * k / steps + u, z = a[1] + dz * k / steps + v;
                check(terrain.height(x,z) <= TerrainData.SEA - 2 && !terrain.road(x,z),
                        "channel too shallow or crossed by a road at "+x+","+z);
            }
        }
        int[] end = route[route.length - 1];
        check(terrain.island(end[0], end[1]) == null, "channel ends within an island");
    }

    public static void main(String[] args) throws Exception {
        Terrain terrain = new Terrain();
        check(TerrainData.ISLANDS.length == 6, "six islands");
        check(terrain.height(20000, 0) < TerrainData.SEA, "outside border is ocean");
        for (Terrain.Island island : TerrainData.ISLANDS) {
            check(island.polygon().length >= 12, "individual coast outline");
            offshore(terrain, island);
            for (int[] point : island.polygon())
                check(Math.abs(point[0]) < 16384 && Math.abs(point[1]) < 16384, "coast inside border");
        }
        for (int z = 2048; z < 4096; z += 31) for (int x = 7168; x < 9216; x += 29) {
            int first = terrain.height(x, z);
            terrain.height(-x, -z);
            check(first == terrain.height(x, z), "order independent absolute-coordinate terrain");
            if(Math.hypot((x-8192)/700.0,(z-3072)/400.0)<.95)
                check(Math.abs(first - terrain.height(x + 1, z)) <= 1, "walkable meadow at "+x+","+z);
        }
        check(terrain.height(8192, 3072) > TerrainData.SEA, "reference on land");
        check(terrain.height(8080, 3100) > terrain.height(8192, 3072), "low scene hill");
        check(!terrain.road(8192,3072), "no gravel stripe through the herd at spawn");
        for(int z=4900;z<=4920;z++) check(terrain.road(8200,z),"road must reach visitor forecourt");
        for(int[] at:new int[][]{{-4508,-6550},{8200,4924},{7800,5400},{-4500,-8500},
                {-11006,-6400},{1300,-8050},{-9900,-7800},{-6500,-4500}})
            check(terrain.reserved(at[0],at[1],0),"vegetation in a built column at "+at[0]+","+at[1]);
        check(!terrain.reserved(8192,3072,0) && !terrain.reserved(-4500,-8700,0),
                "preserve vegetation beyond the structures");
        check(!terrain.field(8120,2940) && terrain.field(8170,2980), "wooded spur behind the Rex, clear forward run");
        for(int x=8060;x<=8420;x++) for(int z=2990;z<=3072;z++) {
            int h = terrain.height(x,z);
            check(terrain.field(x,z) && !terrain.road(x,z) && h > TerrainData.SEA
                    && Math.abs(h - terrain.height(x+1,z)) <= 1 && Math.abs(h - terrain.height(x,z+1)) <= 1,
                    "obstructed or steep flight corridor at "+x+","+z);
        }
        check(terrain.height(8192,2816)-terrain.height(8192,3072)>30, "layered northern ridge");
        check(terrain.height(8192,3336)-terrain.height(8192,3072)>25, "southern ridge");
        for(int i=0;i<9;i++) {
            int x=i==8?8140:8210+i%4*24, z=i==8?2960:3020+i/4*26;
            int radius=i==8?10:4;
            for(int dx=-radius;dx<=radius;dx++) for(int dz=-radius;dz<=radius;dz++)
                check(terrain.height(x+dx,z+dz)==terrain.height(x,z) && terrain.field(x+dx,z+dz),
                        "native spawn clearance at "+x+","+z);
        }
        int river=terrain.height(7275,2719);
        check(river<TerrainData.SEA && Terrain.roadHeight(7275,2719,river)>river+70,
                "Viaduct must span the gorge without filling the river");
        check(terrain.height(2400,3700)==288 && terrain.height(2625,3548)==260,
                "Peña landing or evacuation site shifted");
        check(terrain.height(2300,1600)<288 && terrain.height(2200,2700)<288,
                "Peña ridges clipped at the generation ceiling");
        for (int x=-13500;x<=-13470;x++) check(terrain.height(x,-4500)>TerrainData.SEA,
                "Submerged rescue landing at "+x);
        var dryTrails=new java.util.HashSet<int[][]>();
        for (Terrain.Site site : TerrainData.SITES) {
            if (site.kind().equals("district")) {
                int[] entry=site.access()[0];
                dryTrails.add(java.util.Arrays.stream(TerrainData.TRAILS)
                        .filter(t -> java.util.Arrays.equals(t[t.length-2],entry)).findFirst().orElseThrow());
            }
            check(terrain.island(site.x(), site.z()) != null, "landmark inside island: " + site.id());
            for (int[] access : site.access()) {
                if (site.kind().equals("dock")) dockApproach(terrain, site, access);
                if (!site.kind().equals("aviary") && !site.id().equals("sorna_river_route"))
                    check(terrain.height(access[0], access[1]) > TerrainData.SEA, "wet access to "+site.id());
            }
            check(!Terrain.builtKind(site.kind()) || terrain.height(site.x(), site.z()) > TerrainData.SEA || site.kind().equals("dock")
                    || site.kind().equals("river") || site.kind().equals("aviary"), "dry landmark: " + site.id());
        }
        for (int[][] trail : TerrainData.TRAILS) trailProfile(terrain,trail,dryTrails.contains(trail));
        channel(terrain, new int[][]{{11732,6500},{11900,6510},{12150,6680},{12650,6630}});
        channel(terrain, new int[][]{{-6000,-470},{-6100,100},{-5900,540},{-6000,1200}});
        channel(terrain, new int[][]{{-10330,8900},{-11100,9000},{-12600,8750},{-14500,8850}});
        channel(terrain, new int[][]{{-3868,10800},{-3868,10897},{-3610,11510},{-3060,12100},{-2900,13400}});
        channel(terrain, new int[][]{{-10960,-9340},{-10300,-10000},{-9500,-10000},{-8900,-10154},
                {-8580,-10276},{-8540,-10320},{-8530,-10333},{-8500,-10334},{-8240,-11000},{-7500,-12600}});
        channel(terrain, new int[][]{{-13560,-4500},{-13900,-4600},{-14500,-4200}});
        check(Math.floorDiv(-1, 16) == -1, "negative chunk coordinate");
        if (args.length == 1) TerrainPreview.write(terrain, Path.of(args[0]));
        System.out.println("TerrainTest: six outlines, border, deterministic sampling, flight grade, dry approaches and channel depths passed");
    }
}
