package com.mcsquad.ui.client;

import com.mcsquad.ui.Box;

final class StudioFit {
    static int margin(int width) {
        return Math.clamp(width / 64, 5, 20);
    }

    static Box demo(int index, double amount, int width, int height) {
        boolean square = index == 1 || index == 4 || index == 15 || index == 18;
        double scale = Math.clamp(Math.min(width / 640., height / 360.), 1, 2);
        int available = width - Math.max(72, (int) Math.round(width * .17))
                - Math.max(79, (int) Math.round(width * .21)) - 2 * margin(width) - 40;
        int w = (int) Math.round((square ? 56 : 100 + 65 * amount) * scale);
        int h = (int) Math.round((square ? 56 : index == 7 ? 88 : 24) * scale);
        return new Box(0, 0, Math.clamp(w, 1, Math.max(1, available)), h);
    }

    static Box tooltip(Box anchor, int width, int height, int w, int h) {
        w = Math.clamp(w, 0, Math.max(0, width - 8));
        h = Math.clamp(h, 0, Math.max(0, height - 8));
        int x = anchor.right() + 5;
        if (x + w > width - 4) x = anchor.x() - w - 5;
        return new Box(Math.clamp(x, 4, Math.max(4, width - w - 4)),
                Math.clamp(anchor.y(), 4, Math.max(4, height - h - 4)), w, h);
    }
}
