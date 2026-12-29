package com.nova.client.module;

import com.nova.client.setting.BoolSetting;

/** Your nickname in the Tab player list is violet with a "Fade" tag next to it (works through a mixin). */
public class TabNick extends Module {
    public final BoolSetting purple = add(new BoolSetting("Фиолетовый ник", true));
    public final BoolSetting tag = add(new BoolSetting("Метка Fade", true));
    public final BoolSetting everyone = add(new BoolSetting("Красить всех", false));

    public TabNick() {
        super("Ник в табе", "Твой ник в списке игроков (Tab) фиолетовый, рядом метка Fade", Category.VISUAL);
        enabled = true;
    }
}
