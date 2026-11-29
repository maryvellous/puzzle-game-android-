package com.maryvellous.lavablobs;

import org.junit.Test;
import java.util.Random;
import static org.junit.Assert.*;

public class BlobHugTrackerTest {
    private static BlobWorld world(float bx,int tier){
        BlobWorld w=new BlobWorld(new Random(42),GameSpec.ENDLESS[0]);
        w.blobs.add(new Blob(210,400,0,1f));
        w.blobs.add(new Blob(bx,400,tier,1f));
        w.ensureBlobIds();return w;
    }
    private static int advance(BlobHugTracker tracker,BlobWorld w,int samples){
        int events=0;
        for(int i=0;i<samples;i++){w.time+=.13f;if(tracker.sample(w))events++;}
        return events;
    }
    @Test public void tangentContactAndBriefOverlapAreNotHugs(){
        BlobHugTracker tracker=new BlobHugTracker();
        BlobWorld w=world(255,1);
        assertFalse(BlobHugTracker.overlap(w.blobs.get(0),w.blobs.get(1)));
        assertEquals(0,advance(tracker,w,20));
        w.blobs.get(1).translate(-35,0);
        assertTrue(BlobHugTracker.overlap(w.blobs.get(0),w.blobs.get(1)));
        assertEquals(0,advance(tracker,w,4));
        w.blobs.get(1).translate(80,0);
        assertEquals(0,advance(tracker,w,10));
    }
    @Test public void persistentPairAnnouncesOnceAndRearmsAfterSeparation(){
        BlobHugTracker tracker=new BlobHugTracker();
        BlobWorld w=world(220,1);
        assertEquals(1,advance(tracker,w,20));
        assertEquals(0,advance(tracker,w,30));
        w.blobs.get(1).translate(80,0);
        assertEquals(0,advance(tracker,w,7));
        w.blobs.get(1).translate(-80,0);
        assertEquals(1,advance(tracker,w,20));
    }
    @Test public void sameTierAndStoppedGameDoNotAnnounce(){
        BlobHugTracker tracker=new BlobHugTracker();
        BlobWorld w=world(220,0);
        assertEquals(0,advance(tracker,w,20));
        tracker.reset();w=world(220,1);w.gameOver=true;
        assertEquals(0,advance(tracker,w,20));
    }
    @Test public void observationDoesNotChangeWorldOrScore() throws Exception{
        BlobHugTracker tracker=new BlobHugTracker();
        BlobWorld w=world(220,1);w.time=2f;
        String before=GameSave.encode(w.spec,w,210,false).toString();
        tracker.sample(w);
        assertEquals(before,GameSave.encode(w.spec,w,210,false).toString());
    }
}
