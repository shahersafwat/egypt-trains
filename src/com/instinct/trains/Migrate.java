package com.instinct.trains;

import android.app.Activity;
import android.view.View;
import android.webkit.ValueCallback;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONTokener;

/**
 * One-time import of the settings the old web version stored in the WebView's localStorage.
 * The same package and the same asset path give the WebView access to the storage the previous
 * builds wrote, so nothing the user had set is lost when the native screens take over.
 */
public class Migrate {

    public interface Done { void finished(boolean changed); }

    public static void run(final Activity act, final Prefs prefs, final Done done) {
        if (prefs.flag("migrated", false)) {
            done.finished(false);
            return;
        }
        final boolean[] handled = {false};
        final WebView wv;
        try {
            wv = new WebView(act);
        } catch (Throwable t) {
            prefs.setFlag("migrated", true);
            done.finished(false);
            return;
        }
        try {
            wv.getSettings().setJavaScriptEnabled(true);
            wv.getSettings().setDomStorageEnabled(true);
            wv.setVisibility(View.INVISIBLE);
            wv.setWebViewClient(new WebViewClient() {
                @Override
                public void onPageFinished(WebView v, String url) {
                    try {
                        v.evaluateJavascript(
                                "(function(){var o={};try{for(var i=0;i<localStorage.length;i++){"
                                        + "var k=localStorage.key(i);o[k]=localStorage.getItem(k);}"
                                        + "}catch(e){}return JSON.stringify(o);})()",
                                new ValueCallback<String>() {
                                    public void onReceiveValue(String value) {
                                        if (handled[0]) return;
                                        handled[0] = true;
                                        boolean changed = apply(act, prefs, value);
                                        destroy(wv);
                                        done.finished(changed);
                                    }
                                });
                    } catch (Throwable t) {
                        if (!handled[0]) {
                            handled[0] = true;
                            prefs.setFlag("migrated", true);
                            destroy(wv);
                            done.finished(false);
                        }
                    }
                }
            });
            wv.loadUrl("file:///android_asset/trains.html");
            act.getWindow().getDecorView().postDelayed(new Runnable() {
                public void run() {
                    if (handled[0]) return;
                    handled[0] = true;
                    prefs.setFlag("migrated", true);
                    destroy(wv);
                    done.finished(false);
                }
            }, 2500);
        } catch (Throwable t) {
            if (!handled[0]) {
                handled[0] = true;
                prefs.setFlag("migrated", true);
                destroy(wv);
                done.finished(false);
            }
        }
    }

    private static void destroy(WebView wv) {
        try {
            wv.loadUrl("about:blank");
            wv.destroy();
        } catch (Throwable ignored) { }
    }

    private static boolean apply(Activity act, Prefs prefs, String raw) {
        boolean changed = false;
        try {
            Object inner = new JSONTokener(raw == null ? "{}" : raw).nextValue();
            JSONObject o = new JSONObject(inner instanceof String ? (String) inner : "{}");
            String v;
            if ((v = opt(o, "tt_from")) != null && !v.equals(prefs.from())) { prefs.set("from", v); changed = true; }
            if ((v = opt(o, "tt_to")) != null && !v.equals(prefs.to())) { prefs.set("to", v); changed = true; }
            if ((v = opt(o, "tt_theme")) != null && (v.equals("auto") || v.equals("light") || v.equals("dark"))
                    && !v.equals(prefs.theme())) { prefs.set("theme", v); changed = true; }
            if ((v = opt(o, "tt_accent")) != null) {
                for (String name : Palette.ACCENTS) {
                    if (name.equals(v) && !v.equals(prefs.accent())) { prefs.set("accent", v); changed = true; }
                }
            }
            if ((v = opt(o, "tt_lang")) != null && (v.equals("ar") || v.equals("en")) && !v.equals(prefs.lang())) {
                prefs.set("lang", v);
                changed = true;
            }
            if ((v = opt(o, "tt_clock")) != null) {
                boolean h24 = "24".equals(v);
                if (h24 != prefs.clock24()) { prefs.setFlag("clock24", h24); changed = true; }
            }
            if ((v = opt(o, "tt_keep")) != null) {
                boolean k = "1".equals(v);
                if (k != prefs.keep()) { prefs.setFlag("keep", k); changed = true; }
            }
            if ((v = opt(o, "tt_favs")) != null && v.length() > 2) {
                try {
                    JSONArray arr = new JSONArray(v);
                    StringBuilder sb = new StringBuilder();
                    for (int i = 0; i < arr.length(); i++) {
                        String key = arr.getString(i);
                        if (key.indexOf('|') < 1) continue;
                        if (sb.length() > 0) sb.append('\n');
                        sb.append(key);
                    }
                    if (sb.length() > 0 && !sb.toString().equals(prefs.favs())) {
                        prefs.set("favs", sb.toString());
                        changed = true;
                    }
                } catch (Throwable ignored) { }
            }
            if ((v = opt(o, "tt_alarm")) != null && v.length() > 2) {
                try {
                    JSONObject al = new JSONObject(v);
                    long at = al.optLong("at", 0L);
                    String lbl = al.optString("lbl", "");
                    if (at > System.currentTimeMillis()) {
                        Reminder.schedule(MainActivity.I, al.optString("k", "alarm"), at, lbl, "");
                        prefs.setAlarm(al.optString("k", "alarm"), at, lbl, "");
                    }
                } catch (Throwable ignored) { }
            }
        } catch (Throwable ignored) { }
        prefs.setFlag("migrated", true);
        return changed;
    }

    private static String opt(JSONObject o, String key) {
        if (!o.has(key) || o.isNull(key)) return null;
        return o.optString(key, null);
    }
}
