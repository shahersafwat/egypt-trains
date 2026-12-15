package com.instinct.trains;

import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Screen two: the fare calculator, same numbers as the app always had. */
public class FarePage {

    private final MainActivity a;
    public final ScrollPage view;
    private final List<String> fareStations = new ArrayList<String>();
    private TextView fromVal, toVal;
    private LinearLayout out, colRef;
    public Header header;
    private String fFrom = "", fTo = "";

    public FarePage(MainActivity act) {
        a = act;
        Palette P = a.P;
        view = new ScrollPage(a);
        view.setBackgroundColor(P.bg);
        view.setFillViewport(true);
        view.setVisibility(View.GONE);

        LinearLayout col = Ui.col(a);
        colRef = col;
        col.setLayoutParams(new ScrollPage.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        view.addView(col);

        header = new Header(a, false);
        col.addView(header.view);
        LinearLayout head = Ui.col(a);
        Ui.pad(head, 16, 8, 16, 6);
        head.addView(Ui.tv(a, S.t("حاسبة التذاكر", "Fare calculator"), 19, P.ink, true));
        head.addView(Ui.tv(a, S.t("سعر كل درجة على الخط اللي تختاره", "Every class's fare on the route you pick"), 12, P.muted, false));
        col.addView(head);

        LinearLayout box = Ui.col(a);
        box.setBackground(Ui.roundStroke(P.card, 16, P.line, 0.8f));
        box.setLayoutParams(Ui.lpm(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 12, 6, 12, 0));
        fromVal = fareField(box, S.t("محطة القيام", "From station"), true);
        box.addView(Ui.divider(a, P.line));
        toVal = fareField(box, S.t("محطة الوصول", "To station"), false);
        col.addView(box);

        out = Ui.col(a);
        out.setLayoutParams(Ui.lpm(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 12, 6, 12, 0));
        col.addView(out);

        buildFareStations();
    }

    public void setBottomInset(int px) {
        if (colRef == null) return;
        colRef.setPadding(colRef.getPaddingLeft(), colRef.getPaddingTop(), colRef.getPaddingRight(),
                px + Ui.dp(12));
    }

    private void buildFareStations() {
        java.util.LinkedHashMap<String, Boolean> set = new java.util.LinkedHashMap<String, Boolean>();
        for (String key : Data.fares.keySet()) {
            String[] p = key.split("\\|");
            for (String n : p) set.put(n, Boolean.TRUE);
        }
        fareStations.addAll(set.keySet());
        Collections.sort(fareStations, java.text.Collator.getInstance(new java.util.Locale("ar")));
    }

    private TextView fareField(LinearLayout parent, String label, final boolean isFrom) {
        Palette P = a.P;
        LinearLayout f = Ui.col(a);
        Ui.pad(f, 14, 11, 14, 11);
        f.addView(Ui.tv(a, label, 11, P.muted, false));
        final TextView val = Ui.tv(a, "", 15, P.ink, true);
        val.setLayoutParams(Ui.lpm(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 1, 0, 0));
        f.addView(val);
        f.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                new StationPicker(a, isFrom ? S.t("محطة القيام", "From station") : S.t("محطة الوصول", "To station"),
                        isFrom ? fTo : fFrom, new StationPicker.Pick() {
                    public void onPick(String name) {
                        if (isFrom) fFrom = name; else fTo = name;
                        refresh();
                    }
                }).show();
            }
        });
        Ui.press(f);
        parent.addView(f);
        return val;
    }

    public void refresh() {
        Palette P = a.P;
        if (fFrom.length() == 0 && a.from.length() > 0 && fareStations.contains(a.from)) fFrom = a.from;
        if (fTo.length() == 0 && a.to.length() > 0 && fareStations.contains(a.to)) fTo = a.to;
        fromVal.setText(fFrom.length() > 0 ? Data.st(fFrom) : S.t("اختار محطة", "Pick a station"));
        fromVal.setTextColor(fFrom.length() > 0 ? P.ink : P.muted);
        toVal.setText(fTo.length() > 0 ? Data.st(fTo) : S.t("اختار محطة", "Pick a station"));
        toVal.setTextColor(fTo.length() > 0 ? P.ink : P.muted);

        out.removeAllViews();
        if (fFrom.length() == 0 || fTo.length() == 0) {
            out.addView(note(S.t("اختار المحطتين وأنا أقولك سعر كل درجة.", "Pick both stations and I'll show each class's fare.")));
            return;
        }
        if (fFrom.equals(fTo)) {
            out.addView(note(S.t("اختار محطتين مختلفتين.", "Pick two different stations.")));
            return;
        }
        Data.Fare f = Data.farePair(fFrom, fTo);
        if (f == null) {
            out.addView(note(S.t("مش عندي سعر محفوظ للخط ده. الأفضل تتأكد على ١٦٦١.",
                    "No saved fare for this route. Best to check on 1661.")));
            return;
        }
        String[] classes = {"أولى مكيفة", "ثانية مكيفة", "ثالثة مكيفة", "ثالثة تهوية"};
        int trains = Data.rowsFor(fFrom, fTo).size();
        LinearLayout head = Ui.row(a);
        Ui.pad(head, 4, 8, 4, 6);
        head.addView(Ui.tv(a, Data.st(fFrom) + " → " + Data.st(fTo), 14, P.ink, true));
        View flex = new View(a);
        flex.setLayoutParams(Ui.lpw(1f, 1));
        head.addView(flex);
        if (trains > 0) head.addView(Ui.tv(a, trains + S.t(" قطار", " trains"), 12, P.muted, false));
        out.addView(head);

        boolean anyRange = false;
        for (String cls : classes) {
            Double base = f.base.get(cls);
            Double lo = null, hi = null;
            for (java.util.Map<String, Double> m : f.ov.values()) {
                Double v = m.get(cls);
                if (v == null) continue;
                if (lo == null || v < lo) lo = v;
                if (hi == null || v > hi) hi = v;
            }
            if (base == null && lo == null) continue;
            double l = lo != null ? lo : base;
            double hgh = hi != null ? hi : base;
            if (l != hgh) anyRange = true;
            LinearLayout row = Ui.row(a);
            Ui.pad(row, 4, 12, 4, 12);
            row.addView(Ui.icon(a, R.drawable.ic_seat, P.muted, 16));
            TextView name = Ui.tv(a, Data.cn(cls), 14, P.ink, false);
            name.setLayoutParams(Ui.lpm(0, ViewGroup.LayoutParams.WRAP_CONTENT, 9, 0, 0, 0));
            ((LinearLayout.LayoutParams) name.getLayoutParams()).weight = 1;
            row.addView(name);
            String val = (l == hgh) ? Data.price(l) + S.t(" ج.م", " EGP")
                    : S.t("من ", "from ") + Data.price(l) + S.t(" لـ ", "–") + Data.price(hgh) + S.t(" ج.م", " EGP");
            row.addView(Ui.tv(a, val, 15, P.accent, true));
            out.addView(row);
            out.addView(Ui.divider(a, P.line));
        }
        out.addView(note((anyRange ? S.t("السعر بيختلف حسب القطار. ", "The price depends on the train. ") : "")
                + S.t("الأسعار من تطبيق سكك حديد مصر، راجعها على ١٦٦١.", "Fares from the ENR app, double-check on 1661.")));

        TextView go = Ui.tv(a, S.t("اعرض مواعيد الخط ده", "Show trains on this route"), 15, P.accentInk, true);
        go.setBackground(Ui.round(P.accent, 15));
        go.setGravity(Gravity.CENTER);
        go.setLayoutParams(Ui.lpm(ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(48), 0, 12, 0, 12));
        go.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                a.setRoute(fFrom, fTo);
                a.showPage(0, true);
            }
        });
        Ui.press(go);
        out.addView(go);
    }

    private View note(String text) {
        TextView t = Ui.tv(a, text, 11.5f, a.P.muted, false);
        t.setLayoutParams(Ui.lpm(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 4, 8, 4, 8));
        return t;
    }
}
