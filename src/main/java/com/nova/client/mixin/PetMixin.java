package com.nova.client.mixin;

import com.nova.client.module.Pet;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The pet cannot be aimed at, attacked or bumped into, so nothing about it is ever sent to the server. */
@Mixin(LivingEntity.class)
public class PetMixin {
    @Inject(method = "isPickable", at = @At("HEAD"), cancellable = true)
    private void fade$noPick(CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this == Pet.entity) cir.setReturnValue(false);
    }

    @Inject(method = "doPush", at = @At("HEAD"), cancellable = true)
    private void fade$noPush(Entity other, CallbackInfo ci) {
        if ((Object) this == Pet.entity) ci.cancel();
    }
}
