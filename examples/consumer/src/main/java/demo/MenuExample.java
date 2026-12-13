package demo;

import com.mcsquad.ui.*;
import com.mcsquad.ui.client.NativeMenuScreen;
import java.awt.Font;
import java.util.function.IntSupplier;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/** Client only. Progress is a synchronized percentage supplied by the consumer. */
final class MenuExample extends NativeMenuScreen<Machine> {
    private static final Theme THEME = Theme.night();
    private static final SlotSkin SLOT = (canvas, slot, box, hover) ->
            ((Art) canvas).frame(box, 3, hover ? THEME.highlight() : THEME.edge(), THEME.card());
    private static final Art.Type LABEL = new Art.Type(new Font("Dialog", Font.PLAIN, 10),
            10, 0, 1, Node.Anchor.CENTER, Node.Anchor.CENTER, false, true);

    private final IntSupplier percent;
    private boolean compact;

    MenuExample(Machine menu, Inventory inv, Component title, IntSupplier percent) {
        super(menu, inv, title, 176, 150, THEME, SLOT, new MenuLayout.Margins(6, 19, 6, 6));
        this.percent = percent;
    }

    @Override protected void init() {
        super.init();
        var layout = menuLayout();
        Box button = layout.at(8, 5, 70, 18);
        if (layout.visible().intersect(button).equals(button)) {
            addControl(Node.toggle("Breve", compact, value -> compact = value),
                    button, Component.literal("Estado breve"), Component.literal("Abreviar el estado"));
        }
    }

    @Override protected void decorate(GuiGraphicsExtractor g, Box panel) {
        var layout = menuLayout();
        int progress = Math.clamp(percent.getAsInt(), 0, 100);
        Box bar = layout.at(88, 17, 76, 4);
        layers.draw("progress", g, bar, progress, a ->
                a.round(new Box(bar.x(), bar.y(), bar.w() * progress / 100, 4), 2, THEME.accent()));
        boolean ready = menu.getSlot(3).hasItem();
        Box label = layout.at(88, 3, 76, 13);
        layers.draw("status", g, label, (ready ? 2 : 0) + (compact ? 1 : 0), a ->
                a.type(label, ready ? (compact ? "OK" : "Disponible") : "Espera", LABEL, THEME.ink()));
        // SlotWidget reads synchronized stacks independently of both layer revisions.
    }
}
