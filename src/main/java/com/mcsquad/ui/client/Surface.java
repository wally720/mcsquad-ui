package com.mcsquad.ui.client;

import com.mcsquad.ui.*;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.textures.*;

import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.util.function.Consumer;

/** One reusable upload per changed layer. Use only on Minecraft's render thread. */
public final class Surface implements AutoCloseable {
    private BufferedImage image;
    private NativeImage pixels;
    private GpuTexture texture;
    private GpuTextureView view;
    private long stamp;
    private int[] row;
    private java.nio.IntBuffer buffer;
    private boolean valid;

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
        int w = b.w() * scale, h = b.h() * scale;
        if (w <= 0 || h <= 0) return;
        var device = RenderSystem.getDevice();
        boolean resize = image == null || image.getWidth() != w || image.getHeight() != h;
        if (resize) {
            close();
            image = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
            pixels = new NativeImage(w, h, false);
            texture =
                    device.createTexture(() -> "MCSquad UI", 5, GpuFormat.RGBA8_UNORM, w, h, 1, 1);
            view = device.createTextureView(texture);
            Metrics.live++;
            Metrics.resident += 4L * w * h;
            row = new int[w];
            buffer = pixels.getPixelBytes().order(java.nio.ByteOrder.LITTLE_ENDIAN).asIntBuffer();
        }
        if (!valid || revision != stamp) {
            Metrics.invalidations++;
            Metrics.totalInvalidations++;
            long start = System.nanoTime();
            render.accept(image);
            long elapsed = System.nanoTime() - start;
            Metrics.raster += elapsed;
            Metrics.totalRaster += elapsed;
            Metrics.paints++;
            start = System.nanoTime();
            Pixels.pack(((DataBufferInt) image.getRaster().getDataBuffer()).getData(), row, buffer);
            elapsed = System.nanoTime() - start;
            Metrics.copy += elapsed;
            Metrics.totalCopy += elapsed;
            start = System.nanoTime();
            pixels.writeToGpuTexture(device.createCommandEncoder(), texture);
            elapsed = System.nanoTime() - start;
            Metrics.submit += elapsed;
            Metrics.totalSubmit += elapsed;
            Metrics.totalBytes += 4L * w * h;
            Metrics.totalPaints++;
            Metrics.bytes += 4L * w * h;
            stamp = revision;
            valid = true;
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
