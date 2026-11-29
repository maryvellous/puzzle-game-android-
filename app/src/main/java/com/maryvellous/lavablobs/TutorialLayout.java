package com.maryvellous.lavablobs;

/** Shared card dimensions and touch target in virtual canvas units. */
final class TutorialLayout {
    static final float CARD_HEIGHT=74f,SKIP_LEFT=309f,SKIP_RIGHT=400f;
    static float gameTop(float height){return 70f+Math.max(0f,Math.min(14f,(height-780f)*.12f));}
    static boolean skipHit(float x,float y,float top){
        return x>=SKIP_LEFT&&x<=SKIP_RIGHT&&y>=top+8f&&y<=top+64f;
    }
}
