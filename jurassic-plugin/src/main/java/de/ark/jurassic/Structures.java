package de.ark.jurassic;

import org.bukkit.Material;
import static org.bukkit.Material.*;

/** Original, deterministic sets. Coordinates below are offsets from the registered landmark. */
final class Structures {
    private final JurassicGenerator.Painter p;
    private final int x, y, z;

    private Structures(JurassicGenerator.Painter p, Terrain terrain, Terrain.Site site) {
        this.p = p;
        x = site.x();
        z = site.z();
        int surface = p.height(terrain, x, z);
        y = site.kind().equals("dock") ? Math.max(TerrainData.SEA + 1, surface) : surface;
    }

    static void paint(JurassicGenerator.Painter p, Terrain terrain, Terrain.Site site) {
        if (site.kind().equals("grassland") || site.id().equals("nublar_gallimimus")) return;
        Structures s = new Structures(p, terrain, site);
        switch (site.kind()) {
            case "visitor_center" -> s.visitorCenter();
            case "gate" -> s.gate();
            case "helipad" -> {
                boolean arrival = site.id().equals("nublar_arrival_falls");
                s.landing(arrival);
                if (arrival) s.falls(-36);
            }
            case "river" -> {
                if (site.id().equals("sorna_forest_falls")) s.falls(0);
            }
            case "dock" -> s.pier(site);
            case "raptor_pen" -> s.pen();
            case "utility" -> s.power(site.id().equals("nublar_maintenance"));
            case "rex_breakout" -> s.breakout();
            case "camp" -> s.camp(site.id().equals("sorna_trailer_camp"));
            case "village" -> s.village();
            case "lab" -> s.hatchery();
            case "aviary" -> s.aviary();
            case "airstrip" -> s.airstrip();
            case "crane" -> s.crane();
            case "nest" -> s.nest(terrain, site.id().equals("sorna_rex_family"));
            case "trail" -> {
                if (site.id().equals("nublar_nedry_route")) s.fork(terrain);
                if (site.id().equals("sorna_crash_route")) s.wreck(terrain);
            }
        }
        Details.paint(p, terrain, site);
    }

    private void block(int dx, int dy, int dz, Material m) {
        p.block(x + dx, y + dy, z + dz, m);
    }

    private void box(int a, int b, int c, int d, int e, int f, Material m) {
        p.box(x + a, y + b, z + c, x + d, y + e, z + f, m);
    }

    // Only the columns of this chunk need expensive curved roofs, rock or terrain sampling.
    private int minX(int a) { return Math.max(a, p.cx * 16 - x); }
    private int maxX(int a) { return Math.min(a, p.cx * 16 + 15 - x); }
    private int minZ(int c) { return Math.max(c, p.cz * 16 - z); }
    private int maxZ(int c) { return Math.min(c, p.cz * 16 + 15 - z); }

