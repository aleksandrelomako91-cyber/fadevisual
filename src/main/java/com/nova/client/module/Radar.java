package com.nova.client.module;

import com.nova.client.setting.BoolSetting;
import com.nova.client.setting.NumSetting;
import com.nova.client.util.Draw;
import com.nova.client.util.HudDrag;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.player.Player;

/** Round-ish radar with nearby players, rotates with your view. */
public class Radar extends Module {
    public final NumSetting range = add(new NumSetting("Дальность", 50, 20, 150, 5));
    public final NumSetting size = add(new NumSetting("Размер", 80, 60, 140, 10));
    public final NumSetting offX = add(new NumSetting("Отступ справа", 8, 0, 2000, 1));
    public final NumSetting offY = add(new NumSetting("Отступ Y", 40, 0, 1200, 1));
    public final BoolSetting names = add(new BoolSetting("Имена", false));

    public Radar() {
        super("Радар", "Игроки рядом на мини-карте", Category.HUD);
    }

    @Override
    public void onHud(GuiGraphics g, float pt, Minecraft mc) {
        if (!enabled || mc.player == null || mc.level == null) return;

        int s = (int) size.value;
        int sw = mc.getWindow().getGuiScaledWidth();
        int x = sw - s - (int) offX.value, y = (int) offY.value;
        int[] moved = HudDrag.drag(this, x, y, s, s);
        if (moved != null) {
            offX.set(sw - s - moved[0]);
            offY.set(moved[1]);
            x = sw - s - (int) offX.value;
            y = (int) offY.value;
        }
        HudDrag.hint(g, this, x, y, s, s);
        int cx = x + s / 2, cy = y + s / 2;

        Draw.rrect(g, x - 1, y - 1, x + s + 1, y + s + 1, 6, Draw.a(Draw.ACCENT, 0.45f));
        Draw.rrect(g, x, y, x + s, y + s, 5, 0xE60B0614);
        g.fill(cx, y + 3, cx + 1, y + s - 3, Draw.a(Draw.DIM, 0.25f));
        g.fill(x + 3, cy, x + s - 3, cy + 1, Draw.a(Draw.DIM, 0.25f));

        double yaw = Math.toRadians(mc.player.getViewYRot(pt));
        double sin = Math.sin(yaw), cos = Math.cos(yaw);
        double scale = (s / 2.0 - 5) / range.value;

        // north marker
        double nf = -cos, nr = sin;
        g.drawString(mc.font, "N", (int) (cx + nr * (s / 2.0 - 8)) - 2, (int) (cy - nf * (s / 2.0 - 8)) - 4,
                Draw.a(Draw.ACCENT2, 1f), true);

        for (Player p : mc.level.players()) {
            if (p == mc.player || p.isInvisible() || p.isSpectator()) continue;
            double dx = p.getX() - mc.player.getX(), dz = p.getZ() - mc.player.getZ();
            double fwd = dx * (-sin) + dz * cos;
            double right = dx * (-cos) + dz * (-sin);
            if (Math.hypot(dx, dz) > range.value) continue;
            int px = (int) (cx + right * scale), py = (int) (cy - fwd * scale);
            px = Math.max(x + 3, Math.min(x + s - 4, px));
            py = Math.max(y + 3, Math.min(y + s - 4, py));
            g.fill(px - 1, py - 1, px + 2, py + 2, Draw.ACCENT2);
            if (names.value) {
                String n = p.getName().getString();
                g.drawString(mc.font, n, px + 4, py - 4, Draw.a(Draw.TEXT, 0.9f), true);
            }
        }
        g.fill(cx - 1, cy - 1, cx + 2, cy + 2, 0xFFFFFFFF);
    }
}
