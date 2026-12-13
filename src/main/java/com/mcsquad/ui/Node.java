package com.mcsquad.ui;

import java.util.*;
import java.util.function.*;

/** A retained tree. Zero sizes share remaining space. Mutate on the UI thread between draws. */
public final class Node {
    public enum Kind {
        ROW,
        COLUMN,
        GRID,
        PANEL,
        CARD,
        BUTTON,
        ICON_BUTTON,
        LABEL,
        IMAGE,
        TEXT_FIELD,
        SCROLL_VIEW,
        DIALOG,
        TABS,
        DROPDOWN,
        TOGGLE,
        CHECKBOX,
        SLIDER,
        TOOLTIP,
        TOAST,
        CIRCULAR_PROGRESS,
        IMAGE_BUTTON,
        PROGRESS_BAR
    }

    public enum Anchor {
        START,
        CENTER,
        END
    }

    @FunctionalInterface
    public interface Painter {
        void paint(Canvas canvas, Node node, Theme theme);
    }

    public final Kind kind;
    private final List<Node> items = new ArrayList<>();
    public final List<Node> children = Collections.unmodifiableList(items);
    Scene scene;
    boolean dirty = true, disabled, selected;
    int index;
    List<String> options = List.of();
    private java.util.function.DoubleConsumer changed = v -> {};
    private double level;
    Node parent;
    Box box = new Box(0, 0, 0, 0);
    Box clip = box;
    int width, height, margin, padding, gap, cell, offset, limit;
    Anchor horizontal = Anchor.CENTER, vertical = Anchor.CENTER;
    boolean hovered, focused, pressed, mounted;
    Runnable action = () -> {}, mount = () -> {}, unmount = () -> {};
    Painter painter;
    UnaryOperator<Theme> style = UnaryOperator.identity();
    Supplier<String> caption = () -> "";
    String texture = "";
    DoubleSupplier progress = () -> 0;
    private String value = "";
    private Consumer<String> listener = s -> {};

    private Node(Kind kind, Node... children) {
        this.kind = kind;
        items.addAll(List.of(children));
        Set<Node> unique = new HashSet<>();
        for (Node child : children) {
            if (!unique.add(child)) throw new IllegalArgumentException("Duplicate child");
            if (child.parent != null || child.mounted)
                throw new IllegalArgumentException("Already attached");
        }
        for (Node child : children) child.parent = this;
    }

    private record Visual(
            boolean hovered,
            boolean focused,
            boolean pressed,
            boolean selected,
            boolean disabled,
            int index,
            String value,
            String caption,
            double fraction,
            Pose pose,
            boolean shown) {}

    private Visual lastVisual;

    boolean changed() {
        var next =
                new Visual(
                        hovered,
                        focused,
                        pressed,
                        selected,
                        disabled(),
                        index,
                        value,
                        caption(),
                        fraction(),
                        separate ? Pose.IDENTITY : pose,
                        show.getAsBoolean());
        if (next.equals(lastVisual)) return false;
        lastVisual = next;
        return true;
    }

    DoubleToIntFunction textHit;

    public int insertion(double x, double y) {
        return textHit == null
                ? value.length()
                : Math.clamp(textHit.applyAsInt(local(x, y).x()), 0, value.length());
    }

    int caret, anchor;
    boolean blink;

    public void selection(int caret, int anchor, boolean blink) {
        this.caret = Math.clamp(caret, 0, value.length());
        this.anchor = Math.clamp(anchor, 0, value.length());
        this.blink = blink;
    }

    public int caret() {
        return caret;
    }

    public int anchor() {
        return anchor;
    }

    private boolean separate;

    /** For transforms animated on a separate surface whose owner schedules its redraw. */
    public Node layeredTransform(Pose p) {
        separate = true;
        return transform(p);
    }

    public Pose pose() {
        return pose;
    }

    Pose pose = Pose.IDENTITY;

    public Node transform(Pose p) {
        pose = Objects.requireNonNull(p);
        return this;
    }

    public Pose.Point screen(double x, double y) {
        var p = pose.forward(box, x, y);
        return parent == null ? p : parent.screen(p.x(), p.y());
    }

    public Pose.Point local(double x, double y) {
        if (parent != null) {
            var point = parent.local(x, y);
            x = point.x();
            y = point.y();
        }
        return pose.inverse(box, x, y);
    }

    boolean contains(double x, double y) {
        var p = local(x, y);
        return clip.contains(p.x(), p.y()) && (parent == null || parent.contains(x, y));
    }

    public interface MenuPainter {
        void draw(Canvas c, Node owner, Theme theme, Box bounds, int hover);
    }

    MenuPainter menuPainter;
    int rowHeight = 18;

