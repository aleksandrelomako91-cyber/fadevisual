package com.nova.client.module;

import java.util.ArrayList;
import java.util.List;

public final class ModuleManager {
    private static final List<Module> MODULES = new ArrayList<>();

    public static Fullbright fullbright;
    public static TargetHud targetHud;
    public static TargetEsp targetEsp;
    public static FpsBoost fpsBoost;
    public static Builder builder;
    public static AutoBrew autoBrew;
    public static Watermark watermark;
    public static ItemScroller itemScroller;
    public static Radar radar;
    public static Near near;
    public static BlockOutline blockOutline;
    public static Zoom zoom;
    public static AccountManager accountManager;
    public static WaypointModule waypoints;
    public static DamageNumbers damageNumbers;
    public static Crosshair crosshair;
    public static TitleMenu titleMenu;
    public static TabNick tabNick;
    public static ArmorHud armorHud;
    public static PotionTimers potionTimers;
    public static Keystrokes keystrokes;
    public static ChinaHat chinaHat;
    public static Wings wings;
    public static JumpCircles jumpCircles;
    public static HitEffects hitEffects;
    public static Trail trail;
    public static Hands hands;
    public static Pet pet;
    public static KillEffect killEffect;
    public static Fog fog;
    public static FpsPlus fpsPlus;

    private ModuleManager() {}

    public static void init() {
        MODULES.add(watermark = new Watermark());
        MODULES.add(fullbright = new Fullbright());
        MODULES.add(blockOutline = new BlockOutline());
        MODULES.add(tabNick = new TabNick());
        MODULES.add(damageNumbers = new DamageNumbers());
        MODULES.add(targetHud = new TargetHud());
        MODULES.add(targetEsp = new TargetEsp());
        MODULES.add(radar = new Radar());
        MODULES.add(near = new Near());
        MODULES.add(waypoints = new WaypointModule());
        MODULES.add(crosshair = new Crosshair());
        MODULES.add(zoom = new Zoom());
        MODULES.add(fpsBoost = new FpsBoost());
        MODULES.add(builder = new Builder());
        MODULES.add(autoBrew = new AutoBrew());
        MODULES.add(itemScroller = new ItemScroller());
        MODULES.add(accountManager = new AccountManager());
        MODULES.add(titleMenu = new TitleMenu());
        MODULES.add(armorHud = new ArmorHud());
        MODULES.add(potionTimers = new PotionTimers());
        MODULES.add(keystrokes = new Keystrokes());
        MODULES.add(chinaHat = new ChinaHat());
        MODULES.add(wings = new Wings());
        MODULES.add(jumpCircles = new JumpCircles());
        MODULES.add(hitEffects = new HitEffects());
        MODULES.add(trail = new Trail());
        MODULES.add(hands = new Hands());
        MODULES.add(pet = new Pet());
        MODULES.add(killEffect = new KillEffect());
        MODULES.add(fog = new Fog());
        MODULES.add(fpsPlus = new FpsPlus());
    }

    public static List<Module> all() { return MODULES; }

    public static List<Module> byCategory(Category c) {
        List<Module> out = new ArrayList<>();
        for (Module m : MODULES) if (m.category == c) out.add(m);
        return out;
    }
}
