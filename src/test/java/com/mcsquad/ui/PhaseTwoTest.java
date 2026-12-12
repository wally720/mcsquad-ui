package com.mcsquad.ui;

import static com.mcsquad.ui.Node.*;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import java.awt.Font;
import java.awt.image.BufferedImage;
import java.util.*;

class PhaseTwoTest {
    private static final Box area = new Box(0, 0, 120, 100);
    private final BufferedImage buffer = new BufferedImage(120, 100, BufferedImage.TYPE_INT_ARGB);

    private Art art() {
        return new Art(buffer, 1, k -> new Font("SansSerif", 0, 12), k -> buffer);
    }

    @Test
    void dynamicTreeKeepsFieldAndFocus() {
        Node field = textField("", s -> {}), root = column(0, field);
        try (Scene scene = new Scene(root)) {
            scene.layout(area);
            scene.down(5, 5);
            scene.up(5, 5);
            assertTrue(scene.hasTextFields());
            field.value("Á");
            Node sibling = button("a", () -> {});
            root.add(sibling);
            scene.layout(area);
            assertSame(field, scene.focused());
            assertEquals("Á", field.value());
            root.remove(sibling);
            assertSame(field, scene.focused());
            assertFalse(sibling.mounted());
            root.remove(field);
            assertFalse(scene.hasTextFields());
            assertNull(scene.focused());
            assertFalse(field.mounted());
            assertThrows(IllegalArgumentException.class, () -> root.add(root));
        }
    }

    @Test
    void modalRestoresFocus() {
        Node base = button("parent", () -> fail()),
                root = panel(base),
                child = button("ok", () -> {});
        try (Scene s = new Scene(root)) {
            s.layout(area);
            s.tab(false);
            root.add(dialog(child).size(60, 40));
            assertFalse(s.down(1, 1));
            s.tab(false);
            assertSame(child, s.focused());
            assertTrue(s.escape());
            assertSame(base, s.focused());
            base.disabled(true);
            assertFalse(s.activate());
            assertFalse(s.down(50, 40));
        }
    }

    @Test
    void overflowReservesLast() {
        Node a = panel().size(100, 0), b = panel(), c = panel().size(140, 0);
        try (Scene s = new Scene(row(3, a, b, c))) {
            s.layout(area);
            for (Node n : List.of(a, b, c)) assertTrue(n.visible().w() > 0);
            assertEquals(120, c.bounds().right());
        }
    }

    @Test
    void stressAndInvalidation() {
        Node root = scrollView(1);
        for (int i = 0; i < 5000; i++) root.add(label("Vista " + i).size(0, 18));
        try (Scene s = new Scene(root);
                Art a = art()) {
            Theme theme = Theme.night();
            long start = System.nanoTime();
            s.layout(area);
            long placed = System.nanoTime();
            for (int i = 0; i < 10000; i++) s.layout(area);
            long cached = System.nanoTime();
            assertEquals(1, s.layoutPasses());
            root.children.getLast().size(0, 19);
            s.draw(a, theme, -1, -1);
            assertEquals(2, s.layoutPasses());
            for (int i = 0; i < 20; i++) s.draw(a, theme, -1, -1);
            assertEquals(2, s.layoutPasses());
            System.out.printf(
                    "5000 nodes, first layout %d ns, 10000 cached %d ns, invalidation and 21"
                            + " clipped draws %d ns%n",
                    placed - start, cached - placed, System.nanoTime() - cached);
        }
    }

    @Test
    void dropdownAndSlider() {
        Node menu = dropdown(List.of("a", "b"), i -> {}).size(0, 20), slide = slider(.5, v -> {});
        try (Scene s = new Scene(column(0, menu, slide))) {
            s.layout(area);
            s.down(1, 1);
            s.up(1, 1);
            assertTrue(menu.selected());
            s.down(10, 49);
            assertEquals(1, menu.index());
            assertFalse(menu.selected());
            s.down(60, 80);
            assertTrue(s.drag(200));
            assertEquals(1, slide.fraction());
            s.step(-1);
            assertEquals(.95, slide.fraction());
        }
    }

    @Test
    void antialiasAndRadii() {
        try (Art a = art()) {
            a.paint(Art.corners(area, 30, 0, 0, 0), Art.rgba(-1));
            assertEquals(0, buffer.getRGB(0, 0));
            assertEquals(-1, buffer.getRGB(119, 0));
            assertTrue(
                    Arrays.stream(buffer.getRGB(0, 0, 31, 31, null, 0, 31))
                            .anyMatch(v -> (v >>> 24) > 0 && (v >>> 24) < 255));
        }
    }

    @Test
    void textLayout() {
        try (Art a = art()) {
            var f = new Font("Serif", 0, 15);
            assertTrue(a.measure(f, "¡Año, pingüino!") > 10);
            assertEquals(2, a.lines(f, "Árbol\nCafé", 110, true).size());
            assertTrue(a.lines(f, "uno dos tres cuatro", 42, true).size() > 1);
            assertTrue(a.shorten(f, "demasiado largo", 32).endsWith("…"));
            a.type(
                    area,
                    "¿Quién?",
                    new Art.Type(f, 20, .1f, 2, Anchor.END, Anchor.END, true, true),
                    -1);
            assertTrue(
                    Arrays.stream(buffer.getRGB(0, 0, 120, 100, null, 0, 120))
                            .anyMatch(i -> i != 0));
        }
    }

    @Test
    void layersAndBlur() {
        try (Art a = art()) {
            a.layer(50, 50, 2, Math.PI, .5, () -> a.fill(new Box(0, 0, 6, 6), -1));
            assertEquals(128, buffer.getRGB(47, 47) >>> 24);
            var blurred = Art.blur(buffer, 5);
            assertTrue((blurred.getRGB(51, 47) >>> 24) > 0);
            var masked = Art.mask(blurred, Art.circle(47, 47, 3));
            assertEquals(0, masked.getRGB(51, 47));
        }
    }

    @Test
    void timeNotFrames() {
        var tween = new Motion(5, 2, Motion.SMOOTH);
        assertEquals(.5, tween.at(6));
        for (int i = 0; i < 300; i++) tween.at(5 + i / 300d);
        assertEquals(.5, tween.at(6));
        assertEquals(1, tween.at(9));
        assertEquals(0xff808080, Motion.color(0xff000000, -1, .5));
    }

    @Test
    void pressedDiffers() {
        Node button = button("OK", () -> {});
        try (Scene s = new Scene(button);
                Art a = art()) {
            s.layout(area);
            s.draw(a, Theme.night(), -1, -1);
            int normal = buffer.getRGB(20, 20);
            s.down(20, 20);
            s.draw(a, Theme.night(), 20, 20);
            assertNotEquals(normal, buffer.getRGB(20, 20));
        }
    }
}
