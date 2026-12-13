package com.mcsquad.ui.client;

import com.mcsquad.ui.*;

import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.util.Objects;

/** One instance per overlay. Coordinates are GUI units. Close on logout or removal. */
public final class Hud implements AutoCloseable {
    @FunctionalInterface
    public interface Overlay {
        void paint(Layers layers, GuiGraphicsExtractor g, Box screen);
    }

    private final Scene scene;
    private final Overlay overlay;
    private final Layers layers = new Layers();
    private Theme last;
    private long themeStamp;

    public Hud(Node root) {
        scene = new Scene(root);
        overlay = null;
    }

    public Hud(Overlay overlay) {
        this.overlay = Objects.requireNonNull(overlay);
        scene = null;
    }

    public Layers layers() {
        return layers;
    }

    public void draw(GuiGraphicsExtractor g, Theme t) {
        Box area = new Box(0, 0, g.guiWidth(), g.guiHeight());
        layers.frame(
                () -> {
                    if (overlay != null) {
                        overlay.paint(layers, g, area);
                        return;
                    }
                    if (!t.equals(last)) {
                        last = t;
                        themeStamp++;
                    }
                    scene.layout(area);
                    layers.draw(
                            "tree",
                            g,
                            scene.bounds(),
                            themeStamp + scene.revision(-1, -1),
                            a -> scene.draw(a, t, -1, -1));
                });
    }

    public int components() {
        return scene == null ? 1 : scene.components();
    }

    public void close() {
        try {
            if (scene != null) scene.close();
        } finally {
            layers.close();
        }
    }
}
