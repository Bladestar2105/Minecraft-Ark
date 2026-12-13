package de.ark.jurassic;

/** Pure absolute-coordinate terrain. No Bukkit objects or mutable random streams. */
final class Terrain {
    record Ridge(int[][] points, double height, double width) {}
    record River(int[][] points, double width) {}
    record Island(String id, String style, int[][] polygon, Ridge[] ridges, River[] rivers) {}
    record Site(String id, String kind, int x, int z, int width, int depth, int rotation, int[][] access) {}

    static double smooth(double value) {
        double t = Math.clamp(value, 0, 1);
        return t * t * (3 - 2 * t);
    }
    static long hash(int x, int z, long salt) {
        long value = x * 341873128712L + z * 132897987541L + TerrainData.SEED + salt;
        value = (value ^ (value >>> 30)) * 0xbf58476d1ce4e5b9L;
        value = (value ^ (value >>> 27)) * 0x94d049bb133111ebL;
        return value ^ (value >>> 31);
    }
    static double random(int x, int z, long salt) {
        return (hash(x, z, salt) >>> 11) * 0x1.0p-53;
    }
    static double noise(double x, double z, int scale, long salt) {
        int a = (int) Math.floor(x / scale), b = (int) Math.floor(z / scale);
        double u = smooth(x / scale - a), v = smooth(z / scale - b);
        double p = random(a, b, salt) * (1-u) + random(a+1, b, salt) * u;
        double q = random(a, b+1, salt) * (1-u) + random(a+1, b+1, salt) * u;
        return p * (1-v) + q * v;
    }
    static double segmentDistance(double x, double z, int[] a, int[] b) {
        double dx = b[0]-a[0], dz = b[1]-a[1];
        double t = Math.clamp(((x-a[0])*dx+(z-a[1])*dz) / Math.max(1, dx*dx+dz*dz), 0, 1);
        dx=x-a[0]-t*dx; dz=z-a[1]-t*dz;
        return Math.sqrt(dx*dx+dz*dz);
    }
    static double lineDistance(double x, double z, int[][] points) {
        double distance = Double.POSITIVE_INFINITY;
        for (int i = 1; i < points.length; i++)
            distance = Math.min(distance, segmentDistance(x, z, points[i-1], points[i]));
        return distance;
    }
    static double coastDistance(int x, int z, Island island) {
        boolean inside = false;
        double distance = Double.POSITIVE_INFINITY;
        int[][] p = island.polygon();
        for (int i = 0, j = p.length-1; i < p.length; j=i++) {
            if ((p[i][1] > z) != (p[j][1] > z)
                    && x < (double)(p[j][0]-p[i][0])*(z-p[i][1])/(p[j][1]-p[i][1])+p[i][0]) inside = !inside;
            distance = Math.min(distance, segmentDistance(x, z, p[i], p[j]));
        }
        return inside ? distance : -distance;
    }
    private static boolean near(int x, int z, int[][] points, int margin) {
        int minX=points[0][0], maxX=minX, minZ=points[0][1], maxZ=minZ;
        for(int[] point:points) {
            minX=Math.min(minX,point[0]); maxX=Math.max(maxX,point[0]);
            minZ=Math.min(minZ,point[1]); maxZ=Math.max(maxZ,point[1]);
        }
        return x>=minX-margin && x<=maxX+margin && z>=minZ-margin && z<=maxZ+margin;
    }
    Island island(int x, int z) {
        for (Island island : TerrainData.ISLANDS) if (near(x,z,island.polygon(),0) && coastDistance(x,z,island)>=0) return island;
        return null;
    }
    double rawHeight(int x, int z) {
        double ocean = 34 + 8 * noise(x, z, 400, 1);
        if (Math.abs(x) >= 16384 || Math.abs(z) >= 16384) return ocean;
        double result = ocean;
        for (Island island : TerrainData.ISLANDS) {
            if (!near(x,z,island.polygon(),250)) continue;
            double coast = coastDistance(x, z, island);
            coast += 40*(noise(x,z,110,52)-.5)+15*(noise(x,z,36,53)-.5);
            if (coast < -220) continue;
            double land = 72 + 22 * noise(x, z, 900, 3) + 7 * noise(x, z, 150, 4);
            for (Ridge ridge : island.ridges()) {
                double distance = lineDistance(x, z, ridge.points());
                land += ridge.height() * Math.exp(-distance*distance/(ridge.width()*ridge.width()));
            }
            if (island.style().equals("cliffs")) {
                land += 70;
                // Leave room for trees above Peña without shearing all high ridges off at 288.
                if (land>260) land=260+28*(1-Math.exp((260-land)/28));
            }
            if (island.style().equals("mangrove"))
                land=66+(land-72)*.43+9*(noise(x,z,56,54)-.5);
            double shore = smooth((coast+220)/320);
            double height = ocean * (1-shore) + land * shore;
            for (River river : island.rivers()) {
                if(!near(x,z,river.points(),(int)river.width()+32)) continue;
                double distance = lineDistance(x, z, river.points()) + 8*(noise(x,z,70,55)-.5);
                double channel = smooth((river.width()+24-distance)/24);
                height = height*(1-channel)+(TerrainData.SEA-3)*channel;
            }
            result = Math.max(result, height);
        }
        if (Math.abs(x-8192)>940 || Math.abs(z-3072)>630) return result;
        // A winding floodplain with projecting spurs, steep outer folds and a
        // low lookout west of the herd. Fade into the existing island relief.
        double along=x-8192;
        double across=z-3040 - 39*Math.sin(along/134) - 13*Math.sin(along/63);
        double edge=Math.max(Math.abs(along)/940,Math.abs(across)/570);
        double blend=smooth((1-edge)/.32);
        double shoulder=Math.abs(across)+46*(noise(x,z,123,14)-.5);
        double folds=42+61*noise(x,z,156,15)+14*noise(x,z,37,16);
        double ridge=smooth((shoulder-104)/145)*folds;
        // A wooded spur behind the herd frames the run inside a 12-chunk view.
        // Keep its southern foot outside the chase lane.
        double spur=Math.exp(-square((x-8285)/99.0)-square((z-2904)/61.0));
        ridge+=(45+21*noise(x,z,45,91))*spur*smooth((2990-z)/51.0);
        double hill=13*Math.exp(-square((x-8070)/71.0)-square((z-3078)/93.0));
        double rolling=7*(noise(x,z,130,7)-.5)+2*(noise(x,z,40,9)-.5);
        double run=Math.max(Math.abs(x-8215)-90,Math.abs(z-3010)-65);
        double ground=79+(hill+rolling)*smooth(run/43)+ridge*smooth(run/23);
        return result*(1-blend)+ground*blend;
    }
    private static double square(double n) { return n*n; }

