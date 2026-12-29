package com.nova.client.module;

import com.nova.client.setting.NumSetting;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

/** Hold C to zoom in (lowers FOV), release to go back. */
public class Zoom extends Module {
    public final NumSetting fov = add(new NumSetting("FOV при зуме", 30, 30, 70, 1));

    private boolean zooming;
    private int orig = -1;

    public Zoom() {
        super("Зум", "Зажми C: приближение, отпусти: назад", Category.VISUAL);
    }

    @Override
    public void onTick(Minecraft mc) {
        if (!enabled || mc.player == null || mc.screen != null) {
            restore(mc);
            return;
        }
        long win = GLFW.glfwGetCurrentContext();
        boolean down = GLFW.glfwGetKey(win, GLFW.GLFW_KEY_C) == GLFW.GLFW_PRESS;
        if (down) {
            if (!zooming) {
                orig = mc.options.fov().get();
                zooming = true;
            }
            mc.options.fov().set((int) fov.value);
        } else {
            restore(mc);
        }
    }

    private void restore(Minecraft mc) {
        if (zooming) {
            zooming = false;
            if (orig > 0 && mc.options != null) mc.options.fov().set(orig);
        }
    }

    public void shutdown(Minecraft mc) {
        restore(mc);
    }
}
