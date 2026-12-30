package com.daniboyaf.universecraftbeyond.menu;

import com.daniboyaf.universecraftbeyond.blockentity.CircuitFabricatorBlockEntity;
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
import net.neoforged.neoforge.items.SlotItemHandler;

public class FabricatorMenu extends AbstractContainerMenu {
    public final CircuitFabricatorBlockEntity blockEntity;
    public final ContainerData data;
    private final ContainerLevelAccess access;

    public FabricatorMenu(int id, Inventory inventory, RegistryFriendlyByteBuf buf) {
        this(id, inventory,
                (CircuitFabricatorBlockEntity) inventory.player.level().getBlockEntity(buf.readBlockPos()),
                new SimpleContainerData(3));
    }

    public FabricatorMenu(int id, Inventory inventory, CircuitFabricatorBlockEntity be, ContainerData data) {
        super(ModMenus.FABRICATOR.get(), id);
        this.blockEntity = be;
        this.data = data;
        this.access = ContainerLevelAccess.create(be.getLevel(), be.getBlockPos());
        // Layout igual a imagem: diamante topo-esquerda, silicios no meio
        // empilhados, redstone a direita, tocha topo-direita, saida a direita.
        addSlot(new SlotItemHandler(be.items, 0, 14, 20));
        addSlot(new SlotItemHandler(be.items, 1, 80, 44));
        addSlot(new SlotItemHandler(be.items, 2, 80, 64));
        addSlot(new SlotItemHandler(be.items, 3, 118, 44));
        addSlot(new SlotItemHandler(be.items, 4, 150, 20));
        addSlot(new SlotItemHandler(be.items, 5, 150, 84) {
            @Override public boolean mayPlace(ItemStack stack) { return false; }
        });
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

    public int progress() { return data.get(0); }
    public int maxProgress() { return Math.max(1, data.get(1)); }
    public int energy() { return data.get(2); }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (slot.hasItem()) {
            ItemStack stack = slot.getItem();
            result = stack.copy();
            if (index < 6) {
                if (!moveItemStackTo(stack, 6, 42, true)) return ItemStack.EMPTY;
            } else if (!moveItemStackTo(stack, 0, 5, false)) {
                return ItemStack.EMPTY;
            }
            if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
            else slot.setChanged();
        }
        return result;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(access, player, ModBlocks.CIRCUIT_FABRICATOR.get());
    }
}