    private void visitorCenter() {
        // North forecourt with two reflecting pools, a colonnade and a glazed rotunda.
        box(-8,0,-79,8,0,-22,CUT_SANDSTONE);
        box(-33,0,-56,33,0,-22,SMOOTH_SANDSTONE);
        box(-33,1,-56,33,1,-22,AIR);
        for (int side : new int[]{-1,1}) {
            int a = side * 22;
            box(a-7,0,-51,a+7,0,-36,CHISELED_SANDSTONE);
            box(a-6,-1,-50,a+6,-1,-37,PRISMARINE);
            box(a-6,0,-50,a+6,0,-37,WATER);
            for (int i=0;i<3;i++) {
                int k=side*(8+i*6);
                box(k-1,1,-33,k+1,12,-31,CUT_SANDSTONE);
                box(k-1,10,-33,k+1,10,-31,SEA_LANTERN);
            }
            // Wings connect through the enclosed gallery before splitting to the service rooms.
            int wing = side * 50;
            room(wing,30,18,14,9,SMOOTH_SANDSTONE,DARK_OAK_PLANKS);
            room(wing,6,6,11,8,CUT_SANDSTONE,DARK_OAK_PLANKS);
            box(wing-3,1,14,wing+3,5,18,AIR);
            int left = side<0?-50:20, right=side<0?-20:50;
            box(left,0,-5,right,0,5,SMOOTH_SANDSTONE);
            box(left,1,-5,right,7,5,AIR);
            for (int edge : new int[]{-5,5}) {
                box(left,1,edge,right,7,edge,GLASS);
                for (int i=28;i<=42;i+=7) box(side*i,1,edge,side*i,7,edge,DARK_OAK_LOG);
            }
            box(left,8,-5,right,8,5,DARK_OAK_PLANKS);
            box(left,8,0,right,8,0,SEA_LANTERN);
            box(wing-3,1,5,wing+3,6,6,AIR);
        }
        box(-23,13,-35,23,14,-16,DARK_OAK_PLANKS);
        box(-21,15,-34,21,15,-20,PACKED_MUD);
        for (int dx=minX(-31);dx<=maxX(31);dx++) for (int dz=minZ(-31);dz<=maxZ(31);dz++) {
            double r=Math.hypot(dx,dz);
            if (r>31) continue;
            if (r<=27) {
                block(dx,0,dz,r<11?POLISHED_ANDESITE:r<12||r>24?CHISELED_SANDSTONE:SMOOTH_SANDSTONE);
                box(dx,1,dz,dx,13,dz,AIR);
                if (r>25) {
                    box(dx,1,dz,dx,16,dz,SMOOTH_SANDSTONE);
                    if (Math.abs(dx)%7!=0 && Math.abs(dz)%7!=0) box(dx,4,dz,dx,10,dz,GLASS);
                    block(dx,12,dz,SEA_LANTERN);
                }
            }
            // Flared thatch, dark rafters, a clerestory opening and glass lantern.
            int roof=14+(int)((31-r)*.48);
            boolean rafter = Math.abs(Math.sin(8*Math.atan2(dz,dx)))*r<4;
            Material m = r<4 ? GLASS : rafter || r>29 || r<6 ? DARK_OAK_PLANKS : PACKED_MUD;
            block(dx,roof,dz,m);
            if (r>=10 && r<11) box(dx,roof-2,dz,dx,roof,dz,GLASS);
            if (r>=5 && r<6) block(dx,roof-1,dz,SHROOMLIGHT);
        }
        box(-6,1,-28,6,9,-23,AIR);
        for (int side : new int[]{-1,1}) {
            int a=side*26;
            box(a-2,1,-3,a+2,6,3,AIR);
            box(a-3,0,-3,a+3,0,3,SMOOTH_SANDSTONE);
        }
        // Southern laboratory, connected to the public rotunda by a covered corridor.
        room(-5,50,22,14,10,SMOOTH_QUARTZ,DARK_OAK_PLANKS);
        box(-10,0,22,0,0,38,SMOOTH_QUARTZ);
        box(-10,1,24,0,7,37,GLASS);
        box(-9,1,21,-1,6,38,AIR);
        box(-10,8,24,0,8,37,DARK_OAK_PLANKS);
        box(-5,8,24,-5,8,37,SEA_LANTERN);
        for (int d=-20;d<=20;d+=8) {
            block(d,0,-6,SEA_LANTERN);
            block(d,0,12,SEA_LANTERN);
        }
        skeleton();
        visitorWings();
        // Kitchen (+50,+30), control (-50,+30), lab (-5,+50) follow the interior records.
        for(int dx : new int[]{40,57}) {
            box(dx,1,20,dx+2,2,39,IRON_BLOCK);
            for(int dz=22;dz<=38;dz+=4) block(dx,2,dz,SMOKER);
            box(dx,5,20,dx+2,5,39,SMOOTH_QUARTZ);
            box(dx+1,6,28,dx+1,8,30,IRON_BLOCK);
        }
        for(int dx : new int[]{-56,-44}) {
            box(dx,1,20,dx+1,1,39,POLISHED_BLACKSTONE);
            for(int dz=22;dz<=38;dz+=4) {
                block(dx,2,dz,BLACK_CONCRETE);
                block(dx,3,dz,LIME_STAINED_GLASS);
                block(dx+1,3,dz,SEA_LANTERN);
            }
        }
        box(-67,2,21,-67,6,39,BLACK_CONCRETE);
        for(int dz=22;dz<=38;dz+=4) box(-66,3,dz,-66,5,dz+2,CYAN_STAINED_GLASS);
        incubators(-17,50);
        incubators(1,50);
    }

