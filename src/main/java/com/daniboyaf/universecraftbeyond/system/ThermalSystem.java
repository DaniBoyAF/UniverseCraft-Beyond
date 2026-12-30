package com.daniboyaf.universecraftbeyond.system;

import com.daniboyaf.universecraftbeyond.registry.ModItems;
import com.daniboyaf.universecraftbeyond.util.Temperature;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Protecao termica por tier (valores do Daniel):
 *  Tier 1: -30 a 260 C | Tier 2: -100 a 300 C | Tier 3: -150 a 500 C.
 *  Fora da faixa do conjunto completo, o jogador sofre com frio/calor. */
public final class ThermalSystem {
    private ThermalSystem() {}

    private static int tierOf(ServerPlayer player) {
        var tag = player.getPersistentData().getCompound("universecraft_equipment");
        int tier = 3;
        for (int i = 0; i < 4; i++) {
            if (!tag.contains("pad" + i)) return 0;
            String id = tag.getCompound("pad" + i).getString("id");
            int piece = id.contains("thermal3") ? 3 : id.contains("isothermal") ? 2 : 1;
            tier = Math.min(tier, piece);
        }
        return tier;
    }

    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.tickCount % 20 != 0) return;
        int temp = Temperature.of(player.level(), player.blockPosition());
        int tier = tierOf(player);
        int min = switch (tier) { case 1 -> -30; case 2 -> -100; case 3 -> -150; default -> -10; };
        int max = switch (tier) { case 1 -> 260; case 2 -> 300; case 3 -> 500; default -> 60; };
        if (temp < min) {
            player.hurt(player.damageSources().freeze(), 1.0F);
            player.displayClientMessage(Component.literal(
                    "Frio extremo: " + temp + " C (seu traje aguenta ate " + min + " C)"), true);
        } else if (temp > max) {
            player.hurt(player.damageSources().onFire(), 1.0F);
            player.displayClientMessage(Component.literal(
                    "Calor extremo: " + temp + " C (seu traje aguenta ate " + max + " C)"), true);
        }
    }
}
