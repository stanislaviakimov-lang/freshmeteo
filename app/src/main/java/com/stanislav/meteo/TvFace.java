package com.stanislav.meteo;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import java.util.Calendar;
import java.util.Locale;
import java.util.Random;

/** «Кот у окна» внутри старого CRT-телевизора. */
public class TvFace implements Face {
    private final Random rnd=new Random(3);
    private final float[] snX=new float[70], snY=new float[70], snV=new float[70];
    public float staticBurst=0;
    public int channel=7;
    public TvFace(){ for(int i=0;i<70;i++){ snX[i]=rnd.nextFloat(); snY[i]=rnd.nextFloat(); snV[i]=0.05f+rnd.nextFloat()*0.1f; } }
    public String name(){ return "Ретро-ТВ · кот у окна"; }
    public void draw(Canvas c,float w,float h,long t,Prefs p,Weather wx){
        Paint P=Art.P; P.setStyle(Paint.Style.FILL); P.setShader(null); P.setAlpha(255);
        float u=h/100f, sp=p.spd();
        // антенны (рисуем вверх от точки крепления)
        P.setColor(0xFF3A2718);
        c.save(); c.translate(0.30f*w,0.06f*h); c.rotate(-24);
        c.drawRect(-u*0.4f,-h*0.055f,u*0.4f,0,P);
        P.setColor(0xFF5A4030); c.drawCircle(0,-h*0.055f,u*0.9f,P); c.restore();
        P.setColor(0xFF3A2718);
        c.save(); c.translate(0.34f*w,0.06f*h); c.rotate(20);
        c.drawRect(-u*0.4f,-h*0.045f,u*0.4f,0,P);
        P.setColor(0xFF5A4030); c.drawCircle(0,-h*0.045f,u*0.9f,P); c.restore();
        // корпус
        P.setColor(0xFF4A3320); c.drawRoundRect(0.015f*w,0.03f*h,0.985f*w,0.97f*h,u*3,u*3,P);
        P.setColor(0xFF6B4A2F); c.drawRoundRect(0.025f*w,0.05f*h,0.975f*w,0.95f*h,u*2.5f,u*2.5f,P);
        float sx=0.05f*w, sy=0.09f*h, sw=0.66f*w, sh=0.80f*h;
        Path clip=new Path(); clip.addRoundRect(sx,sy,sx+sw,sy+sh,u*4,u*4,Path.Direction.CW);
        c.save(); c.clipPath(clip);
        P.setColor(0xFF0A1220); c.drawRect(sx,sy,sx+sw,sy+sh,P);
        float wx0=sx+sw*0.12f, wy0=sy+sh*0.10f, ww=sw*0.62f, wh=sh*0.60f;
        P.setColor(0xFF2A3548); c.drawRect(wx0-u,wy0-u,wx0+ww+u,wy0+wh+u,P);
        P.setColor(0xFF0E1B30); c.drawRect(wx0,wy0,wx0+ww,wy0+wh,P);
        int n=(int)(70*p.particles/100f);
        for(int i=0;i<n;i++){
            snY[i]+=snV[i]*0.016f*sp; if(snY[i]>1) snY[i]=0;
            P.setColor(0xFFE8F2FF);
            float px2=wx0+snX[i]*ww, py=wy0+snY[i]*wh;
            c.drawRect(px2,py,px2+u*0.7f,py+u*0.7f,P);
        }
        P.setColor(0xFFDDE8F5); c.drawRect(wx0,wy0+wh-u*1.5f,wx0+ww,wy0+wh,P);
        float sill=wy0+wh;
        P.setColor(0xFF3A2A18); c.drawRect(sx+sw*0.06f,sill,sx+sw*0.86f,sill+u*3,P);
        Pixel.windowCat(c,sx+sw*0.30f,sill-u*24,u*1.5f);
        Pixel.text(c,"AV-1",sx+sw*0.04f,sy+sh*0.05f,u*0.8f,0xFF63F58A,0);
        Calendar cal=Calendar.getInstance();
        int hh=cal.get(Calendar.HOUR_OF_DAY); if(!p.h24){ hh=hh%12; if(hh==0)hh=12; }
        Pixel.text(c,String.format(Locale.US,"%02d:%02d",hh,cal.get(Calendar.MINUTE)),sx+sw*0.96f,sy+sh*0.05f,u*0.9f,0xFF63F58A,2);
        Pixel.weather(c,Weather.kind(wx.code),sx+sw*0.80f,sy+sh*0.20f,u*1.1f);
        Pixel.text(c,Weather.fmt(wx.temp)+"°",sx+sw*0.96f,sy+sh*0.26f,u*1.0f,0xFF7FE7FF,2);
        Pixel.fitText(c,Weather.shortCond(wx.code),sx+sw*0.96f,sy+sh*0.36f,sw*0.24f,u*0.6f,0xFF7FE7FF,2);
        String[] lb=wx.weekLabels();
        for(int i=0;i<7;i++){
            float cx=sx+sw*(0.07f+0.86f/7*(i+0.5f));
            Pixel.text(c,lb[i],cx,sy+sh*0.84f,u*0.5f,0xFF9FB6C8,1);
            Pixel.text(c,Weather.fmt(wx.dHi[i])+"°/"+Weather.fmt(wx.dLo[i])+"°",cx,sy+sh*0.90f,u*0.5f,0xFFE8F2FF,1);
        }
        int scanA=(int)(p.scan*0.9f);
        P.setColor((scanA<<24)|0x000000);
        for(float y=sy;y<sy+sh;y+=u*0.9f) c.drawRect(sx,y,sx+sw,y+u*0.35f,P);
        float roll=(t*0.02f*sp)%(sh+u*20)-u*10;
        P.setColor(0x14FFFFFF); c.drawRect(sx,sy+roll,sx+sw,sy+roll+u*6,P);
        if(staticBurst>0){
            int al=(int)(staticBurst*200);
            for(int i=0;i<220;i++){
                P.setColor((al<<24)|0xFFFFFF);
                float rx=sx+rnd.nextFloat()*sw, ry=sy+rnd.nextFloat()*sh;
                c.drawRect(rx,ry,rx+2,ry+2,P);
            }
            staticBurst=Math.max(0,staticBurst-0.03f);
        }
        P.setShader(new RadialGradient(sx+sw/2,sy+sh/2,Math.max(sw,sh)*0.72f,
            new int[]{0x00000000,0x00000000,0xB4000000},new float[]{0f,0.62f,1f},Shader.TileMode.CLAMP));
        c.drawRect(sx,sy,sx+sw,sy+sh,P); P.setShader(null);
        P.setColor(0x0DFFFFFF);
        Path gl=new Path(); gl.moveTo(sx+sw*0.05f,sy); gl.lineTo(sx+sw*0.3f,sy); gl.lineTo(sx+sw*0.1f,sy+sh); gl.lineTo(sx,sy+sh); gl.close();
        c.drawPath(gl,P);
        c.restore();
        // правая панель
        float px3=0.74f*w;
        P.setColor(0xFF2A1C10); c.drawRoundRect(px3,0.09f*h,0.96f*w,0.90f*h,u*2,u*2,P);
        Pixel.text(c,String.format(Locale.US,"CH-%02d",channel),px3+0.02f*w,0.12f*h,u*0.8f,0xFF63F58A,0);
        P.setColor(0xFF111111); c.drawRoundRect(px3+0.015f*w,0.17f*h,0.945f*w,0.26f*h,u,u,P);
        Pixel.fitText(c,Weather.fmt(wx.temp)+"° "+Weather.shortCond(wx.code),0.85f*w,0.195f*h,0.17f*w,u*0.62f,0xFF7FE7FF,1);
        for(int k=0;k<2;k++){
            float ky=0.34f*h+k*0.14f*h, kx=0.85f*w;
            P.setColor(0xFFD9C9A8); c.drawCircle(kx,ky,u*4,P);
            P.setColor(0xFF2A1C10);
            c.save(); c.rotate(k==0? (t*0.004f*sp)%360 : 40,kx,ky);
            c.drawRect(kx-u*0.5f,ky-u*3.4f,kx+u*0.5f,ky-u*1.2f,P); c.restore();
        }
        P.setColor(0xFF1A1208);
        for(int i=0;i<7;i++) c.drawRect(px3+0.02f*w,0.55f*h+i*u*1.6f,0.945f*w,0.55f*h+i*u*1.6f+u*0.7f,P);
        Pixel.text(c,"МЕТЕО-ТВ",0.85f*w,0.72f*h,u*0.6f,0xFFD9C9A8,1);
        Pixel.text(c,"СССР · 1987",0.85f*w,0.78f*h,u*0.5f,0xFF8A7A5A,1);
        P.setColor(0xFFFF3B3B); c.drawCircle(0.945f*w,0.855f*h,u*0.9f,P);
        // бегущая строка-совет на корпусе
        String adv=Weather.upper(wx.advice()[1]);
        float pxs=u*0.7f, tw=Pixel.width(adv,pxs), gap=w*0.2f, period=tw+gap;
        float off=(t*0.05f*sp)%period;
        c.save(); c.clipRect(0.05f*w,0.905f*h,0.71f*w,0.965f*h);
        Pixel.text(c,adv,0.71f*w-off,0.915f*h,pxs,0xFFFFC96B,0);
        Pixel.text(c,adv,0.71f*w-off+period,0.915f*h,pxs,0xFFFFC96B,0);
        c.restore();
    }
}
