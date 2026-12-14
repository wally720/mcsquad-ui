package com.mcsquad.ui.client;

import static java.util.OptionalDouble.empty;
import static java.util.OptionalDouble.of;

import com.mcsquad.ui.*;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.tooltip.DefaultTooltipPositioner;
import com.mojang.blaze3d.platform.Lighting;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.network.chat.Component;
import org.joml.Vector3f;

/** Consumer-shaped recipes with native event ownership and independent retained artwork. */
final class StudioLab extends Screen {
    private static final Dial PRESSURE =
            new Dial(0, 16, 180, -180, 16, List.of(new Dial.Zone(11, 16, 0xffff7b51)));
    private static final Dial SEAL =
            new Dial(0, 16, 90, -360, 12, List.of(new Dial.Zone(11, 16, 0xfff2c276)));
    private static final Component HELP = Component.translatable("gui.done").withStyle(ChatFormatting.BOLD)
            .append(Component.literal(" • Café / Δ").withStyle(ChatFormatting.AQUA, ChatFormatting.UNDERLINE))
            .append(Component.literal("\nPressure · archive").withStyle(ChatFormatting.ITALIC));

    private final Screen previous;
    private final Layers layers = new Layers();
    private final NativeControls controls = new NativeControls(Theme.night());
    private EditBox search;
    private boolean codex, v60;
    private long revision;
    private double from, to = 5;
    private Motion motion;
    private RichText.Layout help;

    StudioLab(Screen previous) {
        super(Component.literal("Studio 1.1"));
        this.previous = previous;
    }

    @Override
    protected void init() {
        super.init();
        String query = search == null ? "" : search.getValue();
        controls.close();
        int x = Math.max(0, (width - 264) / 2);
        var mode = Node.button("Identity", () -> { codex = !codex; revision++; });
        var process = Node.button("Panelera / V60", () -> { v60 = !v60; revision++; });
        addRenderableWidget(controls.addControl(mode, new Box(x, 9, 77, 19),
                Component.literal("Identity"), Component.literal("Switch Workshop / Codex")));
        addRenderableWidget(controls.addControl(process, new Box(x + 81, 9, 89, 19),
                Component.literal("Panelera / V60"), Component.literal("Switch process")));
        addRenderableWidget(controls.addControl(Node.button("Advance", this::advance),
                new Box(x + 174, 9, 80, 19), Component.literal("Advance"), HELP));
        search = new EditBox(font, x + 2, height - 25, Math.min(160, Math.max(1, width - 4)), 18,
                Component.literal("Codex search"));
        search.setHint(Component.literal("Native search"));
        search.setValue(query);
        addRenderableWidget(search);
        help = null;
    }

    private void advance() {
        double now = System.nanoTime() * 1e-9;
        from = current(now);
        to = to >= 14 ? 2 : to + 3;
        motion = new Motion(now, .4, Motion.SMOOTH);
    }

    private double current(double now) {
        return motion == null ? to : PRESSURE.interpolate(from, to, motion, now);
    }

    private long textEpoch = Long.MIN_VALUE;

    @Override
    public void extractRenderState(GuiGraphicsExtractor g) {
        Box plate = new Box(Math.max(0, (width - 264) / 2), 33, Math.min(width, 264),
                Math.max(0, height - 66));
        int side = Math.clamp(plate.h() - 61, 0, Math.max(0, plate.w() / 2 - 16));
        Box dialBox = new Box(plate.x() + 10, plate.y() + 33, side, side);
        Box model = new Box(plate.right() - side - 10, plate.y() + 30, side, side);
        Box stages = new Box(plate.x() + 7, plate.bottom() - 27, plate.w() - 14, 22);
        double value = current(System.nanoTime() * 1e-9);
        long sample = Math.round(value * 100);
        int ink = codex ? 0xfffbe3b2 : 0xffa1f6eb;
        layers.frame(() -> {
            layers.draw("plate", g, plate, codex ? 1 : 0, art -> {
                art.frame(plate, codex ? 2 : 11, ink, codex ? 0xff282024 : 0xff102c31);
                Viewport.backdrop(art, model, codex ? 0xff754d34 : 0xff306468, 0x00000000);
            });
            // The animated dial and its process readout do not invalidate the plate.
            layers.draw("dial", g, plate, (revision << 16) + sample, dialBox, art -> {
                Dial dial = codex ? SEAL : PRESSURE;
                dial.paint(art, dialBox, sample / 100., new Dial.Style(
                        0xff686b71, ink, ink, codex ? 0xffffa767 : 0xffffd488, !codex));
            });
            layers.draw("stages", g, stages, (revision << 16) + sample, art ->
                    process(sample / 100.).paint(art, stages, Stages.Axis.HORIZONTAL, Theme.night()));
        });

        if (help == null || textEpoch != Resources.epoch) {
            help = RichText.wrap(font, HELP, Math.max(1, plate.w() - 22));
            textEpoch = Resources.epoch;
        }
        help.draw(g, plate.x() + 11, plate.y() + 10, -1, false);
        if (minecraft.player != null && model.w() > 0) {
            Viewport view = new Viewport(model, side * .4f, codex ? -.48f : .32f, -.12f, 0);
            var frame = view.transform(minecraft.player.getBbHeight());
            var position = new Vector3f(frame.translation()).add(codex ? -.11f : .1f, .12f, 0);
            view.render(g, minecraft.player, null, 0xf000f0,
                    codex ? Lighting.Entry.ITEMS_3D : Lighting.Entry.ENTITY_IN_UI,
                    new Viewport.Transform(position, frame.rotation(), frame.cameraAngle()),
                    state -> {
                        if (codex && state instanceof LivingEntityRenderState avatar)
                            avatar.yRot = 14;
                    });
        }
        super.extractRenderState(g);
        if (dialBox.contains(g.mouseX(), g.mouseY())) {
            var tip = RichText.tooltipBounds(g, DefaultTooltipPositioner.INSTANCE,
                    g.mouseX(), g.mouseY(), help.width() + 6, help.height() + 6);
            g.nextStratum();
            g.fill(tip.x(), tip.y(), tip.right(), tip.bottom(), 0xff111825);
            help.draw(g, tip.x() + 3, tip.y() + 3, -1, false);
        }
    }

    private Stages process(double value) {
        double progress = value / 16;
        var state = value >= 14 ? Stages.State.COMPLETE : Stages.State.CURRENT;
        return new Stages(List.of(
                new Stages.Stage(v60 ? "Prepare" : "Heat", "", Stages.State.COMPLETE, empty()),
                new Stages.Stage(v60 ? "Filter" : "Reduce", "", state, of(progress)),
                new Stages.Stage(v60 ? "Serve" : "Mold", "",
                        state == Stages.State.COMPLETE ? Stages.State.CURRENT : Stages.State.WAITING, empty())),
                Stages.State.CURRENT, of(progress));
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(previous);
    }

    @Override
    public void removed() {
        try (layers; controls) {
            super.removed();
        }
    }
}
