package com.instinct.trains;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class ReminderReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context ctx, Intent intent) {
        Prefs p = new Prefs(ctx);
        String title = p.alarmTitle();
        String body = p.alarmBody();
        if (title == null || title.length() == 0) title = "قطارات مصر";
        Reminder.notifyNow(ctx, title, body == null ? "" : body, 77);
        p.clearAlarm();
    }
}
