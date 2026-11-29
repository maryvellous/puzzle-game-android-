package com.maryvellous.lavablobs;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/** Read-only, low-frequency visual observer of unusual membrane overlap.
 * Not a new physical constraint and not a reward. */
final class BlobHugTracker {
    static final float SAMPLE_SECONDS=.12f,HOLD_SECONDS=.9f,REARM_SECONDS=.48f;
    private static final class Pair {
        float since=-1f,apartSince=-1f;
        boolean announced;
        int seen;
    }
    private final HashMap<Long,Pair> pairs=new HashMap<>();
    private float lastSample=-1f;
    private int generation;

    boolean sample(BlobWorld world){
        float now=world.time;
        if(world.gameOver)return false;
        if(lastSample>=0f&&now-lastSample<SAMPLE_SECONDS)return false;
        lastSample=now;generation++;
        boolean event=false;
        for(int i=0;i<world.blobs.size();i++){
            Blob a=world.blobs.get(i);
            if(a.id<=0)continue;
            for(int j=i+1;j<world.blobs.size();j++){
                Blob b=world.blobs.get(j);
                if(b.id<=0||a.tier==b.tier)continue;
                float dx=a.x-b.x,dy=a.y-b.y,r=a.radiusTarget+b.radiusTarget;
                float distanceSq=dx*dx+dy*dy;
                // Broad phase intentionally narrow: ordinary tangent contacts
                // never require polygon scans. Thresholds are playtest defaults.
                if(distanceSq>r*r*1.21f)continue;
                long key=BlobWorld.pairKey(a.id,b.id);
                Pair p=pairs.get(key);
                boolean close=distanceSq<r*r*.81f;
                boolean intertwined=close&&overlap(a,b);
                if(p==null&&!intertwined)continue;
                if(p==null){p=new Pair();pairs.put(key,p);}
                p.seen=generation;p.apartSince=-1f;
                if(intertwined){
                    if(p.since<0f)p.since=now;
                    if(!p.announced&&now-p.since>=HOLD_SECONDS){p.announced=true;event=true;}
                }else p.since=-1f;
            }
        }
        // Re-arm only after separation, not a momentary loss of overlap.
        Iterator<Map.Entry<Long,Pair>> it=pairs.entrySet().iterator();
        while(it.hasNext()){
            Pair p=it.next().getValue();
            if(p.seen==generation)continue;
            p.since=-1f;
            if(p.apartSince<0f)p.apartSince=now;
            if(now-p.apartSince>=REARM_SECONDS)it.remove();
        }
        return event;
    }

    static boolean overlap(Blob a,Blob b){
        int ab=insideCount(a,b),ba=insideCount(b,a);
        // Mutual intrusion across multiple membrane nodes, or a substantial
        // one-sided engulfment; a single crossing is not a hug.
        return (ab>=2&&ba>=2&&ab+ba>=6)||ab>=7||ba>=7;
    }
    private static int insideCount(Blob source,Blob target){
        float minX=Float.MAX_VALUE,minY=Float.MAX_VALUE,maxX=-Float.MAX_VALUE,maxY=-Float.MAX_VALUE;
        for(int i=0;i<Blob.NODES;i++){
            minX=Math.min(minX,target.px[i]);maxX=Math.max(maxX,target.px[i]);
            minY=Math.min(minY,target.py[i]);maxY=Math.max(maxY,target.py[i]);
        }
        int count=0;
        for(int i=0;i<Blob.NODES;i++){
            float x=source.px[i],y=source.py[i];
            if(x<=minX||x>=maxX||y<=minY||y>=maxY)continue;
            boolean inside=false;
            for(int k=0,j=Blob.NODES-1;k<Blob.NODES;j=k++)
                if((target.py[k]>y)!=(target.py[j]>y)&&
                        x<(target.px[j]-target.px[k])*(y-target.py[k])/(target.py[j]-target.py[k])+target.px[k])inside=!inside;
            if(inside)count++;
        }
        return count;
    }
    void reset(){pairs.clear();lastSample=-1f;generation=0;}
}
