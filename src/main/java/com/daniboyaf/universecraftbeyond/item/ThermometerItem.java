package com.daniboyaf.universecraftbeyond.item;

import com.daniboyaf.universecraftbeyond.util.Temperature;

import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;

// Termometro portatil: clique direito num bloco le a temperatura na hora.
public class ThermometerItem extends Item {
    private final boolean steel;

    public ThermometerItem(Properties properties) {
        this(properties, false);
    }

    public ThermometerItem(Properties properties, boolean steel) {
        super(properties);
        this.steel = steel;
    }

    @Override
    public net.minecraft.world.InteractionResultHolder<net.minecraft.world.item.ItemStack> use(
            net.minecraft.world.level.Level level, net.minecraft.world.entity.player.Player player,
            net.minecraft.world.InteractionHand hand) {
        if (steel && !level.isClientSide) {
            var hit = player.pick(8.0, 0.0F, false);
            if (hit instanceof net.minecraft.world.phys.BlockHitResult blockHit) {
                int temp = Temperature.of(level, blockHit.getBlockPos());
                String blockName = level.getBlockState(blockHit.getBlockPos()).getBlock().getName().getString();
                player.displayClientMessage(Component.literal(
                        blockName + ": " + temp + " C (" + Temperature.label(temp) + ") [precisao industrial]"), true);
            }
        }
        return super.use(level, player, hand);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        var level = context.getLevel();
        var pos = context.getClickedPos();
        if (!level.isClientSide && context.getPlayer() != null) {
            int temp = Temperature.of(level, pos);
            String blockName = level.getBlockState(pos).getBlock().getName().getString();
            context.getPlayer().displayClientMessage(Component.literal(
                    blockName + ": " + temp + " C (" + Temperature.label(temp) + ")"), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
