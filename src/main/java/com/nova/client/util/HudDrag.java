package com.nova.client.util;

import com.nova.client.Config;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.ChatScreen;
import org.lwjgl.glfw.GLFW;

/** Open the chat and drag HUD elements with the left mouse button. */
public final class HudDrag {
    public static boolean chat;
    private static boolean left, pressed, prevLeft;
    private static int mx, my, offX, offY;
    private static Object active;

    private HudDrag() {}

    /** Call once per rendered frame before the HUD modules are drawn. */
    public static void frame(Minecraft mc) {
        chat = mc.screen instanceof ChatScreen;
        long win = GLFW.glfwGetCurrentContext();
        left = chat && win != 0L && GLFW.glfwGetMouseButton(win, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        pressed = left && !prevLeft;
        prevLeft = left;

        if (chat && win != 0L) {
            double[] cx = new double[1], cy = new double[1];
            int[] ww = new int[1], wh = new int[1];
            GLFW.glfwGetCursorPos(win, cx, cy);
            GLFW.glfwGetWindowSize(win, ww, wh);
            if (ww[0] > 0 && wh[0] > 0) {
                mx = (int) (cx[0] * mc.getWindow().getGuiScaledWidth() / ww[0]);
                my = (int) (cy[0] * mc.getWindow().getGuiScaledHeight() / wh[0]);
            }
        }
        if (!left && active != null) {
            active = null;
            Config.save();
        }
    }

    /** @return the new top-left {x, y} while this element is being dragged, otherwise null. */
    public static int[] drag(Object id, int x, int y, int w, int h) {
        if (!chat) return null;
        if (pressed && active == null && mx >= x && mx < x + w && my >= y && my < y + h) {
            active = id;
            offX = mx - x;
            offY = my - y;
        }
        if (active == id && left) return new int[]{mx - offX, my - offY};
        return null;
    }

    /** Thin frame around a draggable element, visible only while the chat is open. */
    public static void hint(GuiGraphics g, Object id, int x, int y, int w, int h) {
        if (!chat) return;
        int c = Draw.a(active == id ? Draw.ACCENT2 : Draw.ACCENT, 0.9f);
        g.fill(x - 2, y - 2, x + w + 2, y - 1, c);
        g.fill(x - 2, y + h + 1, x + w + 2, y + h + 2, c);
        g.fill(x - 2, y - 2, x - 1, y + h + 2, c);
        g.fill(x + w + 1, y - 2, x + w + 2, y + h + 2, c);
    }
}
