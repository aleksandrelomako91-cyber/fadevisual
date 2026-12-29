package com.nova.client.module;

import com.nova.client.module.Blueprints.Blueprint;
import com.nova.client.module.Blueprints.Part;
import com.nova.client.setting.ActionSetting;
import com.nova.client.setting.BoolSetting;
import com.nova.client.setting.ModeSetting;
import com.nova.client.setting.NumSetting;
import com.nova.client.util.Draw;
import com.nova.client.util.Proj;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Ghost frames where the blocks of a plan (farm, brewing station...) should be placed.
 * Near blocks are drawn as a 3D wireframe with the item icon inside, far ones as simple frames.
 */
public class Builder extends Module {
    public final ModeSetting blueprint = add(new ModeSetting("Чертёж", 1, Blueprints.names()));
    public final ModeSetting rotation = add(new ModeSetting("Поворот", 0, "0°", "90°", "180°", "270°"));
    public final ModeSetting layer = add(new ModeSetting("Слои", 0, "Все", "Нижний слой"));
    public final BoolSetting showPlaced = add(new BoolSetting("Готовые блоки", false));
    public final NumSetting range = add(new NumSetting("Дальность", 24, 8, 64, 1));
    public final NumSetting maxShown = add(new NumSetting("Макс. рамок", 150, 20, 400, 10));
    public final NumSetting offX = add(new NumSetting("Сдвиг X", 0, -16, 16, 1));
    public final NumSetting offY = add(new NumSetting("Сдвиг Y", 0, -16, 16, 1));
    public final NumSetting offZ = add(new NumSetting("Сдвиг Z", 0, -16, 16, 1));

    private static final Map<Item, ItemStack> ICONS = new HashMap<>();
    private BlockPos anchor;

    private record W(Part part, BlockPos pos, boolean placed, double dist) {}

    public Builder() {
        super("Чертежи", "Рамки-призраки: куда ставить блоки фермы или станции", Category.BUILD);
        add(new ActionSetting("Якорь: блок под прицелом", this::anchorLook));
        add(new ActionSetting("Якорь: под ногами", this::anchorFeet));
        add(new ActionSetting("Сбросить якорь", () -> anchor = null));
    }

