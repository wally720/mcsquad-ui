package com.mcsquad.ui.client;

import static com.mcsquad.ui.Art.*;
import static com.mcsquad.ui.Node.*;
import static com.mcsquad.ui.Node.Anchor.*;

import com.mcsquad.ui.*;

import java.awt.Font;
import java.awt.Shape;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.util.*;

/** One live tree, three art directions. States belong to the controls, not to their skins. */
final class Gallery {
    private static final String[] FONTS = {"dejavusans", "dejavuserif", "dejavusansmono"};
    private static final String[] TITLES = {"Brisa", "El relicario", "NÚCLEO / 07"};
    private static final String[] NOTES = {
        "Un instante para respirar.", "Un juramento de la luna.", "TRANSMISIÓN ESTABLE"
    };
    final Node field = textField("Escribe tu nombre", s -> {});
    final Node lights = toggle("Partículas", true, v -> {});
    private final Node check = checkbox("Resplandor", true, this::lightChanged);

    private void lightChanged(boolean enabled) {
        slider.disabled(!enabled);
    }

    private double amount = .68;
    private final Node slider = slider(amount, v -> amount = v);
    final Node ring = circularProgress(() -> amount);
    private final Node tabs = tabs(List.of("Moderna", "Medieval", "Futurista"), this::switchTo);
    final Node icon = imageButton("sigil", "Emblema", this::notifyUser);
    private final Node open = button("Vista previa", this::dialog);
    final Node panel;
    final Node tip = tooltip(icon, "Activar emblema").size(94, 18);
    boolean composed, moving;

    boolean modal() {
        return overlay != null && overlay.mounted();
    }

    void reset() {
        previous = -1;
        frozen = null;
        face = null;
        seal = shade = inlay = frame = null;
    }

    void background(Art a) {
        composed = true;
        draw(a, root, theme);
        composed = false;
    }

    void emblem(Art a) {
        a.pushClip(ring.visible());
        draw(a, ring, theme);
        a.transformed(icon.bounds(), icon.pose(), () -> draw(a, icon, theme));
        a.popClip();
    }

    void popup(Art a, Node n) {
        draw(a, n, theme);
    }

    final Node root;
    Node message, overlay;
    private BufferedImage frozen;
    private Box frozenBounds;
    private double born;

    int style;
    double now, start;
    private Theme[] themes;
    Theme theme;
    private Font face;
    private BufferedImage seal, shade, inlay, frame;
    private int previous = -1;
    private final Map<Node, Double> warmth = new WeakHashMap<>();
    private double last;

    Gallery() {
        var painters = new EnumMap<Kind, Painter>(Kind.class);
        for (Kind k : Kind.values()) painters.put(k, this::draw);
        themes =
                new Theme[] {
                    skin(
                            0,
                            0xffe8e7f6,
                            0xfffdfcff,
                            0xffdeddf2,
                            0xff272141,
                            0xff6952ce,
                            0xfffcb46e,
                            13,
                            painters),
                    skin(
                            1,
                            0xff0c1b21,
                            0xff152d32,
                            0xff967647,
                            0xffffe6b5,
                            0xffedc378,
                            0xff5ef9cb,
                            3,
                            painters),
                    skin(
                            2,
                            0xff060d1e,
                            0xff0b1a30,
                            0xff1e5671,
                            0xffddfaff,
                            0xff51ecff,
                            0xffac88ff,
                            0,
                            painters)
                };
        theme = themes[0];

        Node controls =
                column(
                        5,
                        field.size(0, 22),
                        dropdown(List.of("Aurora", "Eclipse", "Órbita"), i -> notifyUser())
                                .menu(
                                        19,
                                        (canvas, n, t, b, hover) -> {
                                            Art a = (Art) canvas;
                                            a.paint(shape(b), rgba(t.card()));
                                            a.stroke(shape(b), 1, t.edge());
                                            for (int i = 0; i < n.options().size(); i++) {
                                                Box line =
                                                        new Box(
                                                                b.x() + 2,
                                                                b.y()
                                                                        + i
                                                                                * b.h()
                                                                                / n.options()
                                                                                        .size(),
                                                                b.w() - 4,
                                                                b.h() / n.options().size());
                                                if (i == hover)
                                                    a.paint(shape(line.inset(1)), rgba(t.panel()));
                                                line(
                                                        a,
                                                        line,
                                                        n.options().get(i),
                                                        9,
                                                        i == n.index() ? t.accent() : t.ink(),
                                                        i == hover);
                                            }
                                        })
                                .size(0, 22),
                        row(7, lights, check).size(0, 21),
                        slider.size(0, 20),
                        open.size(0, 25));
        Node crest = panel(ring.size(70, 70), icon.size(42, 42));
        Node hero =
                card(column(
                                1,
                                crest,
                                label(() -> TITLES[style]).size(0, 27),
                                label(() -> NOTES[style]).size(0, 17)))
                        .padding(6);
        panel =
                panel(
                                column(
                                        9,
                                        row(4, label("MCSQUAD  /  UI"), tabs.size(205, 0))
                                                .size(0, 24),
                                        row(9, hero, card(controls).size(165, 0).padding(10)),
                                        label(
                                                        "02   /   COLECCIÓN      •      TAB  "
                                                            + " Navegar      •      ESC   Salir")
                                                .size(0, 12)))
                        .size(438, 234)
                        .padding(11);
        root = panel(panel, tip);
        start = clock();
    }

