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
        return wrap(font, text, maxWidth, font.lineHeight);
    }

    /** Wraps logical lines with a positive baseline step in logical GUI pixels. */
    public static Layout wrap(Font font, List<? extends Component> text, int maxWidth, int lineHeight) {
        if (maxWidth <= 0) throw new IllegalArgumentException("maxWidth must be positive");
        if (lineHeight <= 0) throw new IllegalArgumentException("lineHeight must be positive");
        var lines = text.stream().flatMap(component -> {
            var wrapped = font.split(component, maxWidth);
            return (wrapped.isEmpty() ? List.of(FormattedCharSequence.EMPTY) : wrapped).stream();
        }).toList();
        int width = lines.stream().mapToInt(font::width).max().orElse(0);
        return new Layout(font, lines, width, lineHeight);
    }

    public static Layout wrap(Font font, Component text, int maxWidth) {
        return wrap(font, List.of(text), maxWidth);
    }

    public static Layout wrap(Font font, Component text, int maxWidth, int lineHeight) {
        return wrap(font, List.of(text), maxWidth, lineHeight);
    }

    /** A measured snapshot. Rebuild it after text, language or font resources change. */
    public static final class Layout {
        private final Font font;
        private final List<FormattedCharSequence> lines;
        private final int width;
        private final int lineHeight;

        private Layout(Font font, List<FormattedCharSequence> lines, int width, int lineHeight) {
            this.font = font;
            this.lines = lines;
            this.width = width;
            this.lineHeight = lineHeight;
        }

        public List<FormattedCharSequence> lines() { return lines; }
        public int width() { return width; }
        public int lineHeight() { return lineHeight; }
        public int height() { return lineOffset(lines.size()); }

        int lineOffset(int index) { return index * lineHeight; }

        /** Draws at the line origin. Use opaque white to preserve native style colors. */
        public void draw(GuiGraphicsExtractor g, int x, int y, int color, boolean shadow) {
            for (int i = 0; i < lines.size(); i++)
                g.text(font, lines.get(i), x, y + lineOffset(i), color, shadow);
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
