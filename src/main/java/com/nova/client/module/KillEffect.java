package com.nova.client.module;

import com.nova.client.setting.*;
import com.nova.client.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;

import java.util.*;

/** Effect on the spot where the target you attacked dies. */
public class KillEffect extends Module {
    public final ModeSetting style = add(new ModeSetting("Стиль", 0, "Молния", "Души", "Водяной луч"));
    public final NumSetting height = add(new NumSetting("Высота", 14, 6, 30, 1));
    public final BoolSetting sound = add(new BoolSetting("Гром", true));
    public final BoolSetting flash = add(new BoolSetting("Вспышка", true));
    public final ActionSetting test = add(new ActionSetting("Проверить эффект", () -> testPending = true));

    private static final long LIFE = 1800;
    private boolean testPending;

    private record Hit(LivingEntity entity, long time) {}

    private final Map<Integer, Hit> watched = new HashMap<>();
    private final List<double[]> effects = new ArrayList<>(); // x, y, z, start time

    public KillEffect() { super("Эффект убийства", "Молния, души или вода там, где умерла цель", Category.VISUAL); }

    /** Called from the attack event. */
    public void onAttack(LivingEntity t) {
        if (enabled) watched.put(t.getId(), new Hit(t, System.currentTimeMillis()));
    }

    @Override
    public void onTick(Minecraft mc) {
        if (mc.player == null || mc.level == null) {
            watched.clear(); effects.clear(); testPending = false;
            return;
        }
        // the test waits until the menu is closed
        if (testPending && mc.screen == null) {
            testPending = false;
            double yaw = Math.toRadians(mc.player.getYRot());
            spawn(mc, mc.player.getX() - Math.sin(yaw) * 5, mc.player.getY(), mc.player.getZ() + Math.cos(yaw) * 5);
        }
        if (!enabled) { watched.clear(); return; }
        long now = System.currentTimeMillis();
        var it = watched.values().iterator();
        while (it.hasNext()) {
            Hit hit = it.next();
            LivingEntity e = hit.entity();
            if (e.isDeadOrDying()) {
                spawn(mc, e.getX(), e.getY(), e.getZ());
                it.remove();
            } else if (e.isRemoved() || now - hit.time() > 5000) {
                it.remove();
            }
        }
    }

    private void spawn(Minecraft mc, double x, double y, double z) {
        effects.add(new double[]{x, y, z, System.currentTimeMillis()});
        if (sound.value && style.index == 0) mc.player.playSound(SoundEvents.LIGHTNING_BOLT_THUNDER, 0.35f, 1.3f);
    }

    @Override
    public void onHud(GuiGraphics g, float pt, Minecraft mc) {
        if (mc.player == null || effects.isEmpty()) return;
        long now = System.currentTimeMillis();
        effects.removeIf(b -> now - b[3] > LIFE);
        Proj.setup(mc, pt);
        for (double[] b : effects) {
            long age = now - (long) b[3];
            float fade = age < 1000 ? 1f : 1f - (age - 1000) / (float) (LIFE - 1000);
            double t = age / 1000.0;
            if (flash.value && age < 250)
                g.fill(0, 0, g.guiWidth(), g.guiHeight(), Draw.a(0x55B060FF, 1f - age / 250f));
            switch (style.index) {
                case 0 -> lightning(g, b[0], b[1], b[2], age, t, fade);
                case 1 -> souls(g, b[0], b[1], b[2], t, fade);
                default -> water(g, b[0], b[1], b[2], t, fade);
            }
            shockwave(g, b[0], b[1], b[2], t, fade);
        }
    }

    private void shockwave(GuiGraphics g, double x, double y, double z, double t, float fade) {
        for (int i = 0; i < 3; i++) {
            double k = t - i * 0.15;
            if (k <= 0 || k > 1) continue;
            Fx.circle(g, x, y + 0.05, z, 0.3 + k * 3.5, 3 - i * 0.7,
                    Draw.a(i == 1 ? Draw.ACCENT2 : Draw.ACCENT, fade * (float) (1 - k)));
        }
    }

