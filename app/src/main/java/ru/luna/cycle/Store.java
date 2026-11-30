package ru.luna.cycle;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONObject;

public class Store {
    private static SharedPreferences p(Context c) {
        return c.getSharedPreferences("luna_local", Context.MODE_PRIVATE);
    }
    public static String get(Context c, String k, String d) { return p(c).getString(k, d); }
    public static void put(Context c, String k, String v) { p(c).edit().putString(k, v).apply(); }
    public static JSONArray meds(Context c) {
        try { return new JSONArray(get(c, "meds", "[]")); } catch (Exception e) { return new JSONArray(); }
    }
    public static void saveMeds(Context c, JSONArray a) { put(c, "meds", a.toString()); }
}
