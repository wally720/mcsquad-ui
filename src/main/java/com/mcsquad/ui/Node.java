package com.mcsquad.ui;

import java.util.*;
import java.util.function.*;

/** A retained tree. Zero sizes share remaining space. Build children before mounting. */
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
    public final List<Node> children;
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
        this.children = List.of(children);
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
        return this;
    }

    public Node margin(int m) {
        margin = Math.max(0, m);
        return this;
    }

    public Node padding(int p) {
        padding = Math.max(0, p);
        return this;
    }

    public Node gap(int g) {
        gap = Math.max(0, g);
        return this;
    }

    public Node anchor(Anchor x, Anchor y) {
        horizontal = x;
        vertical = y;
        return this;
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

    boolean interactive() {
        return kind == Kind.BUTTON || kind == Kind.ICON_BUTTON || kind == Kind.TEXT_FIELD;
    }
}
