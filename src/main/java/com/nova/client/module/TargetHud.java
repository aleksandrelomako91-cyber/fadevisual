package com.nova.client.module;

import com.nova.client.setting.BoolSetting;
import com.nova.client.setting.NumSetting;
import com.nova.client.util.Draw;
import com.nova.client.util.HudDrag;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import java.util.Arrays;
import java.util.Locale;

public class TargetHud extends Module {
    public final NumSetting hold = add(new NumSetting("Показ (с)", 3, 1, 10, 1));
    public final NumSetting offX = add(new NumSetting("Сдвиг X", 30, -1000, 1000, 1));
    public final NumSetting offY = add(new NumSetting("Сдвиг Y", 10, -600, 600, 1));
    public final BoolSetting nearest = add(new BoolSetting("Ближайший", false));
    public final NumSetting nearestRange = add(new NumSetting("Радиус поиска", 8, 3, 20, 1));
    public final BoolSetting showFace = add(new BoolSetting("Лицо игрока", true));
    public final BoolSetting showArmor = add(new BoolSetting("Броня", true));

    private static final EquipmentSlot[] SLOTS =
            {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

    private float anim, shownHp, hp, max = 20f, abs, dist;
    private String name = "";
    private AbstractClientPlayer face;
    private LivingEntity lastEntity;
    private final ItemStack[] items = new ItemStack[5];
    private final boolean[] had = new boolean[5];
    private final float[] flash = new float[5];
    private long lastNs = System.nanoTime();

    public TargetHud() {
        super("Таргет HUD", "Лицо, имя, здоровье, броня цели. Открой чат и перетащи мышью", Category.HUD);
        Arrays.fill(items, ItemStack.EMPTY);
    }

    private void track(int i, ItemStack s) {
        if (!s.isEmpty()) {
            items[i] = s.copy();
            had[i] = true;
            flash[i] = 0f;
        } else {
            if (had[i] && i < 4) flash[i] = 1f;   // armor piece broke / was taken off
            had[i] = false;
            items[i] = ItemStack.EMPTY;
        }
    }

    @Override
    public void onHud(GuiGraphics g, float pt, Minecraft mc) {
        if (!enabled || mc.player == null) return;

        long ns = System.nanoTime();
        float dt = Math.min(0.1f, (ns - lastNs) / 1e9f);
        lastNs = ns;

        LivingEntity t = TargetTracker.target;
        boolean preview = HudDrag.chat && t == null;   // placeholder so the HUD can be placed
        if (t != null) {
            if (t != lastEntity) {
                Arrays.fill(had, false);
                Arrays.fill(flash, 0f);
                Arrays.fill(items, ItemStack.EMPTY);
                lastEntity = t;
            }
            name = t.getName().getString();
            hp = t.getHealth();
            max = Math.max(1f, t.getMaxHealth());
            abs = t.getAbsorptionAmount();
            dist = mc.player.distanceTo(t);
            face = t instanceof AbstractClientPlayer p ? p : null;
            for (int i = 0; i < 4; i++) track(i, t.getItemBySlot(SLOTS[i]));
            track(4, t.getMainHandItem());
        } else if (preview) {
            name = "FadeVisual";
            hp = 20f; max = 20f; abs = 0f; dist = 3.5f;
            face = null;
            lastEntity = null;
            Arrays.fill(items, ItemStack.EMPTY);
        }
        for (int i = 0; i < 5; i++) flash[i] = Math.max(0f, flash[i] - dt * 0.5f);

        anim += ((t != null || preview) ? 1f : -1f) * dt * 5f;
        anim = Math.max(0f, Math.min(1f, anim));
        if (anim <= 0.01f) { shownHp = hp; return; }
        shownHp += (hp - shownHp) * Math.min(1f, dt * 8f);

        float am = 1f - (1f - anim) * (1f - anim);
        int sw = mc.getWindow().getGuiScaledWidth();
        int sh = mc.getWindow().getGuiScaledHeight();
        int w = 152, h = 56;
        int x = sw / 2 + (int) offX.value;
        int y = sh / 2 + (int) offY.value;

        int[] moved = HudDrag.drag(this, x, y, w, h);
        if (moved != null) {
            offX.set(moved[0] - sw / 2);
            offY.set(moved[1] - sh / 2);
            x = sw / 2 + (int) offX.value;
            y = sh / 2 + (int) offY.value;
        }
        x += (int) ((1f - am) * 10f);
        HudDrag.hint(g, this, x, y, w, h);

        // body (black / violet)
        Draw.rrect(g, x - 1, y - 1, x + w + 1, y + h + 1, 6, Draw.a(Draw.ACCENT, 0.40f * am));
        Draw.rrect(g, x, y, x + w, y + h, 5, Draw.a(0xF00B0614, am));
        g.fillGradient(x + 1, y + 1, x + w - 1, y + h / 2, Draw.a(0x348B3DFF, am), Draw.a(0x00000000, am));
        Draw.hgrad(g, x + 5, y, w - 10, 1, Draw.a(Draw.ACCENT, am), Draw.a(Draw.ACCENT2, am));

        // face
        Draw.rrect(g, x + 4, y + 4, x + 40, y + 40, 4, Draw.a(0xFF170B2B, am));
        if (showFace.value && face != null) {
            PlayerFaceRenderer.draw(g, face.getSkin(), x + 6, y + 6, 32);
        } else {
            String letter = name.isEmpty() ? "?" : name.substring(0, 1).toUpperCase(Locale.ROOT);
            g.drawString(mc.font, letter, x + 22 - mc.font.width(letter) / 2, y + 18, Draw.a(Draw.ACCENT2, am), true);
        }

        // texts
        int tx = x + 46;
        g.drawString(mc.font, name, tx, y + 5, Draw.a(Draw.TEXT, am), true);
        String d = String.format(Locale.ROOT, "%.1fm", dist);
        g.drawString(mc.font, d, x + w - 5 - mc.font.width(d), y + 5, Draw.a(Draw.DIM, am), true);

        String hpText = String.format(Locale.ROOT, "%.1f HP", hp);
        g.drawString(mc.font, hpText, tx, y + 15, Draw.a(Draw.TEXT, am), true);
        if (abs > 0.05f) {
            String ab = String.format(Locale.ROOT, "+%.1f", abs);
            g.drawString(mc.font, ab, tx + mc.font.width(hpText) + 4, y + 15, Draw.a(0xFFFFC94D, am), true);
        }

        // health bar
        int bx = tx, by = y + 26, bw = w - 52, bh = 5;
        float ratio = Math.max(0f, Math.min(1f, shownHp / max));
        Draw.rrect(g, bx, by, bx + bw, by + bh, 2, Draw.a(0xFF261645, am));
        int fw = (int) (bw * ratio);
        int barColor = Draw.healthColor(ratio);
        if (fw >= 4) {
            Draw.rrect(g, bx, by, bx + fw, by + bh, 2, Draw.a(barColor, am));
            g.fill(bx + 2, by + 1, bx + fw - 2, by + 2, Draw.a(0x55FFFFFF, am));
        } else if (fw > 0) {
            g.fill(bx, by, bx + fw, by + bh, Draw.a(barColor, am));
        }

        // armor + held item with durability bars
        if (showArmor.value) {
            for (int i = 0; i < 5; i++) {
                int ix = tx + i * 19, iy = y + 35;
                Draw.rrect(g, ix - 1, iy - 1, ix + 17, iy + 17, 3, Draw.a(0xFF170B2B, am));
                if (flash[i] > 0f) {
                    Draw.rrect(g, ix - 1, iy - 1, ix + 17, iy + 17, 3, Draw.a(0xFFFF3B3B, flash[i] * 0.7f * am));
                }
                ItemStack s = items[i];
                if (!s.isEmpty() && am > 0.6f) {
                    g.renderItem(s, ix, iy);
                    if (s.isDamageableItem()) {
                        float r = 1f - (float) s.getDamageValue() / (float) Math.max(1, s.getMaxDamage());
                        g.fill(ix + 1, iy + 16, ix + 15, iy + 18, 0xFF000000);
                        g.fill(ix + 1, iy + 16, ix + 1 + (int) (14 * r), iy + 17, Draw.healthColor(r));
                    }
                }
            }
        }
    }
}
