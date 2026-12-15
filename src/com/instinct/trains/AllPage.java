package com.instinct.trains;

import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/** Screen three: every train in the app, searchable by number or station. */
public class AllPage {

    private final MainActivity a;
    public final LinearLayout view;
    private EditText search;
    public Header header;
    public ListView list;
    private BaseAdapter adapter;
    private final List<Data.Train> shown = new ArrayList<Data.Train>();
    private final List<Data.Train> allSorted = new ArrayList<Data.Train>();

    public AllPage(MainActivity act) {
        a = act;
        Palette P = a.P;
        view = Ui.col(a);
        view.setBackgroundColor(P.bg);
        view.setVisibility(View.GONE);

        header = new Header(a, false);
        view.addView(header.view);
        LinearLayout head = Ui.col(a);
        Ui.pad(head, 16, 8, 16, 6);
        head.addView(Ui.tv(a, S.t("كل القطارات", "All trains"), 19, P.ink, true));
        head.addView(Ui.tv(a, S.t("كل القطارات اللي في التطبيق", "Every train in the app"), 12, P.muted, false));
        view.addView(head);

        search = new EditText(a);
        search.setHint(S.t("دوّر برقم القطار أو محطة", "Search by train number or station"));
        search.setSingleLine(true);
        search.setTextSize(14.5f);
        search.setTextColor(P.ink);
        search.setHintTextColor(P.muted);
        search.setBackground(Ui.roundStroke(P.field, 14, P.line, 0.8f));
        search.setLayoutParams(Ui.lpm(ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(48), 12, 6, 12, 8));
        search.setPadding(Ui.dp(16), 0, Ui.dp(16), 0);
        view.addView(search);

        ListView list = new ListView(a);
        this.list = list;
        list.setDivider(null);
        list.setDividerHeight(0);
        list.setPadding(Ui.dp(12), 0, Ui.dp(12), Ui.dp(12));
        list.setClipToPadding(false);
        list.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        view.addView(list);

        allSorted.addAll(Data.trains);
        Collections.sort(allSorted, new Comparator<Data.Train>() {
            public int compare(Data.Train x, Data.Train y) { return x.n - y.n; }
        });

        adapter = new BaseAdapter() {
            public int getCount() { return shown.size(); }
            public Object getItem(int i) { return shown.get(i); }
            public long getItemId(int i) { return i; }
            public View getView(int i, View convert, ViewGroup parent) {
                final Data.Train t = shown.get(i);
                Palette P = a.P;
                LinearLayout row = Ui.row(a);
                row.setBackground(Ui.roundStroke(P.card, 15, P.line, 0.8f));
                Ui.pad(row, 14, 13, 14, 13);
                LinearLayout.LayoutParams lp = Ui.lpm(ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, 8);
                row.setLayoutParams(lp);
                LinearLayout col = Ui.col(a);
                col.setLayoutParams(Ui.lpw(1f, ViewGroup.LayoutParams.WRAP_CONTENT));
                col.addView(Ui.tv(a, S.t("قطار ", "Train ") + t.n, 14.5f, P.ink, true));
                String first = t.stops.get(0).name;
                String last = t.stops.get(t.stops.size() - 1).name;
                TextView sub = Ui.tv(a, Data.mt(Data.metaOf(t.cls)) + " · " + Data.st(first) + " → " + Data.st(last), 11.5f, P.muted, false);
                sub.setSingleLine(true);
                sub.setEllipsize(android.text.TextUtils.TruncateAt.END);
                col.addView(sub);
                row.addView(col);
                String dep = t.stops.get(0).dep;
                row.addView(Ui.tv(a, dep == null ? "—" : Data.hhmm(dep, a.h24), 15, P.accent, true));
                row.setOnClickListener(new View.OnClickListener() {
                    public void onClick(View v) { openTrain(t); }
                });
                Ui.press(row);
                return row;
            }
        };
        list.setAdapter(adapter);
        search.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int i, int i1, int i2) { }
            public void onTextChanged(CharSequence s, int i, int i1, int i2) { }
            public void afterTextChanged(Editable s) { filter(); }
        });
    }

    public void setBottomInset(int px) {
        if (list == null) return;
        list.setPadding(Ui.dp(12), 0, Ui.dp(12), px + Ui.dp(12));
        list.setClipToPadding(false);
    }

    private void filter() {
        String q = search.getText().toString().trim().toLowerCase();
        shown.clear();
        for (Data.Train t : allSorted) {
            if (q.length() == 0) { shown.add(t); continue; }
            String first = t.stops.get(0).name;
            String last = t.stops.get(t.stops.size() - 1).name;
            String hay = (t.n + " " + t.cls + " " + first + " " + last + " " + Data.st(first) + " "
                    + Data.st(last) + " " + Data.mt(Data.metaOf(t.cls))).toLowerCase();
            if (hay.contains(q)) shown.add(t);
        }
        adapter.notifyDataSetChanged();
    }

    private void openTrain(Data.Train t) {
        Data.Row r = new Data.Row();
        r.train = t;
        r.meta = Data.metaOf(t.cls);
        r.dep = t.stops.get(0).dep;
        Data.Stop last = t.stops.get(t.stops.size() - 1);
        r.arr = (last.arr == null || last.arr.length() == 0) ? last.dep : last.arr;
        r.i = 0;
        r.j = 0;
        r.mins = ((Data.toMin(r.arr) - Data.toMin(r.dep)) % 1440 + 1440) % 1440;
        new TrainDialog(a, r).show();
    }

    public void refresh() {
        if (adapter != null) filter();
    }
}
