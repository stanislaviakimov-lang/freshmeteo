package com.stanislav.meteo;
import android.media.AudioFormat;
import android.media.AudioManager;
import android.media.AudioTrack;

/** Чиптюн для Nyan-дизайна и щелчки переключения. Всё синтезируется на лету. */
public class Sound {
    private static final int SR=22050;
    private AudioTrack music, tick;
    private volatile boolean playing=false, enabled=true;
    private volatile int gen=0;
    private static final int[] MEL={76,78,80,83,80,78,76,73,71,73,76,78,80,78,76,73};
    private static final int[] DUR={1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,2};

    public Sound(){
        try{
            int min=AudioTrack.getMinBufferSize(SR,AudioFormat.CHANNEL_OUT_MONO,AudioFormat.ENCODING_PCM_16BIT);
            music=new AudioTrack(AudioManager.STREAM_MUSIC,SR,AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT,Math.max(min,8192),AudioTrack.MODE_STREAM);
            byte[] tb=new byte[1200];
            for(int i=0;i<600;i++){
                short v=(short)((Math.random()*2-1)*9000*Math.exp(-i/120f));
                tb[i*2]=(byte)v; tb[i*2+1]=(byte)(v>>8);
            }
            tick=new AudioTrack(AudioManager.STREAM_MUSIC,SR,AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT,tb.length,AudioTrack.MODE_STATIC);
            tick.write(tb,0,tb.length);
        }catch(Exception ignored){}
    }
    public void setEnabled(boolean e){ enabled=e; if(!e) stopMusic(); }
    public void tick(){
        if(!enabled||tick==null) return;
        try{ tick.stop(); tick.reloadStaticData(); tick.play(); }catch(Exception ignored){}
    }
    public void setMusic(boolean on){
        if(on==playing) return;
        if(!on){ stopMusic(); return; }
        if(music==null) return;
        playing=true;
        final int myGen=++gen;
        new Thread(new Runnable(){ public void run(){
            try{
                music.play();
                int step=0;
                while(playing&&myGen==gen){
                    int midi=MEL[step%MEL.length], beats=DUR[step%DUR.length];
                    int samples=SR*beats/8;
                    short[] buf=new short[samples];
                    double f=440*Math.pow(2,(midi-69)/12.0);
                    for(int i=0;i<samples;i++){
                        double env=Math.min(1,i/200f)*Math.exp(-i/(samples*0.9f));
                        double sq=Math.sin(2*Math.PI*f*i/SR)>=0?1:-1;
                        double bass=Math.sin(2*Math.PI*(f/4)*i/SR)*0.3;
                        buf[i]=(short)((sq*0.5+bass)*env*9000);
                    }
                    int off=0;
                    while(off<buf.length&&playing&&myGen==gen){
                        int wr=music.write(buf,off,buf.length-off);
                        if(wr<=0) break;
                        off+=wr;
                    }
                    step++;
                }
            }catch(Exception ignored){}
        }}).start();
    }
    private void stopMusic(){
        playing=false; gen++;
        try{ if(music!=null){ music.pause(); music.flush(); } }catch(Exception ignored){}
    }
    public void release(){
        stopMusic();
        try{ if(music!=null) music.release(); }catch(Exception ignored){}
        try{ if(tick!=null) tick.release(); }catch(Exception ignored){}
        music=null; tick=null;
    }
}
