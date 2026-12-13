package com.mcsquad.ui.client;

import com.mojang.authlib.GameProfile;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.core.ClientAsset;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.*;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.equipment.*;

import java.util.UUID;

/** Detached client fixtures. Nothing is added to a world or a player inventory. */
final class Specimen {
    static final Identifier ID = Identifier.parse("mcsquad_ui:aurora");

    static PlayerSkin skin() {
        return PlayerSkin.insecure(
                new ClientAsset.ResourceTexture(Identifier.parse("mcsquad_ui:entity/aurora")),
                null,
                null,
                PlayerModelType.WIDE);
    }

    static ItemStack prism() {
        ItemStack item = new ItemStack(Items.AMETHYST_SHARD);
        item.set(DataComponents.ITEM_MODEL, Identifier.parse("mcsquad_ui:prism"));
        return item;
    }

    static RemotePlayer avatar(boolean dressed) {
        var player =
                Viewport.preview(
                        new RemotePlayer(
                                Minecraft.getInstance().level,
                                new GameProfile(new UUID(0, 42), "Aurora")));
        if (dressed) {
            for (var slot :
                    new EquipmentSlot[] {
                        EquipmentSlot.HEAD,
                        EquipmentSlot.CHEST,
                        EquipmentSlot.LEGS,
                        EquipmentSlot.FEET
                    }) {
                var item =
                        new ItemStack(
                                switch (slot) {
                                    case HEAD -> Items.LEATHER_HELMET;
                                    case CHEST -> Items.LEATHER_CHESTPLATE;
                                    case LEGS -> Items.LEATHER_LEGGINGS;
                                    default -> Items.LEATHER_BOOTS;
                                });
                item.set(
                        DataComponents.EQUIPPABLE,
                        Equippable.builder(slot)
                                .setAsset(ResourceKey.create(EquipmentAssets.ROOT_ID, ID))
                                .build());
                player.setItemSlot(slot, item);
            }
            player.setItemSlot(EquipmentSlot.MAINHAND, prism());
            player.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.LANTERN));
        }
        return player;
    }
}
