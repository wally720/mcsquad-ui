package com.mcsquad.ui.client;

import static org.junit.jupiter.api.Assertions.*;

import com.mcsquad.ui.Box;
import java.io.File;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;

class AlphaFourTest {
    @Test
    void tooltipClampsAndFlipsAtRightEdge() {
        var b = StudioFit.tooltip(new Box(298, 210, 18, 18), 320, 240, 130, 36);
        assertTrue(b.right() < 298);
        assertEquals(236, b.bottom());
        assertEquals(312, StudioFit.tooltip(new Box(0, 0, 18, 18), 320, 240, 400, 80).w());
    }

    @Test
    void largeViewportDoublesDemoDimensions() {
        var small = StudioFit.demo(0, .6, 640, 360);
        var large = StudioFit.demo(0, .6, 1280, 720);
        assertEquals(2 * small.w(), large.w());
        assertEquals(2 * small.h(), large.h());
        assertEquals(112, StudioFit.demo(4, 1, 1280, 720).h());
    }

    @Test
    void compactViewportKeepsGutters() {
        assertEquals(5, StudioFit.margin(320));
        for (int i = 0; i < 19; i++)
            assertTrue(StudioFit.demo(i, 1, 320, 240).w() <= 119);
    }

    private java.awt.image.BufferedImage capture(String name) throws Exception {
        return ImageIO.read(new File("docs/phase-3/alpha-4/screenshots/" + name + ".png"));
    }

    private int difference(String a, String b, Box region) throws Exception {
        var before = capture(a);
        var after = capture(b);
        int count = 0;
        for (int y = region.y(); y < region.bottom(); y++)
            for (int x = region.x(); x < region.right(); x++)
                if (before.getRGB(x,y) != after.getRGB(x,y)) count++;
        return count;
    }

    @Test
    void lightChangesModelButKeepsBackdrop() throws Exception {
        assertTrue(difference("frontal","lateral",new Box(620,200,590,655)) > 100000);
        assertEquals(0, difference("frontal","lateral",new Box(440,190,140,600)));
    }

    @Test
    void noBrightOverlayAboveHelmet() throws Exception {
        var image = capture("frontal");
        for (int y = 148; y < 161; y++)
            for (int x = 700; x < 1100; x++) {
                int p = image.getRGB(x,y);
                assertTrue((p & 255) < 60 && (p >> 8 & 255) < 60 && (p >> 16 & 255) < 60);
            }
    }

    @Test
    void angularHighlightPreservesClippedCorner() throws Exception {
        assertEquals(0, difference("plain3","rim3",new Box(829,544,4,4)));
        assertEquals(100, difference("plain3","rim3",new Box(847,562,10,10)));
    }

    @Test
    void themedCountsDifferInsideBadge() throws Exception {
        assertTrue(difference("plain1","plain3",new Box(1170,749,30,20)) > 200);
    }

    @Test
    void tooltipAppearsNextToStack() throws Exception {
        for (int i = 1; i <= 3; i++)
            assertTrue(difference("plain"+i,"tooltip"+i,new Box(1240,740,285,57)) > 8000);
    }
}