    private Theme skin(
            int i,
            int bg,
            int card,
            int line,
            int text,
            int accent,
            int alt,
            int radius,
            Map<Kind, Painter> painters) {
        return new Theme(
                bg,
                card,
                line,
                text,
                accent,
                alt,
                "mcsquad_ui:font/" + FONTS[i] + ".ttf",
                1,
                radius,
                Map.of(),
                painters,
                new Theme.Effects(i == 1 ? 1.2f : .7f, i == 2 ? .08f : 0, 0x55060925, alt, .35f));
    }

    private static double clock() {
        return System.nanoTime() / 1e9;
    }

    private void switchTo(int i) {
        style = i;
        theme = themes[i];
        start = clock();
    }

    private void dialog() {
        if (message != null) {
            root.remove(message);
            message = null;
        }
        Node popup = Node.dialog().size(280, 194).padding(13);
        overlay = Node.dialog(popup).lifecycle(() -> {}, () -> frozen = null);
        popup.add(
                column(
                        5,
                        label(TITLES[style]).size(0, 28),
                        panel().paint(this::specimen),
                        label(
                                        "¡Hola, "
                                                + (field.value().isBlank()
                                                        ? "viajero"
                                                        : field.value())
                                                + "!")
                                .size(0, 16),
                        button(
                                        "Aceptar",
                                        () -> {
                                            root.remove(overlay);
                                            notifyUser();
                                        })
                                .size(0, 22)));
        root.add(overlay);
    }

    private void specimen(Canvas c, Node n, Theme t) {
        Art a = (Art) c;
        Box b = n.bounds();
        int x = b.x() + 2, y = b.y() + 4;
        a.paint(
                corners(new Box(x, y, 66, 41), 16, 1, 16, 1),
                linear(x, y, x + 58, y + 32, t.accent(), t.highlight()));
        a.paint(
                ellipse(x + 78, y + 5, 61, 31),
                radial(x + 109, y + 20, 30, t.highlight(), t.accent()));
        a.image(new Box(x + 150, y, 41, 41), seal, false);
        a.image(new Box(x + 202, y, 41, 41), seal, true);
        a.type(
                new Box(x, y + 45, b.w() - 6, 38),
                "Árbol, canción, pingüino. ¿Qué tal?\nTipografía • ligereza y precisión",
                new Type(face, 10, .045f, 2, CENTER, CENTER, true, true),
                t.ink());
    }

    private void notifyUser() {
        if (message != null) root.remove(message);
        message = toast("Señal recibida").size(126, 17).anchor(CENTER, START).margin(1);
        born = clock();
        root.add(message);
    }

    void prepare(java.util.function.Function<String, Font> fonts) {
        last = now;
        now = clock();
        double enter = new Motion(start, 2 * theme.effects().seconds(), Motion.OUT).at(now);
        double zoom = icon.pressed() ? .82 : icon.hovered() ? 1.07 : 1;
        icon.layeredTransform(
                new Pose(
                        0,
                        0,
                        zoom * (.65 + .35 * enter),
                        .06 * Math.sin(now * 2) + (1 - enter) * 1.5));
        if (message != null && now - born > 2.4) {
            root.remove(message);
            message = null;
        }
        if (previous != style) {
            previous = style;
            face = fonts.apply(theme.font());
            seal = Insignia.icon(style, theme);
            Shape path = corners(new Box(20, 20, 216, 216), 16, 16, 16, 16);
            shade = shadow(256, 256, path, theme.effects().shadow(), 0, 4, 12, false);
            inlay = shadow(256, 256, path, 0x55351154, 0, 4, 10, true);
            frame = new BufferedImage(48, 48, BufferedImage.TYPE_INT_ARGB);
            try (Art f = new Art(frame, 1, null, null)) {
                f.stroke(corners(new Box(2, 2, 44, 44), 7, 7, 7, 7), 2, theme.edge());
                for (int x : new int[] {5, 43})
                    for (int y : new int[] {5, 43}) f.paint(circle(x, y, 3), rgba(theme.accent()));
            }
        }
    }

