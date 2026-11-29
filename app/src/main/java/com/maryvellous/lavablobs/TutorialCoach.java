package com.maryvellous.lavablobs;

import android.animation.ValueAnimator;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;

/** Cosmetic coach marks: no input interception or simulation changes. */
final class TutorialCoach {
    private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path=new Path();
    private final RectF rect=new RectF();
    private static final Typeface BOLD=Typeface.create("sans-serif-medium",Typeface.NORMAL);
    private static final Typeface REGULAR=Typeface.create("sans-serif",Typeface.NORMAL);
    private int lastStep=-1;
    private long start;
    float phase(int step){
        if(step!=lastStep){lastStep=step;start=System.nanoTime();}
        if(!ValueAnimator.areAnimatorsEnabled())return .45f;
        return ((System.nanoTime()-start)%1_650_000_000L)/1_650_000_000f;
    }
    void reset(){lastStep=-1;}
    private void fill(int color){paint.setStyle(Paint.Style.FILL);paint.setColor(color);}
    private void stroke(int color,float width){paint.setStyle(Paint.Style.STROKE);paint.setColor(color);paint.setStrokeWidth(width);paint.setStrokeCap(Paint.Cap.ROUND);paint.setStrokeJoin(Paint.Join.ROUND);}
    void round(Canvas c,float l,float t,float r,float b,float radius,int color){
        fill(color);c.drawRoundRect(l,t,r,b,radius,radius,paint);
    }
    private void hole(Canvas c,float l,float t,float r,float b,float radius){
        rect.set(l,t,r,b);path.reset();path.addRoundRect(rect,radius,radius,Path.Direction.CW);c.clipOutPath(path);
    }
    // Preserve the actual play area, not a surrogate screenshot. The optional
    // second opening is the real Shake button; the holes are clipped independently.
    void dim(Canvas c,float h,float l,float t,float r,float b,float radius,
             boolean second,float l2,float t2,float r2,float b2){
        c.save();hole(c,l,t,r,b,radius);
        if(second)hole(c,l2,t2,r2,b2,19f);
        fill(0xA6000000);c.drawRect(0,0,420,h,paint);c.restore();
    }
    void ring(Canvas c,float l,float t,float r,float b,float radius,float phase,int accent){
        float pulse=(float)(.5-.5*Math.cos(phase*2*Math.PI));
        float gap=3+4*pulse;
        stroke(Palette.alpha(accent,105),5);
        c.drawRoundRect(l-gap,t-gap,r+gap,b+gap,radius+gap,radius+gap,paint);
        stroke(Palette.NEUTRAL_SURFACE,2.5f);
        c.drawRoundRect(l,t,r,b,radius,radius,paint);
        paint.setStyle(Paint.Style.FILL);
    }
    void arrow(Canvas c,float x,float y,float length,boolean up,float phase,int color){
        float dy=(float)Math.sin(phase*2*Math.PI)*4f;
        float a=y+dy,b=a+(up?-length:length);
        stroke(color,4f);c.drawLine(x,a,x,b,paint);
        float d=up?1:-1;
        c.drawLine(x,b,x-9,b+d*10,paint);c.drawLine(x,b,x+9,b+d*10,paint);
        paint.setStyle(Paint.Style.FILL);
    }
    private void text(Canvas c,String value,float x,float y,float size,int color,boolean bold,float width){
        fill(color);paint.setTypeface(bold?BOLD:REGULAR);paint.setTextAlign(Paint.Align.LEFT);paint.setTextSize(size);
        float measured=paint.measureText(value);
        if(measured>width)paint.setTextSize(size*width/measured);
        c.drawText(value,x,y,paint);
    }
    void card(Canvas c,float top,int step,String title,String hint,Palette.Theme theme,float phase){
        int accent=Palette.mix(theme.forTier(3),Palette.NEUTRAL_SURFACE,.67f);
        int ink=theme.onSurface;
        round(c,12,top,408,top+TutorialLayout.CARD_HEIGHT,22,Palette.NEUTRAL_SURFACE);
        round(c,19,top+8,84,top+64,16,accent);
        if(step==Onboarding.MERGE)mergeDemo(c,51,top+36,theme,phase);
        else if(step==Onboarding.SHAKE)phoneDemo(c,51,top+36,ink,phase);
        else if(step==Onboarding.LAUNCH)launchDemo(c,51,top+36,theme,phase);
        else {
            round(c,32,top+21,70,top+49,9,theme.forTier(4));
            fill( ConsoleUi.ink(theme.forTier(4)));path.reset();
            path.moveTo(47,top+27);path.lineTo(47,top+43);path.lineTo(61,top+35);path.close();c.drawPath(path,paint);
        }
        text(c,"TUTORIAL  "+(step+1)+"/4",94,top+19,11,theme.onSurfaceMuted,true,205);
        text(c,title,94,top+41,21,ink,true,205);
        text(c,hint,94,top+58,12,ink,false,205);
        round(c,TutorialLayout.SKIP_LEFT,top+8,TutorialLayout.SKIP_RIGHT,top+64,16,0xFF322E32);
        text(c,"Salta",329,top+41,15,Palette.NEUTRAL_SURFACE,true,63);
        for(int i=0;i<4;i++)round(c,94+i*49,top+66,138+i*49,top+70,2,i<=step?ink:0xFFB9ABB6);
    }
    private void mergeDemo(Canvas c,float x,float y,Palette.Theme theme,float phase){
        float p=Math.min(1f,phase/.66f);
        if(p<.76f){
            float offset=17f*(1-p/.9f);
            fill(theme.forTier(1));c.drawCircle(x-offset,y,10,paint);c.drawCircle(x+offset,y,10,paint);
        }else{
            fill(theme.forTier(2));c.drawCircle(x,y,14+2*(1-p),paint);
        }
    }
    private void launchDemo(Canvas c,float x,float y,Palette.Theme theme,float phase){
        arrow(c,x,y+6,21,true,phase,theme.onSurface);
        fill(theme.forTier(2));c.drawCircle(x,y+15-7*phase,9,paint);
    }
    private void phoneDemo(Canvas c,float x,float y,int ink,float phase){
        c.save();c.rotate((float)Math.sin(phase*2*Math.PI)*13f,x,y);
        stroke(ink,2.6f);c.drawRoundRect(x-10,y-17,x+10,y+17,4,4,paint);
        c.drawLine(x-3,y+12,x+3,y+12,paint);c.restore();
        stroke(ink,2f);c.drawLine(x-24,y-8,x-19,y-13,paint);c.drawLine(x-24,y+4,x-19,y-1,paint);
        c.drawLine(x+19,y+1,x+24,y-4,paint);c.drawLine(x+19,y+13,x+24,y+8,paint);paint.setStyle(Paint.Style.FILL);
    }
}
