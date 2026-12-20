package de.ark.jurassic;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.bukkit.Color;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.entity.Display;
import org.bukkit.entity.TextDisplay;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;
import org.joml.Matrix4f;

/** Two vehicles share one timetable and only run in the explicitly opened park. */
final class TourCar {
    private static final int BOARDING_TICKS = 400;
    private static final int CAPACITY = 4;
    private final ArkJurassic plugin;
    private final World world;
    private final Terrain terrain;
    private final TourRoute route = new TourRoute();
    private final Vehicle[] cars = {new Vehicle(4),new Vehicle(5)};
    private final BukkitTask task;
    private double distance;
    private int boarding, waitTicks, idleTicks;
    private Method handle, move, sit;

    TourCar(ArkJurassic plugin, World world, Terrain terrain) {
        this.plugin=plugin;
        this.world=world;
        this.terrain=terrain;
        task=plugin.getServer().getScheduler().runTaskTimer(plugin,this::tick,1,1);
    }

    private record Passenger(Player player, BlockDisplay mount) {
        boolean aboard(World world) {
            return player.isOnline() && !player.isDead() && player.getWorld()==world
                    && player.getGameMode()!=GameMode.SPECTATOR && mount.isValid() && mount.getWorld()==world
                    && player.getVehicle()==mount && !player.getCurrentInput().isSneak();
        }
        void leave(String message) {
            mount.remove();
            if (player.isOnline()) player.sendMessage(message);
        }
    }

    static Location seat(Location at, int index) {
        // Paper 26.3 places the rider's feet .6 below an invisible marker.
        double side=index%2==0 ? -.51 : .51;
        double yaw=Math.toRadians(at.getYaw()), pitch=Math.toRadians(at.getPitch());
        double row=index<2 ? .52 : -.83;
        double forward=row*Math.cos(pitch)+.74*Math.sin(pitch);
        return at.clone().add(side*Math.cos(yaw)-forward*Math.sin(yaw),
                .60+.74*Math.cos(pitch)-row*Math.sin(pitch), side*Math.sin(yaw)+forward*Math.cos(yaw));
    }

    private final class Vehicle {
        final int number;
        final List<Display> body=new ArrayList<>();
        final Passenger[] passengers=new Passenger[CAPACITY];

        Vehicle(int number) { this.number=number; }

        int occupied() {
            int count=0;
            for (Passenger p: passengers) if (p!=null) count++;
            return count;
        }

        void park(Location at) {
            for (TourCarModel.Part part: TourCarModel.PARTS) {
                BlockDisplay panel=world.spawn(at,BlockDisplay.class, display -> {
                    prepare(display);
                    display.setBlock(part.material().createBlockData());
                    display.setTransformationMatrix(new Matrix4f()
                        .translate((float)(part.x()-part.width()/2), (float)(part.y()-part.height()/2),
                                   (float)(part.z()-part.length()/2))
                        .scale((float)part.width(),(float)part.height(),(float)part.length()));
                });
                body.add(panel);
            }
            for (int side: new int[]{-1,1}) {
                body.add(world.spawn(at,TextDisplay.class, plate -> {
                    prepare(plate);
                    if (side==1) plate.addScoreboardTag("ark_tour_car");
                    plate.text(net.kyori.adventure.text.Component.text("0"+number,net.kyori.adventure.text.format.NamedTextColor.BLACK));
                    plate.setBackgroundColor(Color.fromARGB(0));
                    plate.setTransformationMatrix(new Matrix4f().translate(side*1.049f,1.04f,.42f)
                            .rotateY(side*(float)Math.PI/2).scale(1.05f));
                }));
            }
            if (!valid()) throw new IllegalStateException("Tour display unavailable");
        }

        void prepare(Display panel) {
            panel.setPersistent(false);
            panel.addScoreboardTag("ark_tour_part");
            panel.setTeleportDuration(3);
            // The common pivot can dip into the road on slopes. Use sky light for the
            // outdoor body so the whole car doesn't turn black between wheel heights.
            panel.setBrightness(new Display.Brightness(0,15));
        }

        boolean valid() {
            for (Display panel: body) if (!panel.isValid() || panel.getWorld()!=world) return false;
            return !body.isEmpty();
        }

