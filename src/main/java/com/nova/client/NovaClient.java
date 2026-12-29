package com.nova.client;

import com.nova.client.gui.FadeTitleScreen;
import com.nova.client.gui.ClickGuiScreen;
import com.nova.client.module.Crosshair;
import com.nova.client.module.Module;
import com.nova.client.module.ModuleManager;
import com.nova.client.module.TargetTracker;
import com.nova.client.util.FrameCounter;
import com.nova.client.util.HudDrag;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import com.nova.client.util.WingsLayer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.TitleScreen;
import org.lwjgl.glfw.GLFW;

public class NovaClient implements ClientModInitializer {
    private boolean rshiftDown;

    @Override
    public void onInitializeClient() {
        ModuleManager.init();
        Config.load();

        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((type, renderer, helper, context) -> {
            if (renderer instanceof AvatarRenderer<?> avatar) helper.register(new WingsLayer(avatar));
        });

        ClientTickEvents.END_CLIENT_TICK.register(this::tick);

        // fires at the moment you attack, so hit and kill effects do not depend on the server's answer
        AttackEntityCallback.EVENT.register((player, level, hand, entity, hitResult) -> {
            if (player == Minecraft.getInstance().player && entity instanceof LivingEntity target) {
                ModuleManager.hitEffects.onAttack(target);
                ModuleManager.killEffect.onAttack(target);
            }
            return InteractionResult.PASS;
        });
        HudRenderCallback.EVENT.register((graphics, delta) ->
                hud(graphics, delta.getGameTimeDeltaPartialTick(true)));
        HudElementRegistry.replaceElement(VanillaHudElements.CROSSHAIR, original -> (graphics, delta) -> {
            Crosshair c = ModuleManager.crosshair;
            if (!c.enabled) original.render(graphics, delta);
            else c.draw(graphics, Minecraft.getInstance());
        });
        ClientLifecycleEvents.CLIENT_STOPPING.register(mc -> {
            ModuleManager.fpsBoost.shutdown(mc);
            ModuleManager.zoom.shutdown(mc);
            Config.save();
        });
    }

    private void tick(Minecraft mc) {
        handleMenuKey(mc);
        if (ModuleManager.titleMenu.enabled && mc.screen instanceof TitleScreen) mc.setScreen(new FadeTitleScreen());
        TargetTracker.update(mc);
        for (Module m : ModuleManager.all()) m.onTick(mc);
    }

    private void hud(GuiGraphics g, float partialTick) {
        FrameCounter.frame();
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.options.hideGui) return;
        HudDrag.frame(mc);
        for (Module m : ModuleManager.all()) m.onHud(g, partialTick, mc);
    }

    /** Right Shift opens / closes the menu. Polled through GLFW, so no key-mapping API is needed. */
    private void handleMenuKey(Minecraft mc) {
        long win = GLFW.glfwGetCurrentContext();
        if (win == 0L) return;
        boolean down = GLFW.glfwGetKey(win, GLFW.GLFW_KEY_RIGHT_SHIFT) == GLFW.GLFW_PRESS;
        if (down && !rshiftDown) {
            if (mc.screen == null && mc.level != null) {
                mc.setScreen(new ClickGuiScreen());
            } else if (mc.screen instanceof ClickGuiScreen && !ClickGuiScreen.typing) {
                mc.screen.onClose();
            }
        }
        rshiftDown = down;
    }
}
