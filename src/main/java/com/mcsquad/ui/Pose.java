package com.mcsquad.ui;

/** Uniform transform around the logical centre, radians clockwise on screen. */
public record Pose(double dx, double dy, double scale, double angle) {
    public static final Pose IDENTITY = new Pose(0, 0, 1, 0);

    public Pose {
        if (!(scale > 0) || !Double.isFinite(scale + angle + dx + dy))
            throw new IllegalArgumentException("pose");
    }

    public record Point(double x, double y) {}

    public double cx(Box b) {
        return b.x() + b.w() / 2.0;
    }

    public double cy(Box b) {
        return b.y() + b.h() / 2.0;
    }

    public Point forward(Box b, double x, double y) {
        double u = (x - cx(b)) * scale, v = (y - cy(b)) * scale;
        return new Point(
                cx(b) + dx + u * Math.cos(angle) - v * Math.sin(angle),
                cy(b) + dy + u * Math.sin(angle) + v * Math.cos(angle));
    }

    public Point inverse(Box b, double x, double y) {
        double u = (x - cx(b) - dx) / scale, v = (y - cy(b) - dy) / scale;
        return new Point(
                cx(b) + u * Math.cos(angle) + v * Math.sin(angle),
                cy(b) - u * Math.sin(angle) + v * Math.cos(angle));
    }
}
