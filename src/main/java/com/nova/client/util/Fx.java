package com.nova.client.util;

import net.minecraft.client.gui.GuiGraphics;

/** Effects drawn on the HUD. One line = one rotated rectangle, so it costs almost no FPS. */
public final class Fx {
    private Fx() {}

    public static void dot(GuiGraphics g, double x, double y, double z, int size, int color) {
        double[] p = Proj.project(x, y, z);
        if (p == null) return;
        int px = (int) Math.round(p[0]) - size / 2, py = (int) Math.round(p[1]) - size / 2;
        g.fill(px, py, px + size, py + size, color);
    }

    /** A line between two screen points, width in GUI pixels. */
    public static void line2d(GuiGraphics g, double ax, double ay, double bx, double by, double width, int color) {
        double dx = bx - ax, dy = by - ay, len = Math.hypot(dx, dy);
        if (len < 0.5 || len > 6000) return;
        g.pose().pushMatrix();
        g.pose().translate((float) ax, (float) ay);
        g.pose().rotate((float) Math.atan2(dy, dx));
        g.pose().scale((float) (len / 64.0), (float) (width / 16.0));
        g.fill(0, -8, 64, 8, color);
        g.pose().popMatrix();
    }

    public static void line(GuiGraphics g, double ax, double ay, double az, double bx, double by, double bz,
                            double width, int color) {
        double[] a = Proj.project(ax, ay, az), b = Proj.project(bx, by, bz);
        if (a == null || b == null) return;
        line2d(g, a[0], a[1], b[0], b[1], width, color);
    }

    public static void circle(GuiGraphics g, double x, double y, double z, double r, double width, int color) {
        int n = 40;
        for (int i = 0; i < n; i++) {
            double a = Math.PI * 2 * i / n, b = Math.PI * 2 * (i + 1) / n;
            line(g, x + Math.cos(a) * r, y, z + Math.sin(a) * r, x + Math.cos(b) * r, y, z + Math.sin(b) * r, width, color);
        }
    }
}
