package com.daniboyaf.universecraftbeyond.blockentity;

import com.daniboyaf.universecraftbeyond.registry.ModBlockEntities;
import com.daniboyaf.universecraftbeyond.registry.ModFluids;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

// Tanque de petroleo: guarda 16 baldes.
public class OilTankBlockEntity extends BlockEntity {
    public final FluidTank tank = new FluidTank(16000,
            stack -> stack.is(ModFluids.OIL.get())) {
        @Override
        protected void onContentsChanged() {
            setChanged();
        }
    };

    public OilTankBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.OIL_TANK.get(), pos, state);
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
