package com.nova.client.module;

import com.nova.client.setting.BoolSetting;
import com.nova.client.setting.ModeSetting;
import com.nova.client.setting.NumSetting;
import com.nova.client.util.Draw;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.phys.EntityHitResult;

/**
 * Custom neon crosshair that replaces the vanilla one when this module is on.
 * Ten styles: Classic, Modern, Star, Circle, Square, Diamond, Frame, Minimal, Crystal, Ring.
 */
public class Crosshair extends Module {
    public final ModeSetting mode = add(new ModeSetting("Вид", 0,
            "Классика", "Модерн", "Звезда", "Круг", "Квадрат", "Ромб", "Рамка", "Минимал", "Кристалл", "Кольцо"));
    public final ModeSetting color = add(new ModeSetting("Цвет", 0, "Акцент", "Радуга", "Белый", "Красный на цели"));
    public final NumSetting size = add(new NumSetting("Размер", 5, 2, 15, 1));
    public final NumSetting gap = add(new NumSetting("Зазор", 3, 0, 10, 1));
    public final NumSetting thick = add(new NumSetting("Толщина", 1, 1, 3, 1));
    public final BoolSetting glow = add(new BoolSetting("Свечение", true));
    public final BoolSetting outline = add(new BoolSetting("Чёрная обводка", false));
    public final BoolSetting dot = add(new BoolSetting("Точка в центре", false));
    public final BoolSetting indicator = add(new BoolSetting("Индикатор", true));

    private boolean glowOn, outlineOn;

    public Crosshair() {
        super("Прицел", "10 неоновых прицелов: классика, звезда, круг, ромб, кристалл...", Category.HUD);
        enabled = true;
    }

    private int pickColor(Minecraft mc) {
        double time = (System.currentTimeMillis() % 100000L) / 1000.0;
        return switch (color.index) {
            case 1 -> Draw.hsv((float) (time * 0.2 % 1.0), 0.65f, 1f);
            case 2 -> 0xFFFFFFFF;
            case 3 -> mc.hitResult instanceof EntityHitResult ? 0xFFFF3B5C : 0xFFFFFFFF;
            default -> Draw.lerpColor(Draw.ACCENT, Draw.ACCENT2, (float) (0.5 + 0.5 * Math.sin(time * 2.5)));
        };
    }

    // ------------------------------------------------------------------ primitives

    /** Straight bar with glow. */
    private void bar(GuiGraphics g, int x1, int y1, int x2, int y2, int col) {
        if (outlineOn) g.fill(x1 - 1, y1 - 1, x2 + 1, y2 + 1, 0xB0000000);
        if (glowOn) {
            g.fill(x1 - 2, y1 - 2, x2 + 2, y2 + 2, Draw.a(col, 0.10f));
            g.fill(x1 - 1, y1 - 1, x2 + 1, y2 + 1, Draw.a(col, 0.22f));
        }
        g.fill(x1, y1, x2, y2, col);
    }

    /** One pixel of a curved shape. */
    private void pt(GuiGraphics g, int x, int y, int s, int col) {
        bar(g, x, y, x + s, y + s, col);
    }

    private void hbar(GuiGraphics g, int xa, int xb, int y, int t, int col) {
        bar(g, Math.min(xa, xb), y - t / 2, Math.max(xa, xb), y - t / 2 + t, col);
    }

    private void vbar(GuiGraphics g, int x, int ya, int yb, int t, int col) {
        bar(g, x - t / 2, Math.min(ya, yb), x - t / 2 + t, Math.max(ya, yb), col);
    }

    private void line(GuiGraphics g, int x1, int y1, int x2, int y2, int t, int col) {
        int n = Math.max(Math.abs(x2 - x1), Math.abs(y2 - y1));
        if (n < 1) n = 1;
        for (int i = 0; i <= n; i++) pt(g, x1 + (x2 - x1) * i / n - t / 2, y1 + (y2 - y1) * i / n - t / 2, t, col);
    }

    private void plus(GuiGraphics g, int cx, int cy, int arm, int t, int col) {
        hbar(g, cx - arm, cx + arm + 1, cy, t, col);
        vbar(g, cx, cy - arm, cy + arm + 1, t, col);
    }

    // ------------------------------------------------------------------ styles

