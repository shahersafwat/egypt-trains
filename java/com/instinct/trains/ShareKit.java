package com.instinct.trains;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import java.io.File;

public final class ShareKit {
    private ShareKit() {}

    public static String shareApk(Context ctx, String name, String title) {
        try {
            if (name == null || name.length() < 5 || !name.endsWith(".apk")) return "direct:noname";
            String dir = ctx.getApplicationInfo().sourceDir;
            if (dir == null) return "direct:nopath";
            File f = new File(dir);
            if (!f.isFile()) return "direct:nofile";
            int bytes = (int) f.length();
            Uri u = new Uri.Builder().scheme("content")
                    .authority("com.instinct.trains.exports")
                    .appendPath(name).build();
            Intent i = new Intent(Intent.ACTION_SEND);
            i.setType("application/vnd.android.package-archive");
            i.putExtra(Intent.EXTRA_STREAM, u);
            i.putExtra(Intent.EXTRA_SUBJECT, name);
            i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            Intent chooser = Intent.createChooser(i, title == null ? "share" : title);
            ctx.startActivity(chooser);
            return "ok:direct:" + bytes + ":" + dir;
        } catch (Throwable t) {
            return "direct:" + t;
        }
    }

    public static boolean openUrlPkg(Context ctx, String url, String pkg) {
        try {
            Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            if (pkg != null && pkg.length() > 0) i.setPackage(pkg);
            ctx.startActivity(i);
            return true;
        } catch (Throwable t) {
            return false;
        }
    }
}
