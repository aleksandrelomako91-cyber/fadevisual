package com.nova.client.module;

import com.nova.client.setting.*;
import net.minecraft.client.Minecraft;

/** Extra FPS switches that the normal video settings do not have. */
public class FpsPlus extends Module {
    public final BoolSetting noFog = add(new BoolSetting("Без тумана", true));
    public final BoolSetting noWeather = add(new BoolSetting("Без погоды", true));
    public final BoolSetting noParticles = add(new BoolSetting("Без частиц", false));
    public final BoolSetting cull = add(new BoolSetting("Прятать дальних", true));
    public final NumSetting cullDist = add(new NumSetting("Дальность", 32, 16, 96, 8));

    private Object world;
    private float rain, thunder;
    private boolean hiding;

    public FpsPlus() { super("FPS Плюс", "Без тумана, погоды, частиц и дальних мобов (игроки видны)", Category.PERFORMANCE); }

    @Override
    public void onTick(Minecraft mc) {
        var level = mc.level;
        if (level == null) { hiding = false; return; }
        if (world != level) { world = level; hiding = false; }
        if (enabled && noWeather.value) {
            float r = level.getRainLevel(1f), t = level.getThunderLevel(1f);
            if (!hiding || r > 0 || t > 0) { rain = r; thunder = t; }
            hiding = true;
            level.setRainLevel(0);
            level.setThunderLevel(0);
        } else if (hiding) {
            level.setRainLevel(rain);
            level.setThunderLevel(thunder);
            hiding = false;
        }
    }
}