    public void draw(GuiGraphics g, Minecraft mc) {
        if (mc.player == null || !mc.options.getCameraType().isFirstPerson()) return;
        int cx = mc.getWindow().getGuiScaledWidth() / 2;
        int cy = mc.getWindow().getGuiScaledHeight() / 2;
        int col = pickColor(mc);
        int s = size.asInt(), gp = gap.asInt(), t = thick.asInt();
        glowOn = glow.value;
        outlineOn = outline.value;
        boolean centerDot = true;

        switch (mode.index) {
            case 0 -> {                                              // Классика: сплошной крест
                int L = s * 2;
                hbar(g, cx - L, cx + L + 1, cy, t, col);
                vbar(g, cx, cy - L, cy + L + 1, t, col);
                centerDot = false;
            }
            case 1 -> {                                              // Модерн: четыре отрезка с зазором
                int a = gp + 4, b = a + s + 2;
                vbar(g, cx, cy - b, cy - a, t, col);
                vbar(g, cx, cy + a, cy + b, t, col);
                hbar(g, cx - b, cx - a, cy, t, col);
                hbar(g, cx + a, cx + b, cy, t, col);
            }
            case 2 -> {                                              // Звезда: четырёхлучевая
                int R = s * 2 + gp + 2;
                int n = 110;
                for (int i = 0; i < n; i++) {
                    double th = Math.PI * 2 * i / n;
                    double c3 = Math.cos(th), s3 = Math.sin(th);
                    pt(g, cx + (int) Math.round(R * c3 * c3 * c3) - t / 2, cy + (int) Math.round(R * s3 * s3 * s3) - t / 2, t, col);
                }
                bar(g, cx - 1, cy - 1, cx + 1, cy + 1, 0xFFFFFFFF);
                centerDot = false;
            }
            case 3 -> {                                              // Круг: пунктирный круг + плюс
                int R = s + gp + 5;
                int n = 120;
                for (int i = 0; i < n; i++) {
                    double deg = 360.0 * i / n;
                    if (deg % 45 > 33) continue;
                    double th = Math.toRadians(deg);
                    pt(g, cx + (int) Math.round(Math.cos(th) * R) - t / 2, cy + (int) Math.round(Math.sin(th) * R) - t / 2, t, col);
                }
                plus(g, cx, cy, 3, t, col);
                centerDot = false;
            }
            case 4 -> {                                              // Квадрат: уголки + плюс
                int H = s + gp + 6, L = (int) (H * 0.6);
                corners(g, cx, cy, H, L, t, col);
                plus(g, cx, cy, 3, t, col);
                centerDot = false;
            }
            case 5 -> {                                              // Ромб + плюс
                int R = s + gp + 7;
                line(g, cx, cy - R, cx + R, cy, t, col);
                line(g, cx + R, cy, cx, cy + R, t, col);
                line(g, cx, cy + R, cx - R, cy, t, col);
                line(g, cx - R, cy, cx, cy - R, t, col);
                plus(g, cx, cy, 3, t, col);
                centerDot = false;
            }
            case 6 -> {                                              // Рамка: короткие уголки + плюс
                int H = s + gp + 8, L = Math.max(3, (int) (H * 0.33));
                corners(g, cx, cy, H, L, t, col);
                plus(g, cx, cy, 3, t, col);
                centerDot = false;
            }
            case 7 -> {                                              // Минимал: засечки + диагональные точки
                int a = gp + 3, b = a + Math.max(3, s - 1);
                vbar(g, cx, cy - b, cy - a, t, col);
                vbar(g, cx, cy + a, cy + b, t, col);
                hbar(g, cx - b, cx - a, cy, t, col);
                hbar(g, cx + a, cx + b, cy, t, col);
                int d = a + 3;
                for (int sx = -1; sx <= 1; sx += 2)
                    for (int sy = -1; sy <= 1; sy += 2) {
                        pt(g, cx + sx * d, cy + sy * d, 1, col);
                        pt(g, cx + sx * (d + 2), cy + sy * (d + 2), 1, col);
                    }
            }
            case 8 -> {                                              // Кристалл: длинный сужающийся крест
                int a = 4, L = s * 3 + 4;
                int half = a + L / 2;
                // thick near the centre, thin at the tips
                hbar(g, cx + a, cx + half, cy, Math.max(2, t), col);
                hbar(g, cx + half, cx + a + L, cy, 1, col);
                hbar(g, cx - half, cx - a, cy, Math.max(2, t), col);
                hbar(g, cx - a - L, cx - half, cy, 1, col);
                vbar(g, cx, cy + a, cy + half, Math.max(2, t), col);
                vbar(g, cx, cy + half, cy + a + L, 1, col);
                vbar(g, cx, cy - half, cy - a, Math.max(2, t), col);
                vbar(g, cx, cy - a - L, cy - half, 1, col);
                int d = a + 3;
                for (int sx = -1; sx <= 1; sx += 2)
                    for (int sy = -1; sy <= 1; sy += 2) {
                        pt(g, cx + sx * d, cy + sy * d, 1, col);
                        pt(g, cx + sx * (d + 1), cy + sy * (d + 1), 1, col);
                    }
                centerDot = false;
            }
            default -> {                                             // Кольцо: точки по кругу + плюс
                int R = s + gp + 6;
                int n = 16;
                for (int i = 0; i < n; i++) {
                    double th = Math.PI * 2 * i / n;
                    int ds = (i % 4 == 0) ? t + 2 : t + 1;
                    pt(g, cx + (int) Math.round(Math.cos(th) * R) - ds / 2, cy + (int) Math.round(Math.sin(th) * R) - ds / 2, ds, col);
                }
                plus(g, cx, cy, 3, t, col);
                centerDot = false;
            }
        }

        if (dot.value && centerDot) pt(g, cx - t / 2, cy - t / 2, t + 1, col);

        if (indicator.value) {
            float st = mc.player.getAttackStrengthScale(0f);
            if (st < 1f) {
                int w = 18, y = cy + s * 2 + gp + 16;
                g.fill(cx - w / 2 - 1, y - 1, cx + w / 2 + 1, y + 3, 0xC0000000);
                g.fill(cx - w / 2, y, cx - w / 2 + (int) (w * st), y + 2, Draw.lerpColor(Draw.ACCENT, Draw.ACCENT2, st));
            }
        }
    }

    /** Four corner brackets of a square with half-size H and bracket length L. */
    private void corners(GuiGraphics g, int cx, int cy, int H, int L, int t, int col) {
        for (int sx = -1; sx <= 1; sx += 2)
            for (int sy = -1; sy <= 1; sy += 2) {
                int x = cx + sx * H, y = cy + sy * H;
                hbar(g, x, x - sx * L, y, t, col);
                vbar(g, x, y, y - sy * L, t, col);
            }
    }
}