    // Both north wings connect to the existing glass galleries at the side doors.
    private void visitorWings() {
        for (int side : new int[]{-1,1}) {
            int a=70*side, inner=side<0?-70:54;
            room(a,-27,20,16,11,SMOOTH_SANDSTONE,DARK_OAK_PLANKS);
            box(inner,0,-3,inner+16,0,3,CUT_SANDSTONE);
            for (int dz : new int[]{-3,3}) box(inner,1,dz,inner+16,6,dz,GLASS);
            box(inner,7,-3,inner+16,7,3,DARK_OAK_PLANKS);
            box(a-3,0,-11,a+3,0,3,CUT_SANDSTONE);
            for (int dx : new int[]{a-3,a+3}) box(dx,1,-10,dx,6,3,GLASS);
            box(a-3,7,-10,a+3,7,3,DARK_OAK_PLANKS);
            box(inner,1,-2,inner+16,5,2,AIR);
            box(a-2,1,-11,a+2,5,2,AIR);
            for (int i=0;i<3;i++) block(a,7,-i*4,SEA_LANTERN);
        }
        // Auditorium with an amber-lit screen and a double helix across it.
        box(-86,0,-40,-54,0,-15,POLISHED_DEEPSLATE);
        box(-85,1,-41,-55,10,-41,BLACK_CONCRETE);
        box(-83,2,-40,-57,9,-40,YELLOW_TERRACOTTA);
        for (int i=-11;i<=11;i++) {
            int dy=(int)Math.round(3*Math.sin(i*Math.PI/6));
            box(-70+i,6-Math.abs(dy),-39,-70+i,6+Math.abs(dy),-39,ORANGE_STAINED_GLASS);
            block(-70+i,6-dy,-39,SEA_LANTERN);
            block(-70+i,6+dy,-39,LIGHT_BLUE_CONCRETE);
        }
        for (int row=0; row<4; row++) for (int side : new int[]{-1,1}) {
            int dx=-70+side*9, dz=-33+row*4;
            box(dx-5,1,dz,dx+5,1,dz+1,RED_WOOL);
            box(dx-5,2,dz+1,dx+5,2,dz+1,RED_TERRACOTTA);
            for (int offset=-4;offset<=4;offset+=4) block(dx+offset,1,dz,DARK_OAK_SLAB);
        }
        // Dining room with a lit mural, serving counter, banquettes and palm planters.
        box(52,1,-42,88,9,-42,BLUE_TERRACOTTA);
        for (int dx=-17;dx<=17;dx++) {
            int h=4+(int)Math.round(2*Math.cos(dx*.46));
            box(70+dx,1,-41,70+dx,h,-41,GREEN_TERRACOTTA);
            block(70+dx,h+1,-41,LIME_TERRACOTTA);
        }
        box(56,1,-38,84,1,-36,POLISHED_GRANITE);
        for (int dx=58;dx<=82;dx+=6) block(dx,2,-37,CAKE);
        for (int dx : new int[]{58,64,76,82}) for (int dz : new int[]{-29,-20}) {
            box(dx-1,1,dz-1,dx+1,1,dz+1,SMOOTH_QUARTZ);
            for (int side : new int[]{-1,1}) box(dx-1,1,dz+2*side,dx+1,1,dz+2*side,SPRUCE_SLAB);
            box(dx,7,dz,dx,10,dz,DARK_OAK_FENCE);
            block(dx,6,dz,SHROOMLIGHT);
        }
        for (int dx : new int[]{53,87}) for (int dz : new int[]{-33,-16}) {
            box(dx-1,1,dz-1,dx+1,1,dz+1,TERRACOTTA);
            box(dx,2,dz,dx,5,dz,JUNGLE_LOG);
            box(dx-2,6,dz-1,dx+2,6,dz+1,JUNGLE_LEAVES);
            box(dx-1,7,dz-2,dx+1,7,dz+2,JUNGLE_LEAVES);
        }
    }

    private void skeleton() {
        // An arched backbone, tapering tail, paired ribs and open-jawed skull on a low plinth.
        box(-15,1,1,14,1,9,POLISHED_BLACKSTONE);
        for(int i=-12;i<=12;i+=6) block(i,1,1,SEA_LANTERN);
        for (int i=-14;i<=10;i++) {
            int h = i<0 ? 9-(-i)/3 : 9+i/5;
            block(i,h,5,BONE_BLOCK);
            if(i%2==0 && Math.abs(i)<=6) for (int side : new int[]{-1,1}) {
                block(i,h-1,5+side,BONE_BLOCK);
                box(i,h-4,5+side*2,i,h-2,5+side*2,BONE_BLOCK);
                block(i,h-4,5+side,BONE_BLOCK);
            }
        }
        for(int side : new int[]{-1,1}) {
            box(-4,2,5+side*2,-4,6,5+side*2,BONE_BLOCK);
            box(-4,2,5+side*2,-1,2,5+side*2,BONE_BLOCK);
        }
        box(10,10,4,14,11,6,BONE_BLOCK);
        box(10,8,4,13,8,6,BONE_BLOCK);
        box(10,8,5,10,10,5,BONE_BLOCK);
        for (int i : new int[]{-12,9}) box(i,2,5,i,i<0?4:9,5,IRON_BARS);
    }

    private void incubators(int dx,int dz) {
        for(int k=-8;k<=8;k+=8) {
            box(dx,1,dz+k-2,dx+4,1,dz+k+2,SEA_LANTERN);
            box(dx,2,dz+k-2,dx+4,4,dz+k+2,TINTED_GLASS);
            box(dx+1,2,dz+k-1,dx+3,3,dz+k+1,AIR);
            block(dx+2,2,dz+k,TURTLE_EGG);
            box(dx,5,dz+k-2,dx+4,5,dz+k+2,IRON_BLOCK);
        }
    }

    private void room(int a,int c,int rx,int rz,int h,Material wall,Material roof) {
        box(a-rx,0,c-rz,a+rx,0,c+rz,SMOOTH_SANDSTONE);
        box(a-rx,1,c-rz,a+rx,h,c+rz,wall);
        box(a-rx+1,1,c-rz+1,a+rx-1,h-1,c+rz-1,AIR);
        for(int side : new int[]{-1,1}) {
            for(int i=-rx+3;i<rx-3;i+=6) box(a+i,3,c+side*rz,a+i+3,5,c+side*rz,GLASS);
            box(a-2,1,c+side*rz,a+2,4,c+side*rz,AIR);
        }
        for(int i=-rx+3;i<=rx-3;i+=8)
            box(a+i,h,c-rz+2,a+i,h,c+rz-2,SEA_LANTERN);
        for(int i=-rz-1;i<=rz+1;i++) {
            int rise=(rz+1-Math.abs(i))/3;
            box(a-rx-1,h+1+rise,c+i,a+rx+1,h+1+rise,c+i,roof);
        }
    }

