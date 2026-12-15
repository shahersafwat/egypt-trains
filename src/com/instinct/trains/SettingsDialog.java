package com.instinct.trains;

import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/** Settings: theme, clock, accent, language, favourites behaviour, contact number, share. */
public class SettingsDialog {

    private final MainActivity a;

    public SettingsDialog(MainActivity act) { a = act; }

    public void show() {
        final Palette P = a.P;
        final Dialog d = new Dialog(a);
        d.requestWindowFeature(Window.FEATURE_NO_TITLE);
        ScrollView sc = new ScrollView(a);
        sc.setBackground(Ui.round(P.card, 22));
        LinearLayout root = Ui.col(a);
        root.setLayoutDirection(S.en ? View.LAYOUT_DIRECTION_LTR : View.LAYOUT_DIRECTION_RTL);
        root.setLayoutParams(new ScrollView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        Ui.pad(root, 0, 10, 0, 18);
        sc.addView(root);

        LinearLayout head = Ui.row(a);
        Ui.pad(head, 16, 6, 16, 10);
        ImageView x = Ui.icon(a, R.drawable.ic_close, P.muted, 16);
        x.setBackground(Ui.round(P.field, 12));
        x.setLayoutParams(Ui.lpm(Ui.dp(36), Ui.dp(36), 10, 0, 10, 0));
        Ui.pad(x, 10, 10, 10, 10);
        x.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { d.dismiss(); }
        });
        TextView setTitle = Ui.tv(a, S.t("الإعدادات", "Settings"), 16, P.ink, true);
        setTitle.setLayoutParams(Ui.lpw(1f, ViewGroup.LayoutParams.WRAP_CONTENT));
        setTitle.setSingleLine(true);
        setTitle.setEllipsize(android.text.TextUtils.TruncateAt.END);
        head.addView(setTitle);
        head.addView(x);
        root.addView(head);

