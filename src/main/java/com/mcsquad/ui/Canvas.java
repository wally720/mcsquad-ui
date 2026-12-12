package com.mcsquad.ui;

/** Backend contract. Colors are straight ARGB. */
public interface Canvas {
    default void transformed(Box b, Pose p, Runnable paint) {
        if (!p.equals(Pose.IDENTITY)) throw new UnsupportedOperationException("Transforms");
        paint.run();
    }

    void fill(Box box, int color);

    void gradient(Box box, int top, int bottom);

    void image(Box box, String resource);

    void text(Box box, String value, String font, int color, float scale);

    void editor(Node node, Theme theme);

    void pushClip(Box box);

    void popClip();

    /** Horizontal spans in local coordinates, right edge excluded. */
    default void shape(
            Box b,
            int color,
            java.util.function.IntUnaryOperator left,
            java.util.function.IntUnaryOperator right) {
        for (int y = 0; y < b.h(); y++) {
            int start = Math.max(0, left.applyAsInt(y));
            int end = Math.min(b.w(), right.applyAsInt(y));
            if (start < end) fill(new Box(b.x() + start, b.y() + y, end - start, 1), color);
        }
    }

    default void round(Box b, int radius, int color) {
        int r = Math.clamp(radius, 0, Math.min(b.w(), b.h()) / 2);
        fill(new Box(b.x(), b.y() + r, b.w(), b.h() - 2 * r), color);
        for (int i = 0; i < r; i++) {
            double dy = r - i - .5;
            double edge = r - Math.sqrt((double) r * r - dy * dy);
            int dx = (int) Math.ceil(edge);
            int soft = color & 0xffffff | ((int) Math.round((color >>> 24) * (dx - edge)) << 24);
            for (int y : new int[] {b.y() + i, b.bottom() - 1 - i}) {
                fill(new Box(b.x() + dx, y, b.w() - 2 * dx, 1), color);
                if (dx > 0) {
                    fill(new Box(b.x() + dx - 1, y, 1, 1), soft);
                    fill(new Box(b.right() - dx, y, 1, 1), soft);
                }
            }
        }
    }

    default void frame(Box b, int radius, int edge, int surface) {
        round(b, radius, edge);
        round(b.inset(1), radius - 1, surface);
    }
}
