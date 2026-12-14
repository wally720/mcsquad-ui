package com.mcsquad.ui.client;

import static org.junit.jupiter.api.Assertions.*;

import com.mcsquad.ui.Box;
import com.mojang.blaze3d.platform.Lighting;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.gui.pip.GuiEntityRenderState;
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
        var model = new GuiEntityRenderState(new EntityRenderState(), transform.translation(),
                transform.rotation(), transform.cameraAngle(), 3, 4, 63, 84, view.zoom(), null);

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
}
