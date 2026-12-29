package com.nova.client.gui;

import com.nova.client.Config;
import com.nova.client.account.AccountScreen;
import com.nova.client.account.Accounts;
import com.nova.client.module.Module;
import com.nova.client.module.ModuleManager;
import com.nova.client.setting.*;
import com.nova.client.util.Draw;
import com.nova.client.util.Ui;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Feature menu drawn on a 1672x941 canvas, exactly like the FadeVisual design. */
public class ClickGuiScreen extends Screen {
    public static boolean dragging; // true while a slider is being dragged
    public static boolean typing;   // true while the search box has focus

    private static final String[] TABS = {"Combat", "Movement", "Render", "Misc"};
    private static final String[] TAB_ICONS = {"ic_combat", "ic_move", "ic_render", "ic_misc"};
    private static final int[][] TAB_ICON_SIZE = {{46, 44}, {44, 42}, {44, 44}, {44, 46}};
    private static final int[] TAB_Y = {419, 504, 577, 651};
    private static final int TOP = 222, BOTTOM = 862, ROW = 62;

    private static int tab = 0;
    private final Set<Module> open = new HashSet<>();

    private EditBox search;
    private float scroll, maxScroll;
    private boolean prevL = true, prevR = true;
    private NumSetting dragSetting;
    private int dragX, dragW;

    private float s = 1, ox, oy;

    public ClickGuiScreen() {
        super(Component.literal("FadeVisual"));
    }

    @Override
    protected void init() {
        // hidden widget: it only receives the typed text, the design draws it itself
        search = new EditBox(font, -1000, -1000, 100, 12, Component.literal("Поиск"));
        search.setMaxLength(24);
        addWidget(search);
    }

    @Override
    public boolean isPauseScreen() { return false; }

    @Override
    public void onClose() {
        dragging = false;
        typing = false;
        Config.save();
        super.onClose();
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        scroll = (float) Math.max(0, Math.min(maxScroll, scroll - scrollY * 60));
        return true;
    }

