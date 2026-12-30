package com.daniboyaf.universecraftbeyond.blockentity;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Queue;
import java.util.Set;

import com.daniboyaf.universecraftbeyond.registry.ModBlockEntities;
import com.daniboyaf.universecraftbeyond.util.Temperature;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;

// Aquecedor industrial: area selada ate 33x33x33, gasta menos que o comum
// em relacao ao tamanho e aguenta ate -2000C, com teto de 2000 de energia
// a cada 5 minutos no frio extremo.
public class IndustrialHeaterBlockEntity extends BlockEntity implements net.minecraft.world.MenuProvider {
    public final net.minecraft.world.inventory.ContainerData data =
            new net.minecraft.world.inventory.ContainerData() {
                @Override public int get(int index) { int ambient = level == null ? 24 : com.daniboyaf.universecraftbeyond.util.Temperature.of(level, worldPosition.above(17)); return index == 0 ? (sealed ? 1 : 0) : index == 1 ? ambient : index == 2 ? consumptionPer5Min(ambient) : (running ? 1 : 0); }
                @Override public void set(int index, int value) { }
                @Override public int getCount() { return 4; }
            };

    @Override public net.minecraft.network.chat.Component getDisplayName() {
        return net.minecraft.network.chat.Component.literal("Aquecedor Industrial");
    }
    @Override public net.minecraft.world.inventory.AbstractContainerMenu createMenu(int id,
            net.minecraft.world.entity.player.Inventory inventory,
            net.minecraft.world.entity.player.Player player) {
        return new com.daniboyaf.universecraftbeyond.menu.InfoMenu(
                com.daniboyaf.universecraftbeyond.registry.ModMenus.INDUSTRIAL_HEATER.get(), id, inventory, this, data);
    }
    public boolean sealed = false;
    public boolean running = false;
    private double accumulator = 0;

    public IndustrialHeaterBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.INDUSTRIAL_HEATER.get(), pos, state);
    }

    public static int consumptionPer5Min(int ambientTemp) {
        if (ambientTemp >= 24) {
            return 0;
        }
        int diff = 24 - Math.max(ambientTemp, -2000);
        return Math.min(2000, diff * 2000 / 2024);
    }

    public boolean checkSealed(Level level, BlockPos pos) {
        Queue<BlockPos> queue = new ArrayDeque<>();
        Set<BlockPos> seen = new HashSet<>();
        queue.add(pos);
        seen.add(pos);
        while (!queue.isEmpty()) {
            if (seen.size() > 35937) {
                return false;
            }
            BlockPos current = queue.poll();
            for (Direction dir : Direction.values()) {
                BlockPos next = current.relative(dir);
                if (Math.abs(next.getX() - pos.getX()) > 16 || Math.abs(next.getY() - pos.getY()) > 16
                        || Math.abs(next.getZ() - pos.getZ()) > 16) {
                    return false;
                }
                if (seen.add(next) && level.getBlockState(next).isAir()) {
                    queue.add(next);
                }
            }
        }
        return true;
    }

    public static void tick(Level level, BlockPos pos, BlockState state, IndustrialHeaterBlockEntity be) {
        if (level.isClientSide || level.getGameTime() % 100 != 0) {
            return;
        }
        be.sealed = be.checkSealed(level, pos);
        int ambient = Temperature.of(level, pos.above(17));
        int per5Min = consumptionPer5Min(ambient);
        be.running = false;
        if (!be.sealed || per5Min == 0) {
            return;
        }
        be.accumulator += per5Min / 60.0; // roda a cada 5s; 60 vezes em 5 min
        int needed = (int) be.accumulator;
        if (needed <= 0) {
            be.running = true;
            return;
        }
        for (Direction dir : Direction.values()) {
            IEnergyStorage storage = level.getCapability(Capabilities.EnergyStorage.BLOCK,
                    pos.relative(dir), dir.getOpposite());
            if (storage != null && storage.extractEnergy(needed, true) >= needed) {
                storage.extractEnergy(needed, false);
                be.accumulator -= needed;
                be.running = true;
                for (BlockPos around : BlockPos.betweenClosed(pos.offset(-5, -1, -5), pos.offset(5, 5, 5))) {
                    var s = level.getBlockState(around);
                    if (s.is(Blocks.SNOW) || s.is(Blocks.SNOW_BLOCK)) {
                        level.setBlock(around, Blocks.AIR.defaultBlockState(), 3);
                    } else if (s.is(Blocks.ICE)) {
                        level.setBlock(around, Blocks.WATER.defaultBlockState(), 3);
                    }
                }
                return;
            }
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putDouble("accumulator", accumulator);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        accumulator = tag.getDouble("accumulator");
    }
}
