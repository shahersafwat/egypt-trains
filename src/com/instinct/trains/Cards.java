package com.instinct.trains;

import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Builds one train card, used both in the list and inside the "next departure" hero. */
public class Cards {

    public static LinearLayout content(final MainActivity a, final Data.Row r) {
        return content(a, r, a.from, a.to);
    }

    /** Same card, but with the two stations named explicitly (used by the train-number search). */
    public static LinearLayout content(final MainActivity a, final Data.Row r, String fromName, String toName) {
        Palette P = a.P;
        boolean off = !a.runsOn(r);
        LinearLayout c = Ui.col(a);

        LinearLayout top = Ui.row(a);
        LinearLayout iconBox = new LinearLayout(a);
        iconBox.setGravity(Gravity.CENTER);
        iconBox.setBackground(Ui.round(iconBg(P, r.meta), 13));
        iconBox.setLayoutParams(Ui.lp(Ui.dp(38), Ui.dp(38)));
        iconBox.addView(Ui.icon(a, iconRes(r.meta), iconInk(P, r.meta), 20));
        top.addView(iconBox);

        LinearLayout nameCol = Ui.col(a);
        nameCol.setLayoutParams(Ui.lpm(0, ViewGroup.LayoutParams.WRAP_CONTENT, 10, 0, 6, 0));
        ((LinearLayout.LayoutParams) nameCol.getLayoutParams()).weight = 1;
        TextView num = Ui.tv(a, S.t("قطار ", "Train ") + r.train.n, 15, P.ink, true);
        TextView typ = Ui.tv(a, Data.mt(r.meta), 12, P.muted, false);
        typ.setLayoutParams(Ui.lpm(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 2, 0, 0));
        nameCol.addView(num);
        nameCol.addView(typ);
        top.addView(nameCol);

        LinearLayout pill = Ui.row(a);
        pill.setBackground(Ui.round(P.field, 10));
        Ui.pad(pill, 9, 5, 9, 5);
        pill.addView(Ui.icon(a, R.drawable.ic_stops, P.muted, 12));
        TextView pillTv = Ui.tv(a, S.t("الوقفات: ", "Stops: ") + r.segStops, 11.5f, P.muted, true);
        pillTv.setLayoutParams(Ui.lpm(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, 4, 0, 0, 0));
        pill.addView(pillTv);
        top.addView(pill);
        c.addView(top);

        String runs = Data.runsText(r.train.n, r.shift, a.baseDow());
        if (runs.length() > 0) {
            LinearLayout line = Ui.row(a);
            line.setLayoutParams(Ui.lpm(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 9, 0, 0));
            View dot = new View(a);
            dot.setBackground(Ui.circle(off ? 0xFFC98A2E : 0xFF12A37C));
            dot.setLayoutParams(Ui.lp(Ui.dp(7), Ui.dp(7)));
            line.addView(dot);
            String head;
            if (off) {
                head = a.selDate != null
                        ? S.t("لا يعمل " + S.dayShort(a.baseDow()), "Not running " + S.dayShort(a.baseDow()))
                        : S.t("لا يعمل اليوم", "Not today");
            } else {
                head = S.t("يعمل اليوم", "Runs today");
            }
            TextView tv = Ui.tv(a, head + " · " + runs, 11.5f, off ? 0xFFB4600F : P.muted, false);
            tv.setLayoutParams(Ui.lpm(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, 6, 0, 0, 0));
            line.addView(tv);
            c.addView(line);
        }

        String note = r.train.n == 164 ? S.t("اكسبريس مراكز حتى القاهرة · اكسبريس محافظات حتى أسيوط",
                "Express to Cairo · provincial express to Assiut")
                : (r.train.n == 1014 ? S.t("اكسبريس مراكز", "Express") : "");
        if (note.length() > 0) {
            TextView nt = Ui.tv(a, note, 11.5f, 0xFFB4600F, false);
            nt.setLayoutParams(Ui.lpm(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 7, 0, 0));
            c.addView(nt);
        }

        LinearLayout times = Ui.row(a);
        times.setLayoutParams(Ui.lpm(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 11, 0, 0));

        LinearLayout depCol = Ui.col(a);
        depCol.addView(Ui.tv(a, S.t("القيام", "Departs"), 10.5f, P.muted, false));
        depCol.addView(Ui.tv(a, Data.hhmm(r.dep, a.h24), 21, P.ink, true));
        TextView fromTv = Ui.tv(a, Data.st(fromName), 11.5f, P.muted, false);
        fromTv.setSingleLine(true);
        fromTv.setEllipsize(android.text.TextUtils.TruncateAt.END);
        fromTv.setMaxWidth(Ui.dp(108));
        depCol.addView(fromTv);
        times.addView(depCol);

        LinearLayout mid = Ui.col(a);
        mid.setGravity(Gravity.CENTER_HORIZONTAL);
        mid.setLayoutParams(Ui.lpw(1f, ViewGroup.LayoutParams.WRAP_CONTENT));
        Ui.pad(mid, 6, 10, 6, 0);
        String durTxt = (Data.isMainPair(fromName, toName) ? "258" + S.t(" كم · ", " km · ") : "") + Data.dur(r.mins);
        TextView durTv = Ui.tv(a, durTxt, 11, P.muted, true);
        mid.addView(durTv);
        LinearLayout rail = Ui.row(a);
        rail.setLayoutParams(Ui.lpm(ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(12), 0, 6, 0, 0));
        View d1 = new View(a);
        d1.setBackground(Ui.roundStroke(P.card, 6, P.accent, 2.4f));
        d1.setLayoutParams(Ui.lp(Ui.dp(9), Ui.dp(9)));
        rail.addView(d1);
        Ui.DashLine dl = new Ui.DashLine(a, P.line);
        dl.setLayoutParams(Ui.lpw(1f, Ui.dp(2)));
        rail.addView(dl);
        View d2 = new View(a);
        d2.setBackground(Ui.round(P.muted, 2));
        d2.setLayoutParams(Ui.lp(Ui.dp(9), Ui.dp(9)));
        rail.addView(d2);
        mid.addView(rail);
        times.addView(mid);

        LinearLayout arrCol = Ui.col(a);
        arrCol.setGravity(Gravity.END);
        arrCol.addView(Ui.tv(a, S.t("الوصول", "Arrives"), 10.5f, P.muted, false));
        arrCol.addView(Ui.tv(a, Data.hhmm(r.arr, a.h24), 21, P.ink, true));
        TextView toTv = Ui.tv(a, Data.st(toName), 11.5f, P.muted, false);
        toTv.setSingleLine(true);
        toTv.setEllipsize(android.text.TextUtils.TruncateAt.END);
        toTv.setMaxWidth(Ui.dp(108));
        arrCol.addView(toTv);
        times.addView(arrCol);
        c.addView(times);

        LinearLayout foot = Ui.row(a);
        foot.setLayoutParams(Ui.lpm(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 11, 0, 0));
        double[] fare = Data.fareOf(r, fromName, toName);
        if (fare != null && fare[0] >= 0) {
            foot.addView(priceChip(a, Data.price(fare[0]) + S.t(" ج.م", " EGP") + " · " + Data.cn(r.meta.cls), true));
        } else {
            foot.addView(priceChip(a, Data.cn(r.meta.cls), true));
        }
        if (fare != null && fare[1] >= 0) {
            LinearLayout p2 = priceChip(a, S.t("أولى مكيفة", "1st AC") + " · " + Data.price(fare[1]) + S.t(" ج.م", " EGP"), false);
            p2.setLayoutParams(Ui.lpm(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, 7, 0, 0, 0));
            foot.addView(p2);
        }
        View flex = new View(a);
        flex.setLayoutParams(Ui.lpw(1f, 1));
        foot.addView(flex);
        if (!off) foot.addView(Reminder.bellButton(a, r));
        c.addView(foot);
        return c;
    }

