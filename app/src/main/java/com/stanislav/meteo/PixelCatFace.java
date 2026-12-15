package com.stanislav.meteo;
import android.graphics.Canvas;
import java.util.Calendar;

public class PixelCatFace implements Face {
    public String name(){ return "Пиксель-кот"; }
    public void draw(Canvas c,float w,float h,long t,Prefs p,Weather wx){
        float u=h/100f;
        Pixel.catHead(c,0.03f*w,0.06f*h,u*1.15f);
        Calendar cal=Calendar.getInstance();
        int hh=cal.get(Calendar.HOUR_OF_DAY); if(!p.h24){ hh=hh%12; if(hh==0)hh=12; }
        String clock=String.format("%02d:%02d",hh,cal.get(Calendar.MINUTE));
        float px=u*2.4f*(p.scale/100f);
        float maxW=0.52f*w;
        if(Pixel.width(clock,px)>maxW) px=px*maxW/Pixel.width(clock,px);
        int glowA=Math.min(255,p.glow*2);
        Pixel.glowText(c,clock,0.165f*w,0.06f*h,px,0xFFFFD7EE,p.palA()&0xFFFFFF,glowA,0);
        if(p.seconds)
            Pixel.text(c,String.format("%02d",cal.get(Calendar.SECOND)),0.165f*w+Pixel.width(clock,px)+u*1.5f,0.155f*h,u*0.9f,0xFF8B8FA3,0);
        String[] lb=wx.weekLabels();
        float sx=0.165f*w;
        for(int i=0;i<7;i++){
            float bx=sx+i*(u*5.2f);
            if(i==0){
                Art.P.setColor(0xFFF2F2F6); Art.P.setStyle(android.graphics.Paint.Style.FILL); Art.P.setShader(null); Art.P.setAlpha(255);
                c.drawRect(bx-u*0.6f,0.25f*h,bx+u*4.4f,0.305f*h,Art.P);
                Pixel.text(c,lb[i],bx,0.26f*h,u*0.62f,0xFF000000,0);
            }else Pixel.text(c,lb[i],bx,0.26f*h,u*0.62f,0xFF8B8FA3,0);
        }
        Pixel.text(c,wx.dateStr(),0.165f*w,0.335f*h,u*0.8f,0xFFFF7BAC,0);
        Pixel.fitText(c,wx.city,0.965f*w,0.05f*h,0.34f*w,u*0.6f,0xFF8B8FA3,2);
        Pixel.weather(c,Weather.kind(wx.code),0.80f*w,0.10f*h,u*1.5f);
        Pixel.glowText(c,Weather.fmt(wx.temp)+"°",0.965f*w,0.235f*h,u*1.5f,0xFF7FE7FF,0x35E0FF,90,2);
        Pixel.text(c,Weather.shortCond(wx.code),0.965f*w,0.345f*h,u*0.7f,0xFF7FE7FF,2);
        for(int i=0;i<7;i++){
            float cx=(0.045f+(0.91f/7)*(i+0.5f))*w;
            Pixel.text(c,lb[i],cx,0.475f*h,u*0.62f, i==0?0xFFF2F2F6:0xFF8B8FA3,1);
            Pixel.weather(c,Weather.kind(wx.dCode[i]),cx-u*2.6f,0.53f*h,u*0.95f);
            Pixel.text(c,Weather.fmt(wx.dHi[i])+"°",cx,0.665f*h,u*0.8f,0xFFF2F2F6,1);
            Pixel.text(c,Weather.fmt(wx.dLo[i])+"°",cx,0.735f*h,u*0.65f,0xFF67718A,1);
        }
        String[] adv=wx.advice();
        Pixel.hat(c,0.05f*w,0.865f*h,u*0.8f,0xFFFFB340);
        Pixel.fitText(c,adv[1],0.53f*w,0.885f*h,0.84f*w,u*0.72f,0xFFFFC96B,1);
    }
}
