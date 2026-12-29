package com.nova.client.module;

import com.nova.client.setting.BoolSetting;
import com.nova.client.setting.ModeSetting;
import com.nova.client.setting.NumSetting;
import com.nova.client.util.Draw;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.inventory.BrewingStandMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

/**
 * Open a brewing stand and this module fills it (blaze powder, bottles, ingredient),
 * waits until the potions are ready and takes them out. One brew per opening of the stand.
 * Slots: 0-2 bottles, 3 ingredient, 4 fuel, 5-40 player inventory.
 */
public class AutoBrew extends Module {
    private static final String[] NAMES = {
            "Адский нарост", "Редстоун", "Светопыль", "Порох", "Сахар", "Золотая морковь", "Паучий глаз",
            "Ферм. паучий глаз", "Лавовый крем", "Слеза гаста", "Лапка кролика", "Искрящийся арбуз",
            "Иглобрюх", "Мембрана фантома", "Дыхание дракона"};
    private static final Item[] ING = {
            Items.NETHER_WART, Items.REDSTONE, Items.GLOWSTONE_DUST, Items.GUNPOWDER, Items.SUGAR,
            Items.GOLDEN_CARROT, Items.SPIDER_EYE, Items.FERMENTED_SPIDER_EYE, Items.MAGMA_CREAM,
            Items.GHAST_TEAR, Items.RABBIT_FOOT, Items.GLISTERING_MELON_SLICE, Items.PUFFERFISH,
            Items.PHANTOM_MEMBRANE, Items.DRAGON_BREATH};

    public final ModeSetting ingredient = add(new ModeSetting("Ингредиент", 0, NAMES));
    public final NumSetting delay = add(new NumSetting("Задержка (тики)", 4, 1, 20, 1));
    public final BoolSetting refuel = add(new BoolSetting("Класть топливо", true));
    public final BoolSetting collect = add(new BoolSetting("Забирать", true));

    private int state;      // 0 fill, 1 wait, 2 collect, 3 done
    private int timer, idle;
    private boolean sawBrew;
    private String status = "";

    public AutoBrew() {
        super("Авто-варка", "Открой варочную стойку: заполнит, дождётся и заберёт зелья", Category.AUTO);
    }

    private void reset() {
        state = 0; timer = 0; idle = 0; sawBrew = false; status = "";
    }

    @Override
    public void onTick(Minecraft mc) {
        if (!enabled || mc.player == null || mc.gameMode == null || mc.screen == null
                || !(mc.player.containerMenu instanceof BrewingStandMenu menu)) {
            reset();
            return;
        }
        try {
            step(mc, menu);
        } catch (RuntimeException ignored) {
            status = "Ошибка";
            state = 3;
        }
    }

    private void step(Minecraft mc, BrewingStandMenu menu) {
        int brewing = menu.getBrewingTicks();
        if (state == 1 && !sawBrew) {
            idle++;
            if (idle > 80) { status = "Не варится - проверь рецепт"; state = 3; return; }
        }
        if (++timer < (int) delay.value) return;
        timer = 0;

        if (state == 0) {
            // 1) fuel
            if (refuel.value && menu.getFuel() <= 0 && !menu.getSlot(4).hasItem()) {
                int s = findInv(menu, Items.BLAZE_POWDER);
                if (s >= 0) { click(mc, menu, s); status = "Кладу топливо"; return; }
            }
            // 2) bottles
            int empty = 0, full = 0;
            for (int i = 0; i < 3; i++) if (menu.getSlot(i).hasItem()) full++; else empty++;
            if (empty > 0) {
                int s = findInv(menu, Items.POTION);
                if (s >= 0) { click(mc, menu, s); status = "Кладу бутылки"; return; }
            }
            if (full == 0 && empty == 3) { status = "Нет бутылок в инвентаре"; state = 3; return; }
            // 3) ingredient
            if (!menu.getSlot(3).hasItem()) {
                Item ing = ING[ingredient.index];
                int s = findInv(menu, ing);
                if (s < 0) { status = "Нет ингредиента: " + NAMES[ingredient.index]; state = 3; return; }
                click(mc, menu, s);
            }
            status = "Варим...";
            state = 1; sawBrew = false; idle = 0;

        } else if (state == 1) {
            if (brewing > 0) { sawBrew = true; status = "Варится: " + (brewing / 20) + " с"; }
            else if (sawBrew) { state = collect.value ? 2 : 3; status = collect.value ? "Забираю" : "Готово"; }

        } else if (state == 2) {
            if (brewing > 0) return;
            for (int i = 0; i < 4; i++) {
                if (menu.getSlot(i).hasItem()) { click(mc, menu, i); return; }
            }
            status = "Готово!";
            state = 3;
        }
    }

    private int findInv(BrewingStandMenu menu, Item item) {
        int max = Math.min(41, menu.slots.size());
        for (int i = 5; i < max; i++) {
            if (menu.getSlot(i).getItem().is(item)) return i;
        }
        return -1;
    }

    private void click(Minecraft mc, BrewingStandMenu menu, int slot) {
        mc.gameMode.handleInventoryMouseClick(menu.containerId, slot, 0, ClickType.QUICK_MOVE, mc.player);
    }

    @Override
    public void onHud(GuiGraphics g, float pt, Minecraft mc) {
        if (!enabled || status.isEmpty() || mc.screen == null) return;
        String t = "Авто-варка: " + status;
        int sw = mc.getWindow().getGuiScaledWidth();
        g.drawString(mc.font, t, sw / 2 - mc.font.width(t) / 2, 6, Draw.a(Draw.ACCENT2, 1f), true);
    }
}
