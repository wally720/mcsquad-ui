package com.mcsquad.ui.client;

import com.mcsquad.ui.*;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.device.GpuDevice;
import com.mojang.renderpearl.api.textures.*;

import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.nio.IntBuffer;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/** One reusable upload per changed layer. Use only on Minecraft's render thread. */
public final class Surface implements AutoCloseable {
    private BufferedImage image;
    private NativeImage pixels;
    private GpuTexture texture;
    private GpuTextureView view;
    private long stamp;
    private int[] row;
    private IntBuffer buffer;
    private boolean valid;
    private boolean packedFullImage;

    net.minecraft.client.gui.render.TextureSetup binding() {
        return net.minecraft.client.gui.render.TextureSetup.singleTexture(
                view, RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR));
    }

    void blit(
            GuiGraphicsExtractor g,
            Box b,
            boolean linear,
            float u,
            float v,
            float endU,
            float endV) {
        var sampler =
                RenderSystem.getSamplerCache()
                        .getClampToEdge(linear ? FilterMode.LINEAR : FilterMode.NEAREST);
        g.blit(view, sampler, b.x(), b.y(), b.right(), b.bottom(), u, endU, v, endV);
    }

    public void draw(
            GuiGraphicsExtractor g,
            Box b,
            int scale,
            long revision,
            boolean linear,
            Consumer<BufferedImage> render) {
        update(b, scale, revision, render);
        if (b.w() > 0 && b.h() > 0) blit(g, b, linear, 0, 0, 1, 1);
    }

    void update(Box b, int scale, long revision, Consumer<BufferedImage> render) {
        update(b, scale, revision, null, (target, region) -> render.accept(target));
    }

    void update(Box b, int scale, long revision, Box dirty, BiConsumer<BufferedImage, Box> render) {
        update(null, b, scale, revision, dirty, render);
    }

    void update(GpuDevice device, Box b, int scale, long revision, Box dirty,
            BiConsumer<BufferedImage, Box> render) {
        if (scale < 1) throw new IllegalArgumentException("scale");
        int w = Math.multiplyExact(b.w(), scale), h = Math.multiplyExact(b.h(), scale);
        Math.multiplyExact(Math.multiplyExact(w, h), 4);
        if (w <= 0 || h <= 0) return;
        if (device == null) device = RenderSystem.getDevice();
        boolean resize = image == null || image.getWidth() != w || image.getHeight() != h;
        if (resize) {
            close();
            try {
                image = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
                pixels = new NativeImage(w, h, false);
                texture =
                        device.createTexture(() -> "MCSquad UI", 5, GpuFormat.RGBA8_UNORM, w, h, 1, 1);
                view = device.createTextureView(texture);
                Metrics.live++;
                Metrics.resident += 4L * w * h;
                row = new int[w];
                buffer = pixels.getPixelBytes().order(java.nio.ByteOrder.LITTLE_ENDIAN).asIntBuffer();
            } catch (RuntimeException | Error failure) {
                close();
                throw failure;
            }
        }
        if (!valid || revision != stamp) {
            Box full = new Box(0, 0, w, h);
            Box region = valid && dirty != null ? full.intersect(dirty) : full;
            if (region.w() == 0 || region.h() == 0) {
                stamp = revision;
                return;
            }
            boolean partial = !region.equals(full);
            Metrics.invalidations++;
            Metrics.totalInvalidations++;
            long start = System.nanoTime();
            boolean diff = valid && packedFullImage && (long) w * h >= 65536;
            valid = false;
            var target = partial ? image.getSubimage(region.x(), region.y(), region.w(), region.h()) : image;
            render.accept(target, region);
            long elapsed = System.nanoTime() - start;
            Metrics.raster += elapsed;
            Metrics.totalRaster += elapsed;
            Metrics.totalRasterPixels += (long) region.w() * region.h();
            Metrics.paints++;
            start = System.nanoTime();
            int[] data = ((DataBufferInt) image.getRaster().getDataBuffer()).getData();
            long submitted = 0, bytes = 0;
            var encoder = device.createCommandEncoder();
            if (partial) {
                // Reuse the staging store; the next full update must repack before diffing.
                packRegion(data, w, region, buffer);
                int count = region.w() * region.h() * 4;
                long before = System.nanoTime();
                encoder.writeToTexture(texture, pixels.getPixelBytes().slice(0, count),
                        0, 0, region.x(), region.y(), region.w(), region.h());
                submitted = System.nanoTime() - before;
                bytes = count;
            } else {
                if (!diff) Pixels.pack(data, row, buffer);
                for (int y = 0; y < h; ) {
                    int end = diff ? Math.min(h, y + 64) : h;
                    if (!diff || Pixels.changed(data, row, buffer, y, end)) {
                        long before = System.nanoTime();
                        int count = (end - y) * w * 4;
                        encoder.writeToTexture(texture, pixels.getPixelBytes().slice(y * w * 4, count),
                                0, 0, 0, y, w, end - y);
                        submitted += System.nanoTime() - before;
                        bytes += count;
                    }
                    y = end;
                }
            }
            elapsed = System.nanoTime() - start - submitted;
            Metrics.copy += elapsed;
            Metrics.totalCopy += elapsed;
            Metrics.submit += submitted;
            Metrics.totalSubmit += submitted;
            Metrics.totalBytes += bytes;
            Metrics.totalPaints++;
            Metrics.bytes += bytes;
            stamp = revision;
            packedFullImage = !partial;
            valid = true;
        }
    }

    private static void packRegion(int[] data, int stride, Box region, IntBuffer target) {
        int index = 0;
        for (int y = region.y(); y < region.bottom(); y++) {
            int from = y * stride + region.x();
            for (int x = from; x < from + region.w(); x++) {
                int p = data[x];
                target.put(index++, (p & 0xff00ff00) | ((p & 255) << 16) | ((p >>> 16) & 255));
            }
        }
    }

    public void close() {
        valid = false;
        row = null;
        buffer = null;
        if (view != null) Metrics.resident -= 4L * image.getWidth() * image.getHeight();
        if (view != null) Metrics.live--;
        if (view != null) view.close();
        if (texture != null) texture.close();
        if (pixels != null) pixels.close();
        view = null;
        texture = null;
        pixels = null;
        image = null;
    }
}
