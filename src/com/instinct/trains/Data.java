package com.instinct.trains;

import android.content.Context;
import android.content.res.AssetManager;
import android.util.JsonReader;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.text.Collator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** The schedule itself: loaded once from assets/schedule.json, which is generated 1:1 from the
 *  original trains.js data files that ship in the same assets folder. */
public class Data {

    public static class Stop {
        public final String name, dep, arr;
        public Stop(String n, String d, String a) { name = n; dep = d; arr = a; }
    }

    public static class Train {
        public final int n;
        public final String cls;
        public final List<Stop> stops;
        public Train(int n, String cls, List<Stop> stops) { this.n = n; this.cls = cls; this.stops = stops; }
    }

    public static class Meta {
        public final String type, cls;
        public final boolean ac;
        public Meta(String type, String cls, boolean ac) { this.type = type; this.cls = cls; this.ac = ac; }
    }

    public static class Row {
        public Train train;
        public Meta meta;
        public String dep, arr;
        public int mins, shift, segStops, i, j;
        public boolean nextDay;
        public int n() { return train.n; }
    }

    public static class Fare {
        public final Map<String, Double> base = new HashMap<String, Double>();
        public final Map<String, Map<String, Double>> ov = new HashMap<String, Map<String, Double>>();
    }

    public static final List<Train> trains = new ArrayList<Train>();
    public static final List<String> names = new ArrayList<String>();
    public static final Map<String, Fare> fares = new HashMap<String, Fare>();
    public static final Map<String, String> days = new HashMap<String, String>();
    public static final Map<String, String> stEn = new HashMap<String, String>();

    public static boolean loaded = false;

    public static final Meta M_RUS = new Meta("روسي", "ثالثة تهوية", false);
    public static final Meta M_RUS_AC = new Meta("روسي مكيف", "ثالثة مكيفة", true);
    public static final Meta M_SPAN = new Meta("مكيف اسباني", "ثانية مكيفة", true);
    public static final Meta M_VIP = new Meta("VIP", "ثانية مكيفة", true);

    public static Meta metaOf(String cls) {
        if (cls == null) return M_RUS;
        if (cls.indexOf("VIP") > -1) return M_VIP;
        if (cls.indexOf("مكيف") > -1) return M_RUS_AC;
        if (cls.indexOf("اسباني") > -1 || cls.indexOf("اسبانى") > -1) return M_SPAN;
        return M_RUS;
    }

    public static String typeEn(String type) {
        if ("روسي".equals(type)) return "3rd (fan)";
        if ("روسي مكيف".equals(type)) return "3rd AC";
        if ("مكيف اسباني".equals(type)) return "2nd AC";
        if ("VIP".equals(type)) return "VIP";
        return type;
    }

    public static String classEn(String cls) {
        if ("ثالثة تهوية".equals(cls)) return "3rd (fan)";
        if ("ثالثة مكيفة".equals(cls)) return "3rd AC";
        if ("ثانية مكيفة".equals(cls)) return "2nd AC";
        if ("أولى مكيفة".equals(cls)) return "1st AC";
        return cls;
    }

    public static String cn(String cls) { return S.en ? classEn(cls) : cls; }

    public static String mt(Meta m) { return S.en ? typeEn(m.type) : m.type; }

    public static String st(String ar) {
        if (!S.en) return ar;
        String e = stEn.get(ar);
        return e == null ? ar : e;
    }

