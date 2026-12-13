package com.mcsquad.ui;

import java.util.Map;

public record Theme(
        int panel,
        int card,
        int edge,
        int ink,
        int accent,
        int highlight,
        String font,
        float scale,
        int radius,
        Map<String, String> textures,
        Map<Node.Kind, Node.Painter> painters,
        Effects effects) {
    public record Effects(float border, float tracking, int shadow, int glow, float seconds) {}

    public Theme(
            int panel,
            int card,
            int edge,
            int ink,
            int accent,
            int highlight,
            String font,
            float scale,
            int radius,
            Map<String, String> textures,
            Map<Node.Kind, Node.Painter> painters) {
        this(
                panel,
                card,
                edge,
                ink,
                accent,
                highlight,
                font,
                scale,
                radius,
                textures,
                painters,
                new Effects(1, 0, 0x66000000, accent, .22f));
    }

    public Theme {
        textures = Map.copyOf(textures);
        painters = Map.copyOf(painters);
        if (!(scale > 0 && Float.isFinite(scale)))
            throw new IllegalArgumentException("Invalid font scale");
    }

    public static Theme night() {
        return new Theme(
                0xff101828,
                0xff1b2940,
                0xff364560,
                0xfff4f8ff,
                0xff74efd2,
                0xffadffed,
                "minecraft:default",
                1,
                6,
                Map.of(),
                Map.of());
    }

    public Theme typography(String name, float size, int color) {
        return new Theme(
                panel, card, edge, color, accent, highlight, name, size, radius, textures, painters,
                effects);
    }

    /**
     * Keep readable Minecraft RGB values, otherwise tint toward the theme ink.
     * Pass opaque background endpoints and ink that contrasts with both (4.5:1).
     * With unsuitable ink the last resort is the supplied ink itself.
     */
    public static int tooltipColor(int rgb, int ink, int paper, int shade) {
        int original = rgb | 0xff000000;
        double a = luminance(paper), b = luminance(shade);
        for (int step = 0; step < 32; step++) {
            int candidate = step == 0 ? original : Motion.color(original, ink | 0xff000000, step / 32.0);
            double l = luminance(candidate);
            if ((l + .05) * 4.5 <= Math.min(a, b) + .05
                    || l + .05 >= (Math.max(a, b) + .05) * 4.5) return candidate;
        }
        return ink | 0xff000000;
    }

    private static double luminance(int rgb) {
        return .2126 * linear(rgb >> 16) + .7152 * linear(rgb >> 8) + .0722 * linear(rgb);
    }

    private static double linear(int channel) {
        double c = (channel & 255) / 255.0;
        return c <= .04045 ? c / 12.92 : Math.pow((c + .055) / 1.055, 2.4);
    }

    public void paint(Canvas c, Node n) {
        Box b = n.bounds();
        int outline = n.focused() ? accent : edge;
        int active =
                n.disabled()
                        ? edge
                        : n.selected()
                                ? highlight
                                : n.pressed() ? edge : n.hovered() ? highlight : accent;
        String image = textures.getOrDefault(n.texture(), n.texture());
        switch (n.kind) {
            case PANEL -> c.frame(b, radius, edge, panel);
            case CARD, DIALOG -> c.frame(b, radius, edge, card);
            case LABEL -> c.text(b, n.caption(), font, ink, scale);
            case IMAGE -> c.image(b, image);
            case BUTTON -> {
                c.frame(b, radius, n.focused() ? ink : active, active);
                c.text(b, n.caption(), font, n.pressed() ? ink : panel, scale);
            }
            case ICON_BUTTON, IMAGE_BUTTON -> {
                c.frame(b, radius, n.hovered() ? highlight : outline, n.pressed() ? edge : card);
                int s = Math.max(0, Math.min(b.w(), b.h()) - 8);
                c.image(new Box(b.x() + (b.w() - s) / 2, b.y() + (b.h() - s) / 2, s, s), image);
            }
            case TEXT_FIELD -> {
                c.frame(b, radius, outline, panel);
                c.editor(n, this);
            }
            case TOOLTIP, TOAST, DROPDOWN, TOGGLE, CHECKBOX -> {
                c.frame(b, radius, outline, n.selected() ? accent : card);
                String prefix =
                        n.kind == Node.Kind.CHECKBOX || n.kind == Node.Kind.TOGGLE
                                ? (n.selected() ? "[x] " : "[ ] ")
                                : "";
                c.text(b, prefix + n.caption(), font, n.selected() ? panel : ink, scale);
            }
            case CIRCULAR_PROGRESS -> {
                int r = Math.max(1, Math.min(b.w(), b.h()) / 2 - 2),
                        x = b.x() + b.w() / 2,
                        y = b.y() + b.h() / 2;
                if (c instanceof Art a) {
                    a.stroke(Art.circle(x, y, r), 3, edge);
                    a.stroke(Art.arc(x, y, r, 90, -360 * n.fraction()), 3, accent);
                } else
                    for (int i = 0; i < 360; i += 2) {
                        double angle = Math.toRadians(i);
                        c.fill(
                                new Box(
                                        x + (int) (r * Math.sin(angle)) - 1,
                                        y - (int) (r * Math.cos(angle)) - 1,
                                        2,
                                        2),
                                i < 360 * n.fraction() ? accent : edge);
                    }
            }
            case SLIDER -> {
                int r = Math.max(1, Math.min(5, Math.min(b.h(), b.w()) / 2));
                int y = b.y() + b.h() / 2,
                        x = b.x() + r + (int) Math.round((b.w() - 2 * r) * n.fraction());
                c.round(new Box(b.x(), y - 2, b.w(), 4), 2, edge);
                c.round(new Box(b.x(), y - 2, x - b.x(), 4), 2, accent);
                c.round(
                        new Box(x - r, y - r, r * 2, r * 2),
                        r,
                        n.disabled() ? edge : n.pressed() ? highlight : ink);
                if (r >= 4) c.round(new Box(x - 2, y - 2, 4, 4), 2, active);
            }
            case PROGRESS_BAR -> {
                c.round(b, radius, edge);
                c.round(
                        new Box(b.x(), b.y(), (int) Math.round(b.w() * n.fraction()), b.h()),
                        radius,
                        accent);
            }
            case SCROLL_VIEW -> {
                if (n.scrollLimit() > 0) {
                    int h = Math.max(2, b.h() * b.h() / (b.h() + n.scrollLimit()));
                    int y = b.y() + (b.h() - h) * n.scrollOffset() / n.scrollLimit();
                    c.fill(new Box(b.right() - 2, y, 2, h), accent);
                }
            }
            default -> {}
        }
    }
}
