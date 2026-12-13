package com.mcsquad.ui.client;

import com.mcsquad.ui.Box;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;

import org.joml.*;

/** Native GUI render pass. Rotation in radians, pixels per model unit. */
public record Viewport(Box area, float zoom, float yaw, float pitch, int background) {
    /** Change contrast behind a model without changing its lighting or exposure. */
    public static void backdrop(com.mcsquad.ui.Art a, Box b, int center, int edge) {
        if (b.w() == 0 || b.h() == 0) return;
        int x = b.x() + b.w()/2, y = b.y() + b.h()/2;
        float r = java.lang.Math.min(b.w(), b.h()) * .65f;
        a.pushClip(b);
        try {
            a.paint(com.mcsquad.ui.Art.circle(x, y, r), com.mcsquad.ui.Art.radial(x, y, r, center, edge));
        } finally {
            a.popClip();
        }
    }

    public void item(GuiGraphicsExtractor g, ItemStack stack) {
        var level = Minecraft.getInstance().level;
        if (level != null) entity(g, preview(new ItemEntity(level, 0, 0, 0, stack.copy())));
    }

    /** Assign an id only to a new, detached preview. Never pass a world entity here. */
    public static <E extends Entity> E preview(E detached) {
        if (detached.isAddedToLevel()) throw new IllegalArgumentException("Attached entity");
        detached.setId(-1);
        return detached;
    }

    public void entity(GuiGraphicsExtractor g, Entity subject) {
        render(g, subject, null, -1);
    }

    /** Post-composition exposure for renderers that ignore packed light. Applies to this box. */
    public void exposure(GuiGraphicsExtractor g, float factor) {
        if (!(factor >= 0 && factor <= 1)) throw new IllegalArgumentException("exposure");
        if (factor == 1) return;
        g.nextStratum();
        g.fill(area.x(), area.y(), area.right(), area.bottom(), java.lang.Math.round(255 * (1 - factor)) << 24);
    }

    public void render(
            GuiGraphicsExtractor g,
            Entity subject,
            net.minecraft.world.entity.player.PlayerSkin skin,
            int packedLight) {
        render(g, subject, skin, packedLight, false);
    }

    public void render(GuiGraphicsExtractor g, Entity subject,
            net.minecraft.world.entity.player.PlayerSkin skin, int packedLight, boolean sideLight) {
        if (area.w() == 0 || area.h() == 0) return;
        var state =
                Minecraft.getInstance()
                        .getEntityRenderDispatcher()
                        .getRenderer(subject)
                        .createRenderState(subject, 1);
        if (state
                instanceof net.minecraft.client.renderer.entity.state.ItemEntityRenderState item) {
            item.bobOffset = 0;
            item.shouldBob = false;
        }
        if (skin != null
                && state
                        instanceof
                        net.minecraft.client.renderer.entity.state.AvatarRenderState avatar)
            avatar.skin = skin;
        state.nameTag = null;
        state.nameTagAttachment = null;
        state.shadowPieces.clear();
        state.outlineColor = 0;
        if (state instanceof LivingEntityRenderState living) {
            living.bodyRot = 180;
            living.yRot = 0;
        }
        if (background != 0) g.fill(area.x(), area.y(), area.right(), area.bottom(), background);
        var tilt = new Quaternionf().rotateX(pitch);
        state.lightCoords = packedLight < 0 ? 0xf000f0 : packedLight;
        var model = new net.minecraft.client.renderer.state.gui.pip.GuiEntityRenderState(
                state,
                new Vector3f(0, state.boundingBoxHeight / 2, 0),
                new Quaternionf().rotateZ((float) java.lang.Math.PI).mul(tilt).rotateY(yaw),
                tilt,
                area.x(),
                area.y(),
                area.right(),
                area.bottom(), zoom, g.peekScissorStack());
        g.submitPictureInPictureRenderState(new ModelPass.State(model, sideLight));
    }
}
