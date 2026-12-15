package com.instinct.trains;

import android.content.Context;
import android.content.SharedPreferences;

/** Everything the app remembers between launches. */
public class Prefs {
    private final SharedPreferences sp;

    public Prefs(Context c) { sp = c.getSharedPreferences("tt", Context.MODE_PRIVATE); }

    public String get(String k, String d) { return sp.getString(k, d); }
    public void set(String k, String v) { sp.edit().putString(k, v).apply(); }
    public boolean flag(String k, boolean d) { return sp.getBoolean(k, d); }
    public void setFlag(String k, boolean v) { sp.edit().putBoolean(k, v).apply(); }
    public boolean has(String k) { return sp.contains(k); }

    public String theme() { return get("theme", "auto"); }
    public String accent() { return get("accent", "indigo"); }
    public String lang() { return get("lang", "ar"); }
    public boolean clock24() { return flag("clock24", false); }
    public boolean keep() { return flag("keep", true); }
    public String from() { return get("from", ""); }
    public String to() { return get("to", ""); }
    public String favs() { return get("favs", ""); }
    /** Fixed: his own number with the country code, so the WhatsApp link works from anywhere.
     *  Digits only, no leading zero, no plus. */
    public static final String CONTACT = "201111765275";
    public String contact() { return CONTACT; }

    public String alarmKey() { return get("alarm_key", ""); }
    public long alarmAt() { return sp.getLong("alarm_at", 0L); }
    public String alarmTitle() { return get("alarm_title", ""); }
    public String alarmBody() { return get("alarm_body", ""); }

    public void setAlarm(String key, long at, String title, String body) {
        sp.edit().putString("alarm_key", key).putLong("alarm_at", at)
                .putString("alarm_title", title).putString("alarm_body", body).apply();
    }

    public void clearAlarm() {
        sp.edit().remove("alarm_key").remove("alarm_at").remove("alarm_title").remove("alarm_body").apply();
    }
}
