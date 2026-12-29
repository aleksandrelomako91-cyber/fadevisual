package com.nova.client.module;

import com.nova.client.setting.BoolSetting;
import com.nova.client.setting.NumSetting;
import com.nova.client.util.Draw;
import com.nova.client.util.Proj;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

/** Floating damage numbers above players (and your current target) when their health drops. */
public class DamageNumbers extends Module {
    public final BoolSetting heal = add(new BoolSetting("Лечение", false));
    public final NumSetting life = add(new NumSetting("Время (с)", 1.2, 0.5, 3.0, 0.1));
    public final NumSetting range = add(new NumSetting("Дальность", 40, 10, 100, 5));

    private record Pop(double x, double y, double z, String text, int color, long born) {}

    private final List<Pop> pops = new ArrayList<>();
    private final Map<Integer, Float> last = new HashMap<>();

    public DamageNumbers() {
        super("Цифры урона", "Над целью всплывает число полученного урона", Category.VISUAL);
    }

    @Override
    public void onTick(Minecraft mc) {
        if (!enabled || mc.player == null || mc.level == null) {
            pops.clear();
            last.clear();
            return;
        }
        long now = System.currentTimeMillis();
        long lifeMs = (long) (life.value * 1000);
        pops.removeIf(p -> now - p.born() > lifeMs);

        List<LivingEntity> list = new ArrayList<>();
        for (Player p : mc.level.players()) if (p != mc.player) list.add(p);
        LivingEntity t = TargetTracker.target;
        if (t != null && !list.contains(t)) list.add(t);

        Set<Integer> seen = new HashSet<>();
        for (LivingEntity e : list) {
            if (mc.player.distanceTo(e) > range.value) continue;
            int id = e.getId();
            seen.add(id);
            float hp = e.getHealth() + e.getAbsorptionAmount();
            Float prev = last.put(id, hp);
            if (prev == null) continue;
            float d = prev - hp;
            if (d >= 0.5f) {
                int color = d >= 6f ? 0xFFFFC94D : (d >= 3f ? Draw.ACCENT2 : 0xFFFF8FB8);
                spawn(e, "-" + String.format(Locale.ROOT, "%.1f", d), color, now);
            } else if (heal.value && -d >= 1f) {
                spawn(e, "+" + String.format(Locale.ROOT, "%.1f", -d), 0xFF4ADE80, now);
            }
        }
        last.keySet().retainAll(seen);
    }

    private void spawn(LivingEntity e, String text, int color, long now) {
        ThreadLocalRandom r = ThreadLocalRandom.current();
        pops.add(new Pop(e.getX() + (r.nextDouble() - 0.5) * 0.6, e.getY() + e.getBbHeight() + 0.1,
                e.getZ() + (r.nextDouble() - 0.5) * 0.6, text, color, now));
    }

    @Override
    public void onHud(GuiGraphics g, float pt, Minecraft mc) {
        if (!enabled || pops.isEmpty() || mc.player == null) return;
        if (!mc.options.getCameraType().isFirstPerson()) return;
        Proj.setup(mc, pt);
        long now = System.currentTimeMillis();
        double lifeMs = life.value * 1000.0;
        for (Pop p : pops) {
            double age = (now - p.born()) / lifeMs;
            if (age > 1) continue;
            double[] s = Proj.project(p.x(), p.y() + age * 0.7, p.z());
            if (s == null) continue;
            float a = (float) Math.max(0.0, 1.0 - age * age);
            g.drawString(mc.font, p.text(), (int) s[0] - mc.font.width(p.text()) / 2, (int) s[1],
                    Draw.a(p.color(), a), true);
        }
    }
}