    // The model supplies the doors, arch and stonework. Keep the 13-wide lane
    // clear to the threshold, with a guide strip between the two wheel tracks.
    private void gate() {
        for (int dz=-18; dz<=18; dz++) {
            int width = 6 - Math.max(0, Math.abs(dz)-9)/3;
            for (int dx=-width; dx<=width; dx++) {
                Material road = dx==0 ? CUT_SANDSTONE : Math.abs(dx)==2 ? COARSE_DIRT : GRAVEL;
                block(dx,0,dz,road);
            }
        }
        for (int side : new int[]{-1,1}) {
            for (int i=12; i<=26; i+=7) {
                int dx = i*side;
                box(dx,0,0,dx,8,0,DARK_OAK_LOG);
                block(dx,9,0,POLISHED_BLACKSTONE_SLAB);
                for (int y : new int[]{2,5,8}) block(dx,y,0,SMOOTH_BASALT);
            }
            for (int dx=9; dx<=25; dx++) for (int dz=-17; dz<=17; dz++) {
                if (Math.abs(dz)<=5 || Math.abs(dz)+dx<19) continue;
                double n=Terrain.random(side*dx,dz,94);
                if (n<.22) block(side*dx,1,dz,FERN);
                else if (n<.37) block(side*dx,1,dz,MOSSY_COBBLESTONE);
                else if (n<.58) box(side*dx,1,dz,side*dx,n<.47?1:2,dz,JUNGLE_LEAVES);
            }
            palm(side*17,10,side==1?13:10,side);
            palm(side*21,-10,side==1?11:15,-side);
            for (int sign : new int[]{-1,1}) {
                int dx=side*8,dz=sign*9;
                block(dx,1,dz,MOSSY_STONE_BRICKS);
                block(dx,2,dz,LANTERN);
            }
        }
    }

    private void palm(int dx, int dz, int height, int tilt) {
        for (int dy=1; dy<=height; dy++) {
            int offset=dy/5*tilt;
            block(dx+offset,dy,dz,JUNGLE_LOG);
            if (dy%5==0) block(dx+offset-tilt,dy,dz,JUNGLE_LOG);
        }
        int center=dx+height/5*tilt;
        block(center,height+1,dz,JUNGLE_LEAVES);
        for (int ax=-1; ax<=1; ax++) for (int az=-1; az<=1; az++) {
            if (ax==0 && az==0) continue;
            int length=ax*az==0?5:4;
            for (int i=1; i<=length; i++) {
                int y=height+2-Math.abs(i-2);
                block(center+ax*i,y,dz+az*i,JUNGLE_LEAVES);
                if (i<length) block(center+ax*i,y-1,dz+az*i,JUNGLE_LEAVES);
            }
        }
    }

    private void landing(boolean arrival) {
        for(int dx=minX(-23);dx<=maxX(23);dx++) for(int dz=minZ(-23);dz<=maxZ(23);dz++) {
            double r=Math.hypot(dx,dz);
            if (r>23) continue;
            boolean mark=(Math.abs(dx)>=6 && Math.abs(dx)<=9 && Math.abs(dz)<=13)
                    || (Math.abs(dz)<=1 && Math.abs(dx)<=9);
            block(dx,0,dz,mark || r>=19 && r<20 ? WHITE_CONCRETE :
                    r>=22 ? arrival ? POLISHED_ANDESITE:ORANGE_CONCRETE : SMOOTH_STONE);
            block(dx,1,dz,AIR);
        }
        for(int sign : new int[]{-1,1}) {
            block(21*sign,0,0,SEA_LANTERN);
            block(0,0,21*sign,SEA_LANTERN);
        }
        if(arrival) {
            for(int dz=23;dz<=130;dz++) {
                int dx=(dz-23)*100/107;
                box(dx-3,0,dz,dx+3,0,dz,GRAVEL);
                box(dx-3,1,dz,dx+3,1,dz,AIR);
            }
        } else {
            // Peña's small emergency pad has a striped wind mast and an open south approach.
            box(-24,1,14,-24,13,14,IRON_BARS);
            for(int i=0;i<9;i++)
                block(-24+i,13-i/4,14,i%3==0?WHITE_WOOL:ORANGE_WOOL);
            box(-2,0,23,2,0,49,COARSE_DIRT);
        }
    }

