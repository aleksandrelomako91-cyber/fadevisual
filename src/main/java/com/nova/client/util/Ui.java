package com.nova.client.util;

import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;

/** Textures and smooth Inter text for the FadeVisual design. */
public final class Ui {
    private static final String CHARS = " !\"#$%&'()*+,-./0123456789:;<=>?@ABCDEFGHIJKLMNOPQRSTUVWXYZ[\\]^_`abcdefghijklmnopqrstuvwxyz{|}~\u0410\u0411\u0412\u0413\u0414\u0415\u0416\u0417\u0418\u0419\u041a\u041b\u041c\u041d\u041e\u041f\u0420\u0421\u0422\u0423\u0424\u0425\u0426\u0427\u0428\u0429\u042a\u042b\u042c\u042d\u042e\u042f\u0430\u0431\u0432\u0433\u0434\u0435\u0436\u0437\u0438\u0439\u043a\u043b\u043c\u043d\u043e\u043f\u0440\u0441\u0442\u0443\u0444\u0445\u0446\u0447\u0448\u0449\u044a\u044b\u044c\u044d\u044e\u044f\u0401\u0451\u00b0\u2022\u2026\u2014\u2013\u00ab\u00bb\u2116\u00d7";
    private static final int[] ADV_R = {13,15,24,31,31,48,31,15,18,18,25,32,15,22,15,18,31,20,30,30,32,30,30,27,30,30,15,15,32,32,32,25,47,34,32,35,35,29,28,36,36,13,28,33,27,44,36,37,31,37,31,31,31,36,34,48,34,33,31,18,18,18,23,22,16,27,30,28,30,28,18,30,29,12,12,27,12,43,29,29,30,30,19,26,16,29,28,40,27,28,27,21,17,21,32,34,31,32,28,40,29,48,30,36,36,33,36,44,36,37,36,31,35,31,31,40,34,35,34,46,47,39,43,31,35,49,31,27,29,27,21,31,28,40,24,29,29,27,28,38,29,29,29,30,28,23,28,35,27,30,28,40,41,31,36,27,27,41,27,29,28,22,26,44,48,24,29,29,53,32};
    private static final int[] ADV_B = {12,15,25,31,31,48,32,16,18,18,26,32,15,22,15,18,32,20,30,31,32,30,31,28,31,31,15,16,32,32,32,26,48,35,32,35,35,29,28,36,36,13,28,34,27,44,36,37,31,37,31,31,32,35,35,49,35,34,31,18,18,18,23,23,17,28,30,28,30,28,19,30,29,13,13,27,13,43,29,29,30,30,19,26,17,29,28,40,27,28,27,22,17,22,32,35,31,32,28,41,29,50,31,36,36,34,36,44,36,37,36,31,35,32,32,40,35,36,34,47,48,40,44,32,35,50,31,28,29,28,21,31,28,41,25,29,29,27,29,38,29,29,29,30,28,24,28,36,27,31,28,41,42,32,38,28,28,41,27,29,28,22,24,46,48,24,30,30,53,32};
    private static final int ROWS = 11;

    private Ui() {}

    /** Whole texture from textures/gui, stretched to w x h, multiplied by color. */
    public static void tex(GuiGraphics g, String name, float x, float y, int w, int h, int color) {
        var id = VanillaHudElements.CROSSHAIR.withPath("textures/gui/" + name + ".png");
        g.pose().pushMatrix();
        g.pose().translate(x, y);
        g.blit(RenderPipelines.GUI_TEXTURED, id, 0, 0, 0f, 0f, w, h, 256, 256, 256, 256, color);
        g.pose().popMatrix();
    }

    public static void tex(GuiGraphics g, String name, float x, float y, int w, int h) {
        tex(g, name, x, y, w, h, 0xFFFFFFFF);
    }

    /** 9-slice for rounded boxes: texture is size x size, corner c. */
    public static void box(GuiGraphics g, String name, int x, int y, int w, int h, int size, int c) {
        var id = VanillaHudElements.CROSSHAIR.withPath("textures/gui/" + name + ".png");
        c = Math.min(c, Math.min(w, h) / 2);
        int[] dx = {x, x + c, x + w - c}, dw = {c, w - 2 * c, c};
        int[] dy = {y, y + c, y + h - c}, dh = {c, h - 2 * c, c};
        int[] s = {0, c, size - c}, sl = {c, size - 2 * c, c};
        for (int i = 0; i < 3; i++)
            for (int j = 0; j < 3; j++)
                if (dw[i] > 0 && dh[j] > 0)
                    g.blit(RenderPipelines.GUI_TEXTURED, id, dx[i], dy[j], s[i], s[j], dw[i], dh[j], sl[i], sl[j], size, size);
    }

    public static float width(String s, float size, boolean bold) {
        int[] adv = bold ? ADV_B : ADV_R;
        int sum = 0;
        for (int i = 0; i < s.length(); i++) {
            int k = CHARS.indexOf(s.charAt(i));
            sum += adv[k < 0 ? 0 : k];
        }
        return sum * size / 48f;
    }

    /** y is the baseline. */
    public static void text(GuiGraphics g, String s, float x, float y, float size, int color, boolean bold) {
        int[] adv = bold ? ADV_B : ADV_R;
        var id = VanillaHudElements.CROSSHAIR.withPath("textures/gui/" + (bold ? "font_b" : "font_r") + ".png");
        float k = size / 48f;
        g.pose().pushMatrix();
        g.pose().translate(x, y);
        g.pose().scale(k, k);
        int cx = 0;
        for (int i = 0; i < s.length(); i++) {
            int n = CHARS.indexOf(s.charAt(i));
            if (n < 0) n = 0;
            g.blit(RenderPipelines.GUI_TEXTURED, id, cx - 3, -50, (n % 16) * 64, (n / 16) * 64, 64, 64, 64, 64, 1024, ROWS * 64, color);
            cx += adv[n];
        }
        g.pose().popMatrix();
    }
}
