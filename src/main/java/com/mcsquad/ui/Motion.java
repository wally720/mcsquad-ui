package com.mcsquad.ui;

import java.util.function.DoubleUnaryOperator;

public record Motion(double start, double duration, DoubleUnaryOperator curve) {
    public static final DoubleUnaryOperator LINEAR = t -> t,
            IN = t -> t * t,
            OUT = t -> 1 - (1 - t) * (1 - t),
            SMOOTH = t -> t * t * (3 - 2 * t);

    public Motion {
        if (!(duration > 0)) throw new IllegalArgumentException("duration");
    }

    public double at(double now) {
        return curve.applyAsDouble(Math.clamp((now - start) / duration, 0, 1));
    }

    public static double mix(double a, double b, double t) {
        return a + (b - a) * t;
    }

    public static int color(int a, int b, double t) {
        int out = 0;
        for (int i = 0; i < 32; i += 8)
            out |= (int) Math.round(mix(a >>> i & 255, b >>> i & 255, t)) << i;
        return out;
    }

    public interface Particle {
        void draw(double x, double y, double alpha, int index);
    }

    public static void particles(int count, double seconds, Particle paint) {
        for (int i = 0; i < count; i++) {
            double age = (seconds * (.12 + .03 * (i % 5)) + i * .61803399) % 1;
            paint.draw(
                    (i * .75487766 + .02 * Math.sin(i + seconds)) % 1,
                    1 - age,
                    Math.sin(age * Math.PI),
                    i);
        }
    }
}
