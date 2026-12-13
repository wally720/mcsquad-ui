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

    protected final Layers layers = new Layers();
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
        Box panel = new Box(leftPos - 7, topPos - 19, imageWidth + 14, imageHeight + 26);
        layers.frame(
                () -> {
                    layers.draw("back", g, panel, artworkRevision(), a -> background(a, panel, skin));
                    int hovered = -1;
                    for (Slot slot : menu.slots)
                        if (slot.isActive() && bounds(slot).contains(g.mouseX(), g.mouseY()))
                            hovered = slot.index;
                    final int selected = hovered;
                    long stamp = 31 * artworkRevision() + selected;
                    for (Slot slot : menu.slots) stamp = stamp * 31 + (slot.isActive() ? 1 : 0);
                    layers.draw(
                            "slots",
                            g,
                            panel,
                            stamp,
                            a -> {
                                for (Slot slot : menu.slots)
                                    if (slot.isActive())
                                        slots.draw(a, slot, bounds(slot), slot.index == selected);
                            });
                    decorate(g, panel);
                });
    }

    private Box bounds(Slot slot) {
        return new Box(leftPos + slot.x - 1, topPos + slot.y - 1, 18, 18);
    }

    protected void background(Art a, Box b, Theme t) {
        a.frame(b, 9, t.edge(), t.panel());
        a.text(
                new Box(leftPos, topPos - 16, imageWidth, 14),
                title.getString(),
                t.font(),
                t.highlight(),
                1);
    }

    /** Override when artwork depends on external state or slot contents. */
    protected long artworkRevision() {
        return 0;
    }

    protected void decorate(GuiGraphicsExtractor g, Box panel) {}

    @Override
    public void removed() {
        layers.close();
        super.removed();
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor g) {}
}