        root.addView(label(S.t("المظهر", "Appearance")));
        LinearLayout themeSeg = seg(new String[]{S.t("تلقائي", "Auto"), S.t("نهاري", "Day"), S.t("ليلي", "Night")},
                a.prefs.theme().equals("auto") ? 0 : (a.prefs.theme().equals("light") ? 1 : 2));
        for (int i = 0; i < themeSeg.getChildCount(); i++) {
            final int idx = i;
            themeSeg.getChildAt(i).setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    d.dismiss();
                    a.setTheme(idx == 0 ? "auto" : (idx == 1 ? "light" : "dark"));
                }
            });
        }
        root.addView(themeSeg);

        root.addView(label(S.t("نوع الساعة", "Clock")));
        LinearLayout clockSeg = seg(new String[]{S.t("٢٤ ساعة", "24-hour"), S.t("١٢ ساعة", "12-hour")},
                a.h24 ? 0 : 1);
        for (int i = 0; i < clockSeg.getChildCount(); i++) {
            final int idx = i;
            clockSeg.getChildAt(i).setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { a.setClock24(idx == 0); d.dismiss(); }
            });
        }
        root.addView(clockSeg);

        root.addView(label(S.t("لون التطبيق", "App colour")));
        // All seven swatches share one row of equal cells sized to the screen, so nothing is clipped
        // and nothing has to be dragged. The dialog is full width, so the row's 16dp margins are the
        // only inset.
        int nAcc = Palette.ACCENTS.length;
        int gapPx = Ui.dp(6);
        int availPx = a.getResources().getDisplayMetrics().widthPixels - Ui.dp(32);
        int[] fit = Ui.fitRow(availPx, nAcc, gapPx, Ui.dp(44), Ui.dp(6));
        LinearLayout sws = Ui.row(a);
        sws.setLayoutParams(Ui.lpm(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 16, 0, 16, 6));
        final String curAccent = a.prefs.accent();
        for (int i = 0; i < nAcc; i++) {
            final String name = Palette.ACCENTS[i];
            boolean on = name.equals(curAccent);
            FrameLayout holder = new FrameLayout(a);
            LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(fit[0], fit[1]);
            if (i < nAcc - 1) hlp.setMarginEnd(gapPx);
            holder.setLayoutParams(hlp);
            View dot = new View(a);
            dot.setBackground(Ui.circle(Palette.SWATCH[i]));
            FrameLayout.LayoutParams dlp = new FrameLayout.LayoutParams(fit[2], fit[2]);
            dlp.gravity = Gravity.CENTER;
            dot.setLayoutParams(dlp);
            holder.addView(dot);
            if (on) {
                View ring = new View(a);
                ring.setBackground(Ui.roundStroke(0x00000000, 24, P.ink, 2f));
                FrameLayout.LayoutParams rlp = new FrameLayout.LayoutParams(fit[1], fit[1]);
                rlp.gravity = Gravity.CENTER;
                ring.setLayoutParams(rlp);
                holder.addView(ring);
            }
            holder.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { d.dismiss(); a.setAccent(name); }
            });
            Ui.press(holder);
            sws.addView(holder);
        }
        root.addView(sws);

        root.addView(label(S.t("اللغة", "Language")));
        LinearLayout langSeg = seg(new String[]{S.t("عربي", "Arabic"), "English"}, S.en ? 1 : 0);
        for (int i = 0; i < langSeg.getChildCount(); i++) {
            final int idx = i;
            langSeg.getChildAt(i).setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { d.dismiss(); a.setLang(idx == 0 ? "ar" : "en"); }
            });
        }
        root.addView(langSeg);

        root.addView(label(S.t("احفظ آخر بحث", "Remember last search")));
        LinearLayout keepSeg = seg(new String[]{S.t("نعم", "On"), S.t("لا", "Off")}, a.keep ? 0 : 1);
        for (int i = 0; i < keepSeg.getChildCount(); i++) {
            final int idx = i;
            keepSeg.getChildAt(i).setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { a.setKeep(idx == 0); d.dismiss(); }
            });
        }
        root.addView(keepSeg);

        TextView credit = Ui.tv(a, S.t("تصميم التطبيق: المهندس شاهر صفوت", "Designed by Eng. Shaher Safwat"),
                12.5f, P.muted, false);
        credit.setGravity(Gravity.CENTER);
        credit.setLayoutParams(Ui.lpm(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 16, 16, 16, 8));
        root.addView(credit);

        LinearLayout tiles = Ui.row(a);
        tiles.setLayoutParams(Ui.lpm(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 16, 0, 16, 0));
        tiles.addView(tile(R.drawable.ic_whatsapp, S.t("تواصل", "Contact")));
        // A real spacer between the tiles, not a margin: a margin set with setMargins is physical,
        // so in RTL it landed on the outer edge, the cards touched, and the row sat off-centre.
        View gap = new View(a);
        gap.setLayoutParams(new LinearLayout.LayoutParams(Ui.dp(8), 1));
        tiles.addView(gap);
        tiles.addView(tile(R.drawable.ic_share, S.t("مشاركة التطبيق", "Share app")));
        root.addView(tiles);

        TextView note = Ui.tv(a, S.t("اللي هيستلم ملف التطبيق لازم يسمح للموبايل بتاعه إنه يثبّت تطبيقات من خارج المتجر قبل ما يفتحه.",
                "Whoever receives the app file must allow installs from outside the store before opening it."),
                11.5f, P.muted, false);
        note.setLayoutParams(Ui.lpm(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 16, 10, 16, 4));
        root.addView(note);

        d.setContentView(sc);
        Window w = d.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            w.setGravity(Gravity.CENTER);
        }
        d.show();
        if (w != null) {
            int screenW = a.getResources().getDisplayMetrics().widthPixels;
            int maxH = a.getResources().getDisplayMetrics().heightPixels - Ui.dp(60);
            root.measure(View.MeasureSpec.makeMeasureSpec(screenW, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
            int want = root.getMeasuredHeight();
            if (want <= 0) want = maxH;
            w.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, Math.min(want, maxH));
        }
    }

    private TextView label(String text) {
        TextView t = Ui.tv(a, text, 13, a.P.ink, true);
        t.setLayoutParams(Ui.lpm(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 16, 14, 16, 8));
        return t;
    }

    private LinearLayout seg(String[] labels, int selected) {
        Palette P = a.P;
        LinearLayout row = Ui.row(a);
        row.setBackground(Ui.round(P.field, 14));
        row.setLayoutParams(Ui.lpm(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 16, 0, 16, 0));
        Ui.pad(row, 4, 4, 4, 4);
        for (int i = 0; i < labels.length; i++) {
            boolean on = i == selected;
            TextView b = Ui.tv(a, labels[i], 13, on ? P.accent : P.muted, on);
            b.setGravity(Gravity.CENTER);
            b.setLayoutParams(Ui.lpw(1f, Ui.dp(40)));
            b.setBackground(Ui.round(on ? P.card : 0x00000000, 11));
            Ui.press(b);
            row.addView(b);
        }
        return row;
    }

    private View tile(int icon, String label) {
        Palette P = a.P;
        LinearLayout t = Ui.col(a);
        t.setGravity(Gravity.CENTER);
        t.setBackground(Ui.roundStroke(P.field, 16, P.line, 0.8f));
        t.setLayoutParams(Ui.lpm(0, Ui.dp(94), 0, 0, 0, 0));
        ((LinearLayout.LayoutParams) t.getLayoutParams()).weight = 1;
        LinearLayout gl = Ui.row(a);
        gl.setGravity(Gravity.CENTER);
        gl.setBackground(Ui.round(P.accentSoft, 13));
        gl.setLayoutParams(Ui.lp(Ui.dp(38), Ui.dp(38)));
        gl.addView(Ui.icon(a, icon, P.accent, 21));
        t.addView(gl);
        TextView lb = Ui.tv(a, label, 13, P.ink, true);
        lb.setGravity(Gravity.CENTER);
        lb.setLayoutParams(Ui.lpm(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 8, 0, 0));
        t.addView(lb);
        if (icon == R.drawable.ic_share) {
            t.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    String vn = "13.0";
                    try {
                        String vnReal = a.getPackageManager().getPackageInfo(a.getPackageName(), 0).versionName;
                        if (vnReal != null && vnReal.length() > 0) vn = vnReal;
                    } catch (Throwable ignored) { }
                    String r = ShareKit.shareApk(a, "EgyptTrains-" + vn + ".apk", S.t("مشاركة التطبيق", "Share app"));
                    if (r.startsWith("ok")) Ui.toast(a, S.t("اتفتح شيت المشاركة", "The share sheet opened"));
                    else Ui.toast(a, S.t("مشاركة التطبيق ما فتحتش", "The app share did not open"));
                }
            });
        } else {
            t.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    String num = a.prefs.contact();
                    if (num.length() == 0) return;
                    String url = "https://wa.me/" + num;
                    if (ShareKit.openUrlPkg(a, url, "com.whatsapp")) return;
                    if (ShareKit.openUrlPkg(a, url, "com.whatsapp.w4b")) return;
                    if (ShareKit.openUrlPkg(a, "tel:+" + num, null)) return;
                    Ui.toast(a, S.t("مقدرتش أفتح واتساب ولا الاتصال. الرقم: +" + num,
                            "Could not open WhatsApp or the dialer. Number: +" + num));
                }
            });
        }
        Ui.press(t);
        return t;
    }
}
