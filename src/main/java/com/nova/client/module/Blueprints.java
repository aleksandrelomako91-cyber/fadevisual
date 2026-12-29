package com.nova.client.module;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.ArrayList;
import java.util.List;

/** Built-in build plans. Offsets are relative to the anchor block (x, y, z). */
public final class Blueprints {
    public record Part(int x, int y, int z, Block block, int color) {
        /** Item shown as an icon inside the ghost frame. */
        public Item icon() {
            return block == Blocks.WATER ? Items.WATER_BUCKET : block.asItem();
        }
    }

    public record Blueprint(String name, String note, List<Part> parts) {}

    public static final List<Blueprint> ALL = new ArrayList<>();

    private static final int C_WATER = 0xFF3B82F6, C_FARMLAND = 0xFF9A6B3A, C_SAND = 0xFFE6D690,
            C_STONE = 0xFF9CA3AF, C_CACTUS = 0xFF22C55E, C_CANE = 0xFF84CC16,
            C_HOPPER = 0xFF71717A, C_CHEST = 0xFFD97706, C_STAND = 0xFFFBBF24,
            C_SOUL = 0xFF6B4F3A, C_WART = 0xFFDC2626, C_DIRT = 0xFF8B5A2B, C_BAMBOO = 0xFF65A30D;

    static {
        platform();
        crops();
        cane();
        cactus();
        wart();
        bamboo();
        brewing();
        bigBrewing();
    }

    private Blueprints() {}

    public static String[] names() {
        String[] n = new String[ALL.size()];
        for (int i = 0; i < n.length; i++) n[i] = ALL.get(i).name();
        return n;
    }

    private static void platform() {
        List<Part> l = new ArrayList<>();
        for (int x = 0; x < 9; x++)
            for (int z = 0; z < 9; z++)
                l.add(new Part(x, 0, z, Blocks.COBBLESTONE, C_STONE));
        ALL.add(new Blueprint("Платформа 9x9", "Булыжник. Якорь = угловой блок", l));
    }

    private static void crops() {
        List<Part> l = new ArrayList<>();
        for (int x = -4; x <= 4; x++)
            for (int z = -4; z <= 4; z++) {
                if (x == 0 && z == 0) l.add(new Part(0, 0, 0, Blocks.WATER, C_WATER));
                else l.add(new Part(x, 0, z, Blocks.FARMLAND, C_FARMLAND));
            }
        ALL.add(new Blueprint("Грядка 9x9", "Вода в центре, вокруг пашня. Якорь = центральный блок земли", l));
    }

    private static void cane() {
        List<Part> l = new ArrayList<>();
        for (int x = 0; x < 8; x++) {
            l.add(new Part(x, 0, 0, Blocks.SAND, C_SAND));
            l.add(new Part(x, 0, 1, Blocks.WATER, C_WATER));
            l.add(new Part(x, 0, 2, Blocks.SAND, C_SAND));
            l.add(new Part(x, 1, 0, Blocks.SUGAR_CANE, C_CANE));
            l.add(new Part(x, 1, 2, Blocks.SUGAR_CANE, C_CANE));
        }
        ALL.add(new Blueprint("Сахарный тростник", "Песок - вода - песок, тростник сверху. Якорь = угловой блок", l));
    }

    private static void cactus() {
        List<Part> l = new ArrayList<>();
        for (int x = 0; x <= 8; x += 2)
            for (int z = 0; z <= 4; z += 2) {
                l.add(new Part(x, 0, z, Blocks.SAND, C_SAND));
                l.add(new Part(x, 1, z, Blocks.CACTUS, C_CACTUS));
            }
        ALL.add(new Blueprint("Ферма кактусов", "Кактусы не должны касаться блоков: промежутки оставь пустыми", l));
    }

    private static void wart() {
        List<Part> l = new ArrayList<>();
        for (int x = 0; x < 9; x++)
            for (int z = 0; z < 3; z++) {
                l.add(new Part(x, 0, z, Blocks.SOUL_SAND, C_SOUL));
                l.add(new Part(x, 1, z, Blocks.NETHER_WART, C_WART));
            }
        ALL.add(new Blueprint("Адский нарост (для зелий)", "Песок душ 9x3, нарост сверху. Якорь = угловой блок", l));
    }

    private static void bamboo() {
        List<Part> l = new ArrayList<>();
        for (int x = 0; x < 5; x++)
            for (int z = 0; z < 5; z++) {
                l.add(new Part(x, 0, z, Blocks.DIRT, C_DIRT));
                l.add(new Part(x, 1, z, Blocks.BAMBOO, C_BAMBOO));
            }
        ALL.add(new Blueprint("Ферма бамбука 5x5", "Земля 5x5, бамбук сверху. Якорь = угловой блок", l));
    }

    private static void brewing() {
        List<Part> l = new ArrayList<>();
        l.add(new Part(0, 0, 0, Blocks.BREWING_STAND, C_STAND));
        l.add(new Part(0, 1, 0, Blocks.HOPPER, C_HOPPER));
        l.add(new Part(0, 2, 0, Blocks.CHEST, C_CHEST));
        l.add(new Part(1, 0, 0, Blocks.HOPPER, C_HOPPER));
        l.add(new Part(2, 0, 0, Blocks.CHEST, C_CHEST));
        ALL.add(new Blueprint("Станция варки", "Воронки должны смотреть в стойку (ставь их, кликая по стойке)", l));
    }

    private static void bigBrewing() {
        List<Part> l = new ArrayList<>();
        // 8 stands in a row (x = 0, 2, 4 ... 14). Each stand: ingredient hopper + chest above,
        // side hopper + chest (blaze powder and bottles) on the south side.
        for (int i = 0; i < 8; i++) {
            int x = i * 2;
            l.add(new Part(x, 0, 0, Blocks.BREWING_STAND, C_STAND));
            l.add(new Part(x, 1, 0, Blocks.HOPPER, C_HOPPER));
            l.add(new Part(x, 2, 0, Blocks.CHEST, C_CHEST));
            l.add(new Part(x, 0, 1, Blocks.HOPPER, C_HOPPER));
            l.add(new Part(x, 1, 1, Blocks.CHEST, C_CHEST));
        }
        ALL.add(new Blueprint("Большая авто-варка (8 стоек)",
                "Сверху ингредиент, сбоку топливо+бутылки. Воронки лицом к стойке. Якорь = первая стойка", l));
    }
}
