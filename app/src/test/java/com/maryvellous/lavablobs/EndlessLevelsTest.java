package com.maryvellous.lavablobs;

import org.junit.Test;
import java.util.HashSet;
import java.util.Random;
import org.json.JSONObject;
import static org.junit.Assert.*;

public class EndlessLevelsTest {
    @Test public void sameVesselsNamesAndUnlocksInBothModes(){
        assertEquals(GameSpec.LEVELS.length,GameSpec.ENDLESS_LEVELS.length);
        HashSet<Integer> ids=new HashSet<>();
        for(GameSpec s:GameSpec.LEVELS)assertTrue(ids.add(s.id));
        for(GameSpec s:GameSpec.ENDLESS)assertTrue(ids.add(s.id));
        for(GameSpec s:GameSpec.TRIALS)assertTrue(ids.add(s.id));
        for(int i=0;i<GameSpec.LEVELS.length;i++){
            GameSpec story=GameSpec.LEVELS[i],endless=GameSpec.ENDLESS_LEVELS[i];
            assertTrue(ids.add(endless.id));
            assertEquals(i,endless.storyIndex());
            assertEquals(story.name,endless.name);
            assertEquals(story.shape,endless.shape);
            assertTrue(endless.endless);assertFalse(endless.trial);
            assertEquals(0,endless.minScore);assertEquals(0,endless.totalExtras());
            assertEquals(0,endless.extrasMask(Long.MAX_VALUE,40,999));
            assertSame(endless,GameSave.findSpec(endless.id));
            for(int unlocked=0;unlocked<GameSpec.LEVELS.length;unlocked++){
                assertEquals(i<=unlocked,story.selectable(unlocked));
                assertEquals(story.selectable(unlocked),endless.selectable(unlocked));
            }
        }
    }
    @Test public void legacyVesselsRemainResumableButNotSelectable() throws Exception{
        for(GameSpec legacy:GameSpec.ENDLESS){
            assertFalse(legacy.selectable(11));
            assertSame(legacy,GameSave.findSpec(legacy.id));
            BlobWorld w=new BlobWorld(new Random(4),legacy);
            w.score=1500;w.earnedErases=1;w.eraseCount=1;
            JSONObject data=GameSave.encode(legacy,w,210,false);
            BlobWorld copy=new BlobWorld(new Random(8),GameSave.findSpec(data.getInt("id")));
            GameSave.restore(copy,data);
            assertEquals(legacy.shape,copy.spec.shape);assertEquals(1500L,copy.score);
            assertEquals(1,copy.eraseCount);
        }
    }
    @Test public void newEndlessRoundTripRetainsModeAndPopWithoutUnlockingStory() throws Exception{
        GameSpec spec=GameSpec.ENDLESS_LEVELS[10];
        BlobWorld w=new BlobWorld(new Random(7),spec);
        w.score=2000;w.earnedErases=2;w.usedErases=1;w.eraseCount=1;
        JSONObject data=GameSave.encode(spec,w,210,false);
        GameSpec decoded=GameSave.findSpec(data.getInt("id"));
        BlobWorld copy=new BlobWorld(new Random(8),decoded);GameSave.restore(copy,data);
        assertSame(spec,decoded);assertTrue(copy.spec.endless);assertFalse(copy.spec.trial);
        assertEquals(1,copy.eraseCount);
        JSONObject report=PlaytestReport.session(spec,copy,false,5f,"test",1L);
        assertEquals("endless",report.getString("mode"));
        assertEquals(11,report.getInt("storyLevel"));assertEquals(spec.id,report.getInt("level"));
        try{GameSave.restore(new BlobWorld(new Random(8),GameSpec.LEVELS[10]),data);fail("Mode IDs must differ");}
        catch(IllegalArgumentException expected){}
    }
}
