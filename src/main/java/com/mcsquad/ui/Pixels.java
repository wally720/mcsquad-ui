package com.mcsquad.ui;

import java.nio.IntBuffer;

public final class Pixels {
    private Pixels() {}

    /** Straight ARGB to native little-endian RGBA. Reuse the row across frames. */
    public static void pack(int[] source, int[] row, IntBuffer target) {
        target.clear();
        for (int i = 0; i < source.length; i += row.length) {
            for (int x = 0; x < row.length; x++) {
                int p = source[i + x];
                row[x] = (p & 0xff00ff00) | ((p & 255) << 16) | ((p >>> 16) & 255);
            }
            target.put(row);
        }
    }

    /** Compare with the last native upload while packing, including erased pixels. */
    public static boolean changed(int[] source, int[] row, IntBuffer target, int first, int end) {
        boolean dirty = false;
        for (int y = first; y < end; y++) {
            int offset = y * row.length;
            boolean different = false;
            for (int x = 0; x < row.length; x++) {
                int p = source[offset + x];
                row[x] = (p & 0xff00ff00) | ((p & 255) << 16) | ((p >>> 16) & 255);
                different |= target.get(offset + x) != row[x];
            }
            if (different) target.put(offset, row);
            dirty |= different;
        }
        return dirty;
    }
}
