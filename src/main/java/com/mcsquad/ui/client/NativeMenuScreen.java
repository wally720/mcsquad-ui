package com.mcsquad.ui.client;

import com.mcsquad.ui.*;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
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

        /** Return the maximum scroll offset after drawing the visible text. */
        default int tooltipPage(Art art, Slot slot, Box area,
                java.util.List<Component> lines, int offset) {
            tooltip(art, slot, area, lines);
            return 0;
        }

        default Box tooltipBox(Slot slot, Box anchor, int width, int height,
                java.util.List<Component> lines) {
            return tooltipBox(slot, anchor, width, height);
        }

        default boolean customCursor() { return false; }

        default void carried(Art art, ItemStack stack, Box area, String text) {}

        void quantity(Art art, Slot slot, Box area, String text);
    }

    protected Details details() { return null; }

    private final Layers foreground = new Layers();
    private Slot tip, previousTip;
    private int offset, maxOffset;
    private long previousKey;

    @Override
    public boolean mouseScrolled(double x, double y, double dx, double dy) {
        if (super.mouseScrolled(x, y, dx, dy)) return true;
        if (tip == null || maxOffset == 0 || dy == 0 || !bounds(tip).contains(x, y)) return false;
        offset = Math.clamp(offset + (dy > 0 ? -1 : 1), 0, maxOffset);
        return true;
    }

    @Override
    public void extractCarriedItem(GuiGraphicsExtractor g) {
        var painter = details();
        var stack = menu.getCarried();
        // Minecraft owns keyboard interpolation and the private quick-craft remainder.
        if (painter == null || !painter.customCursor() || stack.getCount() <= 1 ||
                minecraft.getLastInputType().isKeyboard() || quickCraftSlots.size() > 1) {
            super.extractCarriedItem(g);
            return;
        }
        int x = g.mouseX() - 8, y = g.mouseY() - 8;
        g.nextStratum();
        g.item(stack, x, y);
        g.itemDecorations(font, stack, x, y, "");
        var area = new Box(0, 0, 18, 18);
        g.pose().pushMatrix();
        try {
            g.pose().translate(x - 1, y - 1);
            foreground.draw("cursor", g, area, stackKey(stack),
                    a -> painter.carried(a, stack, area, Integer.toString(stack.getCount())));
        } finally {
            g.pose().popMatrix();
        }
    }

    private long stackKey(ItemStack stack) {
        return (artworkRevision() * 31 + ItemStack.hashItemAndComponents(stack)) * 31 + stack.getCount();
    }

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
                        31 * stackKey(stack) + text.hashCode(),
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
            if (tip == null || painter == null) {
                previousTip = null;
                return;
            }
            Slot current = tip;
            var lines = getTooltipFromItem(minecraft, current.getItem());
            Box b = painter.tooltipBox(current, bounds(current), width, height, lines);
            long key = (artworkRevision() * 31 + current.index) * 31 + lines.hashCode() * 31L + current.getItem().getCount();
            if (previousTip != current || previousKey != key) offset = maxOffset = 0;
            previousTip = current;
            previousKey = key;
            g.nextStratum();
            foreground.draw("tooltip", g, b, key * 31 + offset, a -> {
                maxOffset = Math.max(0, painter.tooltipPage(a, current, b, lines, offset));
                offset = Math.min(offset, maxOffset);
            });
        });
    }

    protected void afterItems(GuiGraphicsExtractor g) {}

    protected final Layers layers = new Layers();
    private final Theme skin;
    private final SlotSkin slots;

    private final MenuLayout.Margins margins;
    private final java.util.List<MenuButton> controls = new java.util.ArrayList<>();

    protected final MenuLayout menuLayout() {
        return MenuLayout.fit(new Box(leftPos, topPos, imageWidth, imageHeight), width, height, margins);
    }

    /** Call after super.init(). Supply a fresh action node and absolute GUI bounds. */
    protected final Button addControl(Node node, Box area, Component name, Component help) {
        switch (node.kind) {
            case BUTTON, ICON_BUTTON, IMAGE_BUTTON, CHECKBOX, TOGGLE -> {}
            default -> throw new IllegalArgumentException("Expected an action control");
        }
        if (area.w() == 0 || area.h() == 0 || !menuLayout().menu().intersect(area).equals(area))
            throw new IllegalArgumentException("Control outside menu");
        for (Slot slot : menu.slots) checkOverlap(area, bounds(slot));
        for (MenuButton other : controls) checkOverlap(area, other.area);
        Scene scene = new Scene(node);
        scene.layout(area);
        Button.Builder<?> builder = Button.builder(name, button -> {
            if (button.isActive()) {
                scene.focusControl(true);
                scene.activate();
            }
        }).bounds(area.x(), area.y(), area.w(), area.h());
        if (help != null) builder.tooltip(Tooltip.create(help));
        MenuButton button = new MenuButton(builder, scene, node, area);
        controls.add(button);
        return addRenderableWidget(button);
    }

    private static void checkOverlap(Box a, Box b) {
        Box overlap = a.intersect(b);
        if (overlap.w() > 0 && overlap.h() > 0)
            throw new IllegalArgumentException("Control overlaps another input");
    }

    private final class MenuButton extends Button {
        final Scene scene;
        final Node node;
        final Box area;
        final Layers face = new Layers();

        MenuButton(Builder<?> builder, Scene scene, Node node, Box area) {
            super(builder);
            this.scene = scene;
            this.node = node;
            this.area = area;
        }

        @Override
        public boolean isActive() {
            return super.isActive() && !node.disabled() && menu.getCarried().isEmpty();
        }

        @Override
        public boolean keyPressed(net.minecraft.client.input.KeyEvent event) {
            if (event.repeat() && event.isSelection()) return isActive();
            return super.keyPressed(event);
        }

        @Override
        protected void extractContents(GuiGraphicsExtractor g) {
            boolean active = isActive();
            scene.layout(area);
            scene.focusControl(active && isFocused());
            int x = active && isHovered() ? g.mouseX() : -1;
            int y = active && isHovered() ? g.mouseY() : -1;
            face.frame(() -> face.draw("control", g, area, scene.revision(x, y),
                    art -> scene.draw(art, skin, x, y)));
        }
    }

    private void releaseControls() {
        RuntimeException failure = null;
        for (MenuButton button : controls) {
            button.active = false;
            try (Scene scene = button.scene; Layers face = button.face) {
                // Close both resources even if a lifecycle callback fails.
            } catch (RuntimeException error) {
                if (failure == null) failure = error;
                else if (failure != error) failure.addSuppressed(error);
            }
        }
        controls.clear();
        if (failure != null) throw failure;
    }

    @Override
    protected void init() {
        releaseControls();
        super.init();
    }

    public NativeMenuScreen(
            M menu,
            Inventory inventory,
            Component title,
            int w,
            int h,
            Theme theme,
            SlotSkin slots) {
        this(menu, inventory, title, w, h, theme, slots, MenuLayout.Margins.DEFAULT);
    }

    public NativeMenuScreen(M menu, Inventory inventory, Component title, int w, int h,
            Theme theme, SlotSkin slots, MenuLayout.Margins margins) {
        super(menu, inventory, title, w, h);
        this.margins = java.util.Objects.requireNonNull(margins);
        skin = theme;
        this.slots = slots;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g) {
        super.extractBackground(g);
        Box panel = menuLayout().panel();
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
        try (layers; foreground) {
            releaseControls();
        } finally {
            super.removed();
        }
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor g) {}
}
