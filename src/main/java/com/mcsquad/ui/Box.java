package com.mcsquad.ui;

/** Half-open logical GUI coordinates, shared by drawing and hit testing. */
public record Box(int x, int y, int w, int h) {
    public Box {
        w = Math.max(0, w);
        h = Math.max(0, h);
    }

    public int right() {
        return x + w;
    }

    public int bottom() {
        return y + h;
    }

    public boolean contains(double px, double py) {
        return x <= px && px < right() && y <= py && py < bottom();
    }

    public Box inset(int d) {
        return new Box(x + d, y + d, w - 2 * d, h - 2 * d);
    }

    public Box intersect(Box b) {
        int left = Math.max(x, b.x), top = Math.max(y, b.y);
        return new Box(
                left,
                top,
                Math.min(right(), b.right()) - left,
                Math.min(bottom(), b.bottom()) - top);
    }
}
