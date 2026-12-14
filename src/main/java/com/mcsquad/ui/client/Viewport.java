package com.mcsquad.ui.client;

import com.mcsquad.ui.Box;
import com.mojang.blaze3d.platform.Lighting;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.ItemEntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.state.gui.pip.GuiEntityRenderState;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraft.world.item.ItemStack;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

/** Native GUI render pass. Rotation in radians, pixels per model unit. */
public record Viewport(Box area, float zoom, float yaw, float pitch, int background) {
    /** Native model-space translation and rotation, with an optional billboard camera override. */
    public record Transform(Vector3fc translation, Quaternionfc rotation,
                            @Nullable Quaternionfc cameraAngle) {}

    @FunctionalInterface
    public interface Picture {
        /** Build a state of the exact class registered by your renderer, using the supplied clip. */
        PictureInPictureRenderState create(Viewport view, @Nullable ScreenRectangle scissor);
    }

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
            @Nullable PlayerSkin skin,
            int packedLight) {
        render(g, subject, skin, packedLight, false);
    }

    public void render(GuiGraphicsExtractor g, Entity subject,
            @Nullable PlayerSkin skin, int packedLight, boolean sideLight) {
        render(g, subject, skin, packedLight, sideLight ? Lighting.Entry.ITEMS_3D : Lighting.Entry.ENTITY_IN_UI,
                null, state -> {});
    }

    /**
     * Edits the extracted state after preview defaults. Pass a null transform for standard framing.
     * The callback may change native pose fields on the extracted state without editing the entity.
     */
    public void render(GuiGraphicsExtractor g, Entity subject, @Nullable PlayerSkin skin,
            int packedLight, Lighting.Entry lighting, @Nullable Transform transform,
            Consumer<? super EntityRenderState> pose) {
        if (area.w() == 0 || area.h() == 0) return;
        var state =
                Minecraft.getInstance()
                        .getEntityRenderDispatcher()
                        .getRenderer(subject)
                        .createRenderState(subject, 1);
        if (state instanceof ItemEntityRenderState item) {
            item.bobOffset = 0;
            item.shouldBob = false;
        }
        if (skin != null && state instanceof AvatarRenderState avatar)
            avatar.skin = skin;
        state.nameTag = null;
        state.nameTagAttachment = null;
        state.shadowPieces.clear();
        state.outlineColor = 0;
        if (state instanceof LivingEntityRenderState living) {
            living.bodyRot = 180;
            living.yRot = 0;
        }
        state.lightCoords = packedLight < 0 ? 0xf000f0 : packedLight;
        pose.accept(state);
        renderState(g, state, transform == null ? transform(state.boundingBoxHeight) : transform, lighting);
    }

    /** Returns the standard framing for the supplied model height. */
    public Transform transform(float modelHeight) {
        var tilt = new Quaternionf().rotateX(pitch);
        return new Transform(new Vector3f(0, modelHeight / 2, 0),
                new Quaternionf().rotateZ((float) java.lang.Math.PI).mul(tilt).rotateY(yaw),
                tilt);
    }

    /**
     * Submits a prepared entity state through the native dispatcher. Keep the state unchanged until
     * the frame renders. Packed light and pose are taken from the state; the transform is copied.
     */
    public void renderState(GuiGraphicsExtractor g, EntityRenderState state, Transform transform,
            Lighting.Entry lighting) {
        if (area.w() == 0 || area.h() == 0) return;
        var model = entityRenderState(state, transform, g.peekScissorStack());
        background(g);
        g.submitPictureInPictureRenderState(ModelPass.state(model, lighting));
    }

    /** Builds the vanilla PiP state without changing the entity state or submitting a pass. */
    public GuiEntityRenderState entityRenderState(EntityRenderState state, Transform transform,
            @Nullable ScreenRectangle scissor) {
        var cameraAngle = transform.cameraAngle();
        return new GuiEntityRenderState(state, new Vector3f(transform.translation()),
                new Quaternionf(transform.rotation()), cameraAngle == null ? null : new Quaternionf(cameraAngle),
                area.x(), area.y(), area.right(), area.bottom(), zoom, scissor);
    }

    /** Composes a custom PiP without replacing its state, renderer, or lighting. */
    public void compose(GuiGraphicsExtractor g, Picture picture) {
        if (area.w() == 0 || area.h() == 0) return;
        var state = picture.create(this, g.peekScissorStack());
        background(g);
        g.submitPictureInPictureRenderState(state);
    }

    private void background(GuiGraphicsExtractor g) {
        if (background != 0) g.fill(area.x(), area.y(), area.right(), area.bottom(), background);
    }
}
