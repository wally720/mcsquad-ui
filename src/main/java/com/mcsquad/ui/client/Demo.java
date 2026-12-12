package com.mcsquad.ui.client;

import static com.mcsquad.ui.Node.*;

import com.mcsquad.ui.*;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

@EventBusSubscriber(modid = "mcsquad_ui", value = Dist.CLIENT)
public final class Demo {
    private static boolean pending = Boolean.getBoolean("mcsquad.ui.demo");

    @SubscribeEvent
    public static void open(ClientTickEvent.Post event) {
        if (!pending) return;
        var gui = Minecraft.getInstance().gui;
        if (gui.overlay() == null && gui.screen() instanceof TitleScreen) {
            pending = false;
            gui.setScreen(new Showcase(new Gallery()));
        }
    }
}
