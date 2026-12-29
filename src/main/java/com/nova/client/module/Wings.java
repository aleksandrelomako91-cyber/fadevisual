package com.nova.client.module;

import com.nova.client.setting.*;
import com.nova.client.util.Draw;

/** Cosmetic wings on your own player. Only you see them. */
public class Wings extends Module {
    public final ModeSetting color = add(new ModeSetting("Цвет", 0,
            "Белые", "Чёрные", "Красные", "Фиолетовые", "Синие", "Розовые", "Радуга"));
    public final NumSetting size = add(new NumSetting("Размер", 1.0, 0.6, 1.5, 0.1));

    public Wings() { super("Крылья", "Косметика: крылья за спиной", Category.VISUAL); }

    public int argb() {
        return switch (color.index) {
            case 1 -> 0xFF303038;
            case 2 -> 0xFFE04040;
            case 3 -> 0xFFA060F0;
            case 4 -> 0xFF4C8CFF;
            case 5 -> 0xFFFF8CC8;
            case 6 -> 0xFF000000 | Draw.hsv((System.currentTimeMillis() % 4000) / 4000f, 0.6f, 1f);
            default -> 0xFFFFFFFF;
        };
    }
}