    private void falls(int plane) {
        // A water curtain above a scooped pool, with a notched rock escarpment behind.
        for (int dx=minX(-42);dx<=maxX(34);dx++) for (int dz=minZ(plane-26);dz<=maxZ(plane+32);dz++) {
            int i=dx+12, j=dz-plane;
            double f=Terrain.noise(x+dx,z+dz,7,51);
            double distance=Math.hypot(i/30.0,(j+9)/17.0);
            double pool=Math.hypot(i/18.0,(j-6)/6.7);
            if (j>=0 && pool<1.04+f*.08) {
                box(dx,-4,dz,dx,-3,dz,TUFF);
                box(dx,-2,dz,dx,0,dz,WATER);
                block(dx,1,dz,AIR);
            }
            if (Math.abs(i)<=3 && j==0) {
                box(dx,0,dz,dx,18,dz,WATER);
            } else if (j<0 && distance<1.15 || Math.abs(i)>3 && distance<.94) {
                int h=(int)(29*(1.17-distance)+6*f);
                if (Math.abs(i)<=5 && j>=-3) h=Math.max(19,h);
                h=Math.clamp(h,1,29);
                if (h>1) box(dx,1,dz,dx,h-1,dz,f<.4?TUFF:ANDESITE);
                block(dx,h,dz,f<.27?MOSSY_COBBLESTONE:MOSS_BLOCK);
            }
        }
        // Moisten the lip, preserving stone shoulders on both sides.
        box(-15,18,plane-3,-9,18,plane-1,WATER);
        box(-15,19,plane-3,-9,29,plane-1,AIR);
    }

    private void pier(Terrain.Site site) {
        boolean west=site.id().equals("nublar_east_dock");
        boolean north=site.id().equals("sorna_coastal_landing");
        int length=site.depth()/2;
        int a=west?-site.width()/2:-4;
        box(a,0,north?-length:-4,4,0,north||west?4:length,OAK_PLANKS);
        box(-24,0,-4,24,0,4,OAK_PLANKS);
        box(-24,0,-26,-20,0,2,OAK_PLANKS);
        box(20,0,-26,24,0,2,OAK_PLANKS);
        for(int side:new int[]{-1,1}) for(int d=-26;d<=4;d+=10) {
            box(side*24,-8,d,side*24,2,d,DARK_OAK_LOG);
            block(side*24,3,d,SEA_LANTERN);
        }
        if (site.id().equals("sorna_river_dock")) {
            // A moored workboat beside the eastern finger pier.
            for(int dz=-20;dz<=-6;dz++) {
                int w=Math.min(3,dz+21);
                box(15-w,-1,dz,15+w,-1,dz,SPRUCE_PLANKS);
                block(15-w,0,dz,RED_TERRACOTTA);
                block(15+w,0,dz,RED_TERRACOTTA);
            }
            box(12,0,-6,18,0,-6,RED_TERRACOTTA);
            box(14,0,-20,16,0,-20,RED_TERRACOTTA);
            box(13,0,-13,17,0,-10,WHITE_CONCRETE);
            box(13,1,-13,17,2,-10,GLASS);
            box(12,3,-14,18,3,-9,IRON_BLOCK);
        }
        // Weather shelter and instrument hut vary with the type of anchorage.
        if(site.id().equals("muerta_mangrove_station")) {
            room(12,13,7,8,7,MANGROVE_PLANKS,OXIDIZED_CUT_COPPER);
            box(8,0,3,16,0,5,OAK_PLANKS);
            for(int dx:new int[]{5,19}) for(int dz:new int[]{5,21})
                box(dx,-7,dz,dx,0,dz,MANGROVE_LOG);
            box(16,1,9,17,2,17,SMOOTH_STONE);
            block(17,3,11,REDSTONE_LAMP);
        } else {
            for(int dx:new int[]{7,17}) for(int dz:new int[]{-3,3})
                box(dx,1,dz,dx,6,dz,DARK_OAK_LOG);
            box(6,7,-4,18,7,4,site.id().equals("matanceros_bay")?BAMBOO_MOSAIC:WEATHERED_CUT_COPPER);
            box(8,1,2,10,2,3,BARREL);
        }
    }

    private void breakout() {
        box(-7,0,-85,7,0,85,GRAY_CONCRETE);
        box(-7,1,-85,7,1,85,AIR);
        for(int dz=-80;dz<=80;dz+=10) {
            box(0,0,dz,0,0,dz+4,YELLOW_CONCRETE);
            if (Math.abs(dz)<20) continue;
            box(12,1,dz,13,11,dz+1,POLISHED_ANDESITE);
            block(12,12,dz,REDSTONE_BLOCK);
            if (dz!=80 && dz!=-20)
                for(int h=2;h<=10;h+=2) box(12,h,dz,12,h,dz+10,IRON_BARS);
        }
        // Broken rail, tyre ruts and a sloping drainage cut, open at both ends.
        for(int i=0;i<12;i++) block(12-i/3,10-i*3/4,-19+i,IRON_BARS);
        for(int dz=minZ(-54);dz<=maxZ(54);dz++) {
            int depth=Math.min(12,(54-Math.abs(dz))/2);
            for(int dx=minX(14);dx<=maxX(50);dx++) {
                int cut=Math.min(depth,Math.min(dx-14,50-dx));
                block(dx,-cut,dz,cut<3?COARSE_DIRT:MOSSY_COBBLESTONE);
                box(dx,1-cut,dz,dx,1,dz,AIR);
            }
        }
        box(-24,0,-9,-10,0,9,COARSE_DIRT);
        room(-17,0,5,6,6,CUT_SANDSTONE,WEATHERED_CUT_COPPER);
    }