    private void anchorLook() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        if (mc.hitResult instanceof BlockHitResult bh && bh.getType() == HitResult.Type.BLOCK) {
            anchor = bh.getBlockPos();
        } else {
            anchor = mc.player.blockPosition().below();
        }
    }

    private void anchorFeet() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        anchor = mc.player.blockPosition().below();
    }

    @Override
    public void onTick(Minecraft mc) {
        if (mc.level == null) anchor = null;
    }

    private static int[] rotate(int x, int z, int rot) {
        return switch (rot) {
            case 1 -> new int[]{-z, x};
            case 2 -> new int[]{-x, -z};
            case 3 -> new int[]{z, -x};
            default -> new int[]{x, z};
        };
    }

    @Override
    public void onHud(GuiGraphics g, float pt, Minecraft mc) {
        if (!enabled || mc.player == null || mc.level == null) return;
        int sw = mc.getWindow().getGuiScaledWidth();

        if (anchor == null) {
            String hint = "Чертежи: открой меню (Right Shift) и нажми \"Якорь: блок под прицелом\"";
            g.drawString(mc.font, hint, sw / 2 - mc.font.width(hint) / 2, 6, Draw.a(Draw.DIM, 1f), true);
            return;
        }
        if (!mc.options.getCameraType().isFirstPerson()) return;

        Blueprint bp = Blueprints.ALL.get(blueprint.index);
        int rot = rotation.index;
        Proj.setup(mc, pt);

        double px = mc.player.getX(), py = mc.player.getY(), pz = mc.player.getZ();
        double maxD = range.value * range.value;

        List<W> all = new ArrayList<>();
        int missing = 0;
        int minLayer = Integer.MAX_VALUE;
        for (Part p : bp.parts()) {
            int[] r = rotate(p.x(), p.z(), rot);
            BlockPos pos = anchor.offset(r[0] + (int) offX.value, p.y() + (int) offY.value, r[1] + (int) offZ.value);
            boolean placed = mc.level.getBlockState(pos).is(p.block());
            if (!placed) {
                missing++;
                minLayer = Math.min(minLayer, p.y());
            }
            double dx = pos.getX() + 0.5 - px, dy = pos.getY() + 0.5 - py, dz = pos.getZ() + 0.5 - pz;
            all.add(new W(p, pos, placed, dx * dx + dy * dy + dz * dz));
        }

        List<W> shown = new ArrayList<>();
        for (W w : all) {
            if (w.dist() > maxD) continue;
            if (w.placed()) {
                if (showPlaced.value) shown.add(w);
            } else {
                if (layer.index == 1 && w.part().y() != minLayer) continue;
                shown.add(w);
            }
        }
        shown.sort(Comparator.comparingDouble(W::dist));

        W next = null;
        for (W w : shown) if (!w.placed()) { next = w; break; }

        int n = Math.min((int) maxShown.value, shown.size());
        // far -> near so that near frames end up on top
        for (int i = n - 1; i >= 0; i--) {
            W w = shown.get(i);
            if (w == next) continue;
            drawCube(g, w, false, i < 14, i < 40);
        }
        if (next != null) drawCube(g, next, true, true, true);

        int done = bp.parts().size() - missing;
        String head = bp.name() + "   " + done + "/" + bp.parts().size();
        g.drawString(mc.font, head, sw / 2 - mc.font.width(head) / 2, 6, Draw.a(Draw.TEXT, 1f), true);
        String sub = missing == 0 ? "Готово!" : "Дальше: " + nextText(next);
        g.drawString(mc.font, sub, sw / 2 - mc.font.width(sub) / 2, 18,
                Draw.a(missing == 0 ? 0xFF4ADE80 : Draw.ACCENT2, 1f), true);
        g.drawString(mc.font, bp.note(), sw / 2 - mc.font.width(bp.note()) / 2, 30, Draw.a(Draw.DIM, 1f), true);
    }

    private static String nextText(W w) {
        if (w == null) return "(далеко - подойди ближе)";
        String name = w.part().block().getName().getString();
        return name + "  " + w.pos().getX() + " " + w.pos().getY() + " " + w.pos().getZ();
    }

    private void drawCube(GuiGraphics g, W w, boolean next, boolean wire, boolean icon) {
        BlockPos pos = w.pos();
        double[][] c = new double[8][];
        double minX = 1e9, minY = 1e9, maxX = -1e9, maxY = -1e9;
        for (int i = 0; i < 8; i++) {
            double[] p = Proj.project(pos.getX() + (i & 1), pos.getY() + ((i >> 1) & 1), pos.getZ() + ((i >> 2) & 1));
            if (p == null) return;
            c[i] = p;
            minX = Math.min(minX, p[0]); maxX = Math.max(maxX, p[0]);
            minY = Math.min(minY, p[1]); maxY = Math.max(maxY, p[1]);
        }
        int x1 = (int) minX, y1 = (int) minY, x2 = Math.max(x1 + 2, (int) maxX), y2 = Math.max(y1 + 2, (int) maxY);
        if (x2 - x1 > 700 || y2 - y1 > 700) return;

        int rgb = w.placed() ? 0x4ADE80 : (w.part().color() & 0xFFFFFF);
        int fillA = next ? 0x40 : (w.placed() ? 0x10 : 0x1E);
        g.fill(x1, y1, x2, y2, (fillA << 24) | rgb);

        int line = next ? 0xFFFFFFFF : (0xFF << 24) | rgb;
        if (wire) {
            int t = next ? 2 : 1;
            for (int i = 0; i < 8; i++)
                for (int bit = 1; bit <= 4; bit <<= 1)
                    if ((i & bit) == 0) line(g, c[i], c[i | bit], line, t);
        } else {
            g.fill(x1, y1, x2, y1 + 1, line);
            g.fill(x1, y2 - 1, x2, y2, line);
            g.fill(x1, y1, x1 + 1, y2, line);
            g.fill(x2 - 1, y1, x2, y2, line);
        }

        if (icon && (y2 - y1) >= 14 && (x2 - x1) >= 14) {
            ItemStack st = ICONS.computeIfAbsent(w.part().icon(), ItemStack::new);
            g.renderItem(st, (x1 + x2) / 2 - 8, (y1 + y2) / 2 - 8);
        }
    }

    private static void line(GuiGraphics g, double[] a, double[] b, int color, int t) {
        double dx = b[0] - a[0], dy = b[1] - a[1];
        int n = (int) Math.max(Math.abs(dx), Math.abs(dy));
        if (n < 1) n = 1;
        if (n > 700) return;
        for (int i = 0; i <= n; i++) {
            int x = (int) (a[0] + dx * i / n), y = (int) (a[1] + dy * i / n);
            g.fill(x, y, x + t, y + t, color);
        }
    }
}
