package com.mcsquad.ui.client;

import com.mcsquad.ui.*;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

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

    /** Optional Art painters. Return null for native decorations and tooltips. */
    public interface Details {
        default Box tooltipBox(Slot slot, Box anchor, int width, int height) {
            return StudioFit.tooltip(anchor, width, height, 130, 36);
        }

        void tooltip(Art art, Slot slot, Box area, java.util.List<Component> lines);

        void quantity(Art art, Slot slot, Box area, String text);
    }

    protected Details details() { return null; }

    private final Layers foreground = new Layers();
    private Slot tip;
    private final java.util.List<SlotWidget> widgets = new java.util.ArrayList<>();

    @Override
    protected void updateSlotWidgets() {
        widgets.clear();
        for (Slot slot : menu.slots) widgets.add(new StyledSlot(slot));
        setSlotWidgets(widgets);
    }

    private final class StyledSlot extends SlotWidget {
        private ItemStack preview;
        private String override;

        StyledSlot(Slot slot) {
            super(slot, NativeMenuScreen.this.minecraft, imageWidth, leftPos, topPos,
                    SlotWidget.defaultTooltip(NativeMenuScreen.this.minecraft));
        }

        @Override
        public void overrideItemToRender(ItemStack stack, String count) {
            super.overrideItemToRender(stack, count);
            preview = stack;
            override = count;
        }

        @Override
        protected void extractSlotHighlight(GuiGraphicsExtractor g, Identifier sprite) {
            // SlotSkin paints the same geometry for hover and keyboard focus.
        }

        @Override
        protected void extractTooltipForNextRenderPass(GuiGraphicsExtractor g) {
            if (details() == null || !slot().hasItem() || !menu.getCarried().isEmpty()) {
                super.extractTooltipForNextRenderPass(g);
            } else if (slot().isActive() && (isHovered() ||
                    (isFocused() && minecraft.getLastInputType().isKeyboard()))) {
                tip = slot();
            }
        }

        @Override
        protected void extractWidgetRenderState(GuiGraphicsExtractor g) {
            Slot slot = slot();
            ItemStack stack = preview == null ? slot.getItem() : preview;
            Details painter = details();
            if (painter == null || stack.isEmpty() || !slot.isActive()) {
                super.extractWidgetRenderState(g);
                return;
            }
            int x = getX() + 1, y = getY() + 1, seed = slot.x + slot.y * imageWidth;
            if (slot.isFake()) g.fakeItem(stack, x, y, seed);
            else g.item(stack, x, y, seed);
            // Empty count string preserves the native durability, cooldown and mod decorators.
            g.itemDecorations(minecraft.font, stack, x, y, "");
            String text = override != null ? override : Integer.toString(stack.getCount());
            if (stack.getCount() != 1 || override != null) {
                Box area = bounds(slot);
                foreground.draw("count/" + slot.index, g, area,
                        31 * artworkRevision() + text.hashCode(),
                        a -> painter.quantity(a, slot, area, text));
            }
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g) {
        tip = null;
        foreground.frame(() -> {
            super.extractRenderState(g);
            afterItems(g);
            Details painter = details();
            if (tip == null || painter == null) return;
            Slot current = tip;
            var lines = getTooltipFromItem(minecraft, current.getItem());
            Box b = painter.tooltipBox(current, bounds(current), width, height);
            long key = (artworkRevision() * 31 + current.index) * 31 + lines.hashCode() * 31L + current.getItem().getCount();
            g.nextStratum();
            foreground.draw("tooltip", g, b, key, a -> painter.tooltip(a, current, b, lines));
        });
    }

    protected void afterItems(GuiGraphicsExtractor g) {}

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
                        if (slot.isActive() && (minecraft.getLastInputType().isKeyboard()
                                ? widgets.get(slot.index).isFocused()
                                : slot.isHighlightable() && bounds(slot).contains(g.mouseX(), g.mouseY())))
                            hovered = slot.index;
                    final int selected = hovered;
                    long stamp = 31 * artworkRevision() + selected;
                    for (Slot slot : menu.slots) stamp = stamp * 31 + (slot.isActive() ? 1 : 0);
                    for (var widget : widgets)
                        stamp = stamp * 31 + (quickCraftSlots.contains(widget) ? 1 : 0);
                    layers.draw(
                            "slots",
                            g,
                            panel,
                            stamp,
                            a -> {
                                for (Slot slot : menu.slots)
                                    if (slot.isActive())
                                        slots.draw(a, slot, bounds(slot), slot.index == selected || quickCraftSlots.contains(widgets.get(slot.index)));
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
        foreground.close();
        layers.close();
        super.removed();
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor g) {}
}
