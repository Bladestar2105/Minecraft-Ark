package de.ark.jurassic;

import java.util.List;
import java.util.Random;
import org.bukkit.Axis;
import org.bukkit.HeightMap;
import org.bukkit.block.data.Bisected;
import org.bukkit.block.data.Orientable;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Biome;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.type.Leaves;
import org.bukkit.generator.BiomeProvider;
import org.bukkit.generator.ChunkGenerator;
import org.bukkit.generator.WorldInfo;

final class JurassicGenerator extends ChunkGenerator {
    final Terrain terrain = new Terrain();
    GateModel gate;
    private BlockData jungleLeaves,spruceLeaves,mangroveLeaves,oakLeaves,trunk,tallBase,tallTip,cable;

    private static Leaves foliage(Material material) {
        Leaves leaves=(Leaves) material.createBlockData();
        leaves.setPersistent(true);
        return leaves;
    }
    void initialize() {
        gate = new GateModel(terrain);
        jungleLeaves=foliage(Material.JUNGLE_LEAVES);
        spruceLeaves=foliage(Material.SPRUCE_LEAVES);
        oakLeaves=foliage(Material.OAK_LEAVES);
        mangroveLeaves=foliage(Material.MANGROVE_LEAVES);
        Orientable log=(Orientable) Material.DARK_OAK_LOG.createBlockData();
        log.setAxis(Axis.X);
        trunk=log;
        Orientable chain=(Orientable) Material.IRON_CHAIN.createBlockData();
        chain.setAxis(Axis.X);
        cable=chain;
        Bisected grass=(Bisected) Material.TALL_GRASS.createBlockData();
        grass.setHalf(Bisected.Half.BOTTOM);
        tallBase=grass.clone();
        grass.setHalf(Bisected.Half.TOP);
        tallTip=grass;
    }
    int surface(int x,int z,int min,int max) {
        return Math.clamp(terrain.height(x,z),min+2,max-32);
    }

    @Override public void generateNoise(WorldInfo world, Random ignored, int cx, int cz, ChunkData data) {
        int min=data.getMinHeight(), max=data.getMaxHeight();
        for(int z=0;z<16;z++) for(int x=0;x<16;x++) {
            int wx=cx*16+x,wz=cz*16+z,h=surface(wx,wz,min,max);
            data.setBlock(x,min,z,Material.BEDROCK);
            data.setRegion(x,min+1,z,x+1,h-3,z+1,Material.STONE);
            Material surface = h<TerrainData.SEA+4 ? Material.SAND : Material.GRASS_BLOCK;
            data.setRegion(x,h-3,z,x+1,h,z+1,surface==Material.SAND?Material.SAND:Material.DIRT);
            data.setBlock(x,h,z,surface);
            if(h<TerrainData.SEA) data.setRegion(x,h+1,z,x+1,TerrainData.SEA+1,z+1,Material.WATER);
        }
    }
    @Override public void generateSurface(WorldInfo world, Random ignored, int cx, int cz, ChunkData data) {
        Painter p=new Painter(cx,cz,data,jungleLeaves,spruceLeaves);
        int[] roads=null;
        int count=0;
        for(int z=0;z<16;z++) for(int x=0;x<16;x++) {
            int wx=cx*16+x,wz=cz*16+z,h=p.height(terrain,wx,wz);
            if(terrain.road(wx,wz)) {
                if (roads==null) roads=new int[256];
                roads[count++]=(h<<8)|(z<<4)|x;
            } else if(h>TerrainData.SEA+4 && !Terrain.actorPad(wx,wz) && !terrain.reserved(wx,wz,0)
                    && (Math.abs(wx-8192)>2 || Math.abs(wz-3072)>2)) {
                double density=Terrain.random(wx,wz,21);
                boolean field=terrain.field(wx,wz);
                double patch=Terrain.noise(wx,wz,11,22);
                if(field && Math.abs(wx+5000)<550 && Math.abs(wz+4000)<275 && density<.56+.42*patch) {
                    p.block(wx,h+1,wz,tallBase);
                    p.block(wx,h+2,wz,tallTip);
                } else if(density<.09+patch*.47) {
                    Material cover=field ? Material.SHORT_GRASS : Material.FERN;
                    if(field && patch>.76 && density<.05) cover=Material.OXEYE_DAISY;
                    p.block(wx,h+1,wz,cover);
                }
            }
        }
        // Absolute cells reconstruct the whole crown in every intersecting chunk.
        for(int gz=Math.floorDiv(cz*16-9,13);gz<=Math.floorDiv(cz*16+24,13);gz++)
            for(int gx=Math.floorDiv(cx*16-9,13);gx<=Math.floorDiv(cx*16+24,13);gx++)
                tree(p,gx,gz);
        if(Math.abs(cx*16+8-8185)<42 && Math.abs(cz*16+8-3062)<22) fallenTree(p);
        // A neighbouring tree may overhang a steep road. Pave after vegetation but before buildings.
        for (int i=0;i<count;i++) {
            int cell=roads[i];
            pave(p,cx*16+(cell&15),cz*16+((cell>>4)&15),cell>>8);
        }
        for(Terrain.Site site:TerrainData.SITES) {
            if(Math.abs(cx*16+8-site.x())>site.width()/2+24 || Math.abs(cz*16+8-site.z())>site.depth()/2+24) continue;
            Structures.paint(p,terrain,site);
            if (site == gate.site) {
                gate.paint(p);
                for (int side : new int[]{-1,1}) for (int dx=13; dx<26; dx++) {
                    if (dx==19) continue;
                    for (int h : new int[]{2,5,8})
                        p.block(site.x()+side*dx,gate.grade+h,site.z(),cable);
                }
            }
            if (site.id().equals("nublar_brachiosaurus")) lagoonGrove(p,site);
        }
    }

