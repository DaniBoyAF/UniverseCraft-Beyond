package com.daniboyaf.universecraftbeyond.blockentity;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Queue;
import java.util.Set;

import com.daniboyaf.universecraftbeyond.registry.ModBlockEntities;
import com.daniboyaf.universecraftbeyond.registry.ModFluids;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

// Bomba de petroleo: puxa a fonte de baixo (direto ou por coluna de canos),
// guarda 8 baldes e empurra pelos canos ligados ate um tanque.
public class OilPumpBlockEntity extends BlockEntity {
    public final FluidTank tank = new FluidTank(8000,
            stack -> stack.is(ModFluids.OIL.get())) {
        @Override
        protected void onContentsChanged() {
            setChanged();
        }
    };

    public OilPumpBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.OIL_PUMP.get(), pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, OilPumpBlockEntity pump) {
        if (level.isClientSide || level.getGameTime() % 20 != 0) {
            return;
        }
        pump.pushThroughPipes(level, pos);
        if (pump.tank.getSpace() >= 1000) {
            pump.suckFromBelow(level, pos);
        }
    }

    private void suckFromBelow(Level level, BlockPos pos) {
        for (int y = pos.getY() - 1; y >= Math.max(level.getMinBuildHeight(), pos.getY() - 64); y--) {
            BlockPos check = new BlockPos(pos.getX(), y, pos.getZ());
            FluidState fluid = level.getFluidState(check);
            if (fluid.is(ModFluids.OIL.get()) && fluid.isSource()) {
                level.setBlock(check, Blocks.AIR.defaultBlockState(), 3);
                tank.fill(new FluidStack(ModFluids.OIL.get(), 1000), IFluidHandler.FluidAction.EXECUTE);
                return;
            }
            String name = level.getBlockState(check).getBlock().builtInRegistryHolder()
                    .key().location().getPath();
            if (!name.endsWith("_pipe") && !level.getBlockState(check).isAir()) {
                return;
            }
        }
    }

    private void pushThroughPipes(Level level, BlockPos pos) {
        if (tank.isEmpty()) {
            return;
        }
        Queue<BlockPos> queue = new ArrayDeque<>();
        Set<BlockPos> seen = new HashSet<>();
        queue.add(pos);
        seen.add(pos);
        while (!queue.isEmpty() && seen.size() < 256) {
            BlockPos current = queue.poll();
            for (Direction dir : Direction.values()) {
                BlockPos next = current.relative(dir);
                if (!seen.add(next)) {
                    continue;
                }
                IFluidHandler handler = level.getCapability(Capabilities.FluidHandler.BLOCK, next, dir.getOpposite());
                if (handler != null && !(level.getBlockEntity(next) instanceof OilPumpBlockEntity)) {
                    int moved = handler.fill(tank.getFluid().copy(), IFluidHandler.FluidAction.EXECUTE);
                    if (moved > 0) {
                        tank.drain(moved, IFluidHandler.FluidAction.EXECUTE);
                        if (tank.isEmpty()) {
                            return;
                        }
                    }
                    continue;
                }
                String name = level.getBlockState(next).getBlock().builtInRegistryHolder()
                        .key().location().getPath();
                if (name.endsWith("_pipe")) {
                    queue.add(next);
                    // Ponta aberta do cano: despeja no espaco cavado (reservatorio).
                    for (Direction out : Direction.values()) {
                        BlockPos drop = next.relative(out);
                        if (level.getBlockState(drop).isAir() && tank.getFluidAmount() >= 1000
                                && !drop.equals(pos)) {
                            level.setBlock(drop,
                                    com.daniboyaf.universecraftbeyond.registry.ModBlocks.OIL.get()
                                            .defaultBlockState(), 3);
                            tank.drain(1000, IFluidHandler.FluidAction.EXECUTE);
                            return;
                        }
                    }
                }
            }
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("tank", tank.writeToNBT(registries, new CompoundTag()));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        tank.readFromNBT(registries, tag.getCompound("tank"));
    }
}