    private static LinearLayout priceChip(MainActivity a, String text, boolean accent) {
        LinearLayout p = Ui.row(a);
        p.setBackground(Ui.round(accent ? a.P.accentSoft : a.P.field, 10));
        Ui.pad(p, 9, 6, 9, 6);
        p.addView(Ui.icon(a, R.drawable.ic_seat, accent ? a.P.accent : a.P.muted, 13));
        TextView t = Ui.tv(a, text, 12, accent ? a.P.accent : a.P.muted, true);
        t.setLayoutParams(Ui.lpm(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, 5, 0, 0, 0));
        p.addView(t);
        return p;
    }

    public static LinearLayout card(final MainActivity a, final Data.Row r, boolean isNext) {
        return card(a, r, isNext, a.from, a.to);
    }

    /** Same card, with the two stations named explicitly (used by the train-number search). */
    public static LinearLayout card(final MainActivity a, final Data.Row r, boolean isNext, String fromName, String toName) {
        Palette P = a.P;
        LinearLayout wrap = Ui.col(a);
        boolean off = !a.runsOn(r);
        int stroke = isNext ? P.accent : P.line;
        wrap.setBackground(Ui.roundStroke(off ? P.bg : P.card, 18, stroke, isNext ? 1.6f : 0.8f));
        Ui.pad(wrap, 14, 13, 14, 13);
        wrap.setLayoutParams(Ui.lpm(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 12, 0, 12, 10));
        wrap.setElevation(off ? 0 : Ui.dp(1));
        wrap.addView(content(a, r, fromName, toName));
        wrap.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { new TrainDialog(a, r, fromName, toName).show(); }
        });
        Ui.press(wrap);
        return wrap;
    }

    static int iconRes(Data.Meta m) {
        if ("VIP".equals(m.type)) return R.drawable.ic_star;
        if ("روسي مكيف".equals(m.type)) return R.drawable.ic_snow;
        return R.drawable.ic_train;
    }

    static int iconBg(Palette P, Data.Meta m) {
        if ("VIP".equals(m.type)) return P.accentSoft;
        if ("روسي مكيف".equals(m.type)) return P.dark ? 0xFF152730 : 0xFFE6F0F6;
        return P.field;
    }

    static int iconInk(Palette P, Data.Meta m) {
        if ("VIP".equals(m.type)) return P.accent;
        if ("روسي مكيف".equals(m.type)) return P.dark ? 0xFF7CB8D4 : 0xFF2A6D89;
        return P.muted;
    }
}
