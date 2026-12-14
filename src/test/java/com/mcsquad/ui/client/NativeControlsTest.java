package com.mcsquad.ui.client;

import static org.junit.jupiter.api.Assertions.*;

import com.mcsquad.ui.Box;
import com.mcsquad.ui.Node;
import com.mcsquad.ui.Theme;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import org.junit.jupiter.api.Test;

class NativeControlsTest {
    private static final Box AREA = new Box(3, 4, 90, 18);
    private static final Component NAME = Component.literal("Next page");
    private static final KeyEvent SELECT = new KeyEvent(InputConstants.KEY_RETURN, InputConstants.KEYCODE_RETURN, 0, false);
    private static final KeyEvent REPEAT = new KeyEvent(InputConstants.KEY_RETURN, InputConstants.KEYCODE_RETURN, 0, true);

    @Test void nativeFocusAndPressRespectDisabledStateAndIgnoreRepeats() {
        var calls = new AtomicInteger();
        var enabled = new AtomicBoolean(true);
        var node = Node.button("Next page", calls::incrementAndGet);
        try (var controls = new NativeControls(Theme.night(), enabled::get)) {
            var button = controls.addControl(node, AREA, NAME, null);
            var tab = new FocusNavigationEvent.TabNavigation(true);

            assertEquals(NAME, button.getMessage());
            assertSame(button, button.nextFocusPath(tab).leafComponent());
            button.nextFocusPath(tab).applyFocus(true);
            assertTrue(button.isFocused());
            assertEquals(0, calls.get());

            // Invoke Button's native press callback without requiring the game's sound system.
            button.onPress(SELECT);
            assertTrue(node.focused());
            assertTrue(button.keyPressed(REPEAT));
            assertEquals(1, calls.get());

            node.disabled(true);
            assertFalse(button.isActive());
            assertFalse(button.keyPressed(REPEAT));
            button.onPress(SELECT);
            node.disabled(false);
            enabled.set(false);
            button.setFocused(false);
            assertNull(button.nextFocusPath(tab));
            button.onPress(SELECT);
            assertEquals(1, calls.get());
        }
    }

    @Test void rebuildingRetiresOldButtonsAndReleasesTheirNodes() {
        var calls = new AtomicInteger();
        var node = Node.button("Next page", calls::incrementAndGet);
        try (var controls = new NativeControls(Theme.night())) {
            var old = controls.addControl(node, AREA, NAME, null);
            assertThrows(IllegalArgumentException.class, () -> controls.addControl(node, AREA, NAME, null));
            assertTrue(node.mounted());

            controls.close();
            assertFalse(node.mounted());
            assertFalse(old.isVisible());
            var replacement = controls.addControl(node, AREA, NAME, null);
            old.onPress(SELECT);
            replacement.onPress(SELECT);
            assertEquals(1, calls.get());
        }
        assertFalse(node.mounted());
    }

    @Test void nativeScreenRegistersAnEditBoxAlongsideABridgedAction() {
        var query = new AtomicReference<String>();
        var calls = new AtomicInteger();
        var searchName = Component.literal("Search");
        var screen = new Screen(null, null, Component.literal("Catalogue")) {
            void register(EditBox search, Button action) {
                addRenderableWidget(search);
                addRenderableWidget(action);
            }
        };
        var search = new EditBox(null, 3, 25, 90, 18, searchName);
        search.setResponder(query::set);
        try (var controls = new NativeControls(Theme.night())) {
            var action = controls.addControl(Node.button("Next page", calls::incrementAndGet),
                    AREA, NAME, null, (graphics, button, node) -> {});
            screen.register(search, action);
            assertEquals(List.of(search, action), screen.children());
            search.setValue("shield");
            assertEquals("shield", query.get());
            assertEquals(0, calls.get());
            action.onPress(SELECT);
            assertEquals(1, calls.get());
            assertEquals("shield", search.getValue());
        }
    }

    @Test void removesOnlyItsOwnControlAndAllowsReuse() {
        var unmounts = new AtomicInteger();
        var removed = Node.button("Remove", () -> fail("Retired button fired"))
                .lifecycle(() -> {}, unmounts::incrementAndGet);
        var remaining = Node.toggle("Keep", true, value -> {});
        try (var controls = new NativeControls(Theme.night());
             var foreign = new NativeControls(Theme.night())) {
            var button = controls.addControl(removed, AREA, NAME, null);
            var keep = controls.addControl(remaining, AREA, NAME, null);
            keep.setFocused(true);
            assertFalse(foreign.removeControl(button));
            assertTrue(removed.mounted());
            assertTrue(controls.removeControl(button));
            assertFalse(controls.removeControl(button));
            assertFalse(button.isVisible());
            button.active = true;
            assertFalse(button.isActive());
            button.onPress(SELECT);
            assertFalse(removed.mounted());
            assertEquals(1, unmounts.get());
            assertTrue(remaining.mounted());
            assertTrue(keep.isFocused());
            var replacement = controls.addControl(removed, AREA, NAME, null);
            assertTrue(replacement.isActive());
        }
        assertFalse(remaining.mounted());
        assertFalse(removed.mounted());
        assertEquals(2, unmounts.get());
    }

    @Test void actionCanRetireItselfBeforeReturning() {
        var calls = new AtomicInteger();
        var button = new AtomicReference<Button>();
        try (var controls = new NativeControls(Theme.night())) {
            var node = Node.button("Dismiss", () -> {
                calls.incrementAndGet();
                assertTrue(controls.removeControl(button.get()));
                button.get().onPress(SELECT);
            });
            button.set(controls.addControl(node, AREA, NAME, null));
            button.get().setFocused(true);
            button.get().onPress(SELECT);
            assertEquals(1, calls.get());
            assertFalse(node.mounted());
        }
    }

    @Test void failedUnmountLeavesTheControlRetired() {
        var failure = new IllegalStateException("Unmount failed");
        try (var controls = new NativeControls(Theme.night())) {
            var node = Node.button("Dismiss", () -> fail("Retired button fired"))
                    .lifecycle(() -> {}, () -> { throw failure; });
            var button = controls.addControl(node, AREA, NAME, null);
            assertSame(failure, assertThrows(IllegalStateException.class, () -> controls.removeControl(button)));
            assertFalse(controls.removeControl(button));
            assertFalse(button.isActive());
            button.onPress(SELECT);
        }
    }
}
