package com.instinct.trains;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** Re-arms a pending reminder after the phone restarts. */
public class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context ctx, Intent intent) {
        Prefs p = new Prefs(ctx);
        long at = p.alarmAt();
        if (at > System.currentTimeMillis()) {
            android.app.AlarmManager am = (android.app.AlarmManager) ctx.getSystemService(Context.ALARM_SERVICE);
            if (am == null) return;
            Intent i = new Intent(ctx, ReminderReceiver.class);
            android.app.PendingIntent pi = android.app.PendingIntent.getBroadcast(ctx, i.hashCode(), i,
                    android.app.PendingIntent.FLAG_UPDATE_CURRENT | android.app.PendingIntent.FLAG_IMMUTABLE);
            try { am.set(android.app.AlarmManager.RTC_WAKEUP, at, pi); } catch (Throwable ignored) { }
        }
    }
}
