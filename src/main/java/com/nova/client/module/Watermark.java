package com.nova.client.module;

import com.nova.client.setting.BoolSetting;
import com.nova.client.setting.NumSetting;
import com.nova.client.util.FrameCounter;
import com.nova.client.util.HudDrag;
import com.nova.client.util.Ui;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

/** Small pill in the corner: logo, client name, FPS and ping. */
public class Watermark extends Module {
    public final BoolSetting showFps = add(new BoolSetting("FPS", true));
    public final BoolSetting showPing = add(new BoolSetting("Пинг", true));
    public final NumSetting offX = add(new NumSetting("Отступ X", 8, 0, 2000, 1));
    public final NumSetting offY = add(new NumSetting("Отступ Y", 8, 0, 1200, 1));

    public Watermark() {
        super("Водяной знак", "Плашка с названием, FPS и пингом", Category.HUD);
        enabled = true;
    }

    @Override
    public void onHud(GuiGraphics g, float pt, Minecraft mc) {
        if (!enabled || mc.player == null) return;

        int ping = 0;
        var conn = mc.getConnection();
        if (conn != null) {
            var info = conn.getPlayerInfo(mc.player.getUUID());
            if (info != null) ping = info.getLatency();
        }

        // texture: 1024x212 with everything, narrower when FPS or ping is switched off
        int texW = showFps.value ? (showPing.value ? 1024 : 817) : (showPing.value ? 829 : 621);
        float k = 250f / 1024f;
        int w = Math.round(texW * k), h = Math.round(212 * k);
        int x = (int) offX.value, y = (int) offY.value;
        int[] moved = HudDrag.drag(this, x, y, w, h);
        if (moved != null) {
            offX.set(moved[0]);
            offY.set(moved[1]);
            x = (int) offX.value;
            y = (int) offY.value;
        }
        HudDrag.hint(g, this, x, y, w, h);

        g.pose().pushMatrix();
        g.pose().translate(x, y);
        g.pose().scale(k, k);
        Ui.tex(g, "wm_" + (showFps.value ? 1 : 0) + (showPing.value ? 1 : 0), 0, 0, texW, 212);
        if (showFps.value) number(g, String.valueOf(FrameCounter.fps), 638, 141, 0xFF9B22EE);
        if (showPing.value) number(g, String.valueOf(ping), showFps.value ? 832 : 637, 140, 0xFFF1ECF8);
        g.pose().popMatrix();
    }

    /** Right-aligned digits in the gap of the art; shrinks when there are three or more. */
    private static void number(GuiGraphics g, String v, float right, float base, int color) {
        float size = 47;
        while (size > 24 && Ui.width(v, size, true) > 76) size--;
        Ui.text(g, v, right - Ui.width(v, size, true), base, size, color, true);
    }
}
