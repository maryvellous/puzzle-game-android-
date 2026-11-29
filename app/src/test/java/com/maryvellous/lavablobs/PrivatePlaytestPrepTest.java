package com.maryvellous.lavablobs;

import org.junit.Test;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.Random;
import static org.junit.Assert.*;

public class PrivatePlaytestPrepTest {
    @Test public void everyStoryLevelHasSameMainTarget(){
        assertEquals(18,GameSpec.LEVELS.length);
        for(GameSpec level:GameSpec.LEVELS){
            assertEquals(500,level.minScore);
            assertFalse(level.passed(499));
            assertTrue(level.passed(500));
            assertTrue(level.extraScore>500);
        }
    }

    @Test public void endlessAwardsPopAtEachNewThousand(){
        for(GameSpec spec:GameSpec.ENDLESS){
            BlobWorld w=new BlobWorld(new Random(7),spec);
            w.score=990;
            w.blobs.add(new Blob(210,400,0,1f));
            w.blobs.add(new Blob(210,400,0,1f));
            w.tick(1f/60f);
            assertEquals(1000L,w.score);
            assertEquals(1,w.earnedErases);
            assertEquals(1,w.eraseCount);
            w.blobs.clear();
            w.resetCombo(); // independent base-score threshold case; streak bonus tested separately
            w.score=1990;
            w.blobs.add(new Blob(210,400,0,1f));
            w.blobs.add(new Blob(210,400,0,1f));
            w.tick(1f/60f);
            assertEquals(2000L,w.score);
            assertEquals(2,w.earnedErases);
            assertEquals(2,w.eraseCount);
        }
    }

    @Test public void restoreRecalculatesOldPopEntitlementWithoutResettingUsage() throws Exception{
        GameSpec spec=GameSpec.ENDLESS[0];
        BlobWorld old=new BlobWorld(new Random(9),spec);
        old.score=3900;old.earnedErases=1;old.usedErases=1;old.eraseCount=0;
        JSONObject saved=GameSave.encode(spec,old,210,false);
        saved.remove("popEveryPoints"); // older build: threshold was 2,000
        BlobWorld restored=new BlobWorld(new Random(1),spec);
        GameSave.restore(restored,saved);
        assertEquals(3900L,restored.score);
        assertEquals(3,restored.earnedErases);
        assertEquals(1,restored.usedErases);
        assertEquals(2,restored.eraseCount);
    }

    @Test public void exportContainsAtMostFiftyHistoryRecordsAndSeparateActiveSummary() throws Exception{
        JSONArray records=new JSONArray();
        for(int i=0;i<55;i++)records.put(new JSONObject().put("points",i));
        GameSpec spec=GameSpec.LEVELS[0];
        BlobWorld world=new BlobWorld(new Random(1),spec);
        JSONObject active=PlaytestReport.session(spec,world,false,2f,"test",123L);
        JSONObject file=PlaytestReport.export(records.toString(),active,"test","model",35,456L);
        assertEquals(1,file.getInt("schemaVersion"));
        assertEquals(500,file.getInt("levelTarget"));
        assertEquals(1000,file.getInt("popEveryPoints"));
        assertEquals(50,file.getInt("sessionCount"));
        assertEquals(50,file.getJSONArray("sessions").length());
        assertEquals(0,file.getJSONArray("sessions").getJSONObject(0).getInt("points"));
        assertEquals(49,file.getJSONArray("sessions").getJSONObject(49).getInt("points"));
        assertFalse(file.getJSONObject("activeSession").has("rng"));
        assertFalse(file.getJSONObject("activeSession").has("nodes"));
        assertEquals(2,file.getJSONObject("activeSession").getInt("activeSeconds"));
        assertFalse(PlaytestReport.export("[]",null,"test","model",35,0).has("activeSession"));
    }
}
