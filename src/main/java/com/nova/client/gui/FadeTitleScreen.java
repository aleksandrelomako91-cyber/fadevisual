package com.nova.client.gui;

import com.nova.client.account.AccountScreen;
import com.nova.client.account.Accounts;
import com.nova.client.util.Ui;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

/** Main menu exactly like the FadeVisual design (1672x941 canvas stretched to the window). */
public class FadeTitleScreen extends Screen {
    private static final int[][] BUTTONS = {{81, 396, 458, 97}, {81, 516, 458, 86}, {81, 618, 459, 85}, {81, 719, 458, 85}};

    private int selected = 0;
    private boolean prevLeft = true;

    public FadeTitleScreen() {
        super(Component.literal("FadeVisual"));
    }

    @Override
    public boolean shouldCloseOnEsc() { return false; }

    @Override
    public boolean isPauseScreen() { return false; }

    private void act(int i) {
        Minecraft mc = Minecraft.getInstance();
        switch (i) {
            case 0 -> mc.setScreen(new SelectWorldScreen(this));
            case 1 -> mc.setScreen(new JoinMultiplayerScreen(this));
            case 2 -> mc.setScreen(new OptionsScreen(this, mc.options));
            default -> mc.stop();
        }
    }

    private static boolean in(float mx, float my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    @Override
    public void render(GuiGraphics g, int rawX, int rawY, float pt) {
        long win = GLFW.glfwGetCurrentContext();
        boolean left = GLFW.glfwGetMouseButton(win, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        boolean pressed = left && !prevLeft;
        prevLeft = left;

        float sx = width / 1672f, sy = height / 941f;
        float mx = rawX / sx, my = rawY / sy;
        g.pose().pushMatrix();
        g.pose().scale(sx, sy);
        Ui.tex(g, "fv_title", 0, 0, 1672, 941);

        int click = -1;
        for (int i = 0; i < BUTTONS.length; i++) {
            int[] b = BUTTONS[i];
            boolean hov = in(mx, my, b[0], b[1], b[2], b[3]);
            if (hov) selected = i;
            if (hov && pressed) click = i;
        }
        for (int i = 0; i < BUTTONS.length; i++) {
            int[] b = BUTTONS[i];
            Ui.tex(g, "btn" + i + "_" + (i == selected ? 1 : 0), b[0], b[1], b[2], b[3]);
        }
        Ui.text(g, Accounts.current(), 1455, 114, 20, 0xFFF3E9FF, false);
        g.pose().popMatrix();

        boolean account = pressed && (in(mx, my, 1367, 77, 253, 84) || in(mx, my, 1385, 872, 240, 36));
        if (account) Minecraft.getInstance().setScreen(new AccountScreen());
        else if (click >= 0) act(click);
    }
}
