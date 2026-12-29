package com.nova.client.module;

import com.nova.client.setting.*;

/** First-person hands: position, size, tilt and punch animation. Applied by HandsMixin. */
public class Hands extends Module {
    public final NumSetting x = add(new NumSetting("Сдвиг X", 0, -1, 1, 0.05));
    public final NumSetting y = add(new NumSetting("Сдвиг Y", 0, -1, 1, 0.05));
    public final NumSetting z = add(new NumSetting("Сдвиг Z", 0, -1, 1, 0.05));
    public final NumSetting scale = add(new NumSetting("Размер", 1.0, 0.5, 1.5, 0.05));
    public final NumSetting tilt = add(new NumSetting("Наклон", 0, -45, 45, 1));
    public final ModeSetting punch = add(new ModeSetting("Анимация удара", 0, "Обычная", "Вперёд", "Круговая", "Лёгкая"));

    public Hands() { super("Руки", "Положение, размер и анимация рук от первого лица", Category.VISUAL); }
}
