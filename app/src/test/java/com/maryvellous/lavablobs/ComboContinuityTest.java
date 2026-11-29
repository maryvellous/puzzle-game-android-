package com.maryvellous.lavablobs;

import org.junit.Test;
import static org.junit.Assert.*;

public class ComboContinuityTest {
    @Test public void rapidMergesKeepOneEntranceAndRefreshHold(){
        ComboTracker tracker=new ComboTracker();
        tracker.merge(2,5);
        tracker.advance(.08f);
        tracker.merge(3,10);
        assertEquals(.08f,tracker.animationAge(),.0001f);
        assertEquals(0f,tracker.age(),.0001f);
        tracker.advance(.12f);
        for(int streak=4;streak<=15;streak++){
            float previousAnimation=tracker.animationAge();
            tracker.merge(streak,5L*(streak-1));
            assertTrue(tracker.visible());
            assertEquals(previousAnimation,tracker.animationAge(),.0001f);
            assertEquals(0f,tracker.age(),.0001f);
            assertEquals("BLOB! ×"+streak,tracker.label());
            tracker.advance(.09f);
        }
        tracker.advance(ComboTracker.HOLD_SECONDS);
        assertTrue(tracker.visible());
        tracker.advance(ComboTracker.DISPLAY_SECONDS);
        assertFalse(tracker.visible());
        tracker.merge(2,5);
        assertEquals(0f,tracker.animationAge(),.0001f);
    }
    @Test public void singleMergeDoesNotRefreshAndResetClearsBothClocks(){
        ComboTracker tracker=new ComboTracker();
        tracker.merge(2,5);tracker.advance(.4f);
        tracker.merge(1,0);
        assertEquals(.4f,tracker.age(),.0001f);
        assertEquals(.4f,tracker.animationAge(),.0001f);
        tracker.reset();assertFalse(tracker.visible());
        assertEquals(ComboTracker.DISPLAY_SECONDS,tracker.animationAge(),.0001f);
    }
}
