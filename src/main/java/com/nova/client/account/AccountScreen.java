package com.nova.client.account;

import com.nova.client.Config;
import com.nova.client.util.Draw;
import com.nova.client.util.Sakura;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

public class AccountScreen extends Screen {
    private EditBox box;
    private String message = "";

    public AccountScreen() {
        super(Component.literal("Аккаунты"));
    }

    @Override
    protected void init() {
        int cx = width / 2;
        int y = height / 2 - 100;

        box = new EditBox(font, cx - 100, y + 24, 146, 20, Component.literal("Ник"));
        box.setMaxLength(16);
        box.setHint(Component.literal("Новый ник"));
        addRenderableWidget(box);
        addRenderableWidget(Button.builder(Component.literal("Добавить"), b -> add())
                .bounds(cx + 50, y + 24, 50, 20).build());

        int yy = y + 54;
        for (String n : new ArrayList<>(Accounts.NAMES)) {
            addRenderableWidget(Button.builder(Component.literal(n), b -> use(n))
                    .bounds(cx - 100, yy, 170, 20).build());
            addRenderableWidget(Button.builder(Component.literal("X"), b -> remove(n))
                    .bounds(cx + 74, yy, 26, 20).build());
            yy += 24;
            if (yy > height - 50) break;
        }
        addRenderableWidget(Button.builder(Component.literal("Назад"), b -> onClose())
                .bounds(cx - 100, height - 30, 200, 20).build());
    }

    private void add() {
        String n = box.getValue().trim();
        if (!Accounts.valid(n)) {
            message = "Ник: 3-16 символов, буквы, цифры, _";
            return;
        }
        if (!Accounts.NAMES.contains(n)) Accounts.NAMES.add(n);
        Config.save();
        message = "Добавлен: " + n;
        rebuildWidgets();
    }

    private void remove(String n) {
        Accounts.NAMES.remove(n);
        Config.save();
        rebuildWidgets();
    }

    private void use(String n) {
        if (Accounts.switchTo(n)) {
            message = "Сейчас: " + n + "  (перезайди на сервер)";
        } else {
            message = "Не удалось сменить ник";
        }
    }

    @Override
    public void onClose() {
        Minecraft.getInstance().setScreen(null);
    }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float pt) {
        Sakura.draw(g, width, height, 1f);
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        super.render(g, mx, my, pt);
        int cx = width / 2;
        int y = height / 2 - 100;
        String title = "Менеджер аккаунтов";
        g.drawString(font, title, cx - font.width(title) / 2, y, Draw.ACCENT2, true);
        String cur = "Сейчас: " + Accounts.current();
        g.drawString(font, cur, cx - font.width(cur) / 2, y + 12, Draw.TEXT, true);
        if (!message.isEmpty()) {
            g.drawString(font, message, cx - font.width(message) / 2, height - 44, Draw.DIM, true);
        }
    }
}
