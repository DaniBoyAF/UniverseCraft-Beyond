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
public class GeneratorBlockEntity extends BlockEntity implements net.minecraft.world.MenuProvider {
    public final net.minecraft.world.inventory.ContainerData data =
            new net.minecraft.world.inventory.ContainerData() {
                @Override public int get(int index) { return index == 0 ? tank.getFluidAmount() : index == 1 ? energy.getEnergyStored() : index == 2 ? lastRate : 0; }
                @Override public void set(int index, int value) { }
                @Override public int getCount() { return 4; }
            };

    @Override public net.minecraft.network.chat.Component getDisplayName() {
        return net.minecraft.network.chat.Component.literal("Gerador a Combustivel");
    }
    @Override public net.minecraft.world.inventory.AbstractContainerMenu createMenu(int id,
            net.minecraft.world.entity.player.Inventory inventory,
            net.minecraft.world.entity.player.Player player) {
        return new com.daniboyaf.universecraftbeyond.menu.InfoMenu(
                com.daniboyaf.universecraftbeyond.registry.ModMenus.GENERATOR.get(), id, inventory, this, data);
    }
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

    public int lastRate = 0;

    public GeneratorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.GENERATOR.get(), pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, GeneratorBlockEntity be) {
        if (level.isClientSide) {
            return;
        }
        be.lastRate = 0;
        // Queima 1mB por tick gerando conforme o combustivel.
        if (!be.tank.isEmpty() && be.energy.getEnergyStored() < be.energy.getMaxEnergyStored()) {
            var fluid = be.tank.getFluid().getFluid();
            int rate = fluid == ModFluids.GASOLINE.get() ? 30
                    : fluid == ModFluids.FUEL.get() ? 40
                    : fluid == ModFluids.DIESEL.get() ? 25 : 10;
            be.tank.drain(1, IFluidHandler.FluidAction.EXECUTE);
            be.energy.receiveEnergy(rate, false);
            be.lastRate = rate * 20;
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
