package com.nova.client.util;

import net.minecraft.client.gui.GuiGraphics;

import java.util.Random;

/** Procedural sakura scene: black-violet sky, blossoming branches and falling petals. */
public final class Sakura {
    private static final int N = 70;
    private static final float[] PX = new float[N], PY = new float[N], SP = new float[N],
            PH = new float[N], SW = new float[N];
    private static final int[] SZ = new int[N], COL = new int[N];
    private static final int[] PALETTE = {0xE6D8A8FF, 0xE6C77DFF, 0xE6B05CFF, 0xCCE9D5FF, 0xE6A855F7};

    static {
        Random r = new Random(7);
        for (int i = 0; i < N; i++) {
            PX[i] = r.nextFloat();
            PY[i] = r.nextFloat();
            SP[i] = 14 + r.nextFloat() * 26;
            PH[i] = r.nextFloat() * 6.28f;
            SW[i] = 6 + r.nextFloat() * 22;
            SZ[i] = 2 + r.nextInt(3);
            COL[i] = PALETTE[r.nextInt(PALETTE.length)];
        }
    }

    private Sakura() {}

    public static void draw(GuiGraphics g, int w, int h, float alpha) {
        background(g, w, h, alpha);
        overlay(g, w, h, alpha);
    }

    public static void background(GuiGraphics g, int w, int h, float alpha) {
        g.fillGradient(0, 0, w, h, Draw.a(0xF0160828, alpha), Draw.a(0xF0040108, alpha));
        g.fillGradient(0, 0, w, h / 3, Draw.a(0x28B05CFF, alpha), 0x00000000);
        g.fillGradient(0, h * 2 / 3, w, h, 0x00000000, Draw.a(0x40000000, alpha));
    }

    /** Blossoming branches and falling petals (no background). */
    public static void overlay(GuiGraphics g, int w, int h, float alpha) {
        double t = System.nanoTime() / 1e9;
        branch(g, w + 10, 6, -1, (int) (w * 0.55), t, alpha);
        branch(g, -10, 24, 1, (int) (w * 0.24), t, alpha);
        petals(g, w, h, alpha);
    }

    /** Only the falling petals. */
    public static void petals(GuiGraphics g, int w, int h, float alpha) {
        double t = System.nanoTime() / 1e9;
        for (int i = 0; i < N; i++) {
            double fall = (t * SP[i] + PY[i] * (h + 30)) % (h + 30);
            double x = PX[i] * w + Math.sin(t * 0.9 + PH[i]) * SW[i] + fall * 0.15;
            int xi = (int) (((x % w) + w) % w);
            int yi = (int) fall - 10;
            int s = SZ[i];
            g.fill(xi, yi, xi + s, yi + s, Draw.a(COL[i], alpha));
            g.fill(xi + 1, yi + s, xi + s + 1, yi + s + 1, Draw.a(COL[i], alpha * 0.7f));
        }
    }

    private static void branch(GuiGraphics g, int sx, int sy, int dir, int len, double t, float alpha) {
        int trunk = Draw.a(0xFF3A1B4A, alpha);
        double x = sx, y = sy;
        for (int i = 0; i < len; i++) {
            x += dir;
            y += 0.28 + Math.sin(i * 0.045) * 0.35;
            int th = Math.max(2, 4 - i / (len / 3 + 1));
            g.fill((int) x, (int) y, (int) x + th, (int) y + th, trunk);

            if (i % 34 == 17) {                       // hanging twig with blossoms
                double tx = x, ty = y;
                int tl = 26 + (i % 5) * 5;
                for (int k = 0; k < tl; k++) {
                    tx += dir * 0.6;
                    ty += 0.9;
                    g.fill((int) tx, (int) ty, (int) tx + 2, (int) ty + 2, trunk);
                }
                blossom(g, (int) tx, (int) ty, 4 + (i % 3), t, alpha, i);
            } else if (i % 34 == 5) {                 // upward twig
                double tx = x, ty = y;
                int tl = 14 + (i % 4) * 4;
                for (int k = 0; k < tl; k++) {
                    tx += dir * 0.7;
                    ty -= 0.7;
                    g.fill((int) tx, (int) ty, (int) tx + 2, (int) ty + 2, trunk);
                }
                blossom(g, (int) tx, (int) ty, 4, t, alpha, i + 3);
            }
            if (i % 46 == 0 && i > 20) blossom(g, (int) x, (int) y, 5, t, alpha, i);
        }
        blossom(g, (int) x, (int) y, 5, t, alpha, len);
    }

    public static void blossom(GuiGraphics g, int x, int y, int r, double t, float alpha, int seed) {
        int sway = (int) Math.round(Math.sin(t * 1.2 + seed) * 1.5);
        int pink = Draw.a(0xFFC77DFF, alpha);
        int light = Draw.a(0xFFE9D5FF, alpha);
        for (int k = 0; k < 5; k++) {
            double ang = k * 2 * Math.PI / 5 + seed;
            int px = x + (int) Math.round(Math.cos(ang) * r) + sway;
            int py = y + (int) Math.round(Math.sin(ang) * r);
            g.fill(px - 1, py - 1, px + 2, py + 2, pink);
            g.fill(px, py, px + 1, py + 1, light);
        }
        g.fill(x + sway - 1, y - 1, x + sway + 1, y + 1, Draw.a(0xFFF0ABFC, alpha));
    }
}
