package com.mcsquad.ui.client;

import static com.mcsquad.ui.Art.*;
import static com.mcsquad.ui.Node.Anchor.*;

import com.mcsquad.ui.*;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.inventory.Slot;

import java.awt.Shape;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;

/** Studio examples. No style is installed globally. */
final class ArtDirection implements NativeMenuScreen.Details {
    final int id, ink, accent, paper, shade;
    final String title, font;
    final BufferedImage icon, shadow;
    final long born = System.nanoTime();

    ArtDirection(int i) {
        id = i;
        paper = new int[] {0xfff6f1ff, 0xff132b2e, 0xff09152a}[i];
        ink = new int[] {0xff372854, 0xffffe2a4, 0xffcbfaff}[i];
        accent = new int[] {0xff814fd4, 0xffe8ac51, 0xff35eaff}[i];
        shade = Motion.color(paper, accent, .16);
        title = new String[] {"Brisa", "El relicario", "NÚCLEO  /  07"}[i];
        font =
                "mcsquad_ui:font/"
                        + new String[] {
                                    "dejavusans.ttf", "lmroman10-regular.otf", "dejavusansmono.ttf"
                                }
                                [i];
        icon = Insignia.icon(i, Theme.night());
        shadow =
                Art.shadow(
                        80,
                        80,
                        corners(new Box(10, 10, 60, 60), 10, 10, 10, 10),
                        0x88040114,
                        0,
                        2,
                        5,
                        false);
    }

    void line(Art a, Box b, String text, float size, int color) {
        a.type(
                b,
                text,
                new Type(a.font(font), size, id == 2 ? .08f : 0, 0, CENTER, CENTER, false, true),
                color);
    }

    Shape shape(Box b) {
        if (id == 0) return corners(b, 14, 14, 5, 14);
        if (id == 1) return corners(b, 2, 2, 2, 2);
        int k = Math.min(9, b.h() / 3);
        var p = new Path2D.Double();
        p.moveTo(b.x() + k, b.y());
        p.lineTo(b.right(), b.y());
        p.lineTo(b.right(), b.bottom() - k);
        p.lineTo(b.right() - k, b.bottom());
        p.lineTo(b.x(), b.bottom());
        p.lineTo(b.x(), b.y() + k);
        p.closePath();
        return p;
    }

    void plate(Art a, Box b) {
        a.nine(b.inset(-5), shadow, 24, 10, true);
        a.paint(
                shape(b),
                linear(
                        b.x(),
                        b.y(),
                        b.right(),
                        b.bottom(),
                        paper,
                        shade));
        a.stroke(shape(b), .85f, accent);
        if (id == 1) {
            a.stroke(shape(b.inset(3)), .45f, accent);
            for (int x : new int[] {b.x() + 4, b.right() - 4})
                for (int y : new int[] {b.y() + 4, b.bottom() - 4})
                    a.paint(circle(x, y, 1.5), rgba(ink));
        }
    }

    void inventory(Art a, Box bounds) {
        Box b = bounds.inset(5);
        if (id == 0) {
            plate(a, new Box(b.x(), b.y(), b.w(), 97));
            plate(a, new Box(b.x(), b.y() + 99, b.w(), b.h() - 99));
            a.image(
                    new Box(b.x() + 26, b.y() + 15, 55, 68),
                    mask(icon, circle(128, 128, 125)),
                    true);
        } else {
            plate(a, b);
            if (id == 1) {
                for (int i = 0; i < 4; i++)
                    a.stroke(
                            ellipse(b.x() + 26 + i * 2, b.y() + 15 + i * 2, 50 - i * 4, 68 - i * 4),
                            .45f,
                            accent);
            } else {
                for (int x = b.x() + 12; x < b.right() - 6; x += 9)
                    a.fill(new Box(x, b.y() + 17, 1, 74), 0x2522eeee);
                for (int y = b.y() + 17; y < b.y() + 92; y += 9)
                    a.fill(new Box(b.x() + 6, y, b.w() - 12, 1), 0x2522eeee);
                a.fill(new Box(b.x() + 6, b.bottom() - 25, b.w() - 12, 1), accent);
            }
        }
        line(a, new Box(b.x() + 8, b.y() + 2, b.w() - 16, 14), title, id == 1 ? 13 : 10, ink);
        line(
                a,
                new Box(b.x() + 93, b.y() + 62, 73, 16),
                new String[] {"Colección", "Alquimia", "FAB  /  01"}[id],
                9,
                ink);
        a.image(new Box(b.x() + 105, b.y() + 79, 13, 13), icon, true);
    }

    public void tooltip(Art a, Slot slot, Box b, java.util.List<net.minecraft.network.chat.Component> lines) {
        plate(a, b.inset(5));
        line(a, new Box(b.x()+10, b.y()+6, b.w()-20, 13),
                lines.isEmpty() ? slot.getItem().getHoverName().getString() : lines.getFirst().getString(),
                10, ink);
        line(a, new Box(b.x()+10, b.y()+19, b.w()-20, 10),
                title + "   /   " + slot.getItem().getCount(), 7, Theme.tooltipColor(accent, ink, paper, shade));
    }

    @Override
    public Box tooltipBox(Slot slot, Box anchor, int width, int height,
            java.util.List<net.minecraft.network.chat.Component> lines) {
        if (lines.size() <= 1 && (lines.isEmpty() || lines.getFirst().getString().length() < 18))
            return NativeMenuScreen.Details.super.tooltipBox(slot, anchor, width, height);
        return StudioFit.tooltip(anchor, width, height, 216, Math.min(height - 12, 166));
    }

