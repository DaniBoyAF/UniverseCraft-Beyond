package com.daniboyaf.universecraftbeyond.blockentity;

import com.daniboyaf.universecraftbeyond.registry.ModBlockEntities;
import com.daniboyaf.universecraftbeyond.registry.ModItems;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

// Fabricador de circuitos: consome os ingredientes do inventario e fabrica
// wafer basico (2 silicio bruto + redstone + tocha de redstone + diamante) ou
// avancado (wafer basico + ouro + lapis + redstone), em 10 segundos.
public class CircuitFabricatorBlockEntity extends BlockEntity
        implements net.minecraft.world.MenuProvider {
    private int progress = 0;
    private int pending = 0; // 1 basico, 2 avancado
    public final net.neoforged.neoforge.items.ItemStackHandler items =
            new net.neoforged.neoforge.items.ItemStackHandler(6) {
                @Override protected void onContentsChanged(int slot) { setChanged(); }
            };
    public final net.neoforged.neoforge.energy.EnergyStorage energy =
            new net.neoforged.neoforge.energy.EnergyStorage(10000, 1000, 1000);
    public final net.minecraft.world.inventory.ContainerData data =
            new net.minecraft.world.inventory.ContainerData() {
                @Override public int get(int index) {
                    return index == 0 ? progress : index == 1 ? 200 : energy.getEnergyStored();
                }
                @Override public void set(int index, int value) { if (index == 0) progress = value; }
                @Override public int getCount() { return 3; }
            };

    @Override
    public net.minecraft.network.chat.Component getDisplayName() {
        return net.minecraft.network.chat.Component.literal("Fabricador de Circuitos");
    }

    @Override
    public net.minecraft.world.inventory.AbstractContainerMenu createMenu(int id,
            net.minecraft.world.entity.player.Inventory inventory,
            net.minecraft.world.entity.player.Player player) {
        return new com.daniboyaf.universecraftbeyond.menu.FabricatorMenu(id, inventory, this, data);
    }

    public CircuitFabricatorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CIRCUIT_FABRICATOR.get(), pos, state);
    }

    public boolean busy() {
        return pending != 0;
    }

    private static boolean take(Player player, Item item, int count) {
        int found = 0;
        for (ItemStack stack : player.getInventory().items) {
            if (stack.is(item)) {
                found += stack.getCount();
            }
        }
        if (found < count) {
            return false;
        }
        int left = count;
        for (ItemStack stack : player.getInventory().items) {
            if (stack.is(item) && left > 0) {
                int use = Math.min(left, stack.getCount());
                stack.shrink(use);
                left -= use;
            }
        }
        return true;
    }

    private static boolean has(Player player, Item item, int count) {
        int found = 0;
        for (ItemStack stack : player.getInventory().items) {
            if (stack.is(item)) {
                found += stack.getCount();
            }
        }
        return found >= count;
    }

    public String start(Player player, boolean advanced) {
        if (busy()) {
            return "Fabricando... espera terminar.";
        }
        if (advanced) {
            if (!has(player, ModItems.BASIC_WAFER.get(), 1) || !has(player, Items.GOLD_INGOT, 1)
                    || !has(player, Items.LAPIS_LAZULI, 2) || !has(player, Items.REDSTONE, 1)) {
                return "Avancado precisa: 1 wafer basico + 1 ouro + 2 lapis + 1 redstone.";
            }
            take(player, ModItems.BASIC_WAFER.get(), 1);
            take(player, Items.GOLD_INGOT, 1);
            take(player, Items.LAPIS_LAZULI, 2);
            take(player, Items.REDSTONE, 1);
            pending = 2;
        } else {
            if (!has(player, ModItems.RAW_SILICON.get(), 2) || !has(player, Items.REDSTONE, 1)
                    || !has(player, Items.REDSTONE_TORCH, 1) || !has(player, Items.DIAMOND, 1)) {
                return "Basico precisa: 2 silicio bruto + 1 redstone + 1 tocha de redstone + 1 diamante.";
            }
            take(player, ModItems.RAW_SILICON.get(), 2);
            take(player, Items.REDSTONE, 1);
            take(player, Items.REDSTONE_TORCH, 1);
            take(player, Items.DIAMOND, 1);
            pending = 1;
        }
        progress = 0;
        setChanged();
        return "Fabricando wafer " + (advanced ? "avancado" : "basico") + "... 10s";
    }

    private boolean consumeFromSlots(Item item, int count) {
        int found = 0;
        for (int i = 0; i < 5; i++) {
            if (be0(items.getStackInSlot(i), item)) found += items.getStackInSlot(i).getCount();
        }
        if (found < count) return false;
        int left = count;
        for (int i = 0; i < 5 && left > 0; i++) {
            ItemStack stack = items.getStackInSlot(i);
            if (stack.is(item)) {
                int use = Math.min(left, stack.getCount());
                items.extractItem(i, use, false);
                left -= use;
            }
        }
        return true;
    }

    private static boolean be0(ItemStack stack, Item item) { return stack.is(item); }

    private int countInSlots(Item item) {
        int found = 0;
        for (int i = 0; i < 5; i++) {
            if (items.getStackInSlot(i).is(item)) found += items.getStackInSlot(i).getCount();
        }
        return found;
    }

    public static void tick(Level level, BlockPos pos, BlockState state, CircuitFabricatorBlockEntity be) {
        if (level.isClientSide) {
            return;
        }
        if (be.pending == 0 && be.items.getStackInSlot(5).isEmpty()) {
            if (be.countInSlots(ModItems.RAW_SILICON.get()) >= 2 && be.countInSlots(Items.REDSTONE) >= 1
                    && be.countInSlots(Items.REDSTONE_TORCH) >= 1 && be.countInSlots(Items.DIAMOND) >= 1) {
                be.consumeFromSlots(ModItems.RAW_SILICON.get(), 2);
                be.consumeFromSlots(Items.REDSTONE, 1);
                be.consumeFromSlots(Items.REDSTONE_TORCH, 1);
                be.consumeFromSlots(Items.DIAMOND, 1);
                be.pending = 1;
                be.progress = 0;
            } else if (be.countInSlots(ModItems.BASIC_WAFER.get()) >= 1 && be.countInSlots(Items.GOLD_INGOT) >= 1
                    && be.countInSlots(Items.LAPIS_LAZULI) >= 2 && be.countInSlots(Items.REDSTONE) >= 1) {
                be.consumeFromSlots(ModItems.BASIC_WAFER.get(), 1);
                be.consumeFromSlots(Items.GOLD_INGOT, 1);
                be.consumeFromSlots(Items.LAPIS_LAZULI, 2);
                be.consumeFromSlots(Items.REDSTONE, 1);
                be.pending = 2;
                be.progress = 0;
            }
        }
        // Puxa energia de gerador/painel encostado.
        for (net.minecraft.core.Direction dir : net.minecraft.core.Direction.values()) {
            var storage = level.getCapability(
                    net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage.BLOCK,
                    pos.relative(dir), dir.getOpposite());
            if (storage != null) {
                int moved = storage.extractEnergy(100, true);
                if (moved > 0) {
                    be.energy.receiveEnergy(storage.extractEnergy(moved, false), false);
                }
            }
        }
        if (be.pending == 0) {
            return;
        }
        if (be.energy.extractEnergy(5, true) < 5) {
            return; // sem energia, pausa igual ao Galacticraft
        }
        be.energy.extractEnergy(5, false);
        if (++be.progress >= 200) {
            Item result = be.pending == 1 ? ModItems.BASIC_WAFER.get() : ModItems.ADVANCED_WAFER.get();
            be.pending = 0;
            be.progress = 0;
            be.items.insertItem(5, new ItemStack(result), false);
            be.setChanged();
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("items", items.serializeNBT(registries));
        tag.put("energy", energy.serializeNBT(registries));
        tag.putInt("pending", pending);
        tag.putInt("progress", progress);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        items.deserializeNBT(registries, tag.getCompound("items"));
        energy.deserializeNBT(registries, tag.get("energy"));
        pending = tag.getInt("pending");
        progress = tag.getInt("progress");
    }
}
