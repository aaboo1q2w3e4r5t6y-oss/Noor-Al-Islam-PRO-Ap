package com.noor.islam;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import org.json.JSONArray;
import org.json.JSONObject;

/** يجدول الأذان في منبه النظام حتى يعمل والتطبيق مغلق */
final class Scheduler {
    private static final int MAX = 100;
    private static final int TEST_ID = 500;
    private static final int FLAGS = PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE;

    static void saveAndApply(Context c, String json) {
        c.getSharedPreferences("adhan", Context.MODE_PRIVATE).edit().putString("list", json).apply();
        apply(c);
    }

    static void apply(Context c) {
        AlarmManager am = c.getSystemService(AlarmManager.class);
        for (int i = 0; i < MAX; i++) {
            am.cancel(PendingIntent.getBroadcast(c, i, new Intent(c, AlarmReceiver.class), FLAGS));
        }
        try {
            JSONArray list = new JSONArray(c.getSharedPreferences("adhan", Context.MODE_PRIVATE).getString("list", "[]"));
            int id = 0;
            for (int i = 0; i < list.length() && id < MAX; i++) {
                JSONObject o = list.getJSONObject(i);
                long at = o.getLong("at");
                if (at > System.currentTimeMillis()) set(c, id++, at, o.getString("sound"), o.getString("name"));
            }
        } catch (Exception e) {
            android.util.Log.e("Adhan", "schedule", e);
        }
    }

    static void test(Context c, String sound) {
        set(c, TEST_ID, System.currentTimeMillis() + 10000, sound, "تجربة");
    }

    private static void set(Context c, int id, long at, String sound, String name) {
        AlarmManager am = c.getSystemService(AlarmManager.class);
        Intent i = new Intent(c, AlarmReceiver.class).putExtra("sound", sound).putExtra("name", name);
        PendingIntent pi = PendingIntent.getBroadcast(c, id, i, FLAGS);
        PendingIntent show = PendingIntent.getActivity(c, 0, new Intent(c, MainActivity.class), FLAGS);
        try {
            am.setAlarmClock(new AlarmManager.AlarmClockInfo(at, show), pi);
        } catch (SecurityException e) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi);
        }
    }
}
