package com.nova.client.module;

import com.nova.client.setting.*;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.Attributes;

/**
 * A real game animal that exists only on your client: it walks behind you or sits on your shoulder.
 * The game renders it like any mob, so it costs almost nothing. PetMixin makes it untouchable.
 */
public class Pet extends Module {
    public static Entity entity; // read by the mixins

    private static final int ID = -734201; // server ids are positive, so no clash

    public final ModeSetting kind = add(new ModeSetting("Питомец", 0, "Кот", "Лиса", "Волчонок", "Попугай"));
    public final ModeSetting place = add(new ModeSetting("Где", 0, "На плече", "По земле"));
    public final NumSetting size = add(new NumSetting("Масштаб", 1.0, 0.5, 1.5, 0.1));

    private int made = -1;
    private double px, py, pz;

    public Pet() { super("Питомец", "Зверёк на плече или бегает за тобой", Category.VISUAL); }

    @Override
    public void onTick(Minecraft mc) {
        var p = mc.player;
        if (!enabled || p == null || mc.level == null || p.isSpectator() || p.isInvisible()) { remove(); return; }
        if (entity == null || entity.isRemoved() || entity.level() != mc.level || made != kind.index) {
            remove();
            spawn(mc);
            if (entity == null) return;
        }
        if (!(entity instanceof LivingEntity e)) return;

        boolean shoulder = place.index == 0;
        var scale = e.getAttribute(Attributes.SCALE);
        if (scale != null) {
            double base = switch (kind.index) {
                case 0 -> shoulder ? 0.55 : 0.9;
                case 1 -> shoulder ? 0.5 : 0.85;
                case 2 -> shoulder ? 0.4 : 0.65;
                default -> shoulder ? 0.75 : 1.0;
            };
            scale.setBaseValue(base * size.value);
        }
        if (e instanceof TamableAnimal t) t.setInSittingPose(shoulder);

        float body = p.yBodyRot;
        double yaw = Math.toRadians(body);
        double fx = -Math.sin(yaw), fz = Math.cos(yaw), rx = -Math.cos(yaw), rz = -Math.sin(yaw);
        float face = body;
        double speed = 0;

        if (shoulder) {
            px = p.getX() + rx * 0.36;
            pz = p.getZ() + rz * 0.36;
            py = p.getY() + (p.isCrouching() ? 1.12 : p.isSwimming() || p.isFallFlying() ? 0.45 : 1.40);
        } else {
            double tx = p.getX() + rx * 1.1 - fx * 0.4, tz = p.getZ() + rz * 1.1 - fz * 0.4;
            double dx = tx - px, dz = tz - pz, d = Math.hypot(dx, dz);
            if (d > 10 || Math.abs(p.getY() - py) > 8) {
                px = tx; pz = tz; py = p.getY();
                e.setPos(px, py, pz);
                e.setOldPosAndRot();
            } else {
                if (d > 0.25) {
                    double step = Math.min(d, 0.06 + d * 0.18);
                    px += dx / d * step;
                    pz += dz / d * step;
                    speed = step;
                    face = (float) Math.toDegrees(Math.atan2(-dx, dz));
                }
                py += (ground(mc, px, p.getY(), pz) - py) * 0.5;
            }
        }
        e.setPos(px, py, pz);
        e.setOnGround(true);
        e.setYRot(face);
        e.yBodyRot = face;
        e.yHeadRot = face;
        e.walkAnimation.update((float) Math.min(1.0, speed * 7), 0.4f, 1f); // moves the legs
    }

    /** Top of the first solid block near the player's height, so the pet stays on the ground when you jump. */
    private static double ground(Minecraft mc, double x, double from, double z) {
        BlockPos start = BlockPos.containing(x, from + 1.0, z);
        for (int i = 0; i < 6; i++) {
            BlockPos pos = start.below(i);
            var shape = mc.level.getBlockState(pos).getCollisionShape(mc.level, pos);
            if (!shape.isEmpty()) {
                double top = pos.getY() + shape.max(Direction.Axis.Y);
                if (top <= from + 1.2) return top;
            }
        }
        return from;
    }

    private void spawn(Minecraft mc) {
        EntityType<?> type = switch (kind.index) {
            case 1 -> EntityType.FOX;
            case 2 -> EntityType.WOLF;
            case 3 -> EntityType.PARROT;
            default -> EntityType.CAT;
        };
        Entity e = type.create(mc.level, EntitySpawnReason.LOAD);
        if (e == null) return;
        px = mc.player.getX(); py = mc.player.getY(); pz = mc.player.getZ();
        e.setId(ID);
        e.setPos(px, py, pz);
        e.setOldPosAndRot();
        e.setSilent(true);
        e.setNoGravity(true);
        e.blocksBuilding = false; // never stops you from placing blocks
        if (e instanceof TamableAnimal t) t.setTame(true, false);
        entity = e;
        made = kind.index;
        mc.level.addEntity(e);
    }

    private void remove() {
        if (entity == null) return;
        if (entity.level() instanceof net.minecraft.client.multiplayer.ClientLevel level && !entity.isRemoved())
            level.removeEntity(ID, Entity.RemovalReason.DISCARDED);
        entity = null;
        made = -1;
    }
}
