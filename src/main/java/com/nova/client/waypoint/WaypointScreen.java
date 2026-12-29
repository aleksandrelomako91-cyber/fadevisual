package com.nova.client.waypoint;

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

public class WaypointScreen extends Screen {
    private EditBox box;
    private String message = "";

    public WaypointScreen() {
        super(Component.literal("Метки"));
    }

    @Override
    protected void init() {
        int cx = width / 2;
        int y = height / 2 - 100;
        Minecraft mc = Minecraft.getInstance();

        box = new EditBox(font, cx - 120, y + 24, 140, 20, Component.literal("Название"));
        box.setMaxLength(24);
        box.setHint(Component.literal("Название метки"));
        addRenderableWidget(box);
        addRenderableWidget(Button.builder(Component.literal("Добавить здесь"), b -> add())
                .bounds(cx + 24, y + 24, 96, 20).build());

        String server = WaypointStore.server(mc), dim = WaypointStore.dim(mc);
        int yy = y + 54;
        List<Waypoint> mine = new ArrayList<>();
        for (Waypoint w : WaypointStore.LIST) if (w.server.equals(server) && w.dim.equals(dim)) mine.add(w);
        for (Waypoint w : mine) {
            String label = (w.visible ? "[вкл] " : "[выкл] ") + w.name + "  " + w.x + " " + w.y + " " + w.z;
            addRenderableWidget(Button.builder(Component.literal(label), b -> toggle(w))
                    .bounds(cx - 120, yy, 214, 20).build());
            addRenderableWidget(Button.builder(Component.literal("X"), b -> remove(w))
                    .bounds(cx + 98, yy, 22, 20).build());
            yy += 24;
            if (yy > height - 50) break;
        }
        addRenderableWidget(Button.builder(Component.literal("Назад"), b -> onClose())
                .bounds(cx - 100, height - 30, 200, 20).build());
    }

    private void add() {
        Minecraft mc = Minecraft.getInstance();
        Waypoint w = WaypointStore.addHere(mc, box.getValue());
        if (w == null) { message = "Зайди в мир"; return; }
        Config.save();
        message = "Добавлено: " + w.name;
        rebuildWidgets();
    }

    private void toggle(Waypoint w) {
        w.visible = !w.visible;
        Config.save();
        rebuildWidgets();
    }

    private void remove(Waypoint w) {
        WaypointStore.LIST.remove(w);
        Config.save();
        rebuildWidgets();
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
        String title = "Метки (клавиша B - добавить быстро)";
        g.drawString(font, title, cx - font.width(title) / 2, y + 4, Draw.ACCENT2, true);
        if (!message.isEmpty()) {
            g.drawString(font, message, cx - font.width(message) / 2, height - 44, Draw.DIM, true);
        }
    }
}
