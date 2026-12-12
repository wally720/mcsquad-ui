package com.mcsquad.ui.client;

import com.mcsquad.ui.*;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

/** The backdrop, particle atlas and controls survive between frames. */
final class Showcase extends ArtScreen {
    private final Gallery gallery;
    private final Surface editor = new Surface(),
            sky = new Surface(),
            panel = new Surface(),
            crest = new Surface(),
            dots = new Surface(),
            tip = new Surface(),
            toast = new Surface();
    private long animation, transition;

    Showcase(Gallery gallery) {
        super(Component.literal("MCSquad UI"), gallery.root, Theme.night());
        this.gallery = gallery;
    }

    @Override
    protected Theme current() {
        return gallery.theme;
    }

    @Override
    protected void resetResources() {
        super.resetResources();
        editor.close();
        sky.close();
        panel.close();
        crest.close();
        dots.close();
        tip.close();
        toast.close();
        gallery.reset();
    }

    private void particles(GuiGraphicsExtractor g) {
        if (gallery.style == 2) {
            int y = (int) (gallery.now * 44 % height);
            g.fill(0, y, width, y + 1, 0x335adaff);
        }
        if (!gallery.lights.selected()) return;
        dots.update(
                new Box(0, 0, 8, 128),
                scale(),
                gallery.style,
                image -> {
                    try (Art a = new Art(image, scale(), null, null)) {
                        int accent = gallery.theme.accent();
                        for (int i = 0; i < 32; i++)
                            for (int j = 0; j < 2; j++)
                                a.paint(
                                        Art.circle(2 + 4 * j, i * 4 + 2, j == 0 ? 1.2 : .65),
                                        Art.rgba(
                                                Motion.color(
                                                        accent & 0xffffff, accent, i * .75 / 31)));
                    }
                });
        Motion.particles(
                56,
                gallery.now,
                (x, y, opacity, i) -> {
                    int row = (int) Math.round(opacity * 31);
                    float u = i % 3 == 0 ? 0 : .5f;
                    var m = g.pose();
                    m.pushMatrix();
                    try {
                        m.translate((float) (x * width - 2), (float) (y * height - 2));
                        dots.blit(
                                g,
                                new Box(0, 0, 4, 4),
                                true,
                                u,
                                row / 32f,
                                u + .5f,
                                (row + 1) / 32f);
                    } finally {
                        m.popMatrix();
                    }
                });
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g) {
        prepare(g);
        gallery.prepare(this::face);
        scene.layout(new Box(0, 0, width, height));
        if (gallery.moving) transition++;
        Box area = new Box(0, 0, width, height);
        if (gallery.modal()) {
            gallery.composed = true;
            layer(panel, g, area, revision() + transition, a -> controls(a, g));
            return;
        }
        layer(sky, g, area, gallery.style, gallery::background);
        particles(g);
        gallery.composed = false;
        Box controls = gallery.panel.bounds();
        // The expanded popup can extend past the panel.
        boolean menu =
                scene.focused() != null
                        && scene.focused().kind == Node.Kind.DROPDOWN
                        && scene.focused().selected();
        layer(panel, g, menu ? area : controls, sceneRevision() + transition, a -> controls(a, g));
        gallery.composed = true;
        layer(editor, g, gallery.field.visible(), revision(), a -> gallery.popup(a, gallery.field));
        layer(crest, g, gallery.ring.visible(), ++animation, gallery::emblem);
        if (gallery.icon.hovered() || gallery.icon.focused())
            layer(tip, g, gallery.tip.bounds(), revision(), a -> gallery.popup(a, gallery.tip));
        if (gallery.message != null)
            layer(
                    toast,
                    g,
                    gallery.message.bounds(),
                    animation,
                    a -> gallery.popup(a, gallery.message));
    }

    private void controls(Art a, GuiGraphicsExtractor g) {
        gallery.moving = false;
        scene.draw(a, gallery.theme, g.mouseX(), g.mouseY());
    }
}