    public static void load(Context ctx) {
        if (loaded) return;
        try {
            AssetManager am = ctx.getAssets();
            InputStream in = am.open("schedule.json");
            JsonReader r = new JsonReader(new InputStreamReader(in, "UTF-8"));
            r.beginObject();
            while (r.hasNext()) {
                String name = r.nextName();
                if ("trains".equals(name)) {
                    r.beginArray();
                    while (r.hasNext()) {
                        int n = 0;
                        String cls = "";
                        List<Stop> stops = new ArrayList<Stop>();
                        r.beginObject();
                        while (r.hasNext()) {
                            String f = r.nextName();
                            if ("n".equals(f)) n = r.nextInt();
                            else if ("cls".equals(f)) cls = str(r);
                            else if ("stops".equals(f)) {
                                r.beginArray();
                                while (r.hasNext()) {
                                    r.beginArray();
                                    java.util.List<String> parts = new java.util.ArrayList<String>();
                                    while (r.hasNext()) parts.add(str(r));
                                    r.endArray();
                                    String s0 = parts.size() > 0 ? parts.get(0) : null;
                                    String s1 = parts.size() > 1 ? parts.get(1) : null;
                                    String s2 = parts.size() > 2 ? parts.get(2) : null;
                                    if (s0 != null) stops.add(new Stop(s0, s1, s2));
                                }
                                r.endArray();
                            } else r.skipValue();
                        }
                        r.endObject();
                        trains.add(new Train(n, cls, stops));
                    }
                    r.endArray();
                } else if ("fares".equals(name)) {
                    r.beginObject();
                    while (r.hasNext()) {
                        String pair = r.nextName();
                        Fare fa = new Fare();
                        r.beginObject();
                        while (r.hasNext()) {
                            String part = r.nextName();
                            if ("base".equals(part)) readPriceMap(r, fa.base);
                            else if ("ov".equals(part)) {
                                r.beginObject();
                                while (r.hasNext()) {
                                    String tno = r.nextName();
                                    Map<String, Double> m = new HashMap<String, Double>();
                                    readPriceMap(r, m);
                                    fa.ov.put(tno, m);
                                }
                                r.endObject();
                            } else r.skipValue();
                        }
                        r.endObject();
                        fares.put(pair, fa);
                    }
                    r.endObject();
                } else if ("days".equals(name)) {
                    r.beginObject();
                    while (r.hasNext()) days.put(r.nextName(), str(r));
                    r.endObject();
                } else if ("st".equals(name)) {
                    r.beginObject();
                    while (r.hasNext()) stEn.put(r.nextName(), str(r));
                    r.endObject();
                } else r.skipValue();
            }
            r.endObject();
            r.close();
        } catch (Exception e) {
            throw new RuntimeException("schedule data failed to load: " + e, e);
        }
        LinkedHashMap<String, Boolean> seen = new LinkedHashMap<String, Boolean>();
        for (Train t : trains) for (Stop s : t.stops) seen.put(s.name, Boolean.TRUE);
        names.addAll(seen.keySet());
        final Collator col = Collator.getInstance(new Locale("ar"));
        Collections.sort(names, col);
        loaded = true;
    }

    private static void readPriceMap(JsonReader r, Map<String, Double> out) throws java.io.IOException {
        r.beginObject();
        while (r.hasNext()) out.put(r.nextName(), r.nextDouble());
        r.endObject();
    }

    private static String str(JsonReader r) throws java.io.IOException {
        try {
            return r.nextString();
        } catch (IllegalStateException e) {
            r.skipValue();
            return null;
        }
    }

    /* ---------- time helpers ---------- */
    public static int toMin(String t) {
        if (t == null || t.length() < 4) return -1;
        int c = t.indexOf(':');
        if (c < 0) return -1;
        try {
            return Integer.parseInt(t.substring(0, c)) * 60 + Integer.parseInt(t.substring(c + 1));
        } catch (NumberFormatException e) { return -1; }
    }

    public static String maskOf(int n) {
        String m = days.get(String.valueOf(n));
        return m == null ? "1111111" : m;
    }

    public static int mod7(int x) { return ((x % 7) + 7) % 7; }

    public static boolean runsOn(int n, int shift, int baseDow) {
        String m = maskOf(n);
        int idx = mod7(baseDow - shift);
        return idx < m.length() && m.charAt(idx) == '1';
    }

    /** Empty string when the train runs every day. */
    public static String runsText(int n, int shift, int baseDow) {
        String m = maskOf(n);
        StringBuilder sb = new StringBuilder();
        int count = 0;
        for (int i = 0; i < 7; i++) {
            if (m.charAt(mod7(i - shift)) == '1') {
                if (count > 0) sb.append(S.t(" و", " & "));
                sb.append(S.dayShort(i));
                count++;
            }
        }
        return count == 7 ? "" : sb.toString();
    }

    /** The train whose number is exactly this, or null. Digits only, so " 980 " still works. */
    public static Train trainByNumber(String v) {
        if (v == null) return null;
        String d = v.replaceAll("[^0-9]", "");
        if (d.length() == 0) return null;
        for (Train t : trains) if (String.valueOf(t.n).equals(d)) return t;
        return null;
    }

    /** One row for a whole train, first stop to last stop. */
    public static Row rowForTrain(Train t) {
        Row r = new Row();
        r.train = t;
        r.meta = metaOf(t.cls);
        r.i = 0;
        r.j = t.stops.size() - 1;
        Stop first = t.stops.get(0);
        Stop last = t.stops.get(r.j);
        r.dep = first.dep != null && first.dep.length() > 0 ? first.dep : first.arr;
        r.arr = last.arr != null && last.arr.length() > 0 ? last.arr : last.dep;
        r.mins = ((toMin(r.arr) - toMin(r.dep)) % 1440 + 1440) % 1440;
        r.shift = 0;
        r.nextDay = toMin(r.arr) < toMin(r.dep);
        r.segStops = r.j;
        return r;
    }