        void board(Player player, Location at) throws ReflectiveOperationException {
            int index=0;
            while (passengers[index]!=null) index++;
            if (handle==null) {
                // Same native passenger movement as ArkDinos' second seat.
                Class<?> entity=Class.forName("net.minecraft.world.entity.Entity");
                move=entity.getMethod("setPos", double.class, double.class, double.class);
                sit=entity.getMethod("positionRider", entity);
                handle=Class.forName("org.bukkit.craftbukkit.entity.CraftEntity").getMethod("getHandle");
            }
            // Use the same entity type and interpolation for the seats and the body.
            BlockDisplay mount=world.spawn(seat(at,index), BlockDisplay.class, stand -> {
                stand.setBlock(Material.AIR.createBlockData());
                stand.setTeleportDuration(3);
                stand.setInvulnerable(true);
                stand.setPersistent(false);
                stand.setSilent(true);
                stand.addScoreboardTag("ark_tour_seat");
            });
            passengers[index]=new Passenger(player,mount);
            if (!mount.isValid() || !mount.addPassenger(player)) {
                exit(index,"Dieser Platz ist nicht verfügbar.");
                return;
            }
            if (riders()==1) boarding=BOARDING_TICKS;
            player.sendMessage("Wagen 0"+number+" · Platz "+(index+1)+" · Abfahrt in "+((boarding+19)/20)
                    +" Sekunden. Schleichen oder /parktour stop zum Aussteigen.");
        }

        void advance(Location at) throws ReflectiveOperationException {
            // Track each display at its real position, even across chunk boundaries.
            for (Display panel: body) {
                move.invoke(handle.invoke(panel),at.getX(),at.getY(),at.getZ());
                if (panel.getYaw()!=at.getYaw() || panel.getPitch()!=at.getPitch())
                    panel.setRotation(at.getYaw(),at.getPitch());
            }
            for (int i=0;i<CAPACITY;i++) {
                Passenger p=passengers[i];
                if (p==null) continue;
                Location point=seat(at,i);
                Object marker=handle.invoke(p.mount);
                move.invoke(marker,point.getX(),point.getY(),point.getZ());
                sit.invoke(marker,handle.invoke(p.player));
                p.player.setFallDistance(0);
            }
        }

        void exit(int i, String message) {
            Passenger rider=passengers[i];
            passengers[i]=null;
            rider.leave(message);
        }

        void remove(String message) {
            for (int i=0;i<CAPACITY;i++) if (passengers[i]!=null) exit(i,message);
            for (Display panel: body) panel.remove();
            body.clear();
        }
    }

    private int riders() { return cars[0].occupied()+cars[1].occupied(); }

    Map<String,Object> status() {
        int count=riders();
        boolean parked=!cars[0].body.isEmpty();
        return Map.of("active",count>0,"blocks",distance,"length",route.length()+TourRoute.GAP,
                "parts",cars[0].body.size()+cars[1].body.size(),"riders",count,"cars",parked?2:0,
                "seats",List.of(cars[0].occupied(),cars[1].occupied()),"boarding_ticks",boarding,
                "state",!parked?"idle":boarding>0?"boarding":distance>0?"driving":"parked");
    }

    void command(Player player, String action) {
        for (Vehicle car: cars) for (int i=0;i<CAPACITY;i++) {
            if (car.passengers[i]==null || car.passengers[i].player!=player) continue;
            if (action.equals("stop")) {
                car.exit(i,"Rundfahrt beendet.");
                if (riders()==0) reset("Rundfahrt beendet.");
            } else player.sendMessage("Du sitzt bereits in Wagen 0"+car.number+".");
            return;
        }
        if (action.equals("stop")) {
            player.sendMessage("Du bist nicht auf Rundfahrt.");
            return;
        }
        if (distance>0) {
            player.sendMessage("Die Wagen sind unterwegs. "+(int)distance+" / "+(int)(route.length()+TourRoute.GAP)+" m");
            return;
        }
        Location feet=player.getLocation();
        Location front=position(0), back=position(-TourRoute.GAP);
        boolean second=action.equals("5") || (action.equals("start") && player.getWorld()==world
                && feet.distanceSquared(back)<feet.distanceSquared(front));
        Location at=second?back:front;
        Vehicle car=cars[second?1:0];
        if (player.getWorld()!=world || feet.distanceSquared(at)>25 || Math.abs(feet.getY()-at.getY())>.5) {
            player.sendMessage("Einstieg vor dem Besucherzentrum auf Nublar bei X "+front.getBlockX()
                    +", Z "+front.getBlockZ()+" (04) oder "+back.getBlockZ()+" (05).");
            return;
        }
        if (car.occupied()==CAPACITY) {
            player.sendMessage("Wagen 0"+car.number+" ist voll.");
            return;
        }
        if (player.isInsideVehicle() || !player.getPassengers().isEmpty() || player.isDead()
                || player.isSneaking() || player.isGliding() || player.isFlying()
                || player.getGameMode()==GameMode.SPECTATOR || !feet.getBlock().isPassable()
                || !roadBed(feet.subtract(0,.1,0).getBlock().getType())) {
            player.sendMessage("Stell dich zum Einsteigen auf die Straße.");
            return;
        }
        try {
            if (!clear(front) || !clear(back)) {
                player.sendMessage("Einstieg blockiert. Bitte die Fahrbahn freihalten.");
                return;
            }
            if (cars[0].body.isEmpty()) park(front,back);
            car.board(player,at);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError error) {
            fail(error);
        }
    }

