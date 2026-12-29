package com.nova.client.module;

import com.nova.client.setting.ModeSetting;
import com.nova.client.setting.NumSetting;
import com.nova.client.util.Draw;
import com.nova.client.util.Proj;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.LivingEntity;

/**
 * Target ESP drawn over the HUD (first person only). Modes:
 * ring, square, chains, ghost, ghosts, Chinese hat, cube.
 */
public class TargetEsp extends Module {
    public final ModeSetting mode = add(new ModeSetting("Режим", 5,
            "Кольцо", "Квадрат", "Цепи", "Призрак", "Призраки", "Китайская шляпа", "Куб"));
    public final ModeSetting color = add(new ModeSetting("Цвет", 0, "Акцент", "Радуга", "Здоровье"));
    public final NumSetting size = add(new NumSetting("Размер", 1.0, 0.6, 2.0, 0.1));
    public final NumSetting speed = add(new NumSetting("Скорость", 1.0, 0.2, 3.0, 0.1));
    public final NumSetting thickness = add(new NumSetting("Толщина", 1, 1, 3, 1));

    private static final String[] GHOST = {
            "...XXXX...",
            "..XXXXXX..",
            ".XXXXXXXX.",
            ".XXEXXEXX.",
            ".XXEXXEXX.",
            ".XXXXXXXX.",
            ".XXXXXXXX.",
            ".XXXXXXXX.",
            ".XXXXXXXX.",
            ".XXXXXXXX.",
            ".XX.XX.XX.",
            ".X..XX..X."};

    private LivingEntity cur;

    public TargetEsp() {
        super("Таргет ESP", "Кольцо, квадрат, цепи, призраки, шляпа, куб вокруг цели", Category.VISUAL);
    }

    @Override
    public void onHud(GuiGraphics g, float pt, Minecraft mc) {
        if (!enabled || mc.player == null) return;
        LivingEntity t = TargetTracker.target;
        if (t == null) return;
        if (!mc.options.getCameraType().isFirstPerson()) return;

        cur = t;
        Proj.setup(mc, pt);

        double x = t.xo + (t.getX() - t.xo) * pt;
        double y = t.yo + (t.getY() - t.yo) * pt;
        double z = t.zo + (t.getZ() - t.zo) * pt;
        double w = t.getBbWidth(), h = t.getBbHeight();
        double time = (System.currentTimeMillis() % 1000000L) / 1000.0 * speed.value;
        int th = thickness.asInt();

        switch (mode.index) {
            case 0 -> ring(g, x, y, z, w, h, time, th);
            case 1 -> square(g, x, y, z, w, h, time, th);
            case 2 -> chains(g, x, y, z, w, h, time, th);
            case 3 -> ghosts(g, x, y, z, w, h, time, 1, 1.4);
            case 4 -> ghosts(g, x, y, z, w, h, time, 4, 0.8);
            case 5 -> hat(g, x, y, z, w, h, time, th);
            default -> box(g, x, y, z, w, h, time, th);
        }
    }

    // ---------------------------------------------------------------- shapes

    private void ring(GuiGraphics g, double x, double y, double z, double w, double h, double time, int th) {
        double r = (w * 0.5 + 0.15) * size.value;
        double frac = 0.5 + 0.5 * Math.sin(time * 2.0);
        double dir = Math.signum(Math.cos(time * 2.0));
        for (int k = 0; k < 6; k++) {
            double f = Math.max(0, Math.min(1, frac - k * 0.04 * dir));
            circle(g, x, y + f * h, z, r, 120, time, th, 255 - k * 38, 0.0);
        }
    }

    private void square(GuiGraphics g, double x, double y, double z, double w, double h, double time, int th) {
        double s = (w * 0.5 + 0.2) * size.value * 1.4142;
        double frac = 0.5 + 0.5 * Math.sin(time * 2.0);
        double dir = Math.signum(Math.cos(time * 2.0));
        double rot = time * 1.5;
        for (int k = 0; k < 5; k++) {
            double f = Math.max(0, Math.min(1, frac - k * 0.04 * dir));
            double yy = y + f * h;
            int a = 255 - k * 45;
            double[] cx = new double[4], cz = new double[4];
            for (int i = 0; i < 4; i++) {
                double ang = rot + Math.PI / 2 * i + Math.PI / 4;
                cx[i] = x + Math.cos(ang) * s;
                cz[i] = z + Math.sin(ang) * s;
            }
            for (int i = 0; i < 4; i++) {
                int j = (i + 1) % 4;
                line(g, cx[i], yy, cz[i], cx[j], yy, cz[j], th, time, a, i * 0.25);
            }
        }
    }