    private static void pave(Painter p,int x,int z,int ground) {
        int y=Terrain.roadHeight(x,z,ground);
        double density=Terrain.random(x,z,21);
        p.box(x,y+1,z,x,y+4,z,Material.AIR);
        if (!Terrain.viaduct(x,z)) {
            p.block(x,y,z,ground<=TerrainData.SEA ? Material.DARK_OAK_PLANKS :
                    density<.28 ? Material.COARSE_DIRT : density<.4 ? Material.ROOTED_DIRT : Material.GRAVEL);
            return;
        }
        // Twin masonry piers, capped timber girders and guardrails outside the five-wide lane.
        int edge=Math.abs(Terrain.gorgeOffset(x,z));
        int span=x%20;
        if (span<=2 && y>ground+3) {
            if (edge==2 || edge==1) p.box(x,ground,z,x,y-3,z,Material.STONE_BRICKS);
            p.block(x,y-2,z,Material.POLISHED_ANDESITE);
        }
        p.block(x,y-1,z,Material.STRIPPED_DARK_OAK_WOOD);
        p.block(x,y,z,Material.DARK_OAK_PLANKS);
        if (edge==3) {
            p.block(x,y+1,z,Material.DARK_OAK_LOG);
            if (span==1) p.block(x,y+2,z,Material.SEA_LANTERN);
        }
    }
    // Keep an open approach from the south and frame the water with a staggered canopy.
    private void lagoonGrove(Painter p, Terrain.Site site) {
        for (int i=0; i<10; i++) {
            int x=site.x()-67+8*i, z=site.z()-32-(int)(Terrain.random(i,0,85)*9);
            if (Math.abs(p.cx*16+8-x)>18 || Math.abs(p.cz*16+8-z)>16) continue;
            int base=p.height(terrain,x,z), top=base+10+(i*7)%11;
            for (int side : new int[]{-1,1}) {
                int h=top-(side==1 ? 0 : 4);
                crown(p,x+3*side,h,z,5,jungleLeaves);
                p.box(x-3,h-1,z,x+3,h-1,z,Material.JUNGLE_LOG);
            }
            p.box(x,base,z,x+1,top,z+1,Material.JUNGLE_LOG);
        }
    }
    private void tree(Painter p,int gx,int gz) {
        int x=gx*13+2+(int)(Terrain.random(gx,gz,31)*9);
        int z=gz*13+2+(int)(Terrain.random(gx,gz,32)*9);
        if(terrain.field(x,z) || terrain.road(x,z)
                || (Math.abs(x-8000)<14 && Math.abs(z-4300)<54)) return;
        Terrain.Island island=terrain.island(x,z);
        if(island==null || Terrain.random(gx,gz,33)<.07+.24*Terrain.noise(x,z,76,37)) return;
        if(terrain.reserved(x,z,8)) return;
        int h=p.height(terrain,x,z);
        boolean mangrove=island.style().equals("mangrove");
        if(h<(mangrove?TerrainData.SEA+1:TerrainData.SEA+5)) return;
        boolean conifer=island.id().equals("sorna") || island.style().equals("cliffs");
        boolean oak=island.style().equals("valleys");
        int length=(conifer?19:mangrove?6:10)+(int)(Terrain.random(gx,gz,34)*(mangrove?6:14));
        Material log=conifer?Material.SPRUCE_LOG:mangrove?Material.MANGROVE_LOG:oak?Material.OAK_LOG:Material.JUNGLE_LOG;
        BlockData leaves=conifer?spruceLeaves:mangrove?mangroveLeaves:oak?oakLeaves:jungleLeaves;
        int top=Math.min(h+length,p.data.getMaxHeight()-5);
        if(mangrove || length>=20) {
            for(int side:new int[]{-1,1}) for(int d=1;d<=2;d++) {
                Material root=mangrove?Material.MANGROVE_ROOTS:log;
                if(!terrain.road(x+d*side,z)) p.box(x+d*side,h-2,z,x+d*side,h+5-2*d,z,root);
                if(!terrain.road(x,z+d*side)) p.box(x,h-2,z+d*side,x,h+5-2*d,z+d*side,root);
            }
        }
        if(conifer) {
            for(int y=0;y<4;y++) crown(p,x,top-y*3,z,2+y,leaves);
        } else {
            crown(p,x,top,z,5,leaves);
            for(int side:new int[]{-1,1}) {
                int branch=top-3-(int)(3*Terrain.random(gx,gz,40+side));
                crown(p,x+3*side,branch+1,z+2*side,4,leaves);
                p.box(x+Math.min(3*side,0),branch,z,x+Math.max(3*side,0),branch,z,log);
            }
        }
        p.box(x,h+1,z,x,top,z,log);
    }

