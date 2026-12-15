package com.stanislav.meteo;
import android.graphics.Canvas;
import java.util.Calendar;

public class GradientFace implements Face {
    public String name(){ return "Градиент · StandBy"; }
    public void draw(Canvas c,float w,float h,long t,Prefs p,Weather wx){
        Calendar cal=Calendar.getInstance();
        int hh=cal.get(Calendar.HOUR_OF_DAY); if(!p.h24){ hh=hh%12; if(hh==0)hh=12; }
        String clock=String.format("%02d:%02d",hh,cal.get(Calendar.MINUTE));
        float glow=p.glow/100f;
        float cw=Art.clock(c,clock,0.045f*w,0.09f*h,0.30f*h*(p.scale/100f),p.palA(),p.palB(),glow,0.56f*w);
        if(p.seconds)
            Art.text(c,String.format("%02d",cal.get(Calendar.SECOND)),0.045f*w+cw+0.014f*w,0.36f*h,0.05f*h,0xFF8B8FA3,0,true);
        Art.text(c,wx.dateStr(),0.045f*w,0.50f*h,0.032f*h,0xFF8B8FA3,0,true);
        Art.text(c,wx.city,0.955f*w,0.115f*h,0.026f*h,0xFF767B90,2,true);
        Art.weather(c,Weather.kind(wx.code),0.70f*w,0.26f*h,0.10f*h);
        Art.gradText(c,Weather.fmt(wx.temp)+"°",0.955f*w,0.36f*h,0.185f*h,0xFFB9F0FF,0xFF3FA9FF,2,glow);
        Art.text(c,Weather.cond(wx.code)+" · ощущается "+Weather.fmt(wx.feels)+"°",0.955f*w,0.475f*h,0.028f*h,0xFF9FB6C8,2,false);
        String[] lb=wx.weekLabels();
        for(int i=0;i<7;i++){
            float cx=(0.045f+(0.91f/7)*(i+0.5f))*w;
            Art.text(c,lb[i],cx,0.60f*h,0.026f*h, i==0?p.palB():0xFF767B90,1,true);
            Art.weather(c,Weather.kind(wx.dCode[i]),cx,0.685f*h,0.045f*h);
            Art.text(c,Weather.fmt(wx.dHi[i])+"°",cx,0.79f*h,0.036f*h,0xFFF2F2F6,1,true);
            Art.text(c,Weather.fmt(wx.dLo[i])+"°",cx,0.845f*h,0.028f*h,0xFF67718A,1,true);
        }
        String[] adv=wx.advice();
        float size=0.030f*h, iconS=0.020f*h, gap=0.018f*h, ay=0.945f*h;
        float tw=Art.measure(adv[1],size,true);
        float total=iconS*2+gap+tw, startX=0.5f*w-total/2;
        Art.adviceIcon(c,adv[0],startX+iconS,ay-0.010f*h,iconS,0xFFFFB340);
        Art.glowText(c,adv[1],startX+iconS*2+gap,ay,size,0xFFFFB340,0xFFFFB340,0,true,glow*0.6f);
    }
}
