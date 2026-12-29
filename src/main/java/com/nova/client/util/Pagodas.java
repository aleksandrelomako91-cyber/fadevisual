package com.nova.client.util;

import net.minecraft.client.gui.GuiGraphics;

import java.util.Random;

/** Procedural night scene: moon, mountains, Chinese pagodas and houses with glowing windows. */
public final class Pagodas {
    private static final int BODY = 0xFF0A0414, EDGE = 0xFF7A3CC8, WIN = 0xFFD58BFF;
    private static final int STARS = 80;
    private static final float[] SX = new float[STARS], SY = new float[STARS], SP = new float[STARS];

    static {
        Random r = new Random(11);
        for (int i = 0; i < STARS; i++) {
            SX[i] = r.nextFloat();
            SY[i] = r.nextFloat() * 0.55f;
            SP[i] = r.nextFloat() * 6.28f;
        }
    }

    private Pagodas() {}

    public static void scene(GuiGraphics g, int w, int h) {
        double t = System.nanoTime() / 1e9;
        g.fillGradient(0, 0, w, (int) (h * 0.62), 0xFF12062A, 0xFF3B1470);
        g.fillGradient(0, (int) (h * 0.62), w, h, 0xFF3B1470, 0xFF08030F);

        for (int i = 0; i < STARS; i++) {
            float a = (float) (0.45 + 0.55 * Math.sin(t * 1.5 + SP[i]));
            g.fill((int) (SX[i] * w), (int) (SY[i] * h), (int) (SX[i] * w) + 1, (int) (SY[i] * h) + 1,
                    Draw.a(0xFFE9D5FF, a));
        }

        int mr = Math.max(12, h / 11);
        int mx = (int) (w * 0.78), my = (int) (h * 0.22);
        disc(g, mx, my, (int) (mr * 2.3), 0x14D8A8FF);
        disc(g, mx, my, (int) (mr * 1.7), 0x1CD8A8FF);
        disc(g, mx, my, (int) (mr * 1.3), 0x26E8C8FF);
        disc(g, mx, my, mr, 0xFFF5E9FF);
        disc(g, mx - mr / 3, my - mr / 4, Math.max(2, mr / 5), 0xFFE3CCF6);
        disc(g, mx + mr / 3, my + mr / 3, Math.max(2, mr / 6), 0xFFE3CCF6);

        mountains(g, w, h, 0.66, h * 0.12, 0xFF2A0F4A, 0.0, 0.012);
        mountains(g, w, h, 0.74, h * 0.10, 0xFF1A0838, 2.0, 0.017);

        int ground = (int) (h * 0.80);
        int u = Math.max(2, h / 110);

        // far pagodas (small)
        pagoda(g, (int) (w * 0.40), ground - u, Math.max(1, u * 2 / 3), 3, t, 1);
        pagoda(g, (int) (w * 0.62), ground - u, Math.max(1, u * 2 / 3), 4, t, 2);
        // houses
        house(g, (int) (w * 0.06), ground, u, t, 1);
        house(g, (int) (w * 0.31), ground, u, t, 2);
        house(g, (int) (w * 0.70), ground, u, t, 3);
        house(g, (int) (w * 0.94), ground, u, t, 4);
        // big pagodas
        pagoda(g, (int) (w * 0.17), ground, u, 5, t, 3);
        pagoda(g, (int) (w * 0.84), ground, u, 4, t, 4);

        g.fillGradient(0, (int) (h * 0.74), w, ground, 0x00B05CFF, 0x30B05CFF);
        g.fillGradient(0, ground, w, h, 0xFF08030F, 0xFF020006);
    }

    private static void disc(GuiGraphics g, int cx, int cy, int r, int color) {
        for (int dy = -r; dy <= r; dy++) {
            int hw = (int) Math.sqrt(Math.max(0, (double) r * r - (double) dy * dy));
            g.fill(cx - hw, cy + dy, cx + hw, cy + dy + 1, color);
        }
    }

    private static void mountains(GuiGraphics g, int w, int h, double baseFrac, double amp, int color,
                                  double phase, double freq) {
        int base = (int) (h * baseFrac);
        for (int x = 0; x < w; x += 4) {
            double v = 0.5 + 0.5 * Math.sin(x * freq + phase) * 0.7 + 0.5 * Math.sin(x * freq * 2.3 + phase * 1.7) * 0.3;
            int y = base - (int) (amp * v);
            g.fill(x, y, x + 4, h, color);
        }
    }

