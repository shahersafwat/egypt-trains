import com.instinct.trains.NavLogic;

public class NavTest {
    static int fails = 0;

    static void check(String name, boolean ok) {
        System.out.println((ok ? "PASS  " : "FAIL  ") + name);
        if (!ok) fails++;
    }

    /** Simulates a scroll sequence and returns the actions seen. */
    static String run(NavLogic l, int[] ys, boolean canScroll, int contentH, int viewH) {
        StringBuilder sb = new StringBuilder();
        for (int y : ys) {
            boolean atTop = y <= 2;
            boolean atBottom = y + viewH >= contentH - 2;
            int a = l.step(y, canScroll, atTop, atBottom);
            if (a == NavLogic.HIDE) sb.append('H');
            else if (a == NavLogic.SHOW) sb.append('S');
            else sb.append('.');
        }
        return sb.toString();
    }

    public static void main(String[] a) {
        int hide = 66, show = 22;   // 24dp / 8dp at density 2.75

        // 1. a list that fits on screen never hides
        NavLogic l = new NavLogic(hide, show);
        int[] ys = {0, 5, 10, 20, 30, 40, 50, 60, 70, 80, 90, 100};
        String r = run(l, ys, false, 700, 800);
        check("short list: never hides -> " + r, r.indexOf('H') < 0);

        // 2. steady scroll down on a long list hides once
        l = new NavLogic(hide, show);
        ys = new int[]{0, 20, 40, 60, 80, 100, 120};
        r = run(l, ys, true, 3000, 800);
        check("scroll down hides exactly once -> " + r, r.replace(".", "").equals("SH"));

        // 3. scrolling up brings it back
        l = new NavLogic(hide, show);
        int[] down = {0, 30, 60, 90, 120};
        StringBuilder seq = new StringBuilder();
        for (int y : down) seq.append(l.step(y, true, y <= 2, y + 800 >= 2998) == NavLogic.HIDE ? 'H' : '.');
        int[] up = {120, 100, 80, 60};
        for (int y : up) seq.append(l.step(y, true, y <= 2, y + 800 >= 2998) == NavLogic.SHOW ? 'S' : '.');
        check("scroll up shows again -> " + seq, seq.toString().replace(".", "").equals("HS"));

        // 4. a slow drag of 5px steps still reaches the threshold
        l = new NavLogic(hide, show);
        StringBuilder slow = new StringBuilder();
        for (int y = 0; y <= 120; y += 5) {
            int act = l.step(y, true, y <= 2, y + 800 >= 2998);
            if (act == NavLogic.HIDE) slow.append('H');
        }
        check("slow 5px drag still hides -> " + slow, slow.toString().indexOf("H") >= 0);

        // 5. at the bottom it always shows, even moving down
        l = new NavLogic(hide, show);
        StringBuilder bot = new StringBuilder();
        for (int y = 2100; y <= 2200; y += 10) {
            int act = l.step(y, true, false, y + 800 >= 3000 - 2);
            if (act == NavLogic.SHOW) bot.append('S');
        }
        check("bottom always shows -> " + bot, bot.toString().indexOf("S") >= 0);

        // 6. back at the top it shows
        l = new NavLogic(hide, show);
        l.step(300, true, false, false);
        check("top shows", l.step(0, true, true, false) == NavLogic.SHOW);

        // 7. a tiny jitter does not hide it
        l = new NavLogic(hide, show);
        StringBuilder jit = new StringBuilder();
        for (int y = 500; y < 530; y += 3) {
            int act = l.step(y, true, false, false);
            if (act == NavLogic.HIDE) jit.append('H');
        }
        check("30px of movement is below the 66px hide threshold -> " + jit, jit.length() == 0);

        // 8. raw drag deltas drive the same accumulator
        l = new NavLogic(hide, show);
        StringBuilder drag = new StringBuilder();
        for (int i = 0; i < 6; i++) {
            int act = l.stepByDelta(15);
            if (act == NavLogic.HIDE) drag.append('H');
        }
        check("drag deltas hide -> " + drag, drag.toString().equals("H"));

        l = new NavLogic(hide, show);
        for (int i = 0; i < 5; i++) l.stepByDelta(20);
        StringBuilder dragUp = new StringBuilder();
        for (int i = 0; i < 3; i++) {
            int act = l.stepByDelta(-12);
            if (act == NavLogic.SHOW) dragUp.append('S');
        }
        check("drag up shows -> " + dragUp, dragUp.toString().equals("S"));

        System.out.println(fails == 0 ? "ALL LOGIC CHECKS PASS" : fails + " CHECK(S) FAILED");
    }
}
