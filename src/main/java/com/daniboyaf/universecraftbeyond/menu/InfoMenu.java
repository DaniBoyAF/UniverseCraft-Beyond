package com.daniboyaf.universecraftbeyond.menu;

import com.daniboyaf.universecraftbeyond.registry.ModMenus;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;

// Menu de informacao das maquinas (aquecedores e gerador), igual as imagens.
public class InfoMenu extends AbstractContainerMenu {
    public final ContainerData data;
    private final ContainerLevelAccess access;
    private final Block block;

    public static InfoMenu heater(int id, Inventory inv, RegistryFriendlyByteBuf buf) {
        return new InfoMenu(ModMenus.HEATER.get(), id, inv, buf);
    }
    public static InfoMenu industrial(int id, Inventory inv, RegistryFriendlyByteBuf buf) {
        return new InfoMenu(ModMenus.INDUSTRIAL_HEATER.get(), id, inv, buf);
    }
    public static InfoMenu generator(int id, Inventory inv, RegistryFriendlyByteBuf buf) {
        return new InfoMenu(ModMenus.GENERATOR.get(), id, inv, buf);
    }

    private InfoMenu(MenuType<?> type, int id, Inventory inventory, RegistryFriendlyByteBuf buf) {
        this(type, id, inventory,
                inventory.player.level().getBlockEntity(buf.readBlockPos()), new SimpleContainerData(4));
    }

    public InfoMenu(MenuType<?> type, int id, Inventory inventory, BlockEntity be, ContainerData data) {
        super(type, id);
        this.data = data;
        this.block = be.getBlockState().getBlock();
        this.access = ContainerLevelAccess.create(be.getLevel(), be.getBlockPos());
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(inventory, col + row * 9 + 9, 8 + col * 18, 118 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(inventory, col, 8 + col * 18, 176));
        }
        addDataSlots(data);
    }

    @Override public ItemStack quickMoveStack(Player player, int index) { return ItemStack.EMPTY; }
    @Override public boolean stillValid(Player player) { return stillValid(access, player, block); }
}
