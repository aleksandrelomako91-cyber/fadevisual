package com.nova.client.mixin;

import com.nova.client.module.FpsPlus;
import com.nova.client.module.ModuleManager;
import com.nova.client.module.Pet;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Far mobs and items are not drawn. Players are always drawn. */
@Mixin(EntityRenderDispatcher.class)
public class CullMixin {
    @Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true, require = 0)
    private void fade$cull(Entity e, Frustum frustum, double x, double y, double z, CallbackInfoReturnable<Boolean> cir) {
        FpsPlus f = ModuleManager.fpsPlus;
        if (f == null || !f.enabled || !f.cull.value || e instanceof Player || e == Pet.entity) return;
        double d = f.cullDist.value;
        if (e.distanceToSqr(x, y, z) > d * d) cir.setReturnValue(false);
    }
}
