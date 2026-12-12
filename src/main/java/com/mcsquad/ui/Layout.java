package com.mcsquad.ui;

import static com.mcsquad.ui.Node.Kind.*;

final class Layout {
    private static int align(Node.Anchor a, int room) {
        return switch (a) {
            case START -> 0;
            case CENTER -> room / 2;
            case END -> room;
        };
    }

    static void place(Node n, Box slot, Box clip) {
        n.dirty = false;
        Box room = slot.inset(n.margin);
        int w = n.width == 0 ? room.w() : Math.min(room.w(), n.width);
        int h = n.height == 0 ? room.h() : Math.min(room.h(), n.height);
        n.box =
                new Box(
                        room.x() + align(n.horizontal, room.w() - w),
                        room.y() + align(n.vertical, room.h() - h),
                        w,
                        h);
        n.clip = clip.intersect(n.box);
        if (n.factory != null) {
            Box inner = n.box.inset(n.padding);
            n.window(inner, n.clip.intersect(inner));
            n.dirty = false;
            return;
        }
        if (n.children.isEmpty()) return;
        Box b = n.box.inset(n.padding);
        Box visible = n.clip.intersect(b);
        switch (n.kind) {
            case TABS, ROW, COLUMN, SCROLL_VIEW -> line(n, b, visible);
            case GRID -> grid(n, b, visible);
            default -> n.children.forEach(child -> place(child, b, visible));
        }
    }

    private static void line(Node n, Box b, Box clip) {
        boolean row = n.kind == ROW || n.kind == TABS, scrolling = n.kind == SCROLL_VIEW;
        int length = row ? b.w() : b.h();
        int count = n.children.size();
        int gap =
                scrolling || count == 1
                        ? n.gap
                        : Math.min(n.gap, Math.max(0, (length - count) / (count - 1)));
        int fixed = (count - 1) * gap, flex = 0;
        for (Node c : n.children) {
            int size = row ? c.width : c.height;
            if (size == 0) flex++;
            fixed += size + 2 * c.margin;
        }
        int free = Math.max(0, length - fixed);
        if (scrolling) {
            free = Math.max(free, flex * 24);
            n.limit = Math.max(0, fixed + free - length);
            n.offset = Math.min(n.offset, n.limit);
        }
        int available = Math.max(0, length - gap * (count - 1));
        int wanted = fixed - gap * (count - 1) + flex;
        boolean shrink = !scrolling && wanted > available;
        int cursor = -n.offset;
        for (Node c : n.children) {
            int size = row ? c.width : c.height;
            if (shrink) {
                int weight = Math.max(1, size) + 2 * c.margin;
                int reserve = available >= count ? 1 : 0;
                size = reserve + (int) ((long) (available - reserve * count) * weight / wanted);
                available -= size;
                wanted -= weight;
                count--;
            } else {
                if (size == 0) {
                    size = free / flex--;
                    free -= size;
                }
                size += 2 * c.margin;
            }
            if (!scrolling) size = Math.max(0, Math.min(size, length - cursor));
            Box slot =
                    row
                            ? new Box(b.x() + cursor, b.y(), size, b.h())
                            : new Box(b.x(), b.y() + cursor, b.w(), size);
            place(c, slot, clip);
            cursor += size + gap;
        }
    }

    private static void grid(Node n, Box b, Box clip) {
        int count = n.children.size();
        int cols = Math.clamp((b.w() + n.gap) / (n.cell + n.gap), 1, count);
        int rows = Math.ceilDiv(count, cols);
        for (int i = 0; i < count; i++) {
            int col = i % cols, row = i / cols;
            int x = col * (b.w() + n.gap) / cols, y = row * (b.h() + n.gap) / rows;
            int right = (col + 1) * (b.w() + n.gap) / cols - n.gap;
            int bottom = (row + 1) * (b.h() + n.gap) / rows - n.gap;
            place(n.children.get(i), new Box(b.x() + x, b.y() + y, right - x, bottom - y), clip);
        }
    }
}
