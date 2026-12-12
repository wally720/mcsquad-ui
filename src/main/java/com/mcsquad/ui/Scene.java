package com.mcsquad.ui;

import static com.mcsquad.ui.Node.Kind.*;

import java.util.*;

/** One scene per screen, confined to its UI thread. */
public final class Scene implements AutoCloseable {
    private final Node root;
    private final List<Node> order = new ArrayList<>();
    private Box area;
    private Node focus, capture;

    public Scene(Node root) {
        if (root.parent != null || root.mounted)
            throw new IllegalArgumentException("Not a free root");
        this.root = root;
        mount(root);
    }

    private void mount(Node n) {
        order.add(n);
        n.mounted = true;
        n.mount.run();
        n.children.forEach(this::mount);
    }

    @Override
    public void close() {
        for (Node n : order.reversed()) {
            n.mounted = n.focused = n.pressed = n.hovered = false;
            n.unmount.run();
        }
        order.clear();
        focus = capture = null;
    }

    public void layout(Box area) {
        this.area = area;
        Layout.place(root, area, area);
    }

    public Node focused() {
        return focus;
    }

    private Node hit(double x, double y) {
        for (Node n : order.reversed()) if (n.interactive() && n.clip.contains(x, y)) return n;
        return null;
    }

    private void focus(Node next) {
        if (focus != null) focus.focused = false;
        focus = next;
        if (focus != null) focus.focused = true;
    }

    public boolean down(double x, double y) {
        if (capture != null) capture.pressed = false;
        capture = hit(x, y);
        focus(capture);
        if (capture != null) capture.pressed = true;
        return capture != null;
    }

    public boolean up(double x, double y) {
        Node n = capture;
        capture = null;
        if (n == null) return false;
        n.pressed = false;
        if (hit(x, y) == n) n.action.run();
        return true;
    }

    public boolean activate() {
        if (focus == null || focus.kind == TEXT_FIELD || focus.clip.h() == 0 || focus.clip.w() == 0)
            return false;
        focus.action.run();
        return true;
    }

    public void tab(boolean reverse) {
        int i = focus == null ? (reverse ? 0 : -1) : order.indexOf(focus);
        for (int k = 0; k < order.size(); k++) {
            i = Math.floorMod(i + (reverse ? -1 : 1), order.size());
            Node n = order.get(i);
            if (!n.interactive() || n.box.w() == 0 || n.box.h() == 0) continue;
            for (Node p = n.parent; p != null; p = p.parent) {
                if (p.kind != SCROLL_VIEW) continue;
                Box b = p.box.inset(p.padding);
                int delta =
                        n.box.y() < b.y()
                                ? n.box.y() - b.y()
                                : Math.max(0, n.box.bottom() - b.bottom());
                scroll(p, delta);
            }
            if (n.clip.w() > 0 && n.clip.h() > 0) {
                focus(n);
                return;
            }
        }
    }

    private boolean scroll(Node n, int pixels) {
        int next = Math.clamp(n.offset + pixels, 0, n.limit);
        if (next == n.offset) return false;
        n.offset = next;
        layout(area);
        if (focus != null && (focus.clip.h() == 0 || focus.clip.w() == 0)) focus(null);
        return true;
    }

    public boolean wheel(double x, double y, int pixels) {
        for (Node n : order.reversed())
            if (n.kind == SCROLL_VIEW && n.clip.contains(x, y) && scroll(n, pixels)) return true;
        return false;
    }

    public void draw(Canvas c, Theme theme, double x, double y) {
        Node hover = hit(x, y);
        for (Node n : order) n.hovered = n == hover;
        draw(root, c, theme);
    }

    private void draw(Node n, Canvas c, Theme inherited) {
        if (n.clip.w() == 0 || n.clip.h() == 0) return;
        Theme theme = n.style.apply(inherited);
        c.pushClip(n.clip);
        try {
            Node.Painter painter = n.painter != null ? n.painter : theme.painters().get(n.kind);
            if (painter == null) theme.paint(c, n);
            else painter.paint(c, n, theme);
            for (Node child : n.children) draw(child, c, theme);
        } finally {
            c.popClip();
        }
    }
}
