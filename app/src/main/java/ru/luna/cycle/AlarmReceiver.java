package ru.luna.cycle;

import android.app.*;
import android.content.*;
import android.os.Build;
import java.util.*;
import org.json.*;

public class AlarmReceiver extends BroadcastReceiver {
    public static final String CHANNEL = "luna_meds";
    @Override public void onReceive(Context c, Intent in) {
        createChannel(c);
        String id = in.getStringExtra("med_id");
        JSONArray meds = Store.meds(c);
        for (int i=0; i<meds.length(); i++) {
            JSONObject m = meds.optJSONObject(i);
            if (m == null || !m.optString("id").equals(id)) continue;
            if (isActiveToday(c, m)) {
                String title = m.optString("name", "Напоминание");
                String dose = m.optString("dose", "");
                Notification.Builder b = Build.VERSION.SDK_INT >= 26
                    ? new Notification.Builder(c, CHANNEL) : new Notification.Builder(c);
                Notification n = b.setSmallIcon(android.R.drawable.ic_popup_reminder)
                    .setContentTitle("Время принять препарат")
                    .setContentText(title + (dose.isEmpty() ? "" : " · " + dose))
                    .setAutoCancel(true).build();
                NotificationManager nm = (NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE);
                nm.notify(id.hashCode(), n);
            }
            scheduleNext(c, m);
            break;
        }
    }
    static boolean isActiveToday(Context c, JSONObject m) {
        int active = Math.max(1, m.optInt("active", 365));
        int pause = Math.max(0, m.optInt("pause", 0));
        if (active >= 365 && pause == 0) return true;
        long start = m.optLong("start", System.currentTimeMillis());
        long days = Math.max(0, (System.currentTimeMillis() - start) / 86400000L);
        int total = active + pause;
        return total > 0 && (days % total) < active;
    }
    public static void scheduleNext(Context c, JSONObject m) {
        try {
            int h = m.optInt("hour", 9), min = m.optInt("minute", 0);
            Calendar cal = Calendar.getInstance();
            cal.set(Calendar.HOUR_OF_DAY, h); cal.set(Calendar.MINUTE, min);
            cal.set(Calendar.SECOND, 0); cal.set(Calendar.MILLISECOND, 0);
            if (cal.getTimeInMillis() <= System.currentTimeMillis()) cal.add(Calendar.DAY_OF_YEAR, 1);
            Intent i = new Intent(c, AlarmReceiver.class);
            i.putExtra("med_id", m.optString("id"));
            PendingIntent pi = PendingIntent.getBroadcast(c, m.optString("id").hashCode(), i,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            AlarmManager am = (AlarmManager)c.getSystemService(Context.ALARM_SERVICE);
            if (Build.VERSION.SDK_INT >= 23) am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, cal.getTimeInMillis(), pi);
            else am.set(AlarmManager.RTC_WAKEUP, cal.getTimeInMillis(), pi);
        } catch (Exception ignored) {}
    }
    static void createChannel(Context c) {
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel ch = new NotificationChannel(CHANNEL, "Напоминания о препаратах", NotificationManager.IMPORTANCE_HIGH);
            ((NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE)).createNotificationChannel(ch);
        }
    }
    public static void rescheduleAll(Context c) {
        JSONArray a = Store.meds(c);
        for (int i=0; i<a.length(); i++) scheduleNext(c, a.optJSONObject(i));
    }
}
