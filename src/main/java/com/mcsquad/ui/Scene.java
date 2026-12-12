package com.mcsquad.ui;

import static com.mcsquad.ui.Node.Kind.*;

import java.util.*;

/** One scene per screen, confined to its UI thread. */
public final class Scene implements AutoCloseable {
    private final Node root;
    private final List<Node> order = new ArrayList<>();
    private Box area;
    private Node focus, capture, modal, previous;
    private int passes;
    private boolean hasFields;

    public boolean hasTextFields() {
        return hasFields;
    }

    public int layoutPasses() {
        return passes;
    }

    private boolean inside(Node n, Node parent) {
        for (; n != null; n = n.parent) if (n == parent) return true;
        return false;
    }

    void clearInput(Node n) {
        if (inside(focus, n)) focus(null);
        if (inside(capture, n)) {
            capture.pressed = false;
            capture = null;
        }
    }

    private void index(Node n) {
        order.add(n);
        if (n.kind == TEXT_FIELD) hasFields = true;
        if (n.kind == DIALOG && (modal == null || !inside(n, modal))) modal = n;
        n.children.forEach(this::index);
    }

    private void reindex() {
        order.clear();
        modal = null;
        hasFields = false;
        index(root);
    }

    void attach(Node n) {
        mount(n);
        reindex();
        if (modal != null && !inside(focus, modal)) {
            if (focus != null) previous = focus;
            clearInput(root);
        }
    }

    private void unmount(Node n) {
        n.children.reversed().forEach(this::unmount);
        n.scene = null;
        n.mounted = n.focused = n.hovered = n.pressed = false;
        n.unmount.run();
    }

    void detach(Node n) {
        clearInput(n);
        unmount(n);
        reindex();
        if (modal == null && previous != null) {
            if (previous.scene == this && previous.interactive()) focus(previous);
            previous = null;
        }
    }

    private void ensure() {
        if (root.dirty && area != null) layout(area);
    }

    private Box menu(Node n) {
        int h = Math.min(area.h(), n.options.size() * 18);
        return new Box(
                n.box.x(),
                Math.clamp(
                        n.box.bottom() + h <= area.bottom() ? n.box.bottom() : n.box.y() - h,
                        area.y(),
                        area.bottom() - h),
                n.box.w(),
                h);
    }

    private boolean expanded() {
        return focus != null && focus.kind == DROPDOWN && focus.selected;
    }

    private void choose(int i) {
        Node n = focus;
        n.index = Math.floorMod(i, n.options.size());
        n.selected = false;
        n.choice.accept(n.index);
    }

    public boolean escape() {
        if (expanded()) {
            focus.selected = false;
            return true;
        }
        if (modal != null && modal.parent != null) {
            modal.parent.remove(modal);
            return true;
        }
        return false;
    }

    public boolean step(int direction) {
        if (focus == null) return false;
        if (focus.kind == SLIDER) focus.slide(focus.fraction() + direction * .05);
        else if (focus.kind == DROPDOWN) choose(focus.index + direction);
        else return false;
        return true;
    }

    public boolean drag(double x) {
        if (capture == null || capture.kind != SLIDER) return false;
        capture.slide((x - capture.box.x()) / Math.max(1, capture.box.w()));
        return true;
    }

    public Scene(Node root) {
        if (root.parent != null || root.mounted)
            throw new IllegalArgumentException("Not a free root");
        this.root = root;
        mount(root);
        reindex();
    }

    private void mount(Node n) {
        n.scene = this;
        n.mounted = true;
        n.mount.run();
        n.children.forEach(this::mount);
    }

    @Override
    public void close() {
        if (root.scene != this) return;
        unmount(root);
        order.clear();
        focus = capture = modal = previous = null;
        hasFields = false;
    }

    public void layout(Box area) {
        if (area.equals(this.area) && !root.dirty) return;
        passes++;
        this.area = area;
        Layout.place(root, area, area);
    }

    public Node focused() {
        return focus;
    }

    private Node hit(double x, double y) {
        for (Node n : order.reversed())
            if ((modal == null || inside(n, modal)) && n.interactive() && n.clip.contains(x, y))
                return n;
        return null;
    }

    private void focus(Node next) {
        if (expanded() && focus != next) focus.selected = false;
        if (focus != null) focus.focused = false;
        focus = next;
        if (focus != null) focus.focused = true;
    }

    public boolean down(double x, double y) {
        ensure();
        if (expanded() && menu(focus).contains(x, y)) {
            Box b = menu(focus);
            choose((int) ((y - b.y()) * focus.options.size() / b.h()));
            return true;
        }
        if (capture != null) capture.pressed = false;
        capture = hit(x, y);
        focus(capture);
        if (capture != null) capture.pressed = true;
        drag(x);
        return capture != null;
    }

    public boolean up(double x, double y) {
        ensure();
        Node n = capture;
        capture = null;
        if (n == null) return false;
        n.pressed = false;
        if (hit(x, y) == n) n.action.run();
        return true;
    }

    public boolean activate() {
        ensure();
        if (focus == null || focus.kind == TEXT_FIELD || focus.clip.h() == 0 || focus.clip.w() == 0)
            return false;
        focus.action.run();
        return true;
    }

    public void tab(boolean reverse) {
        ensure();
        int i = focus == null ? (reverse ? 0 : -1) : order.indexOf(focus);
        for (int k = 0; k < order.size(); k++) {
            i = Math.floorMod(i + (reverse ? -1 : 1), order.size());
            Node n = order.get(i);
            if ((modal != null && !inside(n, modal))
                    || !n.interactive()
                    || n.box.w() == 0
                    || n.box.h() == 0) continue;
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
        n.invalidate();
        layout(area);
        if (focus != null && (focus.clip.h() == 0 || focus.clip.w() == 0)) focus(null);
        return true;
    }

    public boolean wheel(double x, double y, int pixels) {
        ensure();
        for (Node n : order.reversed())
            if ((modal == null || inside(n, modal))
                    && n.kind == SCROLL_VIEW
                    && n.clip.contains(x, y)
                    && scroll(n, pixels)) return true;
        return false;
    }

    public void draw(Canvas c, Theme theme, double x, double y) {
        ensure();
        Node hover = hit(x, y);
        for (Node n : order) n.hovered = n == hover;
        draw(root, c, theme);
        if (expanded()) {
            Box b = menu(focus);
            c.frame(b, theme.radius(), theme.edge(), theme.card());
            int count = focus.options.size();
            for (int i = 0; i < count; i++) {
                Box line = new Box(b.x(), b.y() + i * b.h() / count, b.w(), b.h() / count);
                c.text(
                        line,
                        focus.options.get(i),
                        theme.font(),
                        line.contains(x, y) ? theme.accent() : theme.ink(),
                        theme.scale());
            }
        }
    }

    private void draw(Node n, Canvas c, Theme inherited) {
        if (!n.show.getAsBoolean() || n.clip.w() == 0 || n.clip.h() == 0) return;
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
