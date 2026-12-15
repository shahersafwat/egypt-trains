package com.instinct.trains;

import android.app.AlarmManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.Calendar;

/** One reminder per train, delivered as a real Android notification. */
public class Reminder {

    public static final String CHANNEL = "tt_reminders";

    public static String key(MainActivity a, Data.Row r) {
        return r.train.n + "|" + a.from + "|" + a.to + "|" + r.dep;
    }

    public static boolean isOn(MainActivity a, Data.Row r) {
        String k = a.prefs.alarmKey();
        return k != null && k.length() > 0 && k.equals(key(a, r)) && a.prefs.alarmAt() > System.currentTimeMillis();
    }

    public static LinearLayout bellButton(final MainActivity a, final Data.Row r) {
        Palette P = a.P;
        boolean on = isOn(a, r);
        LinearLayout b = Ui.row(a);
        b.setBackground(Ui.roundStroke(on ? P.accent : P.field, 11, on ? P.accent : 0x00000000, 1f));
        b.setLayoutParams(Ui.lpm(ViewGroup.LayoutParams.WRAP_CONTENT, Ui.dp(34), 0, 0, 0, 0));
        Ui.pad(b, 12, 0, 12, 0);
        ImageView ic = Ui.icon(a, R.drawable.ic_bell, on ? P.accentInk : P.muted, 15);
        b.addView(ic);
        TextView t = Ui.tv(a, S.t("تنبيه", "Alert"), 12, on ? P.accentInk : P.muted, true);
        t.setLayoutParams(Ui.lpm(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, 6, 0, 0, 0));
        b.addView(t);
        b.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { toggle(a, r); }
        });
        Ui.press(b);
        return b;
    }

    public static void toggle(MainActivity a, Data.Row r) {
        if (isOn(a, r)) {
            cancel(a);
            Ui.toast(a, S.t("اتلغى التنبيه", "Reminder cancelled"));
            a.mainPage.refresh();
            return;
        }
        if (Build.VERSION.SDK_INT >= 33) {
            try {
                if (a.checkSelfPermission("android.permission.POST_NOTIFICATIONS")
                        != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                    a.requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 91);
                }
            } catch (Throwable ignored) { }
        }
        long dep = depMillis(r.dep);
        long left = dep - System.currentTimeMillis();
        int mins = left > 25 * 60000L ? 15 : (left > 8 * 60000L ? 5 : 1);
        long at = dep - mins * 60000L;
        if (at < System.currentTimeMillis() + 20000L) at = System.currentTimeMillis() + 20000L;
        String title = S.t("قطار ", "Train ") + r.train.n + " · " + Data.hhmm(r.dep, a.h24);
        // The card's own boarding station, not the route's: train-number results start elsewhere.
        String board = r.train.stops.get(r.i).name;
        String body = S.t("القطار بيقوم من ", "Departs ") + Data.st(board) + S.t(" بعد ", " in ") + mins + S.t(" دقيقة", " min");
        schedule(a, key(a, r), at, title, body);
        a.prefs.setAlarm(key(a, r), at, title, body);
        Ui.toast(a, S.t("تنبيه واحد بس: هفكّرك قبل القيام بـ", "One reminder: I'll alert you ") + mins + S.t(" دقيقة", " min before"));
        a.mainPage.refresh();
    }

    /** Only one reminder exists at a time, so one fixed PendingIntent is enough and cancel always matches. */
    private static PendingIntent pending(MainActivity a) {
        Intent i = new Intent(a, ReminderReceiver.class);
        i.setAction("com.instinct.trains.ALARM");
        return PendingIntent.getBroadcast(a, 42, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    public static void cancel(MainActivity a) {
        AlarmManager am = (AlarmManager) a.getSystemService(Context.ALARM_SERVICE);
        if (am != null) {
            try {
                PendingIntent pi = pending(a);
                am.cancel(pi);
                pi.cancel();
            } catch (Throwable ignored) { }
        }
        a.prefs.clearAlarm();
    }

    public static void schedule(MainActivity a, String key, long at, String title, String body) {
        AlarmManager am = (AlarmManager) a.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;
        PendingIntent pi = pending(a);
        try {
            if (Build.VERSION.SDK_INT >= 23) am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi);
            else am.set(AlarmManager.RTC_WAKEUP, at, pi);
        } catch (Throwable t) {
            try { am.set(AlarmManager.RTC_WAKEUP, at, pi); } catch (Throwable ignored) { }
        }
    }

    static long depMillis(String dep) {
        int m = Data.toMin(dep);
        Calendar c = Calendar.getInstance();
        c.set(Calendar.HOUR_OF_DAY, m / 60);
        c.set(Calendar.MINUTE, m % 60);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        if (c.getTimeInMillis() < System.currentTimeMillis()) c.add(Calendar.DAY_OF_YEAR, 1);
        return c.getTimeInMillis();
    }

    public static void notifyNow(Context ctx, String title, String body, int id) {
        try {
            NotificationManager nm = (NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm == null) return;
            if (Build.VERSION.SDK_INT >= 26) {
                NotificationChannel ch = new NotificationChannel(CHANNEL, "قطارات", NotificationManager.IMPORTANCE_HIGH);
                ch.setDescription("تنبيهات مواعيد القطارات");
                nm.createNotificationChannel(ch);
            }
            Intent open = new Intent(ctx, MainActivity.class);
            open.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
            PendingIntent pi = PendingIntent.getActivity(ctx, 0, open,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            Notification.Builder b;
            if (Build.VERSION.SDK_INT >= 26) b = new Notification.Builder(ctx, CHANNEL);
            else b = new Notification.Builder(ctx);
            b.setContentTitle(title).setContentText(body).setSmallIcon(R.drawable.ic_train)
                    .setAutoCancel(true).setContentIntent(pi).setDefaults(Notification.DEFAULT_ALL);
            nm.notify(id, b.build());
        } catch (Throwable ignored) { }
    }
}
