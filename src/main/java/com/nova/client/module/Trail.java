package com.nova.client.module;

import com.nova.client.setting.*;
import com.nova.client.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

import java.util.ArrayDeque;
import java.util.Iterator;

/** Ribbon behind the player, drawn by the mod itself (game particle settings do not affect it). */
public class Trail extends Module {
    public final ModeSetting style = add(new ModeSetting("Стиль", 0, "Фиолетовый", "Радуга", "Огни"));
    public final NumSetting length = add(new NumSetting("Длина, сек", 1.2, 0.4, 3.0, 0.2));
    public final NumSetting width = add(new NumSetting("Ширина", 4, 1, 8, 1));

    private final ArrayDeque<double[]> points = new ArrayDeque<>(); // x, y, z, time

    public Trail() { super("Трейл", "Светящийся след (F5 или оглянись)", Category.VISUAL); }

    @Override
    public void onTick(Minecraft mc) {
        if (!enabled || mc.player == null || mc.level == null) points.clear();
    }

    @Override
    public void onHud(GuiGraphics g, float pt, Minecraft mc) {
        if (!enabled || mc.player == null) return;
        var p = mc.player;
        double x = p.xo + (p.getX() - p.xo) * pt;
        double y = p.yo + (p.getY() - p.yo) * pt;
        double z = p.zo + (p.getZ() - p.zo) * pt;
        long now = System.currentTimeMillis();
        double life = length.value * 1000.0;

        double[] head = points.peekLast();
        if (head != null && dist2(head, x, y, z) > 64) { points.clear(); head = null; } // teleport
        if (head == null || dist2(head, x, y, z) > 0.04) points.addLast(new double[]{x, y, z, now});
        while (!points.isEmpty() && (now - points.peekFirst()[3] > life || points.size() > 80)) points.pollFirst();
        if (points.size() < 2) return;

        Proj.setup(mc, pt);
        var eye = p.getEyePosition(pt);
        boolean first = mc.options.getCameraType().isFirstPerson();
        Iterator<double[]> it = points.iterator();
        double[] a = it.next();
        int i = 0;
        while (it.hasNext()) {
            double[] b = it.next();
            i++;
            // in first person, skip the part right at the camera, or it covers the screen
            if (first && Math.hypot(b[0] - eye.x, b[2] - eye.z) < 1.0) { a = b; continue; }
            float fade = (float) Math.max(0, 1 - (now - b[3]) / life);
            int c = switch (style.index) {
                case 1 -> Draw.hsv(i / 20f - (now % 2000) / 2000f, 0.75f, 1f);
                case 2 -> i % 2 == 0 ? 0xFFFFB43D : 0xFFFF6A2A;
                default -> Draw.lerpColor(Draw.ACCENT, Draw.ACCENT2, fade);
            };
            double w = width.value * fade + 0.5;
            Fx.line(g, a[0], a[1] + 0.15, a[2], b[0], b[1] + 0.15, b[2], w * 2, Draw.a(c, fade * 0.25f));
            Fx.line(g, a[0], a[1] + 0.15, a[2], b[0], b[1] + 0.15, b[2], w, Draw.a(c, fade));
            Fx.line(g, a[0], a[1] + 0.7, a[2], b[0], b[1] + 0.7, b[2], Math.max(1, w * 0.5), Draw.a(c, fade * 0.7f));
            if (style.index == 2 && i % 3 == 0)
                Fx.dot(g, b[0], b[1] + 0.3 + (1 - fade) * 0.8, b[2], 3, Draw.a(0xFFFFE08A, fade));
            a = b;
        }
    }

    private static double dist2(double[] q, double x, double y, double z) {
        return (q[0] - x) * (q[0] - x) + (q[1] - y) * (q[1] - y) + (q[2] - z) * (q[2] - z);
    }
}
