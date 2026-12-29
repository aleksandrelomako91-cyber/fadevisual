package com.nova.client.module;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.EntityHitResult;

/** Keeps track of the "current target" (what you aim at / hit), shared by Target HUD and Target ESP. */
public final class TargetTracker {
    public static LivingEntity target;
    private static long lastSeen;

    private TargetTracker() {}

    public static void set(LivingEntity e) {
        target = e;
        lastSeen = System.currentTimeMillis();
    }

    public static void update(Minecraft mc) {
        if (mc.player == null || mc.level == null) { target = null; return; }

        if (mc.screen == null
                && mc.hitResult instanceof EntityHitResult hit
                && hit.getEntity() instanceof LivingEntity le
                && le.isAlive()
                && !le.isInvisible()
                && (le instanceof Player || le.getType().getCategory() != MobCategory.MISC)) {
            set(le);
        }

        // optional: nearest player when nothing is under the crosshair
        if (target == null && ModuleManager.targetHud.nearest.value) {
            double r = ModuleManager.targetHud.nearestRange.value;
            double best = r * r;
            Player found = null;
            for (Player p : mc.level.players()) {
                if (p == mc.player || !p.isAlive() || p.isSpectator() || p.isInvisible()) continue;
                double d = mc.player.distanceToSqr(p);
                if (d < best) { best = d; found = p; }
            }
            if (found != null) set(found);
        }

        if (target != null) {
            long hold = (long) (ModuleManager.targetHud.hold.value * 1000.0);
            if (!target.isAlive() || target.isInvisible() || target.isRemoved() || System.currentTimeMillis() - lastSeen > hold) {
                target = null;
            }
        }
    }
}
