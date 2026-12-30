package com.daniboyaf.universecraftbeyond.system;

import com.daniboyaf.universecraftbeyond.registry.ModBlocks;
import com.daniboyaf.universecraftbeyond.registry.ModItems;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

// Sistema de radiacao estilo HBM: dose acumula carregando uranio ou perto
// de bloco de uranio, decai devagar, causa efeitos por faixa de dose.
// Traje Hazmat protege quase tudo. Pilula anti-radiacao reduz a dose.
public class RadiationSystem {
    public static final String KEY = "universecraft_radiation";

    public static double getDose(ServerPlayer player) {
        return player.getPersistentData().getDouble(KEY);
    }

    public static void setDose(ServerPlayer player, double dose) {
        player.getPersistentData().putDouble(KEY, Math.max(0, dose));
    }

    private static double itemRadiation(ItemStack stack) {
        if (stack.isEmpty()) return 0;
        double per = 0;
        if (stack.is(ModItems.URANIUM_235.get())) per = 5.0;
        else if (stack.is(ModItems.URANIUM_FUEL.get())) per = 2.0;
        else if (stack.is(ModItems.NATURAL_URANIUM.get())) per = 1.0;
        else if (stack.is(ModItems.YELLOWCAKE.get())) per = 0.8;
        else if (stack.is(ModItems.RAW_URANIUM.get())) per = 0.5;
        else if (stack.is(ModItems.URANIUM_INGOT.get())) per = 0.5;
        else if (stack.is(ModItems.URANIUM_238.get())) per = 0.2;
        else if (stack.is(ModItems.URANIUM_BLOCK.get())) per = 10.0;
        return per * stack.getCount();
    }

    private static boolean wearingHazmat(ServerPlayer player) {
        return player.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.HAZMAT_HELMET.get())
                && player.getItemBySlot(EquipmentSlot.CHEST).is(ModItems.HAZMAT_CHESTPLATE.get())
                && player.getItemBySlot(EquipmentSlot.LEGS).is(ModItems.HAZMAT_LEGGINGS.get())
                && player.getItemBySlot(EquipmentSlot.FEET).is(ModItems.HAZMAT_BOOTS.get());
    }

    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (player.tickCount % 20 != 0) return;

        double dose = getDose(player);
        double exposure = 0;
        for (ItemStack stack : player.getInventory().items) exposure += itemRadiation(stack);
        for (ItemStack stack : player.getInventory().armor) exposure += itemRadiation(stack);
        // bloco de uranio por perto
        BlockPos center = player.blockPosition();
        for (BlockPos p : BlockPos.betweenClosed(center.offset(-3, -2, -3), center.offset(3, 2, 3))) {
            if (player.level().getBlockState(p).is(ModBlocks.URANIUM_BLOCK.get())) exposure += 8;
            if (player.level().getBlockState(p).is(ModBlocks.URANIUM_ORE.get())) exposure += 0.3;
        }
        if (wearingHazmat(player)) exposure *= 0.02;
        else if (player.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.LEAD_HELMET.get())
                && player.getItemBySlot(EquipmentSlot.CHEST).is(ModItems.LEAD_CHESTPLATE.get())
                && player.getItemBySlot(EquipmentSlot.LEGS).is(ModItems.LEAD_LEGGINGS.get())
                && player.getItemBySlot(EquipmentSlot.FEET).is(ModItems.LEAD_BOOTS.get())) {
            exposure *= 0.1;
        }
        dose += exposure * 0.01;
        dose = Math.max(0, dose - 0.05); // corpo elimina devagar
        setDose(player, dose);

        // efeitos por faixa, igual HBM
        if (dose >= 1000) {
            player.addEffect(new MobEffectInstance(MobEffects.WITHER, 60, 1));
            player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 100, 0));
        } else if (dose >= 500) {
            player.addEffect(new MobEffectInstance(MobEffects.POISON, 60, 0));
            player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 100, 0));
        } else if (dose >= 200) {
            player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 0));
            player.addEffect(new MobEffectInstance(MobEffects.HUNGER, 60, 0));
        } else if (dose >= 100) {
            player.addEffect(new MobEffectInstance(MobEffects.HUNGER, 60, 0));
        }
        if (dose >= 1000 && player.tickCount % 100 == 0) {
            player.displayClientMessage(Component.literal(
                    "Radiacao critica! Dose: " + String.format("%.0f", dose) + " RAD"), true);
        }
    }
}
