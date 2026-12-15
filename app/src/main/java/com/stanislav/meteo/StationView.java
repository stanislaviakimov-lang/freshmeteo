package com.stanislav.meteo;
import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Paint;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import java.util.Random;

public class StationView extends View {
    public final Prefs p; public final Weather wx; public final Sound snd;
    private final Face[] faces;
    private float pos; private int face;
    private ValueAnimator anim;
    private float downY, downPos, lastY, vel;
    private long downT, lastT; private boolean moved;
    private float shiftX, shiftY, tShiftX, tShiftY; private long nextShift;
    private long labelUntil; private final Random rnd=new Random();
    private final Paint layer=new Paint();
    private final long t0=SystemClock.uptimeMillis();
    private boolean running=true;
    public Runnable onLongPress;
    public interface FaceListener { void onFace(int i); }
    public FaceListener faceListener;

    public StationView(Context c, Prefs p, Weather wx, Sound snd){
        super(c);
        this.p=p; this.wx=wx; this.snd=snd;
        faces=new Face[]{new GradientFace(),new PixelCatFace(),new NyanFace(),new NewYearFace(),new TvFace()};
        face=Math.max(0,Math.min(4,p.face)); pos=face;
        ColorMatrix m=new ColorMatrix();
        m.set(new float[]{1.1f,0,0,0,30, 0.25f,0,0,0,0, 0.15f,0,0,0,0, 0,0,0,1,0});
        layer.setColorFilter(new ColorMatrixColorFilter(m));
    }
    public int face(){ return face; }
    public void setRunning(boolean r){ running=r; if(r) invalidate(); }
    public void goTo(int i){
        final int target=Math.max(0,Math.min(4,i));
        if(anim!=null){ anim.cancel(); anim=null; }
        if(Math.abs(pos-target)<0.001f){ pos=target; face=target; invalidate(); return; }
        anim=ValueAnimator.ofFloat(pos,target);
        anim.setDuration(420);
        anim.setInterpolator(new DecelerateInterpolator(1.6f));
        anim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener(){
            public void onAnimationUpdate(ValueAnimator a){ pos=(Float)a.getAnimatedValue(); invalidate(); }
        });
        final boolean[] cancelled={false};
        anim.addListener(new AnimatorListenerAdapter(){
            @Override public void onAnimationCancel(Animator a){ cancelled[0]=true; }
            @Override public void onAnimationEnd(Animator a){
                if(cancelled[0]) return;
                pos=target; face=target; p.face=face; p.save();
                labelUntil=SystemClock.uptimeMillis()+1800;
                snd.tick();
                if(faceListener!=null) faceListener.onFace(face);
                invalidate();
            }
        });
        anim.start();
    }
    public void tap(){
        if(face==4){ TvFace tv=(TvFace)faces[4]; tv.staticBurst=1; tv.channel=tv.channel%8+1; snd.tick(); }
        else if(face==2){ snd.tick(); }
        invalidate();
    }
    @Override public boolean onTouchEvent(MotionEvent e){
        float h=getHeight(); if(h<=0) return true;
        switch(e.getActionMasked()){
            case MotionEvent.ACTION_DOWN:
                if(anim!=null){ anim.cancel(); anim=null; }
                downY=e.getY(); downPos=pos; downT=System.currentTimeMillis();
                lastY=downY; lastT=downT; vel=0; moved=false;
                return true;
            case MotionEvent.ACTION_MOVE:
                float dy=e.getY()-downY;
                if(Math.abs(dy)>12) moved=true;
                long now=System.currentTimeMillis();
                float dt=Math.max(1,now-lastT);
                vel=(lastY-e.getY())/dt/h; lastY=e.getY(); lastT=now;
                pos=downPos-dy/h;
                if(pos<0) pos*=0.35f;
                if(pos>4) pos=4+(pos-4)*0.35f;
                invalidate();
                return true;
            case MotionEvent.ACTION_UP:
                if(!moved){
                    if(System.currentTimeMillis()-downT>650){ if(onLongPress!=null) onLongPress.run(); }
                    else tap();
                    return true;
                }
                goTo(Math.round(pos+vel*220));
                return true;
            case MotionEvent.ACTION_CANCEL:
                goTo(Math.round(pos));
                return true;
        }
        return true;
    }
    @Override protected void onDraw(Canvas c){
        long t=SystemClock.uptimeMillis()-t0;
        float w=getWidth(), h=getHeight();
        c.drawColor(0xFF000000);
        if(p.shift){
            if(t>nextShift){
                nextShift=t+45000;
                float d=getResources().getDisplayMetrics().density;
                tShiftX=(rnd.nextFloat()*12-6)*d; tShiftY=(rnd.nextFloat()*12-6)*d;
            }
            shiftX+=(tShiftX-shiftX)*0.02f; shiftY+=(tShiftY-shiftY)*0.02f;
        }else{ shiftX=0; shiftY=0; }
        int save=c.save();
        if(p.night) c.saveLayer(0,0,w,h,layer);
        c.translate(shiftX,shiftY);
        for(int i=0;i<5;i++){
            float off=(i-pos)*h;
            if(off>-h&&off<h){
                int s2=c.save(); c.translate(0,off);
                faces[i].draw(c,w,h,t,p,wx);
                c.restoreToCount(s2);
            }
        }
        float dx=w*0.965f;
        Art.P.setShader(null); Art.P.setStyle(Paint.Style.FILL);
        for(int i=0;i<5;i++){
            float dy=h/2+(i-2)*0.035f*h;
            boolean on=i==face;
            Art.P.setAlpha(255);
            Art.P.setColor(on? p.palB():0xFF3A3A46);
            if(on) c.drawRoundRect(dx-0.006f*w,dy-0.018f*h,dx+0.006f*w,dy+0.018f*h,6,6,Art.P);
            else c.drawCircle(dx,dy,0.006f*w,Art.P);
        }
        if(t<labelUntil){
            int al=(int)(255*Math.min(1f,(labelUntil-t)/500f));
            Art.text(c,faces[face].name(),w/2,0.045f*h,0.024f*h,(al<<24)|0xCFCDDC,1,true);
        }
        c.restoreToCount(save);
        if(running&&getWindowVisibility()==VISIBLE) postInvalidateOnAnimation();
    }
}
