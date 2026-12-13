package com.mcsquad.ui;

import java.awt.Font;
import java.awt.font.*;
import java.text.AttributedString;
import java.util.ArrayList;
import java.util.List;

/** Width-bounded rows, including words longer than the column. */
public final class TextRows {
    private TextRows() {}

    public static List<String> wrap(Font font, FontRenderContext context, String text, int width) {
        if (width < 1) throw new IllegalArgumentException("width");
        var result = new ArrayList<String>();
        for (var paragraph : text.split("\\R", -1)) {
            if (paragraph.isEmpty()) {
                result.add("");
                continue;
            }
            var source = new AttributedString(paragraph);
            source.addAttribute(TextAttribute.FONT, font);
            var measurer = new LineBreakMeasurer(source.getIterator(), context);
            while (measurer.getPosition() < paragraph.length()) {
                int start = measurer.getPosition();
                int first = paragraph.offsetByCodePoints(start, 1);
                int end = font.getStringBounds(paragraph, start, first, context).getWidth() > width
                        ? first : Math.max(measurer.nextOffset(width), first);
                if (end < paragraph.length() && Character.isLowSurrogate(paragraph.charAt(end))) end++;
                result.add(paragraph.substring(start, end));
                measurer.setPosition(end);
            }
        }
        return List.copyOf(result);
    }
}
