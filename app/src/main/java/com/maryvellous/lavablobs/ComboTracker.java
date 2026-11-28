package com.maryvellous.lavablobs;

/** Cosmetic streak, driven by actual solver event timestamps rather than FPS. */
final class ComboTracker {
    static final float WINDOW_SECONDS=1f, DISPLAY_SECONDS=1.15f;
    private float last=Float.NEGATIVE_INFINITY,age=DISPLAY_SECONDS;
    private int count;
    private String label="";
    void merge(float simulationTime){
        if(simulationTime>=last&&simulationTime-last<=WINDOW_SECONDS)count++;
        else count=1;
        last=simulationTime;
        if(count>=2){label="BLOB! ×"+count;age=0f;}
        else{label="";age=DISPLAY_SECONDS;}
    }
    void advance(float elapsed){age=Math.min(DISPLAY_SECONDS,age+Math.max(0f,elapsed));}
    boolean visible(){return count>=2&&age<DISPLAY_SECONDS;}
    int count(){return count;}
    float age(){return age;}
    String label(){return label;}
    void reset(){last=Float.NEGATIVE_INFINITY;age=DISPLAY_SECONDS;count=0;label="";}
}
