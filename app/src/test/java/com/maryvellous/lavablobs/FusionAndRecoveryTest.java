package com.maryvellous.lavablobs;

import org.junit.Test;
import org.json.JSONObject;
import java.util.Random;
import static org.junit.Assert.*;

public class FusionAndRecoveryTest {
    private static BlobWorld.Merge fuseOnce(BlobWorld w,float at){
        w.blobs.clear();w.adhesions.clear();w.time=at;
        w.blobs.add(new Blob(210,400,0,1f));w.blobs.add(new Blob(210,400,0,1f));
        w.tick(1f/60f);
        java.util.List<BlobWorld.Merge> events=w.consumeMerges();
        assertEquals(1,events.size());return events.get(0);
    }

    @Test public void consecutiveFusionsAlwaysAwardBaseScoreAndPopAtThreshold() throws Exception{
        BlobWorld w=new BlobWorld(new Random(7),GameSpec.ENDLESS[0]);
        w.score=970;
        assertEquals(10,fuseOnce(w,1f).points);assertEquals(980L,w.score);
        assertEquals(10,fuseOnce(w,1.1f).points);assertEquals(990L,w.score);
        assertEquals(0,w.eraseCount);
        assertEquals(10,fuseOnce(w,1.2f).points);assertEquals(1000L,w.score);
        assertEquals(1,w.eraseCount);
        JSONObject data=GameSave.encode(w.spec,w,210,false);
        assertFalse(data.has("comboStreak"));assertFalse(data.has("comboBonusPoints"));
        // Old checkpoints retain their awarded points, but not an active streak.
        data.put("scoringVersion",3);data.put("comboStreak",9);data.put("comboBonusPoints",30);
        BlobWorld restored=new BlobWorld(new Random(3),w.spec);GameSave.restore(restored,data);
        assertEquals(1000L,restored.score);assertEquals(1,restored.eraseCount);
        assertEquals(10,fuseOnce(restored,1.3f).points);assertEquals(1010L,restored.score);
        JSONObject report=PlaytestReport.session(restored.spec,restored,true,3f,"test",1);
        assertFalse(report.has("comboBonusPoints"));assertFalse(report.has("maxCombo"));
        assertEquals(4,report.getInt("scoringVersion"));
    }

    private static BlobWorld stopped(GameSpec spec,int charges){
        BlobWorld w=new BlobWorld(new Random(22),spec);
        w.blobs.add(new Blob(210,400,0,1f));w.ensureBlobIds();
        w.score=3000;w.dropCount=12;w.mergeCount=7;
        w.earnedErases=3;w.usedErases=3-charges;w.eraseCount=charges;
        w.gameOver=true;w.blockedTime=w.graceSeconds();return w;
    }

    @Test public void rescueOnlySpendsChargeOnSuccessfulHitAndPreservesRun(){
        BlobWorld w=stopped(GameSpec.ENDLESS[0],2);
        assertTrue(w.canRecoverWithPop());
        assertFalse(w.eraseAt(210,400));
        assertFalse(w.rescuePopAt(30,220));assertEquals(2,w.eraseCount);assertTrue(w.gameOver);
        assertTrue(w.rescuePopAt(210,400));
        assertFalse(w.gameOver);assertEquals(1,w.eraseCount);assertEquals(2,w.usedErases);
        assertEquals(0f,w.blockedTime,0f);assertEquals(3000L,w.score);
        assertEquals(12,w.dropCount);assertEquals(7,w.mergeCount);
        assertFalse(w.rescuePopAt(210,400));
        w.blobs.add(new Blob(210,400,0,1f));w.gameOver=true;
        assertTrue(w.rescuePopAt(210,400));assertEquals(0,w.eraseCount);
        w.blobs.add(new Blob(210,400,0,1f));w.gameOver=true;
        assertFalse(w.canRecoverWithPop());assertFalse(w.rescuePopAt(210,400));
        BlobWorld story=stopped(GameSpec.LEVELS[0],1);
        assertFalse(story.canRecoverWithPop());assertFalse(story.rescuePopAt(210,400));
    }

    @Test public void unfinishedRecoveryIsNotRecordedAndOnlyFinalEndIsLogged(){
        BlobWorld w=stopped(GameSpec.ENDLESS[0],1);
        GameSessionControllerTest.FakeStorage storage=new GameSessionControllerTest.FakeStorage();
        GameSessionController c=new GameSessionController(w,w.spec,storage,0);
        c.finalizeIfNeeded();assertEquals(0,storage.records);
        assertTrue(c.checkpointDue());assertTrue(c.checkpoint(210,false));assertFalse(c.checkpointDue());
        assertEquals(1,storage.saves);assertEquals(0,storage.clears);
        assertTrue(c.recoverAt(210,400,1000));assertFalse(w.gameOver);
        c.checkpoint(210,false);assertEquals(2,storage.saves);
        w.gameOver=true;c.finalizeIfNeeded();c.finalizeIfNeeded();c.finishNow();
        assertEquals(1,storage.records);assertTrue(storage.finished);assertEquals(1,storage.clears);
    }

    @Test public void declineOrRestartRecordsPendingRunExactlyOnce(){
        BlobWorld w=stopped(GameSpec.ENDLESS[0],1);
        GameSessionControllerTest.FakeStorage storage=new GameSessionControllerTest.FakeStorage();
        GameSessionController c=new GameSessionController(w,w.spec,storage,0);
        c.finalizeIfNeeded();c.finishNow();c.finishNow();assertEquals(1,storage.records);
        assertFalse(c.recoverAt(210,400,5));assertFalse(c.checkpointDue());assertFalse(c.checkpoint(210,false));
        c.restart(6);assertEquals(1,storage.records);assertFalse(w.gameOver);
        BlobWorld other=stopped(GameSpec.ENDLESS[0],1);
        GameSessionControllerTest.FakeStorage second=new GameSessionControllerTest.FakeStorage();
        new GameSessionController(other,other.spec,second,0).restart(1);
        assertEquals(1,second.records);assertTrue(second.finished);assertFalse(other.gameOver);
    }

    @Test public void suspendedRecoveryCanRoundTripWithoutLosingPop() throws Exception{
        BlobWorld w=stopped(GameSpec.ENDLESS[0],1);
        JSONObject data=GameSave.encode(w.spec,w,210,false,8f);
        assertTrue(GameSave.recoverableSnapshot(w.spec,data));
        BlobWorld restored=new BlobWorld(new Random(3),w.spec);
        GameSave.restore(restored,new JSONObject(data.toString()));
        assertTrue(restored.gameOver);assertTrue(restored.canRecoverWithPop());
        assertEquals(1,restored.eraseCount);assertEquals(3000L,restored.score);
        assertTrue(restored.rescuePopAt(210,400));assertEquals(0,restored.eraseCount);
        assertFalse(GameSave.recoverableSnapshot(w.spec,GameSave.encode(w.spec,restored,210,false)));
        data.put("eraseCount",0);assertFalse(GameSave.recoverableSnapshot(w.spec,data));
    }
}