    private static void crown(Painter p,int x,int y,int z,int r,BlockData leaves) {
        for(int dz=-r;dz<=r;dz++) for(int dx=-r;dx<=r;dx++) for(int dy=-2;dy<=2;dy++)
            if(dx*dx+dz*dz+dy*dy*3<=r*r) p.block(x+dx,y+dy,z+dz,leaves);
    }

    private void fallenTree(Painter p) {
        int floor=p.height(terrain,8186,3062);
        // A raised root end leaves a walkable gap and a low sight line to the treeline.
        for(int x=8166;x<=8205;x++) {
            int y=floor+(x<8179?6:x<8183?5:x<8186?4:x<8198?3:2);
            int z=x<8180?3061:x<8195?3062:3063;
            int radius=x<8198?2:1;
            for(int dz=-radius;dz<=radius;dz++) for(int dy=-radius;dy<=radius;dy++)
                if(dy*dy+dz*dz<=radius*radius+1) p.block(x,y+dy,z+dz,trunk);
            if(Terrain.random(x,z,81)<.55) p.block(x,y+radius+1,z,Material.MOSS_CARPET);
        }
        for(int side:new int[]{-1,1}) for(int i=0;i<8;i++) {
            int x=8166-i/2,z=3061+i*side;
            p.box(x,floor+Math.max(1,5-i),z,x,floor+Math.max(1,7-i),z,Material.DARK_OAK_WOOD);
            p.block(8166-i/3,floor+6+i/2,3061+side*(i/2),Material.DARK_OAK_WOOD);
        }
        for(int i=0;i<6;i++) p.block(8192+i/2,floor+3+i/2,3062-i,Material.DARK_OAK_WOOD);
    }

