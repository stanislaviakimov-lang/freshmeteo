package com.stanislav.meteo;
import android.graphics.Canvas;
public interface Face {
    String name();
    void draw(Canvas c, float w, float h, long t, Prefs p, Weather wx);
}
