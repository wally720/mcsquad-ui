package com.mcsquad.ui;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class MenuTest {
    @Test void betaGeometry() {
        Box menu = new Box(10, 20, 176, 166);
        var fit = MenuLayout.fit(menu, 320, 240, MenuLayout.Margins.DEFAULT);
        assertEquals(new Box(3, 1, 190, 192), fit.panel());
        assertEquals(fit.panel(), fit.visible());
        assertEquals(new Box(7, 19, 306, 214), fit.available());
    }

    @Test void clippedMenuKeepsSlots() {
        var fit = MenuLayout.fit(new Box(-8, 5, 176, 166), 160, 100,
                new MenuLayout.Margins(2, 8, 4, 1));
        assertEquals(new Box(0, 0, 160, 100), fit.visible());
        assertEquals(new Box(0, 21, 16, 16), fit.at(8, 16, 16, 16));
        assertThrows(IllegalArgumentException.class, () -> new MenuLayout.Margins(-1, 0, 0, 0));
    }

    @Test void nativeFocusDoesNotTriggerActions() {
        int[] calls = {0};
        Node node = Node.toggle("Modo", false, value -> calls[0]++);
        for (int i = 1; i <= 2; i++) {
            try (Scene scene = new Scene(node)) {
                scene.layout(new Box(3, 4, 90, 18));
                scene.focusControl(true);
                scene.revision(4, 5);
                assertTrue(node.hovered());
                assertTrue(node.focused());
                assertTrue(scene.activate());
                scene.focusControl(false);
                assertFalse(scene.activate());
                node.disabled(true);
                scene.focusControl(true);
                assertFalse(scene.activate());
                node.disabled(false);
                assertEquals(i, calls[0]);
            }
            assertFalse(node.focused());
        }
    }
}
