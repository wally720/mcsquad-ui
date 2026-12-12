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
        return this;
    }

    public Node style(UnaryOperator<Theme> s) {
        style = s;
        return this;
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
        items.add(c);
        c.parent = this;
        if (scene != null) scene.attach(c);
        return invalidate();
    }

    public Node remove(Node c) {
        if (items.remove(c)) {
            if (scene != null) scene.detach(c);
            c.parent = null;
            if (items.isEmpty()) offset = limit = 0;
        }
        return invalidate();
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
        n.show = () -> owner.hovered() || owner.focused();
        return n;
    }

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
