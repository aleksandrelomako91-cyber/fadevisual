package com.nova.client.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.gui.screens.Screen;

import java.util.LinkedHashMap;
import java.util.Map;

/** Menu link buttons. Fill the URLs in .minecraft/config/fadevisual.json under "_links". */
public final class Links {
    public static final Map<String, String> MAP = new LinkedHashMap<>();

    static {
        for (String k : new String[]{"discord", "youtube", "telegram", "site", "extra", "market", "network", "crown", "help"}) {
            MAP.put(k, "");
        }
    }

    private Links() {}

    /** @return false when no URL is set for this key. */
    public static boolean open(Screen parent, String key) {
        String url = MAP.get(key);
        if (url == null || url.isBlank()) return false;
        ConfirmLinkScreen.confirmLinkNow(parent, url.trim());
        return true;
    }
}
