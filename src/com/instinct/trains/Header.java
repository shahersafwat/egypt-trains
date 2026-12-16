package com.instinct.trains;

import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.Calendar;

/**
 * The brand row shared by all three tabs.
 *
 * One spec for the whole row: the logo, the date chip, the theme button and the settings button are
 * all 42dp tall, all use a 14dp corner radius, all sit on the same card surface with the same hairline
 * stroke, and all are separated by the same 6dp gap on one centred baseline. The date chip is the only
 * control that carries a text label, so it reads as information rather than a third icon button.
 *
 * The two icon buttons live in their own group pinned to the trailing edge, so they sit in exactly the
 * same place on all three tabs whether or not the date chip is present.
 */
public class Header {

    public final LinearLayout view;
    private final MainActivity a;
    private final boolean withDate;
    private TextView meta, dateText;
    private LinearLayout dateChip;
    private ImageView dateClear;

    private static final int H = 42;
    private static final float RAD = 14f;
    private static final int GAP = 6;

    public Header(MainActivity act, boolean withDate) {
        this.a = act;
        this.withDate = withDate;
        Palette P = a.P;

        view = Ui.row(a);
        Ui.pad(view, 16, 14, 16, 4);

        LinearLayout logo = new LinearLayout(a);
        logo.setGravity(Gravity.CENTER);
        logo.setBackground(Ui.gradient(P.top2, P.top1, RAD));
        logo.setLayoutParams(Ui.lp(Ui.dp(H), Ui.dp(H)));
        logo.addView(Ui.icon(a, R.drawable.ic_train, 0xFFFFFFFF, 20));
        view.addView(logo);
        view.addView(Ui.hspacer(a, GAP));

        LinearLayout nameCol = Ui.col(a);
        nameCol.setLayoutParams(Ui.lpw(1f, ViewGroup.LayoutParams.WRAP_CONTENT));
        TextView appName = Ui.tv(a, S.t("قطارات مصر", "Egypt Trains"), 15, P.ink, true);
        appName.setSingleLine(true);
        appName.setEllipsize(TextUtils.TruncateAt.END);
        nameCol.addView(appName);
        meta = Ui.tv(a, "", 11, P.muted, false);
        meta.setSingleLine(true);
        meta.setEllipsize(TextUtils.TruncateAt.END);
        meta.setLayoutParams(Ui.lpm(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 2, 0, 0));
        nameCol.addView(meta);
        view.addView(nameCol);
        view.addView(Ui.hspacer(a, GAP));

        if (withDate) {
            dateChip = Ui.row(a);
            dateChip.setBackground(Ui.roundStroke(P.card, RAD, P.line, 0.8f));
            dateChip.setLayoutParams(Ui.lpm(ViewGroup.LayoutParams.WRAP_CONTENT, Ui.dp(H), 0, 0, 0, 0));
            Ui.pad(dateChip, 12, 0, 12, 0);
            dateText = Ui.tv(a, "", 12.5f, P.muted, true);
            dateText.setSingleLine(true);
            dateText.setEllipsize(TextUtils.TruncateAt.END);
            dateChip.addView(dateText);
            dateClear = Ui.icon(a, R.drawable.ic_close, P.muted, 14);
            LinearLayout.LayoutParams clp = Ui.lpm(Ui.dp(26), Ui.dp(26), 0, 0, 0, 0);
            clp.setMarginStart(Ui.dp(2)); // start, not left: the gap must stay between label and icon in RTL
            dateClear.setLayoutParams(clp);
            Ui.pad(dateClear, 6, 6, 6, 6);
            dateClear.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { a.clearDate(); }
            });
            dateChip.addView(dateClear);
            dateChip.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { a.openDatePicker(); }
            });
            Ui.press(dateChip);
            view.addView(dateChip);
            view.addView(Ui.hspacer(a, GAP));
        }

        LinearLayout tools = Ui.row(a);
        tools.setLayoutParams(Ui.lpm(ViewGroup.LayoutParams.WRAP_CONTENT, Ui.dp(H), 0, 0, 0, 0));
        tools.addView(iconButton(R.drawable.ic_sun, new View.OnClickListener() {
            public void onClick(View v) { a.cycleTheme(); }
        }));
        tools.addView(Ui.hspacer(a, GAP));
        tools.addView(iconButton(R.drawable.ic_gear, new View.OnClickListener() {
            public void onClick(View v) { a.openSettings(); }
        }));
        view.addView(tools);

        refresh();
    }

    private ImageView iconButton(int res, View.OnClickListener l) {
        ImageView v = new ImageView(a);
        v.setImageResource(res);
        v.setColorFilter(a.P.ink);
        v.setScaleType(ImageView.ScaleType.FIT_CENTER);
        v.setBackground(Ui.roundStroke(a.P.card, RAD, a.P.line, 0.8f));
        v.setLayoutParams(Ui.lpm(Ui.dp(H), Ui.dp(H), 0, 0, 0, 0));
        Ui.pad(v, 11, 11, 11, 11);
        v.setOnClickListener(l);
        Ui.press(v);
        return v;
    }

    public void refresh() {
        Palette P = a.P;
        Calendar now = Calendar.getInstance();
        int h = now.get(Calendar.HOUR_OF_DAY), mi = now.get(Calendar.MINUTE);
        String clock;
        if (a.h24) clock = Data.two(h) + ":" + Data.two(mi);
        else {
            int h12 = h % 12;
            if (h12 == 0) h12 = 12;
            clock = h12 + ":" + Data.two(mi) + " " + (h < 12 ? S.t("ص", "AM") : S.t("م", "PM"));
        }
        meta.setText(clock + " · " + S.day(now.get(Calendar.DAY_OF_WEEK) - 1));
        if (!withDate || dateChip == null) return;

        Calendar shown = Calendar.getInstance();
        boolean active = a.selDate != null;
        if (active) {
            int[] ymd = MainActivity.ymd(a.selDate);
            shown.set(ymd[0], ymd[1] - 1, ymd[2], 12, 0, 0);
        }
        dateText.setText(shown.get(Calendar.DAY_OF_MONTH) + " " + S.month(shown.get(Calendar.MONTH)));
        dateText.setTextColor(active ? P.accent : P.muted);
        dateChip.setBackground(Ui.roundStroke(active ? P.accentSoft : P.card, RAD,
                active ? P.accent : P.line, active ? 1.2f : 0.8f));
        dateClear.setVisibility(active ? View.VISIBLE : View.GONE);
        dateClear.setColorFilter(active ? P.accent : P.muted);
    }
}
