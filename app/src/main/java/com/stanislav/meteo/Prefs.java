package com.stanislav.meteo;
import android.content.Context;
import android.content.SharedPreferences;

public class Prefs {
    public static final int[][] PALETTES = {
        {0xFFFF5FC8, 0xFF7C5CFF},
        {0xFFFFB03A, 0xFFFF4D6D},
        {0xFF37E2FF, 0xFF4D7BFF},
        {0xFF5CFFB4, 0xFF2BD9C7},
        {0xFFD8FF3D, 0xFF3DFFA0}
    };
    public static final String[] PAL_NAMES = {"Неон","Закат","Океан","Мята","Лайм"};
    private final SharedPreferences sp;
    public int face, pal, glow, scale, speed, bright, particles, scan, city;
    public boolean h24, seconds, night, shift, sound, live;

    public Prefs(Context c){
        sp = c.getSharedPreferences("meteo8", Context.MODE_PRIVATE);
        load();
    }
    public void load(){
        face=sp.getInt("face",0); pal=sp.getInt("pal",0);
        glow=sp.getInt("glow",70); scale=sp.getInt("scale",100); speed=sp.getInt("speed",100);
        bright=sp.getInt("bright",100); particles=sp.getInt("particles",60); scan=sp.getInt("scan",55);
        city=sp.getInt("city",0);
        h24=sp.getBoolean("h24",true); seconds=sp.getBoolean("seconds",false);
        night=sp.getBoolean("night",false); shift=sp.getBoolean("shift",true);
        sound=sp.getBoolean("sound",true); live=sp.getBoolean("live",true);
    }
    public void save(){
        sp.edit().putInt("face",face).putInt("pal",pal).putInt("glow",glow).putInt("scale",scale)
          .putInt("speed",speed).putInt("bright",bright).putInt("particles",particles).putInt("scan",scan)
          .putInt("city",city).putBoolean("h24",h24).putBoolean("seconds",seconds).putBoolean("night",night)
          .putBoolean("shift",shift).putBoolean("sound",sound).putBoolean("live",live).apply();
    }
    public int palA(){ return PALETTES[pal][0]; }
    public int palB(){ return PALETTES[pal][1]; }
    public float spd(){ return speed/100f; }
    public void reset(){
        face=0; pal=0; glow=70; scale=100; speed=100; bright=100; particles=60; scan=55; city=0;
        h24=true; seconds=false; night=false; shift=true; sound=true; live=true; save();
    }
}
