package com.nova.client.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

/** Filled convex polygons on the HUD, rasterized in real screen pixels so edges stay sharp. */
public final class Poly {
    private Poly() {}

    public static void fill(GuiGraphics g, double[] xs, double[] ys, int color) {
        Minecraft mc = Minecraft.getInstance();
        float gs = (float) mc.getWindow().getGuiScale();
        int n = xs.length;
        double minY = Double.MAX_VALUE, maxY = -Double.MAX_VALUE;
        for (double y : ys) { minY = Math.min(minY, y * gs); maxY = Math.max(maxY, y * gs); }
        int screenW = (int) (mc.getWindow().getGuiScaledWidth() * gs);
        int screenH = (int) (mc.getWindow().getGuiScaledHeight() * gs);
        int from = (int) Math.max(0, Math.floor(minY)), to = (int) Math.min(screenH, Math.ceil(maxY));

        g.pose().pushMatrix();
        g.pose().scale(1f / gs, 1f / gs);
        for (int row = from; row < to; row++) {
            double cy = row + 0.5, left = Double.MAX_VALUE, right = -Double.MAX_VALUE;
            for (int i = 0; i < n; i++) {
                int j = (i + 1) % n;
                double y1 = ys[i] * gs, y2 = ys[j] * gs;
                if ((cy < y1) == (cy < y2)) continue;
                double x = xs[i] * gs + (cy - y1) / (y2 - y1) * (xs[j] - xs[i]) * gs;
                left = Math.min(left, x);
                right = Math.max(right, x);
            }
            int a = (int) Math.max(0, Math.round(left)), b = (int) Math.min(screenW, Math.round(right));
            if (b > a) g.fill(a, row, b, row + 1, color);
        }
        g.pose().popMatrix();
    }
}
