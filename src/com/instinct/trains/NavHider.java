package com.instinct.trains;

import android.view.View;
import android.widget.AbsListView;
import android.widget.ListView;

/** Slides the bottom bar away while a list is scrolled down and brings it back on any scroll up. */
public class NavHider {

    private final View nav;
    private final NavLogic logic;
    private boolean hidden = false;

    public NavHider(View nav, float density) {
        this.nav = nav;
        this.logic = new NavLogic(Math.round(24 * density), Math.round(8 * density));
    }

    public void attach(ScrollPage sv) {
        sv.setScrollListener(new ScrollPage.Listener() {
            public void onScroll(int y, int contentHeight, int viewHeight) {
                boolean canScroll = contentHeight > viewHeight + 2;
                boolean atTop = y <= 2;
                boolean atBottom = y + viewHeight >= contentHeight - 2;
                apply(logic.step(y, canScroll, atTop, atBottom));
            }

            public void onDrag(int dy) {
                apply(logic.stepByDelta(dy));
            }
        });
    }

    public void attach(final ListView lv) {
        final float[] lastY = {Float.NaN};
        lv.setOnTouchListener(new View.OnTouchListener() {
            public boolean onTouch(View v, android.view.MotionEvent e) {
                if (e.getActionMasked() == android.view.MotionEvent.ACTION_DOWN) {
                    lastY[0] = e.getY();
                } else if (e.getActionMasked() == android.view.MotionEvent.ACTION_MOVE && !Float.isNaN(lastY[0])) {
                    float dy = lastY[0] - e.getY();
                    if (Math.abs(dy) >= 1f) {
                        lastY[0] = e.getY();
                        apply(logic.stepByDelta(Math.round(dy)));
                    }
                } else if (e.getActionMasked() == android.view.MotionEvent.ACTION_UP
                        || e.getActionMasked() == android.view.MotionEvent.ACTION_CANCEL) {
                    lastY[0] = Float.NaN;
                }
                return false;
            }
        });
        lv.setOnScrollListener(new AbsListView.OnScrollListener() {
            public void onScrollStateChanged(AbsListView view, int state) { }
            public void onScroll(AbsListView view, int first, int visible, int total) {
                if (view.getChildCount() == 0) return;
                int pos = first * 1000 - view.getChildAt(0).getTop();
                boolean canScroll = first > 0 || (first + visible) < total;
                boolean atTop = first == 0 && view.getChildAt(0).getTop() >= -2;
                boolean atBottom = (first + visible) >= total
                        && view.getChildAt(view.getChildCount() - 1).getBottom() <= view.getHeight() + 2;
                apply(logic.step(pos, canScroll, atTop, atBottom));
            }
        });
    }

    private void apply(int action) {
        if (action == NavLogic.HIDE) hide();
        else if (action == NavLogic.SHOW) show();
    }

    public void show() {
        if (!hidden) return;
        hidden = false;
        nav.animate().translationY(0f).setDuration(180)
                .setInterpolator(new android.view.animation.DecelerateInterpolator()).start();
    }

    private void hide() {
        if (hidden || nav.getHeight() == 0) return;
        hidden = true;
        nav.animate().translationY(nav.getHeight()).setDuration(180)
                .setInterpolator(new android.view.animation.DecelerateInterpolator()).start();
    }

    public void reset() {
        logic.reset();
        show();
    }
}
