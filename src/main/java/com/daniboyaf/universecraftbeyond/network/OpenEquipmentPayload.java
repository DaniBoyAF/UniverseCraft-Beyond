package com.daniboyaf.universecraftbeyond.network;

import com.daniboyaf.universecraftbeyond.UniverseCraftBeyond;
import com.daniboyaf.universecraftbeyond.menu.EquipmentMenu;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.neoforged.neoforge.network.handling.IPayloadContext;

// Tecla G abre o menu de equipamentos, igual ao Galacticraft.
public record OpenEquipmentPayload() implements CustomPacketPayload {
    public static final Type<OpenEquipmentPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(UniverseCraftBeyond.MODID, "open_equipment"));
    public static final StreamCodec<RegistryFriendlyByteBuf, OpenEquipmentPayload> CODEC =
            StreamCodec.unit(new OpenEquipmentPayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(OpenEquipmentPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer serverPlayer) {
                serverPlayer.openMenu(new MenuProvider() {
                    @Override public Component getDisplayName() {
                        return Component.literal("Equipamentos Espaciais");
                    }
                    @Override public AbstractContainerMenu createMenu(int id, Inventory inv, Player p) {
                        return new EquipmentMenu(id, inv);
                    }
                });
            }
        });
    }
}
