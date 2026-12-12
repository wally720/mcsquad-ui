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
    private final Surface surface = new Surface();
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

    protected long revision() {
        return System.nanoTime();
    }

    protected void frame(Art canvas, GuiGraphicsExtractor g) {
        scene.draw(canvas, current(), g.mouseX(), g.mouseY());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g) {
        syncEditors();
        int scale = Math.clamp(minecraft.getWindow().getGuiScale(), 1, 3);
        Box area = new Box(0, 0, width, height);
        surface.draw(
                g,
                area,
                scale,
                revision(),
                true,
                image -> {
                    try (Art a = new Art(image, scale, this::face, this::texture)) {
                        frame(a, g);
                    }
                });
    }

    @Override
    public void removed() {
        surface.close();
        faces.clear();
        textures.clear();
        super.removed();
    }
}
