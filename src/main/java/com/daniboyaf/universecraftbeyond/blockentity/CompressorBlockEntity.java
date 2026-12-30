package com.daniboyaf.universecraftbeyond.blockentity;

import com.daniboyaf.universecraftbeyond.menu.CompressorMenu;
import com.daniboyaf.universecraftbeyond.registry.ModBlockEntities;
import com.daniboyaf.universecraftbeyond.registry.ModItems;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;

// Compressor igual Galacticraft: 2 lingotes viram 1 metal comprimido.
public class CompressorBlockEntity extends BlockEntity implements MenuProvider {
    public final ItemStackHandler items = new ItemStackHandler(2) {
        @Override protected void onContentsChanged(int slot) { setChanged(); }
    };
    public int progress = 0;
    public final ContainerData data = new ContainerData() {
        @Override public int get(int index) { return index == 0 ? progress : 100; }
        @Override public void set(int index, int value) { if (index == 0) progress = value; }
        @Override public int getCount() { return 2; }
    };

    public CompressorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.COMPRESSOR.get(), pos, state);
    }

    private static Item compressedFor(Item input) {
        if (input == ModItems.STEEL_INGOT.get()) return ModItems.COMPRESSED_STEEL.get();
        if (input == ModItems.ALUMINUM_INGOT.get()) return ModItems.COMPRESSED_ALUMINUM.get();
        if (input == Items.COPPER_INGOT) return ModItems.COMPRESSED_COPPER.get();
        if (input == ModItems.TIN_INGOT.get()) return ModItems.COMPRESSED_TIN.get();
        if (input == ModItems.TITANIUM_INGOT.get()) return ModItems.COMPRESSED_TITANIUM.get();
        if (input == ModItems.BRONZE_INGOT.get()) return ModItems.COMPRESSED_BRONZE.get();
        if (input == Items.IRON_INGOT) return ModItems.COMPRESSED_IRON.get();
        return null;
    }

    public static void tick(Level level, BlockPos pos, BlockState state, CompressorBlockEntity be) {
        ItemStack input = be.items.getStackInSlot(0);
        Item result = input.isEmpty() ? null : compressedFor(input.getItem());
        ItemStack output = be.items.getStackInSlot(1);
        boolean canRun = result != null && input.getCount() >= 2
                && (output.isEmpty() || (output.is(result) && output.getCount() < 64));
        if (!canRun) {
            be.progress = 0;
            return;
        }
        be.progress++;
        if (be.progress >= 100) {
            be.progress = 0;
            input.shrink(2);
            if (output.isEmpty()) {
                be.items.setStackInSlot(1, new ItemStack(result));
            } else {
                output.grow(1);
            }
            be.setChanged();
        }
    }

    @Override public Component getDisplayName() { return Component.literal("Compressor"); }
    @Override public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new CompressorMenu(id, inventory, this, data);
    }
    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("items", items.serializeNBT(registries));
    }
    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        items.deserializeNBT(registries, tag.getCompound("items"));
    }
}
