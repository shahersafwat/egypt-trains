package com.instinct.trains;

import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

/** Screen one: route picker, favourite routes, next departure, filters and the train list. */
public class MainPage {

    private final MainActivity a;
    public final ScrollPage view;

    public Header header;
    private TextView titleTv, summaryTv;
    private LinearLayout colRef;
    private TextView fromVal, toVal, tabStation, tabNumber;
    private LinearLayout stationBlock, numberBlock, favChips, hero, heroBody, classChips, listCol;
    private View favRowView;
    private View filterRow;
    private boolean stationMode = true;
    private String noQuery = null;
    private android.widget.EditText noInput;
    private ImageView starBtn;
    private TextView cdTv, sortBtn, countTv, footerTv;
    private LinearLayout updateBar;

    public MainPage(MainActivity act) {
        this.a = act;
        Palette P = a.P;
        view = new ScrollPage(a);
        view.setBackgroundColor(P.bg);
        view.setFillViewport(true);
        view.setClipToPadding(false);

        LinearLayout col = Ui.col(a);
        colRef = col;
        col.setLayoutParams(new ScrollPage.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        view.addView(col);

        header = new Header(a, true);
        col.addView(header.view);
        LinearLayout tb = Ui.col(a);
        Ui.pad(tb, 16, 8, 16, 2);
        titleTv = Ui.tv(a, S.t("مواعيد القطارات اليوم", "Train times today"), 22, P.ink, true);
        titleTv.setLayoutParams(Ui.lpm(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 2, 0, 0));
        tb.addView(titleTv);
        summaryTv = Ui.tv(a, S.t("اختار محطة القيام ومحطة الوصول.", "Pick a departure and an arrival station."), 12.5f, P.muted, false);
        summaryTv.setLayoutParams(Ui.lpm(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 4, 0, 0));
        tb.addView(summaryTv);
        col.addView(tb);
        col.addView(routeCard());
        updateBar = Ui.col(a);
        updateBar.setVisibility(View.GONE);
        col.addView(updateBar);
        checkUpdateNow();
        favRowView = favRow();
        col.addView(favRowView);
        hero = buildHero();
        col.addView(hero);
        filterRow = filters();
        col.addView(filterRow);
        countTv = Ui.tv(a, "", 12, P.muted, false);
        countTv.setLayoutParams(Ui.lpm(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 14, 6, 14, 6));
        col.addView(countTv);
        listCol = Ui.col(a);
        col.addView(listCol);
        footerTv = Ui.tv(a, S.t("المواعيد من تطبيق «سكك حديد مصر». راجعها على ١٦٦١ قبل السفر.",
                "Times from the Egyptian National Railways app. Double-check on 1661 before you travel."), 11, P.muted, false);
        footerTv.setGravity(Gravity.CENTER);
        footerTv.setLayoutParams(Ui.lpm(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 18, 14, 18, 10));
        col.addView(footerTv);
    }


    /** Quietly asks GitHub whether a newer build exists. Offline is a no-op. */
    public void checkUpdateNow() {
        Update.check(a, new Update.Cb() {
            public void onNewer(String version, String apkUrl, String pageUrl) {
                showUpdate(version, apkUrl);
            }
        });
    }

    private void showUpdate(final String version, final String apkUrl) {
        Palette P = a.P;
        if (updateBar.getChildCount() > 0) return;
        LinearLayout box = Ui.row(a);
        box.setBackground(Ui.roundStroke(P.accentSoft, 14, P.accent, 0.8f));
        box.setLayoutParams(Ui.lpm(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 12, 8, 12, 0));
        Ui.pad(box, 12, 9, 8, 9);

        LinearLayout texts = Ui.col(a);
        texts.setLayoutParams(Ui.lpw(1f, ViewGroup.LayoutParams.WRAP_CONTENT));
        TextView t1 = Ui.tv(a, S.t("فيه نسخة جديدة " + version, "Version " + version + " is out"), 13, P.ink, true);
        t1.setSingleLine(true);
        t1.setEllipsize(android.text.TextUtils.TruncateAt.END);
        texts.addView(t1);
        TextView t2 = Ui.tv(a, S.t("اضغط لتحديث التطبيق", "Tap to update the app"), 11.5f, P.muted, false);
        t2.setLayoutParams(Ui.lpm(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 2, 0, 0));
        texts.addView(t2);
        box.addView(texts);

        TextView go = Ui.tv(a, S.t("تحديث", "Update"), 12, P.accent, true);
        go.setGravity(Gravity.CENTER);
        go.setBackground(Ui.round(P.card, 10));
        go.setLayoutParams(Ui.lpm(ViewGroup.LayoutParams.WRAP_CONTENT, Ui.dp(32), 8, 0, 4, 0));
        Ui.pad(go, 12, 0, 12, 0);
        box.addView(go);

        ImageView close = Ui.icon(a, R.drawable.ic_close, P.muted, 16);
        close.setLayoutParams(Ui.lpm(Ui.dp(40), Ui.dp(40), 0, 0, 0, 0));
        Ui.pad(close, 12, 12, 12, 12);
        box.addView(close);

        View.OnClickListener open = new View.OnClickListener() {
            public void onClick(View v) {
                boolean ok = ShareKit.openUrlPkg(a, apkUrl, null);
                if (!ok) Ui.toast(a, S.t("مش قادر أفتح الرابط", "Could not open the link"));
            }
        };
        box.setOnClickListener(open);
        go.setOnClickListener(open);
        close.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                a.prefs.set("upd_skip", version);
                updateBar.removeAllViews();
                updateBar.setVisibility(View.GONE);
            }
        });
        Ui.press(box);
        updateBar.addView(box);
        updateBar.setVisibility(View.VISIBLE);
    }

    /** Space for the bottom bar so the last card can always clear it. */
    public void setBottomInset(int px) {
        if (colRef == null) return;
        colRef.setPadding(colRef.getPaddingLeft(), colRef.getPaddingTop(), colRef.getPaddingRight(),
                px + Ui.dp(12));
    }

    /* ---------------- route card ---------------- */

    private View routeCard() {
        Palette P = a.P;
        LinearLayout card = Ui.col(a);
        card.setBackground(Ui.roundStroke(P.card, 20, P.line, 0.8f));
        card.setElevation(Ui.dp(6));
        card.setLayoutParams(Ui.lpm(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 12, 4, 12, 0));
        Ui.pad(card, 12, 12, 12, 12);

        LinearLayout tabs = Ui.row(a);
        tabs.setBackground(Ui.round(P.field, 14));
        Ui.pad(tabs, 4, 4, 4, 4);
        tabStation = tabButton(S.t("بحث بالمحطة", "By station"), R.drawable.ic_pin);
        tabNumber = tabButton(S.t("رقم القطار", "Train no."), R.drawable.ic_hash);
        tabs.addView(tabStation);
        tabs.addView(tabNumber);
        card.addView(tabs);

        stationBlock = Ui.col(a);
        stationBlock.setLayoutParams(Ui.lpm(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 10, 0, 0));

        FrameLayout holder = new FrameLayout(a);
        LinearLayout fields = Ui.row(a);
        fields.setBackground(Ui.roundStroke(P.field, 16, P.line, 0.8f));
        fields.setLayoutParams(new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout rail = Ui.col(a);
        rail.setGravity(Gravity.CENTER_HORIZONTAL);
        rail.setLayoutParams(Ui.lp(Ui.dp(34), ViewGroup.LayoutParams.MATCH_PARENT));
        Ui.pad(rail, 0, 16, 0, 16);
        View dotO = new View(a);
        dotO.setBackground(Ui.roundStroke(0x00000000, 6, P.accent, 2.6f));
        dotO.setLayoutParams(Ui.lp(Ui.dp(11), Ui.dp(11)));
        rail.addView(dotO);
        View vline = new View(a);
        vline.setBackgroundColor(P.line);
        LinearLayout.LayoutParams vlp = new LinearLayout.LayoutParams(Ui.dp(2), 0);
        vlp.weight = 1;
        vlp.setMargins(0, Ui.dp(4), 0, Ui.dp(4));
        vline.setLayoutParams(vlp);
        rail.addView(vline);
        View dotF = new View(a);
        dotF.setBackground(Ui.round(P.ink, 2));
        dotF.setLayoutParams(Ui.lp(Ui.dp(10), Ui.dp(10)));
        rail.addView(dotF);
        fields.addView(rail);

        LinearLayout fieldsCol = Ui.col(a);
        fieldsCol.setLayoutParams(Ui.lpw(1f, ViewGroup.LayoutParams.WRAP_CONTENT));
        fieldsCol.addView(field(S.t("منين؟", "From?"), true));
        fieldsCol.addView(Ui.divider(a, P.line));
        fieldsCol.addView(field(S.t("رايح فين؟", "To?"), false));
        fields.addView(fieldsCol);
        holder.addView(fields);

        ImageView swap = new ImageView(a);
        swap.setImageResource(R.drawable.ic_swap);
        swap.setColorFilter(P.accentInk);
        swap.setBackground(Ui.circle(P.accent));
        Ui.pad(swap, 10, 10, 10, 10);
        FrameLayout.LayoutParams slp = new FrameLayout.LayoutParams(Ui.dp(38), Ui.dp(38));
        slp.gravity = Gravity.END | Gravity.CENTER_VERTICAL;
        slp.setMarginEnd(Ui.dp(44));
        swap.setLayoutParams(slp);
        swap.setElevation(Ui.dp(3));
        swap.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { a.swapRoute(); }
        });
        Ui.press(swap);
        holder.addView(swap);
        stationBlock.addView(holder);

        TextView go = Ui.tv(a, S.t("اعرض المواعيد", "Show times"), 15.5f, P.accentInk, true);
        go.setBackground(Ui.round(P.accent, 15));
        go.setGravity(Gravity.CENTER);
        go.setLayoutParams(Ui.lpm(ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(48), 0, 10, 0, 0));
        go.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { view.smoothScrollTo(0, Math.max(0, hero.getTop() - Ui.dp(8))); }
        });
        Ui.press(go);
        stationBlock.addView(go);
        card.addView(stationBlock);

        numberBlock = Ui.col(a);
        numberBlock.setVisibility(View.GONE);
        numberBlock.setLayoutParams(Ui.lpm(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 10, 0, 0));
        noInput = new android.widget.EditText(a);
        noInput.setHint(S.t("اكتب رقم القطار، مثال 980", "Train number, e.g. 980"));
        noInput.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        noInput.setTextSize(17);
        noInput.setGravity(Gravity.CENTER);
        noInput.setTextColor(P.ink);
        noInput.setHintTextColor(P.muted);
        noInput.setBackground(Ui.roundStroke(P.field, 15, P.line, 0.8f));
        noInput.setLayoutParams(Ui.lpm(ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(52), 0, 0, 0, 0));
        noInput.setPadding(Ui.dp(14), 0, Ui.dp(14), 0);
        noInput.addTextChangedListener(new android.text.TextWatcher() {
            public void beforeTextChanged(CharSequence cs, int st, int cnt, int aft) { }
            public void onTextChanged(CharSequence cs, int st, int cnt, int aft) { }
            public void afterTextChanged(android.text.Editable e) {
                if (!stationMode && noQuery != null && noQuery.length() > 0
                        && e.toString().replaceAll("[^0-9]", "").length() == 0) {
                    noQuery = null;
                    renderResults();
                }
            }
        });
        numberBlock.addView(noInput);
        TextView goNo = Ui.tv(a, S.t("اعرض القطار", "Show train"), 15.5f, P.accentInk, true);
        goNo.setBackground(Ui.round(P.accent, 15));
        goNo.setGravity(Gravity.CENTER);
        goNo.setLayoutParams(Ui.lpm(ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(48), 0, 10, 0, 0));
        goNo.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { findByNumber(); }
        });
        Ui.press(goNo);
        numberBlock.addView(goNo);
        card.addView(numberBlock);

        tabStation.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { setTab(true); }
        });
        tabNumber.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { setTab(false); }
        });
        setTab(true);
        return card;
    }

    private TextView tabButton(String label, int iconRes) {
        TextView t = Ui.tv(a, label, 13, a.P.muted, true);
        t.setGravity(Gravity.CENTER);
        t.setLayoutParams(Ui.lpw(1f, Ui.dp(38)));
        t.setTag(iconRes);
        t.setCompoundDrawablesWithIntrinsicBounds(0, 0, 0, 0);
        return t;
    }

    private void applyTab(boolean station) {
        Palette P = a.P;
        stationMode = station;
        stationBlock.setVisibility(station ? View.VISIBLE : View.GONE);
        numberBlock.setVisibility(station ? View.GONE : View.VISIBLE);
        tabStation.setBackground(Ui.round(station ? P.card : 0x00000000, 11));
        tabStation.setTextColor(station ? P.ink : P.muted);
        tabNumber.setBackground(Ui.round(station ? 0x00000000 : P.card, 11));
        tabNumber.setTextColor(station ? P.muted : P.ink);
        // the favourites row (star + saved routes) belongs to the station search
        if (favRowView != null) favRowView.setVisibility(station ? View.VISIBLE : View.GONE);
        if (!station) noInput.requestFocus();
    }

    private void setTab(boolean station) {
        applyTab(station);
        renderResults();
    }

    /** The route changed from outside the card (favourite chip, station picker), so go back to station search. */
    public void useStationTab() {
        applyTab(true);
        refresh();
    }

    private View field(String label, final boolean isFrom) {
        Palette P = a.P;
        LinearLayout f = Ui.col(a);
        Ui.pad(f, 10, 9, 10, 9);
        f.addView(Ui.tv(a, label, 11, P.muted, false));
        final TextView val = Ui.tv(a, "", 16, P.ink, true);
        val.setSingleLine(true);
        val.setEllipsize(android.text.TextUtils.TruncateAt.END);
        val.setLayoutParams(Ui.lpm(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 1, 0, 0));
        f.addView(val);
        if (isFrom) fromVal = val; else toVal = val;
        f.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                new StationPicker(a, isFrom ? S.t("محطة القيام", "From station") : S.t("محطة الوصول", "To station"),
                        isFrom ? a.to : a.from, new StationPicker.Pick() {
                    public void onPick(String name) {
                        if (isFrom) {
                            if (name.equals(a.to)) a.to = a.from;
                            a.setRoute(name, a.to);
                        } else {
                            if (name.equals(a.from)) a.from = a.to;
                            a.setRoute(a.from, name);
                        }
                    }
                }).show();
            }
        });
        Ui.press(f);
        return f;
    }

    private void findByNumber() {
        noQuery = noInput.getText().toString().replaceAll("[^0-9]", "");
        android.view.inputmethod.InputMethodManager imm = (android.view.inputmethod.InputMethodManager)
                a.getSystemService(android.content.Context.INPUT_METHOD_SERVICE);
        if (imm != null) imm.hideSoftInputFromWindow(noInput.getWindowToken(), 0);
        renderResults();
    }

    /* ---------------- favourites ---------------- */

    private View favRow() {
        Palette P = a.P;
        LinearLayout row = Ui.row(a);
        row.setLayoutParams(Ui.lpm(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 12, 10, 12, 0));

        HorizontalScrollView hs = new HorizontalScrollView(a);
        hs.setHorizontalScrollBarEnabled(false);
        hs.setLayoutParams(Ui.lpw(1f, ViewGroup.LayoutParams.WRAP_CONTENT));
        favChips = Ui.row(a);
        favChips.setLayoutParams(new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        hs.addView(favChips);
        row.addView(hs);

        starBtn = new ImageView(a);
        starBtn.setImageResource(R.drawable.ic_star);
        starBtn.setColorFilter(P.muted);
        starBtn.setBackground(Ui.roundStroke(P.card, 13, P.line, 1f));
        starBtn.setLayoutParams(Ui.lpm(Ui.dp(42), Ui.dp(42), 8, 0, 0, 0));
        Ui.pad(starBtn, 11, 11, 11, 11);
        starBtn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { a.toggleFav(); }
        });
        Ui.press(starBtn);
        row.addView(starBtn);
        return row;
    }

    private void refreshFavs() {
        Palette P = a.P;
        favChips.removeAllViews();
        List<String> list = a.favs();
        if (list.isEmpty()) {
            TextView empty = Ui.tv(a, S.t("ثبّت الخطوط اللي بتروحها بالنجمة", "Star the routes you use to pin them here"),
                    12, P.muted, false);
            empty.setLayoutParams(Ui.lpm(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, 2, 10, 0, 10));
            favChips.addView(empty);
        }
        for (final String key : list) {
            String[] p = key.split("\\|");
            if (p.length != 2) continue;
            final String f = p[0], t = p[1];
            boolean on = f.equals(a.from) && t.equals(a.to);
            LinearLayout chip = Ui.row(a);
            chip.setBackground(Ui.roundStroke(on ? P.accentSoft : P.card, 13, on ? P.accent : P.line, 1f));
            chip.setLayoutParams(Ui.lpm(ViewGroup.LayoutParams.WRAP_CONTENT, Ui.dp(42), 0, 0, 8, 0));
            Ui.pad(chip, 12, 0, 4, 0);
            ImageView ic = Ui.icon(a, R.drawable.ic_route, on ? P.accent : P.muted, 14);
            chip.addView(ic);
            TextView label = Ui.tv(a, Data.st(f) + (S.en ? " → " : " ← ") + Data.st(t), 12.5f, on ? P.accent : P.ink, true);
            label.setLayoutParams(Ui.lpm(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, 6, 0, 8, 0));
            chip.addView(label);
            ImageView x = Ui.icon(a, R.drawable.ic_close, P.muted, 14);
            x.setLayoutParams(Ui.lpm(Ui.dp(26), Ui.dp(26), 0, 0, 4, 0));
            Ui.pad(x, 6, 6, 6, 6);
            x.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    List<String> l = a.favs();
                    l.remove(f + "|" + t);
                    a.favsSave(l);
                    Ui.toast(a, S.t("اتشال من المفضلة", "Removed from favourites"));
                    refresh();
                }
            });
            chip.addView(x);
            chip.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { a.setRoute(f, t); }
            });
            Ui.press(chip);
            favChips.addView(chip);
        }
        boolean saved = a.from.length() > 0 && a.to.length() > 0 && a.isFav(a.from, a.to);
        starBtn.setImageResource(saved ? R.drawable.ic_starfill : R.drawable.ic_star);
        starBtn.setColorFilter(saved ? P.accent : P.muted);
        starBtn.setBackground(Ui.roundStroke(saved ? P.accentSoft : P.card, 13, saved ? P.accent : P.line, 1f));
    }

    /* ---------------- hero + filters ---------------- */

    private LinearLayout buildHero() {
        Palette P = a.P;
        LinearLayout h = Ui.col(a);
        h.setBackground(Ui.gradient(P.top2, P.top1, 20));
        h.setLayoutParams(Ui.lpm(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 12, 12, 12, 0));
        h.setElevation(Ui.dp(6));
        Ui.pad(h, 14, 14, 14, 14);

        LinearLayout hr = Ui.row(a);
        LinearLayout lbl = Ui.row(a);
        lbl.addView(Ui.icon(a, R.drawable.ic_clock, 0xFFFFFFFF, 14));
        TextView lt = Ui.tv(a, S.t("أقرب موعد", "Next departure"), 12, 0xFFFFFFFF, true);
        lt.setLayoutParams(Ui.lpm(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, 6, 0, 0, 0));
        lbl.addView(lt);
        hr.addView(lbl);
        View flex = new View(a);
        flex.setLayoutParams(Ui.lpw(1f, 1));
        hr.addView(flex);
        cdTv = Ui.tv(a, "—", 12, 0xFFFFFFFF, true);
        cdTv.setBackground(Ui.round(Ui.alpha(0xFFFFFFFF, 0.2f), 10));
        cdTv.setPadding(Ui.dp(10), Ui.dp(5), Ui.dp(10), Ui.dp(5));
        hr.addView(cdTv);
        h.addView(hr);

        heroBody = Ui.col(a);
        heroBody.setBackground(Ui.round(P.card, 16));
        heroBody.setLayoutParams(Ui.lpm(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 10, 0, 0));
        Ui.pad(heroBody, 12, 12, 12, 12);
        h.addView(heroBody);
        return h;
    }

    private View filters() {
        Palette P = a.P;
        LinearLayout f = Ui.col(a);
        f.setLayoutParams(Ui.lpm(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 10, 0, 0));

        LinearLayout r1 = Ui.row(a);
        Ui.pad(r1, 12, 0, 12, 0);
        HorizontalScrollView hs = new HorizontalScrollView(a);
        hs.setHorizontalScrollBarEnabled(false);
        hs.setLayoutParams(Ui.lpw(1f, ViewGroup.LayoutParams.WRAP_CONTENT));
        classChips = Ui.row(a);
        classChips.setLayoutParams(new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        hs.addView(classChips);
        r1.addView(hs);

        sortBtn = Ui.tv(a, "", 12.5f, P.muted, true);
        sortBtn.setBackground(Ui.roundStroke(P.card, 12, P.line, 0.8f));
        sortBtn.setGravity(Gravity.CENTER);
        sortBtn.setLayoutParams(Ui.lpm(ViewGroup.LayoutParams.WRAP_CONTENT, Ui.dp(36), 8, 0, 0, 0));
        sortBtn.setPadding(Ui.dp(12), 0, Ui.dp(12), 0);
        sortBtn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if ("dep".equals(a.sortMode)) a.sortMode = "fast";
                else if ("fast".equals(a.sortMode)) a.sortMode = "stops";
                else a.sortMode = "dep";
                refresh();
            }
        });
        Ui.press(sortBtn);
        r1.addView(sortBtn);
        f.addView(r1);

        return f;
    }

    private TextView chip(String label, boolean on, int dotColor, View.OnClickListener l) {
        Palette P = a.P;
        TextView c = Ui.tv(a, label, 12.5f, on ? P.accentInk : P.muted, true);
        c.setBackground(Ui.roundStroke(on ? P.accent : P.card, 12, on ? P.accent : P.line, 0.8f));
        c.setGravity(Gravity.CENTER);
        c.setLayoutParams(Ui.lpm(ViewGroup.LayoutParams.WRAP_CONTENT, Ui.dp(36), 0, 0, 7, 0));
        c.setPadding(Ui.dp(13), 0, Ui.dp(13), 0);
        c.setOnClickListener(l);
        Ui.press(c);
        return c;
    }

    private void refreshChips(List<Data.Row> all) {
        Palette P = a.P;
        classChips.removeAllViews();
        int[] counts = new int[4];
        for (Data.Row r : all) {
            if ("روسي".equals(r.meta.type)) counts[0]++;
            else if ("روسي مكيف".equals(r.meta.type)) counts[1]++;
            else if ("مكيف اسباني".equals(r.meta.type)) counts[2]++;
            else counts[3]++;
        }
        String[] types = {"روسي", "روسي مكيف", "مكيف اسباني", "VIP"};
        int[] colors = {0xFF4A615B, 0xFF2A6D89, 0xFF0F7A5F, 0xFFB4600F};
        classChips.addView(chip(S.t("الكل", "All") + " " + all.size(), "all".equals(a.filter), P.accent,
                new View.OnClickListener() {
                    public void onClick(View v) { a.filter = "all"; refresh(); }
                }));
        for (int i = 0; i < 4; i++) {
            if (counts[i] == 0) continue;
            final String type = types[i];
            String label = (S.en ? Data.typeEn(type) : type) + " " + counts[i];
            classChips.addView(chip(label, type.equals(a.filter), colors[i], new View.OnClickListener() {
                public void onClick(View v) { a.filter = type; refresh(); }
            }));
        }

        String sortLabel = S.t("القيام", "departure");
        if ("fast".equals(a.sortMode)) sortLabel = S.t("الأسرع", "fastest");
        if ("stops".equals(a.sortMode)) sortLabel = S.t("أقل وقفات", "fewest stops");
        sortBtn.setText(S.t("ترتيب: ", "Sort: ") + sortLabel);
    }

    /* ---------------- refresh ---------------- */

    public void refresh() {
        Palette P = a.P;
        header.refresh();
        fromVal.setText(a.from.length() > 0 ? Data.st(a.from) : S.t("اختار محطة", "Pick a station"));
        fromVal.setTextColor(a.from.length() > 0 ? P.ink : P.muted);
        toVal.setText(a.to.length() > 0 ? Data.st(a.to) : S.t("اختار محطة", "Pick a station"));
        toVal.setTextColor(a.to.length() > 0 ? P.ink : P.muted);
        refreshFavs();
        renderResults();
    }

    /** Whatever sits under the search card always belongs to the mode that card is in. */
    private void renderResults() {
        if (hero == null || listCol == null) return;
        if (stationMode) renderStationResults();
        else renderNumberResults();
    }

    private void renderNumberResults() {
        Palette P = a.P;
        hero.setVisibility(View.GONE);
        if (filterRow != null) filterRow.setVisibility(View.GONE);
        listCol.removeAllViews();
        listCol.setPadding(0, Ui.dp(12), 0, 0); // the result sits right under the card, with one gap
        countTv.setText("");
        countTv.setVisibility(View.GONE);
        String v = noQuery == null ? "" : noQuery;
        if (v.length() == 0) {
            titleTv.setText(S.t("بحث برقم القطار", "Search by train number"));
            summaryTv.setText(S.t("اكتب رقم القطار وبعدها اضغط «اعرض القطار».",
                    "Type a train number, then tap show train."));
            listCol.addView(emptyCard(S.t("اكتب رقم القطار الأول", "Type a train number first")));
            return;
        }
        titleTv.setText(S.t("قطار رقم " + v, "Train " + v));
        Data.Train t = Data.trainByNumber(v);
        if (t == null) {
            summaryTv.setText(S.t("مفيش قطار بالرقم ده", "No train with that number"));
            listCol.addView(emptyCard(S.t("مفيش قطار بالرقم ده", "No train with that number")));
            return;
        }
        Data.Row r = Data.rowForTrain(t);
        String fromName = t.stops.get(0).name;
        String toName = t.stops.get(t.stops.size() - 1).name;
        summaryTv.setText(S.t("من " + Data.st(fromName) + " إلى " + Data.st(toName) + " · "
                + r.segStops + " وقفة", "From " + Data.st(fromName) + " to " + Data.st(toName)
                + " · " + r.segStops + " stops"));
        listCol.addView(Cards.card(a, r, false, fromName, toName));
    }

    private void renderStationResults() {
        Palette P = a.P;
        if (filterRow != null) filterRow.setVisibility(View.VISIBLE);
        countTv.setVisibility(View.VISIBLE);
        listCol.setPadding(0, 0, 0, 0);
        Calendar now = Calendar.getInstance();
        int h = now.get(Calendar.HOUR_OF_DAY), mi = now.get(Calendar.MINUTE);
        Calendar shown = Calendar.getInstance();
        if (a.selDate != null) {
            int[] ymd = MainActivity.ymd(a.selDate);
            shown.set(ymd[0], ymd[1] - 1, ymd[2], 12, 0, 0);
        }


        listCol.removeAllViews();
        if (a.from.length() == 0 || a.to.length() == 0) {
            hero.setVisibility(View.GONE);
            classChips.removeAllViews();
            countTv.setText("");
            titleTv.setText(S.t("مواعيد القطارات اليوم", "Train times today"));
            summaryTv.setText(S.t("اختار محطة القيام ومحطة الوصول.", "Pick a departure and an arrival station."));
            listCol.addView(emptyCard(S.t("اختار محطة القيام والوصول الأول", "Choose your stations first")));
            return;
        }

        List<Data.Row> all = Data.rowsFor(a.from, a.to);
        List<Data.Row> pick = new ArrayList<Data.Row>();
        for (Data.Row r : all) {
            if (!"all".equals(a.filter) && !a.filter.equals(r.meta.type)) continue;
            pick.add(r);
        }
        hero.setVisibility(View.VISIBLE);
        Data.Row next = a.nextTrain(a.sorted(pick));
        heroBody.removeAllViews();
        if (next != null) {
            heroBody.addView(Cards.content(a, next));
            final Data.Row heroRow = next;
            View.OnClickListener openHero = new View.OnClickListener() {
                public void onClick(View v) { new TrainDialog(a, heroRow).show(); }
            };
            heroBody.setOnClickListener(openHero);
            hero.setOnClickListener(openHero);
            Ui.press(heroBody);
            if (a.selDate == null) {
                int off = ((Data.toMin(next.dep) - (h * 60 + mi)) % 1440 + 1440) % 1440;
                cdTv.setText(S.t("بعد ", "in ") + Data.dur(off));
                cdTv.setVisibility(View.VISIBLE);
            } else {
                cdTv.setVisibility(View.GONE);
            }
        } else {
            TextView none = Ui.tv(a, S.t("مفيش قطارات على الخط ده", "No trains on this route"), 13, P.muted, false);
            none.setGravity(Gravity.CENTER);
            Ui.pad(none, 4, 10, 4, 10);
            heroBody.addView(none);
            cdTv.setVisibility(View.GONE);
        }

        titleTv.setText(S.t("قطارات " + Data.st(a.from) + " إلى " + Data.st(a.to) + " " + dayWord(shown),
                "Trains from " + Data.st(a.from) + " to " + Data.st(a.to) + " " + dayWord(shown)));
        if (all.isEmpty()) {
            summaryTv.setText(S.t("مفيش قطارات على الاتجاه ده.", "No trains on this route."));
        } else {
            Data.Row fastest = all.get(0);
            for (Data.Row r : all) if (r.mins < fastest.mins) fastest = r;
            summaryTv.setText(all.size() + S.t(" قطار · أسرعها ", " trains · fastest ") + fastest.train.n
                    + S.t(" في ", " in ") + Data.dur(fastest.mins));
        }

        refreshChips(all);
        int notDaily = 0;
        for (Data.Row r : all) if (Data.runsText(r.train.n, r.shift, a.baseDow()).length() > 0) notDaily++;
        countTv.setText(all.size() + S.t(" قطار يوميا", " trains a day")
                + (notDaily > 0 ? S.t(" · " + notDaily + " مش بيشتغلوا كل يوم", " · " + notDaily + " not daily") : ""));

        List<Data.Row> arr = a.sorted(pick);
        if (arr.isEmpty()) {
            listCol.addView(emptyCard(S.t("مفيش قطارات بالفلاتر ده", "No trains with this filter")));
            return;
        }
        Data.Row nx = a.nextTrain(a.sorted(pick));
        int nowMin = h * 60 + mi;
        for (Data.Row r : arr) {
            listCol.addView(Cards.card(a, r, r == nx));
        }
    }

    private String dayWord(Calendar c) {
        if (a.selDate == null) return S.t("اليوم", "today");
        return S.day(c.get(Calendar.DAY_OF_WEEK) - 1) + " " + c.get(Calendar.DAY_OF_MONTH) + " " + S.month(c.get(Calendar.MONTH));
    }

    private View emptyCard(String text) {
        Palette P = a.P;
        LinearLayout c = Ui.col(a);
        c.setGravity(Gravity.CENTER);
        c.setBackground(Ui.roundStroke(P.card, 18, P.line, 0.8f));
        c.setLayoutParams(Ui.lpm(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 12, 0, 12, 10));
        Ui.pad(c, 20, 26, 20, 26);
        c.addView(Ui.icon(a, R.drawable.ic_search, P.muted, 34));
        TextView t = Ui.tv(a, text, 13, P.muted, false);
        t.setGravity(Gravity.CENTER);
        t.setLayoutParams(Ui.lpm(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 8, 0, 0));
        c.addView(t);
        return c;
    }
}