    private static void pagoda(GuiGraphics g, int cx, int baseY, int u, int tiers, double t, int seed) {
        int yb = baseY;
        for (int k = 0; k < tiers; k++) {
            int bodyW = (tiers - k + 2) * 2 * u;
            int bodyH = 6 * u;
            int roofW = bodyW + 6 * u;
            int roofH = 2 * u;

            g.fill(cx - bodyW / 2, yb - bodyH, cx + bodyW / 2, yb, BODY);
            // lit windows
            int cols = Math.max(1, bodyW / (4 * u));
            for (int c = 0; c < cols; c++) {
                int wx = cx - bodyW / 2 + (c * 2 + 1) * bodyW / (cols * 2) - u / 2;
                float flick = (float) (0.65 + 0.35 * Math.sin(t * 2.0 + seed * 3 + k + c));
                g.fill(wx, yb - bodyH + u, wx + Math.max(1, u), yb - u, Draw.a(WIN, flick));
            }
            g.fill(cx - bodyW / 2, yb - bodyH, cx - bodyW / 2 + 1, yb, EDGE);

            int rt = yb - bodyH - roofH;                     // roof top
            g.fill(cx - roofW / 2, rt + u, cx + roofW / 2, rt + roofH, BODY);
            g.fill(cx - roofW / 2 + 2 * u, rt, cx + roofW / 2 - 2 * u, rt + u, BODY);
            g.fill(cx - roofW / 2 + 2 * u, rt, cx + roofW / 2 - 2 * u, rt + 1, EDGE);
            // upturned eaves
            g.fill(cx - roofW / 2 - u, rt + u - u, cx - roofW / 2, rt + u, BODY);
            g.fill(cx - roofW / 2 - 2 * u, rt - u, cx - roofW / 2 - u, rt, BODY);
            g.fill(cx + roofW / 2, rt + u - u, cx + roofW / 2 + u, rt + u, BODY);
            g.fill(cx + roofW / 2 + u, rt - u, cx + roofW / 2 + 2 * u, rt, BODY);

            yb = rt + u;
        }
        // spire
        g.fill(cx - Math.max(1, u / 2), yb - 6 * u, cx + Math.max(1, u / 2) + 1, yb, BODY);
        g.fill(cx - u, yb - 7 * u, cx + u, yb - 6 * u, EDGE);
    }

    private static void house(GuiGraphics g, int cx, int baseY, int u, double t, int seed) {
        int bw = 12 * u, bh = 5 * u;
        g.fill(cx - bw / 2, baseY - bh, cx + bw / 2, baseY, BODY);
        for (int i = 0; i < 3; i++) {
            float flick = (float) (0.6 + 0.4 * Math.sin(t * 2.3 + seed * 2 + i));
            int wx = cx - bw / 2 + u + i * 4 * u;
            g.fill(wx, baseY - bh + u, wx + 2 * u, baseY - u, Draw.a(WIN, flick));
        }
        int roofBase = baseY - bh;
        for (int k = 0; k < 4; k++) {
            int rw = bw + 8 * u - k * 3 * u;
            g.fill(cx - rw / 2, roofBase - (k + 1) * u, cx + rw / 2, roofBase - k * u, BODY);
            g.fill(cx - rw / 2, roofBase - (k + 1) * u, cx + rw / 2, roofBase - (k + 1) * u + 1, EDGE);
        }
        int w0 = bw + 8 * u;
        g.fill(cx - w0 / 2 - u, roofBase - 2 * u, cx - w0 / 2, roofBase - u, BODY);
        g.fill(cx + w0 / 2, roofBase - 2 * u, cx + w0 / 2 + u, roofBase - u, BODY);
        lantern(g, cx - w0 / 2 + u, roofBase, u, t, seed);
        lantern(g, cx + w0 / 2 - 2 * u, roofBase, u, t, seed + 1);
    }

    private static void lantern(GuiGraphics g, int x, int y, int u, double t, int seed) {
        float f = (float) (0.7 + 0.3 * Math.sin(t * 3 + seed * 1.7));
        g.fill(x - u, y - u, x + 2 * u, y + 3 * u, Draw.a(0xFFC77DFF, 0.12f * f));
        g.fill(x, y, x + u, y + 2 * u, Draw.a(0xFFC77DFF, f));
    }

    /** Torii gate silhouette, centred on cx, top edge at y. Height is about 14*u. */
    public static void torii(GuiGraphics g, int cx, int y, int u) {
        int dark = 0xFF05010C;
        // pillars
        g.fill(cx - 7 * u, y + 3 * u, cx - 5 * u, y + 14 * u, dark);
        g.fill(cx + 5 * u, y + 3 * u, cx + 7 * u, y + 14 * u, dark);
        // lower beam
        g.fill(cx - 8 * u, y + 5 * u, cx + 8 * u, y + 6 * u + u / 2, dark);
        // top beam with upturned ends
        g.fill(cx - 10 * u, y + 2 * u, cx + 10 * u, y + 3 * u + u / 2, dark);
        g.fill(cx - 11 * u, y + u, cx - 10 * u, y + 3 * u, dark);
        g.fill(cx + 10 * u, y + u, cx + 11 * u, y + 3 * u, dark);
        g.fill(cx - 12 * u, y, cx - 11 * u, y + 2 * u, dark);
        g.fill(cx + 11 * u, y, cx + 12 * u, y + 2 * u, dark);
        g.fill(cx - 9 * u, y + u, cx + 9 * u, y + 2 * u, dark);
        // edge light
        g.fill(cx - 10 * u, y + 2 * u, cx + 10 * u, y + 2 * u + 1, EDGE);
        g.fill(cx - 12 * u, y, cx - 11 * u, y + 1, EDGE);
        g.fill(cx + 11 * u, y, cx + 12 * u, y + 1, EDGE);
        // small plaque
        g.fill(cx - u, y + 3 * u + u / 2, cx + u, y + 5 * u, dark);
    }
}
