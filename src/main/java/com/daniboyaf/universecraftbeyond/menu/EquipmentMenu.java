package com.daniboyaf.universecraftbeyond.menu;

import com.daniboyaf.universecraftbeyond.registry.ModItems;
import com.daniboyaf.universecraftbeyond.registry.ModMenus;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

// Menu de equipamentos estilo Galacticraft: 2 slots extras
// (mascara de oxigenio + equipamento/paraquedas), salvos no jogador.
public class EquipmentMenu extends AbstractContainerMenu {
    public final SimpleContainer equipment = new SimpleContainer(6);
    private final Player player;

    public EquipmentMenu(int id, Inventory inventory, RegistryFriendlyByteBuf buf) {
        this(id, inventory);
    }

    public EquipmentMenu(int id, Inventory inventory) {
        super(ModMenus.EQUIPMENT.get(), id);
        this.player = inventory.player;
        load();
        addSlot(new Slot(equipment, 0, 44, 35) {
            @Override public boolean mayPlace(ItemStack stack) {
                return stack.is(ModItems.OXYGEN_MASK.get());
            }
        });
        addSlot(new Slot(equipment, 1, 116, 35) {
            @Override public boolean mayPlace(ItemStack stack) {
                return stack.is(ModItems.OXYGEN_GEAR.get()) || stack.is(ModItems.PARACHUTE.get());
            }
        });
        // Slots do forro termico (igual Galacticraft): capacete/peitoral/calca/botas
        net.minecraft.world.item.Item[][] padding = {
            {ModItems.THERMAL_HELMET.get(), ModItems.ISOTHERMAL_HELMET.get(), ModItems.THERMAL3_HELMET.get()},
            {ModItems.THERMAL_CHESTPLATE.get(), ModItems.ISOTHERMAL_CHESTPLATE.get(), ModItems.THERMAL3_CHESTPLATE.get()},
            {ModItems.THERMAL_LEGGINGS.get(), ModItems.ISOTHERMAL_LEGGINGS.get(), ModItems.THERMAL3_LEGGINGS.get()},
            {ModItems.THERMAL_BOOTS.get(), ModItems.ISOTHERMAL_BOOTS.get(), ModItems.THERMAL3_BOOTS.get()}};
        for (int i = 0; i < 4; i++) {
            final int idx = i;
            addSlot(new Slot(equipment, 2 + i, 26 + i * 36, 58) {
                @Override public boolean mayPlace(ItemStack stack) {
                    for (net.minecraft.world.item.Item item : padding[idx]) {
                        if (stack.is(item)) return true;
                    }
                    return false;
                }
            });
        }
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(inventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(inventory, col, 8 + col * 18, 142));
        }
    }

    private void load() {
        CompoundTag tag = player.getPersistentData().getCompound("universecraft_equipment");
        if (tag.contains("mask")) {
            equipment.setItem(0, ItemStack.parseOptional(player.registryAccess(), tag.getCompound("mask")));
        }
        if (tag.contains("gear")) {
            equipment.setItem(1, ItemStack.parseOptional(player.registryAccess(), tag.getCompound("gear")));
        }
        for (int i = 0; i < 4; i++) {
            if (tag.contains("pad" + i)) {
                equipment.setItem(2 + i, ItemStack.parseOptional(player.registryAccess(), tag.getCompound("pad" + i)));
            }
        }
    }

    private void save() {
        CompoundTag tag = new CompoundTag();
        if (!equipment.getItem(0).isEmpty()) {
            tag.put("mask", equipment.getItem(0).save(player.registryAccess()));
        }
        if (!equipment.getItem(1).isEmpty()) {
            tag.put("gear", equipment.getItem(1).save(player.registryAccess()));
        }
        for (int i = 0; i < 4; i++) {
            if (!equipment.getItem(2 + i).isEmpty()) {
                tag.put("pad" + i, equipment.getItem(2 + i).save(player.registryAccess()));
            }
        }
        player.getPersistentData().put("universecraft_equipment", tag);
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        save();
    }

    @Override public ItemStack quickMoveStack(Player player, int index) { return ItemStack.EMPTY; }
    @Override public boolean stillValid(Player player) { return true; }
}
