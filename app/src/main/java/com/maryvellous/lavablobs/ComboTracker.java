package com.maryvellous.lavablobs;

/** Presentation of the authoritative combo awarded by BlobWorld. */
final class ComboTracker {
    static final float HOLD_SECONDS=1.5f,DISPLAY_SECONDS=.16f+HOLD_SECONDS+.30f;
    private float age=DISPLAY_SECONDS;
    private int count;
    private String label="",bonusLabel="";
    void merge(int streak,long bonus){
        // A new single fusion does not interrupt an already earned celebration.
        if(streak<2)return;
        count=streak;label="BLOB! ×"+count;bonusLabel="+"+bonus;age=0f;
    }
    void advance(float elapsed){age=Math.min(DISPLAY_SECONDS,age+Math.max(0f,elapsed));}
    boolean visible(){return count>=2&&age<DISPLAY_SECONDS;}
    int count(){return count;}
    float age(){return age;}
    String label(){return label;}
    String bonusLabel(){return bonusLabel;}
    void reset(){age=DISPLAY_SECONDS;count=0;label="";bonusLabel="";}
}
