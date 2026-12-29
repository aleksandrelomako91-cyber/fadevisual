package com.nova.client.module;

import com.nova.client.Config;
import com.nova.client.setting.ActionSetting;
import com.nova.client.setting.BoolSetting;
import com.nova.client.setting.NumSetting;
import com.nova.client.util.Draw;
import com.nova.client.util.Proj;
import com.nova.client.waypoint.Waypoint;
import com.nova.client.waypoint.WaypointScreen;
import com.nova.client.waypoint.WaypointStore;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import org.lwjgl.glfw.GLFW;

/** Waypoints: markers on the screen with name and distance. Press B to add one at your position. */
public class WaypointModule extends Module {
    public final BoolSetting showDist = add(new BoolSetting("Дистанция", true));
    public final NumSetting maxDist = add(new NumSetting("Дальность (0=всё)", 0, 0, 5000, 50));

    private boolean keyDown;
    private String toast = "";
    private long toastUntil;

    public WaypointModule() {
        super("Метки", "Точки на экране с названием и расстоянием. B - добавить здесь", Category.HUD);
        add(new ActionSetting("Список меток", () -> Minecraft.getInstance().setScreen(new WaypointScreen())));
        add(new ActionSetting("Добавить здесь", () -> {
            Waypoint w = WaypointStore.addHere(Minecraft.getInstance(), null);
            if (w != null) { toast = "Метка добавлена: " + w.name; toastUntil = System.currentTimeMillis() + 2500; Config.save(); }
        }));
    }

    @Override
    public void onTick(Minecraft mc) {
        long win = GLFW.glfwGetCurrentContext();
        boolean down = win != 0L && GLFW.glfwGetKey(win, GLFW.GLFW_KEY_B) == GLFW.GLFW_PRESS;
        if (down && !keyDown && enabled && mc.screen == null && mc.player != null && mc.level != null) {
            Waypoint w = WaypointStore.addHere(mc, null);
            if (w != null) {
                toast = "Метка добавлена: " + w.name;
                toastUntil = System.currentTimeMillis() + 2500;
                Config.save();
            }
        }
        keyDown = down;
    }

    @Override
    public void onHud(GuiGraphics g, float pt, Minecraft mc) {
        if (mc.player == null || mc.level == null) return;
        int sw = mc.getWindow().getGuiScaledWidth();
        int sh = mc.getWindow().getGuiScaledHeight();

        if (System.currentTimeMillis() < toastUntil) {
            g.drawString(mc.font, toast, sw / 2 - mc.font.width(toast) / 2, sh - 60, Draw.ACCENT2, true);
        }
        if (!enabled || !mc.options.getCameraType().isFirstPerson()) return;

        String server = WaypointStore.server(mc), dim = WaypointStore.dim(mc);
        Proj.setup(mc, pt);
        double px = mc.player.getX(), py = mc.player.getEyeY(), pz = mc.player.getZ();
        double yaw = mc.player.getViewYRot(pt);
        int edgeRow = 0;

        for (Waypoint w : WaypointStore.LIST) {
            if (!w.visible || !w.dim.equals(dim) || !w.server.equals(server)) continue;
            double dx = w.x + 0.5 - px, dy = w.y + 0.5 - py, dz = w.z + 0.5 - pz;
            double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (maxDist.value > 0 && dist > maxDist.value) continue;

            int color = Draw.lerpColor(Draw.ACCENT, Draw.ACCENT2, (Math.abs(w.name.hashCode()) % 256) / 255f);
            String label = w.name + (showDist.value ? "  " + (int) dist + "m" : "");

            double[] p = Proj.project(w.x + 0.5, w.y + 1.2, w.z + 0.5);
            boolean on = p != null && p[0] >= 8 && p[0] <= sw - 8 && p[1] >= 8 && p[1] <= sh - 8;
            if (on) {
                int x = (int) p[0], y = (int) p[1];
                diamond(g, x, y, color);
                g.drawString(mc.font, label, x - mc.font.width(label) / 2, y - 14, Draw.a(color, 1f), true);
            } else {
                double target = Math.toDegrees(Math.atan2(-dx, dz));
                double diff = target - yaw;
                while (diff > 180) diff -= 360;
                while (diff < -180) diff += 360;
                double f = Math.max(-1, Math.min(1, diff / 70.0));
                String text = (diff < 0 ? "< " : "") + label + (diff > 0 ? " >" : "");
                int x = (int) (sw / 2 + f * (sw / 2 - 60));
                g.drawString(mc.font, text, x - mc.font.width(text) / 2, 40 + edgeRow * 10,
                        Draw.a(color, 0.9f), true);
                edgeRow++;
            }
        }
    }

    private static void diamond(GuiGraphics g, int x, int y, int color) {
        for (int r = -4; r <= 4; r++) {
            int hw = 4 - Math.abs(r);
            g.fill(x - hw - 1, y + r, x + hw + 2, y + r + 1, 0xC0000000);
        }
        for (int r = -3; r <= 3; r++) {
            int hw = 3 - Math.abs(r);
            g.fill(x - hw, y + r, x + hw + 1, y + r + 1, Draw.a(color, 1f));
        }
    }
}
