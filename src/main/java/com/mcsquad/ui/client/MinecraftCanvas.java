package com.mcsquad.ui.client;

import com.mcsquad.ui.*;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.resources.Identifier;

import java.util.function.Function;

public record MinecraftCanvas(
        GuiGraphicsExtractor graphics, Font font, Function<Node, EditBox> editors)
        implements Canvas {
    public void fill(Box b, int color) {
        if (b.w() > 0 && b.h() > 0) graphics.fill(b.x(), b.y(), b.right(), b.bottom(), color);
    }

    public void gradient(Box b, int top, int bottom) {
        graphics.fillGradient(b.x(), b.y(), b.right(), b.bottom(), top, bottom);
    }

    public void image(Box b, String id) {
        graphics.blit(Identifier.parse(id), b.x(), b.y(), b.right(), b.bottom(), 0, 1, 0, 1);
    }

    public void transformed(Box b, Pose p, Runnable paint) {
        var m = graphics.pose();
        m.pushMatrix();
        try {
            m.translate((float) (p.cx(b) + p.dx()), (float) (p.cy(b) + p.dy()));
            m.rotate((float) p.angle());
            m.scale((float) p.scale(), (float) p.scale());
            m.translate((float) -p.cx(b), (float) -p.cy(b));
            paint.run();
        } finally {
            m.popMatrix();
        }
    }

    public void pushClip(Box b) {
        graphics.enableScissor(b.x(), b.y(), b.right(), b.bottom());
    }

    public void popClip() {
        graphics.disableScissor();
    }

    public void text(Box b, String value, String name, int color, float scale) {
        var face = new FontDescription.Resource(Identifier.parse(name));
        var line = Component.literal(value).withStyle(style -> style.withFont(face));
        var pose = graphics.pose();
        pose.pushMatrix();
        try {
            pose.translate(
                    b.x() + (b.w() - font.width(line) * scale) / 2,
                    b.y() + (b.h() - 8 * scale) / 2);
            pose.scale(scale);
            graphics.text(font, line, 0, 0, color, false);
        } finally {
            pose.popMatrix();
        }
    }

    public void editor(Node node, Theme theme) {
        EditBox edit = editors.apply(node);
        Box b = node.bounds();
        edit.setPosition(b.x() + 6, b.y() + (b.h() - 8) / 2);
        edit.setSize(Math.max(1, b.w() - 12), 10);
        edit.setTextColor(theme.ink());
        if (!edit.getValue().equals(node.value())) edit.setValue(node.value());
        if (edit.isFocused() != node.focused()) edit.setFocused(node.focused());
        edit.extractRenderState(graphics);
    }
}