    private void lightning(GuiGraphics g, double x, double y, double z, long age, double t, float fade) {
        if (age < 800) {
            Random r = new Random(age / 70); // a new shape every 70 ms, so it flickers
            float a = age < 500 ? 1f : 1f - (age - 500) / 300f;
            for (int bolt = 0; bolt < 3; bolt++) {
                double px = x, py = y + height.value, pz = z;
                int parts = 12;
                for (int i = 1; i <= parts; i++) {
                    double spread = i == parts ? 0 : 0.5 + bolt * 0.4;
                    double nx = x + (r.nextDouble() - 0.5) * spread * 2;
                    double ny = y + height.value * (1 - i / (double) parts);
                    double nz = z + (r.nextDouble() - 0.5) * spread * 2;
                    Fx.line(g, px, py, pz, nx, ny, nz, bolt == 0 ? 9 : 5, Draw.a(0x558B3DFF, a));
                    Fx.line(g, px, py, pz, nx, ny, nz, bolt == 0 ? 3 : 1.5, Draw.a(bolt == 0 ? 0xFFF6E9FF : 0xFFD070FF, a));
                    px = nx; py = ny; pz = nz;
                }
            }
        }
        burst(g, x, y + 0.8, z, t, fade);
    }

    /** Two spirals and a burst rising from the body. */
    private void souls(GuiGraphics g, double x, double y, double z, double t, float fade) {
        for (int arm = 0; arm < 2; arm++) {
            double[] prev = null;
            for (int i = 0; i < 30; i++) {
                double k = t * 1.8 - i * 0.04;
                if (k < 0) break;
                double a = k * 5 + arm * Math.PI, r = 0.9 - Math.min(0.6, k * 0.2);
                double[] p = {x + Math.cos(a) * r, y + k * 1.6, z + Math.sin(a) * r};
                if (prev != null)
                    Fx.line(g, prev[0], prev[1], prev[2], p[0], p[1], p[2], 7 * (1 - i / 30.0) + 1,
                            Draw.a(arm == 0 ? Draw.ACCENT : Draw.ACCENT2, fade * (1 - i / 30f)));
                prev = p;
            }
        }
        burst(g, x, y + 1.0, z, t, fade);
    }

    private void water(GuiGraphics g, double x, double y, double z, double t, float fade) {
        double bottom = y + height.value * Math.max(0, 1 - Math.pow(t / 0.35, 2));
        double top = y + height.value;
        double[] a = Proj.project(x, bottom, z), b = Proj.project(x, top, z);
        if (a != null && b != null) {
            double w = 0.6 * Proj.pxPerBlock(a[2]);
            Fx.line2d(g, a[0], a[1], b[0], b[1], w * 2.4, Draw.a(0x552A9DFF, fade));
            Fx.line2d(g, a[0], a[1], b[0], b[1], w * 1.4, Draw.a(0x9938B6FF, fade));
            Fx.line2d(g, a[0], a[1], b[0], b[1], w * 0.6, Draw.a(0xD0D8F6FF, fade));
        }
        burst(g, x, y + 0.2, z, t, fade);
    }

    private void burst(GuiGraphics g, double x, double y, double z, double t, float fade) {
        double t0 = Math.max(0, t - 0.07);
        for (int i = 0; i < 28; i++) {
            double a = i * 2.399, sp = 1.5 + (i % 4) * 0.7, up = 2.0 + (i % 5) * 0.8;
            double h = up * t - 4 * t * t;
            if (y + h < y - 0.9) continue;
            Fx.line(g, x + Math.cos(a) * sp * t0, y + up * t0 - 4 * t0 * t0, z + Math.sin(a) * sp * t0,
                    x + Math.cos(a) * sp * t, y + h, z + Math.sin(a) * sp * t, 2.5,
                    Draw.a(i % 3 == 0 ? 0xFFFFFFFF : i % 3 == 1 ? Draw.ACCENT : Draw.ACCENT2, fade));
        }
    }
}
