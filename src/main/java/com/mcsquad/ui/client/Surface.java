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

    public void draw(
            GuiGraphicsExtractor g,
            Box b,
            int scale,
            long revision,
            boolean linear,
            Consumer<BufferedImage> render) {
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
        }
        if (resize || revision != stamp) {
            render.accept(image);
            int[] data = ((DataBufferInt) image.getRaster().getDataBuffer()).getData();
            for (int y = 0, i = 0; y < h; y++)
                for (int x = 0; x < w; x++) pixels.setPixel(x, y, data[i++]);
            pixels.writeToGpuTexture(device.createCommandEncoder(), texture);
            stamp = revision;
        }
        var sampler =
                RenderSystem.getSamplerCache()
                        .getClampToEdge(linear ? FilterMode.LINEAR : FilterMode.NEAREST);
        g.blit(view, sampler, b.x(), b.y(), b.right(), b.bottom(), 0, 1, 0, 1);
    }

    public void close() {
        if (view != null) view.close();
        if (texture != null) texture.close();
        if (pixels != null) pixels.close();
        view = null;
        texture = null;
        pixels = null;
        image = null;
    }
}
