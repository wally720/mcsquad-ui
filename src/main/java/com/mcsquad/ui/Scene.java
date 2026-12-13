package com.mcsquad.ui;

import static com.mcsquad.ui.Node.Kind.*;

import java.util.*;

/** One scene per screen, confined to its UI thread. */
public final class Scene implements AutoCloseable {
    private final Node root;
    private final Thread owner = Thread.currentThread();

    void checkOwner() {
        if (Thread.currentThread() != owner)
            throw new IllegalStateException("Scene accessed outside its UI thread");
    }
    private final List<Node> order = new ArrayList<>();
    private Box area;
    private Node focus, capture, modal, previous;
    private int passes;
    private boolean hasFields;

    public boolean hasTextFields() {
        return hasFields;
    }

    public Box bounds() {
        ensure();
        return root.bounds();
    }

    public int components() {
        return order.size();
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

    void reindex() {
        order.clear();
        modal = null;
        hasFields = false;
        index(root);
    }

    void attach(Node n) {
        mountSafely(n);
        reindex();
        if (modal != null && !inside(focus, modal)) {
            if (focus != null) previous = focus;
            clearInput(root);
        }
    }

    private void unmount(Node n) {
        if (n.scene != this) return;
        RuntimeException failure = null;
        for (Node child : n.children.reversed()) {
            try {
                unmount(child);
            } catch (RuntimeException e) {
                if (failure == null) failure = e;
                else if (failure != e) failure.addSuppressed(e);
            }
        }
        n.textHit = null;
        n.scene = null;
        n.mounted = n.focused = n.hovered = n.pressed = false;
        try {
            n.unmount.run();
        } catch (RuntimeException e) {
            if (failure == null) throw e;
            if (failure != e) failure.addSuppressed(e);
        }
        if (failure != null) throw failure;
    }

    void detach(Node n) {
        clearInput(n);
        if (inside(previous, n)) previous = null;
        try {
            unmount(n);
        } finally {
            reindex();
        }
        if (modal == null && previous != null) {
            if (previous.scene == this && previous.interactive()) focus(previous);
            previous = null;
        }
    }

    private void ensure() {
        checkOwner();
        if (root.dirty && area != null) layout(area);
    }

    private Box menu(Node n) {
        int h = Math.min(area.h(), n.options.size() * n.rowHeight);
        var top = n.screen(n.box.x(), n.box.y());
        var bottom = n.screen(n.box.right(), n.box.bottom());
        int anchor = (int) Math.round(bottom.y());
        int w = Math.clamp(Math.round(Math.abs(bottom.x() - top.x())), 1, Math.max(1, area.w()));
        return new Box(
                Math.clamp(
                        (int) Math.min(top.x(), bottom.x()),
                        area.x(),
                        Math.max(area.x(), area.right() - w)),
                Math.clamp(
                        anchor + h <= area.bottom() ? anchor : (int) top.y() - h,
                        area.y(),
                        area.bottom() - h),
                w,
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
        return drag(x, capture == null ? 0 : capture.box.y() + capture.box.h() / 2.0);
    }

    public boolean drag(double x, double y) {
        if (capture == null || capture.kind != SLIDER) return false;
        capture.slide((capture.local(x, y).x() - capture.box.x()) / Math.max(1, capture.box.w()));
        return true;
    }

    public Scene(Node root) {
        if (root.parent != null || root.mounted)
            throw new IllegalArgumentException("Not a free root");
        this.root = root;
        mountSafely(root);
        reindex();
    }

    private void mountSafely(Node n) {
        try {
            mount(n);
        } catch (RuntimeException | Error failure) {
            try {
                unmount(n);
            } catch (RuntimeException cleanup) {
                if (failure != cleanup) failure.addSuppressed(cleanup);
            }
            throw failure;
        }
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
        checkOwner();
        try {
            unmount(root);
        } finally {
            order.clear();
            focus = capture = modal = previous = null;
            hasFields = false;
        }
    }

    public void layout(Box area) {
        checkOwner();
        if (area.equals(this.area) && !root.dirty) return;
        passes++;
        this.area = area;
        Layout.place(root, area, area);
        root.dirty = false;
        int bottom = area.bottom();
        for (Node n : order.reversed()) {
            if (n.kind == TOAST) {
                int top = Math.min(n.box.y(), bottom - n.box.h());
                n.box = new Box(n.box.x(), top, n.box.w(), n.box.h());
                n.clip = n.box.intersect(area);
                bottom = top - 3;
            }
            if (n.owner != null) {
                Box b = n.owner.box;
                var corner = n.owner.screen(b.right(), b.y());
                int x = Math.clamp((int) corner.x() + 4, area.x(), area.right() - n.box.w());
                int y =
                        Math.clamp(
                                (int) corner.y() - n.box.h() - 3,
                                area.y(),
                                area.bottom() - n.box.h());
                n.box = new Box(x, y, n.box.w(), n.box.h());
                n.clip = n.box.intersect(area);
            }
        }
    }

    public Node focused() {
        return focus;
    }

    private Node hit(double x, double y) {
        for (Node n : order.reversed())
            if ((modal == null || inside(n, modal)) && n.interactive() && n.contains(x, y))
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
        drag(x, y);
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

    /** Mirror the focus of a native widget owning a single action node. */
    public void focusControl(boolean focused) {
        ensure();
        focus(focused && root.interactive() ? root : null);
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
                    && n.contains(x, y)
                    && scroll(n, pixels)) return true;
        return false;
    }

    private long revision;
    private int lastMenu = -1;
    private int lastPass = -1;

    public long revision(double x, double y) {
        ensure();
        Node hover = hit(x, y);
        if (lastPass != passes) {
            revision++;
            lastPass = passes;
        }
        for (Node n : order) {
            n.hovered = n == hover;
            if (n.changed()) revision++;
        }
        int row = expanded() ? menuRow(menu(focus), x, y) : -1;
        if (row != lastMenu) {
            lastMenu = row;
            revision++;
        }
        return revision;
    }

    private int menuRow(Box b, double x, double y) {
        return b.contains(x, y) ? (int) ((y - b.y()) * focus.options.size() / b.h()) : -1;
    }

    public void draw(Canvas c, Theme theme, double x, double y) {
        ensure();
        Node hover = hit(x, y);
        for (Node n : order) n.hovered = n == hover;
        draw(root, c, theme);
        if (expanded()) {
            Box b = menu(focus);
            if (focus.menuPainter != null) {
                focus.menuPainter.draw(c, focus, theme, b, menuRow(b, x, y));
                return;
            }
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
        if (!n.pose.equals(Pose.IDENTITY))
            c.transformed(n.box, n.pose, () -> paint(n, c, inherited));
        else paint(n, c, inherited);
    }

    private void paint(Node n, Canvas c, Theme inherited) {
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
