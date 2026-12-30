package com.daniboyaf.universecraftbeyond.blockentity;

import com.daniboyaf.universecraftbeyond.menu.OxygenCompressorMenu;
import com.daniboyaf.universecraftbeyond.registry.ModBlockEntities;
import com.daniboyaf.universecraftbeyond.registry.ModFluids;
import com.daniboyaf.universecraftbeyond.registry.ModItems;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

// Compressor de Oxigenio igual Galacticraft: enche o tanque portatil
// puxando oxigenio do coletor/tanque encostado, a 48/s.
public class OxygenCompressorBlockEntity extends BlockEntity implements MenuProvider {
    public final ItemStackHandler items = new ItemStackHandler(3) {
        @Override protected void onContentsChanged(int slot) { setChanged(); }
    };
    public int status = 0; // 0 sem tanque, 1 enchendo, 2 sem oxigenio, 3 cheio
    public int fill = 0;
    public final ContainerData data = new ContainerData() {
        @Override public int get(int index) { return index == 0 ? status : fill; }
        @Override public void set(int index, int value) { }
        @Override public int getCount() { return 2; }
    };

    public OxygenCompressorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.OXYGEN_COMPRESSOR.get(), pos, state);
    }

    public String gas = "";
    private static Item fullFor(Item input, String gas) {
        boolean small = input == ModItems.OXYGEN_TANK_SMALL.get();
        boolean medium = input == ModItems.OXYGEN_TANK_MEDIUM.get();
        if (!small && !medium && input != ModItems.OXYGEN_TANK_LARGE.get()) return null;
        if (gas.equals("nitrogen")) {
            return small ? ModItems.TANK_SMALL_NITROGEN.get()
                    : medium ? ModItems.TANK_MEDIUM_NITROGEN.get() : ModItems.TANK_LARGE_NITROGEN.get();
        }
        return small ? ModItems.OXYGEN_TANK_SMALL_FULL.get()
                : medium ? ModItems.OXYGEN_TANK_MEDIUM_FULL.get() : ModItems.OXYGEN_TANK_LARGE_FULL.get();
    }

    private static int capacityFor(Item input) {
        if (input == ModItems.OXYGEN_TANK_SMALL.get()) return 900;
        if (input == ModItems.OXYGEN_TANK_MEDIUM.get()) return 1800;
        return 2700;
    }

    public static void tick(Level level, BlockPos pos, BlockState state, OxygenCompressorBlockEntity be) {
        ItemStack input = be.items.getStackInSlot(0);
        Item full = input.isEmpty() ? null : fullFor(input.getItem(), be.gas);
        if (full == null) {
            be.status = 0;
            be.fill = 0;
            return;
        }
        int capacity = capacityFor(input.getItem());
        if (be.fill >= capacity) {
            ItemStack output = be.items.getStackInSlot(2);
            if (output.isEmpty()) {
                input.shrink(1);
                be.items.setStackInSlot(2, new ItemStack(full));
                be.fill = 0;
                be.gas = "";
                be.status = 3;
            }
            return;
        }
        // puxa 48 mB/s de oxigenio de bloco encostado
        if (level.getGameTime() % 20 == 0) {
            boolean got = false;
            for (Direction dir : Direction.values()) {
                IFluidHandler handler = level.getCapability(Capabilities.FluidHandler.BLOCK,
                        pos.relative(dir), dir.getOpposite());
                if (handler != null) {
                    FluidStack inTank = handler.getFluidInTank(0);
                    if (inTank.isEmpty()) continue;
                    String incoming = inTank.getFluid() == ModFluids.OXYGEN.get() ? "oxygen"
                            : inTank.getFluid() == ModFluids.NITROGEN.get() ? "nitrogen"
                            : "";
                    if (incoming.isEmpty()) continue;
                    if (!be.gas.isEmpty() && !be.gas.equals(incoming)) {
                        be.status = 4; // gas diferente, nao mistura
                        return;
                    }
                    FluidStack drained = handler.drain(
                            new FluidStack(inTank.getFluid(), 48), IFluidHandler.FluidAction.EXECUTE);
                    if (!drained.isEmpty()) {
                        be.gas = incoming;
                        be.fill += drained.getAmount();
                        got = true;
                        break;
                    }
                }
            }
            be.status = got ? 1 : 2;
        }
    }

    @Override public Component getDisplayName() { return Component.literal("Compressor de Gases"); }
    @Override public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new OxygenCompressorMenu(id, inventory, this, data);
    }
    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("items", items.serializeNBT(registries));
        tag.putInt("fill", fill);
        tag.putString("gas", gas);
    }
    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        items.deserializeNBT(registries, tag.getCompound("items"));
        fill = tag.getInt("fill");
        gas = tag.getString("gas");
    }
}
