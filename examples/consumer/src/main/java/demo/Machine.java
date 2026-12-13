package demo;

import net.minecraft.commands.Commands;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.*;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.registries.*;

@EventBusSubscriber(modid = "studio_consumer")
public final class Machine extends AbstractContainerMenu {
    static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, "studio_consumer");
    static final DeferredHolder<MenuType<?>, MenuType<Machine>> TYPE =
            MENUS.register(
                    "bench",
                    () ->
                            new MenuType<>(
                                    (id, inv) -> new Machine(id, inv, new SimpleContainer(4)),
                                    FeatureFlags.VANILLA_SET));
    private final SimpleContainer bench;

    Machine(int id, Inventory inv, SimpleContainer shared) {
        super(TYPE.get(), id);
        bench = shared;
        for (int i = 0; i < 3; i++)
            addSlot(
                    new Slot(shared, i, 24 + 22 * i, 30, Slot.Section.INPUT) {
                        @Override
                        public boolean mayPlace(ItemStack s) {
                            return s.is(Items.APPLE);
                        }
                    });
        addSlot(
                new Slot(shared, 3, 136, 30, Slot.Section.RESULT) {
                    @Override
                    public boolean mayPlace(ItemStack s) {
                        return false;
                    }
                });
        addStandardInventorySlots(inv, 8, 68);
    }

    @Override
    public boolean stillValid(Player player) {
        return bench.stillValid(player);
    }

    @Override
    public ItemStack quickMoveStack(Player p, int id) {
        if (id < 0 || id >= slots.size()) return ItemStack.EMPTY;
        Slot from = getSlot(id);
        if (!from.hasItem() || !from.mayPickup(p)) return ItemStack.EMPTY;
        ItemStack s = from.getItem(), before = s.copy();
        if (id < 4
                ? !moveItemStackTo(s, 4, slots.size(), true)
                : !s.is(Items.APPLE) || !moveItemStackTo(s, 0, 3, false)) return ItemStack.EMPTY;
        if (s.isEmpty()) from.setByPlayer(ItemStack.EMPTY);
        else from.setChanged();
        from.onTake(p, s);
        return before;
    }

    @SubscribeEvent
    public static void commands(RegisterCommandsEvent event) {
        if (!Boolean.getBoolean("studio.consumer.qa")) return;
        event.getDispatcher()
                .register(
                        Commands.literal("ui_bench")
                                .executes(
                                        ctx -> {
                                            var p = ctx.getSource().getPlayerOrException();
                                            p.openMenu(
                                                    new SimpleMenuProvider(
                                                            (id, inv, player) ->
                                                                    new Machine(id, inv, stock()),
                                                            Component.literal(
                                                                    "Taller   /   Aurora")));
                                            return 1;
                                        }));
        event.getDispatcher()
                .register(
                        Commands.literal("ui_count")
                                .executes(
                                        ctx -> {
                                            var b = stock();
                                            String msg = "QA_STOCK";
                                            for (int i = 0; i < 4; i++)
                                                msg += " " + b.getItem(i).getCount();
                                            for (var player :
                                                    ctx.getSource()
                                                            .getServer()
                                                            .getPlayerList()
                                                            .getPlayers()) {
                                                var held = player.containerMenu.getCarried();
                                                msg +=
                                                        " "
                                                                + player.getName().getString()
                                                                + " "
                                                                + player.getInventory()
                                                                        .countItem(Items.APPLE)
                                                                + " "
                                                                + (held.is(Items.APPLE)
                                                                        ? held.getCount()
                                                                        : 0)
                                                                + " "
                                                                + (player.containerMenu
                                                                        instanceof Machine);
                                            }
                                            System.out.println(msg);
                                            return 1;
                                        }));
    }

    private static SimpleContainer shared;

    static SimpleContainer stock() {
        if (shared == null) {
            shared = new SimpleContainer(4);
            shared.setItem(3, new ItemStack(Items.APPLE, 8));
        }
        return shared;
    }

    @SubscribeEvent
    public static void stop(net.neoforged.neoforge.event.server.ServerStoppedEvent e) {
        shared = null;
    }
}
