package com.daniboyaf.universecraftbeyond.item;

import com.daniboyaf.universecraftbeyond.system.RadiationSystem;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

// Contador Geiger / dosimetro: clique mostra a dose e o nivel do local.
public class GeigerItem extends Item {
    public GeigerItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            double dose = RadiationSystem.getDose(serverPlayer);
            String faixa = dose < 100 ? "Seguro" : dose < 200 ? "Baixo" : dose < 500 ? "Moderado"
                    : dose < 1000 ? "Alto" : "CRITICO";
            player.displayClientMessage(Component.literal(
                    "Dose: " + String.format("%.1f", dose) + " RAD (" + faixa + ")"), true);
            level.playSound(null, player.blockPosition(), SoundEvents.NOTE_BLOCK_HAT.value(),
                    SoundSource.PLAYERS, 0.6F, dose >= 500 ? 2.0F : 1.0F);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
