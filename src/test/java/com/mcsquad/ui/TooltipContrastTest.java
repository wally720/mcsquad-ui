package com.mcsquad.ui;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class TooltipContrastTest {
    @Test
    void keepsReadableRgbAndForcesOpaqueText() {
        assertEquals(0xff224488, Theme.tooltipColor(0x224488, 0xff000000, -1, -1));
        assertEquals(0xff55ffff, Theme.tooltipColor(0xff55ffff, -1, 0, 0));
    }

    @Test
    void adaptsSameMinecraftColorToLightAndDarkThemes() {
        int rgb = 0x55ff55;
        int adjusted = Theme.tooltipColor(rgb, 0x372854, 0xf6f1ff, 0xe3d7f8);
        assertNotEquals(rgb | 0xff000000, adjusted);
        assertNotEquals(0xff372854, adjusted);
        assertEquals(0xff55ff55, Theme.tooltipColor(rgb, -1, 0, 0));
    }

    @Test
    void validatesWholeStudioGradientAgainstChatPalette() {
        int[] paper = {0xfff6f1ff, 0xff132b2e, 0xff09152a};
        int[] ink = {0xff372854, 0xffffe2a4, 0xffcbfaff};
        int[] accent = {0xff814fd4, 0xffe8ac51, 0xff35eaff};
        for (int i = 0; i < paper.length; i++) {
            int shade = Motion.color(paper[i], accent[i], .16);
            for (int rgb : new int[] {0, 0xaa, 0xaa00, 0xaaaa, 0xaa0000, 0xaa00aa, 0xffaa00,
                    0xaaaaaa, 0x555555, 0x5555ff, 0x55ff55, 0x55ffff, 0xff5555, 0xff55ff,
                    0xffff55, 0xffffff, accent[i]}) {
                double text = value(Theme.tooltipColor(rgb, ink[i], paper[i], shade));
                for (int n = 0; n <= 100; n++) {
                    double bg = value(Motion.color(paper[i], shade, n / 100.0));
                    assertTrue(Math.max(bg, text) / Math.min(bg, text) >= 4.5);
                }
            }
        }
    }

    private double value(int rgb) {
        float[] v = new java.awt.Color(rgb).getRGBColorComponents(null);
        for (int n = 0; n < 3; n++)
            v[n] = (float) (v[n] <= .04045 ? v[n] / 12.92 : Math.pow((v[n]+.055)/1.055, 2.4));
        return .05 + .2126*v[0] + .7152*v[1] + .0722*v[2];
    }
}
