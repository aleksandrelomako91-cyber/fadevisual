package com.nova.client.util;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/** Projects world coordinates to GUI-scaled screen coordinates (wall collision of the third-person camera is ignored). */
public final class Proj {
    private static double cx, cy, cz, fx, fy, fz, rx, ry, rz, ux, uy, uz, tanHalf, aspect;
    private static int sw, sh;

    private Proj() {}

    public static void setup(Minecraft mc, float pt) {
        Player p = mc.player;
        Vec3 eye = p.getEyePosition(pt);
        cx = eye.x; cy = eye.y; cz = eye.z;

        double yaw = Math.toRadians(p.getViewYRot(pt));
        double pitch = Math.toRadians(p.getViewXRot(pt));
        double cp = Math.cos(pitch), sp = Math.sin(pitch), cyw = Math.cos(yaw), syw = Math.sin(yaw);

        fx = -syw * cp; fy = -sp; fz = cyw * cp;
        rx = -cyw; ry = 0; rz = -syw;
        var view = mc.options.getCameraType();
        if (!view.isFirstPerson()) {
            if (view.isMirrored()) { fx = -fx; fy = -fy; fz = -fz; rx = -rx; rz = -rz; }
            cx -= fx * 4; cy -= fy * 4; cz -= fz * 4;
        }
        ux = ry * fz - rz * fy;
        uy = rz * fx - rx * fz;
        uz = rx * fy - ry * fx;

        // the game widens FOV while sprinting, flying or with Speed: repeat that here
        double mod = p instanceof net.minecraft.client.player.LocalPlayer lp && lp.getAbilities().flying ? 1.1 : 1.0;
        double walk = mc.player.getAbilities().getWalkingSpeed();
        if (walk > 0) mod *= (mc.player.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED) / walk + 1.0) / 2.0;
        mod = 1.0 + (mod - 1.0) * mc.options.fovEffectScale().get();
        double fov = mc.options.fov().get() * mod;
        tanHalf = Math.tan(Math.toRadians(fov) / 2.0);
        sw = mc.getWindow().getGuiScaledWidth();
        sh = mc.getWindow().getGuiScaledHeight();
        aspect = (double) sw / (double) sh;
    }

    /** @return {screenX, screenY} or null if the point is behind the camera */
    public static double[] project(double x, double y, double z) {
        double dx = x - cx, dy = y - cy, dz = z - cz;
        double zz = dx * fx + dy * fy + dz * fz;
        if (zz < 0.05) return null;
        double xx = dx * rx + dy * ry + dz * rz;
        double yy = dx * ux + dy * uy + dz * uz;
        double sx = sw / 2.0 + (xx / zz) / (tanHalf * aspect) * (sw / 2.0);
        double sy = sh / 2.0 - (yy / zz) / tanHalf * (sh / 2.0);
        return new double[]{sx, sy, zz};
    }

    /** Size of one block in GUI pixels at depth zz. */
    public static double pxPerBlock(double zz) {
        return (sh / 2.0) / (tanHalf * zz);
    }
}
