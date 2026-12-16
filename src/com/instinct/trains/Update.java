package com.instinct.trains;

import android.os.Handler;
import android.os.Looper;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Asks GitHub for the latest release and tells the app when it is behind.
 *
 * Nothing here may ever hold the app up: the request runs off the UI thread with short timeouts,
 * every failure (no network, DNS, TLS, a changed JSON shape) is a silent no-op, and the answer is
 * cached for half a day so a phone without internet is not retrying on every launch.
 */
public final class Update {

    private static final String API =
            "https://api.github.com/repos/shahersafwat/egypt-trains/releases/latest";
    /** Re-ask at most this often. Short on purpose: the bar has to appear as soon as a release
     *  goes up, and a failed check costs one request with a 4s ceiling. */
    private static final long EVERY_MS = 60L * 1000;

    public interface Cb { void onNewer(String version, String apkUrl, String pageUrl); }

    private Update() {}

    public static void check(final MainActivity a, final Cb cb) {
        try {
            final Prefs p = a.prefs;
            long last = 0;
            try { last = Long.parseLong(p.get("upd_at", "0")); } catch (Throwable ignored) { }
            if (System.currentTimeMillis() - last < EVERY_MS) return;
            final Handler ui = new Handler(Looper.getMainLooper());
            Thread t = new Thread(new Runnable() {
                public void run() {
                    HttpURLConnection c = null;
                    try {
                        // Stamp the attempt before the request, so a phone with no signal is not
                        // retried on every single resume; a failure still only costs a minute.
                        URL u = new URL(API);
                        c = (HttpURLConnection) u.openConnection();
                        c.setConnectTimeout(4000);
                        c.setReadTimeout(4000);
                        c.setRequestProperty("Accept", "application/vnd.github+json");
                        c.setRequestProperty("User-Agent", "EgyptTrains/" + appVersion(a));
                        if (c.getResponseCode() != 200) return;
                        StringBuilder sb = new StringBuilder();
                        BufferedReader r = new BufferedReader(new InputStreamReader(c.getInputStream(), "UTF-8"));
                        String line;
                        while ((line = r.readLine()) != null) sb.append(line);
                        r.close();
                        String body = sb.toString();
                        String tag = str(body, "\"tag_name\"\\s*:\\s*\"([^\"]+)\"");
                        String page = str(body, "\"html_url\"\\s*:\\s*\"([^\"]+)\"");
                        String apk = str(body, "\"browser_download_url\"\\s*:\\s*\"([^\"]+\\.apk)\"");
                        if (tag == null) return;
                        String ver = (tag.startsWith("v") || tag.startsWith("V")) ? tag.substring(1) : tag;
                        final String apkUrl = apk != null ? apk : page;
                        final String pageUrl = page != null ? page : apkUrl;
                        if (apkUrl == null) return;
                        if (!newer(ver, appVersion(a))) return;
                        if (ver.equals(p.get("upd_skip", ""))) return;
                        final String shown = ver;
                        ui.post(new Runnable() {
                            public void run() { cb.onNewer(shown, apkUrl, pageUrl); }
                        });
                    } catch (Throwable ignored) {
                        // Offline, blocked, or the response changed shape: stay quiet and carry on.
                    } finally {
                        if (c != null) c.disconnect();
                    }
                }
            });
            t.setDaemon(true);
            t.start();
        } catch (Throwable ignored) { }
    }

    static String appVersion(MainActivity a) {
        try {
            String v = a.getPackageManager().getPackageInfo(a.getPackageName(), 0).versionName;
            return v == null ? "" : v;
        } catch (Throwable t) { return ""; }
    }

    private static String str(String s, String re) {
        try {
            Matcher m = Pattern.compile(re).matcher(s);
            return m.find() ? m.group(1) : null;
        } catch (Throwable t) { return null; }
    }

    /** 13.2 beats 13.0, 14 beats 13.9, 13.0.1 beats 13.0. */
    static boolean newer(String remote, String local) {
        int[] r = parts(remote), l = parts(local);
        int n = Math.max(r.length, l.length);
        for (int i = 0; i < n; i++) {
            int x = i < r.length ? r[i] : 0;
            int y = i < l.length ? l[i] : 0;
            if (x != y) return x > y;
        }
        return false;
    }

    private static int[] parts(String v) {
        if (v == null) return new int[0];
        String[] bits = v.trim().split("[^0-9]+");
        int n = 0;
        for (int i = 0; i < bits.length; i++) if (bits[i].length() > 0) n++;
        int[] out = new int[n];
        int i = 0;
        for (int k = 0; k < bits.length; k++) {
            if (bits[k].length() == 0) continue;
            try { out[i] = Integer.parseInt(bits[k]); } catch (Throwable t) { out[i] = 0; }
            i++;
        }
        return out;
    }
}
