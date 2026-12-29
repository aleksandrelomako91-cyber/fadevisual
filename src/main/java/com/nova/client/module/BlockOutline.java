package com.nova.client.module;

import com.nova.client.setting.BoolSetting;
import com.nova.client.setting.NumSetting;
import com.nova.client.util.Draw;
import com.nova.client.util.Proj;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Black-violet frame around the block under the crosshair (first person). */
public class BlockOutline extends Module {
    public final NumSetting thickness = add(new NumSetting("Толщина", 2, 1, 3, 1));
    public final BoolSetting shadow = add(new BoolSetting("Чёрная обводка", true));
    public final BoolSetting pulse = add(new BoolSetting("Пульсация", true));
    public final BoolSetting fill = add(new BoolSetting("Лёгкая заливка", true));

    public BlockOutline() {
        super("Контур блока", "Чёрно-фиолетовый контур блока, на который смотришь", Category.VISUAL);
    }

    @Override
    public void onHud(GuiGraphics g, float pt, Minecraft mc) {
        if (!enabled || mc.player == null || mc.level == null || mc.screen != null) return;
        if (!mc.options.getCameraType().isFirstPerson()) return;
        if (!(mc.hitResult instanceof BlockHitResult bh) || bh.getType() != HitResult.Type.BLOCK) return;

        BlockPos pos = bh.getBlockPos();
        BlockState st = mc.level.getBlockState(pos);
        VoxelShape shape = st.getShape(mc.level, pos);
        if (shape.isEmpty()) return;
        AABB bb = shape.bounds();

        Proj.setup(mc, pt);
        double[] xs = {pos.getX() + bb.minX - 0.002, pos.getX() + bb.maxX + 0.002};
        double[] ys = {pos.getY() + bb.minY - 0.002, pos.getY() + bb.maxY + 0.002};
        double[] zs = {pos.getZ() + bb.minZ - 0.002, pos.getZ() + bb.maxZ + 0.002};

        double[][] c = new double[8][];
        double minX = 1e9, minY = 1e9, maxX = -1e9, maxY = -1e9;
        for (int i = 0; i < 8; i++) {
            double[] p = Proj.project(xs[i & 1], ys[(i >> 1) & 1], zs[(i >> 2) & 1]);
            if (p == null) return;
            c[i] = p;
            minX = Math.min(minX, p[0]); maxX = Math.max(maxX, p[0]);
            minY = Math.min(minY, p[1]); maxY = Math.max(maxY, p[1]);
        }

        double time = (System.currentTimeMillis() % 100000L) / 1000.0;
        float k = pulse.value ? (float) (0.5 + 0.5 * Math.sin(time * 3.0)) : 0.3f;
        int violet = Draw.lerpColor(Draw.ACCENT, Draw.ACCENT2, k);

        if (fill.value) {
            g.fill((int) minX, (int) minY, (int) maxX, (int) maxY, Draw.a(violet, 0.10f));
        }
        int t = thickness.asInt();
        for (int i = 0; i < 8; i++) {
            for (int bit = 1; bit <= 4; bit <<= 1) {
                if ((i & bit) != 0) continue;
                if (shadow.value) line(g, c[i], c[i | bit], 0xE0000000, t + 2, -1);
                line(g, c[i], c[i | bit], violet, t, 0);
            }
        }
    }

    private static void line(GuiGraphics g, double[] a, double[] b, int color, int t, int off) {
        double dx = b[0] - a[0], dy = b[1] - a[1];
        int len = (int) Math.max(Math.abs(dx), Math.abs(dy));
        if (len < 1) len = 1;
        int n = Math.min(len, 600);
        for (int i = 0; i <= n; i++) {
            int x = (int) (a[0] + dx * i / n) + off;
            int y = (int) (a[1] + dy * i / n) + off;
            g.fill(x, y, x + t, y + t, color);
        }
    }
}