    private void pen() {
        // Perimeter service walk with an open inspection gate and a stair up the west side.
        box(-5,0,20,5,0,40,COARSE_DIRT);
        for(int side : new int[]{-1,1}) {
            int a=side*28, c=side*22;
            box(a-1,1,-22,a+1,7,22,POLISHED_ANDESITE);
            box(-28,1,c-1,28,7,c+1,POLISHED_ANDESITE);
            box(a,8,-22,a,13,22,IRON_BARS);
            box(-28,8,c,28,13,c,IRON_BARS);
            box(a-2,8,-24,a+2,8,24,DARK_OAK_PLANKS);
            box(-28,8,c-2,28,8,c+2,DARK_OAK_PLANKS);
            for (int i=-21;i<=21;i+=7) {
                box(a,1,i,a,14,i,STONE_BRICKS);
                box(i,1,c,i,14,c,STONE_BRICKS);
                block(a,15,i,SEA_LANTERN);
                block(i,15,c,SEA_LANTERN);
            }
        }
        box(-3,1,20,3,6,24,AIR);
        for(int i=1;i<=8;i++) box(-30,1,32-i,-26,i,32-i,STONE_BRICKS);
        box(-8,0,-6,8,0,5,MOSS_BLOCK);
        box(-6,0,-4,5,0,3,WATER);
    }

    private void power(boolean maintenance) {
        box(-4,0,14,4,0,69,GRAVEL);
        room(0,0,maintenance?25:12,14,10,maintenance?GRAY_CONCRETE:MUD_BRICKS,OXIDIZED_CUT_COPPER);
        for(int side : new int[]{-1,1}) {
            int a=side*(maintenance?16:7);
            for(int i=-8;i<=8;i+=8) {
                box(a-2,1,i-2,a+2,4,i+2,IRON_BLOCK);
                box(a,1,i-2,a,5,i+2,BLACK_CONCRETE);
                block(a,3,i+3,REDSTONE_LAMP);
                block(a,2,i+3,REDSTONE_BLOCK);
            }
            if (maintenance) {
                box(a-1,4,7,a+1,21,9,BRICKS);
                box(a-1,22,7,a+1,23,9,POLISHED_BLACKSTONE);
            }
        }
        if (!maintenance) mast(17,-4);
    }

    private void mast(int a,int c) {
        box(a,1,c,a,27,c,IRON_BARS);
        for(int h=8;h<=24;h+=8) box(a-4,h,c,a+4,h,c,IRON_BLOCK);
        block(a,28,c,REDSTONE_BLOCK);
    }

    private void camp(boolean trailers) {
        box(-4,0,-26,4,0,trailers?84:119,COARSE_DIRT);
        for (int side : new int[]{-1,1}) {
            if (trailers) {
                // A pair of mobile field stations linked through a glass neck.
                int c=side*16;
                room(0,c,6,11,7,WHITE_CONCRETE,IRON_BLOCK);
                for(int wheel : new int[]{-7,7}) {
                    box(-7,1,c+wheel-1,-7,3,c+wheel+1,BLACK_CONCRETE);
                    box(7,1,c+wheel-1,7,3,c+wheel+1,BLACK_CONCRETE);
                }
                box(-5,1,c-7,-4,2,c+7,SMOOTH_STONE);
                box(4,1,c-7,5,1,c+7,BARREL);
            } else {
                for(int c=-25;c<=25;c+=25) {
                    int a=side*21;
                    box(a-8,0,c-8,a+8,0,c+8,SPRUCE_PLANKS);
                    for(int i=-8;i<=8;i++) {
                        int h=9-Math.abs(i);
                        box(a+i,h,c-9,a+i,h,c+9,i==0?BROWN_WOOL:GREEN_WOOL);
                    }
                    box(a,1,c-8,a,8,c-8,SPRUCE_LOG);
                    box(a,1,c+8,a,8,c+8,SPRUCE_LOG);
                    box(a+3,1,c-5,a+4,1,c+5,BARREL);
                    block(a,8,c,SHROOMLIGHT);
                }
            }
        }
        if (trailers) {
            box(-3,1,-4,3,5,4,GLASS);
            box(-2,1,-4,2,4,4,AIR);
            mast(10,-11);
            // The trailers sit four blocks back from a steep, irregular basalt ravine.
            for(int dx=minX(-86);dx<=maxX(86);dx++) for(int dz=minZ(-82);dz<=maxZ(-31);dz++) {
                int edge=Math.min(86-Math.abs(dx),Math.min(82+dz,(-31-dz)*5));
                int drop=Math.min(30,edge)-(int)(Terrain.noise(x+dx,z+dz,9,83)*5);
                if (drop<1) continue;
                box(dx,-drop,dz,dx,1,dz,AIR);
                block(dx,-drop,dz,drop>20?BASALT:TUFF);
                if (drop>=25) box(dx,-drop+1,dz,dx,-24,dz,WATER);
            }
        } else {
            box(-7,0,-7,7,0,7,GRAVEL);
            block(-5,1,0,CAMPFIRE);
        }
    }

