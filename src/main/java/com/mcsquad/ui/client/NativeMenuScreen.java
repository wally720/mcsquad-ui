package com.mcsquad.ui.client;

import com.mcsquad.ui.*;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.*;

/** Supply an already synchronized menu. Never writes stacks or handles packets. */
public class NativeMenuScreen<M extends AbstractContainerMenu> extends AbstractContainerScreen<M> {
    @FunctionalInterface
    public interface SlotSkin {
        void draw(Canvas c, Slot slot, Box bounds, boolean hovered);
    }

    private final Theme skin;
    private final SlotSkin slots;

    public NativeMenuScreen(
            M menu,
            Inventory inventory,
            Component title,
            int w,
            int h,
            Theme theme,
            SlotSkin slots) {
        super(menu, inventory, title, w, h);
        skin = theme;
        this.slots = slots;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g) {
        super.extractBackground(g);
        var c = new MinecraftCanvas(g, font, null);
        c.frame(
                new Box(leftPos - 7, topPos - 19, imageWidth + 14, imageHeight + 26),
                9,
                skin.edge(),
                skin.panel());
        g.text(font, title, leftPos, topPos - 12, skin.highlight(), false);
        for (Slot slot : menu.slots)
            if (slot.isActive()) {
                Box b = new Box(leftPos + slot.x - 1, topPos + slot.y - 1, 18, 18);
                slots.draw(c, slot, b, b.contains(g.mouseX(), g.mouseY()));
            }
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor g) {}
}