    /**
     * Spiral chain: three turns of oval links winding around the target (links alternate between
     * lying flat and standing up), links behind the target are dimmer, plus glowing rings on the ground.
     */
    private void chains(GuiGraphics g, double x, double y, double z, double w, double h, double time, int th) {
        double r = (w * 0.5 + 0.38) * size.value;
        double lx = 0.115 * size.value, ly = 0.062 * size.value;
        int turns = 3, perTurn = 22, total = turns * perTurn;
        double[] center = Proj.project(x, y + h * 0.5, z);
        double centerZ = center == null ? 0 : center[2];
        double rot = time * 1.1;

        for (int i = 0; i < total; i++) {
            double f = i / (double) total;
            double ang = rot + Math.PI * 2 * turns * f;
            double yy = y + h * (0.10 + 0.82 * f);
            double cx = x + Math.cos(ang) * r, cz = z + Math.sin(ang) * r;
            double tx = -Math.sin(ang), tz = Math.cos(ang);       // along the chain
            boolean flat = (i % 2 == 0);
            double nx = flat ? Math.cos(ang) : 0, ny = flat ? 0 : 1, nz = flat ? Math.sin(ang) : 0;

            for (int k = 0; k < 10; k++) {
                double u = Math.PI * 2 * k / 10;
                double cu = Math.cos(u) * lx, su = Math.sin(u) * ly;
                double[] p = Proj.project(cx + tx * cu + nx * su, yy + ny * su, cz + tz * cu + nz * su);
                if (p == null) continue;
                boolean back = center != null && p[2] > centerZ;
                int alpha = back ? 120 : 255;
                int c = col(f * 3.0 + time * 0.15, alpha);
                dot(g, p, (c & 0xFFFFFF) | ((alpha / 4) << 24), th + 2);   // soft glow
                dot(g, p, c, th);
            }
        }

        // glowing rings on the ground
        double pulse = 0.5 + 0.5 * Math.sin(time * 2.0);
        circle(g, x, y + 0.02, z, r * 1.45, 100, time, th, (int) (150 + 90 * pulse), 0.0);
        circle(g, x, y + 0.02, z, r * 1.15, 80, time, th, (int) (230 - 60 * pulse), 0.0);
    }

    private void ghosts(GuiGraphics g, double x, double y, double z, double w, double h, double time,
                        int count, double scaleMul) {
        double r = (w * 0.5 + 0.55) * size.value;
        for (int i = 0; i < count; i++) {
            double a = time * 1.4 + Math.PI * 2 * i / count;
            double gx = x + Math.cos(a) * r, gz = z + Math.sin(a) * r;
            double gy = y + h * 0.55 + Math.sin(time * 2 + i * 2.0) * h * 0.12;
            double[] p = Proj.project(gx, gy, gz);
            if (p == null) continue;
            int s = (int) Math.max(1, Math.min(7, Math.round(Proj.pxPerBlock(p[2]) * 0.9 * scaleMul / 12.0)));
            int body = col(i / (double) count + time * 0.2, 0xE6);
            int x0 = (int) p[0] - 5 * s, y0 = (int) p[1] - 6 * s;
            for (int row = 0; row < GHOST.length; row++) {
                String line = GHOST[row];
                for (int c = 0; c < line.length(); c++) {
                    char ch = line.charAt(c);
                    if (ch == '.') continue;
                    int color = ch == 'E' ? 0xFF12061F : body;
                    g.fill(x0 + c * s, y0 + row * s, x0 + (c + 1) * s, y0 + (row + 1) * s, color);
                }
            }
        }
    }

