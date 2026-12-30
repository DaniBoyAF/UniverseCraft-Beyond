package com.daniboyaf.universecraftbeyond.menu;

import com.daniboyaf.universecraftbeyond.blockentity.GasLiquefierBlockEntity;
import com.daniboyaf.universecraftbeyond.registry.ModMenus;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.SlotItemHandler;

public class GasLiquefierMenu extends AbstractContainerMenu {
    public final ContainerData data;
    private final ContainerLevelAccess access;
    private final GasLiquefierBlockEntity be;

    public GasLiquefierMenu(int id, Inventory inventory, RegistryFriendlyByteBuf buf) {
        this(id, inventory,
                (GasLiquefierBlockEntity) inventory.player.level().getBlockEntity(buf.readBlockPos()),
                new SimpleContainerData(2));
    }

    public GasLiquefierMenu(int id, Inventory inventory, GasLiquefierBlockEntity be, ContainerData data) {
        super(ModMenus.GAS_LIQUEFIER.get(), id);
        this.be = be;
        this.data = data;
        this.access = ContainerLevelAccess.create(be.getLevel(), be.getBlockPos());
        addSlot(new SlotItemHandler(be.items, 0, 44, 62));
        addSlot(new SlotItemHandler(be.items, 1, 134, 62) {
            @Override public boolean mayPlace(ItemStack stack) { return false; }
        });
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(inventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(inventory, col, 8 + col * 18, 142));
        }
        addDataSlots(data);
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (id == 0) {
            be.startProcess();
            return true;
        }
        return false;
    }

    @Override public ItemStack quickMoveStack(Player player, int index) { return ItemStack.EMPTY; }
    @Override public boolean stillValid(Player player) {
        return stillValid(access, player, be.getBlockState().getBlock());
    }
}
