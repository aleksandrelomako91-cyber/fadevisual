package com.nova.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.nova.client.module.Hands;
import com.nova.client.module.ModuleManager;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemInHandRenderer.class)
public class HandsMixin {
    @Inject(method = "renderHandsWithItems", at = @At("HEAD"))
    private void fade$pre(float pt, PoseStack pose, SubmitNodeCollector nodes, LocalPlayer player, int light, CallbackInfo ci) {
        pose.pushPose();
        Hands h = ModuleManager.hands;
        if (h == null || !h.enabled) return;
        pose.translate(h.x.value, h.y.value, h.z.value);
        float s = (float) h.scale.value;
        pose.scale(s, s, s);
        pose.mulPose(Axis.ZP.rotationDegrees((float) h.tilt.value));
        float a = player.getAttackAnim(pt);
        if (a > 0f) {
            float sw = (float) Math.sin(a * Math.PI);
            switch (h.punch.index) {
                case 1 -> pose.translate(0, 0, -0.35 * sw);
                case 2 -> pose.mulPose(Axis.ZP.rotationDegrees(-70f * sw));
                case 3 -> pose.translate(0, -0.08 * sw, -0.1 * sw);
                default -> { }
            }
        }
    }

    @Inject(method = "renderHandsWithItems", at = @At("RETURN"))
    private void fade$post(float pt, PoseStack pose, SubmitNodeCollector nodes, LocalPlayer player, int light, CallbackInfo ci) {
        pose.popPose();
    }
}