    static double edge(Site s,int x,int z) {
        // Keep water around the basin station. A narrow causeway carries its
        // service path, leaving the two side channels at their natural grade.
        if(s.id().equals("tacano_basin_trail")) {
            int dx=Math.abs(x-s.x()), dz=z-s.z();
            return Math.min(Math.max(dx-24,Math.abs(dz)-19),Math.max(dx-6,Math.abs(dz-43)-36));
        }
        if(s.id().equals("nublar_arrival_falls")) {
            int dx=x-s.x(),dz=z-s.z();
            return Math.min(Math.max(Math.abs(dx)-48,Math.abs(dz+13)-54),
                    Math.max(Math.abs(dx-50)-58,Math.abs(dz-74)-63));
        }
        if(s.id().equals("sorna_forest_falls")) return Math.max(Math.abs(x-s.x()),Math.abs(z-s.z()))-45;
        return Math.max(Math.abs(x-s.x())-s.width()/2.0, Math.abs(z-s.z())-s.depth()/2.0);
    }
    int height(int x, int z) {
        double height=rawHeight(x,z);
        for (Site site : TerrainData.SITES) {
            double distance=edge(site,x,z);
            if(distance>=48) continue;
            if(site.id().equals("sorna_rescue_beach")) {
                double shore=smooth((x-site.x()+5)/67.0);
                double sand=61+5*shore+noise(x,z,20,43);
                // A low spit connects the landing point to dry sand without closing the channel.
                double spit=square((x-site.x()-14)/42.0)+square((z-site.z())/22.0);
                sand=Math.max(sand,61+3.4*smooth((1-spit)*1.5));
                height+=(sand-height)*smooth((48-distance)/68);
                continue;
            }
            if(!builtKind(site.kind()) && !site.id().equals("sorna_forest_falls")) continue;
            double base=site.id().equals("pena_cliff_landing") ? 288 : rawHeight(site.x(),site.z());
            if(site.kind().equals("dock")) {
                int inland=switch(site.id()) {
                    case "sorna_coastal_landing" -> site.z()-z;
                    case "nublar_east_dock" -> site.x()-x;
                    default -> z-site.z();
                };
                int shore=(site.id().equals("nublar_east_dock")?site.width():site.depth())/2;
                double bank=smooth((inland-shore+19)/18.0);
                // The Muerta inlet bends around the east side of the southern landing.
                if(site.id().equals("muerta_mangrove_station")) bank*=smooth((site.x()+24-x)/14.0);
                base=TerrainData.SEA-3+5*bank;
            } else if(site.kind().equals("crane")) {
                // Leave the upstream bend north of the crane at navigable depth.
                base=TerrainData.SEA-3+5*smooth((z-site.z()+36)/17.0);
            } else if(!site.kind().equals("aviary")) base=Math.max(base,TerrainData.SEA+2);
            if(site.id().equals("tacano_basin_trail")) {
                base=TerrainData.SEA+7;
                height+=(base-height)*smooth((21-distance)/21);
            } else height+=(base-height)*smooth((48-distance)/48);
        }
        // A graded ramp rises out of the bay. The unmodified river bank has
        // five-block steps. Blend back into the hill above the first bend.
        if (z>=8998 && z<9190 && x>=-10330 && x<=-10190) {
            double distance = Math.abs(x+10300-Math.min(70,(z-8998)*70.0/122));
            double weight = smooth((27-distance)/21)*smooth((9190-z)/45.0);
            height += (65+84*smooth((z-8998)/145.0)-height)*weight;
        }
        // Ease the three steep approaches within a narrow strip, feathering the cut into the hillside.
        if (x>=7540 && x<=7720 && z>=3090 && z<=3320) {
            height=ramp(height,x,z,0,(x-7540)/180.0,76,166);
        } else if (x>=11510 && x<=11600 && Math.abs(z-6500)<=35) {
            height=ramp(height,x,z,5,(x-11510)/90.0,117,70);
        } else if (z<=-8840 && z>=-9140 && x>=-11240 && x<=-10930) {
            height=ramp(height,x,z,9,(-8840-z)/300.0,222,60);
        } else if (x>=7920 && x<=8310 && z>=3160 && z<=3270) {
            // Level the width of the tour road on the south face of the Gallimimus valley.
            int center=3180+(int)Math.round((x-8090)*(x<8090 ? -120.0/280 : 30.0/320));
            double weight=smooth((14-Math.abs(z-center))/10.0)*smooth(Math.min(x-7920,8310-x)/30.0);
            if (weight>0) height+=(rawHeight(x,center)-height)*weight;
        }
        return (int)Math.round(height);
    }

