package com.maryvellous.lavablobs;

import java.util.function.IntConsumer;

/** Local, non-blocking onboarding. Only actual successful game events advance it. */
final class Onboarding {
    static final String KEY="onboarding_step_v1";
    static final int SELECT=0,LAUNCH=1,MERGE=2,SHAKE=3,DONE=4;
    private int step;
    private final IntConsumer persist;
    Onboarding(int saved,IntConsumer persist){
        step=Math.max(SELECT,Math.min(DONE,saved));this.persist=persist;
    }
    int step(){return step;}
    boolean active(){return step<DONE;}
    private void set(int value){if(step!=value){step=value;persist.accept(value);}}
    void selectedStory(){if(step==SELECT)set(LAUNCH);}
    void launched(){if(step==LAUNCH)set(MERGE);}
    void merged(){if(step==MERGE)set(SHAKE);}
    boolean shook(boolean hasBlobs){
        if(step!=SHAKE||!hasBlobs)return false;
        set(DONE);return true;
    }
    void skip(){set(DONE);}
    void repeatHome(){set(SELECT);}
    void repeatGame(){set(LAUNCH);}
}
