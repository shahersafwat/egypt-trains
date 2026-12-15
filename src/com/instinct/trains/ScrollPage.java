package com.instinct.trains;

import android.content.Context;
import android.widget.ScrollView;

/**
 * A ScrollView that reports every scroll through the framework's own hook.
 * View.onScrollChanged is called by the framework on each scroll of this view, which is more
 * reliable than listening on the view tree for a callback I cannot observe on a device.
 */
public class ScrollPage extends ScrollView {

    public interface Listener {
        void onScroll(int y, int contentHeight, int viewHeight);
        void onDrag(int dy);
    }

    private Listener listener;

    public ScrollPage(Context c) { super(c); }

    private float lastY = Float.NaN;

    public void setScrollListener(Listener l) { listener = l; }

    @Override
    public boolean onTouchEvent(android.view.MotionEvent e) {
        if (listener != null) {
            if (e.getActionMasked() == android.view.MotionEvent.ACTION_DOWN) {
                lastY = e.getY();
            } else if (e.getActionMasked() == android.view.MotionEvent.ACTION_MOVE && !Float.isNaN(lastY)) {
                float dy = lastY - e.getY();
                if (Math.abs(dy) >= 1f) {
                    lastY = e.getY();
                    listener.onDrag(Math.round(dy));
                }
            } else if (e.getActionMasked() == android.view.MotionEvent.ACTION_UP
                    || e.getActionMasked() == android.view.MotionEvent.ACTION_CANCEL) {
                lastY = Float.NaN;
            }
        }
        return super.onTouchEvent(e);
    }

    @Override
    protected void onScrollChanged(int l, int t, int oldl, int oldt) {
        super.onScrollChanged(l, t, oldl, oldt);
        if (listener != null) {
            int content = getChildCount() > 0 ? getChildAt(0).getHeight() : 0;
            listener.onScroll(t, content, getHeight());
        }
    }
}
