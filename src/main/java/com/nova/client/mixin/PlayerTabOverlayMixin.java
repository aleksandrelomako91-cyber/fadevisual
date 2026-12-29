package com.nova.client.mixin;

import com.nova.client.module.ModuleManager;
import com.nova.client.module.TabNick;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.PlayerTabOverlay;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerTabOverlay.class)
public abstract class PlayerTabOverlayMixin {
    /** require = 0: if this method changes in a future version the game still starts, the effect is just skipped. */
    @Inject(method = "getNameForDisplay", at = @At("RETURN"), cancellable = true, require = 0)
    private void akuma$tabName(PlayerInfo info, CallbackInfoReturnable<Component> cir) {
        TabNick m = ModuleManager.tabNick;
        if (m == null || !m.enabled || !m.purple.value) return;

        Component base = cir.getReturnValue();
        if (base == null) return;
        String text = base.getString();
        String me = Minecraft.getInstance().getUser().getName();
        boolean mine = text.contains(me);
        if (!mine && !m.everyone.value) return;

        MutableComponent out = Component.literal(text).withStyle(Style.EMPTY.withColor(0xA855F7));
        if (mine && m.tag.value) {
            out.append(Component.literal(" Fade").withStyle(Style.EMPTY.withColor(0xE9D5FF).withBold(true)));
        }
        cir.setReturnValue(out);
    }
}
