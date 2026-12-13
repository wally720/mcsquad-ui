package com.mcsquad.ui.client;

import com.mcsquad.ui.*;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.awt.Font;
import java.awt.image.BufferedImage;
import java.util.*;

import javax.imageio.ImageIO;

/** Retains one GPU surface and caches fonts and textures for the screen lifetime. */
public class ArtScreen extends UiScreen {
    protected final Layers layers = new Layers(this);
    private final Map<String, Font> faces = new HashMap<>();
    private final Map<String, BufferedImage> textures = new HashMap<>();

    public ArtScreen(Component title, Node root, Theme theme) {
        super(title, root, theme);
    }

    protected Font face(String name) {
        return faces.computeIfAbsent(
                name,
                k -> {
                    if (k.equals("minecraft:default")) k = "mcsquad_ui:font/dejavusans.ttf";
                    try (var stream = minecraft.getResourceManager().open(Identifier.parse(k))) {
                        return Art.load(stream);
                    } catch (Exception e) {
                        throw new IllegalArgumentException("Font: " + k, e);
                    }
                });
    }

    protected BufferedImage texture(String name) {
        return textures.computeIfAbsent(
                name,
                k -> {
                    try (var stream = minecraft.getResourceManager().open(Identifier.parse(k))) {
                        return ImageIO.read(stream);
                    } catch (Exception e) {
                        throw new IllegalArgumentException("Texture: " + k, e);
                    }
                });
    }

    protected Theme current() {
        return theme;
    }

    private long epoch = Resources.epoch, editorRevision, state;
    private int cursor = -1, anchor = -1;
    private boolean blink;
    private Theme previousTheme;

    @Override
    public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent e, boolean twice) {
        boolean handled = super.mouseClicked(e, twice);
        if (handled && active() instanceof SelectionBox box) {
            if (twice) {
                box.moveCursorToStart(false);
                box.moveCursorToEnd(true);
            } else box.moveCursorTo(scene.focused().insertion(e.x(), e.y()), false);
        }
        return handled;
    }

    @Override
    public boolean mouseDragged(
            net.minecraft.client.input.MouseButtonEvent e, double dx, double dy) {
        if (e.isLeftMouse() && active() instanceof SelectionBox box) {
            box.moveCursorTo(scene.focused().insertion(e.x(), e.y()), true);
            return true;
        }
        return super.mouseDragged(e, dx, dy);
    }

    protected long sceneRevision() {
        return state;
    }

    protected long revision() {
        return state + editorRevision;
    }

    protected void frame(Art canvas, GuiGraphicsExtractor g) {
        scene.draw(canvas, current(), g.mouseX(), g.mouseY());
    }

    protected void prepare(GuiGraphicsExtractor g) {
        Metrics.sample();
        if (epoch != Resources.epoch) {
            resetResources();
            epoch = Resources.epoch;
            if (Metrics.enabled) System.out.println("UI_RELOAD " + epoch);
        }
        scene.layout(new Box(0, 0, width, height));
        syncEditors();
        if (active() instanceof SelectionBox box) {
            boolean visible = (System.nanoTime() / 500_000_000L & 1) == 0;
            if (cursor != box.getCursorPosition() || anchor != box.anchor || blink != visible)
                editorRevision++;
            cursor = box.getCursorPosition();
            anchor = box.anchor;
            blink = visible;
            scene.focused().selection(cursor, anchor, blink);
        }
        if (!current().equals(previousTheme)) {
            previousTheme = current();
            editorRevision++;
        }
        state = scene.revision(g.mouseX(), g.mouseY());
    }

    protected int scale() {
        return Math.max(1, minecraft.getWindow().getGuiScale());
    }

    protected void layer(
            Surface target,
            GuiGraphicsExtractor g,
            Box bounds,
            long key,
            java.util.function.Consumer<Art> paint) {
        int density = scale();
        target.draw(
                g,
                bounds,
                density,
                key,
                true,
                image -> {
                    try (Art a = new Art(image, density, this::face, this::texture)) {
                        a.g.translate(-bounds.x(), -bounds.y());
                        paint.accept(a);
                    }
                });
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g) {
        prepare(g);
        layers.begin();
        try {
            compose(g);
        } finally {
            layers.end();
        }
    }

    protected void compose(GuiGraphicsExtractor g) {
        layers.draw("scene", g, new Box(0, 0, width, height), revision(), a -> frame(a, g));
    }

    protected void resetResources() {
        layers.close();
        faces.clear();
        textures.clear();
    }

    @Override
    public void removed() {
        resetResources();
        super.removed();
        if (Metrics.enabled) System.out.println("UI_CLOSE live=" + Metrics.live);
    }
}