    @Override
    public int tooltipPage(Art a, Slot slot, Box b,
            java.util.List<net.minecraft.network.chat.Component> lines, int offset) {
        if (b.h() <= 36) return NativeMenuScreen.Details.super.tooltipPage(a, slot, b, lines, offset);
        plate(a, b.inset(5));
        var face = a.font(font).deriveFont(9f);
        var rows = new java.util.ArrayList<String>();
        var colors = new java.util.ArrayList<Integer>();
        for (var component : lines) {
            var color = component.getStyle().getColor();
            int text = color == null ? ink : Theme.tooltipColor(color.getValue(), ink, paper, shade);
            for (String row : TextRows.wrap(face, a.g.getFontRenderContext(),
                    component.getString(), Math.max(1, b.w() - 30))) {
                rows.add(row);
                colors.add(text);
            }
        }
        int count = Math.max(1, (b.h() - 32) / 12);
        int limit = Math.max(0, rows.size() - count);
        int first = Math.clamp(offset, 0, limit);
        for (int i = first; i < Math.min(rows.size(), first + count); i++) {
            Box r = new Box(b.x()+14, b.y()+10+(i-first)*12, b.w()-28, 12);
            a.type(r, rows.get(i), new Type(face, 9, 0, 0, START, CENTER, false, true), colors.get(i));
        }
        if (limit > 0) line(a, new Box(b.x()+10, b.bottom()-21, b.w()-20, 12),
                "↕   " + (first+1) + " – " + (first+count) + " / " + rows.size(), 8, Theme.tooltipColor(accent, ink, paper, shade));
        return limit;
    }

    public boolean customCursor() { return true; }

    public void carried(Art a, net.minecraft.world.item.ItemStack stack, Box b, String text) {
        badge(a, b, text);
    }

    public void quantity(Art a, Slot slot, Box b, String text) {
        badge(a, b, text);
    }

    private void badge(Art a, Box b, String text) {
        Box badge = new Box(b.right()-12, b.bottom()-9, 12, 9);
        a.round(badge, id == 0 ? 4 : 1, paper);
        line(a, badge, text, 8, ink);
    }

    void slot(Canvas canvas, Slot slot, Box b, boolean hovered) {
        Art a = (Art) canvas;
        var inset = b.inset(1);
        Shape rim = id == 0 ? corners(inset, 4, 4, 4, 4) : shape(inset);
        a.paint(
                rim,
                rgba(
                        hovered
                                ? Motion.color(paper, accent, .45)
                                : id == 0 ? 0xcaffffff : 0xb2071422));
        a.stroke(
                rim,
                slot.getSection() == Slot.Section.RESULT ? 1.5f : .55f,
                hovered ? ink : Motion.color(paper, accent, .65));
    }

    void pulse(Layers layers, GuiGraphicsExtractor g, Box box) {
        layers.animate(
                "ring",
                g,
                box,
                12,
                a -> {
                    double now = (System.nanoTime() - born) * 1e-9;
                    double r = box.w() / 2. - 2,
                            x = box.x() + box.w() / 2.,
                            y = box.y() + box.h() / 2.;
                    a.stroke(circle(x, y, r), 1.3f, Motion.color(paper, accent, .24));
                    a.stroke(arc(x, y, r, 90, -235 - 94 * Math.sin(now * 1.5)), 2, accent);
                });
    }

    void overlay(Layers layers, GuiGraphicsExtractor g, Box screen) {
        int x = id == 2 ? screen.right() - 158 : id == 1 ? (screen.w() - 160) / 2 : 8;
        Box b = new Box(x, 9, 150, 47);
        layers.still(
                "shell",
                g,
                b.inset(-6),
                a -> {
                    if (id == 0) {
                        plate(a, new Box(x + 17, 12, 130, 39));
                        a.paint(
                                circle(x + 24, 32, 23),
                                radial(x + 24, 32, 23, 0xffffffff, 0xffdcc5ff));
                    } else if (id == 1) {
                        plate(a, new Box(x, 16, 150, 33));
                        a.paint(circle(x + 75, 32, 23), rgba(paper));
                        a.stroke(circle(x + 75, 32, 23), 1, accent);
                    } else {
                        plate(a, b);
                        for (int i = 0; i < 9; i++)
                            a.fill(new Box(x + 9 + i * 9, 40, 7, 3), i < 6 ? accent : 0xff3b516e);
                    }
                    int center = id == 1 ? 75 : id == 2 ? 125 : 24;
                    a.image(new Box(x + center - 14, 18, 28, 28), icon, true);
                    if (id == 1) {
                        line(a, new Box(x + 4, 20, 46, 23), "Luna", 12, ink);
                        line(a, new Box(x + 100, 20, 45, 23), "VIII", 13, ink);
                    } else {
                        int left = id == 0 ? x + 47 : x + 4;
                        line(a, new Box(left, 15, 95, 16), title, 10, ink);
                        line(
                                a,
                                new Box(left, 29, 95, 11),
                                id == 0 ? "Jardín  ·  07" : "ENLACE  68%",
                                7,
                                ink);
                    }
                });
        pulse(layers, g, new Box(x + (id == 1 ? 55 : id == 2 ? 105 : 4), 12, 40, 40));
        if (System.nanoTime() - born < 5_000_000_000L)
            layers.still(
                    "notice",
                    g,
                    new Box(x + 12, 62, 126, 17),
                    a -> {
                        Box n = new Box(x + 12, 62, 126, 17);
                        a.round(n, 6, 0xcf091828);
                        line(a, n, "Señal recibida", 9, 0xffffffff);
                    });
    }
}
