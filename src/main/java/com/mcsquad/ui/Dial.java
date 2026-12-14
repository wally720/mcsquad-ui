package com.mcsquad.ui;

import java.awt.geom.Line2D;
import java.util.List;
import java.util.Objects;

/** A consumer-driven analog scale. Angles are degrees counterclockwise from the right. */
public record Dial(double min, double max, double start, double sweep, int divisions,
                   List<Zone> zones) {
    public record Zone(double from, double to, int color) {
        public Zone {
            if (!Double.isFinite(from) || !Double.isFinite(to) || from >= to)
                throw new IllegalArgumentException("Invalid zone");
        }
    }

    public Dial {
        if (!Double.isFinite(max - min) || min >= max || !Double.isFinite(start)
                || !Double.isFinite(sweep) || sweep == 0 || Math.abs(sweep) > 360
                || divisions < 1 || divisions > 360)
            throw new IllegalArgumentException("Invalid dial scale");
        zones = List.copyOf(zones);
    }

    public double fraction(double value) {
        if (!Double.isFinite(value)) throw new IllegalArgumentException("Invalid dial value");
        return (Math.clamp(value, min, max) - min) / (max - min);
    }

    public double angle(double value) { return start + sweep * fraction(value); }

    /** Evaluate at a caller-owned time; no clock or state is stored by the dial. */
    public double interpolate(double from, double to, Motion motion, double now) {
        return Motion.mix(Math.clamp(from, min, max), Math.clamp(to, min, max),
                Math.clamp(Objects.requireNonNull(motion).at(now), 0, 1));
    }

    public record Style(int track, int fill, int ticks, int pointer, boolean needle) {
        public static Style from(Theme theme, boolean needle) {
            return new Style(theme.edge(), theme.accent(), theme.ink(), theme.highlight(), needle);
        }
    }

    /** Default Art face; a custom painter can reuse fraction, angle and zones with any backend. */
    public void paint(Art art, Box area, double value, Style style) {
        double position = fraction(value);
        double radius = Math.min(area.w(), area.h()) * .42;
        if (radius < 2) return;
        double x = area.x() + area.w() * .5, y = area.y() + area.h() * .5;
        float width = (float) Math.max(1, radius * .095);
        art.stroke(Art.arc(x, y, radius, start, sweep), width, style.track);
        if (position > 0)
            art.stroke(Art.arc(x, y, radius, start, sweep * position), width, style.fill);
        for (Zone zone : zones) {
            double from = fraction(zone.from), to = fraction(zone.to);
            if (from < to)
                art.stroke(Art.arc(x, y, radius * .84, start + sweep * from,
                        sweep * (to - from)), width * .55f, zone.color);
        }
        int end = Math.abs(sweep) == 360 ? divisions - 1 : divisions;
        for (int i = 0; i <= end; i++)
            mark(art, x, y, radius * .67, radius * .77,
                    start + sweep * i / divisions, 1, style.ticks);
        if (style.needle) {
            mark(art, x, y, 0, radius * .68, start + sweep * position,
                    width * .65f, style.pointer);
            art.paint(Art.circle(x, y, width * .8), Art.rgba(style.pointer));
        }
    }

    private static void mark(Art art, double x, double y, double from, double to,
                             double angle, float width, int color) {
        double a = Math.toRadians(angle), dx = Math.cos(a), dy = -Math.sin(a);
        art.stroke(new Line2D.Double(x + from * dx, y + from * dy,
                x + to * dx, y + to * dy), width, color);
    }
}
