package com.mcsquad.ui;

import static com.mcsquad.ui.Node.*;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import java.util.*;

class CoreTest {
    private Scene place(Node root, int w, int h) {
        Scene s = new Scene(root);
        s.layout(new Box(0, 0, w, h));
        return s;
    }

    @Test
    void edges() {
        Box b = new Box(2, 3, 5, 6);
        assertTrue(b.contains(2, 3));
        assertFalse(b.contains(7, 4));
        assertFalse(b.contains(6, 9));
        assertEquals(new Box(4, 4, 3, 1), b.intersect(new Box(4, 4, 20, 1)));
    }

    @Test
    void ownershipAndLifetime() {
        List<String> events = new ArrayList<>();
        Node child = label("a").lifecycle(() -> events.add("+a"), () -> events.add("-a"));
        Node root = panel(child).lifecycle(() -> events.add("+p"), () -> events.add("-p"));
        assertThrows(IllegalArgumentException.class, () -> panel(child));
        Scene s = new Scene(root);
        assertThrows(IllegalArgumentException.class, () -> new Scene(root));
        s.close();
        s.close();
        assertEquals(List.of("+p", "+a", "-a", "-p"), events);
    }

    @Test
    void anchorsAndSpacing() {
        Node a = label("a").size(10, 8).anchor(Anchor.CENTER, Anchor.END).margin(2);
        Node b = label("b");
        place(row(3, a, b).padding(1), 50, 20);
        assertEquals(new Box(3, 9, 10, 8), a.bounds());
        assertEquals(new Box(18, 1, 31, 18), b.bounds());
    }

    @Test
    void flexRemainder() {
        Node a = panel(), b = panel();
        place(column(1, a, b), 100, 40);
        assertEquals(19, a.bounds().h());
        assertEquals(40, b.bounds().bottom());
    }

    @Test
    void gridReflows() {
        Node a = panel(), b = panel();
        Scene s = place(grid(40, 4, a, b), 84, 50);
        assertEquals(44, b.bounds().x());
        s.layout(new Box(0, 0, 83, 50));
        assertEquals(new Box(0, 27, 83, 23), b.bounds());
    }

    @Test
    void captureAndKeyboard() {
        int[] calls = {0};
        Node a = button("go", () -> calls[0]++), b = textField("", s -> {});
        Scene s = place(row(0, a, b), 100, 20);
        assertTrue(s.down(1, 1));
        assertTrue(a.pressed());
        s.up(70, 1);
        assertEquals(0, calls[0]);
        s.tab(false);
        assertSame(b, s.focused());
        assertFalse(s.activate());
        s.tab(true);
        assertTrue(s.activate());
        assertEquals(1, calls[0]);
        s.down(-1, 2);
        assertNull(s.focused());
    }

    @Test
    void scrollClampsAndClips() {
        Node a = button("a", () -> {}).size(0, 30), b = button("b", () -> {}).size(0, 30);
        Node scroller = scrollView(0, a, b);
        Scene s = place(scroller, 50, 20);
        assertFalse(s.down(2, 31));
        assertTrue(s.wheel(1, 1, 100));
        assertEquals(40, scroller.scrollOffset());
        assertEquals(0, a.visible().h());
        assertTrue(s.down(2, 1));
        assertSame(b, s.focused());
        s.tab(true);
        assertEquals(0, scroller.scrollOffset());
        assertFalse(s.wheel(1, 1, -20));
        s.layout(new Box(0, 0, 50, 90));
        assertEquals(0, scroller.scrollLimit());
    }

    @Test
    void nestedClipping() {
        Node a = button("a", () -> {}).size(0, 70);
        place(panel(scrollView(1, a).padding(3)).padding(2), 60, 25);
        assertEquals(new Box(5, 5, 50, 15), a.visible());
    }

    @Test
    void state() {
        List<String> names = new ArrayList<>();
        Node field = textField("", names::add);
        field.value("Árbol");
        field.value("Árbol");
        assertEquals(List.of("Árbol"), names);
        assertEquals(1, progressBar(() -> 2).fraction());
        assertEquals(0, progressBar(() -> -1).fraction());
    }

    @Test
    void overlappingButtons() {
        Node a = button("a", () -> fail()), b = button("b", () -> {});
        Scene s = place(panel(a, b), 20, 20);
        s.down(1, 2);
        assertSame(b, s.focused());
        assertTrue(s.up(1, 2));
    }
}
