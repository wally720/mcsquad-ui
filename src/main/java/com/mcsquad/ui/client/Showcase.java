package com.mcsquad.ui.client;

import com.mcsquad.ui.*;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

final class Showcase extends ArtScreen {
    private final Gallery gallery;

    Showcase(Gallery gallery) {
        super(Component.literal("MCSquad UI"), gallery.root, Theme.night());
        this.gallery = gallery;
    }

    @Override
    protected void frame(Art canvas, GuiGraphicsExtractor g) {
        var box = active();
        gallery.cursor = box == null ? 0 : box.getCursorPosition();
        gallery.prepare(canvas, width, height);
        scene.draw(canvas, gallery.theme, g.mouseX(), g.mouseY());
    }
}
