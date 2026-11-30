package ru.luna.cycle;

import android.app.*;
import android.os.*;
import android.content.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;
import org.json.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends Activity {
    private final int bg=Color.rgb(250,247,250), card=Color.WHITE, ink=Color.rgb(54,42,58), muted=Color.rgb(137,126,141), plum=Color.rgb(139,91,153), pink=Color.rgb(246,224,235), mint=Color.rgb(224,241,232), lavender=Color.rgb(237,229,245), line=Color.rgb(239,233,240);
    private LinearLayout root, body;
    private Calendar viewedMonth=Calendar.getInstance();
    private final Locale ru=new Locale("ru","RU");
    @Override public void onCreate(Bundle b){super.onCreate(b); getWindow().setStatusBarColor(bg); getWindow().setNavigationBarColor(Color.WHITE); if(Build.VERSION.SDK_INT>=21)getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR); if(Build.VERSION.SDK_INT>=33&&checkSelfPermission("android.permission.POST_NOTIFICATIONS")!=android.content.pm.PackageManager.PERMISSION_GRANTED)requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},8); showHome();}
    private int dp(float v){return (int)(v*getResources().getDisplayMetrics().density+.5f);}
    private GradientDrawable shape(int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));return d;}
    private TextView txt(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);t.setIncludeFontPadding(true);return t;}
    private LinearLayout column(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;}
    private LinearLayout row(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.HORIZONTAL);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
    private void space(LinearLayout p,int h){View v=new View(this);p.addView(v,new LinearLayout.LayoutParams(1,dp(h)));}
    private void pad(View v,int l,int t,int r,int b){v.setPadding(dp(l),dp(t),dp(r),dp(b));}
    private LinearLayout.LayoutParams lp(int w,int h){return new LinearLayout.LayoutParams(w<0?w:dp(w),h<0?h:dp(h));}
    private void base(String eyebrow,String title){ScrollView sc=new ScrollView(this);sc.setFillViewport(true);root=column();root.setBackgroundColor(bg);pad(root,20,18,20,22);sc.addView(root);setContentView(sc);TextView brand=txt("luna  ✿",25,plum,true);root.addView(brand);space(root,14);root.addView(txt(eyebrow.toUpperCase(ru),11,muted,true));space(root,3);root.addView(txt(title,27,ink,true));space(root,18);}
    private LinearLayout panel(){LinearLayout p=column();pad(p,16,15,16,15);p.setBackground(shape(card,22));p.setElevation(dp(2));LinearLayout.LayoutParams q=lp(-1,-2);q.bottomMargin=dp(13);return p;}
    private void addPanel(LinearLayout p){root.addView(p,lp(-1,-2));}
    private TextView action(String label,boolean primary,Runnable run){TextView b=txt(label,14,primary?Color.WHITE:plum,true);b.setGravity(Gravity.CENTER);pad(b,16,13,16,13);b.setBackground(shape(primary?plum:lavender,16));b.setOnClickListener(v->run.run());return b;}
    private String dateString(Calendar c){return new SimpleDateFormat("yyyy-MM-dd",Locale.US).format(c.getTime());}
    private Calendar start(){Calendar c=Calendar.getInstance();try{c.setTime(new SimpleDateFormat("yyyy-MM-dd",Locale.US).parse(Store.get(this,"cycle_start",dateString(Calendar.getInstance()))));}catch(Exception ignored){};zero(c);return c;}
    private void zero(Calendar c){c.set(Calendar.HOUR_OF_DAY,0);c.set(Calendar.MINUTE,0);c.set(Calendar.SECOND,0);c.set(Calendar.MILLISECOND,0);}
    private int cycleLen(){return clamp(parse(Store.get(this,"cycle_len","28"),28),15,60);}
    private int periodLen(){return clamp(parse(Store.get(this,"period_len","5"),5),1,10);}
    private int parse(String s,int d){try{return Integer.parseInt(s);}catch(Exception e){return d;}}
    private int clamp(int n,int a,int b){return Math.max(a,Math.min(b,n));}
    private Calendar plus(Calendar c,int days){Calendar x=(Calendar)c.clone();x.add(Calendar.DAY_OF_YEAR,days);return x;}
    private int dayDiff(Calendar a,Calendar b){return (int)((a.getTimeInMillis()-b.getTimeInMillis())/86400000L);}
    private Calendar nextPeriod(){return plus(start(),cycleLen());}
    private Calendar ovulation(){return plus(nextPeriod(),-14);}
    private boolean isPeriod(Calendar d){int delta=dayDiff(d,start());int mod=((delta%cycleLen())+cycleLen())%cycleLen();return mod<periodLen();}
    private boolean isFertile(Calendar d){int delta=dayDiff(d,ovulation());return delta>=-5&&delta<=1;}
    private void showHome(){base("ТВОЁ ПРОСТРАНСТВО","Цикл в гармонии");Calendar today=Calendar.getInstance();zero(today);Calendar s=start(), next=nextPeriod(), ov=ovulation();int until=dayDiff(next,today);
        LinearLayout hero=column();pad(hero,19,18,19,18);hero.setBackground(shape(lavender,24));hero.addView(txt("СЕГОДНЯ · "+new SimpleDateFormat("d MMMM",ru).format(today.getTime()),12,plum,true));space(hero,9);hero.addView(txt(until>=0?"До следующих месячных":"Новый цикл уже близко",21,ink,true));space(hero,5);hero.addView(txt(until>=0?"Ориентировочно через "+until+" дн.":"Прогноз обновится после отметки начала",14,muted,false));space(hero,15);TextView open=action("Открыть календарь",true,()->showCalendar());hero.addView(open);addPanel(hero);
        LinearLayout p=panel();p.addView(txt("ТВОЙ ЦИКЛ",12,muted,true));space(p,10);LinearLayout stats=row();stats.setGravity(Gravity.TOP);stats.addView(stat("Длина цикла",cycleLen()+" дней",lavender),new LinearLayout.LayoutParams(0,-2,1));View gap=new View(this);stats.addView(gap,lp(9,1));stats.addView(stat("Месячные",periodLen()+" дней",pink),new LinearLayout.LayoutParams(0,-2,1));p.addView(stats);space(p,12);p.addView(txt("Последнее начало: "+new SimpleDateFormat("d MMMM yyyy",ru).format(s.getTime()),13,muted,false));p.addView(action("Изменить параметры цикла",false,()->editCycle()));addPanel(p);
        LinearLayout forecast=panel();forecast.addView(txt("БЛИЖАЙШИЕ ДАТЫ",12,muted,true));space(forecast,10);forecast.addView(infoRow("🌸","Следующие месячные",new SimpleDateFormat("d MMMM",ru).format(next.getTime()),pink));forecast.addView(infoRow("✦","Предполагаемая овуляция",new SimpleDateFormat("d MMMM",ru).format(ov.getTime()),lavender));forecast.addView(infoRow("♡","Фертильное окно",new SimpleDateFormat("d MMM",ru).format(plus(ov,-5).getTime())+" — "+new SimpleDateFormat("d MMM",ru).format(plus(ov,1).getTime()),mint));space(forecast,8);forecast.addView(txt("Прогноз приблизительный и не подходит для контрацепции.",11,muted,false));addPanel(forecast);
        LinearLayout meds=panel();meds.addView(txt("ЗАБОТА О СЕБЕ",12,muted,true));space(meds,5);meds.addView(txt("Напоминания о препаратах",17,ink,true));space(meds,4);meds.addView(txt("Управляй расписанием приёма в одном месте.",13,muted,false));space(meds,12);meds.addView(action("Мои препараты  →",false,()->showMeds()));addPanel(meds);nav("home");}
    private LinearLayout stat(String label,String value,int color){LinearLayout x=column();pad(x,12,12,12,12);x.setBackground(shape(color,16));x.addView(txt(label,11,muted,false));space(x,5);x.addView(txt(value,19,ink,true));return x;}
    private LinearLayout infoRow(String emoji,String label,String value,int color){LinearLayout r=row();pad(r,0,8,0,8);TextView dot=txt(emoji,20,plum,true);r.addView(dot,lp(34,-2));LinearLayout c=column();c.addView(txt(label,13,muted,false));c.addView(txt(value,15,ink,true));r.addView(c,new LinearLayout.LayoutParams(0,-2,1));return r;}
    private void editCycle(){
        LinearLayout p=panel();
        p.addView(txt("Параметры цикла",19,ink,true));
        space(p,14);
        p.addView(txt("Дата последнего начала месячных",13,muted,true));
        space(p,6);
        Calendar current=start();
        final TextView[] dateRef=new TextView[1];
        dateRef[0]=action(new SimpleDateFormat("d MMMM yyyy",ru).format(current.getTime())+"  ▾",false,()->pickDate(current,c->{
            dateRef[0].setText(new SimpleDateFormat("d MMMM yyyy",ru).format(c.getTime())+"  ▾");
            dateRef[0].setTag(dateString(c));
        }));
        TextView date=dateRef[0];
        date.setTag(dateString(current));
        p.addView(date);
        space(p,14);
        p.addView(txt("Средняя длина цикла",13,muted,true));
        final TextView[] cycleRef=new TextView[1];
        cycleRef[0]=numberButton(cycleLen()+" дней",15,60,cycleLen(),v->cycleRef[0].setText(v+" дней"));
        p.addView(cycleRef[0]);
        space(p,12);
        p.addView(txt("Длительность месячных",13,muted,true));
        final TextView[] periodRef=new TextView[1];
        periodRef[0]=numberButton(periodLen()+" дней",1,10,periodLen(),v->periodRef[0].setText(v+" дней"));
        p.addView(periodRef[0]);
        space(p,16);
        p.addView(action("Сохранить изменения",true,()->{
            Store.put(this,"cycle_start",String.valueOf(date.getTag()));
            Store.put(this,"cycle_len",cycleRef[0].getText().toString().split(" ")[0]);
            Store.put(this,"period_len",periodRef[0].getText().toString().split(" ")[0]);
            showHome();
        }));
        p.addView(action("Отмена",false,()->showHome()));
        base("НАСТРОЙКИ","Параметры цикла");
        addPanel(p);
        nav("home");
    }
    private interface NumberChosen{void on(int value);}
    private TextView numberButton(String label,int min,int max,int val,NumberChosen done){TextView b=action(label+"  ▾",false,()->{LinearLayout box=column();NumberPicker np=new NumberPicker(this);np.setMinValue(min);np.setMaxValue(max);np.setValue(val);box.addView(np);new AlertDialog.Builder(this).setTitle("Выбери количество дней").setView(box).setNegativeButton("Отмена",null).setPositiveButton("Готово",(d,w)->done.on(np.getValue())).show();});return b;}
    private interface DateChosen{void on(Calendar c);}
    private void pickDate(Calendar initial,DateChosen done){DatePickerDialog d=new DatePickerDialog(this,(v,y,m,day)->{Calendar c=Calendar.getInstance();c.set(y,m,day);zero(c);done.on(c);},initial.get(Calendar.YEAR),initial.get(Calendar.MONTH),initial.get(Calendar.DAY_OF_MONTH));d.setTitle("Выбери дату");d.show();}
    private void showCalendar(){
        base("КАЛЕНДАРЬ","Твой месяц");
        LinearLayout p=panel();
        LinearLayout head=row();
        TextView prev=action("‹",false,()->{viewedMonth.add(Calendar.MONTH,-1);showCalendar();});
        TextView month=txt(new SimpleDateFormat("LLLL yyyy",ru).format(viewedMonth.getTime()),18,ink,true);
        month.setGravity(Gravity.CENTER);
        TextView next=action("›",false,()->{viewedMonth.add(Calendar.MONTH,1);showCalendar();});
        head.addView(prev,lp(48,42));
        head.addView(month,new LinearLayout.LayoutParams(0,dp(42),1));
        head.addView(next,lp(48,42));
        p.addView(head);
        space(p,14);

        String[] names={"ПН","ВТ","СР","ЧТ","ПТ","СБ","ВС"};
        LinearLayout weekdays=row();
        for(String name:names){
            TextView label=txt(name,10,muted,true);
            label.setGravity(Gravity.CENTER);
            weekdays.addView(label,new LinearLayout.LayoutParams(0,dp(30),1));
        }
        p.addView(weekdays);

        Calendar first=(Calendar)viewedMonth.clone();
        first.set(Calendar.DAY_OF_MONTH,1);
        int offset=(first.get(Calendar.DAY_OF_WEEK)+5)%7;
        int days=first.getActualMaximum(Calendar.DAY_OF_MONTH);
        Calendar today=Calendar.getInstance(); zero(today);
        int cells=((offset+days+6)/7)*7;
        for(int rowIndex=0;rowIndex<cells/7;rowIndex++){
            LinearLayout week=row();
            for(int col=0;col<7;col++){
                int cell=rowIndex*7+col;
                int day=cell-offset+1;
                if(day<1||day>days){
                    View blank=new View(this);
                    week.addView(blank,new LinearLayout.LayoutParams(0,dp(52),1));
                    continue;
                }
                Calendar d=(Calendar)first.clone();
                d.set(Calendar.DAY_OF_MONTH,day);
                boolean periodDay=isPeriod(d);
                boolean ovDay=dayDiff(d,ovulation())==0;
                boolean fertileDay=isFertile(d)&&!periodDay&&!ovDay;
                int fill=periodDay?pink:(ovDay?lavender:(fertileDay?mint:Color.TRANSPARENT));
                LinearLayout.LayoutParams cellParams=new LinearLayout.LayoutParams(0,dp(52),1);
                cellParams.setMargins(dp(2),dp(2),dp(2),dp(2));
                LinearLayout dayBox=column();
                dayBox.setGravity(Gravity.CENTER);
                dayBox.setBackground(shape(fill,13));
                TextView number=txt(String.valueOf(day),14,ink,d.equals(today));
                number.setGravity(Gravity.CENTER);
                dayBox.addView(number);
                String symbol=periodDay?"●":(ovDay?"✦":(fertileDay?"·":" "));
                TextView mark=txt(symbol,10,periodDay?plum:(ovDay?plum:muted),true);
                mark.setGravity(Gravity.CENTER);
                dayBox.addView(mark);
                final Calendar chosen=(Calendar)d.clone();
                dayBox.setOnClickListener(v->new AlertDialog.Builder(this)
                    .setTitle(new SimpleDateFormat("d MMMM yyyy",ru).format(chosen.getTime()))
                    .setMessage("Отметить этот день как начало месячных?")
                    .setNegativeButton("Отмена",null)
                    .setPositiveButton("Отметить",(dialog,which)->{
                        Store.put(this,"cycle_start",dateString(chosen));
                        showCalendar();
                    }).show());
                week.addView(dayBox,cellParams);
            }
            p.addView(week);
        }
        space(p,14);
        p.addView(legend("●","Месячные",pink));
        p.addView(legend("✦","Овуляция",lavender));
        p.addView(legend("·","Фертильное окно",mint));
        space(p,10);
        p.addView(txt("Нажми на дату, чтобы отметить начало месячных.",12,muted,false));
        addPanel(p);
        space(root,2);
        root.addView(action("Отметить начало месячных",true,()->pickDate(Calendar.getInstance(),c->{
            Store.put(this,"cycle_start",dateString(c));
            showCalendar();
        })));
        nav("calendar");
    }
    private TextView legend(String symbol,String label,int color){
        TextView t=txt(symbol+"   "+label,12,muted,false);
        pad(t,0,5,0,5);
        return t;
    }
    private void showMeds(){base("НАПОМИНАНИЯ","Мои препараты");JSONArray a=Store.meds(this);if(a.length()==0){LinearLayout empty=panel();empty.addView(txt("Пока нет напоминаний",17,ink,true));space(empty,5);empty.addView(txt("Добавь препарат — приложение напомнит о времени приёма.",13,muted,false));addPanel(empty);}for(int i=0;i<a.length();i++){JSONObject m=a.optJSONObject(i);if(m==null)continue;final String id=m.optString("id");LinearLayout p=panel();p.addView(txt(m.optString("name"),18,ink,true));space(p,4);p.addView(txt(m.optString("dose"),13,muted,false));space(p,6);p.addView(txt(String.format(Locale.US,"Каждый день в %02d:%02d",m.optInt("hour"),m.optInt("minute")),15,plum,true));p.addView(txt("Схема: "+m.optInt("active")+" дн. приёма / "+m.optInt("pause")+" дн. перерыва",12,muted,false));p.addView(action("Удалить напоминание",false,()->{JSONArray updated=Store.meds(this);JSONArray kept=new JSONArray();for(int j=0;j<updated.length();j++){JSONObject x=updated.optJSONObject(j);if(x!=null&&!x.optString("id").equals(id))kept.put(x);}Store.saveMeds(this,kept);showMeds();}));addPanel(p);}
        LinearLayout form=panel();form.addView(txt("Новое напоминание",18,ink,true));space(form,12);EditText name=edit("Название препарата");form.addView(name);space(form,8);EditText dose=edit("Дозировка, например 1 таблетка");form.addView(dose);space(form,8);final int[] hm={9,0};final TextView[] timeRef=new TextView[1];timeRef[0]=action("09:00  ▾",false,()->{TimePickerDialog td=new TimePickerDialog(this,(v,h,min)->{hm[0]=h;hm[1]=min;timeRef[0].setText(String.format(Locale.US,"%02d:%02d  ▾",h,min));},hm[0],hm[1],true);td.setTitle("Время приёма");td.show();});TextView time=timeRef[0];form.addView(txt("Время приёма",12,muted,true));form.addView(time);space(form,10);form.addView(txt("Дней приёма подряд",12,muted,true));final int[] active={21},pause={7};TextView activeB=numberButton("21 день",1,365,21,v->{active[0]=v;activeBsafe(form,"active_label",v+" дней");});activeB.setTag("active_label");form.addView(activeB);space(form,8);form.addView(txt("Дней перерыва",12,muted,true));TextView pauseB=numberButton("7 дней",0,90,7,v->{pause[0]=v;activeBsafe(form,"pause_label",v+" дней");});pauseB.setTag("pause_label");form.addView(pauseB);space(form,14);form.addView(action("Сохранить напоминание",true,()->{try{if(name.getText().toString().trim().isEmpty())throw new Exception();JSONObject m=new JSONObject();String id=UUID.randomUUID().toString();m.put("id",id);m.put("name",name.getText().toString().trim());m.put("dose",dose.getText().toString().trim());m.put("hour",hm[0]);m.put("minute",hm[1]);m.put("active",active[0]);m.put("pause",pause[0]);m.put("start",System.currentTimeMillis());a.put(m);Store.saveMeds(this,a);AlarmReceiver.scheduleNext(this,m);showMeds();}catch(Exception e){new AlertDialog.Builder(this).setMessage("Укажи название препарата.").setPositiveButton("ОК",null).show();}}));addPanel(form);root.addView(txt("Напоминания сохраняются только на этом телефоне. Разреши уведомления Android.",11,muted,false));nav("meds");}
    private void activeBsafe(LinearLayout p,String tag,String value){for(int i=0;i<p.getChildCount();i++){View v=p.getChildAt(i);if(tag.equals(v.getTag())&&v instanceof TextView){((TextView)v).setText(value+"  ▾");return;}}}
    private EditText edit(String hint){EditText e=new EditText(this);e.setSingleLine(true);e.setTextSize(14);e.setTextColor(ink);e.setHintTextColor(muted);e.setHint(hint);e.setPadding(dp(14),dp(11),dp(14),dp(11));e.setBackground(shape(bg,14));return e;}
    private void nav(String selected){LinearLayout n=row();n.setGravity(Gravity.CENTER);pad(n,8,8,8,8);n.setBackground(shape(Color.WHITE,20));String[][] items={{"⌂","Главная","home"},{"▦","Календарь","calendar"},{"♡","Препараты","meds"}};for(String[] it:items){TextView b=txt(it[0]+"\n"+it[1],11,selected.equals(it[2])?plum:muted,true);b.setGravity(Gravity.CENTER);n.addView(b,new LinearLayout.LayoutParams(0,dp(48),1));b.setOnClickListener(v->{if(it[2].equals("home"))showHome();else if(it[2].equals("calendar"))showCalendar();else showMeds();});}LinearLayout.LayoutParams q=lp(-1,-2);q.topMargin=dp(6);root.addView(n,q);}
}
