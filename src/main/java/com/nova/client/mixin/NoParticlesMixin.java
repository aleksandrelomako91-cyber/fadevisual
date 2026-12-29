package com.nova.client.mixin;

import com.nova.client.module.FpsPlus;
import com.nova.client.module.ModuleManager;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ParticleEngine.class)
public class NoParticlesMixin {
    @Inject(method = "add", at = @At("HEAD"), cancellable = true, require = 0)
    private void fade$skip(Particle particle, CallbackInfo ci) {
        FpsPlus f = ModuleManager.fpsPlus;
        if (f != null && f.enabled && f.noParticles.value) ci.cancel();
    }
}