    public Node menu(int height, MenuPainter painter) {
        if (kind != Kind.DROPDOWN || height < 1) throw new IllegalArgumentException();
        rowHeight = height;
        menuPainter = painter;
        return invalidate();
    }

    IntFunction<Node> factory;
    int total, extent, first;

    public static Node virtualList(int count, int rowHeight, IntFunction<Node> factory) {
        if (count < 0 || rowHeight <= 0 || (long) count * rowHeight > Integer.MAX_VALUE)
            throw new IllegalArgumentException();
        Node n = scrollView(0);
        n.total = count;
        n.extent = rowHeight;
        n.factory = Objects.requireNonNull(factory);
        return n;
    }

    void window(Box b, Box clip) {
        limit = Math.max(0, total * extent - b.h());
        offset = Math.min(offset, limit);
        int begin = offset / extent, end = Math.min(total, Math.ceilDiv(offset + b.h(), extent));
        while (!items.isEmpty() && (first < begin || first >= end)) {
            remove(items.getFirst());
            first++;
        }
        while (!items.isEmpty() && first + items.size() > end) remove(items.getLast());
        if (items.isEmpty()) first = begin;
        while (first > begin) {
            Node child = factory.apply(--first);
            add(child);
            items.addFirst(items.removeLast());
        }
        while (first + items.size() < end) add(factory.apply(first + items.size()));
        if (scene != null) scene.reindex();
        for (int i = 0; i < items.size(); i++)
            Layout.place(
                    items.get(i),
                    new Box(b.x(), b.y() + (first + i) * extent - offset, b.w(), extent),
                    clip);
    }

    public static Node row(int gap, Node... items) {
        return new Node(Kind.ROW, items).gap(gap);
    }

    public static Node column(int gap, Node... items) {
        return new Node(Kind.COLUMN, items).gap(gap);
    }

    public static Node grid(int minWidth, int gap, Node... items) {
        Node n = new Node(Kind.GRID, items).gap(gap);
        n.cell = Math.max(1, minWidth);
        return n;
    }

    public static Node panel(Node... items) {
        return new Node(Kind.PANEL, items);
    }

    public static Node card(Node... items) {
        return new Node(Kind.CARD, items);
    }

    public static Node scrollView(int gap, Node... items) {
        return new Node(Kind.SCROLL_VIEW, items).gap(gap);
    }

    public static Node label(Supplier<String> text) {
        Node n = new Node(Kind.LABEL);
        n.caption = text;
        return n;
    }

    public static Node label(String text) {
        return label(() -> text);
    }

    public static Node button(String text, Runnable onClick) {
        Node n = new Node(Kind.BUTTON);
        n.caption = () -> text;
        n.action = onClick;
        return n;
    }

    public static Node iconButton(String resource, String name, Runnable onClick) {
        Node n = new Node(Kind.ICON_BUTTON);
        n.texture = resource;
        n.caption = () -> name;
        n.action = onClick;
        return n;
    }

    public static Node image(String resource) {
        Node n = new Node(Kind.IMAGE);
        n.texture = resource;
        return n;
    }

    public static Node textField(String hint, Consumer<String> changed) {
        Node n = new Node(Kind.TEXT_FIELD);
        n.caption = () -> hint;
        n.listener = changed;
        return n;
    }

    public static Node progressBar(DoubleSupplier fraction) {
        Node n = new Node(Kind.PROGRESS_BAR);
        n.progress = fraction;
        return n;
    }

    public Node size(int w, int h) {
        width = Math.max(0, w);
        height = Math.max(0, h);
        return invalidate();
    }

    public Node margin(int m) {
        margin = Math.max(0, m);
        return invalidate();
    }

    public Node padding(int p) {
        padding = Math.max(0, p);
        return invalidate();
    }

    public Node gap(int g) {
        gap = Math.max(0, g);
        return invalidate();
    }

    public Node anchor(Anchor x, Anchor y) {
        horizontal = x;
        vertical = y;
        return invalidate();
    }

    public Node paint(Painter p) {
        painter = p;
        return invalidate();
    }

    public Node style(UnaryOperator<Theme> s) {
        style = s;
        return invalidate();
    }

    public Node lifecycle(Runnable enter, Runnable exit) {
        mount = enter;
        unmount = exit;
        return this;
    }

    public Box bounds() {
        return box;
    }

    public Box visible() {
        return clip;
    }

    public boolean hovered() {
        return hovered;
    }

    public boolean focused() {
        return focused;
    }

    public boolean pressed() {
        return pressed;
    }

    public String caption() {
        return caption.get();
    }

    public String texture() {
        return texture;
    }

    public double fraction() {
        return Math.clamp(progress.getAsDouble(), 0, 1);
    }

    public int scrollOffset() {
        return offset;
    }

