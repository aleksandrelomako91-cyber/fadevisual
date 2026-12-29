package com.nova.client.module;

import com.nova.client.setting.*;
import com.nova.client.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.particles.*;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.ItemStack;
import java.util.*;

/** WASD, space and mouse buttons. */
public class Keystrokes extends Module {
    public final NumSetting offX = add(new NumSetting("Отступ X", 8, 0, 3000, 1));
    public final NumSetting offY = add(new NumSetting("Отступ Y", 140, 0, 2000, 1));

    public Keystrokes() { super("Клавиши", "Показывает нажатые WASD, пробел и клики", Category.HUD); }

    private void key(GuiGraphics g, Minecraft mc, int x, int y, int w, int h, String label, boolean down) {
        Draw.rrect(g, x, y, x + w, y + h, 8, down ? Draw.a(Draw.ACCENT, 0.9f) : 0xC00B0614);
        g.drawString(mc.font, label, x + (w - mc.font.width(label)) / 2, y + (h - 8) / 2, down ? 0xFFFFFFFF : Draw.DIM, true);
    }

    @Override
    public void onHud(GuiGraphics g, float pt, Minecraft mc) {
        if (!enabled || mc.player == null) return;
        int k = 22, gap = 2, w = k * 3 + gap * 2, h = k * 3 + gap * 3 + 4;
        int x = (int) offX.value, y = (int) offY.value;
        int[] moved = HudDrag.drag(this, x, y, w, h);
        if (moved != null) { offX.set(moved[0]); offY.set(moved[1]); x = (int) offX.value; y = (int) offY.value; }
        HudDrag.hint(g, this, x, y, w, h);
        var o = mc.options;
        key(g, mc, x + k + gap, y, k, k, "W", o.keyUp.isDown());
        key(g, mc, x, y + k + gap, k, k, "A", o.keyLeft.isDown());
        key(g, mc, x + k + gap, y + k + gap, k, k, "S", o.keyDown.isDown());
        key(g, mc, x + (k + gap) * 2, y + k + gap, k, k, "D", o.keyRight.isDown());
        key(g, mc, x, y + (k + gap) * 2, (w - gap) / 2, k, "ЛКМ", o.keyAttack.isDown());
        key(g, mc, x + (w - gap) / 2 + gap, y + (k + gap) * 2, (w - gap) / 2, k, "ПКМ", o.keyUse.isDown());
        key(g, mc, x, y + (k + gap) * 3, w, 10, "", o.keyJump.isDown());
    }
}
