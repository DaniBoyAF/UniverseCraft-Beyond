package com.daniboyaf.universecraftbeyond.block;

import com.daniboyaf.universecraftbeyond.registry.ModItems;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

// Petroleo: balde enche clicando. Pega fogo com lava, fogo, tocha jogada,
// raio ou qualquer coisa pegando fogo encostando/chegando perto.
public class OilBlock extends LiquidBlock {

    public OilBlock(FlowingFluid fluid, Properties properties) {
        super(fluid, properties);
    }

    private void ignite(Level level, BlockPos pos) {
        if (level.isClientSide) {
            return;
        }
        level.setBlock(pos, Blocks.FIRE.defaultBlockState(), 3);
        level.playSound(null, pos, SoundEvents.FIRECHARGE_USE, SoundSource.BLOCKS, 1.0F, 0.8F);
        // O fogo se espalha pros blocos de petroleo vizinhos.
        for (Direction dir : Direction.values()) {
            BlockPos neighbor = pos.relative(dir);
            if (level.getBlockState(neighbor).getBlock() instanceof OilBlock) {
                level.scheduleTick(neighbor, this, 5 + level.random.nextInt(15));
            }
        }
    }

    private boolean hasFireSourceNear(Level level, BlockPos pos) {
        for (Direction dir : Direction.values()) {
            BlockState neighbor = level.getBlockState(pos.relative(dir));
            if (neighbor.is(Blocks.LAVA) || neighbor.is(Blocks.FIRE)
                    || neighbor.is(Blocks.SOUL_FIRE) || neighbor.is(Blocks.CAMPFIRE)
                    || neighbor.is(Blocks.SOUL_CAMPFIRE) || neighbor.is(Blocks.TORCH)
                    || neighbor.is(Blocks.WALL_TORCH) || neighbor.is(Blocks.MAGMA_BLOCK)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (hasFireSourceNear(level, pos)) {
            ignite(level, pos);
        }
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        ignite(level, pos);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos,
            Block neighborBlock, BlockPos neighborPos, boolean movedByPiston) {
        if (hasFireSourceNear(level, pos)) {
            ignite(level, pos);
        }
    }

    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        // Viscosidade: 65% da lava - freia o movimento, mas menos que lava.
        entity.setDeltaMovement(entity.getDeltaMovement().multiply(0.65, 0.8, 0.65));
        entity.resetFallDistance();
        boolean burning = entity.isOnFire() || entity instanceof LightningBolt
                || (entity instanceof ItemEntity item
                        && (item.getItem().is(Items.TORCH) || item.getItem().is(Items.FIRE_CHARGE)
                                || item.getItem().is(Items.LAVA_BUCKET)));
        if (burning) {
            ignite(level, pos);
        }
    }
}