    private static boolean in(int mx, int my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private static List<Module> tabModules(int t) {
        return switch (t) {
            case 0 -> List.of(ModuleManager.fpsBoost, ModuleManager.fpsPlus, ModuleManager.itemScroller, ModuleManager.targetHud,
                    ModuleManager.targetEsp, ModuleManager.hitEffects, ModuleManager.damageNumbers, ModuleManager.crosshair);
            case 1 -> List.of(ModuleManager.zoom, ModuleManager.trail, ModuleManager.jumpCircles,
                    ModuleManager.keystrokes, ModuleManager.waypoints);
            case 2 -> List.of(ModuleManager.wings, ModuleManager.pet, ModuleManager.killEffect, ModuleManager.fog, ModuleManager.watermark, ModuleManager.fullbright, ModuleManager.blockOutline,
                    ModuleManager.chinaHat, ModuleManager.hands, ModuleManager.armorHud, ModuleManager.potionTimers,
                    ModuleManager.radar, ModuleManager.near, ModuleManager.tabNick);
            default -> List.of(ModuleManager.builder, ModuleManager.autoBrew, ModuleManager.accountManager,
                    ModuleManager.titleMenu);
        };
    }

    private static String title(Module m) {
        if (m == ModuleManager.fpsBoost) return "FPSBoost";
        if (m == ModuleManager.itemScroller) return "ItemsScroller";
        if (m == ModuleManager.targetHud) return "TargetHub";
        if (m == ModuleManager.targetEsp) return "TargetESP";
        return m.name;
    }

    private static String about(Module m) {
        if (m == ModuleManager.fpsBoost) return "Улучшает производительность и даёт больше FPS";
        if (m == ModuleManager.itemScroller) return "Удобный скролл предметов в инвентаре";
        if (m == ModuleManager.targetHud) return "Стильный HUD для целей";
        if (m == ModuleManager.targetEsp) return "Подсветка целей";
        return m.desc;
    }

    /** The settings shown on a closed card come first. */
    private static List<Setting> ordered(Module m) {
        List<Setting> out = new ArrayList<>();
        if (m == ModuleManager.fpsBoost) { out.add(ModuleManager.fpsBoost.adaptive); out.add(ModuleManager.fpsBoost.preset); }
        if (m == ModuleManager.targetEsp) { out.add(ModuleManager.targetEsp.color); out.add(ModuleManager.targetEsp.thickness); }
        for (Setting st : m.settings) if (!out.contains(st)) out.add(st);
        return out;
    }

    private static int shownByDefault(Module m) {
        return m == ModuleManager.fpsBoost || m == ModuleManager.targetHud ? 1 : 2;
    }

    private static List<String> wrap(String t, float size, float maxW) {
        List<String> out = new ArrayList<>();
        String line = "";
        for (String word : t.split(" ")) {
            String next = line.isEmpty() ? word : line + " " + word;
            if (!line.isEmpty() && Ui.width(next, size, false) > maxW) { out.add(line); line = word; }
            else line = next;
        }
        out.add(line);
        return out;
    }

    @Override
    public void render(GuiGraphics g, int rawX, int rawY, float pt) {
        Minecraft mc = Minecraft.getInstance();
        long win = GLFW.glfwGetCurrentContext();
        boolean l = GLFW.glfwGetMouseButton(win, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        boolean r = GLFW.glfwGetMouseButton(win, GLFW.GLFW_MOUSE_BUTTON_RIGHT) == GLFW.GLFW_PRESS;
        boolean lp = l && !prevL, rp = r && !prevR;
        prevL = l;
        prevR = r;
        if (!l) { dragSetting = null; dragging = false; }

        s = Math.min(width / 1672f, height / 941f);
        ox = (width - 1672 * s) / 2f;
        oy = (height - 941 * s) / 2f;
        int mx = (int) ((rawX - ox) / s), my = (int) ((rawY - oy) / s);

        g.fill(0, 0, width, height, 0xE0040108);
        g.pose().pushMatrix();
        g.pose().translate(ox, oy);
        g.pose().scale(s, s);
        Ui.tex(g, "fv_menu", 0, 0, 1672, 941);

        // top right: search, minimize, close
        if (lp) {
            boolean onSearch = in(mx, my, 1175, 27, 312, 57);
            setFocused(onSearch ? search : null);
            search.setFocused(onSearch);
        }
        typing = search.isFocused();
        String typed = search.getValue();
        if (typed.isEmpty() && !typing) Ui.text(g, "Поиск...", 1243, 63, 22, 0xFF7A4CB0, false);
        else Ui.text(g, typed + (typing && System.currentTimeMillis() / 500 % 2 == 0 ? "|" : ""), 1243, 63, 22, 0xFFE9D5FF, false);
        if (lp && (in(mx, my, 1517, 27, 56, 57) || in(mx, my, 1584, 27, 58, 57))) {
            g.pose().popMatrix();
            onClose();
            return;
        }

        // categories
        for (int i = 0; i < TABS.length; i++) {
            int cy = TAB_Y[i];
            boolean act = i == tab, hov = in(mx, my, 43, cy - 36, 274, 72);
            if (act) {
                Ui.box(g, "box_on", 43, cy - 41, 274, 81, 64, 18);
                g.fill(43, cy - 30, 50, cy + 29, 0xFFA040FF);
            } else if (hov) Ui.box(g, "box", 43, cy - 36, 274, 72, 64, 18);
            int iw = TAB_ICON_SIZE[i][0], ih = TAB_ICON_SIZE[i][1];
            Ui.tex(g, TAB_ICONS[i], 99 - iw / 2f, cy - ih / 2f, iw, ih);
            Ui.text(g, TABS[i], 150, cy + 8, 22, act ? 0xFFFFFFFF : 0xFFA878E0, false);
            if (hov && lp) { tab = i; scroll = 0; search.setValue(""); }
        }

        // account
        Ui.text(g, Accounts.current(), 136, 802, 19, 0xFFF3E9FF, false);
        if (lp && in(mx, my, 43, 764, 274, 83)) {
            g.pose().popMatrix();
            mc.setScreen(new AccountScreen());
            return;
        }

        // cards
        String q = search.getValue().trim().toLowerCase(Locale.ROOT);
        List<Module> mods = new ArrayList<>();
        if (q.isEmpty()) mods.addAll(tabModules(tab));
        else for (Module m : ModuleManager.all())
            if ((title(m) + " " + m.name + " " + about(m)).toLowerCase(Locale.ROOT).contains(q)) mods.add(m);

        g.pose().popMatrix();
        g.enableScissor((int) ox, (int) (oy + TOP * s), (int) Math.ceil(ox + 1672 * s), (int) Math.ceil(oy + BOTTOM * s));
        g.pose().pushMatrix();
        g.pose().translate(ox, oy);
        g.pose().scale(s, s);

        int[] colY = {229, 229};
        boolean inView = my >= TOP && my < BOTTOM;
        Module clicked = null;
        boolean fold = false;
        for (int i = 0; i < mods.size(); i++) {
            Module m = mods.get(i);
            int c = i % 2;
            int x = c == 0 ? 369 : 1042, w = c == 0 ? 641 : 601;
            List<Setting> all = ordered(m);
            boolean isOpen = open.contains(m);
            int limit = shownByDefault(m);
            int n = isOpen ? all.size() : Math.min(limit, all.size());
            boolean more = all.size() > limit;
            int h = n == 0 ? 190 : 182 + n * ROW + (more ? 32 : 0);
            int y = colY[c] - (int) scroll;
            colY[c] += h + 34;
            if (y + h < TOP || y > BOTTOM) continue;

            Ui.box(g, "card", x, y, w, h, 96, 28);
            String ic = "ic_" + iconOf(m);
            if (m == ModuleManager.fpsBoost) { Ui.tex(g, "de_fps", x + w - 250, y + 54, 210, 106); ic = "ic_bolt"; }
            else if (m == ModuleManager.itemScroller) { Ui.tex(g, "de_scroll", x + w - 180, y + 76, 148, 87); ic = "ic_cube"; }
            else if (m == ModuleManager.targetHud) { Ui.tex(g, "de_hud", x + w - 248, y + 54, 163, 96); ic = "ic_aim"; }
            else if (m == ModuleManager.targetEsp) { Ui.tex(g, "de_esp", x + w - 227, y + 40, 130, 104); ic = "ic_esp"; }
            Ui.tex(g, ic, x + 30, y + 26, 46, 48);
            Ui.text(g, title(m), x + 100, y + 62, 29, 0xFFF1E6FF, false);
            List<String> lines = wrap(about(m), 22, w - 200);
            for (int k = 0; k < Math.min(3, lines.size()); k++)
                Ui.text(g, lines.get(k), x + 33, y + 104 + k * 27, 22, 0xFF7E57AD, false);
            Ui.tex(g, m.enabled ? "sw_on" : "sw_off", x + w - 102, y + 33, 64, 32);
            if (inView && lp && in(mx, my, x + w - 110, y + 25, 82, 48)) clicked = m;
            if (inView && rp && in(mx, my, x, y, w, 165)) { clicked = m; fold = true; }

            if (n > 0) g.fill(x + 88, y + 166, x + w - 34, y + 167, 0x309B5CFF);
            for (int k = 0; k < n; k++)
                drawRow(g, all.get(k), x, y + 170 + k * ROW, w, mx, my, l, lp, rp, inView);
            if (more) {
                int by = y + 170 + n * ROW;
                String t = isOpen ? "Свернуть" : "Ещё настройки: " + (all.size() - n);
                boolean hov = inView && in(mx, my, x, by, w, 34);
                Ui.text(g, t, x + (w - Ui.width(t, 19, false)) / 2f, by + 22, 19, hov ? 0xFFE9D5FF : 0xFF7E57AD, false);
                if (hov && lp) { clicked = m; fold = true; }
            }
        }
        g.pose().popMatrix();
        g.disableScissor();

        if (clicked != null) {
            if (!fold) clicked.toggle();
            else if (!open.remove(clicked)) open.add(clicked);
        }
        maxScroll = Math.max(0, Math.max(colY[0], colY[1]) - 34 - 848);
        scroll = Math.max(0, Math.min(maxScroll, scroll));
    }

    private static String iconOf(Module m) {
        String[] names = {"combat", "move", "render", "misc"};
        for (int i = 0; i < 4; i++) if (tabModules(i).contains(m)) return names[i];
        return "misc";
    }

    private static int colorOf(String mode) {
        return switch (mode) {
            case "Белый", "Белые" -> 0xFFFFFFFF;
            case "Радуга" -> Draw.hsv((System.currentTimeMillis() % 3000) / 3000f, 0.7f, 1f);
            case "Здоровье" -> 0xFF4DFF88;
            case "Розовый" -> 0xFFE86BC8;
            case "Голубой" -> 0xFF5FB8FF;
            case "Красный" -> 0xFFB02438;
            case "Ночной" -> 0xFF2A1A60;
            case "Красный на цели" -> 0xFFFF4D4D;
            default -> 0xFF8B1CF0;
        };
    }

    private void drawRow(GuiGraphics g, Setting st, int x, int y, int w, int mx, int my,
                         boolean l, boolean lp, boolean rp, boolean inView) {
        boolean hov = inView && in(mx, my, x + 8, y, w - 16, ROW);
        int mid = y + ROW / 2;
        float labelSize = 21;
        while (labelSize > 14 && Ui.width(st.name, labelSize, false) > 160) labelSize--;
        if (!(st instanceof ActionSetting)) Ui.text(g, st.name, x + 33, mid + 7, labelSize, 0xFFE3D6F5, false);

        if (st instanceof BoolSetting b) {
            Ui.tex(g, b.value ? "sw_on" : "sw_off", x + w - 102, mid - 16, 64, 32);
            if (hov && lp) b.value = !b.value;

        } else if (st instanceof ModeSetting md) {
            Ui.box(g, hov ? "box_on" : "box", x + 205, mid - 29, w - 239, 58, 64, 14);
            int tx = x + 232;
            if (md.name.equals("Цвет")) {
                Ui.tex(g, "dot", tx, mid - 12, 24, 24, colorOf(md.get()));
                tx += 40;
            }
            float size = 21;
            while (size > 13 && Ui.width(md.get(), size, false) > x + w - 80 - tx) size--;
            Ui.text(g, md.get(), tx, mid + 8, size, 0xFFF1E6FF, false);
            for (int i = 0; i < 9; i++) {
                g.fill(x + w - 72 + i, mid - 4 + i, x + w - 69 + i, mid - 1 + i, 0xFFA45CF0);
                g.fill(x + w - 54 - i, mid - 4 + i, x + w - 51 - i, mid - 1 + i, 0xFFA45CF0);
            }
            if (hov && lp) md.next();
            if (hov && rp) md.prev();

        } else if (st instanceof NumSetting n) {
            int sx1 = x + 202, sx2 = x + w - 116;
            double f = (n.value - n.min) / (n.max - n.min);
            int fx = sx1 + (int) ((sx2 - sx1) * f);
            g.fill(sx1, mid - 3, sx2, mid + 4, 0xFF241238);
            g.fill(sx1, mid - 3, fx, mid + 4, 0xFF7A14EE);
            Ui.tex(g, "dot", fx - 14, mid - 14, 28, 28, 0xFF4C0AA0);
            Ui.tex(g, "dot", fx - 10, mid - 10, 20, 20, 0xFF9B30FF);
            String v = n.display();
            Ui.text(g, v, x + w - 40 - Ui.width(v, 23, false), mid + 8, 23, 0xFFB47CF5, false);
            if (lp && inView && dragSetting == null && in(mx, my, sx1 - 14, y + 8, sx2 - sx1 + 28, ROW - 16)) {
                dragSetting = n;
                dragX = sx1;
                dragW = sx2 - sx1;
            }
            if (dragSetting == n && l) {
                dragging = true;
                double t = Math.max(0.0, Math.min(1.0, (mx - dragX) / (double) Math.max(1, dragW)));
                n.set(n.min + t * (n.max - n.min));
            }

        } else if (st instanceof ActionSetting a) {
            Ui.box(g, hov ? "box_on" : "box", x + 33, mid - 27, w - 66, 54, 64, 14);
            Ui.text(g, a.name, x + (w - Ui.width(a.name, 21, false)) / 2f, mid + 8, 21, 0xFFFFFFFF, false);
            if (hov && lp) a.run.run();
        }
    }
}
