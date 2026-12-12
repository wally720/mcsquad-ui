package com.mcsquad.ui;

import static com.mcsquad.ui.Node.*;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import java.util.*;

class CanvasTest implements Canvas {
    private final List<Box> spans = new ArrayList<>();
    private final Deque<Box> clips = new ArrayDeque<>();
    private final List<String> calls = new ArrayList<>();

    public void fill(Box b, int color) {
        spans.add(b);
    }

    public void gradient(Box b, int top, int bottom) {
        fail();
    }

    public void image(Box b, String id) {
        calls.add(id);
    }

    public void text(Box b, String text, String font, int color, float scale) {
        calls.add(font);
    }

    public void editor(Node n, Theme t) {
        fail();
    }

    public void pushClip(Box b) {
        clips.push(b);
    }

    public void popClip() {
        clips.pop();
    }

    private Theme theme() {
        return new Theme(
                0,
                0,
                0,
                0,
                0,
                0,
                "demo:main",
                1,
                2,
                Map.of("home", "demo:home"),
                Map.of(Kind.BUTTON, (c, n, t) -> calls.add("theme")));
    }

    @Test
    void inheritanceAndPrecedence() {
        Node tree =
                column(
                        0,
                        label("title").style(t -> t.typography("demo:title", 2, 0)),
                        label("body"),
                        Node.image("home"),
                        button("x", () -> {}),
                        button("y", () -> {}).paint((c, n, t) -> calls.add("local")));
        try (Scene s = new Scene(tree)) {
            s.layout(new Box(0, 0, 100, 100));
            s.draw(this, theme(), 1, 1);
        }
        assertEquals(List.of("demo:title", "demo:main", "demo:home", "theme", "local"), calls);
        assertTrue(clips.isEmpty());
    }

    @Test
    void clipsUnwindOnFailure() {
        try (Scene s =
                new Scene(
                        panel(
                                card().paint(
                                                (c, n, t) -> {
                                                    throw new IllegalStateException();
                                                })))) {
            s.layout(new Box(0, 0, 40, 40));
            assertThrows(IllegalStateException.class, () -> s.draw(this, theme(), 0, 0));
            assertTrue(clips.isEmpty());
        }
    }

    @Test
    void customShapeClampsSpans() {
        shape(new Box(10, 20, 3, 3), -1, y -> y - 1, y -> 4 - y);
        assertEquals(
                List.of(new Box(10, 20, 3, 1), new Box(10, 21, 3, 1), new Box(11, 22, 1, 1)),
                spans);
    }

    @Test
    void hiddenControlsCannotActivate() {
        Node a = button("a", () -> fail()).size(0, 30);
        try (Scene s = new Scene(scrollView(0, a, panel().size(0, 30)))) {
            s.layout(new Box(0, 0, 50, 20));
            s.tab(false);
            assertSame(a, s.focused());
            s.wheel(5, 5, 40);
            assertNull(s.focused());
            assertFalse(s.activate());
        }
    }
}
