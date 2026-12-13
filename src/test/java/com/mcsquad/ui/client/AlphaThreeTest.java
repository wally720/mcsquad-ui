package com.mcsquad.ui.client;

import static org.junit.jupiter.api.Assertions.*;

import com.mcsquad.ui.*;
import java.nio.IntBuffer;
import org.junit.jupiter.api.Test;

class AlphaThreeTest {
    @Test
    void fallbackAndRecovery() {
        Box view = new Box(3, 4, 640, 360);
        long remaining = 4L << 20;
        for (int i = 0; i < 3; i++) {
            Box raster = Layers.raster(view, 3, remaining);
            assertTrue(raster.w() > 0 && raster.h() > 0);
            remaining -= Layers.estimate(raster, 1);
            assertTrue(remaining >= 0);
        }
        assertEquals(new Box(0, 0, 1920, 1080), Layers.raster(view, 3, 256L << 20));
    }

    @Test
    void erasedAndUnchangedStrips() {
        var buffer = IntBuffer.allocate(12);
        int[] row = new int[3], data = new int[12];
        data[11] = 0xff123456;
        assertFalse(Pixels.changed(data, row, buffer, 0, 2));
        assertTrue(Pixels.changed(data, row, buffer, 2, 4));
        assertEquals(0xff563412, buffer.get(11));
        assertFalse(Pixels.changed(data, row, buffer, 2, 4));
        data[11] = 0;
        assertTrue(Pixels.changed(data, row, buffer, 2, 4));
        assertEquals(0, buffer.get(11));
    }
}