    private void village() {
        box(-6,0,-80,6,0,174,CRACKED_STONE_BRICKS);
        for (int c=-60;c<=60;c+=40) {
            box(-72,0,c+15,72,0,c+20,COARSE_DIRT);
            for(int side : new int[]{-1,1}) for(int d : new int[]{30,70}) {
                int a=side*d;
                room(a,c,15,14,8,side==1?BRICKS:LIGHT_GRAY_CONCRETE,WEATHERED_CUT_COPPER);
                box(a-12,1,c-10,a-11,1,c+10,SPRUCE_PLANKS);
                box(a+5,1,c-11,a+10,2,c-6,BARREL);
                box(a-15,1,c,a-14,4,c+2,MOSSY_STONE_BRICKS);
            }
        }
        mast(12,2);
        box(12,10,0,19,10,4,IRON_BLOCK);
        box(19,1,0,19,10,4,IRON_BARS);
    }

    private void hatchery() {
        box(-5,0,30,5,0,99,MOSSY_COBBLESTONE);
        room(0,0,48,32,14,LIGHT_GRAY_CONCRETE,OXIDIZED_CUT_COPPER);
        for(int side : new int[]{-1,1}) {
            for(int dx : new int[]{-36,-16,10,30}) incubators(dx,side*15);
            for(int dz=-24;dz<=24;dz+=8) {
                box(side*46,1,dz-1,side*46,13,dz+1,IRON_BLOCK);
                box(side*45,1,dz,side*45,3,dz+2,MOSSY_COBBLESTONE);
            }
        }
        // A collapsed skylight with daylight and patches of moss below.
        box(22,13,-24,36,26,-9,AIR);
        box(25,1,-18,29,2,-14,MOSS_BLOCK);
        box(30,1,-18,34,3,-14,CRACKED_STONE_BRICKS);
    }

    private void aviary() {
        // A ribbed mesh canopy and an elevated walk between the two recorded entries.
        for(int dx=minX(-168);dx<=maxX(168);dx++) for(int dz=minZ(-117);dz<=maxZ(117);dz++) {
            double r=Math.hypot(dx/168.0,dz/117.0);
            if(r>1) continue;
            int h=12+(int)(52*(1-r*r));
            // The river bends at the site; keep both eastern passages clear for boats.
            boolean channel=dx>0 && (Math.abs(dz+dx)<=11 || Math.abs(dz-dx*5/7)<=11);
            if (r>.99) box(dx,channel?10:0,dz,dx,h,dz,IRON_BARS);
            boolean rib=dx%28==0 || dz%20==0;
            if(rib || dx%4==0 || dz%4==0)
                box(dx,h-1,dz,dx,h,dz,rib?POLISHED_ANDESITE:IRON_BARS);
            if(dx%56==0 && Math.abs(dz)%40==0 && r>.6)
                box(dx,channel?10:0,dz,dx,h,dz,POLISHED_ANDESITE);
        }
        int base=Math.max(0,TerrainData.SEA+1-y);
        for(int dx=minX(-200);dx<=maxX(200);dx++) {
            int dz=-dx*3/4;
            int h=Math.min(24,base+(200-Math.abs(dx))/2);
            box(dx,h,dz-4,dx,h,dz+4,DARK_OAK_PLANKS);
            box(dx,h+1,dz-4,dx,h+6,dz+4,AIR);
            for (int side : new int[]{-1,1}) {
                int edge=dz+side*4;
                block(dx,h+1,edge,IRON_BARS);
                if (dx%20==0) {
                    box(dx,0,edge,dx,h+2,edge,STRIPPED_DARK_OAK_LOG);
                    block(dx,h+3,edge,SEA_LANTERN);
                }
            }
        }
        // The eastern end opens onto deep water. Give boats a berth beside the walkway.
        box(201,base,-152,214,base,-148,DARK_OAK_PLANKS);
        box(212,base,-158,216,base,-142,OAK_PLANKS);
        for (int dz : new int[]{-158,-142}) {
            box(212,0,dz,212,base+2,dz,STRIPPED_DARK_OAK_LOG);
            block(212,base+3,dz,SEA_LANTERN);
        }
        for (int dx : new int[]{204,210}) {
            for (int dz : new int[]{-152,-148}) box(dx,0,dz,dx,base+1,dz,STRIPPED_DARK_OAK_LOG);
        }
    }

