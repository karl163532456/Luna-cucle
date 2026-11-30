package ru.luna.cycle;

import android.app.*;
import android.os.*;
import android.content.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.*;
import android.widget.*;
import org.json.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends Activity {
    int purple = Color.rgb(111, 61, 145), ink = Color.rgb(54, 39, 64);
    LinearLayout root, content;
    EditText cycleStart, cycleLen, periodLen;
    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission("android.permission.POST_NOTIFICATIONS") != android.content.pm.PackageManager.PERMISSION_GRANTED)
            requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 8);
        showHome();
    }
    TextView text(String s, int size, int color, boolean bold) {
        TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(null, Typeface.BOLD); t.setPadding(0, 8, 0, 8); return t;
    }
    void base(String heading) {
        ScrollView sc = new ScrollView(this);
        root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(22, 24, 22, 24); root.setBackgroundColor(Color.rgb(250,246,251));
        sc.addView(root); setContentView(sc);
        TextView brand = text("luna", 30, purple, true); root.addView(brand);
        root.addView(text(heading, 21, ink, true));
    }
    EditText field(String hint, String value, int inputType) {
        EditText e = new EditText(this); e.setSingleLine(true); e.setHint(hint); e.setText(value);
        e.setInputType(inputType); e.setPadding(14, 8, 14, 8);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.bottomMargin=8; e.setLayoutParams(p); return e;
    }
    Button button(String label, Runnable r) {
        Button b = new Button(this); b.setText(label); b.setTextColor(Color.WHITE); b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(purple));
        b.setOnClickListener(v -> r.run()); LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1,-2); p.bottomMargin=8; b.setLayoutParams(p); return b;
    }
    void showHome() {
        base("Твой календарь");
        String start = Store.get(this, "cycle_start", new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date()));
        int cl = Integer.parseInt(Store.get(this,"cycle_len","28"));
        int pl = Integer.parseInt(Store.get(this,"period_len","5"));
        root.addView(text("Данные хранятся только на этом телефоне", 13, Color.GRAY, false));
        root.addView(text("Последнее начало месячных", 15, ink, true));
        cycleStart = field("ГГГГ-ММ-ДД", start, 1); root.addView(cycleStart);
        root.addView(text("Средняя длина цикла (дней)", 15, ink, true));
        cycleLen = field("28", ""+cl, 2); root.addView(cycleLen);
        root.addView(text("Длительность месячных (дней)", 15, ink, true));
        periodLen = field("5", ""+pl, 2); root.addView(periodLen);
        root.addView(button("Сохранить цикл", () -> {
            Store.put(this,"cycle_start",cycleStart.getText().toString().trim());
            Store.put(this,"cycle_len",cycleLen.getText().toString().trim());
            Store.put(this,"period_len",periodLen.getText().toString().trim());
            showHome();
        }));
        root.addView(text("Прогноз", 19, purple, true));
        try {
            Date d = new SimpleDateFormat("yyyy-MM-dd",Locale.US).parse(start);
            Calendar c = Calendar.getInstance(); c.setTime(d);
            Date next = new Date(d.getTime() + cl*86400000L);
            root.addView(text("Следующие месячные: " + new SimpleDateFormat("d MMMM yyyy",new Locale("ru")).format(next),16,ink,true));
            Calendar ov = Calendar.getInstance(); ov.setTime(next); ov.add(Calendar.DAY_OF_YEAR,-14);
            root.addView(text("Ориентировочная овуляция: " + new SimpleDateFormat("d MMMM yyyy",new Locale("ru")).format(ov.getTime()),15,ink,false));
            Calendar fertile = (Calendar)ov.clone(); fertile.add(Calendar.DAY_OF_YEAR,-5);
            Calendar end = (Calendar)ov.clone(); end.add(Calendar.DAY_OF_YEAR,1);
            root.addView(text("Предполагаемое фертильное окно: " +
                new SimpleDateFormat("d MMM",new Locale("ru")).format(fertile.getTime()) + " — " +
                new SimpleDateFormat("d MMM yyyy",new Locale("ru")).format(end.getTime()),15,ink,false));
            root.addView(text("Это приблизительный календарный прогноз, не метод контрацепции.",12,Color.GRAY,false));
        } catch(Exception ex) { root.addView(text("Проверь дату: используй формат ГГГГ-ММ-ДД.",13,Color.RED,false)); }
        root.addView(button("Мои препараты и напоминания", () -> showMeds()));
    }
    void showMeds() {
        base("Препараты");
        root.addView(text("Напоминания работают локально. Разреши уведомления Android.",13,Color.GRAY,false));
        JSONArray a = Store.meds(this);
        for (int i=0;i<a.length();i++) {
            JSONObject m=a.optJSONObject(i);
            if(m!=null) root.addView(text(m.optString("name")+" · "+m.optString("dose")+" · "+String.format(Locale.US,"%02d:%02d",m.optInt("hour"),m.optInt("minute"))+
                "\nСхема: "+m.optInt("active")+" дн. приёма / "+m.optInt("pause")+" дн. перерыва",15,ink,false));
        }
        EditText name=field("Название препарата", "",1); root.addView(name);
        EditText dose=field("Дозировка (например, 1 таблетка)", "",1); root.addView(dose);
        EditText time=field("Время ЧЧ:ММ, например 09:00", "09:00",1); root.addView(time);
        EditText active=field("Дней приёма подряд", "21",2); root.addView(active);
        EditText pause=field("Дней перерыва", "7",2); root.addView(pause);
        root.addView(button("Добавить напоминание", () -> {
            try {
                String[] hm=time.getText().toString().split(":");
                int h=Integer.parseInt(hm[0]), mi=Integer.parseInt(hm[1]);
                if(h<0||h>23||mi<0||mi>59||name.getText().toString().trim().isEmpty()) throw new Exception();
                JSONObject m=new JSONObject(); String id=UUID.randomUUID().toString();
                m.put("id",id); m.put("name",name.getText().toString().trim()); m.put("dose",dose.getText().toString().trim());
                m.put("hour",h); m.put("minute",mi); m.put("active",Integer.parseInt(active.getText().toString()));
                m.put("pause",Integer.parseInt(pause.getText().toString())); m.put("start",System.currentTimeMillis());
                a.put(m); Store.saveMeds(this,a); AlarmReceiver.scheduleNext(this,m); showMeds();
            } catch(Exception ex) { new AlertDialog.Builder(this).setMessage("Проверь название, время и количество дней.").setPositiveButton("ОК",null).show(); }
        }));
        root.addView(button("← К календарю", () -> showHome()));
    }
}
