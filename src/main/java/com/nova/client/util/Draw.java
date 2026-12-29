package com.nova.client.util;

import net.minecraft.client.gui.GuiGraphics;

public final class Draw {
    public static final int ACCENT = 0xFF8B3DFF;   // violet
    public static final int ACCENT2 = 0xFFD070FF;  // pink violet
    public static final int TEXT = 0xFFF3E9FF;
    public static final int DIM = 0xFFA08BC0;

    private Draw() {}

    /** Multiply the alpha channel of an ARGB color. */
    public static int a(int argb, float mul) {
        int al = (int) (((argb >>> 24) & 0xFF) * Math.max(0f, Math.min(1f, mul)));
        return (al << 24) | (argb & 0xFFFFFF);
    }

    public static int lerpColor(int c1, int c2, float t) {
        t = Math.max(0f, Math.min(1f, t));
        int a = (int) (((c1 >>> 24) & 255) + (((c2 >>> 24) & 255) - ((c1 >>> 24) & 255)) * t);
        int r = (int) (((c1 >> 16) & 255) + (((c2 >> 16) & 255) - ((c1 >> 16) & 255)) * t);
        int g = (int) (((c1 >> 8) & 255) + (((c2 >> 8) & 255) - ((c1 >> 8) & 255)) * t);
        int b = (int) ((c1 & 255) + ((c2 & 255) - (c1 & 255)) * t);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    public static int hsv(float h, float s, float v) {
        float r = 0, g = 0, b = 0;
        float hh = (h - (float) Math.floor(h)) * 6f;
        int i = (int) hh;
        float f = hh - i, p = v * (1 - s), q = v * (1 - s * f), t = v * (1 - s * (1 - f));
        switch (i) {
            case 0 -> { r = v; g = t; b = p; }
            case 1 -> { r = q; g = v; b = p; }
            case 2 -> { r = p; g = v; b = t; }
            case 3 -> { r = p; g = q; b = v; }
            case 4 -> { r = t; g = p; b = v; }
            default -> { r = v; g = p; b = q; }
        }
        return 0xFF000000 | ((int) (r * 255) << 16) | ((int) (g * 255) << 8) | (int) (b * 255);
    }

    /** red (0) -> yellow -> green (1) */
    public static int healthColor(float ratio) {
        ratio = Math.max(0f, Math.min(1f, ratio));
        int red = 0xFFFF4D4D, yel = 0xFFFFD24D, grn = 0xFF4DFF88;
        return ratio < 0.5f ? lerpColor(red, yel, ratio * 2f) : lerpColor(yel, grn, (ratio - 0.5f) * 2f);
    }

    public static int cornerInset(int d, int r) {
        double dy = r - d - 0.5;
        return r - (int) Math.floor(Math.sqrt(Math.max(0, r * r - dy * dy)));
    }

    public static void rrect(GuiGraphics g, int x1, int y1, int x2, int y2, int r, int c) {
        int w = x2 - x1, h = y2 - y1;
        r = Math.min(r, Math.min(w, h) / 2);
        if (r <= 0) { g.fill(x1, y1, x2, y2, c); return; }
        g.fill(x1, y1 + r, x2, y2 - r, c);
        for (int i = 0; i < r; i++) {
            int in = cornerInset(i, r);
            g.fill(x1 + in, y1 + i, x2 - in, y1 + i + 1, c);
            g.fill(x1 + in, y2 - 1 - i, x2 - in, y2 - i, c);
        }
    }

    /** Horizontal gradient with rounded top corners (used for panel headers). */
    public static void headerGradient(GuiGraphics g, int x, int y, int w, int h, int r, int c1, int c2, float alpha) {
        for (int i = 0; i < w; i++) {
            int d = Math.min(i, w - 1 - i);
            int top = d < r ? cornerInset(d, r) : 0;
            g.fill(x + i, y + top, x + i + 1, y + h, a(lerpColor(c1, c2, i / (float) Math.max(1, w - 1)), alpha));
        }
    }

    public static void hgrad(GuiGraphics g, int x, int y, int w, int h, int c1, int c2) {
        for (int i = 0; i < w; i++)
            g.fill(x + i, y, x + i + 1, y + h, lerpColor(c1, c2, i / (float) Math.max(1, w - 1)));
    }
}
