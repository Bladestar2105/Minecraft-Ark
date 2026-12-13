package de.ark.jurassic;

import org.bukkit.Location;
import org.bukkit.Material;

public final class TourTest {
    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }

    private static boolean near(double value, double expected) {
        return Math.abs(value-expected)<1e-5;
    }

    private static void seats() {
        for (int i=0;i<4;i++) {
            double x=i%2==0 ? -.51 : .51, z=i<2 ? .52 : -.83;
            var flat=TourCar.seat(new Location(null,10,80,30,0,0),i);
            check(near(flat.getX(),10+x) && near(flat.getY(),81.34) && near(flat.getZ(),30+z),
                    "Misplaced passenger "+i);
            var turn=TourCar.seat(new Location(null,10,80,30,90,0),i);
            check(near(turn.getX(),10-z) && near(turn.getY(),81.34) && near(turn.getZ(),30+x),
                    "Wrong yaw for passenger "+i);
            check(TourCarModel.PARTS.stream().anyMatch(p -> near(p.x(),x) && near(p.z(),z)
                    && near(p.y()+p.height()/2,.74) && p.width()>=.6 && p.length()>=.6),
                    "Missing seat cushion "+i);
        }
        // On a downhill grade the front row must sit below the rear row.
        var slope=new Location(null,0,0,0,0,30);
        var front=TourCar.seat(slope,0);
        var rear=TourCar.seat(slope,2);
        check(near(front.getY(),.980859) && near(front.getZ(),.820333)
                && near(rear.getY()-front.getY(),.675) && near(front.getZ()-rear.getZ(),1.35*Math.cos(Math.PI/6)),
                "Seats do not follow the incline");
    }

    private static void model() {
        check(TourCarModel.PARTS.size()<=100,"Display budget");
        int tyres=0;
        for (var part: TourCarModel.PARTS) {
            check(part.width()>0 && part.height()>0 && part.length()>0, "Invalid car part");
            double bottom=part.y()-part.height()/2, top=bottom+part.height();
            double forward=part.z()+part.length()/2;
            check(Math.abs(part.x())+part.width()/2<=1.22 && Math.abs(part.z())+part.length()/2<=2.23
                    && bottom>=0 && top<=2.70, "Part outside car: "+part);
            if (near(bottom,0)) tyres++;
            if (part.material()==Material.GLASS || part.material()==Material.GRAY_STAINED_GLASS) continue;
            // Each front rider must see the road and the top of the arch up to 30° above horizontal.
            if (Math.abs(Math.abs(part.x())-.51)<=part.width()/2 && forward>.52)
                check(top<1.90 || bottom>1.90+(forward-.52)*Math.tan(Math.PI/6), "View blocked: "+part);
        }
        check(tyres==4,"Expected four tyre contact patches");
    }

    private static int ride(TourRoute route, Terrain terrain, double offset) {
        int crossings=0, ticks=0;
        boolean lagoon=false, breakout=false, valley=false;
        double end=route.length()+TourRoute.GAP;
        for (double d=0; d<end;) {
            double next=route.step(d);
            var p=route.at(d-offset);
            var q=route.at(next-offset);
            check(next>d && next<=end && p.distance(q)<1 && ++ticks<20000, "Invalid car motion");
            if (offset>0) check(p.distance(route.at(d))>Math.hypot(2.44,4.46), "Cars overlap");
            int x=(int)p.x(), z=(int)p.z();
            check(terrain.road(x,z), "Car left the track at "+p);
            if ((p.z()<4300.5)!=(q.z()<4300.5) && Math.abs(p.x()-8000.5)<8) {
                check(p.x()==8000.5 && terrain.height(x,z)==83 && p.distance(q)<.3, "Unsafe gate crossing");
                check((p.z()>q.z())==(crossings==0), "Gate direction");
                crossings++;
            }
            lagoon |= Math.hypot(p.x()-9200.5,p.z()-4408.5)<1;
            breakout |= Math.hypot(p.x()-9300.5,p.z()-3020.5)<1;
            valley |= Math.hypot(p.x()-8410.5,p.z()-3210.5)<1;
            d=next;
        }
        check(crossings==2 && lagoon && breakout && valley, "Missing park stop at offset "+offset);
        return ticks;
    }

    public static void main(String[] args) {
        TourRoute route=new TourRoute();
        Terrain terrain=new Terrain();
        var start=new TourRoute.Point(8200.5,4906.5);
        var second=new TourRoute.Point(8200.5,4916.5);
        for (var bay: new TourRoute.Point[]{start,second}) {
            for (int x=-1;x<=1;x++) for (int z=-2;z<=2;z++)
                check(terrain.height((int)bay.x()+x,(int)bay.z()+z)==91,"Uneven boarding bay");
        }
        check(route.at(0).equals(start) && route.at(route.length()).equals(start)
                && route.at(-TourRoute.GAP).equals(second) && route.at(route.length()+TourRoute.GAP).equals(second),
                "Both cars must return to the visitor centre");
        int ticks=ride(route,terrain,0);
        check(ride(route,terrain,TourRoute.GAP)==ticks,"Cars finished on different ticks");
        check(TourCar.roadBed(Material.CUT_SANDSTONE) && TourCar.roadBed(Material.GRAVEL)
                && !TourCar.roadBed(Material.AIR) && !TourCar.roadBed(Material.MAGMA_BLOCK)
                && !TourCar.roadBed(Material.OAK_FENCE), "Unsafe surface accepted");
        seats();
        model();
        System.out.printf("TourTest: %.2f blocks, %d ticks, two cars, four gate crossings%n",route.length(),ticks);
    }
}
