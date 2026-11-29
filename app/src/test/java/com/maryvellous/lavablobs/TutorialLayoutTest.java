package com.maryvellous.lavablobs;
import org.junit.Test;
import static org.junit.Assert.*;
public class TutorialLayoutTest {
    @Test public void skipTargetMatchesCardAndDoesNotOverlapHeaderOrPlayControls(){
        for(float h:new float[]{780,850,1000,1200}){
            float top=TutorialLayout.gameTop(h);
            float headerBottom=65+Math.max(0,Math.min(14,(h-780)*.12f));
            assertTrue(top>headerBottom);
            assertTrue(top+TutorialLayout.CARD_HEIGHT<GameConsoleLayout.entryY(h)-24);
            assertTrue(TutorialLayout.skipHit(355,top+35,top));
            assertFalse(TutorialLayout.skipHit(305,top+35,top));
            assertFalse(TutorialLayout.skipHit(355,top+75,top));
        }
        assertTrue(TutorialLayout.skipHit(350,59,24));
        assertFalse(TutorialLayout.skipHit(350,122,24));
    }
}
