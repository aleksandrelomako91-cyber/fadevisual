package com.nova.client.module;

import com.nova.client.setting.*;

/** Coloured fog that also tints the horizon. Applied by FogMixin. */
public class Fog extends Module {
    public final ModeSetting color = add(new ModeSetting("Цвет", 0, "Фиолетовый", "Розовый", "Голубой", "Красный", "Ночной"));
    public final NumSetting distance = add(new NumSetting("Дальность", 64, 16, 192, 8));
    public final BoolSetting sky = add(new BoolSetting("Красить небо", true));

    public Fog() { super("Туман", "Цветной туман и небо", Category.VISUAL); }

    public int rgb() {
        return switch (color.index) {
            case 1 -> 0xE86BC8;
            case 2 -> 0x5FB8FF;
            case 3 -> 0xB02438;
            case 4 -> 0x0B0620;
            default -> 0x6A2BC4;
        };
    }
}
