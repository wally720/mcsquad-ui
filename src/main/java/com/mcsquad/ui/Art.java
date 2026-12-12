package com.mcsquad.ui;

import java.awt.*;
import java.awt.font.TextAttribute;
import java.awt.geom.*;
import java.awt.image.*;
import java.io.*;
import java.util.*;
import java.util.List;
import java.util.function.*;

/** Logical coordinates over a reusable ARGB surface. The owner closes this context. */
public final class Art implements Canvas, AutoCloseable {
    public final Graphics2D g;
    private final BufferedImage target;
    private final Deque<Shape> clips = new LinkedList<>();
    private final Function<String, Font> fonts;
    private final Function<String, BufferedImage> images;

    public Art(
            BufferedImage target,
            double scale,
            Function<String, Font> fonts,
            Function<String, BufferedImage> images) {
        this.target = target;
        this.fonts = fonts;
        this.images = images;
        g = target.createGraphics();
        g.setComposite(AlphaComposite.Clear);
        g.fillRect(0, 0, target.getWidth(), target.getHeight());
        g.setComposite(AlphaComposite.SrcOver);
        g.scale(scale, scale);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(
                RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(
                RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
    }

    public void close() {
        g.dispose();
    }

    public Font font(String id) {
        return fonts.apply(id);
    }

    public static Font load(InputStream data) throws IOException, FontFormatException {
        return Font.createFont(Font.TRUETYPE_FONT, data);
    }

    public static Color rgba(int c) {
        return new Color(c, true);
    }

    public static Shape corners(Box b, double tl, double tr, double br, double bl) {
        double r = Math.min(b.w(), b.h()) * .5, x = b.x(), y = b.y(), u = b.right(), v = b.bottom();
        tl = Math.clamp(tl, 0, r);
        tr = Math.clamp(tr, 0, r);
        br = Math.clamp(br, 0, r);
        bl = Math.clamp(bl, 0, r);
        Path2D p = new Path2D.Double();
        p.moveTo(x + tl, y);
        p.lineTo(u - tr, y);
        p.quadTo(u, y, u, y + tr);
        p.lineTo(u, v - br);
        p.quadTo(u, v, u - br, v);
        p.lineTo(x + bl, v);
        p.quadTo(x, v, x, v - bl);
        p.lineTo(x, y + tl);
        p.quadTo(x, y, x + tl, y);
        p.closePath();
        return p;
    }

    public static Shape ellipse(double x, double y, double w, double h) {
        return new Ellipse2D.Double(x, y, w, h);
    }

    public static Shape circle(double x, double y, double radius) {
        return ellipse(x - radius, y - radius, radius * 2, radius * 2);
    }

    public static Shape arc(double cx, double cy, double r, double start, double span) {
        return new Arc2D.Double(cx - r, cy - r, 2 * r, 2 * r, start, span, Arc2D.OPEN);
    }

    public void paint(Shape shape, Paint material) {
        g.setPaint(material);
        g.fill(shape);
    }

    public void stroke(Shape shape, float width, int color) {
        g.setStroke(new BasicStroke(width, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(rgba(color));
        g.draw(shape);
    }

    public static Paint linear(float x, float y, float u, float v, int a, int b) {
        return new GradientPaint(x, y, rgba(a), u, v, rgba(b));
    }

    public static Paint radial(float x, float y, float r, int a, int b) {
        return new RadialGradientPaint(x, y, r, new float[] {0, 1}, new Color[] {rgba(a), rgba(b)});
    }

    public void layer(
            double x, double y, double scale, double angle, double opacity, Runnable draw) {
        var old = g.getTransform();
        var composite = (AlphaComposite) g.getComposite();
        try {
            g.translate(x, y);
            g.rotate(angle);
            g.scale(scale, scale);
            g.setComposite(
                    composite.derive((float) Math.clamp(opacity, 0, 1) * composite.getAlpha()));
            draw.run();
        } finally {
            g.setComposite(composite);
            g.setTransform(old);
        }
    }

    public void transformed(Box b, Pose p, Runnable paint) {
        var old = g.getTransform();
        try {
            g.translate(p.cx(b) + p.dx(), p.cy(b) + p.dy());
            g.rotate(p.angle());
            g.scale(p.scale(), p.scale());
            g.translate(-p.cx(b), -p.cy(b));
            paint.run();
        } finally {
            g.setTransform(old);
        }
    }

    public void pushClip(Box b) {
        clips.push(g.getClip());
        g.clipRect(b.x(), b.y(), b.w(), b.h());
    }

    public void popClip() {
        g.setClip(clips.pop());
    }

    public void fill(Box b, int color) {
        g.setColor(rgba(color));
        g.fillRect(b.x(), b.y(), b.w(), b.h());
    }

    public void gradient(Box b, int top, int bottom) {
        paint(
                new Rectangle(b.x(), b.y(), b.w(), b.h()),
                linear(0, b.y(), 0, b.bottom(), top, bottom));
    }

    public void round(Box b, int r, int color) {
        paint(new RoundRectangle2D.Double(b.x(), b.y(), b.w(), b.h(), 2 * r, 2 * r), rgba(color));
    }

    public void image(Box b, String id) {
        image(b, images.apply(id), true);
    }

    public void image(Box b, BufferedImage image, boolean smooth) {
        filter(smooth);
        g.drawImage(image, b.x(), b.y(), b.w(), b.h(), null);
    }

    private void filter(boolean smooth) {
        g.setRenderingHint(
                RenderingHints.KEY_INTERPOLATION,
                smooth
                        ? RenderingHints.VALUE_INTERPOLATION_BILINEAR
                        : RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
    }

    public void nine(Box b, BufferedImage src, int sourceEdge, int targetEdge, boolean smooth) {
        filter(smooth);
        int d = Math.clamp(targetEdge, 0, Math.min(b.w(), b.h()) / 2),
                s = Math.clamp(sourceEdge, 0, Math.min(src.getWidth(), src.getHeight()) / 2);
        int[] x = {b.x(), b.x() + d, b.right() - d, b.right()},
                y = {b.y(), b.y() + d, b.bottom() - d, b.bottom()},
                u = {0, s, src.getWidth() - s, src.getWidth()},
                v = {0, s, src.getHeight() - s, src.getHeight()};
        for (int i = 0; i < 3; i++)
            for (int j = 0; j < 3; j++)
                g.drawImage(
                        src, x[i], y[j], x[i + 1], y[j + 1], u[i], v[j], u[i + 1], v[j + 1], null);
    }

    /** Downsample a snapshot of the current UI layer before convolution. */
    public BufferedImage backdrop(int divisor, int radius) {
        if (divisor < 1) throw new IllegalArgumentException("divisor");
        var reduced =
                new BufferedImage(
                        Math.max(1, target.getWidth() / divisor),
                        Math.max(1, target.getHeight() / divisor),
                        BufferedImage.TYPE_INT_ARGB_PRE);
        var snapshot = reduced.createGraphics();
        try {
            snapshot.setRenderingHint(
                    RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            snapshot.drawImage(target, 0, 0, reduced.getWidth(), reduced.getHeight(), null);
        } finally {
            snapshot.dispose();
        }
        return blur(reduced, radius);
    }

    public static BufferedImage mask(BufferedImage source, Shape path) {
        var dst =
                new BufferedImage(
                        source.getWidth(), source.getHeight(), BufferedImage.TYPE_INT_ARGB_PRE);
        var a = dst.createGraphics();
        try {
            a.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            a.fill(path);
            a.setComposite(AlphaComposite.SrcIn);
            a.drawImage(source, 0, 0, null);
        } finally {
            a.dispose();
        }
        return dst;
    }

    /** Separable Gaussian, radius in physical pixels. Keep transparent padding around shadows. */
    public static BufferedImage blur(BufferedImage source, int radius) {
        if (radius < 1) return source;
        float[] weights = new float[2 * radius + 1];
        float total = 0;
        for (int i = -radius; i <= radius; i++)
            total += weights[i + radius] = (float) Math.exp(-4.5 * i * i / (radius * radius));
        for (int i = 0; i < weights.length; i++) weights[i] /= total;
        var tmp =
                new ConvolveOp(new Kernel(weights.length, 1, weights), ConvolveOp.EDGE_NO_OP, null)
                        .filter(source, null);
        return new ConvolveOp(new Kernel(1, weights.length, weights), ConvolveOp.EDGE_NO_OP, null)
                .filter(tmp, null);
    }

    public static BufferedImage shadow(
            int w, int h, Shape path, int color, int dx, int dy, int radius, boolean inner) {
        var src = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB_PRE);
        var a = src.createGraphics();
        try {
            a.setColor(rgba(color));
            if (inner) {
                a.fillRect(0, 0, w, h);
                a.setComposite(AlphaComposite.Clear);
            }
            a.translate(dx, dy);
            a.fill(path);
        } finally {
            a.dispose();
        }
        var result = blur(src, radius);
        return inner ? mask(result, path) : result;
    }

    public record Type(
            Font font,
            float size,
            float tracking,
            float leading,
            Node.Anchor horizontal,
            Node.Anchor vertical,
            boolean wrap,
            boolean fit) {
        public Font face() {
            return font.deriveFont(size).deriveFont(Map.of(TextAttribute.TRACKING, tracking));
        }
    }

    public double measure(Font f, String text) {
        return f.getStringBounds(text, g.getFontRenderContext()).getWidth();
    }

    public String shorten(Font f, String s, double w) {
        if (measure(f, s) <= w) return s;
        while (!s.isEmpty() && measure(f, s + "…") > w)
            s = s.substring(0, s.offsetByCodePoints(s.length(), -1));
        return measure(f, "…") > w ? "" : s + "…";
    }

    private static double offset(Node.Anchor a, double space) {
        return switch (a) {
            case START -> 0;
            case CENTER -> space / 2;
            case END -> space;
        };
    }

    public List<String> lines(Font f, String value, int width, boolean wrap) {
        List<String> result = new ArrayList<>();
        for (String paragraph : value.split("\\R", -1)) {
            String line = "";
            if (wrap)
                for (String word : paragraph.split(" ")) {
                    String next = line.isEmpty() ? word : line + " " + word;
                    if (!line.isEmpty() && measure(f, next) > width) {
                        result.add(line);
                        line = word;
                    } else line = next;
                }
            else line = paragraph;
            result.add(line);
        }
        return result;
    }

    public void type(Box b, String value, Type type, int color) {
        if (b.w() == 0 || b.h() == 0) return;
        Font f = type.face();
        List<String> rows = lines(f, value, b.w(), type.wrap());
        if (type.fit()) {
            double longest = 1;
            for (String line : rows) longest = Math.max(longest, measure(f, line));
            double factor =
                    Math.min(
                            b.w() / longest,
                            b.h() / (double) (rows.size() * g.getFontMetrics(f).getHeight()));
            if (factor < 1) f = f.deriveFont((float) Math.max(1, f.getSize2D() * factor));
        }
        var metrics = f.getLineMetrics("Ágj", g.getFontRenderContext());
        float step = Math.max(1, metrics.getHeight() + type.leading());
        int count = Math.min(rows.size(), Math.max(1, (int) ((b.h() + type.leading()) / step)));
        double y =
                b.y()
                        + metrics.getAscent()
                        + offset(type.vertical(), b.h() - count * step + type.leading());
        pushClip(b);
        try {
            g.setFont(f);
            g.setColor(rgba(color));
            for (int i = 0; i < count; i++) {
                String line =
                        shorten(
                                f,
                                rows.get(i) + (i == count - 1 && count < rows.size() ? "…" : ""),
                                b.w());
                g.drawString(
                        line,
                        (float) (b.x() + offset(type.horizontal(), b.w() - measure(f, line))),
                        (float) y);
                y += step;
            }
        } finally {
            popClip();
        }
    }

    public void text(Box b, String text, String font, int color, float scale) {
        type(
                b,
                text,
                new Type(
                        fonts.apply(font),
                        9 * scale,
                        0,
                        0,
                        Node.Anchor.CENTER,
                        Node.Anchor.CENTER,
                        false,
                        true),
                color);
    }

    public void editor(Node n, Theme t) {
        editor(n, t, font(t.font()).deriveFont(9f * t.scale()));
    }

    public void editor(Node n, Theme t, Font face) {
        Box b = n.bounds().inset(5);
        pushClip(b);
        try {
            String value = n.value();
            String text = value.isEmpty() && !n.focused() ? n.caption() : value;
            var layout =
                    new java.awt.font.TextLayout(
                            text.isEmpty() ? " " : text, face, g.getFontRenderContext());
            int cursor = Math.min(n.caret, text.length()),
                    anchor = Math.min(n.anchor, text.length());
            float caret = layout.getCaretInfo(java.awt.font.TextHitInfo.leading(cursor))[0];
            float x;
            if (layout.getAdvance() <= b.w()) x = b.x() + (b.w() - layout.getAdvance()) / 2;
            else
                x =
                        b.x()
                                + Math.max(
                                        b.w() - layout.getAdvance() - 1,
                                        Math.min(0, b.w() - caret - 1));
            float y = b.y() + (b.h() + layout.getAscent() - layout.getDescent()) / 2;
            if (n.focused() && anchor != cursor)
                paint(
                        AffineTransform.getTranslateInstance(x, y)
                                .createTransformedShape(
                                        layout.getLogicalHighlightShape(cursor, anchor)),
                        rgba((t.accent() & 0xffffff) | 0x66000000));
            n.textHit = px -> layout.hitTestChar((float) px - x, 0).getInsertionIndex();
            g.setColor(rgba(t.ink()));
            layout.draw(g, x, y);
            if (n.focused() && n.blink)
                stroke(
                        new Line2D.Float(
                                x + caret,
                                y - layout.getAscent(),
                                x + caret,
                                y + layout.getDescent()),
                        .7f,
                        t.ink());
        } finally {
            popClip();
        }
    }
}
