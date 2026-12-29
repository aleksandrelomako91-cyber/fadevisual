package com.nova.client.module;

import com.nova.client.setting.*;
import com.nova.client.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.LivingEntity;

import java.util.*;

/** Burst of sparks on the entity you attack. */
public class HitEffects extends Module {
    public final ModeSetting style = add(new ModeSetting("Стиль", 0, "Искры", "Звёзды", "Радуга", "Белые"));
    public final NumSetting amount = add(new NumSetting("Количество", 14, 4, 40, 2));

    private static final long LIFE = 700;
    private final List<double[]> sparks = new ArrayList<>(); // x,y,z,vx,vy,vz,start,color
    private final Random rnd = new Random();
    private long lastBurst;

    public HitEffects() { super("Частицы удара", "Искры при ударе по цели", Category.VISUAL); }

    /** Called from the attack event. */
    public void onAttack(LivingEntity t) {
        long now = System.currentTimeMillis();
        if (!enabled || now - lastBurst < 100) return;
        lastBurst = now;
        for (int i = 0; i < amount.value && sparks.size() < 200; i++) {
            int c = switch (style.index) {
                case 2 -> Draw.hsv(rnd.nextFloat(), 0.7f, 1f);
                case 3 -> 0xFFFFFFFF;
                default -> i % 2 == 0 ? Draw.ACCENT : Draw.ACCENT2;
            };
            double a = rnd.nextDouble() * Math.PI * 2, sp = 1.2 + rnd.nextDouble() * 1.8;
            sparks.add(new double[]{t.getX(), t.getY() + t.getBbHeight() * 0.65, t.getZ(),
                    Math.cos(a) * sp, rnd.nextDouble() * 3, Math.sin(a) * sp, now, c});
        }
    }

    @Override
    public void onTick(Minecraft mc) {
        if (!enabled || mc.player == null || mc.level == null) sparks.clear();
    }

    @Override
    public void onHud(GuiGraphics g, float pt, Minecraft mc) {
        if (!enabled || mc.player == null) return;
        long now = System.currentTimeMillis();
        sparks.removeIf(s -> now - s[6] > LIFE);
        if (sparks.isEmpty()) return;
        Proj.setup(mc, pt);
        for (double[] s : sparks) {
            double t = (now - s[6]) / 1000.0, t0 = Math.max(0, t - 0.06);
            float fade = (float) (1 - (now - s[6]) / (double) LIFE);
            double x = s[0] + s[3] * t, y = s[1] + s[4] * t - 6 * t * t, z = s[2] + s[5] * t;
            int c = Draw.a((int) (long) s[7], fade);
            if (style.index == 1) {
                double[] p = Proj.project(x, y, z);
                if (p == null) continue;
                double r = Math.max(2.5, 0.09 * Proj.pxPerBlock(p[2])) * (0.4 + fade);
                Fx.line2d(g, p[0] - r, p[1], p[0] + r, p[1], 1.5, c);
                Fx.line2d(g, p[0], p[1] - r, p[0], p[1] + r, 1.5, c);
                Fx.dot(g, x, y, z, 3, Draw.a(0xFFFFFFFF, fade));
            } else {
                Fx.line(g, s[0] + s[3] * t0, s[1] + s[4] * t0 - 6 * t0 * t0, s[2] + s[5] * t0, x, y, z, 2.5, c);
                Fx.dot(g, x, y, z, 3, c);
            }
        }
    }
}
