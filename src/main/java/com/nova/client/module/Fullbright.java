package com.nova.client.module;

import net.minecraft.client.Minecraft;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

/** Fullbright through a client-side infinite Night Vision effect. */
public class Fullbright extends Module {
    private boolean added;

    public Fullbright() {
        super("Яркость", "Полная яркость везде (ночное зрение, только у тебя)", Category.VISUAL);
    }

    @Override
    public void onTick(Minecraft mc) {
        var p = mc.player;
        if (p == null) { added = false; return; }

        if (enabled) {
            if (!p.hasEffect(MobEffects.NIGHT_VISION)) {
                p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, -1, 0, false, false, false));
                added = true;
            }
        } else if (added) {
            p.removeEffect(MobEffects.NIGHT_VISION);
            added = false;
        }
    }
}
