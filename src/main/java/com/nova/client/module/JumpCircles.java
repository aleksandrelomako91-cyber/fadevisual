package com.nova.client.module;

import com.nova.client.setting.*;
import com.nova.client.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import java.util.*;

/** Expanding ring under your feet on jump. */
public class JumpCircles extends Module {
    public final NumSetting radius = add(new NumSetting("Радиус", 1.6, 0.8, 3.0, 0.1));
    private boolean wasGround = true;
    private final List<double[]> rings = new ArrayList<>(); // x,y,z,start time

    public JumpCircles() { super("Круги прыжка", "Круг под ногами при прыжке", Category.VISUAL); }

    @Override
    public void onTick(Minecraft mc) {
        if (!enabled || mc.player == null || mc.level == null) { rings.clear(); return; }
        boolean ground = mc.player.onGround();
        if (wasGround && !ground && mc.player.getDeltaMovement().y > 0.2)
            rings.add(new double[]{mc.player.xo, mc.player.yo + 0.05, mc.player.zo, System.currentTimeMillis()});
        wasGround = ground;
    }

    @Override
    public void onHud(GuiGraphics g, float pt, Minecraft mc) {
        if (!enabled || mc.player == null) return;
        rings.removeIf(r -> System.currentTimeMillis() - r[3] > 700);
        Proj.setup(mc, pt);
        for (double[] r : rings) {
            float age = (float) ((System.currentTimeMillis() - r[3]) / 700.0);
            double rad = radius.value * Math.min(1.0, 0.2 + age);
            Fx.circle(g, r[0], r[1], r[2], rad, 2, Draw.a(Draw.ACCENT2, 1f - age));
            Fx.circle(g, r[0], r[1], r[2], rad * 0.85, 1, Draw.a(Draw.ACCENT, 1f - age));
        }
    }
}
