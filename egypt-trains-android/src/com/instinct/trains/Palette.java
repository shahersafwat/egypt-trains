package com.instinct.trains;

import android.graphics.Color;

/** Colours for the light/dark theme and the seven accent colours. */
public class Palette {
    public int bg, card, ink, muted, line, field;
    public int accent, accentInk, accentSoft, top1, top2;
    public boolean dark;

    public static final String[] ACCENTS = {"indigo", "green", "blue", "teal", "purple", "amber", "red"};
    public static final String[] ACCENT_AR = {"كحلي", "أخضر", "أزرق", "تركواز", "بنفسجي", "عسلي", "أحمر"};
    public static final int[] SWATCH = {0xFF4A5578, 0xFF0F7A5F, 0xFF1D5FA8, 0xFF0D6F76, 0xFF5A3FA0, 0xFFA85A10, 0xFF9B2C2C};

    public static Palette of(String accentName, boolean dark) {
        Palette p = new Palette();
        p.dark = dark;
        int idx = 0;
        for (int i = 0; i < ACCENTS.length; i++) if (ACCENTS[i].equals(accentName)) idx = i;
        if (!dark) {
            p.bg = 0xFFF1F4F5; p.card = 0xFFFFFFFF; p.ink = 0xFF0E1416;
            p.muted = 0xFF6C7A80; p.line = 0xFFE6EAEC; p.field = 0xFFEEF1F3;
            switch (idx) {
                case 0: p.accent = 0xFF4A5578; p.accentSoft = 0xFFECEEF5; p.top1 = 0xFF2F3752; p.top2 = 0xFF5A6790; break;
                case 1: p.accent = 0xFF0F7A5F; p.accentSoft = 0xFFE5F1ED; p.top1 = 0xFF17564A; p.top2 = 0xFF2A7F68; break;
                case 2: p.accent = 0xFF1D5FA8; p.accentSoft = 0xFFE6EEFA; p.top1 = 0xFF123A63; p.top2 = 0xFF1F6BB8; break;
                case 3: p.accent = 0xFF0D6F76; p.accentSoft = 0xFFE3F2F3; p.top1 = 0xFF0D4A4F; p.top2 = 0xFF12808A; break;
                case 4: p.accent = 0xFF5A3FA0; p.accentSoft = 0xFFECE7F8; p.top1 = 0xFF33235E; p.top2 = 0xFF6A4CB8; break;
                case 5: p.accent = 0xFFA85A10; p.accentSoft = 0xFFFDF0E2; p.top1 = 0xFF6B3A09; p.top2 = 0xFFC1731C; break;
                default: p.accent = 0xFF9B2C2C; p.accentSoft = 0xFFFBE9E9; p.top1 = 0xFF5E1A1A; p.top2 = 0xFFB03535; break;
            }
            p.accentInk = 0xFFFFFFFF;
        } else {
            p.bg = 0xFF0C0E10; p.card = 0xFF161A1D; p.ink = 0xFFF1F4F6;
            p.muted = 0xFF98A3AA; p.line = 0xFF262B2F; p.field = 0xFF1E2226;
            switch (idx) {
                case 0: p.accent = 0xFF98A5E0; p.accentSoft = 0xFF22263A; p.top1 = 0xFF1C2136; p.top2 = 0xFF3A4467; break;
                case 1: p.accent = 0xFF5FC7A8; p.accentSoft = 0xFF16302A; p.top1 = 0xFF0F3A31; p.top2 = 0xFF17564A; break;
                case 2: p.accent = 0xFF6AAAF0; p.accentSoft = 0xFF132A42; p.top1 = 0xFF0E2A48; p.top2 = 0xFF174B7F; break;
                case 3: p.accent = 0xFF57C8CF; p.accentSoft = 0xFF0F2B2D; p.top1 = 0xFF0A3438; p.top2 = 0xFF0F5A61; break;
                case 4: p.accent = 0xFFAB97EC; p.accentSoft = 0xFF221C38; p.top1 = 0xFF231847; p.top2 = 0xFF43307A; break;
                case 5: p.accent = 0xFFE3AB63; p.accentSoft = 0xFF2E2214; p.top1 = 0xFF3A2408; p.top2 = 0xFF6B3F0D; break;
                default: p.accent = 0xFFEC8B8B; p.accentSoft = 0xFF331A1A; p.top1 = 0xFF3C1414; p.top2 = 0xFF6B2424; break;
            }
            p.accentInk = 0xFF04140F;
        }
        return p;
    }

    public int mix(int a, int b, float f) {
        int ar = Color.red(a), ag = Color.green(a), ab = Color.blue(a);
        int br = Color.red(b), bgc = Color.green(b), bb = Color.blue(b);
        return Color.rgb((int) (ar + (br - ar) * f), (int) (ag + (bgc - ag) * f), (int) (ab + (bb - ab) * f));
    }
}
