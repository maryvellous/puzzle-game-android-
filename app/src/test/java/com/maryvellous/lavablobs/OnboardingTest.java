package com.maryvellous.lavablobs;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.Arrays;

public class OnboardingTest {
    @Test public void actualEventsMustArriveInOrderAndCompletionPersists(){
        ArrayList<Integer> writes=new ArrayList<>();
        Onboarding o=new Onboarding(Onboarding.SELECT,writes::add);
        o.launched();o.merged();assertFalse(o.shook(true));
        assertEquals(Onboarding.SELECT,o.step());
        o.selectedStory();assertEquals(Onboarding.LAUNCH,o.step());
        o.merged();assertFalse(o.shook(true));assertEquals(Onboarding.LAUNCH,o.step());
        o.launched();o.launched();assertEquals(Onboarding.MERGE,o.step());
        o.merged();assertEquals(Onboarding.SHAKE,o.step());
        assertFalse(o.shook(false));assertTrue(o.shook(true));assertFalse(o.active());
        assertFalse(o.shook(true));assertEquals(Arrays.asList(1,2,3,4),writes);
        assertFalse(new Onboarding(writes.get(3),v->{}).active());
    }

    @Test public void skipReplayAndResumeNeverRequireResettingGameplay(){
        Onboarding o=new Onboarding(Onboarding.MERGE,v->{});
        o.selectedStory();assertEquals(Onboarding.MERGE,o.step());
        o.skip();assertEquals(Onboarding.DONE,o.step());
        o.repeatHome();assertEquals(Onboarding.SELECT,o.step());
        o.repeatGame();assertEquals(Onboarding.LAUNCH,o.step());
        o.launched();assertEquals(Onboarding.MERGE,o.step());
        o=new Onboarding(o.step(),v->{});
        o.merged();assertTrue(o.shook(true));
    }

    @Test public void unknownSavedValuesAreClamped(){
        assertEquals(Onboarding.SELECT,new Onboarding(-5,v->{}).step());
        assertEquals(Onboarding.DONE,new Onboarding(99,v->{}).step());
    }
}
