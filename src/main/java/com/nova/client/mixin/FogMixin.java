package com.nova.client.mixin;

import com.nova.client.module.Fog;
import com.nova.client.module.FpsPlus;
import com.nova.client.module.ModuleManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.fog.FogRenderer;
import net.minecraft.world.effect.MobEffects;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.nio.ByteBuffer;

/** updateBuffer(buffer, pos, color, envStart, envEnd, renderStart, renderEnd, skyEnd, cloudEnd) */
@Mixin(FogRenderer.class)
public class FogMixin {
    /** Under water, in lava or blinded the game's own fog always stays. */
    private static boolean fade$allowed() {
        var p = Minecraft.getInstance().player;
        return p != null && !p.isUnderWater() && !p.isInLava()
                && !p.hasEffect(MobEffects.BLINDNESS) && !p.hasEffect(MobEffects.DARKNESS);
    }

    private static Fog fade$fog() {
        Fog f = ModuleManager.fog;
        return f != null && f.enabled && fade$allowed() ? f : null;
    }

    private static boolean fade$clear() {
        FpsPlus f = ModuleManager.fpsPlus;
        return f != null && f.enabled && f.noFog.value && fade$fog() == null && fade$allowed();
    }

    @Inject(method = "updateBuffer", at = @At("HEAD"), require = 0)
    private void fade$color(ByteBuffer buffer, int pos, Vector4f color, float a, float b, float c, float d, float e, float f,
                            CallbackInfo ci) {
        Fog fog = fade$fog();
        if (fog == null) return;
        int rgb = fog.rgb();
        color.set(((rgb >> 16) & 255) / 255f, ((rgb >> 8) & 255) / 255f, (rgb & 255) / 255f, color.w);
    }

    @ModifyVariable(method = "updateBuffer", at = @At("HEAD"), argsOnly = true, ordinal = 0, require = 0)
    private float fade$envStart(float v) {
        Fog f = fade$fog();
        return f != null ? (float) f.distance.value * 0.15f : fade$clear() ? 1.0e7f : v;
    }

    @ModifyVariable(method = "updateBuffer", at = @At("HEAD"), argsOnly = true, ordinal = 1, require = 0)
    private float fade$envEnd(float v) {
        Fog f = fade$fog();
        return f != null ? (float) f.distance.value : fade$clear() ? 1.0e7f : v;
    }

    @ModifyVariable(method = "updateBuffer", at = @At("HEAD"), argsOnly = true, ordinal = 2, require = 0)
    private float fade$renderStart(float v) {
        return fade$clear() ? 1.0e7f : v;
    }

    @ModifyVariable(method = "updateBuffer", at = @At("HEAD"), argsOnly = true, ordinal = 3, require = 0)
    private float fade$renderEnd(float v) {
        return fade$clear() ? 1.0e7f : v;
    }

    @ModifyVariable(method = "updateBuffer", at = @At("HEAD"), argsOnly = true, ordinal = 4, require = 0)
    private float fade$skyEnd(float v) {
        Fog f = fade$fog();
        return f != null && f.sky.value ? (float) f.distance.value : v;
    }
}
