package com.instinct.trains;

import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

/** The stop list for one train. */
public class TrainDialog {

    private final MainActivity a;
    private final Data.Row r;
    private final String fromName, toName;

    public TrainDialog(MainActivity act, Data.Row row) {
        this(act, row, act.from, act.to);
    }

    /** Same sheet, but the fare is priced for these two stations (train-number search). */
    public TrainDialog(MainActivity act, Data.Row row, String fromName, String toName) {
        a = act;
        r = row;
        this.fromName = fromName;
        this.toName = toName;
    }

    public void show() {
        final Palette P = a.P;
        final Dialog d = new Dialog(a);
        d.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout root = Ui.col(a);
        root.setLayoutDirection(S.en ? View.LAYOUT_DIRECTION_LTR : View.LAYOUT_DIRECTION_RTL);
        root.setBackground(Ui.round(P.card, 22));
        Ui.pad(root, 0, 8, 0, 14);

        LinearLayout head = Ui.row(a);
        Ui.pad(head, 14, 4, 14, 8);
        ImageView x = Ui.icon(a, R.drawable.ic_close, P.muted, 16);
        x.setBackground(Ui.round(P.field, 12));
        x.setLayoutParams(Ui.lpm(Ui.dp(36), Ui.dp(36), 10, 0, 10, 0));
        Ui.pad(x, 10, 10, 10, 10);
        x.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { d.dismiss(); }
        });
        boolean seg = r.j > r.i;
        String title = seg
                ? S.t("قطار ", "Train ") + r.train.n + " · " + Data.st(r.train.stops.get(r.i).name) + " → " + Data.st(r.train.stops.get(r.j).name)
                : S.t("قطار ", "Train ") + r.train.n + " · " + Data.mt(r.meta);
        TextView tv = Ui.tv(a, title, 15.5f, P.ink, true);
        tv.setLayoutParams(Ui.lpw(1f, ViewGroup.LayoutParams.WRAP_CONTENT));
        tv.setSingleLine(true);
        tv.setEllipsize(android.text.TextUtils.TruncateAt.END);
        head.addView(tv);
        head.addView(x);
        root.addView(head);

        if (seg) {
            LinearLayout info = Ui.row(a);
            info.setBackground(Ui.round(P.field, 12));
            info.setLayoutParams(Ui.lpm(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 14, 0, 14, 8));
            Ui.pad(info, 12, 10, 12, 10);
            info.addView(Ui.tv(a, (r.j - r.i) + S.t(" محطة · ", " stops · ") + Data.dur(r.mins), 12, P.muted, true));
            View flex = new View(a);
            flex.setLayoutParams(Ui.lpw(1f, 1));
            info.addView(flex);
            double[] fare = Data.fareOf(r, fromName, toName);
            String right = Data.cn(r.meta.cls) + (fare != null && fare[0] >= 0 ? " · " + Data.price(fare[0]) + S.t(" ج.م", " EGP") : "");
            info.addView(Ui.tv(a, right, 12, P.accent, true));
            root.addView(info);
        }

        final int from = seg ? r.i : 0;
        final int to = seg ? r.j : r.train.stops.size() - 1;
        ListView list = new ListView(a);
        list.setDivider(null);
        list.setDividerHeight(0);
        list.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        list.setAdapter(new BaseAdapter() {
            public int getCount() { return to - from + 1; }
            public Object getItem(int i) { return r.train.stops.get(from + i); }
            public long getItemId(int i) { return i; }
            public View getView(int i, View convert, ViewGroup parent) {
                int idx = from + i;
                Data.Stop s = r.train.stops.get(idx);
                boolean on = idx == r.i || idx == r.j;
                LinearLayout row = Ui.row(a);
                Ui.pad(row, 14, 12, 14, 12);
                row.setBackground(Ui.round(on ? P.accentSoft : P.card, 12));
                View dot = new View(a);
                dot.setBackground(Ui.circle(on ? P.accent : P.line));
                dot.setLayoutParams(Ui.lp(Ui.dp(9), Ui.dp(9)));
                row.addView(dot);
                TextView name = Ui.tv(a, Data.st(s.name), 14, on ? P.accent : P.ink, on);
                name.setLayoutParams(Ui.lpm(0, ViewGroup.LayoutParams.WRAP_CONTENT, 10, 0, 0, 0));
                ((LinearLayout.LayoutParams) name.getLayoutParams()).weight = 1;
                row.addView(name);
                String t = s.dep == null ? "—" : s.dep;
                row.addView(Ui.tv(a, t, 13.5f, on ? P.accent : P.muted, on));
                return row;
            }
        });
        root.addView(list);

        d.setContentView(root);
        Window w = d.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            w.setGravity(Gravity.CENTER);
        }
        d.show();
        if (w != null) w.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, Math.min(Ui.dp(620),
                a.getResources().getDisplayMetrics().heightPixels - Ui.dp(70)));
    }
}
