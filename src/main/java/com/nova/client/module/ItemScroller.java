package com.nova.client.module;

import com.nova.client.setting.BoolSetting;
import com.nova.client.mixin.ContainerScreenAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import org.lwjgl.glfw.GLFW;

import java.util.HashSet;
import java.util.Set;

/**
 * Item Scroller: hold Shift + left mouse button and drag over slots in any container
 * (inventory, chest, shulker...) - every slot you pass is quick-moved to the other side.
 */
public class ItemScroller extends Module {
    public final BoolSetting needShift = add(new BoolSetting("Только с Shift", true));

    private final Set<Integer> done = new HashSet<>();
    private boolean wasDown;

    public ItemScroller() {
        super("Скроллер предметов", "Shift + зажатая ЛКМ: проводи по слотам, предметы перелетают", Category.AUTO);
    }

    @Override
    public void onTick(Minecraft mc) {
        if (!enabled || mc.player == null || mc.gameMode == null
                || !(mc.screen instanceof AbstractContainerScreen<?> scr)) {
            done.clear();
            wasDown = false;
            return;
        }
        long win = GLFW.glfwGetCurrentContext();
        boolean lmb = GLFW.glfwGetMouseButton(win, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        boolean shift = GLFW.glfwGetKey(win, GLFW.GLFW_KEY_LEFT_SHIFT) == GLFW.GLFW_PRESS
                || GLFW.glfwGetKey(win, GLFW.GLFW_KEY_RIGHT_SHIFT) == GLFW.GLFW_PRESS;
        if (!lmb || (needShift.value && !shift)) {
            done.clear();
            wasDown = false;
            return;
        }

        Slot s = ((ContainerScreenAccessor) (Object) scr).akuma$getHoveredSlot();
        if (!wasDown) {            // first slot is handled by the normal click
            wasDown = true;
            if (s != null) done.add(s.index);
            return;
        }
        if (s == null || !s.hasItem() || done.contains(s.index)) return;
        done.add(s.index);
        mc.gameMode.handleInventoryMouseClick(scr.getMenu().containerId, s.index, 0, ClickType.QUICK_MOVE, mc.player);
    }
}
