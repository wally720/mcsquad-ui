package demo;

import com.mcsquad.ui.*;
import com.mcsquad.ui.client.*;
import java.util.List;
import java.util.OptionalDouble;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** One native Screen, two library-painted tabs, and an independent native renderer. */
final class HybridRecipe extends Screen {
    private static final Dial DIAL = new Dial(0, 16, 180, -180, 8,
            List.of(new Dial.Zone(11, 16, 0xffe88255)));
    private static final Component CARD = Component.translatable("gui.done")
            .withStyle(ChatFormatting.BOLD)
            .append(Component.literal(" · Café / Δ").withStyle(ChatFormatting.GOLD))
            .append(Component.literal("\nPressure & extraction").withStyle(ChatFormatting.ITALIC));

    private final Theme theme = Example.Keys.dawn;
    private final Layers layers = new Layers();
    private final NativeControls controls = new NativeControls(theme);
    private boolean archive;
    private Node coffee, codex;
    private int sample = 7;
    private Box panel, meter, preview, workflow;
    private EditBox search;
    private Button dismiss;
    private boolean dismissRequested, dismissed;
    private RichText.Layout card;

    HybridRecipe() { super(Component.literal("Hybrid recipe")); }

    @Override
    protected void init() {
        super.init();
        controls.close();
        int w = Math.min(230, width), x = (width - w) / 2;
        panel = new Box(x, 37, w, Math.max(0, height - 65));
        card = RichText.wrap(font, CARD, Math.max(1, w - 14), 11);
        int side = Math.max(0, Math.min(w / 3, panel.h() - 43));
        meter = new Box(x + 9, panel.y() + 8 + card.height(), side, side);
        preview = new Box(panel.right() - side - 11, meter.y(), side, side);
        workflow = new Box(x + 6, panel.bottom() - 23, w - 12, 18);
        coffee = Node.button("Workshop", () -> select(false)).selected(!archive);
        codex = Node.button("Archive", () -> select(true)).selected(archive);
        addRenderableWidget(controls.addControl(coffee, new Box(x, 13, 73, 19),
                Component.literal("Workshop"), CARD));
        addRenderableWidget(controls.addControl(codex, new Box(x + 77, 13, 66, 19),
                Component.literal("Archive"), CARD));
        addRenderableWidget(controls.addControl(Node.button("Step", () -> sample = (sample + 1) % 17),
                new Box(x + 147, 13, 57, 19), Component.literal("Step"), null));
        String query = search == null ? "" : search.getValue();
        search = new EditBox(font, x, height - 23, Math.max(1, w - 72), 18, Component.literal("Search"));
        search.setValue(query);
        search.setHint(Component.literal("Native search"));
        addRenderableWidget(search);
        dismiss = dismissed ? null : addRenderableWidget(controls.addControl(
                Node.button("Dismiss", () -> dismissRequested = true),
                new Box(x + w - 66, height - 23, 66, 18), Component.literal("Dismiss"), null));
    }

    @Override
    public void tick() {
        super.tick();
        if (!dismissRequested || dismiss == null) return;
        dismissRequested = false;
        dismissed = true;
        // Native mouse dispatch can assign focus after the action returns.
        if (getFocused() == dismiss) clearFocus();
        removeWidget(dismiss);
        controls.removeControl(dismiss);
        dismiss = null;
    }

    private void select(boolean showArchive) {
        archive = showArchive;
        coffee.selected(!archive);
        codex.selected(archive);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g) {
        layers.frame(() -> {
            layers.still("background", g, panel, art ->
                    art.frame(panel, 8, theme.edge(), theme.panel()));
            layers.draw("pressure", g, panel, sample, meter,
                    art -> DIAL.paint(art, meter, sample, Dial.Style.from(theme, true)));
            layers.draw("process", g, workflow, sample + (archive ? 17 : 0),
                    art -> workflow().paint(art, workflow, Stages.Axis.HORIZONTAL, theme));
        });
        // Keep native font providers and item/entity extraction; no Java2D flattening.
        g.enableScissor(panel.x(), panel.y(), panel.right(), panel.bottom());
        try {
            card.draw(g, panel.x() + 7, panel.y() + 5, -1, false);
            if (archive && minecraft.player != null && preview.w() > 0) {
                var player = minecraft.player;
                var avatar = minecraft.getEntityRenderDispatcher().getRenderer(player).createRenderState(player, 1);
                avatar.nameTag = null;
                avatar.lightCoords = 0xf000f0;
                var view = new Viewport(preview, preview.w() * .45f, .35f, -.1f, 0);
                view.compose(g, (viewport, scissor) -> viewport.entityRenderState(avatar,
                        viewport.transform(avatar.boundingBoxHeight), scissor));
            }
        } finally {
            g.disableScissor();
        }
        super.extractRenderState(g);
    }

    private Stages workflow() {
        var progress = OptionalDouble.of(sample / 16.);
        return new Stages(List.of(
                new Stages.Stage(archive ? "Find" : "Heat", "", Stages.State.COMPLETE, OptionalDouble.empty()),
                new Stages.Stage(archive ? "Read" : "Brew", "", Stages.State.CURRENT, progress),
                new Stages.Stage(archive ? "Save" : "Serve", "", Stages.State.PENDING, OptionalDouble.empty())),
                Stages.State.CURRENT, progress);
    }

    @Override
    public void removed() {
        try (controls; layers) {
            super.removed();
        }
    }
}
