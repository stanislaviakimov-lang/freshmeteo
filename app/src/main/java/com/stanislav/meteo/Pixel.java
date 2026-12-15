package com.stanislav.meteo;
import android.graphics.Canvas;
import android.graphics.Paint;
import java.util.HashMap;

/** Пиксельный шрифт 5x7 (кириллица + латиница) и пиксель-арт спрайты. Всё рисуется rect'ами. */
public class Pixel {
    private static final HashMap<Character,String> MAP=new HashMap<Character,String>();
    private static final Paint P=new Paint(Paint.ANTI_ALIAS_FLAG);
    private static void g(char ch,String rows){
        StringBuilder sb=new StringBuilder();
        for(int i=0;i<rows.length();i++){ char c=rows.charAt(i); if(c=='0'||c=='1') sb.append(c); }
        while(sb.length()<35) sb.append('0');
        MAP.put(ch,sb.substring(0,35));
    }
    static{
        g('0',"01110|10001|10011|10101|11001|10001|01110");
        g('1',"00100|01100|00100|00100|00100|00100|01110");
        g('2',"01110|10001|00001|00010|00100|01000|11111");
        g('3',"11111|00010|00100|00010|00001|10001|01110");
        g('4',"00010|00110|01010|10010|11111|00010|00010");
        g('5',"11111|10000|11110|00001|00001|10001|01110");
        g('6',"00110|01000|10000|11110|10001|10001|01110");
        g('7',"11111|00001|00010|00100|01000|01000|01000");
        g('8',"01110|10001|10001|01110|10001|10001|01110");
        g('9',"01110|10001|10001|01111|00001|00010|01100");
        g(':',"00000|00100|00100|00000|00100|00100|00000");
        g('°',"01100|10010|10010|01100|00000|00000|00000");
        g('-',"00000|00000|00000|11111|00000|00000|00000");
        g('+',"00000|00100|00100|11111|00100|00100|00000");
        g('.',"00000|00000|00000|00000|00000|00110|00110");
        g(',',"00000|00000|00000|00000|00110|00110|01100");
        g('!',"00100|00100|00100|00100|00100|00000|00100");
        g('?',"01110|10001|00001|00010|00100|00000|00100");
        g('/',"00001|00010|00010|00100|01000|01000|10000");
        g('%',"11001|11010|00010|00100|01000|01011|10011");
        g(' ',"00000|00000|00000|00000|00000|00000|00000");
        String A="01110|10001|10001|11111|10001|10001|10001";
        String B="11110|10001|10001|11110|10001|10001|11110";
        String C="01110|10001|10000|10000|10000|10001|01110";
        String E="11111|10000|10000|11110|10000|10000|11111";
        String H="10001|10001|10001|11111|10001|10001|10001";
        String K="10001|10010|10100|11000|10100|10010|10001";
        String M="10001|11011|10101|10101|10001|10001|10001";
        String O="01110|10001|10001|10001|10001|10001|01110";
        String Pp="11110|10001|10001|11110|10000|10000|10000";
        String T="11111|00100|00100|00100|00100|00100|00100";
        String X="10001|10001|01010|00100|01010|10001|10001";
        g('A',A); g('B',B); g('C',C);
        g('D',"11100|10010|10001|10001|10001|10010|11100");
        g('E',E);
        g('F',"11111|10000|10000|11110|10000|10000|10000");
        g('G',"01110|10001|10000|10111|10001|10001|01111");
        g('H',H);
        g('I',"01110|00100|00100|00100|00100|00100|01110");
        g('J',"00111|00010|00010|00010|00010|10010|01100");
        g('K',K);
        g('L',"10000|10000|10000|10000|10000|10000|11111");
        g('M',M);
        g('N',"10001|11001|10101|10011|10001|10001|10001");
        g('O',O); g('P',Pp);
        g('Q',"01110|10001|10001|10001|10101|10010|01101");
        g('R',"11110|10001|10001|11110|10100|10010|10001");
        g('S',"01111|10000|10000|01110|00001|00001|11110");
        g('T',T);
        g('U',"10001|10001|10001|10001|10001|10001|01110");
        g('V',"10001|10001|10001|10001|10001|01010|00100");
        g('W',"10001|10001|10001|10101|10101|11011|10001");
        g('X',X);
        g('Y',"10001|10001|01010|00100|00100|00100|00100");
        g('Z',"11111|00001|00010|00100|01000|10000|11111");
        g('А',A); g('Б',"11111|10000|10000|11110|10001|10001|11110"); g('В',B);
        g('Г',"11111|10000|10000|10000|10000|10000|10000");
        g('Д',"00110|01010|01010|01010|01010|11111|10001");
        g('Е',E);
        g('Ж',"10101|10101|10101|01110|10101|10101|10101");
        g('З',"01110|10001|00001|00110|00001|10001|01110");
        g('И',"10001|10001|10011|10101|11001|10001|10001");
        g('Й',"01010|00000|10001|10011|10101|11001|10001");
        g('К',K);
        g('Л',"00111|01001|01001|01001|01001|01001|10001");
        g('М',M); g('Н',H); g('О',O);
        g('П',"11111|10001|10001|10001|10001|10001|10001");
        g('Р',Pp); g('С',C); g('Т',T);
        g('У',"10001|10001|10001|01111|00001|00010|01100");
        g('Ф',"00100|01110|10101|10101|10101|01110|00100");
        g('Х',X);
        g('Ц',"10010|10010|10010|10010|10010|11111|00001");
        g('Ч',"10001|10001|10001|01111|00001|00001|00001");
        g('Ш',"10101|10101|10101|10101|10101|10101|11111");
        g('Щ',"10101|10101|10101|10101|10101|11111|00001");
        g('Ъ',"11000|01000|01000|01110|01001|01001|01110");
        g('Ы',"10001|10001|10001|11101|10011|10011|11101");
        g('Ь',"10000|10000|10000|11110|10001|10001|11110");
        g('Э',"01110|10001|00001|00111|00001|10001|01110");
        g('Ю',"10110|11001|11001|11001|11001|11001|10110");
        g('Я',"01111|10001|10001|01111|00101|01001|10001");
    }
    public static float width(String s,float px){ return Weather.upper(s).length()*6*px-px; }
    public static void text(Canvas c,String s,float x,float y,float px,int color,int align){
        String t=Weather.upper(s); float w=t.length()*6*px-px;
        float sx = align==1? x-w/2 : align==2? x-w : x;
        P.setColor(color); P.setAlpha((color>>>24)&255);
        for(int i=0;i<t.length();i++){
            String g=MAP.get(t.charAt(i)); if(g==null) continue;
            float gx=sx+i*6*px;
            for(int r=0;r<7;r++) for(int q=0;q<5;q++)
                if(g.charAt(r*5+q)=='1') c.drawRect(gx+q*px,y+r*px,gx+(q+1)*px,y+(r+1)*px,P);
        }
    }
    /** Автоподбор кегля под ширину — текст никогда не вылезает за экран. */
    public static void fitText(Canvas c,String s,float x,float y,float maxW,float px,int color,int align){
        String t=Weather.upper(s);
        float w=t.length()*6*px-px;
        if(w>maxW&&w>0) px=px*(maxW/w);
        text(c,t,x,y,px,color,align);
    }
    public static void glowText(Canvas c,String s,float x,float y,float px,int color,int glowRgb,int glowAlpha,int align){
        if(glowAlpha>0){
            int gc=(Math.min(255,glowAlpha)<<24)|(glowRgb&0xFFFFFF);
            text(c,s,x-px,y,px,gc,align); text(c,s,x+px,y,px,gc,align);
            text(c,s,x,y-px,px,gc,align); text(c,s,x,y+px,px,gc,align);
        }
        text(c,s,x,y,px,color,align);
    }
    private static void r(Canvas c,float x,float y,float w,float h,int col){ P.setColor(col); c.drawRect(x,y,x+w,y+h,P); }
    public static void catHead(Canvas c,float x,float y,float u){
        int fur=0xFFB98A5A, dark=0xFF8A5F36, cream=0xFFF2D8B8, pink=0xFFFF9DBB, eye=0xFF35E0FF;
        r(c,x+2*u,y,3*u,3*u,fur); r(c,x+13*u,y,3*u,3*u,fur);
        r(c,x+3*u,y+1*u,1*u,2*u,pink); r(c,x+14*u,y+1*u,1*u,2*u,pink);
        r(c,x+1*u,y+3*u,16*u,10*u,fur);
        r(c,x+1*u,y+3*u,16*u,1*u,dark); r(c,x+4*u,y+4*u,2*u,1*u,dark); r(c,x+12*u,y+4*u,2*u,1*u,dark);
        r(c,x+7*u,y+4*u,4*u,1*u,dark);
        r(c,x+3*u,y+6*u,4*u,4*u,0xFFFFFFFF); r(c,x+11*u,y+6*u,4*u,4*u,0xFFFFFFFF);
        r(c,x+4*u,y+7*u,2*u,2*u,eye); r(c,x+12*u,y+7*u,2*u,2*u,eye);
        r(c,x+5*u,y+10*u,8*u,3*u,cream); r(c,x+8*u,y+10*u,2*u,1*u,pink);
        r(c,x+8*u,y+11*u,2*u,1*u,dark);
        r(c,x-2*u,y+9*u,3*u,1*u,cream); r(c,x-2*u,y+11*u,3*u,1*u,cream);
        r(c,x+17*u,y+9*u,3*u,1*u,cream); r(c,x+17*u,y+11*u,3*u,1*u,cream);
    }
    public static void flyingCat(Canvas c,float x,float y,float u,int frame){
        int fur=0xFFB98A5A, dark=0xFF8A5F36, cream=0xFFF2D8B8, red=0xFFE33B3B, gog=0xFF9AA7B8, lens=0xFFBFEFFF;
        y+=(frame%2)*u;
        r(c,x+2*u,y+6*u,14*u,6*u,fur);
        r(c,x+4*u,y+6*u,2*u,6*u,dark); r(c,x+8*u,y+6*u,2*u,6*u,dark); r(c,x+12*u,y+6*u,2*u,6*u,dark);
        r(c,x+14*u,y+2*u,7*u,7*u,fur);
        r(c,x+14*u,y,2*u,2*u,fur); r(c,x+19*u,y,2*u,2*u,fur);
        r(c,x+15*u,y+4*u,2*u,2*u,0xFFFFFFFF); r(c,x+18*u,y+4*u,2*u,2*u,0xFFFFFFFF);
        r(c,x+15*u,y+4*u,2*u,1*u,gog); r(c,x+18*u,y+4*u,2*u,1*u,gog);
        r(c,x+15*u,y+5*u,1*u,1*u,lens); r(c,x+18*u,y+5*u,1*u,1*u,lens);
        r(c,x+14*u,y+3*u,7*u,1*u,gog);
        r(c,x+17*u,y+7*u,2*u,1*u,0xFFFF9DBB);
        r(c,x+10*u,y+5*u,6*u,3*u,red); r(c,x+8*u,y+8*u,5*u,3*u,red);
        r(c,x+16*u,y+11*u,3*u,2*u,cream); r(c,x+20*u,y+10*u,3*u,2*u,cream);
        r(c,x-2*u,y+7*u,4*u,2*u,fur); r(c,x-3*u,y+6*u,2*u,2*u,dark);
        r(c,x+21*u,y+6*u,3*u,1*u,cream); r(c,x+21*u,y+8*u,3*u,1*u,cream);
    }
    public static void windowCat(Canvas c,float x,float y,float u){
        int fur=0xFF8A5F36, dark=0xFF6B4423, cream=0xFFD9B98F;
        r(c,x+3*u,y+8*u,10*u,8*u,fur); r(c,x+4*u,y+8*u,2*u,8*u,dark); r(c,x+8*u,y+8*u,2*u,8*u,dark);
        r(c,x+4*u,y+2*u,8*u,7*u,fur); r(c,x+4*u,y,2*u,3*u,fur); r(c,x+10*u,y,2*u,3*u,fur);
        r(c,x+5*u,y+1*u,1*u,1*u,0xFFFF9DBB); r(c,x+11*u,y+1*u,1*u,1*u,0xFFFF9DBB);
        r(c,x+12*u,y+12*u,4*u,2*u,fur); r(c,x+15*u,y+10*u,2*u,3*u,dark);
        r(c,x+3*u,y+15*u,3*u,1*u,cream); r(c,x+9*u,y+15*u,3*u,1*u,cream);
    }
    public static void hat(Canvas c,float x,float y,float u,int col){
        r(c,x+3*u,y,2*u,2*u,col); r(c,x+1*u,y+2*u,6*u,3*u,col); r(c,x,y+5*u,8*u,2*u,col);
        P.setColor(0x66000000);
        for(int i=1;i<7;i+=2) c.drawRect(x+i*u,y+5*u,x+(i+1)*u,y+7*u,P);
    }
    public static void flake(Canvas c,float x,float y,float u,int col){
        r(c,x+2*u,y,1*u,5*u,col); r(c,x,y+2*u,5*u,1*u,col);
        r(c,x+1*u,y+1*u,1*u,1*u,col); r(c,x+3*u,y+1*u,1*u,1*u,col);
        r(c,x+1*u,y+3*u,1*u,1*u,col); r(c,x+3*u,y+3*u,1*u,1*u,col);
    }
    public static void cloud(Canvas c,float x,float y,float u,int top,int bot){
        r(c,x+2*u,y,6*u,2*u,top); r(c,x+1*u,y+2*u,9*u,2*u,top); r(c,x,y+4*u,11*u,2*u,bot);
    }
    public static void sun(Canvas c,float x,float y,float u){
        int s=0xFFFFC24D, core=0xFFFFA726;
        r(c,x+3*u,y+3*u,4*u,4*u,core); r(c,x+4*u,y+4*u,2*u,2*u,0xFFFFE08A);
        r(c,x+4*u,y,2*u,2*u,s); r(c,x+4*u,y+8*u,2*u,2*u,s); r(c,x,y+4*u,2*u,2*u,s); r(c,x+8*u,y+4*u,2*u,2*u,s);
        r(c,x+1*u,y+1*u,1*u,1*u,s); r(c,x+8*u,y+1*u,1*u,1*u,s); r(c,x+1*u,y+8*u,1*u,1*u,s); r(c,x+8*u,y+8*u,1*u,1*u,s);
    }
    public static void weather(Canvas c,String k,float x,float y,float u){
        int iceT=0xFFE6F8FF, iceB=0xFF7FCBFF, grT=0xFFEEF2F8, grB=0xFFAEB9CB;
        if(k.equals("sun")){ sun(c,x,y,u); return; }
        if(k.equals("partly")){ sun(c,x+4*u,y,u*0.8f); cloud(c,x,y+3*u,u,grT,grB); return; }
        if(k.equals("cloud")){ cloud(c,x,y+2*u,u,grT,grB); return; }
        cloud(c,x,y,u,iceT,iceB);
        if(k.equals("snow")){
            flake(c,x+1*u,y+7*u,u*0.8f,0xFFDFF3FF); flake(c,x+5*u,y+8*u,u*0.8f,0xFFDFF3FF); flake(c,x+8*u,y+7*u,u*0.8f,0xFFDFF3FF);
        }else if(k.equals("rain")){
            P.setColor(0xFF6FC3FF);
            c.drawRect(x+2*u,y+7*u,x+3*u,y+9*u,P); c.drawRect(x+5*u,y+7*u,x+6*u,y+9*u,P); c.drawRect(x+8*u,y+7*u,x+9*u,y+9*u,P);
        }else{
            P.setColor(0xFF9BE8FF);
            c.drawRect(x+2*u,y+7*u,x+4*u,y+9*u,P); c.drawRect(x+5*u,y+8*u,x+7*u,y+10*u,P); c.drawRect(x+8*u,y+7*u,x+10*u,y+9*u,P);
        }
    }
}
