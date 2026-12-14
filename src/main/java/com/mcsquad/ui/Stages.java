package com.mcsquad.ui;

import java.util.List;
import java.util.Objects;
import java.util.OptionalDouble;

/** Display data for a sequential process; transitions and status always belong to the caller. */
public record Stages(List<Stage> items, State state, OptionalDouble progress) {
    public enum State { PENDING, CURRENT, COMPLETE, WAITING, ERROR }
    public enum Axis { HORIZONTAL, VERTICAL }

    public record Stage(String label, String icon, State state, OptionalDouble progress) {
        public Stage {
            Objects.requireNonNull(label);
            Objects.requireNonNull(icon);
            Objects.requireNonNull(state);
            validate(progress);
        }
    }

    public Stages {
        items = List.copyOf(items);
        Objects.requireNonNull(state);
        validate(progress);
    }

    private static void validate(OptionalDouble progress) {
        if (progress.isPresent()) {
            double value = progress.getAsDouble();
            if (!(value >= 0 && value <= 1))
                throw new IllegalArgumentException("Progress must be between zero and one");
        }
    }

    @FunctionalInterface
    public interface Painter {
        void paint(Canvas canvas, Box box, Stage stage, int index, Theme theme);
    }

    public void paint(Canvas canvas, Box area, Axis axis, Theme theme) {
        paint(canvas, area, axis, theme, Stages::paintStage);
    }

    /** The optional overall bar and each item have independent consumer-provided progress. */
    public void paint(Canvas canvas, Box area, Axis axis, Theme theme, Painter painter) {
        if (area.w() == 0 || area.h() == 0) return;
        int bar = progress.isPresent() ? Math.min(3, area.h()) : 0;
        int available = area.h() - bar;
        boolean vertical = axis == Axis.VERTICAL;
        int length = vertical ? available : area.w();
        for (int i = 0; available > 0 && i < items.size(); i++) {
            int start = (int) ((long) length * i / items.size());
            int end = (int) ((long) length * (i + 1) / items.size());
            if (start == end) continue;
            Box cell = vertical ? new Box(area.x(), area.y() + start, area.w(), end - start)
                    : new Box(area.x() + start, area.y(), end - start, available);
            canvas.pushClip(cell);
            try {
                painter.paint(canvas, cell, items.get(i), i, theme);
            } finally {
                canvas.popClip();
            }
        }
        if (bar != 0)
            progress(canvas, new Box(area.x(), area.bottom() - bar, area.w(), bar),
                    progress.getAsDouble(), color(state, theme), theme.edge());
    }

    private static void paintStage(Canvas canvas, Box box, Stage stage, int index, Theme theme) {
        int color = color(stage.state, theme);
        Box face = box.inset(1);
        canvas.frame(face, 3, color, theme.panel());
        switch (stage.state) {
            case COMPLETE -> canvas.text(new Box(face.x() + 2, face.y(), 10, face.h()),
                    "✓", theme.font(), color, 1);
            case WAITING -> canvas.text(new Box(face.x() + 2, face.y(), 10, face.h()),
                    "…", theme.font(), color, 1);
            case ERROR -> canvas.text(new Box(face.x() + 2, face.y(), 10, face.h()),
                    "!", theme.font(), color, 1);
            default -> {}
        }
        int lead = 13;
        if (!stage.icon.isEmpty()) {
            int size = Math.min(12, Math.max(0, face.h() - 4));
            if (size > 0) {
                canvas.image(new Box(face.x() + lead, face.y() + (face.h() - size) / 2, size, size),
                        stage.icon);
                lead += size + 2;
            }
        }
        canvas.text(new Box(face.x() + lead, face.y(), face.w() - lead, face.h()),
                stage.label, theme.font(), theme.ink(), 1);
        if (stage.progress.isPresent() && face.w() >= 4 && face.h() >= 5)
            progress(canvas, new Box(face.x() + 2, face.bottom() - 3, face.w() - 4, 2),
                    stage.progress.getAsDouble(), color, theme.edge());
    }

    private static int color(State state, Theme theme) {
        return switch (state) {
            case CURRENT, COMPLETE -> theme.accent();
            case WAITING -> theme.highlight();
            case ERROR -> 0xffff6666;
            case PENDING -> theme.edge();
        };
    }

    private static void progress(Canvas canvas, Box box, double value, int fill, int track) {
        canvas.fill(box, track);
        int width = (int) Math.round(box.w() * value);
        if (width > 0) canvas.fill(new Box(box.x(), box.y(), width, box.h()), fill);
    }
}
