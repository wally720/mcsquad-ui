package com.mcsquad.ui.client;

import static com.mcsquad.ui.Node.*;

import com.mcsquad.ui.*;
import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;

import java.nio.file.Path;

@EventBusSubscriber(modid = "mcsquad_ui", value = Dist.CLIENT)
public final class Studio {
    static final boolean enabled = Profiler.studioEnabled();
    static final Profiler stats = enabled ? new Profiler() : null;
    static String status = "F10   Exportar CSV";
    private static Hud hud;
    private static long born;

    static void export() {
        try {
            stats.export(Path.of("studio.csv"));
            status = "Guardado · studio.csv";
        } catch (java.io.IOException ex) {
            status = "Error al guardar CSV";
        }
    }

    static void toggle() {
        if (hud != null) {
            hud.close();
            hud = null;
            return;
        }
        born = System.nanoTime();
        hud =
                new Hud(
                        column(
                                        4,
                                        label("MCSQUAD   /   PULSO"),
                                        progressBar(() -> .5 + .45 * Math.sin(seconds() * 2))
                                                .size(0, 5),
                                        label(
                                                () ->
                                                        seconds() < 5
                                                                ? "Señal recibida"
                                                                : "Conectado   •   HUD"))
                                .paint((c, n, t) -> c.round(n.bounds(), 6, 0xd4101832))
                                .padding(7)
                                .size(136, 54)
                                .anchor(Anchor.END, Anchor.START)
                                .margin(10));
    }

    private static double seconds() {
        return (System.nanoTime() - born) * 1e-9;
    }

    @SubscribeEvent
    public static void register(RegisterGuiLayersEvent e) {
        if (enabled)
            e.registerAboveAll(
                    Identifier.parse("mcsquad_ui:studio"),
                    g -> {
                        if (hud == null) return;
                        hud.draw(g, Theme.night());
                        if (Minecraft.getInstance().gui.screen() == null)
                            stats.sample("hud", hud.components());
                    });
    }

    @SubscribeEvent
    public static void key(InputEvent.Key e) {
        if (!enabled || e.getAction() != InputConstants.PRESS) return;
        var mc = Minecraft.getInstance();
        if (e.getKey() == InputConstants.KEY_F10) {
            export();
            return;
        }
        if (mc.gui.screen() != null) return;
        switch (e.getKey()) {
            case InputConstants.KEY_F7 -> mc.gui.setScreen(new StudioScreen());
            case InputConstants.KEY_F8 -> inventory();
            case InputConstants.KEY_F9 -> toggle();
        }
    }

    static void inventory() {
        var mc = Minecraft.getInstance();
        var p = mc.player;
        if (p == null || p.containerMenu != p.inventoryMenu) return;
        mc.gui.setScreen(
                new NativeMenuScreen<>(
                        p.inventoryMenu,
                        p.getInventory(),
                        Component.literal("INVENTORY   /   06"),
                        176,
                        166,
                        Theme.night(),
                        (c, s, b, h) ->
                                c.frame(
                                        b,
                                        3,
                                        h ? 0xff54ebcc : 0xff405175,
                                        h ? 0xff245964 : 0xff1c2a45)) {
                    @Override
                    public void extractRenderState(GuiGraphicsExtractor g) {
                        super.extractRenderState(g);
                        new Viewport(new Box(leftPos + 26, topPos + 4, 48, 76), 32, .3f, 0, 0)
                                .entity(g, p);
                        stats.sample("inventory", menu.slots.size());
                    }
                });
    }
}
