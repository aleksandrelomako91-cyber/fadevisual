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

/** Armor + held item with durability, draggable. */
public class ArmorHud extends Module {
    public final BoolSetting hand = add(new BoolSetting("Предмет в руке", true));
    public final NumSetting offX = add(new NumSetting("Отступ X", 8, 0, 3000, 1));
    public final NumSetting offY = add(new NumSetting("Отступ Y", 40, 0, 2000, 1));

    public ArmorHud() { super("Броня HUD", "Броня и прочность на экране", Category.HUD); }

    @Override
    public void onHud(GuiGraphics g, float pt, Minecraft mc) {
        if (!enabled || mc.player == null) return;
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.MAINHAND};
        int n = hand.value ? 5 : 4, w = n * 20 + 6, h = 26;
        int x = (int) offX.value, y = (int) offY.value;
        int[] moved = HudDrag.drag(this, x, y, w, h);
        if (moved != null) { offX.set(moved[0]); offY.set(moved[1]); x = (int) offX.value; y = (int) offY.value; }
        HudDrag.hint(g, this, x, y, w, h);
        Draw.rrect(g, x - 1, y - 1, x + w + 1, y + h + 1, 11, Draw.a(Draw.ACCENT, 0.45f));
        Draw.rrect(g, x, y, x + w, y + h, 10, 0xF00B0614);
        for (int i = 0; i < n; i++) {
            ItemStack s = mc.player.getItemBySlot(slots[i]);
            if (s.isEmpty()) continue;
            g.renderItem(s, x + 5 + i * 20, y + 5);
            g.renderItemDecorations(mc.font, s, x + 5 + i * 20, y + 5);
        }
    }
}
