package com.mcsquad.ui.client;

import static org.junit.jupiter.api.Assertions.*;

import com.mcsquad.ui.Art;
import com.mcsquad.ui.Box;
import com.mojang.renderpearl.api.commands.CommandEncoder;
import com.mojang.renderpearl.api.device.GpuDevice;
import com.mojang.renderpearl.api.textures.GpuTexture;
import com.mojang.renderpearl.api.textures.GpuTextureView;

import org.junit.jupiter.api.Test;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.List;

class LayersRegionTest {
    @Test
    void mapsClippedLogicalEdgesOutwardAtReducedDensity() {
        var area = new Box(10, -7, 8, 6);
        var size = new Box(0, 0, 5, 4);
        assertEquals(new Box(0, 0, 2, 2), Layers.rasterRegion(area, size, new Box(8, -6, 4, 2)));
        assertEquals(new Box(0, 0, 0, 0), Layers.rasterRegion(area, size, new Box(18, -7, 2, 2)));
        assertEquals(size, Layers.rasterRegion(area, size, new Box(0, -10, 30, 20)));
    }

    @Test
    void staticLayerStaysCachedWhileIndicatorClearsAndUploadsOnlyItsRegion() {
        var uploads = new ArrayList<Upload>();
        var device = recordUploads(uploads);
        var area = new Box(10, 20, 8, 6);
        var size = new Box(0, 0, 16, 12);
        var dirty = Layers.rasterRegion(area, size, new Box(12, 22, 2, 2));
        try (var layers = new Layers(); var plate = new Surface(); var indicator = new Surface()) {
            plate.update(device, size, 1, 0, dirty, (image, region) ->
                    layers.paintRegion(image, region, size, area, a -> a.fill(area, 0xff112233)));
            indicator.update(device, size, 1, 0, dirty, (image, region) ->
                    layers.paintRegion(image, region, size, area, a -> a.fill(area, 0xff987654)));
            assertEquals(List.of(size, size), uploads.stream().map(Upload::region).toList());

            long raster = Metrics.totalRasterPixels, bytes = Metrics.totalBytes;
            plate.update(device, size, 1, 0, dirty, (image, region) -> fail("Static plate repainted"));
            indicator.update(device, size, 1, 1, dirty, (image, region) -> {
                assertEquals(dirty.w(), image.getWidth());
                assertEquals(dirty.h(), image.getHeight());
                layers.paintRegion(image, region, size, area, a -> {
                    a.fill(new Box(13, 22, 1, 1), 0xff123456);
                    a.fill(new Box(10, 20, 1, 1), 0xffffffff);
                });
                assertEquals(0, image.getRGB(0, 0));
            });
            assertEquals(raster + 16, Metrics.totalRasterPixels);
            assertEquals(bytes + 64, Metrics.totalBytes);
            var upload = uploads.get(2);
            assertEquals(dirty, upload.region());
            assertEquals(16, upload.rgba().length);
            assertEquals(0, upload.rgba()[0]);
            assertEquals(0xff563412, upload.rgba()[2]);

            indicator.update(device, size, 1, 2, new Box(16, 0, 1, 1),
                    (image, region) -> fail("Off-layer region repainted"));
            assertEquals(3, uploads.size());
            indicator.update(device, size, 1, 3, null, (image, region) -> {
                assertEquals(size, region);
                assertEquals(0xff987654, image.getRGB(0, 0));
            });
            assertEquals(size, uploads.get(3).region());
        }
    }

    @Test
    void failureResizeAndReleaseRequireFullUploads() {
        var uploads = new ArrayList<Upload>();
        var device = recordUploads(uploads);
        var size = new Box(0, 0, 16, 12);
        var bigger = new Box(0, 0, 32, 24);
        var dirty = new Box(4, 3, 2, 2);
        try (var surface = new Surface()) {
            surface.update(device, size, 1, 0, dirty, LayersRegionTest::clear);
            assertThrows(IllegalStateException.class,
                    () -> surface.update(device, size, 1, 1, dirty, (image, region) -> {
                        throw new IllegalStateException("Painter failed");
                    }));
            surface.update(device, size, 1, 1, dirty, LayersRegionTest::clear);
            surface.update(device, bigger, 1, 1, dirty, LayersRegionTest::clear);
            surface.close();
            surface.update(device, bigger, 1, 1, dirty, LayersRegionTest::clear);
            assertEquals(List.of(size, size, bigger, bigger), uploads.stream().map(Upload::region).toList());
        }
    }

    private static void clear(java.awt.image.BufferedImage image, Box region) {
        new Art(image, 1, null, null).close();
    }

    private record Upload(Box region, int[] rgba) {}

    private static GpuDevice recordUploads(List<Upload> uploads) {
        var texture = proxy(GpuTexture.class, (self, method, args) -> null);
        var view = proxy(GpuTextureView.class, (self, method, args) -> null);
        var encoder = proxy(CommandEncoder.class, (self, method, args) -> {
            assertEquals("writeToTexture", method.getName());
            var buffer = ((ByteBuffer) args[1]).order(ByteOrder.LITTLE_ENDIAN).asIntBuffer();
            var rgba = new int[buffer.remaining()];
            buffer.get(rgba);
            uploads.add(new Upload(new Box((int) args[4], (int) args[5], (int) args[6], (int) args[7]), rgba));
            return null;
        });
        return proxy(GpuDevice.class, (self, method, args) -> switch (method.getName()) {
            case "createTexture" -> texture;
            case "createTextureView" -> view;
            case "createCommandEncoder" -> encoder;
            default -> throw new AssertionError(method);
        });
    }

    private static <T> T proxy(Class<T> type, InvocationHandler calls) {
        return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[] {type}, calls));
    }
}
