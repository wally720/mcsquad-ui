package com.mcsquad.ui.client;

import com.mcsquad.ui.Box;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.client.gui.screens.inventory.tooltip.DefaultTooltipPositioner;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/** Client-side text using Minecraft's font, language, styles and visual order. */
public final class RichText {
    private RichText() {}

    /** Wraps each logical line, preserving explicit newlines and blank lines. */
    public static Layout wrap(Font font, List<? extends Component> text, int maxWidth) {
        if (maxWidth <= 0) throw new IllegalArgumentException("maxWidth must be positive");
        var lines = text.stream().flatMap(component -> {
            var wrapped = font.split(component, maxWidth);
            return (wrapped.isEmpty() ? List.of(FormattedCharSequence.EMPTY) : wrapped).stream();
        }).toList();
        int width = lines.stream().mapToInt(font::width).max().orElse(0);
        return new Layout(font, lines, width);
    }

    public static Layout wrap(Font font, Component text, int maxWidth) {
        return wrap(font, List.of(text), maxWidth);
    }

    /** A measured snapshot. Rebuild it after text, language or font resources change. */
    public static final class Layout {
        private final Font font;
        private final List<FormattedCharSequence> lines;
        private final int width;

        private Layout(Font font, List<FormattedCharSequence> lines, int width) {
            this.font = font;
            this.lines = lines;
            this.width = width;
        }

        public List<FormattedCharSequence> lines() { return lines; }
        public int width() { return width; }
        public int height() { return lines.size() * font.lineHeight; }

        /** Draws at the line origin. Use opaque white to preserve native style colors. */
        public void draw(GuiGraphicsExtractor g, int x, int y, int color, boolean shadow) {
            for (var line : lines) {
                g.text(font, line, x, y, color, shadow);
                y += font.lineHeight;
            }
        }

        public void tooltip(GuiGraphicsExtractor g, int x, int y) {
            tooltip(g, Optional.empty(), DefaultTooltipPositioner.INSTANCE, x, y, false, null, 0);
        }

        /** Queues a native tooltip; the optional component uses Minecraft's native client factory. */
        public void tooltip(GuiGraphicsExtractor g, Optional<TooltipComponent> component,
                ClientTooltipPositioner positioner, int x, int y, boolean replaceExisting,
                @Nullable Identifier style, int linesBeforeExtraSpace) {
            g.setTooltipForNextFrame(font, lines, component, positioner, x, y,
                    replaceExisting, style, linesBeforeExtraSpace);
        }
    }

    /** Queues the actual item tooltip, preserving the native and NeoForge item paths. */
    public static void itemTooltip(GuiGraphicsExtractor g, Font font, ItemStack stack,
            ClientTooltipPositioner positioner, int x, int y) {
        g.setTooltipForNextFrame(font, stack, positioner, x, y);
    }

    /** Extracts existing native client components in the current stratum. */
    public static void tooltip(GuiGraphicsExtractor g, Font font, List<ClientTooltipComponent> components,
            ClientTooltipPositioner positioner, int x, int y, @Nullable Identifier style,
            int linesBeforeExtraSpace) {
        if (!components.isEmpty())
            g.tooltip(font, components, x, y, positioner, style, linesBeforeExtraSpace);
    }

    /** Positions a custom tooltip measured by its painter, in logical GUI pixels. */
    public static Box tooltipBounds(GuiGraphicsExtractor g, ClientTooltipPositioner positioner,
            int x, int y, int width, int height) {
        var origin = positioner.positionTooltip(g.guiWidth(), g.guiHeight(), x, y, width, height);
        return new Box(origin.x(), origin.y(), width, height);
    }
}