    @Override public int getBaseHeight(WorldInfo w, Random r, int x, int z, HeightMap type) {
        int h=surface(x,z,w.getMinHeight(),w.getMaxHeight());
        return (type==HeightMap.OCEAN_FLOOR || type==HeightMap.OCEAN_FLOOR_WG ? h : Math.max(h,TerrainData.SEA))+1;
    }
    @Override public Location getFixedSpawnLocation(World w, Random r) {
        return new Location(w,8192.5,terrain.height(8192,3072)+1,3072.5);
    }
    @Override public BiomeProvider getDefaultBiomeProvider(WorldInfo info) {
        return new BiomeProvider() {
            @Override public Biome getBiome(WorldInfo world,int x,int y,int z) {
                Terrain.Island i=terrain.island(x,z);
                if(i==null || terrain.height(x,z)<TerrainData.SEA) return Biome.WARM_OCEAN;
                if(terrain.field(x,z)) return Biome.PLAINS;
                return switch(i.style()) {
                    case "mangrove" -> Biome.MANGROVE_SWAMP;
                    case "cliffs" -> Biome.WINDSWEPT_FOREST;
                    case "valleys" -> Biome.FOREST;
                    default -> i.id().equals("sorna")?Biome.OLD_GROWTH_PINE_TAIGA:Biome.JUNGLE;
                };
            }
            @Override public List<Biome> getBiomes(WorldInfo w) {
                return List.of(Biome.WARM_OCEAN,Biome.PLAINS,Biome.MANGROVE_SWAMP,Biome.WINDSWEPT_FOREST,
                        Biome.FOREST,Biome.OLD_GROWTH_PINE_TAIGA,Biome.JUNGLE);
            }
        };
    }
    @Override public boolean shouldGenerateNoise(){return false;}
    @Override public boolean shouldGenerateSurface(){return false;}
    @Override public boolean shouldGenerateCaves(){return false;}
    @Override public boolean shouldGenerateDecorations(){return false;}
    @Override public boolean shouldGenerateMobs(){return false;}
    @Override public boolean shouldGenerateStructures(){return false;}

    static final class Painter {
        final int cx,cz; final ChunkData data;
        final BlockData jungle, spruce;
        Painter(int cx,int cz,ChunkData data){this(cx,cz,data,null,null);}
        Painter(int cx,int cz,ChunkData data,BlockData jungle,BlockData spruce) {
            this.cx=cx;this.cz=cz;this.data=data;this.jungle=jungle;this.spruce=spruce;
        }
        private BlockData persistent(Material m) {
            return m == Material.JUNGLE_LEAVES ? jungle : m == Material.SPRUCE_LEAVES ? spruce : null;
        }
        int height(Terrain t,int x,int z){return Math.clamp(t.height(x,z),data.getMinHeight()+2,data.getMaxHeight()-32);}
        void block(int x,int y,int z,Material m) {
            BlockData leaves=persistent(m);
            if(leaves!=null) { block(x,y,z,leaves); return; }
            if(Math.floorDiv(x,16)==cx && Math.floorDiv(z,16)==cz && y>=data.getMinHeight() && y<data.getMaxHeight())
                data.setBlock(Math.floorMod(x,16),y,Math.floorMod(z,16),m);
        }
        void block(int x,int y,int z,BlockData state) {
            if(Math.floorDiv(x,16)==cx && Math.floorDiv(z,16)==cz && y>=data.getMinHeight() && y<data.getMaxHeight())
                data.setBlock(Math.floorMod(x,16),y,Math.floorMod(z,16),state);
        }
        void box(int x0,int y0,int z0,int x1,int y1,int z1,Material m) {
            int ax=Math.max(x0,cx*16),bx=Math.min(x1,cx*16+15),az=Math.max(z0,cz*16),bz=Math.min(z1,cz*16+15);
            if(ax>bx || az>bz) return;
            BlockData leaves=persistent(m);
            int bottom=Math.max(y0,data.getMinHeight()), limit=Math.min(y1+1,data.getMaxHeight());
            if(bottom>=limit) return;
            if(leaves==null) data.setRegion(ax-cx*16,bottom,az-cz*16,bx-cx*16+1,limit,bz-cz*16+1,m);
            else data.setRegion(ax-cx*16,bottom,az-cz*16,bx-cx*16+1,limit,bz-cz*16+1,leaves);
        }
    }
}
