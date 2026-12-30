package com.daniboyaf.universecraftbeyond.blockentity;

import com.daniboyaf.universecraftbeyond.menu.GasLiquefierMenu;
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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

// Gas Liquefier: liquefaz qualquer gas do coletor/tanque encostado
// numa lata, com energia vindo de baixo/encostada.
public class GasLiquefierBlockEntity extends BlockEntity implements MenuProvider {
    public final ItemStackHandler items = new ItemStackHandler(2) {
        @Override protected void onContentsChanged(int slot) { setChanged(); }
    };
    public int status = 0; // 0 sem gas, 1 pronto, 2 processando, 3 sem lata, 4 sem energia
    public int progress = 0;
    public boolean processing = false;
    public String gas = "";
    public final ContainerData data = new ContainerData() {
        @Override public int get(int index) { return index == 0 ? status : progress; }
        @Override public void set(int index, int value) { }
        @Override public int getCount() { return 2; }
    };

    public GasLiquefierBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.GAS_LIQUEFIER.get(), pos, state);
    }

    public void startProcess() {
        processing = true;
    }

    public static void tick(Level level, BlockPos pos, BlockState state, GasLiquefierBlockEntity be) {
        ItemStack canister = be.items.getStackInSlot(0);
        if (!be.processing) {
            be.status = canister.is(ModItems.TIN_CANISTER.get()) ? 1 : 3;
            return;
        }
        if (!canister.is(ModItems.TIN_CANISTER.get())) {
            be.status = 3;
            be.processing = false;
            return;
        }
        // energia encostada (por baixo tambem)
        boolean powered = false;
        for (Direction dir : Direction.values()) {
            var storage = level.getCapability(Capabilities.EnergyStorage.BLOCK,
                    pos.relative(dir), dir.getOpposite());
            if (storage != null && storage.extractEnergy(10, true) >= 10) {
                storage.extractEnergy(10, false);
                powered = true;
                break;
            }
        }
        if (!powered) {
            be.status = 4;
            return;
        }
        be.status = 2;
        be.progress++;
        if (be.progress < 200) {
            return;
        }
        // consome 1000 mB de gas encostado
        for (Direction dir : Direction.values()) {
            IFluidHandler handler = level.getCapability(Capabilities.FluidHandler.BLOCK,
                    pos.relative(dir), dir.getOpposite());
            if (handler == null) continue;
            FluidStack inTank = handler.getFluidInTank(0);
            if (inTank.isEmpty() || inTank.getAmount() < 1000) continue;
            boolean oxygen = inTank.getFluid() == ModFluids.OXYGEN.get();
            boolean nitrogen = inTank.getFluid() == ModFluids.NITROGEN.get();
            if (!oxygen && !nitrogen) continue;
            handler.drain(new FluidStack(inTank.getFluid(), 1000), IFluidHandler.FluidAction.EXECUTE);
            canister.shrink(1);
            be.items.setStackInSlot(1, new ItemStack(oxygen
                    ? ModItems.LIQUID_OXYGEN_CANISTER.get() : ModItems.LIQUID_NITROGEN_CANISTER.get()));
            be.gas = oxygen ? "oxygen" : "nitrogen";
            be.progress = 0;
            be.processing = false;
            be.status = 1;
            be.setChanged();
            return;
        }
        be.status = 0;
        be.progress = 0;
        be.processing = false;
    }

    @Override public Component getDisplayName() { return Component.literal("Gas Liquefier"); }
    @Override public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new GasLiquefierMenu(id, inventory, this, data);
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
