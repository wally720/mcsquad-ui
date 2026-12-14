package com.mcsquad.ui.client;

import java.lang.management.ManagementFactory;

/** Render thread counters. Upload measures command submission, not device completion. */
final class Metrics {
    static long resident,
            totalBytes,
            totalPaints,
            totalRasterPixels,
            totalRaster,
            totalCopy,
            totalSubmit,
            totalInvalidations;
    static final boolean enabled = Boolean.getBoolean("mcsquad.ui.metrics");
    static long raster, copy, submit, bytes, paints, invalidations, live, frames, last, allocated;

    static void sample() {
        if (!enabled) return;
        long now = System.nanoTime();
        var bean = (com.sun.management.ThreadMXBean) ManagementFactory.getThreadMXBean();
        long a = bean.getCurrentThreadAllocatedBytes();
        Runtime r = Runtime.getRuntime();
        if (last != 0)
            System.out.println(
                    "UI_SAMPLE "
                            + frames
                            + ","
                            + (now - last)
                            + ","
                            + raster
                            + ","
                            + copy
                            + ","
                            + submit
                            + ","
                            + bytes
                            + ","
                            + paints
                            + ","
                            + invalidations
                            + ","
                            + (a - allocated)
                            + ","
                            + (r.totalMemory() - r.freeMemory())
                            + ","
                            + live);
        frames++;
        last = now;
        allocated = a;
        raster = copy = submit = bytes = paints = invalidations = 0;
    }
}
