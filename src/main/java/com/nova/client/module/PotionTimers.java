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

/** Active potion effects with time left. */
public class PotionTimers extends Module {
    public final NumSetting offX = add(new NumSetting("Отступ X", 8, 0, 3000, 1));
    public final NumSetting offY = add(new NumSetting("Отступ Y", 80, 0, 2000, 1));

    public PotionTimers() { super("Таймер зелий", "Список эффектов и сколько им осталось", Category.HUD); }

    private static final String[] ROMAN = {"", "", " II", " III", " IV", " V"};

    @Override
    public void onHud(GuiGraphics g, float pt, Minecraft mc) {
        if (!enabled || mc.player == null) return;
        List<String> lines = new ArrayList<>();
        List<Integer> cols = new ArrayList<>();
        int tw = 60;
        for (MobEffectInstance e : mc.player.getActiveEffects()) {
            int lvl = e.getAmplifier() + 1;
            String t = e.isInfiniteDuration() ? "∞" : String.format("%d:%02d", e.getDuration() / 1200, e.getDuration() / 20 % 60);
            String s = e.getEffect().value().getDisplayName().getString() + (lvl < ROMAN.length ? ROMAN[lvl] : " " + lvl) + "  " + t;
            lines.add(s);
            cols.add(e.getEffect().value().isBeneficial() ? Draw.ACCENT2 : 0xFFFF8FB8);
            tw = Math.max(tw, mc.font.width(s));
        }
        int w = tw + 14, h = Math.max(1, lines.size()) * 11 + 9;
        int x = (int) offX.value, y = (int) offY.value;
        int[] moved = HudDrag.drag(this, x, y, w, h);
        if (moved != null) { offX.set(moved[0]); offY.set(moved[1]); x = (int) offX.value; y = (int) offY.value; }
        HudDrag.hint(g, this, x, y, w, h);
        if (lines.isEmpty()) return;
        Draw.rrect(g, x - 1, y - 1, x + w + 1, y + h + 1, 11, Draw.a(Draw.ACCENT, 0.45f));
        Draw.rrect(g, x, y, x + w, y + h, 10, 0xF00B0614);
        for (int i = 0; i < lines.size(); i++) g.drawString(mc.font, lines.get(i), x + 7, y + 6 + i * 11, cols.get(i), true);
    }
}
