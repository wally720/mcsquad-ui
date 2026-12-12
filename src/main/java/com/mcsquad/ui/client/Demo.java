package com.mcsquad.ui.client;

import static com.mcsquad.ui.Node.*;

import com.mcsquad.ui.*;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

@EventBusSubscriber(modid = "mcsquad_ui", value = Dist.CLIENT)
public final class Demo {
    private static boolean pending = Boolean.getBoolean("mcsquad.ui.demo");
    private static final String ITEMS = "minecraft:textures/item/";
    private int charge = 40;
    private String name = "";

    @SubscribeEvent
    public static void open(ClientTickEvent.Post event) {
        if (!pending) return;
        var gui = Minecraft.getInstance().gui;
        if (gui.overlay() == null && gui.screen() instanceof TitleScreen) {
            pending = false;
            gui.setScreen(
                    new UiScreen(
                            Component.literal("MCSquad UI"), new Demo().view(), Theme.night()));
        }
    }

    private Node view() {
        Node field = textField("Nombre de señal", s -> name = s);
        Node[] entries = new Node[8];
        for (int i = 0; i < entries.length; i++) {
            int index = i + 1;
            entries[i] =
                    label("Canal  0" + index)
                            .size(0, 22)
                            .margin(1)
                            .paint(
                                    (c, n, t) -> {
                                        c.round(
                                                n.bounds(),
                                                4,
                                                index % 2 == 0 ? t.panel() : t.edge());
                                        c.text(n.bounds(), n.caption(), t.font(), t.ink(), 1);
                                    });
        }
        Node instrument =
                card(column(
                                5,
                                image(ITEMS + "nether_star.png").size(38, 38),
                                label(() -> name.isBlank() ? "Polaris" : name).size(0, 14),
                                progressBar(() -> charge / 100.0).size(0, 6),
                                label(() -> charge + " %")
                                        .size(0, 12)
                                        .style(
                                                t ->
                                                        t.typography(
                                                                "minecraft:uniform",
                                                                1,
                                                                t.accent())),
                                row(
                                                5,
                                                button(
                                                        "Cargar",
                                                        () -> charge = Math.min(100, charge + 10)),
                                                iconButton(
                                                                ITEMS + "compass_16.png",
                                                                "Restablecer",
                                                                () -> {
                                                                    charge = 0;
                                                                    field.value("");
                                                                })
                                                        .size(25, 0))
                                        .size(0, 25)))
                        .padding(8);
        Node channels =
                card(column(6, field.size(0, 24), scrollView(3, entries).padding(4))).padding(8);
        Node console =
                panel(
                                column(
                                        5,
                                        label("M C S Q U A D    /    U I")
                                                .size(0, 12)
                                                .style(t -> t.typography(t.font(), 1, t.accent())),
                                        label("Observatorio")
                                                .size(0, 22)
                                                .style(t -> t.typography(t.font(), 2, t.ink())),
                                        grid(120, 8, instrument, channels),
                                        label(
                                                        "TAB   Foco     •     Rueda   Canales     •"
                                                            + "     ESC   Salir")
                                                .size(0, 12)
                                                .style(
                                                        t ->
                                                                t.typography(
                                                                        t.font(),
                                                                        .85f,
                                                                        0xffacbed9))))
                        .size(380, 236)
                        .padding(9);
        return panel(console).paint(Demo::sky);
    }

    private static void sky(Canvas c, Node n, Theme theme) {
        Box b = n.bounds();
        c.gradient(b, 0xff060b1b, 0xff294964);
        var random = new java.util.Random(37);
        for (int i = 0; i < 100; i++) {
            int x = random.nextInt(b.w()), y = random.nextInt(b.h());
            c.fill(new Box(x, y, 1, 1), 0x99bdffff);
            if (i % 10 == 0) {
                c.shape(
                        new Box(x - 2, y - 2, 5, 5),
                        0x55bdffff,
                        line -> Math.abs(2 - line),
                        line -> 5 - Math.abs(2 - line));
            }
        }
        int[] mountains = {0xff203754, 0xff142942, 0xff0c192d};
        for (int i = 0; i < 3; i++) {
            int color = mountains[i];
            for (int x = 0; x < b.w(); x += 4) {
                double wave = Math.sin(x * .024 + i * 2) + .3 * Math.cos(x * .081 + i);
                int h = (int) (b.h() * (.24 - .07 * i + .055 * wave));
                c.fill(new Box(x, b.bottom() - h, 4, h), color);
            }
        }
    }
}