    private static double ramp(double height,int x,int z,int trail,double t,double start,double end) {
        double distance=lineDistance(x,z,TerrainData.TRAILS[trail]);
        double weight=smooth((28-distance)/23)*smooth(Math.min(t,1-t)*16);
        return height+(start+(end-start)*smooth(t)-height)*weight;
    }

    static int gorgeOffset(int x,int z) {
        return z-2580-(int)Math.round((x-6990)*180.0/370);
    }

    static boolean viaduct(int x,int z) {
        return x>=7230 && x<=7340 && Math.abs(gorgeOffset(x,z))<=3;
    }

    // Road decks do not raise the terrain below them. The arrival trail spans the Nublar gorge.
    static int roadHeight(int x,int z,int ground) {
        int y=Math.max(ground,TerrainData.SEA+1);
        if (viaduct(x,z))
            y=Math.max(y,154-(int)Math.round((x-7230)*15.0/110));
        return y;
    }
    static boolean builtKind(String kind) {
        return switch(kind) {
            case "visitor_center", "gate", "helipad", "raptor_pen", "utility", "dock", "camp",
                    "village", "lab", "aviary", "airstrip", "crane", "rex_breakout", "district" -> true;
            default -> false;
        };
    }
    static boolean actorPad(int x,int z) {
        if(Math.abs(x-8140)<=11 && Math.abs(z-2960)<=11) return true;
        if(x<8204 || x>8288 || z<3014 || z>3052) return false;
        int dx=Math.floorMod(x-8210+12,24)-12;
        int dz=Math.min(Math.abs(z-3020),Math.abs(z-3046));
        return dx*dx+dz*dz<=36;
    }
    // Surface plants and trunks share the same exclusion. The following
    // structure pass can replace the supporting soil or cut an entire ravine.
    boolean reserved(int x,int z,int margin) {
        for(Site s:TerrainData.SITES) {
            // The wildlife crossing and its bank approaches extend off the causeway.
            if (s.id().equals("tacano_basin_trail") && Math.abs(x-s.x())<=28+margin
                    && Math.abs(z-s.z()-35)<=15+margin) return true;
            if(edge(s,x,z)>margin) continue;
            if(builtKind(s.kind()) || s.id().equals("sorna_forest_falls")) return true;
            if((s.kind().equals("nest") || s.id().equals("sorna_crash_route"))
                    && Math.max(Math.abs(x-s.x()),Math.abs(z-s.z()))<=28+margin) return true;
        }
        return false;
    }
    boolean field(int x, int z) {
        int dx=x-8192;
        if(Math.abs(dx)<=760 && Math.abs(z-3072)<=440) {
            if(actorPad(x,z) || (x>=8060 && x<=8420 && z>=2990 && z<=3072)) return true;
            double center=3040+39*Math.sin(dx/134.0)+13*Math.sin(dx/63.0);
            double spur=160*Math.exp(-square((x-8112)/45.0))+63*Math.exp(-square((x-8285)/99.0));
            double width=141+62*noise(x,z,76,57)-Math.max(0,Math.abs(dx)-557)*.92;
            return z>center-width+spur && z<center+width;
        }
        for(Site s:TerrainData.SITES) {
            if(edge(s,x,z)>0 || s.id().equals("sorna_wet_forest")) continue;
            if(s.kind().equals("meadow") || s.kind().equals("grassland") || s.kind().equals("nest"))
                return square(2.0*(x-s.x())/s.width())+square(2.0*(z-s.z())/s.depth())<.78+.22*noise(x,z,52,58);
        }
        return false;
    }
    boolean road(int x, int z) {
        if (viaduct(x,z)) return true;
        double width=Math.max(2.6,2.3+1.4*noise(x,z,9,59));
        for(int[][] trail:TerrainData.TRAILS)
            if(near(x,z,trail,4) && lineDistance(x,z,trail)<width) return true;
        for(Site s:TerrainData.SITES)
            if((s.kind().equals("trail") || s.kind().equals("gate") || s.kind().equals("rex_breakout"))
                    && near(x,z,s.access(),4) && lineDistance(x,z,s.access())<width) return true;
        return false;
    }
}
