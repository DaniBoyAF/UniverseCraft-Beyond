package com.daniboyaf.universecraftbeyond.blockentity;

import com.daniboyaf.universecraftbeyond.registry.ModBlockEntities;
import com.daniboyaf.universecraftbeyond.registry.ModFluids;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

// Coletor de gases atmosfericos: no Overworld captura oxigenio e nitrogenio
// do ar, gastando energia do gerador/painel encostado. Empurra pros tanques
// vizinhos. Em outros planetas a composicao muda (depois).
public class GasCollectorBlockEntity extends BlockEntity {
    public final FluidTank oxygen = new FluidTank(8000,
            s -> s.is(ModFluids.OXYGEN.get())) {
        @Override protected void onContentsChanged() { setChanged(); }
    };
    public final FluidTank nitrogen = new FluidTank(8000,
            s -> s.is(ModFluids.NITROGEN.get())) {
        @Override protected void onContentsChanged() { setChanged(); }
    };
    public boolean running = false;

    public GasCollectorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.GAS_COLLECTOR.get(), pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, GasCollectorBlockEntity be) {
        if (level.isClientSide || level.getGameTime() % 20 != 0) {
            return;
        }
        be.running = false;
        // Precisa de ar livre em cima e energia encostada.
        if (!level.getBlockState(pos.above()).isAir()) {
            return;
        }
        for (Direction dir : Direction.values()) {
            IEnergyStorage storage = level.getCapability(Capabilities.EnergyStorage.BLOCK,
                    pos.relative(dir), dir.getOpposite());
            if (storage != null && storage.extractEnergy(20, true) >= 20) {
                storage.extractEnergy(20, false);
                be.oxygen.fill(new FluidStack(ModFluids.OXYGEN.get(), 780), IFluidHandler.FluidAction.EXECUTE);
                be.nitrogen.fill(new FluidStack(ModFluids.NITROGEN.get(), 210), IFluidHandler.FluidAction.EXECUTE);
                be.running = true;
                break;
            }
        }
        // Empurra pros tanques vizinhos.
        for (Direction dir : Direction.values()) {
            IFluidHandler handler = level.getCapability(Capabilities.FluidHandler.BLOCK,
                    pos.relative(dir), dir.getOpposite());
            if (handler != null) {
                var moved = net.neoforged.neoforge.fluids.FluidUtil.tryFluidTransfer(
                        handler, be.oxygen, 1000, true);
                if (moved.isEmpty()) {
                    net.neoforged.neoforge.fluids.FluidUtil.tryFluidTransfer(
                            handler, be.nitrogen, 1000, true);
                }
            }
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("oxygen", oxygen.writeToNBT(registries, new CompoundTag()));
        tag.put("nitrogen", nitrogen.writeToNBT(registries, new CompoundTag()));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        oxygen.readFromNBT(registries, tag.getCompound("oxygen"));
        nitrogen.readFromNBT(registries, tag.getCompound("nitrogen"));
    }
}
