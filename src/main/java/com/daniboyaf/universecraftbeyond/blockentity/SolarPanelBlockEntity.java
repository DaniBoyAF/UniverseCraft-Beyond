package com.daniboyaf.universecraftbeyond.blockentity;

import com.daniboyaf.universecraftbeyond.registry.ModBlockEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.EnergyStorage;

// Painel solar avancado: gera de dia com ceu aberto, mais perto do meio-dia.
// Bateria interna de 25.000 gJ.
public class SolarPanelBlockEntity extends BlockEntity implements net.minecraft.world.MenuProvider {
    public final net.minecraft.world.inventory.ContainerData data =
            new net.minecraft.world.inventory.ContainerData() {
                @Override public int get(int index) {
                    return index == 0 ? energy.getEnergyStored() : index == 1 ? lastRate : angleDegrees();
                }
                @Override public void set(int index, int value) { }
                @Override public int getCount() { return 3; }
            };

    public int angleDegrees() {
        if (level == null) return 0;
        long time = level.getDayTime() % 24000L;
        return (int) (time * 180 / 12000) - 90;
    }

    @Override
    public net.minecraft.network.chat.Component getDisplayName() {
        return net.minecraft.network.chat.Component.literal("Painel Solar Avancado");
    }

    @Override
    public net.minecraft.world.inventory.AbstractContainerMenu createMenu(int id,
            net.minecraft.world.entity.player.Inventory inventory,
            net.minecraft.world.entity.player.Player player) {
        return new com.daniboyaf.universecraftbeyond.menu.SolarMenu(id, inventory, this, data);
    }
    public final EnergyStorage energy = new EnergyStorage(25000, 1000, 1000) {
        @Override public int extractEnergy(int maxExtract, boolean simulate) {
            int extracted = super.extractEnergy(maxExtract, simulate);
            if (!simulate && extracted > 0) {
                setChanged();
            }
            return extracted;
        }
    };
    public int lastRate = 0;

    public SolarPanelBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SOLAR_PANEL.get(), pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, SolarPanelBlockEntity be) {
        if (level.isClientSide) {
            return;
        }
        be.lastRate = 0;
        if (!level.isDay() || level.isRaining() || !level.canSeeSky(pos.above())) {
            return;
        }
        long time = level.getDayTime() % 24000L;
        double sun = Math.sin(Math.PI * time / 12000.0); // 0 amanhecer, 1 meio-dia
        int rate = (int) Math.max(0, 440 * sun / 20); // por tick, pico ~22
        if (rate > 0) {
            be.energy.receiveEnergy(rate, false);
            be.lastRate = rate * 20;
            be.setChanged();
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("energy", energy.serializeNBT(registries));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        energy.deserializeNBT(registries, tag.get("energy"));
    }
}
