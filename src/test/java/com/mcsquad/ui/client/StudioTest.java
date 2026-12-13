package com.mcsquad.ui.client;

import static org.junit.jupiter.api.Assertions.*;

import com.mcsquad.ui.*;

import org.junit.jupiter.api.Test;

import java.util.*;

class StudioTest {
    @Test
    void catalog() {
        assertEquals(19, Catalog.names.length);
        assertEquals(19, Set.of(Catalog.names).size());
        assertEquals(19, Catalog.examples.length);
        for (int i = 0; i < 19; i++) {
            var n = Catalog.make(i, () -> {}, () -> .5);
            try (var s = new Scene(n)) {
                s.layout(new Box(0, 0, 160, 100));
                assertTrue(s.components() >= 1);
                assertTrue(n.mounted());
                assertFalse(Catalog.examples[i].isBlank());
            }
            assertFalse(n.mounted());
        }
    }

    @Test
    void relativeAndFixed() {
        assertEquals(30, Responsive.fixed(60).resolve(30));
        var rule = new Responsive(.25, 50, 200);
        assertEquals(50, rule.resolve(100));
        assertEquals(100, rule.resolve(400));
        assertEquals(200, rule.resolve(2000));
        assertThrows(IllegalArgumentException.class, () -> new Responsive(Double.NaN, 1, 2));
    }

    @Test
    void breakpoints() {
        assertEquals(Node.Kind.ROW, Responsive.flow(480, 480, 4).kind);
        assertEquals(Node.Kind.COLUMN, Responsive.flow(479, 480, 4).kind);
        assertEquals(2, Responsive.fit(new Box(0, 0, 1280, 720), 640, 360));
    }

    @Test
    void layerBudget() {
        assertEquals(12L * 3840 * 2160, Layers.estimate(new Box(0, 0, 960, 540), 4));
        assertThrows(
                ArithmeticException.class,
                () -> Layers.estimate(new Box(0, 0, Integer.MAX_VALUE, Integer.MAX_VALUE), 4));
        var layers = new Layers(null);
        layers.budget(10);
        assertThrows(IllegalArgumentException.class, () -> layers.budget(0));
        layers.close();
        layers.close();
        assertEquals(0, layers.reserved());
    }

    @Test
    void csvSchema() {
        var row = new Profiler.Sample("hud", 10, 100, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11);
        assertEquals("hud,10,100,2,3,4,5,6,7,8,9,10,11", row.csv());
    }

    @Test
    void studioOff() {
        assertFalse(Profiler.studioEnabled());
    }
}
