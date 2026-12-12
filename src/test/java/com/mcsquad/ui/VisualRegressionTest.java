package com.mcsquad.ui;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import java.awt.image.BufferedImage;
import java.io.File;
import java.util.*;

import javax.imageio.ImageIO;

class VisualRegressionTest {
    @Test
    void evidenceHasDistinctButtonSurfaces() throws Exception {
        Set<Integer> surfaces = new HashSet<>();
        for (String name : List.of("moderna", "hover", "pulsado")) {
            var capture = ImageIO.read(new File("docs/phase-2/screenshots/" + name + ".png"));
            assertEquals(1920, capture.getWidth());
            // Sample inside the button, away from text, particles and focus outline.
            assertTrue(surfaces.add(capture.getRGB(1200, 703)), name);
        }
    }

    @Test
    void effectsSurviveTypographyOverride() {
        var effects = new Theme.Effects(3, .1f, 1, 2, .4f);
        var theme = new Theme(1, 2, 3, 4, 5, 6, "base", 1, 4, Map.of(), Map.of(), effects);
        assertEquals(effects, theme.typography("title", 2, 7).effects());
    }

    @Test
    void nineSliceKeepsCornersAndFiltersDiffer() {
        var source = new BufferedImage(3, 3, BufferedImage.TYPE_INT_ARGB);
        source.setRGB(0, 0, 0xffff0000);
        source.setRGB(2, 2, 0xff0000ff);
        var target = new BufferedImage(24, 24, BufferedImage.TYPE_INT_ARGB);
        try (Art a = new Art(target, 1, null, null)) {
            var b = new Box(0, 0, 24, 24);
            a.nine(b, source, 1, 2, false);
            assertEquals(0xffff0000, target.getRGB(1, 1));
            assertEquals(0xff0000ff, target.getRGB(23, 23));
            a.image(b, source, false);
            int nearest = target.getRGB(7, 7);
            a.fill(b, 0xff000000);
            a.image(b, source, true);
            assertNotEquals(nearest, target.getRGB(7, 7));
        }
    }

    @Test
    void shadowsRespectMask() {
        var path = Art.circle(32, 32, 15);
        var outer = Art.shadow(64, 64, path, 0xff000000, 0, 3, 6, false);
        var inner = Art.shadow(64, 64, path, 0xff000000, 0, 3, 6, true);
        assertNotEquals(0, outer.getRGB(32, 48));
        assertEquals(0, inner.getRGB(32, 48));
        assertNotEquals(0, inner.getRGB(32, 18));
        assertEquals(0, inner.getRGB(32, 32));
    }
}
