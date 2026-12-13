package com.mcsquad.ui.client;

import com.mcsquad.ui.Box;
import com.mcsquad.ui.Motion;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import org.joml.Matrix3x2f;

/** One sorted element for all sprites. All vertices share pose, scissor and atlas. */
record Particles(TextureSetup textureSetup, Matrix3x2f pose, ScreenRectangle scissorArea,
                 Box box, double seconds) implements GuiElementRenderState {
    public GuiPipeline pipeline() { return GuiPipeline.TEXTURED; }

    public ScreenRectangle bounds() {
        return new ScreenRectangle(box.x(), box.y(), box.w(), box.h()).transformMaxBounds(pose);
    }

    public void buildVertices(VertexConsumer out) {
        Motion.particles(65, seconds, (x, y, opacity, i) -> {
            float left = (float) (box.x() + x * box.w() - 2);
            float top = (float) (box.y() + y * box.h() - 2);
            float u = i % 4 == 0 ? 0 : .5f;
            float v = Math.round(opacity * 31) / 32f;
            out.addVertexWith2DPose(pose, left, top).setUv(u, v).setColor(-1);
            out.addVertexWith2DPose(pose, left, top + 4).setUv(u, v + 1/32f).setColor(-1);
            out.addVertexWith2DPose(pose, left + 4, top + 4).setUv(u + .5f, v + 1/32f).setColor(-1);
            out.addVertexWith2DPose(pose, left + 4, top).setUv(u + .5f, v).setColor(-1);
        });
    }
}
