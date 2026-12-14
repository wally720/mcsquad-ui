package com.mcsquad.ui.client;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import net.minecraft.client.renderer.state.gui.pip.*;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterPictureInPictureRenderersEvent;
import org.joml.Quaternionf;

/** The lighting uniform applies only to the offscreen model pass. */
@EventBusSubscriber(modid = "mcsquad_ui", value = Dist.CLIENT)
public final class ModelPass extends PictureInPictureRenderer<ModelPass.State> {
    public record State(GuiEntityRenderState model, boolean sideLight)
            implements PictureInPictureRenderState {
        public int x0() { return model.x0(); }
        public int y0() { return model.y0(); }
        public int x1() { return model.x1(); }
        public int y1() { return model.y1(); }
        public float scale() { return model.scale(); }
        public ScreenRectangle bounds() { return model.bounds(); }
        public ScreenRectangle scissorArea() { return model.scissorArea(); }
    }

    @SubscribeEvent
    public static void register(RegisterPictureInPictureRenderersEvent event) {
        event.register(State.class, ModelPass::new);
        event.register(LitState.class, LitRenderer::new);
    }

    static PictureInPictureRenderState state(GuiEntityRenderState model, Lighting.Entry lighting) {
        return switch (lighting) {
            case ENTITY_IN_UI -> new State(model, false);
            case ITEMS_3D -> new State(model, true);
            default -> new LitState(model, lighting);
        };
    }

    public Class<State> getRenderStateClass() { return State.class; }
    protected String getTextureLabel() { return "mcsquad_ui/model"; }
    protected float getTranslateY(int height, int guiScale) { return height / 2f; }

    @Override
    public void prepare(State state, GuiRenderState gui, FeatureRenderDispatcher dispatcher, int scale) {
        withLighting(state.sideLight() ? Lighting.Entry.ITEMS_3D : Lighting.Entry.ENTITY_IN_UI,
                () -> super.prepare(state, gui, dispatcher, scale));
    }

    private static void withLighting(Lighting.Entry lighting, Runnable draw) {
        var previousLights = RenderSystem.getShaderLights();
        Minecraft.getInstance().gameRenderer.lighting().setupFor(lighting);
        try {
            draw.run();
        } finally {
            RenderSystem.setShaderLights(previousLights);
        }
    }

    @Override
    protected void renderToTexture(State state, PoseStack pose, SubmitNodeCollector collector) {
        submit(state.model(), pose, collector);
    }

    private static void submit(GuiEntityRenderState model, PoseStack pose, SubmitNodeCollector collector) {
        var offset = model.translation();
        pose.translate(offset.x(), offset.y(), offset.z());
        pose.rotate(model.rotation());
        var camera = new CameraRenderState();
        if (model.overrideCameraAngle() != null)
            camera.orientation = model.overrideCameraAngle().conjugate(new Quaternionf())
                    .rotateY((float) Math.PI);
        Minecraft.getInstance().getEntityRenderDispatcher()
                .submit(model.renderState(), camera, 0, 0, 0, pose, collector);
    }

    private record LitState(GuiEntityRenderState model, Lighting.Entry lighting)
            implements PictureInPictureRenderState {
        public int x0() { return model.x0(); }
        public int y0() { return model.y0(); }
        public int x1() { return model.x1(); }
        public int y1() { return model.y1(); }
        public float scale() { return model.scale(); }
        public ScreenRectangle bounds() { return model.bounds(); }
        public ScreenRectangle scissorArea() { return model.scissorArea(); }
    }

    private static final class LitRenderer extends PictureInPictureRenderer<LitState> {
        public Class<LitState> getRenderStateClass() { return LitState.class; }
        protected String getTextureLabel() { return "mcsquad_ui/model_lit"; }
        protected float getTranslateY(int height, int guiScale) { return height / 2f; }

        @Override
        public void prepare(LitState state, GuiRenderState gui, FeatureRenderDispatcher dispatcher, int scale) {
            withLighting(state.lighting(), () -> super.prepare(state, gui, dispatcher, scale));
        }

        @Override
        protected void renderToTexture(LitState state, PoseStack pose, SubmitNodeCollector collector) {
            submit(state.model(), pose, collector);
        }
    }
}