    private void line(Art a, Box b, String text, float size, int color, boolean bold) {
        a.type(
                b,
                text,
                new Type(
                        bold ? face.deriveFont(Font.BOLD) : face,
                        size,
                        theme.effects().tracking(),
                        0,
                        CENTER,
                        CENTER,
                        false,
                        true),
                color);
    }

    private Shape shape(Box b) {
        if (style == 2) {
            var p = new Path2D.Double();
            int cut = Math.min(7, b.h() / 3);
            p.moveTo(b.x() + cut, b.y());
            p.lineTo(b.right(), b.y());
            p.lineTo(b.right(), b.bottom() - cut);
            p.lineTo(b.right() - cut, b.bottom());
            p.lineTo(b.x(), b.bottom());
            p.lineTo(b.x(), b.y() + cut);
            p.closePath();
            return p;
        }
        int r = theme.radius();
        return corners(b, r, r, style == 0 ? r / 2 : r, r);
    }

    private void draw(Canvas canvas, Node n, Theme t) {
        if (!composed
                && (n == root || n == field || n == ring || n == icon || n == message || n == tip))
            return;
        Art a = (Art) canvas;
        Box b = n.bounds();
        int x = b.x(), y = b.y(), w = b.w(), h = b.h(), cx = x + w / 2, cy = y + h / 2;
        int ink = t.ink(),
                accent = t.accent(),
                alt = t.highlight(),
                dark = style == 0 ? 0xffffffff : t.panel();
        float border = t.effects().border();
        double enter = new Motion(start, 2 * t.effects().seconds(), Motion.OUT).at(now);
        switch (n.kind) {
            case PANEL -> {
                if (n == root) {
                    a.gradient(b, t.panel(), Motion.color(t.panel(), alt, style == 0 ? .28 : .1));
                    a.paint(
                            ellipse(cx - w * .55, cy - h * .7, w * 1.1, h * 1.4),
                            radial(cx, cy, w * .56f, t.edge(), t.panel() & 0xffffff));
                    Insignia.backdrop(a, b, style, t, now);
                    if (modal() && lights.selected())
                        Motion.particles(
                                56,
                                now,
                                (px, py, opacity, i) ->
                                        a.paint(
                                                circle(px * w, py * h, i % 3 == 0 ? 1.2 : .65),
                                                rgba(
                                                        Motion.color(
                                                                accent & 0xffffff,
                                                                accent,
                                                                opacity * .75))));
                } else if (n == panel) {
                    a.nine(b, shade, 50, 30, true);
                    a.paint(shape(b.inset(4)), rgba(t.card()));
                    if (style == 1) {
                        a.nine(b.inset(5), frame, 12, 10, true);
                        a.stroke(shape(b.inset(8)), .4f, t.edge());
                    }
                    if (style == 2) a.stroke(shape(b.inset(4)), .8f, t.edge());
                }
            }
            case CARD -> {
                boolean hero = n.children.getFirst().children.size() == 3;
                Shape outline = shape(b.inset(1));
                a.paint(
                        outline,
                        linear(
                                x,
                                y,
                                x + w,
                                y + h,
                                hero ? Motion.color(t.panel(), alt, .18) : t.card(),
                                hero ? t.panel() : Motion.color(t.card(), t.panel(), .43)));
                a.stroke(outline, border, t.edge());
                if (hero) {
                    a.nine(b.inset(1), inlay, 42, 14, true);
                    Insignia.landscape(a, b, style, t);
                }
            }
            case LABEL -> {
                String s = n.caption();
                boolean title = s.equals(TITLES[style]);
                line(
                        a,
                        b,
                        s,
                        title ? 20 : h == 24 ? 10 : 8,
                        title ? ink : h == 24 ? accent : ink,
                        title || h == 24);
            }
            case CIRCULAR_PROGRESS -> {
                if (check.selected())
                    a.paint(
                            circle(cx, cy, 35),
                            radial(cx, cy, 35, t.effects().glow(), alt & 0x00ffffff));
                a.stroke(circle(cx, cy, 30), 1.3f, t.edge());
                a.stroke(arc(cx, cy, 30, 90, -360 * n.fraction() * enter), 2.4f, accent);
                a.layer(
                        cx,
                        cy,
                        1,
                        now * .35,
                        1,
                        () -> {
                            for (int i = 0; i < 12; i++) {
                                double angle = i * Math.PI / 6;
                                a.paint(
                                        circle(
                                                33 * Math.cos(angle),
                                                33 * Math.sin(angle),
                                                i % 3 == 0 ? 1.35 : .55),
                                        rgba(accent));
                            }
                        });
            }
            case IMAGE_BUTTON -> {
                a.layer(cx, cy, 1, 0, enter, () -> a.image(new Box(-21, -21, 42, 42), seal, true));
            }
            case BUTTON -> {
                double v = warmth.getOrDefault(n, 0d);
                v = Motion.mix(v, n.hovered() ? 1 : 0, 1 - Math.exp(-Math.max(0, now - last) * 12));
                if (Math.abs(v - (n.hovered() ? 1 : 0)) > .003) moving = true;
                warmth.put(n, v);
                boolean on = n.selected() || n == open || n.caption().equals("Aceptar");
                int bg = Motion.color(on ? accent : t.panel(), alt, v * .65);
                if (n.pressed()) bg = t.edge();
                if (n.disabled()) bg = t.edge();
                Box inner = b.inset(n.pressed() ? 3 : 1);
                a.paint(shape(inner), rgba(bg));
                if (style == 1) a.stroke(shape(inner), .65f, t.edge());
                line(a, inner, n.caption(), 9, on && !n.pressed() ? dark : ink, true);
            }
            case TEXT_FIELD, DROPDOWN -> {
                a.paint(shape(b.inset(1)), rgba(t.panel()));
                a.stroke(shape(b.inset(1)), border, n.selected() ? accent : t.edge());
                if (n == field) a.editor(n, t, face.deriveFont(9f));
                else line(a, b.inset(3), n.caption() + "    ▾", 9, ink, false);
            }
            case TOGGLE, CHECKBOX -> {
                int col = n.selected() ? accent : t.edge();
                if (n == lights) {
                    a.round(new Box(x + 1, cy - 5, 18, 10), 5, col);
                    a.paint(circle(x + (n.selected() ? 14 : 6), cy, 3.4), rgba(dark));
                } else {
                    a.stroke(corners(new Box(x + 2, cy - 5, 10, 10), 2, 2, 2, 2), 1, col);
                    if (n.selected()) {
                        Path2D mark = new Path2D.Double();
                        mark.moveTo(x + 4, cy);
                        mark.lineTo(x + 6, cy + 2);
                        mark.lineTo(x + 10, cy - 3);
                        a.stroke(mark, 1.2f, col);
                    }
                }
                int gap = n == lights ? 24 : 17;
                line(a, new Box(x + gap, y, w - gap, h), n.caption(), 7.5f, ink, false);
            }
            case SLIDER -> {
                int trackColor = n.disabled() ? t.edge() : accent;
                var track = new Box(x + 4, cy - 2, w - 8, 4);
                a.round(track, 2, t.edge());
                int done = (int) (track.w() * amount);
                a.round(new Box(track.x(), track.y(), done, 4), 2, trackColor);
                a.paint(circle(track.x() + done, cy, n.pressed() ? 6 : 4), rgba(trackColor));
                a.stroke(circle(track.x() + done, cy, 4), 1, t.card());
            }
            case DIALOG -> {
                if (n == overlay) {
                    if (frozen == null || !b.equals(frozenBounds)) {
                        frozen = a.backdrop(4, 6);
                        frozenBounds = b;
                    }
                    a.image(b, frozen, true);
                    a.fill(b, 0x7007111e);
                    break;
                }
                a.paint(shape(b.inset(1)), rgba(t.card()));
                a.stroke(shape(b.inset(1)), 2, accent);
            }
            case TOOLTIP, TOAST -> {
                double opacity =
                        n == message
                                ? Math.clamp(Math.min(now - born, 2.4 - now + born) * 4, 0, 1)
                                : 1;
                a.layer(
                        0,
                        -(1 - opacity) * 5,
                        1,
                        0,
                        opacity,
                        () -> {
                            a.paint(shape(b), rgba(accent));
                            line(a, b, n.caption(), 9, dark, true);
                        });
            }
            default -> {}
        }
        if (n.focused()) a.stroke(shape(b.inset(1)), 1.1f, style == 0 ? 0xff33275b : alt);
    }
}
