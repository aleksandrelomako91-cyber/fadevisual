package com.nova.client.module;

import com.nova.client.account.AccountScreen;
import com.nova.client.setting.ActionSetting;
import net.minecraft.client.Minecraft;

/** Opens the account switcher screen (offline nicknames, no game restart). */
public class AccountManager extends Module {
    public AccountManager() {
        super("Аккаунты", "Смена ника без выхода из игры (для серверов без лицензии)", Category.AUTO);
        add(new ActionSetting("Открыть менеджер", () -> Minecraft.getInstance().setScreen(new AccountScreen())));
        expanded = true;
    }
}
