package com.daniboyaf.universecraftbeyond.blockentity;

import com.daniboyaf.universecraftbeyond.registry.ModBlockEntities;
import com.daniboyaf.universecraftbeyond.registry.ModFluids;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

// Decantador: separa 1 balde de petroleo em 400mB combustivel + 300mB diesel
// + 2 plasticos, a cada 10 segundos.
public class DecanterBlockEntity extends BlockEntity {
    public final FluidTank oilTank = new FluidTank(8000, s -> s.is(ModFluids.OIL.get())) {
        @Override protected void onContentsChanged() { setChanged(); }
    };
    public final FluidTank fuelTank = new FluidTank(8000, s -> s.is(ModFluids.FUEL.get())) {
        @Override protected void onContentsChanged() { setChanged(); }
    };
    public final FluidTank gasolineTank = new FluidTank(8000, s -> s.is(ModFluids.GASOLINE.get())) {
        @Override protected void onContentsChanged() { setChanged(); }
    };
    public final FluidTank dieselTank = new FluidTank(8000, s -> s.is(ModFluids.DIESEL.get())) {
        @Override protected void onContentsChanged() { setChanged(); }
    };
    public int plastic = 0;
    public int asphalt = 0;
    public int lpg = 0;
    private int progress = 0;

    // Altura da torre: coluna oca cercada de cobre/concreto/tijolo acima da base.
    public int towerHeight(Level level) {
        int height = 0;
        for (int y = 1; y <= 12; y++) {
            BlockPos center = worldPosition.above(y);
            var centerState = level.getBlockState(center);
            if (!centerState.isAir() && !centerState.is(net.minecraft.world.level.block.Blocks.GLASS)) {
                break;
            }
            boolean sealed = true;
            for (var dir : new net.minecraft.core.Direction[]{
                    net.minecraft.core.Direction.NORTH, net.minecraft.core.Direction.SOUTH,
                    net.minecraft.core.Direction.EAST, net.minecraft.core.Direction.WEST}) {
                var wall = level.getBlockState(center.relative(dir));
                String name = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(wall.getBlock()).getPath();
                if (!(name.contains("copper") || name.contains("concrete") || name.contains("brick"))) {
                    sealed = false;
                    break;
                }
            }
            if (!sealed) {
                break;
            }
            height = y;
        }
        return height;
    }

    // Calor na base: fogo, lava, magma, fogueira ou fornalha acesa embaixo.
    public boolean heated(Level level) {
        var below = level.getBlockState(worldPosition.below());
        return below.is(net.minecraft.world.level.block.Blocks.FIRE)
                || below.is(net.minecraft.world.level.block.Blocks.SOUL_FIRE)
                || below.is(net.minecraft.world.level.block.Blocks.LAVA)
                || below.is(net.minecraft.world.level.block.Blocks.MAGMA_BLOCK)
                || below.is(net.minecraft.world.level.block.Blocks.CAMPFIRE)
                || below.is(net.minecraft.world.level.block.Blocks.SOUL_CAMPFIRE);
    }

    public DecanterBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.DECANTER.get(), pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, DecanterBlockEntity be) {
        if (level.isClientSide) {
            return;
        }
        int height = be.towerHeight(level);
        if (be.oilTank.getFluidAmount() >= 1000 && height >= 2 && be.heated(level)
                && be.fuelTank.getSpace() >= 250 && be.dieselTank.getSpace() >= 250
                && be.gasolineTank.getSpace() >= 250) {
            if (++be.progress >= 200) {
                be.progress = 0;
                be.oilTank.drain(1000, IFluidHandler.FluidAction.EXECUTE);
                // Fundo quente: asfalto + diesel. Subindo e esfriando: querosene,
                // gasolina e no topo o gas (LPG), conforme a altura da torre.
                be.asphalt += 1;
                be.dieselTank.fill(new FluidStack(ModFluids.DIESEL.get(), 250), IFluidHandler.FluidAction.EXECUTE);
                if (height >= 4) {
                    be.fuelTank.fill(new FluidStack(ModFluids.FUEL.get(), 250), IFluidHandler.FluidAction.EXECUTE);
                }
                if (height >= 6) {
                    be.gasolineTank.fill(new FluidStack(ModFluids.GASOLINE.get(), 250), IFluidHandler.FluidAction.EXECUTE);
                }
                if (height >= 8) {
                    be.lpg += 1;
                }
                be.setChanged();
            }
        } else {
            be.progress = 0;
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("oil", oilTank.writeToNBT(registries, new CompoundTag()));
        tag.put("fuel", fuelTank.writeToNBT(registries, new CompoundTag()));
        tag.put("diesel", dieselTank.writeToNBT(registries, new CompoundTag()));
        tag.putInt("plastic", plastic);
        tag.putInt("asphalt", asphalt);
        tag.putInt("lpg", lpg);
        tag.put("gasoline", gasolineTank.writeToNBT(registries, new CompoundTag()));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        oilTank.readFromNBT(registries, tag.getCompound("oil"));
        fuelTank.readFromNBT(registries, tag.getCompound("fuel"));
        dieselTank.readFromNBT(registries, tag.getCompound("diesel"));
        plastic = tag.getInt("plastic");
        asphalt = tag.getInt("asphalt");
        lpg = tag.getInt("lpg");
        gasolineTank.readFromNBT(registries, tag.getCompound("gasoline"));
    }
}
