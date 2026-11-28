package com.maryvellous.lavablobs;

import org.junit.Test;
import org.json.JSONObject;
import java.util.Random;
import static org.junit.Assert.*;

public class ComboAndRecoveryTest {
    @Test public void celebrationHoldsForAtLeastOneAndAHalfSeconds(){
        ComboTracker c=new ComboTracker();
        c.merge(1,0);assertFalse(c.visible());
        c.merge(2,5);assertEquals(2,c.count());assertEquals("BLOB! ×2",c.label());
        assertEquals("+5",c.bonusLabel());
        c.advance(1.5f);assertTrue(c.visible());
        c.merge(1,0);assertTrue(c.visible());
        c.merge(3,10);assertEquals(3,c.count());assertEquals(0f,c.age(),0f);
        c.advance(ComboTracker.DISPLAY_SECONDS);assertFalse(c.visible());
        c.reset();assertEquals(0,c.count());
    }

    private static BlobWorld.Merge fuseOnce(BlobWorld w,float at){
        w.blobs.clear();w.adhesions.clear();w.time=at;
        w.blobs.add(new Blob(210,400,0,1f));w.blobs.add(new Blob(210,400,0,1f));
        w.tick(1f/60f);
        java.util.List<BlobWorld.Merge> events=w.consumeMerges();
        assertEquals(1,events.size());return events.get(0);
    }

    @Test public void realFusionsAwardOnlyIncrementalBonusAndPopAtThreshold() throws Exception{
        BlobWorld w=new BlobWorld(new Random(7),GameSpec.ENDLESS[0]);
        w.score=976;
        assertEquals(0L,fuseOnce(w,1f).bonusPoints);assertEquals(986L,w.score);
        assertEquals(5L,fuseOnce(w,1.5f).bonusPoints);assertEquals(1001L,w.score);
        assertEquals(1,w.eraseCount);
        assertEquals(10L,fuseOnce(w,2f).bonusPoints);assertEquals(1021L,w.score);
        assertEquals(15L,w.comboBonusPoints);assertEquals(3,w.maxCombo);
        JSONObject data=GameSave.encode(w.spec,w,210,false);
        BlobWorld restored=new BlobWorld(new Random(3),w.spec);GameSave.restore(restored,data);
        assertEquals(15L,restored.comboBonusPoints);assertEquals(3,restored.comboStreak);
        assertEquals(15L,fuseOnce(restored,2.5f).bonusPoints);assertEquals(1046L,restored.score);
        assertEquals(0L,fuseOnce(restored,4f).bonusPoints);assertEquals(1056L,restored.score);
        assertEquals(30L,restored.comboBonusPoints);assertEquals(4,restored.maxCombo);
        JSONObject report=PlaytestReport.session(restored.spec,restored,true,3f,"test",1);
        assertEquals(30L,report.getLong("comboBonusPoints"));assertEquals(4,report.getInt("maxCombo"));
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
