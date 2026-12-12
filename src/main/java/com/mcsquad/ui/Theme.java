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
        Map<Node.Kind, Node.Painter> painters) {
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
                panel, card, edge, color, accent, highlight, name, size, radius, textures,
                painters);
    }

    public void paint(Canvas c, Node n) {
        Box b = n.bounds();
        int outline = n.focused() ? accent : edge;
        int active = n.pressed() ? edge : n.hovered() ? highlight : accent;
        String image = textures.getOrDefault(n.texture(), n.texture());
        switch (n.kind) {
            case PANEL -> c.frame(b, radius, edge, panel);
            case CARD -> c.frame(b, radius, edge, card);
            case LABEL -> c.text(b, n.caption(), font, ink, scale);
            case IMAGE -> c.image(b, image);
            case BUTTON -> {
                c.frame(b, radius, n.focused() ? ink : active, active);
                c.text(b, n.caption(), font, n.pressed() ? ink : panel, scale);
            }
            case ICON_BUTTON -> {
                c.frame(b, radius, n.hovered() ? highlight : outline, n.pressed() ? edge : card);
                int s = Math.max(0, Math.min(b.w(), b.h()) - 8);
                c.image(new Box(b.x() + (b.w() - s) / 2, b.y() + (b.h() - s) / 2, s, s), image);
            }
            case TEXT_FIELD -> {
                c.frame(b, radius, outline, panel);
                c.editor(n, this);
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
