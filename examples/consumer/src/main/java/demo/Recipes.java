package demo;

import static com.mcsquad.ui.Node.*;

import com.mcsquad.ui.*;
import com.mcsquad.ui.client.*;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** Client-side factories. State and validation belong to the calling mod. */
public final class Recipes {
    private Recipes() {}

    public static UiScreen conventional(Runnable accept) {
        return new UiScreen(Component.literal("Confirmar"),
                card(column(6, label("¿Continuar?"), button("Aceptar", accept)))
                        .padding(8).size(150, 72), Theme.night());
    }

    public static ArtScreen phone(Runnable contacts, Runnable notes) {
        return new ArtScreen(Component.literal("Teléfono"),
                card(column(6, label("Aurora"), button("Contactos", contacts),
                        button("Notas", notes))).size(124, 196).padding(10), Example.Keys.dawn);
    }

    public static ArtScreen equipment(List<ItemStack> stacks, IntConsumer select) {
        var items = stacks.stream().map(ItemStack::copy).toList();
        Node entries = virtualList(items.size(), 22, i ->
                button(items.get(i).getHoverName().getString(), () -> select.accept(i)));
        return new ArtScreen(Component.literal("Equipo"),
                card(column(4, label("Equipamiento").size(0, 20), entries))
                        .padding(8).size(210, 196), Theme.night());
    }

    public static ArtScreen character(Consumer<String> save) {
        var name = textField("Nombre", ignored -> {});
        var angle = new float[1];
        Node form = column(5, label("").size(0, 90), name,
                slider(0, value -> angle[0] = (float) (value * Math.TAU)),
                button("Guardar", () -> save.accept(name.value())));
        return new ArtScreen(Component.literal("Personaje"),
                card(form).padding(10).size(188, 200), Example.Keys.dawn) {
            @Override
            protected void compose(GuiGraphicsExtractor g) {
                super.compose(g);
                var player = Minecraft.getInstance().player;
                if (player == null) return;
                Box area = new Box(width / 2 - 45, height / 2 - 90, 90, 90);
                new Viewport(area, 38, angle[0], 0, 0).entity(g, player);
            }
        };
    }
}
