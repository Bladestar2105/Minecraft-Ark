package de.ark.jurassic;

public final class JobRulesTest {
    public static void main(String[] args) {
        int[] actual=ArkJurassic.areaBounds(-17,-1,0,16);
        if(!java.util.Arrays.equals(actual,new int[]{-2,-1,0,1})) throw new AssertionError("Signed chunk rounding");
        ArkJurassic.areaBounds(-16384,-16384,-14337,-14337);
        ArkJurassic.areaBounds(16383,16383,16383,16383);
        for(int[] area:new int[][]{{-16385,0,0,0},{0,0,0,16384},{Integer.MIN_VALUE,0,0,0},
                {1,0,0,0},{1,0,2048,0},{0,0,0,2048}}) {
            try {ArkJurassic.areaBounds(area[0],area[1],area[2],area[3]);}
            catch(IllegalArgumentException expected){continue;}
            throw new AssertionError("Unsafe or oversized area accepted");
        }
        ArkJurassic.Job job=new ArkJurassic.Job();
        job.bounds=new int[]{448,128,575,255};job.total=16384;
        ArkJurassic.validateJob(job);
        for(int error=0;error<3;error++) {
            job.bounds=new int[]{448,128,575,255};job.total=16384;job.done=0;
            if(error==0) job.done=16385;
            if(error==1) job.bounds[0]=-1025;
            if(error==2) job.total=1;
            boolean rejected=false;
            try{ArkJurassic.validateJob(job);}catch(IllegalStateException expected){rejected=true;}
            if(!rejected) throw new AssertionError("Invalid checkpoint accepted: "+error);
        }
        System.out.println("JobRulesTest: reference dimensions and corrupt/outside checkpoints passed");
    }
}
