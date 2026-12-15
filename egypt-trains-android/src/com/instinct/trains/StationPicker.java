package com.instinct.trains;

import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

/** Native station search: a text field plus a real filtered list. */
public class StationPicker {

    public interface Pick { void onPick(String name); }

    private final MainActivity a;
    private final String title, other;
    private final Pick cb;

    public StationPicker(MainActivity act, String title, String other, Pick cb) {
        this.a = act;
        this.title = title;
        this.other = other;
        this.cb = cb;
    }

    public void show() {
        final Palette P = a.P;
        final Dialog d = new Dialog(a);
        d.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout root = Ui.col(a);
        root.setLayoutDirection(S.en ? View.LAYOUT_DIRECTION_LTR : View.LAYOUT_DIRECTION_RTL);
        root.setBackground(Ui.round(P.card, 20));
        Ui.pad(root, 0, 8, 0, 12);

        LinearLayout head = Ui.row(a);
        Ui.pad(head, 14, 6, 14, 8);
        ImageView back = Ui.icon(a, R.drawable.ic_close, P.muted, 16);
        back.setBackground(Ui.round(P.field, 12));
        back.setLayoutParams(Ui.lpm(Ui.dp(36), Ui.dp(36), 10, 0, 10, 0));
        Ui.pad(back, 10, 10, 10, 10);
        back.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { d.dismiss(); }
        });
        TextView headTitle = Ui.tv(a, title, 16, P.ink, true);
        headTitle.setLayoutParams(Ui.lpw(1f, ViewGroup.LayoutParams.WRAP_CONTENT));
        headTitle.setSingleLine(true);
        headTitle.setEllipsize(android.text.TextUtils.TruncateAt.END);
        head.addView(headTitle);
        head.addView(back);
        root.addView(head);

        final EditText search = new EditText(a);
        search.setHint(S.t("دوّر على محطة", "Search a station"));
        search.setSingleLine(true);
        search.setTextSize(15);
        search.setTextColor(P.ink);
        search.setHintTextColor(P.muted);
        search.setBackground(Ui.roundStroke(P.field, 14, P.line, 0.8f));
        search.setLayoutParams(Ui.lpm(ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(48), 14, 0, 14, 10));
        search.setPadding(Ui.dp(16), 0, Ui.dp(16), 0);
        root.addView(search);

        final ListView list = new ListView(a);
        list.setDivider(null);
        list.setDividerHeight(0);
        list.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        list.setPadding(Ui.dp(10), 0, Ui.dp(10), 0);
        list.setClipToPadding(false);
        root.addView(list);

        final List<String> shown = new ArrayList<String>();
        final ArrayAdapter<String> ad = new ArrayAdapter<String>(a, android.R.layout.simple_list_item_1, shown) {
            public View getView(int pos, View convert, ViewGroup parent) {
                LinearLayout row = Ui.col(a);
                Ui.pad(row, 14, 13, 14, 13);
                row.setBackground(Ui.round(P.card, 12));
                row.addView(Ui.tv(a, Data.st(getItem(pos)), 15, P.ink, false));
                return row;
            }
        };
        list.setAdapter(ad);
        final Runnable filter = new Runnable() {
            public void run() {
                String q = search.getText().toString().trim().toLowerCase();
                shown.clear();
                for (String n : Data.names) {
                    if (other != null && n.equals(other)) continue;
                    if (q.length() == 0 || Data.st(n).toLowerCase().contains(q) || n.contains(q)) {
                        shown.add(n);
                        if (shown.size() >= 200) break;
                    }
                }
                ad.notifyDataSetChanged();
            }
        };
        filter.run();
        search.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int i, int i1, int i2) { }
            public void onTextChanged(CharSequence s, int i, int i1, int i2) { }
            public void afterTextChanged(Editable s) { filter.run(); }
        });
        list.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            public void onItemClick(AdapterView<?> p, View v, int pos, long id) {
                String name = shown.get(pos);
                d.dismiss();
                cb.onPick(name);
            }
        });

        d.setContentView(root);
        Window w = d.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            w.setGravity(Gravity.CENTER);
        }
        d.show();
        if (w != null) w.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, Math.min(Ui.dp(560),
                a.getResources().getDisplayMetrics().heightPixels - Ui.dp(80)));
        search.requestFocus();
    }
}
