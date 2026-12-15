package com.stanislav.meteo;
import android.graphics.Canvas;
import android.graphics.Paint;
import java.util.Calendar;
import java.util.Random;

public class NyanFace implements Face {
    private static final int[] RB={0xFFFF3B3B,0xFFFF9F1A,0xFFFFE14D,0xFF3BDB6F,0xFF3B9DFF,0xFF8A5CFF};
    private final Random rnd=new Random(7);
    private final float[] starX=new float[40], starY=new float[40], starP=new float[40];
    private final Paint ghost=new Paint();
    public NyanFace(){ for(int i=0;i<40;i++){ starX[i]=rnd.nextFloat(); starY[i]=rnd.nextFloat(); starP[i]=rnd.nextFloat()*6.28f; } }
    public String name(){ return "Nyan Cat · полёт"; }
    public void draw(Canvas c,float w,float h,long t,Prefs p,Weather wx){
        float u=h/100f, sp=p.spd();
        Paint P=Art.P; P.setStyle(Paint.Style.FILL); P.setShader(null); P.setAlpha(255);
        int n=(int)(40*p.particles/100f);
        for(int i=0;i<n;i++){
            float tw=0.35f+0.65f*(0.5f+0.5f*(float)Math.sin(t*0.002*sp+starP[i]));
            P.setColor((Math.min(255,(int)(tw*255))<<24)|0xF6E7B2);
            float s=u*(0.5f+starP[i]*0.12f);
            c.drawRect(starX[i]*w-s,starY[i]*h*0.7f-s,starX[i]*w+s,starY[i]*h*0.7f+s,P);
        }
        float catX=0.58f*w+(float)Math.sin(t*0.0006*sp)*0.02f*w;
        float catY=0.28f*h+(float)Math.sin(t*0.0021*sp)*0.02f*h;
        float band=u*1.5f;
        for(int b=0;b<6;b++){
            P.setColor(RB[b]); P.setAlpha(255);
            for(float x=0;x<catX;x+=u*2){
                float y=catY+u*6+b*band+(float)Math.sin(x*0.012f/u+t*0.004*sp)*u*1.2f;
                c.drawRect(x,y,x+u*2+1,y+band+1,P);
            }
        }
        int frame=(int)(t/120);
        for(int g=3;g>=1;g--){
            float gx=catX-g*u*7;
            ghost.setAlpha(46/g);
            int sv=c.saveLayer(gx-u*6,catY-u*3,gx+u*45,catY+u*26,ghost);
            Pixel.flyingCat(c,gx,catY,u*1.5f,frame);
            c.restoreToCount(sv);
        }
        P.setColor(0xFFEDEDED); P.setAlpha(200);
        for(int i=0;i<5;i++){
            float ly=catY+u*(2+i*3);
            float lx=catX-u*(14+((t*0.02f*sp+i*37)%30));
            c.drawRect(lx,ly,lx+u*8,ly+u*0.6f,P);
        }
        P.setAlpha(255);
        Pixel.flyingCat(c,catX,catY,u*1.5f,frame);
        Calendar cal=Calendar.getInstance();
        int hh=cal.get(Calendar.HOUR_OF_DAY); if(!p.h24){ hh=hh%12; if(hh==0)hh=12; }
        Pixel.glowText(c,String.format("%02d:%02d",hh,cal.get(Calendar.MINUTE)),0.04f*w,0.05f*h,u*1.4f,0xFFFFD7EE,0xFF5FC8,130,0);
        if(p.seconds) Pixel.text(c,String.format("%02d",cal.get(Calendar.SECOND)),0.04f*w+Pixel.width("00:00",u*1.4f)+u,0.10f*h,u*0.8f,0xFF8B8FA3,0);
        Pixel.fitText(c,wx.city,0.96f*w,0.05f*h,0.32f*w,u*0.6f,0xFF8B8FA3,2);
        Pixel.weather(c,Weather.kind(wx.code),0.80f*w,0.09f*h,u*1.1f);
        Pixel.text(c,Weather.fmt(wx.temp)+"°",0.96f*w,0.13f*h,u*1.0f,0xFF7FE7FF,2);
        Pixel.text(c,"ПОЛЁТ NIAN",0.5f*w,0.60f*h,u*1.1f,0xFF7FE7FF,1);
        Pixel.text(c,"СКОРОСТЬ: 8-БИТ",0.5f*w,0.665f*h,u*0.7f,0xFF7FE7FF,1);
        String[] lb=wx.weekLabels();
        for(int i=0;i<7;i++){
            float cx=(0.045f+(0.91f/7)*(i+0.5f))*w;
            Pixel.text(c,lb[i],cx,0.76f*h,u*0.55f, i==0?0xFFFF7BAC:0xFF8B8FA3,1);
            Pixel.weather(c,Weather.kind(wx.dCode[i]),cx-u*2.2f,0.80f*h,u*0.8f);
            Pixel.text(c,Weather.fmt(wx.dHi[i])+"°/"+Weather.fmt(wx.dLo[i])+"°",cx,0.885f*h,u*0.55f,0xFFC9CDDC,1);
        }
        Pixel.fitText(c,"Кот Nian летит к тебе на радуге!",0.5f*w,0.945f*h,0.9f*w,u*0.7f,0xFFFFC96B,1);
    }
}
