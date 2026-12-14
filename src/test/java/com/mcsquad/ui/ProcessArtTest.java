package com.mcsquad.ui;

import static java.util.OptionalDouble.empty;
import static java.util.OptionalDouble.of;
import static org.junit.jupiter.api.Assertions.*;

import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class ProcessArtTest {
    @Test
    void dialClampsAndRespectsDirectionAndConsumerClock() {
        var dial = new Dial(10, 30, 180, -180, 10, List.of(new Dial.Zone(26, 30, 0xffff4444)));
        assertEquals(180, dial.angle(0));
        assertEquals(90, dial.angle(20));
        assertEquals(0, dial.angle(35));
        assertEquals(15, dial.interpolate(10, 30, new Motion(4, 4, Motion.LINEAR), 5));
        assertThrows(IllegalArgumentException.class, () -> dial.fraction(Double.NaN));
        assertThrows(IllegalArgumentException.class, () -> new Dial(2, 2, 0, 90, 5, List.of()));
    }

    @Test
    void dialPaintsNeedleAndWarningZone() {
        var image = new BufferedImage(100, 100, BufferedImage.TYPE_INT_ARGB);
        var dial = new Dial(0, 10, 180, -180, 8, List.of(new Dial.Zone(7, 10, 0xffff0044)));
        try (var art = art(image)) {
            dial.paint(art, new Box(0, 0, 100, 100), 5,
                    new Dial.Style(0xff777777, 0xff44ff00, 0xffffffff, 0xff0044ff, true));
        }
        assertEquals(0xff0044ff, image.getRGB(50, 30));
        assertEquals(0xff0044ff, image.getRGB(50, 50));
        assertEquals(0, image.getRGB(0, 0));
        assertTrue(java.util.Arrays.stream(image.getRGB(0, 0, 100, 100, null, 0, 100))
                .anyMatch(pixel -> pixel == 0xffff0044));
    }

    @Test
    void processKeepsExplicitStatesAndDistributesCompactCells() {
        var process = new Stages(List.of(new Stages.Stage("First", "", Stages.State.WAITING, empty()),
                new Stages.Stage("Second", "", Stages.State.PENDING, of(0))),
                Stages.State.ERROR, of(.5));
        var cells = new ArrayList<Box>();
        var statuses = new ArrayList<Stages.State>();
        var image = new BufferedImage(30, 30, BufferedImage.TYPE_INT_ARGB);
        try (var art = art(image)) {
            process.paint(art, new Box(2, 5, 11, 12), Stages.Axis.VERTICAL, Theme.night(),
                    (canvas, cell, stage, index, theme) -> {
                        cells.add(cell);
                        statuses.add(stage.state());
                        canvas.fill(new Box(0, 0, 30, 30), 0xff223344);
                    });
        }
        assertEquals(List.of(new Box(2, 5, 11, 4), new Box(2, 9, 11, 5)), cells);
        assertEquals(List.of(Stages.State.WAITING, Stages.State.PENDING), statuses);
        assertEquals(0, image.getRGB(1, 5));
        assertEquals(0xff223344, image.getRGB(2, 13));
        assertEquals(0xffff6666, image.getRGB(2, 14));
        assertThrows(IllegalArgumentException.class,
                () -> new Stages(List.of(), Stages.State.COMPLETE, of(Double.NaN)));
    }

    private static Art art(BufferedImage image) {
        return new Art(image, 1, ignored -> null, ignored -> null);
    }
}
