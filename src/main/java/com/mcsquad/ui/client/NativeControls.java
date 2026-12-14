package com.mcsquad.ui.client;

import com.mcsquad.ui.Box;
import com.mcsquad.ui.Node;
import com.mcsquad.ui.Scene;
import com.mcsquad.ui.Theme;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;

/** Action widgets for an existing native screen. The screen owns registration, input and rendering. */
public final class NativeControls implements AutoCloseable {
    @FunctionalInterface
    public interface Painter {
        /** Draw this action's face during native widget extraction. */
        void draw(GuiGraphicsExtractor graphics, Button button, Node node);
    }

    private final Theme theme;
    private final BooleanSupplier enabled;
    private final List<Control> controls = new ArrayList<>();

    public NativeControls(Theme theme) {
        this(theme, () -> true);
    }

    NativeControls(Theme theme, BooleanSupplier enabled) {
        this.theme = theme;
        this.enabled = enabled;
    }

    /**
     * Create a native Button for a fresh action node at absolute GUI bounds.
     * Register it once through the screen's normal widget API.
     * The caller arranges space for other native widgets.
     */
    public Button addControl(Node node, Box area, Component name, Component help) {
        return addControl(node, area, name, help, null);
    }

    /** Use an existing native renderer for the face; the widget still owns input and narration. */
    public Button addControl(Node node, Box area, Component name, Component help, Painter painter) {
        switch (node.kind) {
            case BUTTON, ICON_BUTTON, IMAGE_BUTTON, CHECKBOX, TOGGLE -> {}
            default -> throw new IllegalArgumentException("Expected an action control");
        }
        if (area.w() == 0 || area.h() == 0)
            throw new IllegalArgumentException("Control must have a positive size");
        Button.Builder<?> builder = Button.builder(name, button -> ((Control) button).activate())
                .bounds(area.x(), area.y(), area.w(), area.h());
        if (help != null) builder.tooltip(Tooltip.create(help));
        Scene scene = new Scene(node);
        try {
            scene.layout(area);
            Control button = new Control(builder, scene, node, area, painter);
            controls.add(button);
            return button;
        } catch (RuntimeException | Error failure) {
            try (Scene mounted = scene) {
                throw failure;
            }
        }
    }

    void checkOverlap(Box area) {
        for (Control control : controls) checkOverlap(area, control.bounds());
    }

    static void checkOverlap(Box a, Box b) {
        Box overlap = a.intersect(b);
        if (overlap.w() > 0 && overlap.h() > 0)
            throw new IllegalArgumentException("Control overlaps another input");
    }

    private final class Control extends Button {
        private final Scene scene;
        private final Node node;
        private final Painter painter;
        private final Layers face;
        private Box area;
        private boolean retired;

        Control(Builder<?> builder, Scene scene, Node node, Box area, Painter painter) {
            super(builder);
            this.scene = scene;
            this.node = node;
            this.area = area;
            this.painter = painter;
            face = painter == null ? new Layers() : null;
        }

        @Override
        public boolean isVisible() {
            return !retired && super.isVisible();
        }

        @Override
        public boolean isActive() {
            return !retired && super.isActive() && !node.disabled() && enabled.getAsBoolean();
        }

        @Override
        public boolean keyPressed(KeyEvent event) {
            if (event.repeat() && event.isSelection()) return isActive();
            return super.keyPressed(event);
        }

        @Override
        public void updateWidgetNarration(NarrationElementOutput output) {
            if (isActive()) {
                super.updateWidgetNarration(output);
            } else {
                output.add(NarratedElementType.TITLE, createNarrationMessage());
            }
        }

        private Box bounds() {
            if (area.x() == getX() && area.y() == getY()
                    && area.w() == getWidth() && area.h() == getHeight()) return area;
            return new Box(getX(), getY(), getWidth(), getHeight());
        }

        private void updateLayout() {
            area = bounds();
            scene.layout(area);
        }

        private void activate() {
            if (!isActive()) return;
            updateLayout();
            scene.focusControl(true);
            try {
                scene.activate();
            } finally {
                if (!retired) scene.focusControl(isActive() && isFocused());
            }
        }

        @Override
        protected void extractContents(GuiGraphicsExtractor g) {
            if (retired) return;
            boolean active = isActive();
            updateLayout();
            scene.focusControl(active && isFocused());
            boolean hovered = active && isHovered();
            double x = hovered ? g.mouseX() : Double.NaN;
            double y = hovered ? g.mouseY() : Double.NaN;
            long revision = scene.revision(x, y);
            if (painter != null) {
                painter.draw(g, this, node);
            } else {
                face.frame(() -> face.draw("control", g, area, revision,
                        art -> scene.draw(art, theme, x, y)));
            }
        }

        private void retire() {
            retired = true;
            active = false;
        }

        private void release() {
            try (Scene mounted = scene; Layers layers = face) {
                // Close both resources even if an unmount callback fails.
            }
        }
    }

    /**
     * Retire a control owned by this bridge, returning false if it is absent.
     * The host screen remains responsible for clearing focus and unregistering the widget.
     */
    public boolean removeControl(Button button) {
        if (!(button instanceof Control control) || !controls.remove(control)) return false;
        control.retire();
        control.release();
        return true;
    }

    /** Release current controls on screen rebuild or removal. The bridge can then be reused. */
    @Override
    public void close() {
        List<Control> retired = List.copyOf(controls);
        controls.clear();
        retired.forEach(Control::retire);
        RuntimeException failure = null;
        for (Control button : retired) {
            try {
                button.release();
            } catch (RuntimeException error) {
                if (failure == null) failure = error;
                else if (failure != error) failure.addSuppressed(error);
            }
        }
        if (failure != null) throw failure;
    }
}
