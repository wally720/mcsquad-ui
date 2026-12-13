package com.mcsquad.ui;

/** Resolve a layout against logical GUI space before mounting or resizing it. */
public record Responsive(double ratio, int min, int max) {
    public Responsive {
        if (!Double.isFinite(ratio) || ratio < 0 || min < 0 || max < min)
            throw new IllegalArgumentException();
    }

    public static Responsive fixed(int size) {
        return new Responsive(0, size, size);
    }

    public int resolve(int available) {
        return Math.min(available, Math.clamp(Math.round(available * ratio), min, max));
    }

    public static double fit(Box area, int width, int height) {
        if (width <= 0 || height <= 0) throw new IllegalArgumentException();
        return Math.min((double) area.w() / width, (double) area.h() / height);
    }

    public static Node flow(int width, int breakpoint, int gap, Node... children) {
        return width < breakpoint ? Node.column(gap, children) : Node.row(gap, children);
    }
}
