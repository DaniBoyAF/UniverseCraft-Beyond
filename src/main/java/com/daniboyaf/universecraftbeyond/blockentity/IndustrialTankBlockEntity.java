package com.daniboyaf.universecraftbeyond.blockentity;

import com.daniboyaf.universecraftbeyond.registry.ModBlockEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

// Tanques industriais: basico 16.000mB, gas pressurizado 38.000mB,
// criogenico 64.000mB. Capacidade pelo nome do bloco.
public class IndustrialTankBlockEntity extends BlockEntity {
    public final FluidTank tank;

    public IndustrialTankBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.INDUSTRIAL_TANK.get(), pos, state);
        String name = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        int capacity = name.equals("cryogenic_tank") ? 64000
                : name.equals("gas_tank") ? 38000 : 16000;
        this.tank = new FluidTank(capacity) {
            @Override protected void onContentsChanged() { setChanged(); }
        };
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
