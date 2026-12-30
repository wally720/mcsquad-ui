package demo;

import static com.mcsquad.ui.Node.*;

import com.mcsquad.ui.*;
import com.mcsquad.ui.client.*;
import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.*;
import net.neoforged.neoforge.client.event.*;

import java.util.Map;

@Mod("studio_consumer")
public class Example {
    public Example(IEventBus bus, Dist dist) {
        Machine.MENUS.register(bus);
        if (dist == Dist.CLIENT) Keys.bind(bus);
    }

    @EventBusSubscriber(modid = "studio_consumer", value = Dist.CLIENT)
    public static class Keys {
        static final Theme dawn =
                new Theme(
                        0xff201632,
                        0xff392447,
                        0xff966383,
                        0xfffbeedf,
                        0xffffbd80,
                        0xff67ede0,
                        "mcsquad_ui:font/lmroman10-regular.otf",
                        1.25f,
                        9,
                        Map.of(),
                        Map.of());
        static Hud hud;

        static void bind(IEventBus bus) {
            var screens =
                    net.neoforged.neoforge.client.registries.DependentDeferredRegister.createMenuScreens(
                            "studio_consumer");
            screens.<Machine, NativeMenuScreen<Machine>>registerScreen(
                    Machine.TYPE,
                    (menu, inv, title) ->
                            new NativeMenuScreen<Machine>(
                                    menu,
                                    inv,
                                    title,
                                    176,
                                    150,
                                    dawn,
                                    (c, s, b, h) -> {
                                        var a = (Art) c;
                                        a.frame(
                                                b,
                                                4,
                                                h
                                                        ? dawn.ink()
                                                        : s.index == 3
                                                                ? dawn.highlight()
                                                                : dawn.edge(),
                                                dawn.card());
                                    }) {
                                @Override
                                protected void background(Art a, Box b, Theme t) {
                                    a.paint(
                                            Art.corners(b, 14, 3, 14, 3),
                                            Art.linear(
                                                    b.x(),
                                                    b.y(),
                                                    b.right(),
                                                    b.bottom(),
                                                    t.panel(),
                                                    t.card()));
                                    a.text(
                                            new Box(leftPos, topPos - 15, 176, 21),
                                            getTitle().getString(),
                                            t.font(),
                                            t.accent(),
                                            1.55f);
                                    a.text(
                                            new Box(leftPos + 15, topPos + 10, 80, 15),
                                            "Entrada",
                                            t.font(),
                                            t.ink(),
                                            1.2f);
                                    a.text(
                                            new Box(leftPos + 120, topPos + 10, 50, 15),
                                            "Salida",
                                            t.font(),
                                            t.highlight(),
                                            1.2f);
                                }

                                @Override
                                protected void decorate(GuiGraphicsExtractor g, Box b) {
                                    var box = new Box(leftPos + 94, topPos + 32, 31, 10);
                                    layers.animate(
                                            "flow",
                                            g,
                                            box,
                                            10,
                                            a ->
                                                    a.round(
                                                            new Box(
                                                                    box.x(),
                                                                    box.y() + 4,
                                                                    8
                                                                            + (int)
                                                                                    (System
                                                                                                    .nanoTime()
                                                                                            / 100000000L
                                                                                            % 23),
                                                                    2),
                                                            1,
                                                            dawn.accent()));
                                }
                            });
            screens.register(bus);
        }

        @SubscribeEvent
        public static void register(RegisterHudLayersEvent e) {
            e.registerAboveAll(
                    Identifier.parse("studio_consumer:clock"),
                    g -> {
                        if (hud != null) hud.draw(g, dawn);
                    });
        }

        @SubscribeEvent
        public static void logout(ClientPlayerNetworkEvent.LoggingOut e) {
            if (hud != null) hud.close();
            hud = null;
        }

        @SubscribeEvent
        public static void open(InputEvent.Key e) {
            var mc = Minecraft.getInstance();
            if (e.getAction() != InputConstants.PRESS
                    || mc.gui.screen() != null
                    || mc.player == null) return;
            if (e.getKey() == InputConstants.KEY_F6) mc.gui.setScreen(new Screen());
            if (e.getKey() == InputConstants.KEY_F5) mc.gui.setScreen(new HybridRecipe());
            if (e.getKey() == InputConstants.KEY_F4) {
                if (hud != null) {
                    hud.close();
                    hud = null;
                } else
                    hud =
                            new Hud(
                                    card(label("Aurora   /   Norte"))
                                            .padding(4)
                                            .size(122, 27)
                                            .anchor(Anchor.END, Anchor.END)
                                            .margin(8));
            }
        }
    }

    static final class Screen extends ArtScreen {
        Screen() {
            super(
                    Component.literal("Consumer"),
                    card(column(
                                    4,
                                    label("Aurora   /   Maven"),
                                    label("").size(0, 92),
                                    button(
                                            "Cerrar",
                                            () -> Minecraft.getInstance().gui.setScreen(null))))
                            .size(182, 170)
                            .padding(10),
                    Keys.dawn);
        }

        @Override
        protected void compose(GuiGraphicsExtractor g) {
            super.compose(g);
            Box box = new Box(width / 2 - 50, height / 2 - 46, 100, 92);
            if (minecraft.player != null)
                new Viewport(box, 40, (float) (System.nanoTime() / 1e9 % 6.283), 0, 0)
                        .entity(g, minecraft.player);
            Box pulse = new Box(width / 2 - 80, height / 2 - 14, 28, 28);
            layers.animate(
                    "pulse",
                    g,
                    pulse,
                    15,
                    a ->
                            a.paint(
                                    Art.circle(
                                            pulse.x() + 14,
                                            pulse.y() + 14,
                                            8 + 3 * Math.sin(System.nanoTime() / 2e8)),
                                    Art.rgba(theme.accent())));
        }
    }
}
