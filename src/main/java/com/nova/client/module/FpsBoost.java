package com.nova.client.module;

import com.nova.client.gui.ClickGuiScreen;
import com.nova.client.util.FrameCounter;
import com.nova.client.setting.BoolSetting;
import com.nova.client.setting.ModeSetting;
import com.nova.client.setting.NumSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;

import java.util.HashMap;
import java.util.Map;

/**
 * Lowers many video options at once. Pick a preset (Max / Balanced / Potato) or use "Custom"
 * and switch every option yourself. Original values are restored when the module is turned off.
 */
public class FpsBoost extends Module {
    public final ModeSetting preset = add(new ModeSetting("Пресет", 1, "Свой", "Макс.", "Средний", "Картошка", "Экстрим"));

    // used only in "Custom" preset
    public final NumSetting adaptive = add(new NumSetting("Цель FPS", 150, 0, 240, 10));
    public final NumSetting adaptMin = add(new NumSetting("Мин. адаптив", 4, 2, 8, 1));
    public final NumSetting renderDist = add(new NumSetting("Прорисовка", 6, 2, 16, 1));
    public final NumSetting simDist = add(new NumSetting("Симуляция", 5, 5, 12, 1));
    public final NumSetting entityDist = add(new NumSetting("Сущности", 0.5, 0.5, 1.0, 0.05));
    public final BoolSetting noClouds = add(new BoolSetting("Без облаков", true));
    public final BoolSetting noAo = add(new BoolSetting("Без AO", true));
    public final BoolSetting minParticles = add(new BoolSetting("Мин. частицы", true));
    public final BoolSetting noShadows = add(new BoolSetting("Без теней", true));
    public final BoolSetting noBlend = add(new BoolSetting("Без blend", true));
    public final BoolSetting noMips = add(new BoolSetting("Без мипмапов", true));
    public final BoolSetting noVsync = add(new BoolSetting("Выкл. VSync", true));
    public final BoolSetting unlimited = add(new BoolSetting("Безлимит FPS", true));
    public final BoolSetting noBob = add(new BoolSetting("Без тряски", false));
    public final BoolSetting noBlur = add(new BoolSetting("Без размытия", false));

    private record Cfg(int rd, int sd, double ent, boolean gfx, boolean clouds, boolean ao, boolean part,
                       boolean shadow, boolean blend, boolean mip, boolean vsync, boolean fps,
                       boolean bob, boolean blur) {}

    private boolean applied;
    private String lastKey = "";
    private int adaptRd, adaptTimer;
    private final Map<String, Object> orig = new HashMap<>();

    public FpsBoost() {
        super("FPS Буст", "Пресеты или свои настройки: дальность, облака, частицы, VSync...", Category.PERFORMANCE);
    }

    private Cfg cfg() {
        Cfg b = baseCfg();
        if (adaptive.value <= 0) return b;
        int rd = adaptRd <= 0 ? b.rd() : Math.min(b.rd(), adaptRd);
        return new Cfg(rd, b.sd(), b.ent(), b.gfx(), b.clouds(), b.ao(), b.part(), b.shadow(), b.blend(),
                b.mip(), b.vsync(), b.fps(), b.bob(), b.blur());
    }

    private Cfg baseCfg() {
        return switch (preset.index) {
            case 1 -> new Cfg(6, 5, 0.5, true, true, true, true, true, true, true, true, true, false, true);
            case 2 -> new Cfg(8, 6, 0.75, true, true, false, true, true, true, false, true, true, false, false);
            case 3 -> new Cfg(4, 5, 0.5, true, true, true, true, true, true, true, true, true, true, true);
            case 4 -> new Cfg(3, 5, 0.5, true, true, true, true, true, true, true, true, true, true, true);
            default -> new Cfg(renderDist.asInt(), simDist.asInt(), entityDist.value, false, noClouds.value,
                    noAo.value, minParticles.value, noShadows.value, noBlend.value, noMips.value, noVsync.value,
                    unlimited.value, noBob.value, noBlur.value);
        };
    }

    @Override
    public void onTick(Minecraft mc) {
        Options o = mc.options;
        if (o == null) return;
        try {
            if (enabled) {
                if (ClickGuiScreen.dragging) return; // wait until the slider is released
                if (!applied) {
                    capture(o);
                    applied = true;
                    lastKey = "";
                }
                if (adaptive.value > 0) {
                    Cfg b = baseCfg();
                    if (adaptRd <= 0 || adaptRd > b.rd()) adaptRd = b.rd();
                    if (++adaptTimer >= 20) {
                        adaptTimer = 0;
                        int f = FrameCounter.fps;
                        if (f > 0) {
                            if (f < adaptive.value - 5 && adaptRd > (int) adaptMin.value) adaptRd--;
                            else if (f > adaptive.value + 30 && adaptRd < b.rd()) adaptRd++;
                        }
                    }
                } else {
                    adaptRd = 0;
                }
                Cfg c = cfg();
                String key = c.toString();
                if (!key.equals(lastKey)) {
                    lastKey = key;
                    apply(o, c);
                }
            } else if (applied) {
                restore(o);
                applied = false;
                lastKey = "";
            }
        } catch (RuntimeException ignored) {
            // never crash the game because of an option
        }
    }