    private void airstrip() {
        box(-22,0,-320,22,0,320,GRAY_CONCRETE);
        box(-22,1,-320,22,1,320,AIR);
        for(int side : new int[]{-1,1}) {
            box(20*side,0,-320,20*side,0,320,WHITE_CONCRETE);
            for(int dz=-320;dz<=320;dz+=20) block(21*side,0,dz,SEA_LANTERN);
            for(int dx=-15;dx<=15;dx+=5)
                box(dx,0,side*300-8,dx+2,0,side*300+8,WHITE_CONCRETE);
        }
        for(int dz=-280;dz<=280;dz+=20) box(-1,0,dz,1,0,dz+9,WHITE_CONCRETE);
        room(39,-220,13,22,11,LIGHT_GRAY_CONCRETE,WEATHERED_CUT_COPPER);
        box(25,1,-232,27,9,-208,AIR);
        box(23,0,-232,26,0,-208,SMOOTH_STONE);
        mast(33,-188);
    }

    private void crane() {
        box(-9,0,-8,9,0,50,STONE_BRICKS);
        box(-6,1,-6,6,3,6,GRAY_CONCRETE);
        for(int a:new int[]{-4,4}) for(int c:new int[]{-4,4}) box(a,4,c,a,24,c,YELLOW_CONCRETE);
        for(int h=5;h<=24;h+=6) {
            box(-4,h,-4,4,h,-4,YELLOW_CONCRETE);
            box(-4,h,4,4,h,4,YELLOW_CONCRETE);
        }
        box(-14,25,-2,34,27,2,YELLOW_CONCRETE);
        box(-14,20,-2,-10,24,2,GRAY_CONCRETE);
        box(31,8,0,31,24,0,IRON_BARS);
        box(29,7,-2,33,10,2,STRIPPED_SPRUCE_WOOD);
        block(0,28,0,REDSTONE_BLOCK);
    }

    private void nest(Terrain terrain, boolean rex) {
        // Follow the forest ground without forming a platform across the whole site.
        if(rex) {
            mound(terrain,0,0,12);
        } else {
            mound(terrain,0,0,7);
            mound(terrain,-18,-9,6);
            mound(terrain,14,-19,8);
        }
    }

    private void mound(Terrain terrain,int a,int c,int r) {
        for(int dx=minX(a-r);dx<=maxX(a+r);dx++) for(int dz=minZ(c-r);dz<=maxZ(c+r);dz++) {
            double d=Math.hypot(dx-a,dz-c);
            if(d>r) continue;
            int h=p.height(terrain,x+dx,z+dz)-y;
            block(dx,h,dz,BROWN_TERRACOTTA);
            if (d>=r-2 && (dz<c || Math.abs(dx-a)>2)) {
                box(dx,h+1,dz,dx,h+(r>8?3:2),dz,ROOTED_DIRT);
            } else if (d<r-3 && (dx-a)%3==0 && (dz-c)%3==0) {
                block(dx,h+1,dz,TURTLE_EGG);
            }
        }
    }

    private void fork(Terrain terrain) {
        for(int dx=minX(0);dx<=maxX(115);dx++) for(int i=-3;i<=3;i++) {
            int dz=i-dx*2/3, h=p.height(terrain,x+dx,z+dz)-y;
            block(dx,h,dz,MUD);
            block(dx,h+1,dz,AIR);
        }
        int h=p.height(terrain,x+18,z)-y;
        box(18,h+1,0,18,h+8,0,SPRUCE_LOG);
        box(13,h+3,1,23,h+7,1,YELLOW_CONCRETE);
        box(14,h+5,2,22,h+5,2,BLACK_CONCRETE);
        for(int i=1;i<=2;i++) for(int side : new int[]{-1,1})
            block(22-i,h+5+side*i,2,BLACK_CONCRETE);
    }

    private void wreck(Terrain terrain) {
        // Tilted, broken wing on the forest floor with an open, hollow tail section.
        for(int dx=minX(-26);dx<=maxX(26);dx++) for(int dz=minZ(-4);dz<=maxZ(4);dz++) {
            int h=p.height(terrain,x+dx,z+dz)-y;
            if (Math.abs(dx)<4 || dx>8 && dz>1) continue;
            box(dx,h,dz,dx,h+Math.abs(dx)/7,dz,dx%14==0?RED_CONCRETE:LIGHT_GRAY_CONCRETE);
        }
        for(int dz=-18;dz<=5;dz++) {
            int h=p.height(terrain,x,z+dz)-y;
            box(-3,h,dz,3,h+6,dz,WHITE_CONCRETE);
            box(-2,h+1,dz,2,h+5,dz,AIR);
            if(dz%3==0) for(int side : new int[]{-1,1}) block(3*side,h+3,dz,GRAY_STAINED_GLASS);
            if(dz<-10) box(0,h+7,dz,0,h-4-dz,dz,RED_CONCRETE);
        }
    }
}
