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
        Box raster;
        boolean used;
    }

    private final Map<String, Entry> entries = new LinkedHashMap<>();
    private long budget = 256L << 20, reserved;
    private final ArtScreen owner;
    private long epoch = Long.MIN_VALUE;
    static <V> Map<String, V> resourceCache() {
        return new LinkedHashMap<>(32, .75f, true) {
            @Override
            protected boolean removeEldestEntry(Map.Entry<String, V> eldest) {
                return size() > 32;
            }
        };
    }

    private final Map<String, Font> faces = resourceCache();
    private final Map<String, BufferedImage> textures = resourceCache();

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
                        var image = ImageIO.read(stream);
                        if (image == null) throw new java.io.IOException("Unsupported image format");
                        return image;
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

    // Leave headroom for later layers even when a single plate fills the budget.
    static Box raster(Box area, int density, long available) {
        if (area.w() == 0 || area.h() == 0) return new Box(0, 0, 0, 0);
        long pixels = available / 12;
        if (pixels < 1) throw new IllegalStateException("Insufficient layer budget");
        long allowance = Math.max(1, pixels - pixels / 8);
        double scale = Math.min(density, Math.sqrt((double) allowance / area.w() / area.h()));
        int w = (int) Math.clamp((long) (area.w() * scale), 1, Math.min(Integer.MAX_VALUE, allowance));
        int h = (int) Math.clamp((long) (area.h() * scale), 1, Math.min(Integer.MAX_VALUE, allowance / w));
        return new Box(0, 0, w, h);
    }

    private Entry acquire(String id, Box area, long revision) {
        int density = owner == null ? Minecraft.getInstance().getWindow().getGuiScale() : owner.scale();
        Entry e = entries.computeIfAbsent(id, k -> new Entry());
        if (e.used) throw new IllegalStateException("Repeated layer " + id);
        Box size = raster(area, density, budget - reserved);
        limited |= size.w() < (long) area.w() * density || size.h() < (long) area.h() * density;
        reserved += estimate(size, 1);
        e.used = true;
        if (!area.equals(e.area) || !size.equals(e.raster) || e.rev != revision) {
            e.stamp++;
            e.area = area;
            e.raster = size;
            e.rev = revision;
        }
        return e;
    }

    private Surface paint(String id, Box area, long revision, Consumer<Art> painter) {
        Entry e = acquire(id, area, revision);
        e.surface.update(e.raster, 1, e.stamp, image -> {
            try (var a = new Art(image, 1, owner == null ? this::face : owner::face,
                    owner == null ? this::texture : owner::texture)) {
                a.g.scale((double) image.getWidth() / area.w(), (double) image.getHeight() / area.h());
                a.g.translate(-area.x(), -area.y());
                painter.accept(a);
            }
        });
        return e.surface;
    }

    public void draw(
            String id, GuiGraphicsExtractor g, Box b, long revision, Consumer<Art> painter) {
        if (b.w() == 0 || b.h() == 0) return;
        if (budget - reserved < 12) {
            limited = true;
            g.fill(b.x(), b.y(), b.right(), b.bottom(), 0xff222b46);
            g.text(Minecraft.getInstance().font, "UI: memoria insuficiente", b.x(), b.y(), -1, false);
            return;
        }
        paint(id, b, revision, painter).blit(g, b, true, 0, 0, 1, 1);
    }

    Surface atlas(String id, Box area, Consumer<Art> painter) {
        if (budget - reserved < 12) {
            limited = true;
            return null;
        }
        return paint(id, area, 0, painter);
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
