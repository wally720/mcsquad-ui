package com.mcsquad.ui.client;

import static org.junit.jupiter.api.Assertions.*;

import com.mcsquad.ui.Box;
import com.mojang.blaze3d.platform.Lighting;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.state.gui.pip.GuiEntityRenderState;
import net.minecraft.world.entity.Pose;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;

class ViewportTest {
    @Test void defaultTransformCentersTheModelAndFacesTheGuiCamera() {
        var view = new Viewport(new Box(0, 0, 100, 80), 10, 0, 0, 0);
        var transform = view.transform(4);
        assertEquals(new Vector3f(0, 2, 0), transform.translation());
        var up = transform.rotation().transform(new Vector3f(0, 1, 0));
        assertEquals(-1f, up.y, 0.00001f);
        assertEquals(1f, transform.cameraAngle().w(), 0.00001f);
    }

    @Test void modelPassKeepsLegacyLightingAndForwardsGeometry() {
        var view = new Viewport(new Box(3, 4, 60, 80), 10, 0, 0, 0);
        var transform = view.transform(4);
        var entity = new EntityRenderState();
        var model = view.entityRenderState(entity, transform, null);
        assertEquals(new GuiEntityRenderState(entity, transform.translation(),
                transform.rotation(), transform.cameraAngle(), 3, 4, 63, 84, view.zoom(), null), model);

        assertEquals(new ModelPass.State(model, false), ModelPass.state(model, Lighting.Entry.ENTITY_IN_UI));
        var state = ModelPass.state(model, Lighting.Entry.ITEMS_3D);
        assertTrue(state instanceof ModelPass.State(var original, boolean sideLight)
                && sideLight && original == model);
        var lit = ModelPass.state(model, Lighting.Entry.PLAYER_SKIN);
        assertFalse(lit instanceof ModelPass.State);
        assertSame(model.bounds(), lit.bounds());
        assertSame(model.bounds(), state.bounds());
        assertEquals(view.zoom(), state.scale());
    }

    @Test void buildsExactNativeStateWithClippingAndCopiedTransform() {
        var view = new Viewport(new Box(3, 4, 60, 80), 12.5f, 0, 0, 0);
        var entity = new LivingEntityRenderState();
        entity.lightCoords = 0x700090;
        entity.pose = Pose.CROUCHING;
        var translation = new Vector3f(1, 2, 3);
        var rotation = new Quaternionf().rotateY(.7f);
        var camera = new Quaternionf().rotateX(.3f);
        var clip = new ScreenRectangle(1, 2, 30, 40);
        Viewport.Picture picture = (viewport, scissor) -> viewport.entityRenderState(entity,
                new Viewport.Transform(translation, rotation, camera), scissor);
        var state = assertInstanceOf(GuiEntityRenderState.class, picture.create(view, clip));
        assertEquals(new GuiEntityRenderState(entity, new Vector3f(translation), new Quaternionf(rotation),
                new Quaternionf(camera), 3, 4, 63, 84, 12.5f, clip), state);
        translation.zero();
        rotation.identity();
        camera.identity();
        assertEquals(new Vector3f(1, 2, 3), state.translation());
        assertEquals(new Quaternionf().rotateY(.7f), state.rotation());
        assertEquals(new Quaternionf().rotateX(.3f), state.overrideCameraAngle());
        assertSame(clip, state.scissorArea());
        assertSame(entity, state.renderState());
        assertEquals(0x700090, state.renderState().lightCoords);
        assertSame(Pose.CROUCHING, ((LivingEntityRenderState) state.renderState()).pose);
        var withoutOverrides = view.entityRenderState(entity, new Viewport.Transform(translation, rotation, null), null);
        assertNull(withoutOverrides.overrideCameraAngle());
        assertNull(withoutOverrides.scissorArea());
    }
}
