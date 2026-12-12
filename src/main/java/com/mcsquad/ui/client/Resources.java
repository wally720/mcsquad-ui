package com.mcsquad.ui.client;

import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.AddClientReloadListenersEvent;

@EventBusSubscriber(modid = "mcsquad_ui", value = Dist.CLIENT)
public final class Resources {
    static volatile long epoch;

    @SubscribeEvent
    public static void register(AddClientReloadListenersEvent event) {
        event.addListener(
                Identifier.parse("mcsquad_ui:art"),
                (ResourceManagerReloadListener) manager -> epoch++);
    }
}
