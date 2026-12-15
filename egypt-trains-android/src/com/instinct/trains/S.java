package com.instinct.trains;

/** Bilingual strings. Arabic is the default; English only when the user switches. */
public class S {
    public static boolean en = false;

    public static String t(String ar, String eng) { return en ? eng : ar; }

    public static final String[] ARD = {"الأحد", "الاثنين", "الثلاثاء", "الأربعاء", "الخميس", "الجمعة", "السبت"};
    public static final String[] END = {"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};
    public static final String[] DAYSHORT = {"الأحد", "الاتنين", "التلات", "الأربع", "الخميس", "الجمعة", "السبت"};
    public static final String[] ARM = {"يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو", "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر"};
    public static final String[] ENM = {"Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};

    public static String day(int d) { return en ? END[d] : ARD[d]; }
    public static String dayShort(int d) { return en ? END[d] : DAYSHORT[d]; }
    public static String month(int m) { return en ? ENM[m] : ARM[m]; }
}
