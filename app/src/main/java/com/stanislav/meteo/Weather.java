package com.stanislav.meteo;
import android.os.Handler;
import android.os.Looper;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Calendar;
import java.util.Locale;

public class Weather {
    public static final String[][] CITIES = {
        {"РОСТОВ-НА-ДОНУ","47.222","39.720"},{"МОСКВА","55.756","37.617"},
        {"САНКТ-ПЕТЕРБУРГ","59.939","30.315"},{"СОЧИ","43.585","39.723"}
    };
    public String city = CITIES[0][0];
    public int temp=-4, feels=-9, code=71, wind=5, hum=87;
    public int[] dCode={71,71,2,0,3,61,71}, dHi={-3,-5,-1,0,2,4,-2}, dLo={-8,-10,-6,-5,-2,0,-7};
    public boolean live=false, loading=false;
    public long updated=0;
    private final Handler ui = new Handler(Looper.getMainLooper());
    public static final String[] DAYS={"ВС","ПН","ВТ","СР","ЧТ","ПТ","СБ"};
    public static final String[] MONTHS={"ЯНВАРЯ","ФЕВРАЛЯ","МАРТА","АПРЕЛЯ","МАЯ","ИЮНЯ","ИЮЛЯ","АВГУСТА","СЕНТЯБРЯ","ОКТЯБРЯ","НОЯБРЯ","ДЕКАБРЯ"};

    public interface Cb { void done(boolean ok); }
    public interface Sink { void accept(String s); }
    public Sink cacheSink;

