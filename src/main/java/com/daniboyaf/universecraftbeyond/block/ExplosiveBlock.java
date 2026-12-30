package com.daniboyaf.universecraftbeyond.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** Explosivo do HBM: acende com isqueiro ou sinal de redstone. */
public class ExplosiveBlock extends Block {
    public ExplosiveBlock(Properties properties) {
        super(properties);
    }

    private float power() {
        String name = BuiltInRegistries.BLOCK.getKey(this).getPath();
        if (name.contains("tsar")) return 60.0F;
        if (name.contains("nuke") || name.contains("solinium")) return 40.0F;
        if (name.contains("fissure") || name.contains("emp")) return 20.0F;
        if (name.contains("c4")) return 8.0F;
        if (name.contains("mine")) return 6.0F;
        return 4.0F;
    }

    private void explode(Level level, BlockPos pos) {
        if (level.isClientSide) return;
        level.removeBlock(pos, false);
        level.explode(null, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                power(), Level.ExplosionInteraction.BLOCK);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
            Player player, BlockHitResult hit) {
        if (player.getMainHandItem().is(Items.FLINT_AND_STEEL)) {
            explode(level, pos);
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos,
            Block neighbor, BlockPos neighborPos, boolean movedByPiston) {
        if (level.hasNeighborSignal(pos)) explode(level, pos);
    }
}
