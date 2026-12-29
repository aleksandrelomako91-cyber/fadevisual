package com.nova.client.util;

import net.minecraft.client.gui.GuiGraphics;

import java.util.HashMap;
import java.util.Map;

/** Tiny 5x7 pixel font used for the logo. */
public final class PixelFont {
    private static final Map<Character, String[]> F = new HashMap<>();

    static {
        F.put('A', new String[]{" ### ", "#   #", "#   #", "#####", "#   #", "#   #", "#   #"});
        F.put('D', new String[]{"#### ", "#   #", "#   #", "#   #", "#   #", "#   #", "#### "});
        F.put('E', new String[]{"#####", "#    ", "#    ", "#### ", "#    ", "#    ", "#####"});
        F.put('F', new String[]{"#####", "#    ", "#    ", "#### ", "#    ", "#    ", "#    "});
        F.put('I', new String[]{"#####", "  #  ", "  #  ", "  #  ", "  #  ", "  #  ", "#####"});
        F.put('L', new String[]{"#    ", "#    ", "#    ", "#    ", "#    ", "#    ", "#####"});
        F.put('S', new String[]{" ####", "#    ", "#    ", " ### ", "    #", "    #", "#### "});
        F.put('U', new String[]{"#   #", "#   #", "#   #", "#   #", "#   #", "#   #", " ### "});
        F.put('V', new String[]{"#   #", "#   #", "#   #", "#   #", "#   #", " # # ", "  #  "});
    }

    private PixelFont() {}

    public static int width(String s, int sc) {
        int w = 0;
        for (char c : s.toCharArray()) w += (c == ' ' ? 3 : 6) * sc;
        return Math.max(0, w - sc);
    }

    public static void draw(GuiGraphics g, String s, int x, int y, int sc, int topColor, int botColor) {
        for (int pass = 0; pass < 3; pass++) {
            int cx = x;
            for (char ch : s.toCharArray()) {
                String[] pat = F.get(ch);
                if (pat == null) { cx += 3 * sc; continue; }
                for (int r = 0; r < 7; r++)
                    for (int c = 0; c < 5; c++) {
                        if (pat[r].charAt(c) != '#') continue;
                        int px = cx + c * sc, py = y + r * sc;
                        if (pass == 0) g.fill(px - 1, py - 1, px + sc + 1, py + sc + 1, Draw.a(topColor, 0.14f));
                        else if (pass == 1) g.fill(px + 1, py + 1, px + sc + 1, py + sc + 1, 0xA0000000);
                        else g.fill(px, py, px + sc, py + sc, Draw.lerpColor(topColor, botColor, r / 6f));
                    }
                cx += 6 * sc;
            }
        }
    }
}
