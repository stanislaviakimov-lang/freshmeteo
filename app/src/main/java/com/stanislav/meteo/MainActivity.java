package com.stanislav.meteo;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.GradientDrawable;
import android.media.MediaScannerConnection;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.view.ContextThemeWrapper;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import java.io.File;
import java.io.FileOutputStream;

public class MainActivity extends Activity {
    private Prefs p; private Weather wx; private Sound snd; private StationView view;
    private FrameLayout root; private LinearLayout bar; private TextView mute, exitKiosk;
    private boolean kiosk=false, resumed=false;
    private AlertDialog dlg;
    private final Handler ui=new Handler(Looper.getMainLooper());
    private final Runnable refresh=new Runnable(){ public void run(){
        fetchWeather(false); ui.postDelayed(this,30*60*1000);
    }};

    @Override protected void onCreate(Bundle b){
        super.onCreate(b);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        p=new Prefs(this); wx=new Weather(); snd=new Sound();
        wx.demo(p.city);
        String cache=getSharedPreferences("meteo8",MODE_PRIVATE).getString("wxcache","");
        if(!cache.isEmpty()) wx.fromCache(cache,p.city);
        wx.cacheSink=new Weather.Sink(){ public void accept(String s){
            getSharedPreferences("meteo8",MODE_PRIVATE).edit().putString("wxcache",s).apply();
        }};
        view=new StationView(this,p,wx,snd);
        view.faceListener=new StationView.FaceListener(){ public void onFace(int i){ syncMusic(); } };
        view.onLongPress=new Runnable(){ public void run(){ setKiosk(!kiosk); } };

        root=new FrameLayout(this);
        root.setBackgroundColor(0xFF000000);
        root.addView(view,new FrameLayout.LayoutParams(-1,-1));

        mute=chip("🔊");
        mute.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
            p.sound=!p.sound; p.save(); snd.setEnabled(p.sound); syncMusic(); syncMute();
            toast(p.sound?"Звук включён":"Звук выключен");
        }});
        FrameLayout.LayoutParams ml=new FrameLayout.LayoutParams(-2,-2,Gravity.TOP|Gravity.RIGHT);
        ml.topMargin=dp(8); ml.rightMargin=dp(8); root.addView(mute,ml);

        exitKiosk=chip("× ВЫЙТИ");
        exitKiosk.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){ setKiosk(false); }});
        FrameLayout.LayoutParams el=new FrameLayout.LayoutParams(-2,-2,Gravity.BOTTOM|Gravity.RIGHT);
        el.bottomMargin=dp(8); el.rightMargin=dp(8); root.addView(exitKiosk,el);
        exitKiosk.setVisibility(View.GONE);

        bar=buildBar();
        root.addView(bar,new FrameLayout.LayoutParams(-1,dp(58),Gravity.BOTTOM));
        setContentView(root);
        immersive();
        snd.setEnabled(p.sound); syncMute();
    }
    private TextView chip(String s){
        TextView t=new TextView(this); t.setText(s); t.setTextSize(13);
        t.setTextColor(0xFFE8E8F0); t.setBackgroundResource(R.drawable.bg_btn);
        t.setPadding(dp(12),dp(7),dp(12),dp(7)); return t;
    }
    private int dp(int v){ return (int)(v*getResources().getDisplayMetrics().density); }
    private void toast(String s){ Toast.makeText(this,s,Toast.LENGTH_SHORT).show(); }

    private LinearLayout buildBar(){
        LinearLayout row=new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL); row.setGravity(Gravity.CENTER_VERTICAL);
        row.setBackgroundResource(R.drawable.bg_bar); row.setPadding(dp(10),0,dp(10),0);
        HorizontalScrollView hs=new HorizontalScrollView(new ContextThemeWrapper(this,R.style.StationScroll));
        hs.setHorizontalScrollBarEnabled(true); hs.addView(row);
        final String[] names={"ГРАД","КОТ","NYAN","НГ","ТВ"};
        for(int i=0;i<5;i++){ final int fi=i;
            Button b=btn(names[i]);
            b.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){ view.goTo(fi); }});
            row.addView(b);
        }
        for(int i=0;i<5;i++){ final int pi=i;
            TextView c=new TextView(this);
            GradientDrawable g=new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{Prefs.PALETTES[i][0],Prefs.PALETTES[i][1]});
            g.setShape(GradientDrawable.OVAL); g.setStroke(dp(2),0x33FFFFFF);
            c.setBackground(g);
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(dp(24),dp(24)); lp.leftMargin=dp(6);
            c.setLayoutParams(lp);
            c.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
                p.pal=pi; p.save(); view.invalidate(); toast("Палитра: "+Prefs.PAL_NAMES[pi]);
            }});
            row.addView(c);
        }
        row.addView(seek("ЯРК",30,100,p.bright,new SeekCb(){ public void set(int v){ p.bright=v; applyBright(); }}));
        row.addView(seek("ТЕМП",25,200,p.speed,new SeekCb(){ public void set(int v){ p.speed=v; }}));
        row.addView(seek("СВЕЧ",0,100,p.glow,new SeekCb(){ public void set(int v){ p.glow=v; }}));
        row.addView(sw("24Ч",p.h24,new BoolCb(){ public void set(boolean v){ p.h24=v; }}));
        row.addView(sw("НОЧЬ",p.night,new BoolCb(){ public void set(boolean v){ p.night=v; }}));
        Button more=btn("⚙ ЕЩЁ");
        more.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){ settings(); }});
        row.addView(more);
        Button k=btn("КИОСК");
        k.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){ setKiosk(true); }});
        row.addView(k);
        LinearLayout wrap=new LinearLayout(this); wrap.addView(hs);
        return wrap;
    }
    private void rebuildBar(){
        root.removeView(bar);
        bar=buildBar();
        root.addView(bar,new FrameLayout.LayoutParams(-1,dp(58),Gravity.BOTTOM));
        bar.setVisibility(kiosk?View.GONE:View.VISIBLE);
    }
    private Button btn(String s){
        Button b=new Button(this); b.setText(s); b.setTextSize(11); b.setTextColor(0xFFE8E8F0);
        b.setBackgroundResource(R.drawable.bg_btn); b.setAllCaps(false);
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-2,dp(36)); lp.leftMargin=dp(6);
        b.setLayoutParams(lp); b.setPadding(dp(10),0,dp(10),0); return b;
    }
    private interface SeekCb{ void set(int v); }
    private interface BoolCb{ void set(boolean v); }
    private LinearLayout seek(String label,int min,int max,int val,final SeekCb cb){
        final int mn=min;
        LinearLayout l=new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL);
        l.setGravity(Gravity.CENTER); l.setPadding(dp(8),0,dp(4),0);
        TextView t=new TextView(this); t.setText(label); t.setTextSize(9); t.setTextColor(0xFF8B8FA3);
        t.setGravity(Gravity.CENTER);
        SeekBar s=new SeekBar(this); s.setMax(max-min); s.setProgress(Math.max(0,Math.min(max-min,val-min)));
        s.setLayoutParams(new LinearLayout.LayoutParams(dp(90),dp(24)));
        s.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
            public void onProgressChanged(SeekBar sb,int pr,boolean u){ cb.set(pr+mn); p.save(); view.invalidate(); }
            public void onStartTrackingTouch(SeekBar sb){}
            public void onStopTrackingTouch(SeekBar sb){}
        });
        l.addView(t); l.addView(s); return l;
    }
    private void tintSwitch(Switch s,boolean on){
        s.setThumbTintList(ColorStateList.valueOf(on? p.palA():0xFF8B8FA3));
        s.setTrackTintList(ColorStateList.valueOf(on? ((p.palB()&0x00FFFFFF)|0x66000000):0x33FFFFFF));
    }
    private LinearLayout sw(String label,boolean val,final BoolCb cb){
        LinearLayout l=new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL);
        l.setGravity(Gravity.CENTER); l.setPadding(dp(8),0,dp(4),0);
        TextView t=new TextView(this); t.setText(label); t.setTextSize(9); t.setTextColor(0xFF8B8FA3);
        t.setGravity(Gravity.CENTER);
        final Switch s=new Switch(this);
        s.setChecked(val);
        tintSwitch(s,val);
        s.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener(){
            public void onCheckedChanged(CompoundButton b,boolean v){
                cb.set(v); p.save(); view.invalidate();
                tintSwitch(s,v);
            }
        });
        l.addView(t); l.addView(s); return l;
    }
    private void settings(){
        LinearLayout col=new LinearLayout(this); col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(dp(20),dp(12),dp(20),dp(12)); col.setBackgroundColor(0xFF101016);
        ScrollView sc=new ScrollView(new ContextThemeWrapper(this,R.style.StationScroll)); sc.addView(col);
        col.addView(seek("РАЗМЕР ЧАСОВ",70,125,p.scale,new SeekCb(){ public void set(int v){ p.scale=v; }}));
        col.addView(seek("ЧАСТИЦЫ",0,100,p.particles,new SeekCb(){ public void set(int v){ p.particles=v; }}));
        col.addView(seek("СКАН-ЛИНИИ ТВ",0,100,p.scan,new SeekCb(){ public void set(int v){ p.scan=v; }}));
        col.addView(sw("СЕКУНДЫ",p.seconds,new BoolCb(){ public void set(boolean v){ p.seconds=v; }}));
        col.addView(sw("ПИКСЕЛЬ-ШИФТ",p.shift,new BoolCb(){ public void set(boolean v){ p.shift=v; }}));
        col.addView(sw("ЖИВАЯ ПОГОДА",p.live,new BoolCb(){ public void set(boolean v){
            p.live=v; if(v) fetchWeather(true); else { wx.demo(p.city); view.invalidate(); }
        }}));
        HorizontalScrollView chs=new HorizontalScrollView(new ContextThemeWrapper(this,R.style.StationScroll));
        LinearLayout cities=new LinearLayout(this); cities.setOrientation(LinearLayout.HORIZONTAL);
        for(int i=0;i<4;i++){ final int ci=i;
            Button b=btn(Weather.CITIES[i][0]);
            b.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
                p.city=ci; p.save();
                if(p.live) fetchWeather(true); else { wx.demo(ci); view.invalidate(); }
                toast("Город: "+Weather.CITIES[ci][0]);
            }});
            cities.addView(b);
        }
        chs.addView(cities); col.addView(chs);
        HorizontalScrollView ahs=new HorizontalScrollView(new ContextThemeWrapper(this,R.style.StationScroll));
        LinearLayout acts=new LinearLayout(this); acts.setOrientation(LinearLayout.HORIZONTAL);
        Button r=btn("СБРОС");
        r.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
            p.reset(); wx.demo(0); applyBright(); snd.setEnabled(p.sound); syncMute(); syncMusic();
            rebuildBar(); view.goTo(0); view.invalidate();
            if(dlg!=null) dlg.dismiss();
            toast("Настройки сброшены");
        }});
        Button rnd=btn("ПАЛИТРА 🎲");
        rnd.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
            p.pal=(int)(Math.random()*5); p.save(); view.invalidate(); toast("Палитра: "+Prefs.PAL_NAMES[p.pal]);
        }});
        Button fw=btn("ОБНОВИТЬ");
        fw.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){ fetchWeather(true); }});
        Button shot=btn("СКРИНШОТ");
        shot.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){ screenshot(); }});
        acts.addView(r); acts.addView(rnd); acts.addView(fw); acts.addView(shot);
        ahs.addView(acts); col.addView(ahs);
        dlg=new AlertDialog.Builder(this).setTitle("Настройки станции").setView(sc)
            .setPositiveButton("Готово",null).show();
    }
    private void fetchWeather(final boolean manual){
        if(!p.live){ if(manual) toast("Живая погода выключена"); return; }
        wx.fetch(p.city,new Weather.Cb(){ public void done(boolean ok){
            view.invalidate();
            if(manual) toast(ok?"Погода обновлена ✓":"Нет сети — демо-данные");
        }});
    }
    private void screenshot(){
        try{
            File dir=getExternalFilesDir(Environment.DIRECTORY_PICTURES);
            if(dir==null){ toast("Хранилище недоступно"); return; }
            Bitmap bmp=Bitmap.createBitmap(view.getWidth(),view.getHeight(),Bitmap.Config.ARGB_8888);
            view.draw(new Canvas(bmp));
            File f=new File(dir,"meteo-"+System.currentTimeMillis()+".png");
            FileOutputStream o=new FileOutputStream(f);
            bmp.compress(Bitmap.CompressFormat.PNG,100,o); o.close(); bmp.recycle();
            MediaScannerConnection.scanFile(this,new String[]{f.getAbsolutePath()},new String[]{"image/png"},null);
            toast("Скриншот сохранён в Галерею");
        }catch(Exception e){ toast("Не удалось сохранить скриншот"); }
    }
    private void applyBright(){
        WindowManager.LayoutParams lp=getWindow().getAttributes();
        lp.screenBrightness=Math.max(0.3f,p.bright/100f);
        getWindow().setAttributes(lp);
    }
    private void setKiosk(boolean k){
        kiosk=k;
        bar.setVisibility(k?View.GONE:View.VISIBLE);
        exitKiosk.setVisibility(k?View.VISIBLE:View.GONE);
        immersive();
    }
    private void syncMute(){ mute.setText(p.sound?"🔊":"🔇"); }
    private void syncMusic(){ snd.setMusic(resumed&&p.sound&&view.face()==2); }
    private void immersive(){
        getWindow().getDecorView().setSystemUiVisibility(
            View.SYSTEM_UI_FLAG_FULLSCREEN|View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
            |View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY|View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
            |View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION|View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
    }
    @Override public void onWindowFocusChanged(boolean has){ super.onWindowFocusChanged(has); if(has) immersive(); }
    @Override protected void onResume(){
        super.onResume(); resumed=true; applyBright(); view.setRunning(true); syncMusic();
        ui.removeCallbacks(refresh); ui.postDelayed(refresh,1500);
    }
    @Override protected void onPause(){
        super.onPause(); resumed=false; view.setRunning(false); syncMusic(); ui.removeCallbacks(refresh);
    }
    @Override protected void onDestroy(){ ui.removeCallbacks(refresh); snd.release(); super.onDestroy(); }
}
