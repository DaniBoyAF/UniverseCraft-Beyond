package com.daniboyaf.universecraftbeyond.client;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

// Igual ao HBM: todo bloco mostra dureza e resistencia a explosao no tooltip.
public class TooltipHandler {
    public static void onTooltip(ItemTooltipEvent event) {
        if (event.getItemStack().getItem() instanceof BlockItem blockItem) {
            Block block = blockItem.getBlock();
            float hardness = block.defaultBlockState().getDestroySpeed(null, null);
            float blast = block.getExplosionResistance();
            event.getToolTip().add(Component.literal(
                    "Dureza: " + hardness + " | Blast Resistance: " + blast)
                    .withStyle(ChatFormatting.GRAY));
        }
    }
}
