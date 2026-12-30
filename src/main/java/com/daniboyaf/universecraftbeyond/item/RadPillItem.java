package com.daniboyaf.universecraftbeyond.item;

import com.daniboyaf.universecraftbeyond.system.RadiationSystem;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

// Pilula anti-radiacao: reduz a dose acumulada.
public class RadPillItem extends Item {
    public RadPillItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            double dose = RadiationSystem.getDose(serverPlayer);
            RadiationSystem.setDose(serverPlayer, dose - 50);
            stack.shrink(1);
            player.displayClientMessage(Component.literal(
                    "Dose agora: " + String.format("%.1f", RadiationSystem.getDose(serverPlayer)) + " RAD"), true);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