    private void hat(GuiGraphics g, double x, double y, double z, double w, double h, double time, int th) {
        double R = (w * 0.5 + 0.15) * size.value + 0.15;
        double hatH = 0.5 * size.value;
        double y0 = y + h + 0.02;
        double apex = y0 + hatH;
        double rot = time * 0.8;

        for (int k = 0; k <= 5; k++) {
            double f = k / 5.0;
            int n = Math.max(12, (int) (120 * (1 - f)));
            circle(g, x, y0 + hatH * f, z, R * (1 - f) + 0.01, n, time, th, 255 - k * 15, rot);
        }
        int spokes = 12;
        for (int j = 0; j < spokes; j++) {
            double a = rot + Math.PI * 2 * j / spokes;
            line(g, x + Math.cos(a) * R, y0, z + Math.sin(a) * R, x, apex, z, th, time, 230, j / (double) spokes);
        }
        circle(g, x, apex, z, 0.05, 8, time, th, 255, 0.0);   // tip
    }

    private void box(GuiGraphics g, double x, double y, double z, double w, double h, double time, int th) {
        double hw = w / 2 + 0.03;
        double x0 = x - hw, x1 = x + hw, z0 = z - hw, z1 = z + hw, y0 = y, y1 = y + h;
        int a = 255;
        line(g, x0, y0, z0, x1, y0, z0, th, time, a, 0.00);
        line(g, x1, y0, z0, x1, y0, z1, th, time, a, 0.10);
        line(g, x1, y0, z1, x0, y0, z1, th, time, a, 0.20);
        line(g, x0, y0, z1, x0, y0, z0, th, time, a, 0.30);
        line(g, x0, y1, z0, x1, y1, z0, th, time, a, 0.40);
        line(g, x1, y1, z0, x1, y1, z1, th, time, a, 0.50);
        line(g, x1, y1, z1, x0, y1, z1, th, time, a, 0.60);
        line(g, x0, y1, z1, x0, y1, z0, th, time, a, 0.70);
        line(g, x0, y0, z0, x0, y1, z0, th, time, a, 0.80);
        line(g, x1, y0, z0, x1, y1, z0, th, time, a, 0.85);
        line(g, x1, y0, z1, x1, y1, z1, th, time, a, 0.90);
        line(g, x0, y0, z1, x0, y1, z1, th, time, a, 0.95);
    }

    // ---------------------------------------------------------------- primitives

    private void circle(GuiGraphics g, double cx, double cy, double cz, double r, int n,
                        double time, int th, int alpha, double rot) {
        for (int i = 0; i < n; i++) {
            double a = Math.PI * 2 * i / n + rot;
            double[] p = Proj.project(cx + Math.cos(a) * r, cy, cz + Math.sin(a) * r);
            dot(g, p, col(i / (double) n + time * 0.2, alpha), th);
        }
    }

    private void line(GuiGraphics g, double ax, double ay, double az, double bx, double by, double bz,
                      int th, double time, int alpha, double phase) {
        double[] a = Proj.project(ax, ay, az);
        double[] b = Proj.project(bx, by, bz);
        int n = 24;
        if (a != null && b != null) {
            double d = Math.hypot(a[0] - b[0], a[1] - b[1]);
            n = (int) Math.max(4, Math.min(220, d / 1.5));
        }
        for (int i = 0; i <= n; i++) {
            double t = i / (double) n;
            double[] p = Proj.project(ax + (bx - ax) * t, ay + (by - ay) * t, az + (bz - az) * t);
            dot(g, p, col(phase + t * 0.1 + time * 0.2, alpha), th);
        }
    }

    private void dot(GuiGraphics g, double[] p, int c, int s) {
        if (p == null) return;
        int px = (int) Math.round(p[0]) - s / 2;
        int py = (int) Math.round(p[1]) - s / 2;
        g.fill(px, py, px + s, py + s, c);
    }

    private int col(double phase, int alpha) {
        int rgb = switch (color.index) {
            case 1 -> Draw.hsv((float) (phase - Math.floor(phase)), 0.65f, 1f);
            case 2 -> Draw.healthColor(cur.getHealth() / Math.max(1f, cur.getMaxHealth()));
            default -> {
                double k = 0.5 + 0.5 * Math.sin(phase * Math.PI * 2);
                yield Draw.lerpColor(Draw.ACCENT, Draw.ACCENT2, (float) k);
            }
        };
        return (Math.max(0, Math.min(255, alpha)) << 24) | (rgb & 0xFFFFFF);
    }
}
