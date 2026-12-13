package com.mcsquad.ui.client;

import static org.junit.jupiter.api.Assertions.*;

import com.mcsquad.ui.*;

import org.junit.jupiter.api.Test;

import java.awt.image.BufferedImage;
import java.io.File;
import java.util.List;

import javax.imageio.ImageIO;

class HybridTest {
    @Test
    void inventoryAtHighDensityFits() {
        long plate = Layers.estimate(new Box(0, 0, 190, 192), 4);
        assertTrue(Layers.fits(plate, 16L << 20, plate));
    }

    @Test
    void hudTracksViewport() {
        try (Scene scene = new Scene(Node.panel())) {
            for (int w : new int[] {320, 640, 960}) {
                Box screen = new Box(7, 8, w, 240);
                scene.layout(screen);
                assertEquals(screen, scene.bounds());
            }
        }
    }

    @Test
    void cadence() {
        assertEquals(Layers.interval(0, 20), Layers.interval(49_999_999, 20));
        assertEquals(1, Layers.interval(50_000_000, 20));
        assertThrows(IllegalArgumentException.class, () -> Layers.interval(0, 0));
    }

    @Test
    void budgetNeverWraps() {
        assertFalse(Layers.fits(Long.MAX_VALUE, Long.MAX_VALUE, 1));
        assertFalse(Layers.fits(1, 10, -1));
        assertTrue(Layers.fits(2, 10, 8));
    }

    @Test
    void previewAssets() throws Exception {
        for (String path : List.of("entity/aurora", "entity/equipment/humanoid/aurora",
                "entity/equipment/humanoid_leggings/aurora", "item/prism")) {
            var file = new File("src/main/resources/assets/mcsquad_ui/textures/" + path + ".png");
            assertTrue(ImageIO.read(file).getWidth() >= 16);
        }
    }

    @Test
    void sliderHasThumb() {
        var target = new BufferedImage(100, 20, BufferedImage.TYPE_INT_ARGB);
        try (Scene scene = new Scene(Node.slider(.5, v -> {}));
                Art a = new Art(target, 1, null, null)) {
            scene.layout(new Box(0, 0, 100, 20));
            scene.draw(a, Theme.night(), -1, -1);
            assertNotEquals(0, target.getRGB(50, 6));
            assertEquals(0, target.getRGB(10, 6));
        }
    }
}
