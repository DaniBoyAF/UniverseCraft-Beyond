package com.daniboyaf.universecraftbeyond.blockentity;

import com.daniboyaf.universecraftbeyond.registry.ModBlockEntities;
import com.daniboyaf.universecraftbeyond.registry.ModFluids;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.EnergyStorage;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

// Gerador a combustivel: queima gasolina/querosene/diesel/petroleo e gera
// energia (gJ). Tanque de 16 baldes, bateria interna de 500.000.
public class GeneratorBlockEntity extends BlockEntity {
    public final FluidTank tank = new FluidTank(16000,
            s -> s.is(ModFluids.GASOLINE.get()) || s.is(ModFluids.FUEL.get())
                    || s.is(ModFluids.DIESEL.get()) || s.is(ModFluids.OIL.get())) {
        @Override protected void onContentsChanged() { setChanged(); }
    };
    public final EnergyStorage energy = new EnergyStorage(500000, 1000, 1000) {
        @Override public int extractEnergy(int maxExtract, boolean simulate) {
            int extracted = super.extractEnergy(maxExtract, simulate);
            if (!simulate && extracted > 0) {
                setChanged();
            }
            return extracted;
        }
    };

    public GeneratorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.GENERATOR.get(), pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, GeneratorBlockEntity be) {
        if (level.isClientSide) {
            return;
        }
        // Queima 1mB por tick gerando conforme o combustivel.
        if (!be.tank.isEmpty() && be.energy.getEnergyStored() < be.energy.getMaxEnergyStored()) {
            var fluid = be.tank.getFluid().getFluid();
            int rate = fluid == ModFluids.GASOLINE.get() ? 30
                    : fluid == ModFluids.FUEL.get() ? 40
                    : fluid == ModFluids.DIESEL.get() ? 25 : 10;
            be.tank.drain(1, IFluidHandler.FluidAction.EXECUTE);
            be.energy.receiveEnergy(rate, false);
            be.setChanged();
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("tank", tank.writeToNBT(registries, new CompoundTag()));
        tag.put("energy", energy.serializeNBT(registries));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        tank.readFromNBT(registries, tag.getCompound("tank"));
        energy.deserializeNBT(registries, tag.get("energy"));
    }
}
