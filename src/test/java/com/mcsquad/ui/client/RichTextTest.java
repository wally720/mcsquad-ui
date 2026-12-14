package com.mcsquad.ui.client;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GlyphSource;
import net.minecraft.client.gui.font.glyphs.BakedGlyph;
import net.minecraft.client.gui.font.glyphs.EffectGlyph;
import net.minecraft.client.gui.font.glyphs.EmptyGlyph;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import org.junit.jupiter.api.Test;

class RichTextTest {
    private static final FontDescription WIDE = new FontDescription.Resource(
            Identifier.fromNamespaceAndPath("mcsquad_ui", "wide"));

    private static final Font FONT = new Font(new Font.Provider() {
        @Override public GlyphSource glyphs(FontDescription font) {
            var glyph = new EmptyGlyph(WIDE.equals(font) ? 4 : 2).bake(null);
            return new GlyphSource() {
                @Override public BakedGlyph getGlyph(int codepoint) { return glyph; }
                @Override public BakedGlyph getRandomGlyph(RandomSource random, int width) { return glyph; }
            };
        }

        @Override public EffectGlyph effect() { throw new AssertionError("Layout must not draw"); }
    });

    @Test void wrapsLocalizedTextUsingComponentFontsAndKeepsStyle() {
        var styled = Component.literal("ab").withStyle(style -> style.withFont(WIDE).withColor(0x336699));
        var translated = Component.translatableWithFallback("mcsquad_ui.test.wrap", "%s cd", styled);
        var layout = RichText.wrap(FONT, translated, 8);

        assertEquals(List.of("ab", "cd"), text(layout));
        assertEquals(8, layout.width());
        assertEquals(FONT.lineHeight, layout.lineHeight());
        assertEquals(2 * FONT.lineHeight, layout.height());
        layout.lines().getFirst().accept((index, style, codepoint) -> {
            assertEquals(WIDE, style.getFont());
            assertEquals(0x336699, style.getColor().getValue());
            return true;
        });
    }

    @Test void keepsBlankLogicalLinesAndTrailingNewlines() {
        var layout = RichText.wrap(FONT, List.of(Component.empty(), Component.literal("a\n\nb\n")), 20);
        assertEquals(List.of("", "a", "", "b", ""), text(layout));
        assertEquals(5 * FONT.lineHeight, layout.height());
        assertEquals(0, RichText.wrap(FONT, List.of(), 20).height());
    }

    @Test void customSpacingUsesTheSameStepForDrawingAndMeasurement() {
        var styled = Component.translatableWithFallback("mcsquad_ui.test.spacing", "ab\n\ncd")
                .withStyle(style -> style.withBold(true).withColor(0x336699));
        var layout = RichText.wrap(FONT, styled, 20, 11);
        assertEquals(List.of("ab", "", "cd"), text(layout));
        assertEquals(11, layout.lineHeight());
        assertEquals(0, layout.lineOffset(0));
        assertEquals(11, layout.lineOffset(1));
        assertEquals(22, layout.lineOffset(2));
        assertEquals(33, layout.height());
        layout.lines().getLast().accept((index, style, codepoint) -> {
            assertTrue(style.isBold());
            assertEquals(0x336699, style.getColor().getValue());
            return true;
        });
        assertEquals(11, RichText.wrap(FONT, List.of(Component.empty()), 20, 11).height());
        assertThrows(IllegalArgumentException.class, () -> RichText.wrap(FONT, styled, 20, 0));
        assertThrows(IllegalArgumentException.class, () -> RichText.wrap(FONT, List.of(), 20, -1));
    }

    private static List<String> text(RichText.Layout layout) {
        var result = new ArrayList<String>();
        for (var line : layout.lines()) {
            var text = new StringBuilder();
            line.accept((index, style, codepoint) -> {
                text.appendCodePoint(codepoint);
                return true;
            });
            result.add(text.toString());
        }
        return result;
    }
}
