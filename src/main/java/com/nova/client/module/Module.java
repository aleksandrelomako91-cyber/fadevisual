package com.nova.client.module;

import com.nova.client.setting.Setting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

import java.util.ArrayList;
import java.util.List;

public abstract class Module {
    public final String name, desc;
    public final Category category;
    public boolean enabled;
    public final List<Setting> settings = new ArrayList<>();

    // GUI state
    public boolean expanded = true;
    public float guiAnim;

    protected Module(String name, String desc, Category category) {
        this.name = name; this.desc = desc; this.category = category;
    }

    protected <T extends Setting> T add(T s) { settings.add(s); return s; }

    public void toggle() { enabled = !enabled; }

    /** Called every client tick (also when disabled, so modules can clean up). */
    public void onTick(Minecraft mc) {}

    /** Called every frame while the HUD is drawn. */
    public void onHud(GuiGraphics g, float partialTick, Minecraft mc) {}
}
