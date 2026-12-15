package com.stanislav.meteo;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;
import android.graphics.Typeface;

/** Векторные помощники для градиентного дизайна StandBy. */
public class Art {
    public static final Paint P=new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Path[] DIG=new Path[10];
    private static final Matrix M=new Matrix();
    private static final float UNIT_W=508f, SPAN_W=524f;
    static{
        DIG[0]=new Path(); DIG[0].addOval(8,8,92,152,Path.Direction.CW);
        DIG[1]=new Path(); DIG[1].moveTo(30,26); DIG[1].lineTo(58,8); DIG[1].lineTo(58,152);
        DIG[2]=new Path(); DIG[2].moveTo(12,42); DIG[2].quadTo(12,8,50,8); DIG[2].quadTo(88,8,88,44);
        DIG[2].quadTo(88,74,52,98); DIG[2].lineTo(14,150); DIG[2].lineTo(88,150);
        DIG[3]=new Path(); DIG[3].moveTo(16,26); DIG[3].quadTo(50,0,74,22); DIG[3].quadTo(94,44,58,76);
        DIG[3].quadTo(96,102,76,134); DIG[3].quadTo(52,160,14,138);
        DIG[4]=new Path(); DIG[4].moveTo(64,152); DIG[4].lineTo(64,10); DIG[4].lineTo(10,108); DIG[4].lineTo(92,108);
        DIG[5]=new Path(); DIG[5].moveTo(82,10); DIG[5].lineTo(26,10); DIG[5].lineTo(20,74);
        DIG[5].quadTo(52,58,74,76); DIG[5].quadTo(96,96,80,132); DIG[5].quadTo(60,160,16,140);
        DIG[6]=new Path(); DIG[6].moveTo(78,10); DIG[6].quadTo(26,44,20,104);
        DIG[6].moveTo(50,70); DIG[6].quadTo(90,70,90,112); DIG[6].quadTo(90,152,50,152);
        DIG[6].quadTo(12,152,12,112); DIG[6].quadTo(12,70,50,70);
        DIG[7]=new Path(); DIG[7].moveTo(12,10); DIG[7].lineTo(88,10); DIG[7].lineTo(42,152);
        DIG[8]=new Path(); DIG[8].addOval(14,6,86,78,Path.Direction.CW); DIG[8].addOval(10,74,90,154,Path.Direction.CW);
        DIG[9]=new Path(); DIG[9].moveTo(22,150); DIG[9].quadTo(74,116,80,56);
        DIG[9].moveTo(50,8); DIG[9].quadTo(90,8,90,48); DIG[9].quadTo(90,88,50,88);
        DIG[9].quadTo(10,88,10,48); DIG[9].quadTo(10,8,50,8);
    }
    /** Часы со скруглёнными цифрами и непрерывным градиентом. Возвращает ширину в px. */
    public static float clock(Canvas c,String hhmm,float x,float y,float hgt,int a,int b,float glow,float maxW){
        float u=hgt/160f;
        if(u*UNIT_W>maxW) u=maxW/UNIT_W;
        LinearGradient sh=new LinearGradient(0,0,SPAN_W,0,a,b,Shader.TileMode.CLAMP);
        c.save(); c.translate(x,y); c.scale(u,u);
        P.setStyle(Paint.Style.STROKE); P.setStrokeCap(Paint.Cap.ROUND); P.setStrokeJoin(Paint.Join.ROUND);
        P.setShader(sh);
        for(int pass=0;pass<3;pass++){
            float sw = pass==0? 52f : pass==1? 40f : 30f;
            int al = pass==0? (int)(46*glow) : pass==1? (int)(85*glow) : 255;
            if(al<=0) continue;
            P.setAlpha(al); P.setStrokeWidth(sw);
            float dx=0;
            for(int i=0;i<hhmm.length();i++){
                char ch=hhmm.charAt(i);
                M.setTranslate(-dx,0); sh.setLocalMatrix(M);
                if(ch==':'){
                    P.setStyle(Paint.Style.FILL);
                    c.drawCircle(dx+22,52,15,P); c.drawCircle(dx+22,112,15,P);
                    P.setStyle(Paint.Style.STROKE);
                    dx+=60;
                }else{
                    int d=ch-'0'; if(d<0||d>9){ dx+=116; continue; }
                    c.save(); c.translate(dx,0); c.drawPath(DIG[d],P); c.restore();
                    dx+=116;
                }
            }
        }
        c.restore();
        P.setAlpha(255); P.setShader(null); P.setStyle(Paint.Style.FILL);
        return u*UNIT_W;
    }
    public static float measure(String s,float size,boolean bold){
        P.setTextSize(size);
        P.setTypeface(Typeface.create("sans-serif", bold?Typeface.BOLD:Typeface.NORMAL));
        return P.measureText(s);
    }
    public static void text(Canvas c,String s,float x,float y,float size,int col,int align,boolean bold){
        P.setStyle(Paint.Style.FILL); P.setShader(null); P.setAlpha((col>>>24)&255);
        P.setColor(col); P.setTextSize(size);
        P.setTypeface(Typeface.create("sans-serif", bold?Typeface.BOLD:Typeface.NORMAL));
        P.setTextAlign(align==1?Paint.Align.CENTER:align==2?Paint.Align.RIGHT:Paint.Align.LEFT);
        c.drawText(s,x,y,P);
        P.setTextAlign(Paint.Align.LEFT); P.setAlpha(255);
    }
    public static void glowText(Canvas c,String s,float x,float y,float size,int col,int glowCol,int align,boolean bold,float glow){
        int al=(int)(70*glow);
        if(al>0){
            int gc=(Math.min(255,al)<<24)|(glowCol&0xFFFFFF);
            float o=size*0.045f;
            text(c,s,x-o,y,size,gc,align,bold); text(c,s,x+o,y,size,gc,align,bold);
            text(c,s,x,y-o,size,gc,align,bold); text(c,s,x,y+o,size,gc,align,bold);
        }
        text(c,s,x,y,size,col,align,bold);
    }
    public static void gradText(Canvas c,String s,float x,float y,float size,int a,int b,int align,float glow){
        P.setStyle(Paint.Style.FILL); P.setTextSize(size);
        P.setTypeface(Typeface.create("sans-serif",Typeface.BOLD));
        P.setTextAlign(align==1?Paint.Align.CENTER:align==2?Paint.Align.RIGHT:Paint.Align.LEFT);
        float w=P.measureText(s);
        float sx= align==1? x-w/2 : align==2? x-w : x;
        int ga=(int)(80*glow);
        if(ga>0){
            int gc=(Math.min(255,ga)<<24)|(b&0xFFFFFF);
            P.setShader(null); P.setColor(gc);
            float o=size*0.04f;
            c.drawText(s,x-o,y,P); c.drawText(s,x+o,y,P); c.drawText(s,x,y-o,P); c.drawText(s,x,y+o,P);
        }
        P.setShader(new LinearGradient(sx,y-size,sx,y,a,b,Shader.TileMode.CLAMP));
        P.setAlpha(255); c.drawText(s,x,y,P);
        P.setShader(null); P.setTextAlign(Paint.Align.LEFT);
    }
    public static void cloud(Canvas c,float cx,float cy,float s,int top,int bot){
        P.setStyle(Paint.Style.FILL); P.setAlpha(255);
        P.setShader(new LinearGradient(cx,cy-s*0.6f,cx,cy+s*0.5f,top,bot,Shader.TileMode.CLAMP));
        Path p=new Path();
        p.addCircle(cx-s*0.45f,cy,s*0.42f,Path.Direction.CW);
        p.addCircle(cx,cy-s*0.25f,s*0.55f,Path.Direction.CW);
        p.addCircle(cx+s*0.45f,cy,s*0.42f,Path.Direction.CW);
        p.addRect(cx-s*0.45f,cy,cx+s*0.45f,cy+s*0.42f,Path.Direction.CW);
        c.drawPath(p,P); P.setShader(null);
    }
    public static void flake(Canvas c,float cx,float cy,float s,int col){
        P.setColor(col); P.setStyle(Paint.Style.STROKE); P.setStrokeWidth(s*0.22f); P.setStrokeCap(Paint.Cap.ROUND);
        for(int i=0;i<3;i++){
            double a=Math.PI*i/3;
            float dx=(float)Math.cos(a)*s, dy=(float)Math.sin(a)*s;
            c.drawLine(cx-dx,cy-dy,cx+dx,cy+dy,P);
        }
        P.setStyle(Paint.Style.FILL);
    }
    public static void weather(Canvas c,String k,float cx,float cy,float s){
        P.setAlpha(255); P.setShader(null);
        if(k.equals("sun")){
            P.setColor(0xFFFFC24D); P.setStyle(Paint.Style.STROKE); P.setStrokeWidth(s*0.16f); P.setStrokeCap(Paint.Cap.ROUND);
            for(int i=0;i<8;i++){ double a=Math.PI*i/4;
                c.drawLine(cx+(float)Math.cos(a)*s*0.75f,cy+(float)Math.sin(a)*s*0.75f,
                           cx+(float)Math.cos(a)*s,cy+(float)Math.sin(a)*s,P); }
            P.setStyle(Paint.Style.FILL);
            P.setShader(new LinearGradient(cx,cy-s*0.5f,cx,cy+s*0.5f,0xFFFFE08A,0xFFFFA726,Shader.TileMode.CLAMP));
            c.drawCircle(cx,cy,s*0.5f,P); P.setShader(null); return;
        }
        if(k.equals("partly")){
            P.setStyle(Paint.Style.FILL); P.setColor(0xFFFFA726);
            c.drawCircle(cx-s*0.4f,cy-s*0.4f,s*0.35f,P);
            cloud(c,cx+s*0.1f,cy+s*0.1f,s*0.8f,0xFFEEF2F8,0xFFAEB9CB); return;
        }
        if(k.equals("cloud")){ cloud(c,cx,cy,s,0xFFEEF2F8,0xFFAEB9CB); return; }
        cloud(c,cx,cy-s*0.15f,s,0xFFE6F8FF,0xFF7FCBFF);
        if(k.equals("snow")){
            flake(c,cx-s*0.5f,cy+s*0.6f,s*0.16f,0xFFDFF3FF);
            flake(c,cx,cy+s*0.75f,s*0.16f,0xFFDFF3FF);
            flake(c,cx+s*0.5f,cy+s*0.6f,s*0.16f,0xFFDFF3FF);
        }else if(k.equals("rain")){
            P.setColor(0xFF6FC3FF); P.setStyle(Paint.Style.STROKE); P.setStrokeWidth(s*0.14f); P.setStrokeCap(Paint.Cap.ROUND);
            c.drawLine(cx-s*0.4f,cy+s*0.5f,cx-s*0.5f,cy+s*0.8f,P);
            c.drawLine(cx,cy+s*0.5f,cx-s*0.1f,cy+s*0.8f,P);
            c.drawLine(cx+s*0.4f,cy+s*0.5f,cx+s*0.3f,cy+s*0.8f,P);
            P.setStyle(Paint.Style.FILL);
        }else{
            P.setColor(0xFF9BE8FF); P.setStyle(Paint.Style.FILL);
            c.save(); c.translate(cx-s*0.4f,cy+s*0.6f); c.rotate(45); c.drawRect(-s*0.12f,-s*0.12f,s*0.12f,s*0.12f,P); c.restore();
            c.save(); c.translate(cx+s*0.4f,cy+s*0.6f); c.rotate(45); c.drawRect(-s*0.12f,-s*0.12f,s*0.12f,s*0.12f,P); c.restore();
        }
    }
    public static void adviceIcon(Canvas c,String k,float cx,float cy,float s,int col){
        P.setColor(col); P.setStyle(Paint.Style.FILL); P.setShader(null); P.setAlpha(255);
        if(k.equals("hat")){
            c.drawCircle(cx,cy-s*0.7f,s*0.25f,P);
            Path p=new Path(); p.moveTo(cx-s*0.7f,cy+s*0.2f); p.quadTo(cx-s*0.7f,cy-s*0.5f,cx,cy-s*0.5f);
            p.quadTo(cx+s*0.7f,cy-s*0.5f,cx+s*0.7f,cy+s*0.2f); p.close(); c.drawPath(p,P);
            c.drawRoundRect(cx-s*0.8f,cy+s*0.2f,cx+s*0.8f,cy+s*0.6f,s*0.2f,s*0.2f,P);
        }else if(k.equals("umbrella")){
            Path p=new Path(); p.moveTo(cx-s,cy); p.quadTo(cx,cy-s*1.1f,cx+s,cy); p.close(); c.drawPath(p,P);
            P.setStyle(Paint.Style.STROKE); P.setStrokeWidth(s*0.16f); P.setStrokeCap(Paint.Cap.ROUND);
            c.drawLine(cx,cy,cx,cy+s*0.7f,P);
            c.drawArc(cx-s*0.3f,cy+s*0.4f,cx+s*0.3f,cy+s*1.0f,0,180,false,P);
            P.setStyle(Paint.Style.FILL);
        }else if(k.equals("warn")){
            Path p=new Path(); p.moveTo(cx,cy-s*0.8f); p.lineTo(cx+s*0.8f,cy+s*0.6f); p.lineTo(cx-s*0.8f,cy+s*0.6f); p.close(); c.drawPath(p,P);
            P.setColor(0xFF000000); c.drawRect(cx-s*0.08f,cy-s*0.3f,cx+s*0.08f,cy+s*0.15f,P); c.drawCircle(cx,cy+s*0.35f,s*0.1f,P);
        }else if(k.equals("drop")){
            Path p=new Path(); p.moveTo(cx,cy-s*0.8f);
            p.quadTo(cx+s*0.7f,cy+s*0.1f,cx+s*0.5f,cy+s*0.4f); p.quadTo(cx,cy+s*0.9f,cx-s*0.5f,cy+s*0.4f);
            p.quadTo(cx-s*0.7f,cy+s*0.1f,cx,cy-s*0.8f); c.drawPath(p,P);
        }else weather(c,"sun",cx,cy,s*0.8f);
    }
}
