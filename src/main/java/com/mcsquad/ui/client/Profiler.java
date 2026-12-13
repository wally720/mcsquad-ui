package com.mcsquad.ui.client;

import net.minecraft.client.Minecraft;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;

/** One sample per rendered scenario, bounded capture even during long sessions. */
public final class Profiler {
    public static boolean studioEnabled() {
        return Boolean.getBoolean("mcsquad.ui.studio");
    }

    public record Sample(
            String scenario,
            int fps,
            long frame,
            long raster,
            long copy,
            long submit,
            long bytes,
            long invalidations,
            long surfaces,
            long heap,
            long nativePixels,
            long estimatedGpu,
            int nodes) {
        String csv() {
            return scenario
                    + ","
                    + fps
                    + ","
                    + frame
                    + ","
                    + raster
                    + ","
                    + copy
                    + ","
                    + submit
                    + ","
                    + bytes
                    + ","
                    + invalidations
                    + ","
                    + surfaces
                    + ","
                    + heap
                    + ","
                    + nativePixels
                    + ","
                    + estimatedGpu
                    + ","
                    + nodes;
        }
    }

    private final ArrayDeque<Sample> rows = new ArrayDeque<>();
    private long time, raster, copy, submit, bytes, invalid;
    private String last = "";

    public void sample(String name, int nodes) {
        long now = System.nanoTime();
        Runtime r = Runtime.getRuntime();
        if (last.equals(name)) {
            if (rows.size() >= 10000) rows.removeFirst();
            rows.add(
                    new Sample(
                            name,
                            Minecraft.getInstance().getFps(),
                            now - time,
                            Metrics.totalRaster - raster,
                            Metrics.totalCopy - copy,
                            Metrics.totalSubmit - submit,
                            Metrics.totalBytes - bytes,
                            Metrics.totalInvalidations - invalid,
                            Metrics.live,
                            r.totalMemory() - r.freeMemory(),
                            Metrics.resident,
                            Metrics.resident,
                            nodes));
        }
        last = name;
        time = now;
        raster = Metrics.totalRaster;
        copy = Metrics.totalCopy;
        submit = Metrics.totalSubmit;
        bytes = Metrics.totalBytes;
        invalid = Metrics.totalInvalidations;
    }

    public List<Sample> samples() {
        return List.copyOf(rows);
    }

    public Sample latest() {
        return rows.peekLast();
    }

    public void export(Path path) throws IOException {
        try (var out = Files.newBufferedWriter(path)) {
            out.write(
                    "scenario,fps,interval_ns,raster_ns,copy_ns,submit_ns,bytes,invalidations,surfaces,jvm_heap,native_pixel_bytes,estimated_gpu_bytes,components\n");
            for (var s : rows) out.write(s.csv() + "\n");
        }
    }
}
