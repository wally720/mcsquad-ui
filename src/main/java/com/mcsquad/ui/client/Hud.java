package com.mcsquad.ui.client;

import com.mcsquad.ui.*;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Non-interactive native overlay for NeoForge GuiLayer callbacks. */
public final class Hud implements AutoCloseable {
    private final Scene scene;

    public Hud(Node root) {
        scene = new Scene(root);
    }

    public void draw(GuiGraphicsExtractor g, Theme t) {
        scene.layout(new Box(0, 0, g.guiWidth(), g.guiHeight()));
        scene.draw(new MinecraftCanvas(g, Minecraft.getInstance().font, null), t, -1, -1);
    }

    public int components() {
        return scene.components();
    }

    public void close() {
        scene.close();
    }
}
