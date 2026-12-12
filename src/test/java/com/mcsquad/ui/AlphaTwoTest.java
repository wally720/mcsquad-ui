package com.mcsquad.ui;

import static com.mcsquad.ui.Node.*;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import java.awt.Font;
import java.awt.image.BufferedImage;
import java.nio.IntBuffer;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

class AlphaTwoTest {
    final Box area = new Box(0, 0, 200, 100);

    @Test
    void r01StaticAndObservable() {
        int[] model = {0};
        try (Scene scene = new Scene(label(() -> "n=" + model[0]))) {
            scene.layout(area);
            long a = scene.revision(0, 0);
            for (int i = 0; i < 10000; i++) assertEquals(a, scene.revision(i, 2));
            model[0]++;
            assertTrue(scene.revision(0, 0) > a);
        }
    }

    @Test
    void r01IsolatedAnimation() {
        Node animated = button("ok", () -> {});
        try (Scene s = new Scene(animated)) {
            s.layout(area);
            long before = s.revision(-1, -1);
            animated.layeredTransform(new Pose(2, 1, .9, .2));
            assertEquals(before, s.revision(-1, -1));
            assertNotEquals(before, s.revision(100, 50));
        }
    }

    @Test
    void r02RGBA() {
        IntBuffer result = IntBuffer.allocate(4);
        Pixels.pack(new int[] {0x12345678, 0xffffffff, 0, 0x80123456}, new int[2], result);
        assertArrayEquals(new int[] {0x12785634, 0xffffffff, 0, 0x80563412}, result.array());
    }

    @Test
    void r03NestedHit() {
        Node item = button("hit", () -> {}).size(40, 10).transform(new Pose(30, 0, 1, Math.PI / 2));
        try (Scene s = new Scene(panel(panel(item).transform(new Pose(10, 0, 1, 0))))) {
            s.layout(area);
            assertFalse(s.down(100, 50));
            assertTrue(s.down(140, 68));
            assertFalse(s.down(150, 50));
            var p = item.screen(101, 53);
            var q = item.local(p.x(), p.y());
            assertEquals(101, q.x(), .001);
            assertEquals(53, q.y(), .001);
        }
    }

    @Test
    void r04FullDensity() {
        var image = new BufferedImage(800, 400, 2);
        try (Art a = new Art(image, 4, null, null)) {
            a.fill(new Box(199, 99, 1, 1), 0xffffffff);
            assertEquals(-1, image.getRGB(799, 399));
            assertEquals(0, image.getRGB(795, 399));
        }
    }

    @Test
    void r05Window() {
        AtomicInteger count = new AtomicInteger();
        Node rows =
                virtualList(
                        1_000_000,
                        20,
                        i -> {
                            count.incrementAndGet();
                            return button("" + i, () -> {});
                        });
        try (Scene s = new Scene(rows)) {
            s.layout(area);
            assertEquals(5, count.get());
            s.down(5, 5);
            s.wheel(5, 5, 10000001);
            assertNull(s.focused());
            assertEquals("500000", rows.children.getFirst().caption());
            assertEquals(6, rows.children.size());
            s.wheel(5, 5, -20);
            assertEquals("499999", rows.children.getFirst().caption());
            s.wheel(5, 5, 10000000);
            assertEquals("999999", rows.children.getLast().caption());
            assertTrue(count.get() < 20);
        }
    }

    @Test
    void r06CaretAndSelection() {
        var n = textField("hint", v -> {});
        n.value("Aurelia");
        var image = new BufferedImage(200, 100, 2);
        try (Scene scene = new Scene(n)) {
            scene.layout(area);
            scene.down(50, 50);
            int[] totals = new int[3];
            for (int i = 0; i < 3; i++) {
                n.selection(4, i == 2 ? 0 : 4, i > 0);
                try (Art a = new Art(image, 1, k -> new Font("Dialog", 0, 12), null)) {
                    a.editor(n, Theme.night());
                }
                for (int p : image.getRGB(0, 0, 200, 100, null, 0, 200)) if (p != 0) totals[i]++;
            }
            assertTrue(totals[0] < totals[1] && totals[1] < totals[2]);
            assertEquals(0, n.insertion(6, 50));
            assertEquals(7, n.insertion(192, 50));
        }
    }

    @Test
    void r07Lifecycle() {
        AtomicInteger live = new AtomicInteger();
        for (int i = 0; i < 1000; i++) {
            Node rows =
                    virtualList(
                            50000,
                            20,
                            j ->
                                    label("row")
                                            .lifecycle(
                                                    live::incrementAndGet, live::decrementAndGet));
            try (Scene s = new Scene(rows)) {
                s.layout(area);
                s.layout(area.inset(20));
                s.wheel(50, 50, 200);
            }
            assertEquals(0, live.get());
        }
    }

    @Test
    void popupGeometryAndPainter() {
        Node one = toast("1").size(80, 16), two = toast("2").size(80, 16);
        AtomicInteger calls = new AtomicInteger();
        Node menu =
                dropdown(List.of("A", "B"), i -> {})
                        .size(60, 15)
                        .menu(
                                13,
                                (c, n, t, b, h) -> {
                                    assertEquals(26, b.h());
                                    calls.incrementAndGet();
                                });
        try (Scene s = new Scene(panel(one, two, menu));
                Art a =
                        new Art(
                                new BufferedImage(200, 100, 2),
                                1,
                                k -> new Font("Dialog", 0, 12),
                                null)) {
            s.layout(area);
            assertEquals(0, one.bounds().intersect(two.bounds()).h());
            s.down(100, 50);
            s.up(100, 50);
            s.draw(a, Theme.night(), 0, 0);
            assertEquals(1, calls.get());
        }
    }
}
