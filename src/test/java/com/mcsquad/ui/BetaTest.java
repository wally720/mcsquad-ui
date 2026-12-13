package com.mcsquad.ui;

import static com.mcsquad.ui.Node.*;
import static org.junit.jupiter.api.Assertions.*;

import java.awt.Font;
import java.awt.font.FontRenderContext;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;

class BetaTest {
    @Test
    void rollbackFailedMount() {
        var root = panel();
        var bad = panel().lifecycle(() -> { throw new IllegalStateException(); }, () -> {});
        try (var scene = new Scene(root)) {
            assertThrows(IllegalStateException.class, () -> root.add(bad));
            assertFalse(bad.mounted());
            assertNull(bad.parent);
            assertEquals(1, scene.components());
        }
    }

    @Test
    void closeContinuesAfterFailure() {
        var a = label("A");
        var b = label("B").lifecycle(() -> {}, () -> { throw new IllegalStateException(); });
        var root = panel(a,b);
        var scene = new Scene(root);
        assertThrows(IllegalStateException.class, scene::close);
        assertFalse(root.mounted() || a.mounted() || b.mounted());
        assertEquals(0, scene.components());
        scene.close();
    }

    @Test
    void failedDetachStillFreesChild() {
        var bad = panel().lifecycle(() -> {}, () -> { throw new IllegalArgumentException(); });
        var root = panel(bad);
        try (var scene = new Scene(root)) {
            assertThrows(IllegalArgumentException.class, () -> root.remove(bad));
            assertNull(bad.parent);
            assertEquals(1, scene.components());
        }
    }

    @Test
    void crossThreadAttachRejectedBeforeMutation() throws Exception {
        var root = panel();
        try (var scene = new Scene(root)) {
            var error = new AtomicReference<Throwable>();
            Thread.startVirtualThread(() -> {
                try { root.add(label("X")); } catch (Throwable failure) { error.set(failure); }
            }).join();
            assertInstanceOf(IllegalStateException.class, error.get());
            assertTrue(root.children.isEmpty());
        }
    }

    @Test
    void wrapLongWordsAndKeepEmptyLines() {
        var font = new Font("Dialog", Font.PLAIN, 10);
        var ctx = new FontRenderContext(null, true, true);
        String text = "EncantamientoExtenso".repeat(30);
        var rows = TextRows.wrap(font, ctx, text, 58);
        assertEquals(text, String.join("", rows));
        assertTrue(rows.size() > 10);
        assertEquals(List.of("a","","b"), TextRows.wrap(font, ctx, "a\n\nb", 100));
        assertThrows(IllegalArgumentException.class, () -> TextRows.wrap(font, ctx, text, 0));
    }

    @Test
    void narrowColumnsKeepSurrogatePairs() {
        var rows = TextRows.wrap(new Font("Dialog", Font.PLAIN, 14),
                new FontRenderContext(null, true, true), "🌑🌕", 1);
        assertEquals("🌑🌕", String.join("", rows));
        assertTrue(rows.stream().allMatch(s -> !Character.isLowSurrogate(s.charAt(0))
                && !Character.isHighSurrogate(s.charAt(s.length()-1))));
        assertEquals(List.of("A", "B"), TextRows.wrap(new Font("Dialog", Font.PLAIN, 14),
                new FontRenderContext(null, true, true), "AB", 1));
    }
}
