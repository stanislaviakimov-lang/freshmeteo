package com.stanislav.meteo;
import android.graphics.Canvas;
import android.graphics.Paint;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Random;

public class NewYearFace implements Face {
    private static final int[] CONF={0xFFFF3B3B,0xFFFFE14D,0xFF3BDB6F,0xFF3B9DFF,0xFFFF7BAC,0xFF8A5CFF,0xFF35E0FF};
    private final Random rnd=new Random(12);
    private final float[] bx=new float[14], bh=new float[14];
    private final float[] cfX=new float[60], cfY=new float[60], cfV=new float[60];
    private final int[] cfC=new int[60];
    private final ArrayList<float[]> bursts=new ArrayList<float[]>();
    private long lastBurst=0;
    public NewYearFace(){
        for(int i=0;i<14;i++){ bx[i]=i/14f; bh[i]=0.25f+rnd.nextFloat()*0.5f; }
        for(int i=0;i<60;i++){ cfX[i]=rnd.nextFloat(); cfY[i]=rnd.nextFloat(); cfV[i]=0.02f+rnd.nextFloat()*0.05f; cfC[i]=CONF[i%CONF.length]; }
    }
    public String name(){ return "Новый год · неон"; }
    public void draw(Canvas c,float w,float h,long t,Prefs p,Weather wx){
        Paint P=Art.P; P.setStyle(Paint.Style.FILL); P.setShader(null); P.setAlpha(255);
        float sp=p.spd(), u=h/100f;
        for(int i=0;i<14;i++){
            float bw=w*0.055f, x=bx[i]*w*0.78f, hh2=bh[i]*h*0.55f, y=h*0.88f-hh2;
            P.setColor(0xFF141428); c.drawRect(x,y,x+bw,h*0.88f,P);
            int wc = i%2==0? 0xFF4FD8 : 0x35E0FF;
            for(int wy=0;wy<6;wy++) for(int wx2=0;wx2<3;wx2++){
                if(((i*7+wy*3+wx2)%4)==0) continue;
                int al=(int)(120+100*Math.sin(t*0.001+i+wy));
                P.setColor((Math.max(0,Math.min(255,al))<<24)|(wc&0xFFFFFF));
                c.drawRect(x+bw*0.15f+wx2*bw*0.28f, y+hh2*0.1f+wy*hh2*0.14f,
                           x+bw*0.15f+wx2*bw*0.28f+bw*0.14f, y+hh2*0.1f+wy*hh2*0.14f+hh2*0.06f,P);
            }
        }
        if(t-lastBurst>(long)(1400/sp) && bursts.size()<6){
            lastBurst=t; bursts.add(new float[]{0.3f+rnd.nextFloat()*0.6f,0.08f+rnd.nextFloat()*0.22f,0});
        }
        for(int i=bursts.size()-1;i>=0;i--){
            float[] b=bursts.get(i); b[2]+=0.016f*sp;
            if(b[2]>1.6f){ bursts.remove(i); continue; }
            int col=CONF[(i*3)%CONF.length];
            int al=(int)(255*Math.max(0,1-b[2]/1.6f));
            P.setColor((al<<24)|(col&0xFFFFFF));
            for(int r2=0;r2<14;r2++){
                double a=Math.PI*2*r2/14; float rad=b[2]*h*0.22f;
                float px2=b[0]*w+(float)Math.cos(a)*rad, py=b[1]*h+(float)Math.sin(a)*rad+b[2]*b[2]*h*0.05f;
                c.drawRect(px2-1.5f,py-1.5f,px2+1.5f,py+1.5f,P);
            }
        }
        int n=(int)(60*p.particles/100f);
        for(int i=0;i<n;i++){
            cfY[i]+=cfV[i]*0.016f*sp;
            if(cfY[i]>1){ cfY[i]=0; cfX[i]=rnd.nextFloat(); }
            P.setColor(cfC[i]);
            c.drawRect(cfX[i]*w,cfY[i]*h,cfX[i]*w+3,cfY[i]*h+5,P);
        }
        P.setColor(0xC8000000); c.drawRect(0,0.74f*h,w,h,P);
        Calendar cal=Calendar.getInstance();
        int hh=cal.get(Calendar.HOUR_OF_DAY); if(!p.h24){ hh=hh%12; if(hh==0)hh=12; }
        Pixel.glowText(c,String.format("%02d:%02d",hh,cal.get(Calendar.MINUTE)),0.5f*w,0.08f*h,u*2.6f*(p.scale/100f),0xFF9FF3FF,0x35E0FF,130,1);
        Pixel.text(c,"31 ДЕКАБРЯ · НОВЫЙ ГОД",0.5f*w,0.30f*h,u*0.9f,0xFFFF7BAC,1);
        Pixel.text(c,"ДО НГ: "+wx.daysToNewYear()+" ДН.",0.5f*w,0.36f*h,u*0.7f,0xFF8B8FA3,1);
        Pixel.weather(c,Weather.kind(wx.code),0.84f*w,0.42f*h,u*1.2f);
        Pixel.text(c,Weather.fmt(wx.temp)+"°",0.95f*w,0.46f*h,u*1.1f,0xFF7FE7FF,2);
        Pixel.text(c,"ПРАЗДНИК",0.95f*w,0.55f*h,u*0.6f,0xFFFF7BAC,2);
        String[] lb=wx.weekLabels();
        for(int i=0;i<7;i++){
            float cx=(0.045f+(0.91f/7)*(i+0.5f))*w;
            Pixel.text(c,lb[i],cx,0.78f*h,u*0.55f,0xFF8B8FA3,1);
            Pixel.text(c,Weather.fmt(wx.dHi[i])+"°/"+Weather.fmt(wx.dLo[i])+"°",cx,0.83f*h,u*0.55f,0xFFC9CDDC,1);
        }
        Pixel.glowText(c,"С НАСТУПАЮЩИМ!",0.5f*w,0.92f*h,u*1.0f,0xFFFFC96B,0xFFB340,110,1);
    }
}
