package demo;

import static com.mcsquad.ui.Node.*;

import com.mcsquad.ui.*;
import com.mcsquad.ui.client.*;
import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.*;
import net.neoforged.neoforge.client.event.InputEvent;

@Mod("studio_consumer")
public class Example {
    @EventBusSubscriber(modid = "studio_consumer", value = Dist.CLIENT)
    public static class Keys {
        @SubscribeEvent
        public static void open(InputEvent.Key e) {
            var mc = Minecraft.getInstance();
            if (e.getKey() == InputConstants.KEY_F6
                    && e.getAction() == InputConstants.PRESS
                    && mc.gui.screen() == null) mc.gui.setScreen(new Screen());
        }
    }

    static final class Screen extends ArtScreen {
        Screen() {
            super(
                    Component.literal("Consumer"),
                    card(column(
                                    6,
                                    label("Maven  /  MCSquad UI"),
                                    button(
                                            "Cerrar",
                                            () -> Minecraft.getInstance().gui.setScreen(null))))
                            .size(180, 80)
                            .padding(12),
                    Theme.night());
            layers.budget(192L << 20);
        }

        @Override
        protected void compose(GuiGraphicsExtractor g) {
            super.compose(g);
            var zone = new Box(width / 2 - 24, height / 2 - 69, 48, 24);
            long tick = System.nanoTime() / 50_000_000L;
            layers.draw(
                    "pulse",
                    g,
                    zone,
                    tick,
                    a ->
                            a.paint(
                                    Art.circle(
                                            width / 2,
                                            height / 2 - 57,
                                            7 + 3 * Math.sin(tick * .18)),
                                    Art.rgba(theme.accent())));
        }
    }
}
