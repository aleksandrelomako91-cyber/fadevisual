package com.nova.client.module;

import com.nova.client.setting.*;
import com.nova.client.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

/** Cone over your head: seen in third person, and from below when you look up in first person. */
public class ChinaHat extends Module {
    public final NumSetting size = add(new NumSetting("Размер", 0.6, 0.3, 1.2, 0.1));
    public final BoolSetting rainbow = add(new BoolSetting("Радуга", false));
    public final BoolSetting firstPerson = add(new BoolSetting("От 1-го лица", true));

    public ChinaHat() { super("Китайская шляпа", "Шляпа над головой (подними взгляд вверх)", Category.VISUAL); }

    @Override
    public void onHud(GuiGraphics g, float pt, Minecraft mc) {
        if (!enabled || mc.player == null) return;
        var p = mc.player;
        boolean first = mc.options.getCameraType().isFirstPerson();
        float alpha = 1f;
        if (first) {
            if (!firstPerson.value) return;
            // fades in between 30 and 55 degrees of looking up
            alpha = Math.min(1f, (-p.getViewXRot(pt) - 30f) / 25f);
            if (alpha <= 0f) return;
        }
        Proj.setup(mc, pt);
        double x = p.xo + (p.getX() - p.xo) * pt, z = p.zo + (p.getZ() - p.zo) * pt;
        double feet = p.yo + (p.getY() - p.yo) * pt;
        double y = first ? p.getEyePosition(pt).y + 0.7 : feet + p.getBbHeight() + 0.02;
        double r = first ? size.value * 0.8 : size.value;
        double top = y + r * 0.55;
        long now = System.currentTimeMillis();
        int n = 36;
        for (int i = 0; i < n; i++) {
            double a = Math.PI * 2 * i / n + now / 1500.0, b = Math.PI * 2 * (i + 1) / n + now / 1500.0;
            int c = rainbow.value ? Draw.hsv((now % 3000) / 3000f + i / (float) n, 0.7f, 1f) : Draw.ACCENT;
            double ex = x + Math.cos(a) * r, ez = z + Math.sin(a) * r;
            Fx.line(g, ex, y, ez, x, top, z, first ? 3 : 2, Draw.a(c, alpha * 0.55f));
            Fx.line(g, ex, y, ez, x + Math.cos(b) * r, y, z + Math.sin(b) * r, 2.5,
                    Draw.a(rainbow.value ? c : Draw.ACCENT2, alpha));
        }
        Fx.circle(g, x, y + r * 0.28, z, r * 0.5, 1, Draw.a(Draw.ACCENT2, alpha * 0.8f));
    }
}
