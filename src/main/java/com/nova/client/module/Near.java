package com.nova.client.module;

import com.nova.client.setting.NumSetting;
import com.nova.client.util.Draw;
import com.nova.client.util.HudDrag;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Nearby players (not invisible, not sneaking) with distance, plus an alert when someone new shows up. */
public class Near extends Module {
    public final NumSetting range = add(new NumSetting("Дальность", 200, 20, 200, 10));
    public final NumSetting posX = add(new NumSetting("Позиция X", 8, 0, 2000, 1));
    public final NumSetting posY = add(new NumSetting("Позиция Y", 90, 0, 1200, 1));

    private final java.util.Set<Integer> known = new java.util.HashSet<>();
    private String alert = "";
    private long alertUntil;

    public Near() {
        super("Рядом", "Игроки поблизости и расстояние", Category.HUD);
    }

    /** NPCs: not in the tab list, a version 2 UUID (Citizens and similar) or not a normal nickname. */
    private static boolean realPlayer(Minecraft mc, Player p) {
        var net = mc.getConnection();
        return net != null && net.getPlayerInfo(p.getUUID()) != null
                && p.getUUID().version() != 2
                && p.getName().getString().matches("\\.?[A-Za-z0-9_]{3,16}");
    }

    @Override
    public void onHud(GuiGraphics g, float pt, Minecraft mc) {
        if (!enabled || mc.player == null || mc.level == null) return;
        List<Player> list = new ArrayList<>();
        for (Player p : mc.level.players()) {
            if (p == mc.player || !p.isAlive() || p.isSpectator() || p.isInvisible() || p.isCrouching() || !realPlayer(mc, p)) continue;
            if (mc.player.distanceTo(p) > range.value) continue;
            list.add(p);
        }
        java.util.Set<Integer> now = new java.util.HashSet<>();
        for (Player p : list) {
            now.add(p.getId());
            if (!known.contains(p.getId())) {
                alert = "Игрок рядом: " + p.getName().getString();
                alertUntil = System.currentTimeMillis() + 3000;
            }
        }
        known.clear();
        known.addAll(now);
        if (System.currentTimeMillis() < alertUntil) {
            int aw = mc.font.width(alert) + 16, ax = (mc.getWindow().getGuiScaledWidth() - aw) / 2;
            Draw.rrect(g, ax, 24, ax + aw, 42, 6, 0xE61A0A33);
            g.drawString(mc.font, alert, ax + 8, 29, Draw.ACCENT2, true);
        }
        list.sort(Comparator.comparingDouble((Player p) -> mc.player.distanceToSqr(p)));
        int n = Math.min(8, list.size()), w = 130, h = 18 + Math.max(1, n) * 11;
        int x = (int) posX.value, y = (int) posY.value;
        int[] moved = HudDrag.drag(this, x, y, w, h);
        if (moved != null) {
            posX.set(moved[0]);
            posY.set(moved[1]);
            x = (int) posX.value;
            y = (int) posY.value;
        }
        HudDrag.hint(g, this, x, y, w, h);
        Draw.rrect(g, x, y, x + w, y + h, 6, 0xE60B0614);
        g.drawString(mc.font, "Рядом", x + 6, y + 4, Draw.ACCENT2, true);
        if (n == 0) g.drawString(mc.font, "никого нет", x + 6, y + 16, Draw.DIM, true);
        for (int i = 0; i < n; i++) {
            Player p = list.get(i);
            String d = (int) mc.player.distanceTo(p) + "м";
            g.drawString(mc.font, p.getName().getString(), x + 6, y + 16 + i * 11, Draw.TEXT, true);
            g.drawString(mc.font, d, x + w - 6 - mc.font.width(d), y + 16 + i * 11, Draw.DIM, true);
        }
    }
}
