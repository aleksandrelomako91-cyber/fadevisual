package com.nova.client.util;

import net.minecraft.client.gui.GuiGraphics;

/** A soft glowing moon with craters and thin clouds. */
public final class Moon {
    private Moon() {}

    private static void disc(GuiGraphics g, int cx, int cy, int r, int color) {
        for (int dy = -r; dy <= r; dy++) {
            int hw = (int) Math.sqrt(Math.max(0, (double) r * r - (double) dy * dy));
            g.fill(cx - hw, cy + dy, cx + hw, cy + dy + 1, color);
        }
    }

    public static void draw(GuiGraphics g, int cx, int cy, int r, double t) {
        // glow
        for (int k = 5; k >= 1; k--) disc(g, cx, cy, (int) (r * (1.0 + 0.28 * k)), Draw.a(0xFFB77CFF, 0.045f));
        // body
        disc(g, cx, cy, r, 0xFFEFE2FF);
        disc(g, cx + r / 6, cy + r / 8, (int) (r * 0.92), 0xFFE3D0FA);          // soft shading
        // craters
        disc(g, cx - r / 3, cy - r / 4, Math.max(2, r / 4), 0xFFD2B8F0);
        disc(g, cx + r / 3, cy + r / 5, Math.max(2, r / 5), 0xFFD2B8F0);
        disc(g, cx - r / 6, cy + r / 2, Math.max(2, r / 6), 0xFFD9C2F4);
        disc(g, cx + r / 2, cy - r / 3, Math.max(1, r / 8), 0xFFD9C2F4);
        // thin clouds drifting across the moon (clipped to the disc)
        for (int s = 0; s < 3; s++) {
            int dy = (int) (r * (-0.45 + s * 0.5));
            int hw = (int) Math.sqrt(Math.max(0, (double) r * r - (double) dy * dy));
            int off = (int) (Math.sin(t * 0.4 + s * 2.0) * r * 0.25);
            int x1 = Math.max(cx - hw, cx - hw + off), x2 = Math.min(cx + hw, cx + hw + off);
            if (x2 > x1) g.fill(x1, cy + dy, x2, cy + dy + Math.max(2, r / 9), Draw.a(0xFF3B1470, 0.55f));
        }
        // stars around
        for (int i = 0; i < 9; i++) {
            double a = i * 0.7 + 0.3;
            int sx = cx + (int) (Math.cos(a) * r * (1.9 + (i % 3) * 0.3));
            int sy = cy + (int) (Math.sin(a) * r * (1.5 + (i % 2) * 0.4));
            float tw = (float) (0.4 + 0.6 * Math.sin(t * 1.6 + i));
            g.fill(sx, sy, sx + 1, sy + 1, Draw.a(0xFFF5E9FF, tw));
        }
    }
}
