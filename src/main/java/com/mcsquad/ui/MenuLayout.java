package com.mcsquad.ui;

/** GUI units. The menu origin stays fixed even when the artwork is clipped. */
public record MenuLayout(Box menu, Box panel, Box visible, Box available) {
    public record Margins(int left, int top, int right, int bottom) {
        public static final Margins DEFAULT = new Margins(7, 19, 7, 7);

        public Margins {
            if (left < 0 || top < 0 || right < 0 || bottom < 0)
                throw new IllegalArgumentException("Negative menu margin");
        }
    }

    public static MenuLayout fit(Box menu, int width, int height, Margins m) {
        Box screen = new Box(0, 0, width, height);
        int horizontal = Math.addExact(m.left, m.right);
        int vertical = Math.addExact(m.top, m.bottom);
        Box panel = new Box(menu.x() - m.left, menu.y() - m.top,
                Math.addExact(menu.w(), horizontal), Math.addExact(menu.h(), vertical));
        return new MenuLayout(menu, panel, panel.intersect(screen),
                new Box(m.left, m.top, width - horizontal, height - vertical));
    }

    /** Translate a menu-local rectangle to screen coordinates. */
    public Box at(int x, int y, int w, int h) {
        return new Box(menu.x() + x, menu.y() + y, w, h);
    }
}
