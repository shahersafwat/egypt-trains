package com.instinct.trains;

/**
 * Pure decision logic for the auto-hiding bottom bar. No Android imports, so it can be
 * exercised on a plain JVM.
 *
 * pos is a monotonically increasing scroll position: scrollY for a ScrollView, or
 * firstVisibleItem * 1000 - firstChildTop for a list.
 */
public class NavLogic {

    public static final int NOTHING = 0;
    public static final int HIDE = 1;
    public static final int SHOW = 2;

    public int lastPos = Integer.MIN_VALUE;
    private int down = 0, up = 0;
    private final int hideAfter, showAfter;

    public NavLogic(int hideAfterPx, int showAfterPx) {
        this.hideAfter = hideAfterPx;
        this.showAfter = showAfterPx;
    }

    public int step(int pos, boolean canScroll, boolean atTop, boolean atBottom) {
        if (!canScroll || atTop || atBottom) {
            lastPos = pos;
            down = 0;
            up = 0;
            return SHOW;
        }
        if (lastPos == Integer.MIN_VALUE) {
            lastPos = pos;
            return NOTHING;
        }
        int delta = pos - lastPos;
        lastPos = pos;
        if (delta > 0) { down += delta; up = 0; }
        else if (delta < 0) { up -= delta; down = 0; }
        if (down > hideAfter) { down = 0; up = 0; return HIDE; }
        if (up > showAfter) { down = 0; up = 0; return SHOW; }
        return NOTHING;
    }

    /** Feed a raw drag delta: positive means the content moved up (scrolling down). */
    public int stepByDelta(int dy) {
        if (dy == 0) return NOTHING;
        if (dy > 0) { down += dy; up = 0; }
        else { up -= dy; down = 0; }
        if (down > hideAfter) { down = 0; up = 0; return HIDE; }
        if (up > showAfter) { down = 0; up = 0; return SHOW; }
        return NOTHING;
    }

    public void reset() {
        lastPos = Integer.MIN_VALUE;
        down = 0;
        up = 0;
    }
}