    public static String fmt(int t){ return t>0? "+"+t : (t<0? "−"+(-t) : "0"); }
    public static String kind(int code){
        if(code==0) return "sun";
        if(code==1||code==2) return "partly";
        if(code==3||code==45||code==48) return "cloud";
        if(code==66||code==67) return "ice";
        if((code>=51&&code<=67)||(code>=80&&code<=82)||code>=95) return "rain";
        return "snow";
    }
    public static String cond(int code){
        String k=kind(code);
        if(k.equals("sun"))return"Ясно";
        if(k.equals("partly"))return"Переменная облачность";
        if(k.equals("cloud"))return"Пасмурно";
        if(k.equals("ice"))return"Гололёд";
        if(k.equals("rain"))return"Дождь";
        return"Снег";
    }
    public static String shortCond(int code){
        String k=kind(code);
        if(k.equals("sun"))return"ЯСНО";
        if(k.equals("partly"))return"ОБЛАЧНО";
        if(k.equals("cloud"))return"ПАСМУРНО";
        if(k.equals("ice"))return"ГОЛОЛЕД";
        if(k.equals("rain"))return"ДОЖДЬ";
        return"СНЕГ";
    }
    public String[] advice(){
        String k=kind(code);
        if(k.equals("ice")) return new String[]{"warn","На улице гололёд — осторожно, скользко! Шагай не спеша."};
        if(k.equals("rain")) return new String[]{"umbrella","Дождь — возьми зонт, а то промокнешь!"};
        if(temp>=28) return new String[]{"drop","Пекло "+fmt(temp)+"° — вода и панама обязательны!"};
        if(k.equals("snow")) return new String[]{"hat","За окном "+fmt(temp)+"° и снег — не забудь шапку и шарф!"};
        if(temp<=0) return new String[]{"hat","На улице "+fmt(temp)+"° и мороз — не забудь шапку и шарф!"};
        if(k.equals("sun")&&temp>=5) return new String[]{"sun","Ясно и "+fmt(temp)+"° — отличный день для прогулки!"};
        return new String[]{"hat","Прохладно, "+fmt(temp)+"° — оденься теплее!"};
    }
    public String dateStr(){
        Calendar c=Calendar.getInstance();
        return DAYS[c.get(Calendar.DAY_OF_WEEK)-1]+", "+c.get(Calendar.DAY_OF_MONTH)+" "+MONTHS[c.get(Calendar.MONTH)];
    }
    public String[] weekLabels(){
        Calendar c=Calendar.getInstance(); String[] out=new String[7];
        for(int i=0;i<7;i++) out[i]= i==0?"СЕГ":DAYS[(c.get(Calendar.DAY_OF_WEEK)-1+i)%7];
        return out;
    }
    public int daysToNewYear(){
        Calendar n=Calendar.getInstance();
        Calendar ny=Calendar.getInstance();
        ny.set(n.get(Calendar.YEAR)+1,Calendar.JANUARY,1,0,0,0);
        ny.set(Calendar.MILLISECOND,0);
        return (int)Math.max(0,(ny.getTimeInMillis()-n.getTimeInMillis())/86400000L);
    }
    public void demo(int cityIdx){
        int off = cityIdx==1?-6 : cityIdx==2?-8 : cityIdx==3?7 : 0;
        city=CITIES[cityIdx][0];
        temp=-4+off; feels=-9+off; code=71; wind=5; hum=87;
        int[] hi={-3,-5,-1,0,2,4,-2}, lo={-8,-10,-6,-5,-2,0,-7};
        int[] dc={71,71,2,0,3,61,71};
        for(int i=0;i<7;i++){ dHi[i]=hi[i]+off; dLo[i]=lo[i]+off; dCode[i]=dc[i]; }
        live=false;
    }
    public void fetch(final int cityIdx, final Cb cb){
        if(loading) return;
        loading=true;
        new Thread(new Runnable(){ public void run(){
            HttpURLConnection con=null;
            try{
                String url="https://api.open-meteo.com/v1/forecast?latitude="+CITIES[cityIdx][1]
                  +"&longitude="+CITIES[cityIdx][2]
                  +"&current=temperature_2m,apparent_temperature,relative_humidity_2m,weather_code,wind_speed_10m"
                  +"&daily=weather_code,temperature_2m_max,temperature_2m_min&timezone=auto&forecast_days=7";
                con=(HttpURLConnection)new URL(url).openConnection();
                con.setConnectTimeout(8000); con.setReadTimeout(8000);
                con.setRequestProperty("User-Agent","MeteoStation/1.1");
                BufferedReader r=new BufferedReader(new InputStreamReader(con.getInputStream(),"UTF-8"));
                StringBuilder sb=new StringBuilder(); String line;
                while((line=r.readLine())!=null) sb.append(line);
                r.close();
                final String json=sb.toString();
                JSONObject j=new JSONObject(json);
                JSONObject cur=j.getJSONObject("current");
                final int t=(int)Math.round(cur.getDouble("temperature_2m"));
                final int f=(int)Math.round(cur.getDouble("apparent_temperature"));
                final int hm=(int)Math.round(cur.getDouble("relative_humidity_2m"));
                final int wd=(int)Math.round(cur.getDouble("wind_speed_10m")/3.6);
                final int cd=cur.getInt("weather_code");
                JSONObject d=j.getJSONObject("daily");
                JSONArray dc=d.getJSONArray("weather_code"), dh=d.getJSONArray("temperature_2m_max"), dl=d.getJSONArray("temperature_2m_min");
                final int[] nc=new int[7], nh=new int[7], nl=new int[7];
                for(int i=0;i<7;i++){ nc[i]=dc.getInt(i); nh[i]=(int)Math.round(dh.getDouble(i)); nl[i]=(int)Math.round(dl.getDouble(i)); }
                ui.post(new Runnable(){ public void run(){
                    temp=t; feels=f; hum=hm; wind=wd; code=cd;
                    dCode=nc; dHi=nh; dLo=nl;
                    city=CITIES[cityIdx][0]; live=true; updated=System.currentTimeMillis(); loading=false;
                    if(cacheSink!=null) cacheSink.accept(json);
                    if(cb!=null) cb.done(true);
                }});
            }catch(Exception e){
                ui.post(new Runnable(){ public void run(){ loading=false; if(cb!=null) cb.done(false); }});
            }finally{ if(con!=null) con.disconnect(); }
        }}).start();
    }
    public void fromCache(String json, int cityIdx){
        try{
            JSONObject j=new JSONObject(json); JSONObject cur=j.getJSONObject("current");
            int t=(int)Math.round(cur.getDouble("temperature_2m"));
            int f=(int)Math.round(cur.getDouble("apparent_temperature"));
            int hm=(int)Math.round(cur.getDouble("relative_humidity_2m"));
            int wd=(int)Math.round(cur.getDouble("wind_speed_10m")/3.6);
            int cd=cur.getInt("weather_code");
            JSONObject d=j.getJSONObject("daily");
            JSONArray dc=d.getJSONArray("weather_code"), dh=d.getJSONArray("temperature_2m_max"), dl=d.getJSONArray("temperature_2m_min");
            int[] nc=new int[7], nh=new int[7], nl=new int[7];
            for(int i=0;i<7;i++){ nc[i]=dc.getInt(i); nh[i]=(int)Math.round(dh.getDouble(i)); nl[i]=(int)Math.round(dl.getDouble(i)); }
            temp=t; feels=f; hum=hm; wind=wd; code=cd; dCode=nc; dHi=nh; dLo=nl;
            city=CITIES[cityIdx][0]; live=true;
        }catch(Exception ignored){ demo(cityIdx); }
    }
    public static String upper(String s){
        return s.toUpperCase(new Locale("ru")).replace('—','-').replace('−','-').replace('·','.').replace('Ё','Е');
    }
}
