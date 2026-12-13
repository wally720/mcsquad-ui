package com.mcsquad.ui.client;

import com.mcsquad.ui.*;

import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.util.*;
import java.util.function.Consumer;

/** Per-screen retained layers. The budget counts three pixel stores, not driver overhead. */
public final class Layers implements AutoCloseable {
    private static final class Entry {
        final Surface surface = new Surface();
        Box area;
        long rev, stamp;
        int density;
        boolean used;
    }

    private final Map<String, Entry> entries = new LinkedHashMap<>();
    private long budget = 256L << 20, reserved;
    private final ArtScreen owner;

    Layers(ArtScreen owner) {
        this.owner = owner;
    }

    public void budget(long bytes) {
        if (bytes <= 0) throw new IllegalArgumentException();
        budget = bytes;
    }

    public static long estimate(Box b, int scale) {
        if (scale <= 0) throw new IllegalArgumentException();
        return Math.multiplyExact(Math.multiplyExact((long) b.w() * b.h(), 12L * scale), scale);
    }

    public long reserved() {
        return reserved;
    }

    public void draw(
            String id, GuiGraphicsExtractor g, Box b, long revision, Consumer<Art> painter) {
        int d = owner.scale();
        long cost = estimate(b, d);
        Entry e = entries.computeIfAbsent(id, k -> new Entry());
        if (e.used) throw new IllegalStateException("Repeated layer " + id);
        if (cost > budget - reserved)
            throw new IllegalStateException("Layer budget exceeded: " + id);
        reserved += cost;
        e.used = true;
        if (!b.equals(e.area) || e.density != d || e.rev != revision) {
            e.stamp++;
            e.area = b;
            e.density = d;
            e.rev = revision;
        }
        owner.layer(e.surface, g, b, e.stamp, painter);
    }

    void begin() {
        reserved = 0;
        entries.values().forEach(e -> e.used = false);
    }

    void end() {
        entries.values()
                .removeIf(
                        e -> {
                            if (e.used) return false;
                            e.surface.close();
                            return true;
                        });
    }

    public void close() {
        entries.values().forEach(e -> e.surface.close());
        entries.clear();
        reserved = 0;
    }
}
