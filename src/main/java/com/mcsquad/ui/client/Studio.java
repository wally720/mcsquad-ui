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
    private static final Theme HUD_THEME = enabled ? Theme.night() : null;
    private static Hud hud;
    private static int inventoryStyle, hudStyle;

    @SubscribeEvent
    public static void logout(ClientPlayerNetworkEvent.LoggingOut e) {
        if (hud != null) {
            hud.close();
            hud = null;
        }
    }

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
        hud = new Hud(new ArtDirection(hudStyle++ % 3)::overlay);
    }

    @SubscribeEvent
    public static void register(RegisterGuiLayersEvent e) {
        if (enabled)
            e.registerAboveAll(
                    Identifier.parse("mcsquad_ui:studio"),
                    g -> {
                        if (hud == null) return;
                        hud.draw(g, HUD_THEME);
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
        var art = new ArtDirection(inventoryStyle++ % 3);
        mc.gui.setScreen(
                new NativeMenuScreen<>(
                        p.inventoryMenu,
                        p.getInventory(),
                        Component.literal(art.title),
                        176,
                        166,
                        Theme.night(),
                        art::slot) {
                    @Override
                    protected void background(Art a, Box area, Theme t) {
                        art.inventory(a, area);
                    }

                    @Override
                    protected void decorate(GuiGraphicsExtractor g, Box panel) {
                        art.pulse(layers, g, new Box(leftPos + 126, topPos + 62, 17, 17));
                    }

                    @Override
                    protected Details details() { return art; }

                    @Override
                    protected void afterItems(GuiGraphicsExtractor g) {
                        new Viewport(new Box(leftPos + 26, topPos + 4, 48, 76), 32, .3f, 0, 0)
                                .render(g, p, null, 0xf000f0);
                        stats.sample("inventory", menu.slots.size());
                    }
                });
    }
}