    private void park(Location front, Location back) {
        cars[0].park(front);
        cars[1].park(back);
    }

    private int surface(int x, int z) {
        return Terrain.roadHeight(x,z,terrain.height(x,z));
    }

    private int floor(TourRoute.Point p) { return surface((int)Math.floor(p.x()), (int)Math.floor(p.z())); }

    private Location position(double at) {
        TourRoute.Point point=route.at(at), ahead=route.at(at+2), behind=route.at(at-2);
        double front=floor(ahead), rear=floor(behind);
        double y=(front+2*floor(point)+rear)/4 + 1;
        float heading=(float)Math.toDegrees(Math.atan2(behind.x()-ahead.x(), ahead.z()-behind.z()));
        float slope=(float)Math.toDegrees(Math.atan2(rear-front, 4));
        return new Location(world,point.x(),y,point.z(),heading,slope);
    }

    private boolean loaded(Location at) {
        for (int x : new int[]{at.getBlockX()-3,at.getBlockX()+3})
            for (int z : new int[]{at.getBlockZ()-3,at.getBlockZ()+3})
                if (!world.isChunkLoaded(x>>4,z>>4)) return false;
        return true;
    }

    static boolean roadBed(Material base) {
        return switch (base) {
            case GRAVEL, COARSE_DIRT, ROOTED_DIRT, GRASS_BLOCK, DIRT, CUT_SANDSTONE, DARK_OAK_PLANKS -> true;
            default -> false;
        };
    }

    // Include a block's half diagonal around the 2.44 by 4.46 body. Never clear a player's build.
    private boolean clear(Location at) {
        if (!loaded(at)) return false;
        double angle=Math.toRadians(at.getYaw()), sin=Math.sin(angle), cos=Math.cos(angle);
        for (int x=at.getBlockX()-3;x<=at.getBlockX()+3;x++) {
            for (int z=at.getBlockZ()-3;z<=at.getBlockZ()+3;z++) {
                double dx=x+.5-at.getX(), dz=z+.5-at.getZ();
                if (Math.abs(dx*cos+dz*sin)>1.93 || Math.abs(dz*cos-dx*sin)>2.94) continue;
                int ground=surface(x,z);
                if (!roadBed(world.getBlockAt(x,ground,z).getType())) return false;
                // Allow standing headroom above the dismount point as well as the roof.
                for (int i=1;i<=4;i++) {
                    Material m=world.getBlockAt(x,ground+i,z).getType();
                    if (!m.isAir() && m!=Material.FERN && m!=Material.SHORT_GRASS && m!=Material.TALL_GRASS)
                        return false;
                }
            }
        }
        return true;
    }

    private void tick() {
        try {
            if (riders()==0) {
                if (idleTicks-- > 0) return;
                idleTicks=9;
                Location front=position(0), back=position(-TourRoute.GAP);
                boolean nearby=false;
                for (Player p: world.getPlayers()) {
                    if (p.getLocation().distanceSquared(front)<48*48) { nearby=true; break; }
                }
                if (!nearby || !clear(front) || !clear(back)) {
                    if (!cars[0].body.isEmpty()) reset("");
                } else if (!cars[0].valid() || !cars[1].valid()) {
                    reset("");
                    park(front,back);
                }
                return;
            }
            for (Vehicle car: cars) {
                if (!car.valid()) {
                    reset("Ein Wagen ist außer Betrieb.");
                    return;
                }
                for (int i=0;i<CAPACITY;i++) {
                    if (car.passengers[i]!=null && !car.passengers[i].aboard(world))
                        car.exit(i,"Rundfahrt beendet.");
                }
            }
            if (riders()==0 || distance>=route.length()+TourRoute.GAP) {
                reset("Willkommen zurück am Besucherzentrum!");
                return;
            }
            if (boarding>0 && --boarding>0) return;
            double next=route.step(distance);
            Location front=position(next), back=position(next-TourRoute.GAP);
            if ((!loaded(front) || !loaded(back)) && ++waitTicks<=100) return;
            waitTicks=0;
            for (Location target: new Location[]{front,back}) {
                if (!clear(target)) {
                    reset("Fahrbahn blockiert bei X "+target.getBlockX()+", Z "+target.getBlockZ()+".");
                    return;
                }
            }
            cars[0].advance(front);
            cars[1].advance(back);
            distance=next;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError error) {
            fail(error);
        }
    }

    private void fail(Throwable error) {
        plugin.getLogger().warning("Park tour stopped: "+error);
        reset("Die Wagen sind außer Betrieb.");
        idleTicks=200;
    }

    private void reset(String message) {
        for (Vehicle car: cars) car.remove(message);
        distance=0;
        boarding=waitTicks=idleTicks=0;
    }

    void close(String message) {
        task.cancel();
        reset(message);
    }
}
