package com.mcsquad.ui.client;

import com.mcsquad.ui.*;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

import java.awt.Font;
import java.awt.image.BufferedImage;
import java.util.*;
import java.util.function.Consumer;

import javax.imageio.ImageIO;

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
    private long epoch = Long.MIN_VALUE;
    private final Map<String, Font> faces = new HashMap<>();
    private final Map<String, BufferedImage> textures = new HashMap<>();

    public Layers() {
        this(null);
    }

    public void frame(Runnable compose) {
        if (epoch != Resources.epoch) {
            close();
            epoch = Resources.epoch;
        }
        begin();
        try {
            compose.run();
        } finally {
            end();
        }
    }

    public void still(String id, GuiGraphicsExtractor g, Box b, Consumer<Art> paint) {
        draw(id, g, b, 0, paint);
    }

    public void animate(String id, GuiGraphicsExtractor g, Box b, int fps, Consumer<Art> paint) {
        draw(id, g, b, interval(System.nanoTime(), fps), paint);
    }

    public static long interval(long nanos, int fps) {
        if (fps < 1 || fps > 240) throw new IllegalArgumentException("fps");
        return Math.floorDiv(nanos, 1_000_000_000L / fps);
    }

    public static boolean fits(long reserved, long budget, long cost) {
        return reserved >= 0 && cost >= 0 && reserved <= budget && cost <= budget - reserved;
    }

    private boolean limited;

    public boolean limited() {
        return limited;
    }

    protected Font face(String name) {
        return faces.computeIfAbsent(
                name,
                k -> {
                    if (k.equals("minecraft:default")) k = "mcsquad_ui:font/dejavusans.ttf";
                    try (var stream =
                            Minecraft.getInstance()
                                    .getResourceManager()
                                    .open(Identifier.parse(k))) {
                        return Art.load(stream);
                    } catch (Exception e) {
                        throw new IllegalArgumentException("Font: " + k, e);
                    }
                });
    }

    protected BufferedImage texture(String name) {
        return textures.computeIfAbsent(
                name,
                k -> {
                    try (var stream =
                            Minecraft.getInstance()
                                    .getResourceManager()
                                    .open(Identifier.parse(k))) {
                        return ImageIO.read(stream);
                    } catch (Exception e) {
                        throw new IllegalArgumentException("Texture: " + k, e);
                    }
                });
    }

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
        int d = owner == null ? Minecraft.getInstance().getWindow().getGuiScale() : owner.scale();
        long cost = estimate(b, d);
        Entry e = entries.computeIfAbsent(id, k -> new Entry());
        if (e.used) throw new IllegalStateException("Repeated layer " + id);
        if (!fits(reserved, budget, cost)) {
            limited = true;
            return;
        }
        reserved += cost;
        e.used = true;
        if (!b.equals(e.area) || e.density != d || e.rev != revision) {
            e.stamp++;
            e.area = b;
            e.density = d;
            e.rev = revision;
        }
        if (owner != null) owner.layer(e.surface, g, b, e.stamp, painter);
        else
            e.surface.draw(
                    g,
                    b,
                    d,
                    e.stamp,
                    true,
                    image -> {
                        try (var a = new Art(image, d, this::face, this::texture)) {
                            a.g.translate(-b.x(), -b.y());
                            painter.accept(a);
                        }
                    });
    }

    Surface atlas(String id, Box area, Consumer<Art> paint) {
        int d = owner.scale();
        long cost = estimate(area, d);
        if (!fits(reserved, budget, cost)) {
            limited = true;
            return null;
        }
        Entry e = entries.computeIfAbsent(id, k -> new Entry());
        if (e.used) throw new IllegalStateException(id);
        reserved += cost;
        e.used = true;
        e.surface.update(
                area,
                d,
                d,
                image -> {
                    try (Art a = new Art(image, d, this::face, this::texture)) {
                        paint.accept(a);
                    }
                });
        return e.surface;
    }

    void begin() {
        limited = false;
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
        faces.clear();
        textures.clear();
        reserved = 0;
    }
}