    public static List<Row> rowsFor(String from, String to) {
        List<Row> out = new ArrayList<Row>();
        if (from == null || to == null || from.length() == 0 || to.length() == 0) return out;
        for (Train t : trains) {
            int i = -1, j = -1;
            for (int k = 0; k < t.stops.size(); k++) {
                Stop s = t.stops.get(k);
                if (s.name.equals(from) && i < 0) i = k;
                if (s.name.equals(to) && i >= 0 && j < 0) j = k;
            }
            if (i < 0 || j < 0) continue;
            String dep = t.stops.get(i).dep;
            String arrRaw = t.stops.get(j).arr;
            String arr = (arrRaw == null || arrRaw.length() == 0) ? t.stops.get(j).dep : arrRaw;
            if (dep == null || arr == null) continue;
            int dm = toMin(dep), am = toMin(arr);
            if (dm < 0 || am < 0) continue;
            Row r = new Row();
            r.train = t;
            r.meta = metaOf(t.cls);
            r.dep = dep;
            r.arr = arr;
            r.mins = ((am - dm) % 1440 + 1440) % 1440;
            int shift = 0;
            for (int k = 1; k <= i; k++) {
                if (toMin(t.stops.get(k).dep) < toMin(t.stops.get(k - 1).dep)) shift++;
            }
            r.shift = shift;
            r.nextDay = am < dm;
            r.segStops = j - i;
            r.i = i;
            r.j = j;
            out.add(r);
        }
        return out;
    }

    /** Minutes until this train leaves, relative to the given day and minute; 999999 if it never does. */
    public static int nextDepOffset(Row r, int baseDow, int baseNow) {
        String m = maskOf(r.train.n);
        int dep = toMin(r.dep);
        for (int k = 0; k < 8; k++) {
            int d = mod7(baseDow + k - r.shift);
            if (m.charAt(d) != '1') continue;
            if (k == 0 && baseNow >= 0 && dep < baseNow) continue;
            return k * 1440 + dep - (baseNow < 0 ? 0 : baseNow);
        }
        return 999999;
    }

    /** Fare table for the pair, falling back to the reverse direction like the old app did. */
    public static Fare farePair(String from, String to) {
        Fare f = fares.get(from + "|" + to);
        if (f == null) f = fares.get(to + "|" + from);
        return f;
    }

    public static double[] fareOf(Row r, String from, String to) {
        Fare f = fares.get(from + "|" + to);
        if (f == null) return null;
        Map<String, Double> o = f.ov.get(String.valueOf(r.train.n));
        Double p = o != null ? o.get(r.meta.cls) : null;
        if (p == null) p = f.base.get(r.meta.cls);
        Double p2 = null;
        if ("VIP".equals(r.meta.type) || "مكيف اسباني".equals(r.meta.type)) {
            p2 = o != null ? o.get("أولى مكيفة") : null;
            if (p2 == null) p2 = f.base.get("أولى مكيفة");
        }
        if (p == null && p2 == null) return null;
        return new double[]{p == null ? -1 : p, p2 == null ? -1 : p2};
    }

    public static boolean isMainPair(String from, String to) {
        return ("البلينا".equals(from) && "ادفو".equals(to)) || ("ادفو".equals(from) && "البلينا".equals(to));
    }

    public static String hhmm(String t, boolean h24) {
        int m = toMin(t);
        if (m < 0) return t;
        int h = m / 60, mi = m % 60;
        if (h24) return two(h) + ":" + two(mi);
        String sfx = h < 12 ? S.t("ص", "AM") : S.t("م", "PM");
        int h12 = h % 12;
        if (h12 == 0) h12 = 12;
        return h12 + ":" + two(mi) + " " + sfx;
    }

    public static String two(int v) { return v < 10 ? "0" + v : String.valueOf(v); }

    public static String dur(int mins) {
        int h = mins / 60, m = mins % 60;
        if (S.en) return (h > 0 ? h + "h " : "") + (m > 0 || h == 0 ? m + "m" : "");
        String s = "";
        if (h > 0) s += h + " س ";
        if (m > 0 || h == 0) s += "و" + m + " د";
        return s.trim();
    }

    public static String price(double v) {
        if (v == Math.rint(v)) return String.valueOf((long) v);
        return String.valueOf(v);
    }
}
