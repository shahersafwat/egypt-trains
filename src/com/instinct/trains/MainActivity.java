package com.instinct.trains;

import android.app.Activity;
import android.app.DatePickerDialog;
import android.content.res.Configuration;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.DatePicker;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/** The native trains app: three screens, one bottom bar, no web view. */
public class MainActivity extends Activity {

    /** Coming back to the app is a fresh chance to notice a release that went up meanwhile. */
    @Override
    protected void onResume() {
        super.onResume();
        if (mainPage != null) mainPage.checkUpdateNow();
    }

    public static MainActivity I;

    public Prefs prefs;
    public Palette P;
    public boolean h24, keep;
    public String from = "", to = "";
    public String sortMode = "dep", filter = "all", selDate = null;

    public MainPage mainPage;
    public FarePage farePage;
    public AllPage allPage;

    private FrameLayout content;
    private LinearLayout navBar;
    private NavHider navHider;
    private int page = 0;
    private final android.os.Handler ticker = new android.os.Handler(android.os.Looper.getMainLooper());
    private final Runnable tickRun = new Runnable() {
        public void run() {
            if (page == 0 && mainPage != null) mainPage.refresh();
            refreshHeaders();
            ticker.postDelayed(this, 30000);
        }
    };
    private View[] navItems = new View[3];
    private TextView[] navLabels = new TextView[3];

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        I = this;
        Ui.density = getResources().getDisplayMetrics().density;
        prefs = new Prefs(this);
        S.en = "en".equals(prefs.lang());
        h24 = prefs.clock24();
        keep = prefs.keep();
        from = prefs.from();
        to = prefs.to();
        P = palette();
        try {
            Data.load(this);
            buildUi();
        } catch (Throwable t) {
            android.widget.TextView tv = new android.widget.TextView(this);
            tv.setText("تعذر تشغيل التطبيق\n" + t + "\n\nEgypt Trains 12.3 (94)");
            tv.setTextSize(14);
            tv.setPadding(40, 120, 40, 40);
            tv.setTextColor(0xFF0E1416);
            setContentView(tv);
            return;
        }
        Migrate.run(this, prefs, new Migrate.Done() {
            public void finished(boolean changed) { afterMigrate(changed); }
        });
    }

    public Palette palette() {
        String t = prefs.theme();
        boolean dark;
        if ("dark".equals(t)) dark = true;
        else if ("light".equals(t)) dark = false;
        else dark = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        return Palette.of(prefs.accent(), dark);
    }

    private void buildUi() {
        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(P.bg);
        content = new FrameLayout(this);
        content.setLayoutParams(new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));

        mainPage = new MainPage(this);
        farePage = new FarePage(this);
        allPage = new AllPage(this);
        content.addView(mainPage.view);
        content.addView(farePage.view);
        content.addView(allPage.view);

        root.addView(content);
        buildNav();
        FrameLayout.LayoutParams nlp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        nlp.gravity = Gravity.BOTTOM;
        navBar.setLayoutParams(nlp);
        root.addView(navBar);
        setContentView(root);
        applyDirection(root);
        applySystemBars();
        page = 0;
        try { page = Integer.parseInt(prefs.get("page", "0")); } catch (Exception e) { page = 0; }
        showPage(page, false);
        ticker.postDelayed(tickRun, 30000);
        navBar.post(new Runnable() {
            public void run() {
                int h = navBar.getHeight();
                if (h <= 0) h = Ui.dp(68);   // fallback if the bar has not been measured yet
                mainPage.setBottomInset(h);
                farePage.setBottomInset(h);
                allPage.setBottomInset(h);
            }
        });
        navHider = new NavHider(navBar, Ui.density);
        navHider.attach(mainPage.view);
        navHider.attach(farePage.view);
        navHider.attach(allPage.list);
    }

    @Override
    protected void onDestroy() {
        try { ticker.removeCallbacks(tickRun); } catch (Throwable ignored) { }
        super.onDestroy();
    }

    private View buildNav() {
        navBar = Ui.row(this);
        navBar.setBackgroundColor(P.card);
        navBar.setPadding(Ui.dp(6), Ui.dp(6), Ui.dp(6), Ui.dp(6));
        navBar.setElevation(Ui.dp(8));
        String[] labels = {S.t("المواعيد", "Times"), S.t("التذاكر", "Fares"), S.t("كل القطارات", "All trains")};
        int[] icons = {R.drawable.ic_home, R.drawable.ic_ticket, R.drawable.ic_list};
        for (int i = 0; i < 3; i++) {
            final int idx = i;
            LinearLayout item = Ui.col(this);
            item.setGravity(Gravity.CENTER);
            item.setLayoutParams(new LinearLayout.LayoutParams(0, Ui.dp(56), 1f));
            item.setBackground(Ui.round(0x00000000, 14));
            Ui.pad(item, 4, 6, 4, 6);
            android.widget.ImageView ic = Ui.icon(this, icons[i], P.muted, 21);
            TextView lb = Ui.tv(this, labels[i], 11, P.muted, true);
            lb.setGravity(Gravity.CENTER);
            lb.setLayoutParams(Ui.lpm(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 3, 0, 0));
            item.addView(ic);
            item.addView(lb);
            item.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { showPage(idx, true); }
            });
            Ui.press(item);
            navItems[i] = item;
            navLabels[i] = lb;
            navBar.addView(item);
        }
        return navBar;
    }

    private void refreshHeaders() {
        if (mainPage != null && mainPage.header != null) mainPage.header.refresh();
        if (farePage != null && farePage.header != null) farePage.header.refresh();
        if (allPage != null && allPage.header != null) allPage.header.refresh();
    }

    public void showPage(int idx, boolean animate) {
        if (idx < 0 || idx > 2) idx = 0;
        page = idx;
        prefs.set("page", String.valueOf(idx));
        mainPage.view.setVisibility(idx == 0 ? View.VISIBLE : View.GONE);
        farePage.view.setVisibility(idx == 1 ? View.VISIBLE : View.GONE);
        allPage.view.setVisibility(idx == 2 ? View.VISIBLE : View.GONE);
        for (int i = 0; i < 3; i++) {
            boolean on = i == idx;
            navItems[i].setBackground(Ui.round(on ? P.accentSoft : 0x00000000, 14));
            navLabels[i].setTextColor(on ? P.accent : P.muted);
            ((android.widget.ImageView) ((LinearLayout) navItems[i]).getChildAt(0))
                    .setColorFilter(on ? P.accent : P.muted);
        }
        if (navHider != null) navHider.reset();
        refreshHeaders();
        if (idx == 0) mainPage.refresh();
        if (idx == 1) farePage.refresh();
        if (idx == 2) allPage.refresh();
    }

    private void applyDirection(View root) {
        int d = S.en ? View.LAYOUT_DIRECTION_LTR : View.LAYOUT_DIRECTION_RTL;
        root.setLayoutDirection(d);
        getWindow().getDecorView().setLayoutDirection(d);
    }

    private void applySystemBars() {
        if (Build.VERSION.SDK_INT >= 21) {
            getWindow().setStatusBarColor(P.bg);
            getWindow().setNavigationBarColor(P.card);
        }
        if (Build.VERSION.SDK_INT >= 23) {
            int f = getWindow().getDecorView().getSystemUiVisibility();
            if (P.dark) f = f & ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            else f = f | View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            getWindow().getDecorView().setSystemUiVisibility(f);
        }
    }

    private void afterMigrate(boolean changed) {
        if (changed) {
            S.en = "en".equals(prefs.lang());
            h24 = prefs.clock24();
            keep = prefs.keep();
            from = prefs.from();
            to = prefs.to();
            recreate();
        } else {
            mainPage.refresh();
        }
    }

    /* ---------- shared state helpers ---------- */

    public int baseDow() {
        if (selDate != null) {
            int[] ymd = ymd(selDate);
            Calendar c = Calendar.getInstance();
            c.set(ymd[0], ymd[1] - 1, ymd[2], 12, 0, 0);
            return c.get(Calendar.DAY_OF_WEEK) - 1;
        }
        return Calendar.getInstance().get(Calendar.DAY_OF_WEEK) - 1;
    }

    public int baseNow() {
        if (selDate != null) return -1;
        Calendar c = Calendar.getInstance();
        return c.get(Calendar.HOUR_OF_DAY) * 60 + c.get(Calendar.MINUTE);
    }

    public static int[] ymd(String iso) {
        try {
            String[] p = iso.split("-");
            return new int[]{Integer.parseInt(p[0]), Integer.parseInt(p[1]), Integer.parseInt(p[2])};
        } catch (Exception e) {
            Calendar c = Calendar.getInstance();
            return new int[]{c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1, c.get(Calendar.DAY_OF_MONTH)};
        }
    }

    public boolean runsOn(Data.Row r) { return Data.runsOn(r.train.n, r.shift, baseDow()); }

    public List<Data.Row> sorted(List<Data.Row> in) {
        List<Data.Row> a = new ArrayList<Data.Row>(in);
        final int dow = baseDow(), now = baseNow();
        if ("fast".equals(sortMode)) {
            Collections.sort(a, new Comparator<Data.Row>() {
                public int compare(Data.Row x, Data.Row y) { return x.mins - y.mins; }
            });
        } else if ("stops".equals(sortMode)) {
            Collections.sort(a, new Comparator<Data.Row>() {
                public int compare(Data.Row x, Data.Row y) { return x.segStops - y.segStops; }
            });
        } else {
            Collections.sort(a, new Comparator<Data.Row>() {
                public int compare(Data.Row x, Data.Row y) {
                    return Data.nextDepOffset(x, dow, now) - Data.nextDepOffset(y, dow, now);
                }
            });
        }
        return a;
    }

    public Data.Row nextTrain(List<Data.Row> list) {
        Data.Row best = null;
        int bo = Integer.MAX_VALUE;
        int dow = baseDow(), now = baseNow();
        for (Data.Row r : list) {
            int o = Data.nextDepOffset(r, dow, now);
            if (o < bo) { bo = o; best = r; }
        }
        return best != null ? best : (list.isEmpty() ? null : list.get(0));
    }

    public void setRoute(String f, String t) {
        from = f;
        to = t;
        if (keep) { prefs.set("from", from); prefs.set("to", to); }
        mainPage.useStationTab();
    }

    public void swapRoute() {
        String t = from;
        from = to;
        to = t;
        if (keep) { prefs.set("from", from); prefs.set("to", to); }
        mainPage.refresh();
    }

    /* ---------- favourites ---------- */

    public List<String> favs() {
        List<String> out = new ArrayList<String>();
        String raw = prefs.favs();
        if (raw == null || raw.length() == 0) return out;
        for (String s : raw.split("\n")) if (s.length() > 2) out.add(s);
        return out;
    }

    public void favsSave(List<String> list) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < list.size() && i < 8; i++) {
            if (i > 0) sb.append('\n');
            sb.append(list.get(i));
        }
        prefs.set("favs", sb.toString());
    }

    public boolean isFav(String a, String b) { return favs().contains(a + "|" + b); }

    public void toggleFav() {
        if (from.length() == 0 || to.length() == 0) {
            Ui.toast(this, S.t("اختار محطتين الأول", "Pick both stations first"));
            return;
        }
        List<String> list = favs();
        String key = from + "|" + to;
        if (list.contains(key)) {
            list.remove(key);
            Ui.toast(this, S.t("اتشال من المفضلة", "Removed from favourites"));
        } else {
            list.add(0, key);
            Ui.toast(this, S.t("اتحفظ في المفضلة", "Saved to favourites"));
        }
        favsSave(list);
        mainPage.refresh();
    }

    /* ---------- theme / language / accent ---------- */

    public void cycleTheme() {
        String t = prefs.theme();
        String next = "light".equals(t) ? "dark" : ("dark".equals(t) ? "auto" : "light");
        prefs.set("theme", next);
        Ui.toast(this, "dark".equals(next) ? S.t("ليلي", "Night")
                : ("light".equals(next) ? S.t("نهاري", "Day") : S.t("تلقائي حسب النظام", "Auto (system)")));
        recreate();
    }

    public void setTheme(String v) { prefs.set("theme", v); recreate(); }

    public void setAccent(String v) { prefs.set("accent", v); recreate(); }

    public void setLang(String v) {
        prefs.set("lang", v);
        S.en = "en".equals(v);
        recreate();
    }

    public void setClock24(boolean v) {
        prefs.setFlag("clock24", v);
        h24 = v;
        mainPage.refresh();
        farePage.refresh();
        allPage.refresh();
    }

    public void setKeep(boolean v) {
        prefs.setFlag("keep", v);
        keep = v;
        if (!v) {
            prefs.set("from", "");
            prefs.set("to", "");
        } else {
            prefs.set("from", from);
            prefs.set("to", to);
        }
    }

    public void openDatePicker() {
        Calendar c = Calendar.getInstance();
        if (selDate != null) {
            int[] ymd = ymd(selDate);
            c.set(ymd[0], ymd[1] - 1, ymd[2], 12, 0, 0);
        }
        DatePickerDialog d = new DatePickerDialog(this, new DatePickerDialog.OnDateSetListener() {
            public void onDateSet(DatePicker view, int y, int m, int day) {
                selDate = String.format("%04d-%02d-%02d", y, m + 1, day);
                mainPage.refresh();
            }
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH));
        d.getDatePicker().setMinDate(System.currentTimeMillis() - 60 * 60 * 1000L);
        d.getDatePicker().setMaxDate(System.currentTimeMillis() + 90L * 24 * 60 * 60 * 1000);
        d.show();
    }

    public void clearDate() {
        selDate = null;
        mainPage.refresh();
    }

    public void openSettings() {
        new SettingsDialog(this).show();
    }
}
