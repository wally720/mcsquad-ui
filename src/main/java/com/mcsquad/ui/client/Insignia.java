package com.mcsquad.ui.client;

import static com.mcsquad.ui.Art.*;

import com.mcsquad.ui.*;

import java.awt.geom.*;
import java.awt.image.BufferedImage;

final class Insignia {
    private static Path2D path(double... points) {
        var p = new Path2D.Double();
        p.moveTo(points[0], points[1]);
        for (int i = 2; i < points.length; i += 2) p.lineTo(points[i], points[i + 1]);
        p.closePath();
        return p;
    }

    static BufferedImage icon(int style, Theme t) {
        var image = new BufferedImage(256, 256, BufferedImage.TYPE_INT_ARGB);
        try (Art a = new Art(image, 2, null, null)) {
            if (style == 0) {
                a.gradient(new Box(0, 0, 128, 128), 0xffa695ff, 0xff5336b6);
                for (int i = 0; i < 6; i++)
                    a.layer(
                            64,
                            64,
                            1,
                            i * Math.PI / 3,
                            .84,
                            () -> a.paint(ellipse(-11, -44, 22, 38), rgba(0xffffffff)));
                a.paint(circle(64, 64, 12), rgba(t.highlight()));
            } else if (style == 1) {
                a.paint(path(64, 0, 115, 52, 64, 128, 13, 52), rgba(t.accent()));
                a.paint(path(64, 6, 109, 52, 64, 122, 19, 52), rgba(0xff174435));
                a.paint(path(64, 6, 64, 52, 19, 52), rgba(0xff27c99c));
                a.paint(path(64, 6, 109, 52, 64, 52), rgba(0xffadffce));
                a.paint(path(64, 52, 109, 52, 64, 122), rgba(0xff00896d));
                a.stroke(path(64, 6, 82, 52, 64, 122, 46, 52), 2, 0xffb2ffe6);
            } else {
                for (int i = 0; i < 3; i++)
                    a.layer(
                            64,
                            64,
                            1,
                            i * 2 * Math.PI / 3,
                            1,
                            () -> {
                                a.paint(
                                        path(-46, -27, 0, -54, 46, -27, 23, -14, 0, -27, -23, -14),
                                        linear(-46, 0, 46, 0, t.accent(), t.highlight()));
                            });
                a.stroke(circle(64, 64, 13), 5, t.accent());
            }
        }
        return style == 0 ? mask(image, circle(128, 128, 127)) : image;
    }

    static void backdrop(Art a, Box b, int style, Theme t, double now) {
        int w = b.w(), h = b.h();
        if (style == 0) {
            for (int i = 0; i < 10; i++) {
                var line = new Path2D.Double();
                line.moveTo(0, h * .27 + i * 7);
                line.curveTo(w * .46, -h * .52, w * .56, h * 1.52, w, h * .61 - i * 7);
                a.stroke(line, .6f, 0x66ffffff);
            }
        } else if (style == 1) {
            for (int i = 0; i < 6; i++) {
                double r = h * .37 + i * 10;
                a.stroke(ellipse(w * .5 - r * 1.6, h * .5 - r, r * 3.2, r * 2), .7f, 0x668f7954);
            }
        } else {
            for (int x = 0; x < w; x += 18) a.fill(new Box(x, 0, 1, h), 0x122dceff);
            for (int y = 0; y < h; y += 18) a.fill(new Box(0, y, w, 1), 0x122dceff);
            a.fill(new Box(0, (int) (now * 44 % h), w, 1), 0x335adaff);
        }
    }

    static void landscape(Art a, Box b, int style, Theme t) {
        int w = b.w(), h = b.h();
        a.layer(
                b.x(),
                b.y(),
                1,
                0,
                1,
                () -> {
                    if (style == 0) {
                        a.paint(circle(w * .77, 36, 16), rgba(0xfffeb672));
                        for (int i = 0; i < 3; i++) {
                            var p = new Path2D.Double();
                            p.moveTo(2, h - 58 - i * 9);
                            p.curveTo(
                                    w * .28,
                                    h - 138 + i * 30,
                                    w * .68,
                                    h - 18 - i * 23,
                                    w - 2,
                                    h - 86 + i * 12);
                            p.lineTo(w - 2, h - 10);
                            p.lineTo(2, h - 10);
                            p.closePath();
                            a.paint(p, linear(0, h - 85, 0, h - 14, 0x667e6fdc, 0x00ffffff));
                        }
                    } else if (style == 1) {
                        for (int i : new int[] {0, 1})
                            a.layer(
                                    i == 0 ? 0 : w,
                                    0,
                                    1,
                                    0,
                                    1,
                                    () -> {
                                        a.layer(
                                                0,
                                                0,
                                                1,
                                                0,
                                                .85,
                                                () -> {
                                                    int sign = i == 0 ? 1 : -1;
                                                    var old = a.g.getTransform();
                                                    a.g.scale(sign, 1);
                                                    int base = h - 48;
                                                    for (int j = 0; j < 3; j++) {
                                                        int x = 12 + 12 * j,
                                                                y =
                                                                        base
                                                                                - 40
                                                                                + (j == 1
                                                                                        ? -12
                                                                                        : j * 4);
                                                        a.paint(
                                                                path(
                                                                        x - 6, base, x - 6, y,
                                                                        x + 6, y, x + 6, base),
                                                                linear(
                                                                        0,
                                                                        y,
                                                                        0,
                                                                        base,
                                                                        0xff1a3c43,
                                                                        0xff102328));
                                                        a.paint(
                                                                path(x - 8, y, x, y - 16, x + 8, y),
                                                                rgba(0xff0a2126));
                                                        a.stroke(
                                                                path(x - 8, y, x, y - 16, x + 8, y),
                                                                .6f,
                                                                t.edge());
                                                        for (int k = 0; k < 3; k++)
                                                            a.fill(
                                                                    new Box(
                                                                            x - 1,
                                                                            y + 5 + k * 7,
                                                                            2,
                                                                            4),
                                                                    0xbaffd179);
                                                    }
                                                    a.g.setTransform(old);
                                                });
                                        for (int j = 0; j < 5; j++) {
                                            int x = (i == 0 ? 1 : -1) * (9 + j * 9), y = h - 45;
                                            int k = 31 + (int) (17 * Math.sin(j * 1.6));
                                            a.paint(
                                                    path(x - 6, y, x, y - k, x + 6, y),
                                                    rgba(0x66309a86));
                                        }
                                    });
                        a.stroke(
                                path(w * .5, 7, w * .5 + 6, 12, w * .5, 17, w * .5 - 6, 12),
                                1,
                                t.accent());
                    } else {
                        for (int j = 0; j < 3; j++) {
                            a.stroke(arc(w * .5, h * .34, 39 + j * 5, 5, 68), .55f, t.edge());
                            a.stroke(arc(w * .5, h * .34, 39 + j * 5, 185, 68), .55f, t.edge());
                        }
                        for (int i = 0; i < 14; i++) {
                            int x = 7 + i * (w - 14) / 14;
                            a.fill(new Box(x, 6, 4, i % 3 == 0 ? 6 : 2), t.edge());
                        }
                        for (int i = 0; i < 4; i++)
                            a.stroke(
                                    path(
                                            6,
                                            30 + i * 13,
                                            18,
                                            23 + i * 13,
                                            18,
                                            29 + i * 13,
                                            6,
                                            36 + i * 13),
                                    1,
                                    t.highlight());
                    }
                });
    }
}
