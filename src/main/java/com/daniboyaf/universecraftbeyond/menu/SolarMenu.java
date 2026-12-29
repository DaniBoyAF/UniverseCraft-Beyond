package com.daniboyaf.universecraftbeyond.menu;

import com.daniboyaf.universecraftbeyond.blockentity.SolarPanelBlockEntity;
import com.daniboyaf.universecraftbeyond.registry.ModBlocks;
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

public class SolarMenu extends AbstractContainerMenu {
    public final SolarPanelBlockEntity blockEntity;
    public final ContainerData data;
    private final ContainerLevelAccess access;

    public SolarMenu(int id, Inventory inventory, RegistryFriendlyByteBuf buf) {
        this(id, inventory,
                (SolarPanelBlockEntity) inventory.player.level().getBlockEntity(buf.readBlockPos()),
                new SimpleContainerData(3));
    }

    public SolarMenu(int id, Inventory inventory, SolarPanelBlockEntity be, ContainerData data) {
        super(ModMenus.SOLAR.get(), id);
        this.blockEntity = be;
        this.data = data;
        this.access = ContainerLevelAccess.create(be.getLevel(), be.getBlockPos());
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

    public int energy() { return data.get(0); }
    public int rate() { return data.get(1); }
    public int angle() { return data.get(2); }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(access, player, ModBlocks.SOLAR_PANEL.get());
    }
}