    public int scrollLimit() {
        return limit;
    }

    public String value() {
        return value;
    }

    public void value(String next) {
        if (!value.equals(next)) {
            value = Objects.requireNonNull(next);
            listener.accept(next);
        }
    }

    public Node add(Node c) {
        if (c.parent != null || c.mounted) throw new IllegalArgumentException("Already attached");
        for (Node a = this; a != null; a = a.parent)
            if (a == c) throw new IllegalArgumentException("Cycle");
        if (scene != null) scene.checkOwner();
        items.add(c);
        c.parent = this;
        try {
            if (scene != null) scene.attach(c);
        } catch (RuntimeException | Error failure) {
            items.remove(c);
            c.parent = null;
            throw failure;
        }
        return invalidate();
    }

    public Node remove(Node c) {
        if (scene != null) scene.checkOwner();
        if (items.remove(c)) {
            try {
                if (scene != null) scene.detach(c);
            } finally {
                c.parent = null;
                if (items.isEmpty() && factory == null) offset = limit = 0;
                invalidate();
            }
        }
        return this;
    }

    public Node invalidate() {
        for (Node n = this; n != null; n = n.parent) n.dirty = true;
        return this;
    }

    public Node caption(String s) {
        caption = () -> s;
        return this;
    }

    public boolean mounted() {
        return mounted;
    }

    public Node disabled(boolean d) {
        disabled = d;
        if (d && scene != null) scene.clearInput(this);
        return this;
    }

    public boolean disabled() {
        return disabled || parent != null && parent.disabled();
    }

    public boolean selected() {
        return selected;
    }

    public Node selected(boolean s) {
        selected = s;
        return this;
    }

    public int index() {
        return index;
    }

    public List<String> options() {
        return options;
    }

    public static Node dialog(Node... body) {
        return new Node(Kind.DIALOG, body);
    }

    public static Node toast(String s) {
        return new Node(Kind.TOAST).caption(s);
    }

    public static Node tooltip(Node owner, String s) {
        Node n = new Node(Kind.TOOLTIP).caption(s);
        n.owner = owner;
        n.show = () -> owner.mounted() && (owner.hovered() || owner.focused());
        return n;
    }

    Node owner;
    BooleanSupplier show = () -> true;

    public static Node imageButton(String id, String name, Runnable run) {
        Node n = new Node(Kind.IMAGE_BUTTON).caption(name);
        n.texture = id;
        n.action = run;
        return n;
    }

    private static Node binary(Kind k, String label, boolean initial, Consumer<Boolean> update) {
        Node n = new Node(k).caption(label).selected(initial);
        n.action = () -> update.accept(n.selected = !n.selected);
        return n;
    }

    public static Node toggle(String label, boolean initial, Consumer<Boolean> update) {
        return binary(Kind.TOGGLE, label, initial, update);
    }

    public static Node checkbox(String label, boolean initial, Consumer<Boolean> update) {
        return binary(Kind.CHECKBOX, label, initial, update);
    }

    public static Node circularProgress(DoubleSupplier amount) {
        Node n = new Node(Kind.CIRCULAR_PROGRESS);
        n.progress = amount;
        return n;
    }

    public static Node slider(double initial, DoubleConsumer update) {
        Node n = new Node(Kind.SLIDER);
        n.level = Math.clamp(initial, 0, 1);
        n.progress = () -> n.level;
        n.changed = update;
        return n;
    }

    void slide(double v) {
        level = Math.clamp(v, 0, 1);
        changed.accept(level);
    }

    public static Node tabs(List<String> names, IntConsumer update) {
        Node group = new Node(Kind.TABS);
        for (String name : names) {
            int i = group.items.size();
            group.add(
                    button(
                                    name,
                                    () -> {
                                        group.items.get(group.index).selected(false);
                                        group.index = i;
                                        group.items.get(i).selected(true);
                                        update.accept(i);
                                    })
                            .selected(i == 0));
        }
        return group;
    }

    public static Node dropdown(List<String> names, IntConsumer update) {
        Node n = new Node(Kind.DROPDOWN);
        n.options = List.copyOf(names);
        if (names.isEmpty()) throw new IllegalArgumentException("Empty dropdown");
        n.caption = () -> n.options.get(n.index);
        n.action = () -> n.selected = !n.selected;
        n.choice = update;
        return n;
    }

    IntConsumer choice = i -> {};

    boolean interactive() {
        return !disabled()
                && switch (kind) {
                    case BUTTON,
                            ICON_BUTTON,
                            TEXT_FIELD,
                            IMAGE_BUTTON,
                            TOGGLE,
                            CHECKBOX,
                            SLIDER,
                            DROPDOWN ->
                            true;
                    default -> false;
                };
    }
}