    private void capture(Options o) {
        orig.clear();
        orig.put("rd", o.renderDistance().get());
        orig.put("sd", o.simulationDistance().get());
        orig.put("ent", o.entityDistanceScaling().get());
        orig.put("part", o.particles().get());
        orig.put("shadow", o.entityShadows().get());
        orig.put("blend", o.biomeBlendRadius().get());
        orig.put("cloud", o.cloudStatus().get());
        orig.put("ao", o.ambientOcclusion().get());
        orig.put("mip", o.mipmapLevels().get());
        orig.put("vsync", o.enableVsync().get());
        orig.put("fps", o.framerateLimit().get());
        orig.put("bob", o.bobView().get());
        orig.put("blur", o.menuBackgroundBlurriness().get());
    }

    private void apply(Options o, Cfg c) {
        put(o.renderDistance(), "rd", true, c.rd());
        put(o.simulationDistance(), "sd", true, Math.max(5, c.sd()));
        put(o.entityDistanceScaling(), "ent", true, c.ent());
        put(o.particles(), "part", c.part(), last(o.particles()));
        put(o.entityShadows(), "shadow", c.shadow(), Boolean.FALSE);
        put(o.biomeBlendRadius(), "blend", c.blend(), Integer.valueOf(0));
        put(o.cloudStatus(), "cloud", c.clouds(), first(o.cloudStatus()));
        put(o.ambientOcclusion(), "ao", c.ao(), first(o.ambientOcclusion()));
        put(o.mipmapLevels(), "mip", c.mip(), Integer.valueOf(0));
        put(o.enableVsync(), "vsync", c.vsync(), Boolean.FALSE);
        put(o.framerateLimit(), "fps", c.fps(), Integer.valueOf(260));
        put(o.bobView(), "bob", c.bob(), Boolean.FALSE);
        put(o.menuBackgroundBlurriness(), "blur", c.blur(), Integer.valueOf(0));
    }

    private void restore(Options o) {
        sset(o.renderDistance(), orig.get("rd"));
        sset(o.simulationDistance(), orig.get("sd"));
        sset(o.entityDistanceScaling(), orig.get("ent"));
        sset(o.particles(), orig.get("part"));
        sset(o.entityShadows(), orig.get("shadow"));
        sset(o.biomeBlendRadius(), orig.get("blend"));
        sset(o.cloudStatus(), orig.get("cloud"));
        sset(o.ambientOcclusion(), orig.get("ao"));
        sset(o.mipmapLevels(), orig.get("mip"));
        sset(o.enableVsync(), orig.get("vsync"));
        sset(o.framerateLimit(), orig.get("fps"));
        sset(o.bobView(), orig.get("bob"));
        sset(o.menuBackgroundBlurriness(), orig.get("blur"));
    }

    /** Called when the game closes so the boosted values are not written to options.txt. */
    public void shutdown(Minecraft mc) {
        try {
            if (applied && mc.options != null) restore(mc.options);
        } catch (RuntimeException ignored) {}
        applied = false;
    }

    // ------------------------------------------------------------------ helpers

    private <E> void put(OptionInstance<E> opt, String key, boolean on, Object target) {
        sset(opt, on ? target : orig.get(key));
    }

    /** Sets an option only if the value has the right type and actually differs. */
    @SuppressWarnings("unchecked")
    private static <E> void sset(OptionInstance<E> opt, Object v) {
        if (v == null) return;
        E cur = opt.get();
        Class<?> k = cur instanceof Enum<?> e ? e.getDeclaringClass() : cur.getClass();
        if (!k.isInstance(v) || v.equals(cur)) return;
        opt.set((E) v);
    }

    /** "Lowest" value of an option: false for booleans, first constant for enums (OFF / FAST). */
    private static Object first(OptionInstance<?> o) {
        Object c = o.get();
        if (c instanceof Boolean) return Boolean.FALSE;
        if (c instanceof Enum<?> e) return e.getDeclaringClass().getEnumConstants()[0];
        return c;
    }

    /** Last enum constant (e.g. MINIMAL particles). */
    private static Object last(OptionInstance<?> o) {
        Object c = o.get();
        if (c instanceof Enum<?> e) {
            Object[] v = e.getDeclaringClass().getEnumConstants();
            return v[v.length - 1];
        }
        return c;
    }
}
