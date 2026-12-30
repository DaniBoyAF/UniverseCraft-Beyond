package com.daniboyaf.universecraftbeyond.blockentity;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;

import com.daniboyaf.universecraftbeyond.menu.GenericMenu;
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
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.EnergyStorage;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.ItemStackHandler;

// Maquinas da base Galacticraft (energia, oxigenio, maquinas, NASA, fuel loader).
// Tipo vem do nome do bloco.
public class GenericMachineBlockEntity extends BlockEntity implements MenuProvider {
    public final ItemStackHandler items = new ItemStackHandler(2) {
        @Override protected void onContentsChanged(int slot) { setChanged(); }
    };
    public final EnergyStorage energy = new EnergyStorage(1000000, 10000, 10000);
    public final FluidTank tank = new FluidTank(16000);
    public int status = 0;
    public int progress = 0;
    public final ContainerData data = new ContainerData() {
        @Override public int get(int index) {
            return index == 0 ? status : index == 1 ? energy.getEnergyStored() / 1000 : tank.getFluidAmount();
        }
        @Override public void set(int index, int value) { }
        @Override public int getCount() { return 3; }
    };

    public GenericMachineBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.GENERIC_MACHINE.get(), pos, state);
    }

    public String kind() {
        return getBlockState().getBlock().builtInRegistryHolder().key().location().getPath();
    }

    private boolean takeEnergy(Level level, BlockPos pos, int amount) {
        if (energy.extractEnergy(amount, true) >= amount) {
            energy.extractEnergy(amount, false);
            return true;
        }
        for (Direction dir : Direction.values()) {
            var storage = level.getCapability(Capabilities.EnergyStorage.BLOCK, pos.relative(dir), dir.getOpposite());
            if (storage != null && storage != energy && storage.extractEnergy(amount, true) >= amount) {
                storage.extractEnergy(amount, false);
                return true;
            }
        }
        return false;
    }

    private IFluidHandler adjacentFluid(Level level, BlockPos pos, net.minecraft.world.level.material.Fluid fluid) {
        for (Direction dir : Direction.values()) {
            IFluidHandler h = level.getCapability(Capabilities.FluidHandler.BLOCK, pos.relative(dir), dir.getOpposite());
            if (h != null && h != tank && !h.getFluidInTank(0).isEmpty()
                    && (fluid == null || h.getFluidInTank(0).getFluid() == fluid)) return h;
        }
        return null;
    }

    public static void tick(Level level, BlockPos pos, BlockState state, GenericMachineBlockEntity be) {
        if (level.getGameTime() % 20 != 0) return;
        String kind = be.kind();
        switch (kind) {
            case "aluminum_wire", "heavy_aluminum_wire", "sealable_aluminum_wire" -> be.wireTick(level, pos, kind.equals("heavy_aluminum_wire") ? 5000 : 1000);
            case "oxygen_pipe", "fluid_pipe", "hydrogen_pipe", "sealable_oxygen_pipe" -> be.pipeTick(level, pos);
            case "energy_storage_module", "energy_storage_cluster" -> { be.status = 1; be.pushEnergy(level, pos, 1000); }
            case "basic_solar_panel" -> {
                boolean day = level.isDay() && level.canSeeSky(pos.above()) && !level.isRaining();
                be.status = day ? 1 : 0;
                if (day) be.energy.receiveEnergy(100, false);
                be.pushEnergy(level, pos, 500);
            }
            case "coal_generator" -> {
                ItemStack in = be.items.getStackInSlot(0);
                if ((in.is(Items.COAL) || in.is(Items.CHARCOAL)) && be.energy.getEnergyStored() < 990000) {
                    in.shrink(1);
                    be.energy.receiveEnergy(16000, false);
                    be.status = 1;
                } else be.status = 0;
                be.pushEnergy(level, pos, 1000);
            }
            case "geothermal_generator" -> {
                boolean lava = level.getBlockState(pos.below()).is(Blocks.LAVA)
                        || level.getBlockState(pos.below()).is(Blocks.MAGMA_BLOCK);
                be.status = lava ? 1 : 0;
                if (lava) be.energy.receiveEnergy(200, false);
                be.pushEnergy(level, pos, 1000);
            }
            case "oxygen_fan", "oxygen_vent", "oxygen_concentrator" -> {
                be.status = be.takeEnergy(level, pos, 10) ? 1 : 0;
            }
            case "oxygen_sealer", "oxygen_bubble_distributor" -> {
                IFluidHandler h = be.adjacentFluid(level, pos, ModFluids.OXYGEN.get());
                if (h != null && be.takeEnergy(level, pos, 20)) {
                    h.drain(new FluidStack(ModFluids.OXYGEN.get(), 10), IFluidHandler.FluidAction.EXECUTE);
                    be.status = 1;
                } else be.status = 0;
            }
            case "oxygen_decompressor" -> {
                ItemStack in = be.items.getStackInSlot(0);
                IFluidHandler h = be.adjacentFluid(level, pos, null);
                if (in.getItem().toString().contains("full") && h != null) {
                    h.fill(new FluidStack(ModFluids.OXYGEN.get(), 900), IFluidHandler.FluidAction.EXECUTE);
                    be.items.setStackInSlot(1, new ItemStack(ModItems.OXYGEN_TANK_SMALL.get()));
                    in.shrink(1);
                    be.status = 1;
                } else be.status = 0;
            }
            case "oxygen_detector" -> be.status = level.getBlockState(pos.above()).isAir() ? 1 : 0;
            case "refinery" -> {
                IFluidHandler h = be.adjacentFluid(level, pos, ModFluids.OIL.get());
                if (h != null && be.takeEnergy(level, pos, 50)) {
                    h.drain(new FluidStack(ModFluids.OIL.get(), 100), IFluidHandler.FluidAction.EXECUTE);
                    be.tank.fill(new FluidStack(ModFluids.FUEL.get(), 100), IFluidHandler.FluidAction.EXECUTE);
                    be.status = 1;
                } else be.status = 0;
            }
            case "electric_furnace", "electric_arc_furnace" -> be.smelt(level, pos, kind.equals("electric_arc_furnace"));
            case "deconstructor" -> {
                ItemStack in = be.items.getStackInSlot(0);
                if (!in.isEmpty() && be.takeEnergy(level, pos, 100)) {
                    be.items.setStackInSlot(1, new ItemStack(ModItems.STEEL_INGOT.get(), 2));
                    in.shrink(1);
                    be.status = 1;
                } else be.status = 0;
            }
            case "water_electrolyzer" -> {
                ItemStack in = be.items.getStackInSlot(0);
                if (in.is(Items.WATER_BUCKET) && be.takeEnergy(level, pos, 100)) {
                    be.tank.fill(new FluidStack(ModFluids.OXYGEN.get(), 1000), IFluidHandler.FluidAction.EXECUTE);
                    be.items.setStackInSlot(0, new ItemStack(Items.BUCKET));
                    be.status = 1;
                } else be.status = 0;
                be.pushFluid(level, pos);
            }
            case "methane_synthesizer" -> {
                IFluidHandler h = be.adjacentFluid(level, pos, ModFluids.NITROGEN.get());
                if (h != null && be.takeEnergy(level, pos, 100)) {
                    h.drain(new FluidStack(ModFluids.NITROGEN.get(), 500), IFluidHandler.FluidAction.EXECUTE);
                    be.items.setStackInSlot(1, new ItemStack(ModItems.LPG.get()));
                    be.status = 1;
                } else be.status = 0;
            }
            case "nuclear_reactor" -> {
                ItemStack in = be.items.getStackInSlot(0);
                boolean cooled = false;
                for (net.minecraft.core.Direction dir : net.minecraft.core.Direction.values()) {
                    if (level.getBlockState(pos.relative(dir)).is(net.minecraft.world.level.block.Blocks.WATER)) cooled = true;
                }
                if (in.is(ModItems.URANIUM_FUEL.get())) {
                    if (!cooled) {
                        be.status = 0;
                        if (level.random.nextInt(200) == 0) {
                            level.explode(null, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                                    6.0F, Level.ExplosionInteraction.BLOCK);
                        }
                    } else {
                        be.energy.receiveEnergy(50000, false);
                        if (level.random.nextInt(600) == 0) in.shrink(1);
                        be.status = 1;
                    }
                } else be.status = 0;
                be.pushEnergy(level, pos, 50000);
            }
            case "gas_centrifuge" -> {
                ItemStack in = be.items.getStackInSlot(0);
                if (in.is(ModItems.RAW_URANIUM.get()) && be.takeEnergy(level, pos, 200)) {
                    in.shrink(1);
                    be.items.setStackInSlot(1, new ItemStack(ModItems.YELLOWCAKE.get()));
                    be.status = 1;
                } else if (in.is(ModItems.YELLOWCAKE.get()) && be.takeEnergy(level, pos, 500)) {
                    in.shrink(1);
                    be.items.setStackInSlot(1, new ItemStack(
                            level.random.nextInt(6) == 0 ? ModItems.URANIUM_235.get() : ModItems.URANIUM_238.get()));
                    be.status = 1;
                } else be.status = 0;
            }
            case "terraformer" -> {
                if (be.takeEnergy(level, pos, 500)) {
                    for (BlockPos p : BlockPos.betweenClosed(pos.offset(-5, -1, -5), pos.offset(5, -1, 5))) {
                        if (level.getBlockState(p).is(Blocks.DIRT)) {
                            level.setBlock(p, Blocks.GRASS_BLOCK.defaultBlockState(), 3);
                        }
                    }
                    be.status = 1;
                } else be.status = 0;
            }
            case "fuel_loader" -> {
                IFluidHandler h = be.adjacentFluid(level, pos, ModFluids.FUEL.get());
                ItemStack in = be.items.getStackInSlot(0);
                if (h != null && in.is(ModItems.TIN_CANISTER.get())) {
                    h.drain(new FluidStack(ModFluids.FUEL.get(), 1000), IFluidHandler.FluidAction.EXECUTE);
                    in.shrink(1);
                    be.items.setStackInSlot(1, new ItemStack(ModItems.LIQUID_OXYGEN_CANISTER.get()));
                    be.status = 1;
                } else be.status = h != null ? 1 : 0;
            }
            case "radgen", "rtg_furnace", "large_turbine", "boiler" -> {
                be.energy.receiveEnergy(2000, false);
                be.pushEnergy(level, pos, 2000);
                be.status = 1;
            }
            case "blast_furnace", "press", "electric_press", "crystallizer", "autocrafter",
                 "radar", "microwave", "mining_laser", "forcefield", "fensu", "hbm_fluid_tank" -> {
                be.status = be.takeEnergy(level, pos, 200) ? 1 : 0;
                if (be.status == 1) be.energy.receiveEnergy(200, false);
            }
            case "switchable_aluminum_wire" -> {
                if (level.hasNeighborSignal(pos)) be.wireTick(level, pos, 1000);
                else be.status = 0;
            }
            case "energy_beam_reflector" -> {
                be.status = be.takeEnergy(level, pos, 100) ? 1 : 0;
                if (be.status == 1) be.energy.receiveEnergy(100, false);
            }
            case "energy_beam_receiver" -> {
                be.status = 0;
                for (Direction dir : Direction.values()) {
                    for (int i = 1; i <= 16; i++) {
                        BlockPos p = pos.relative(dir, i);
                        String n = level.getBlockState(p).getBlock().builtInRegistryHolder()
                                .key().location().getPath();
                        if (n.equals("energy_beam_reflector")) {
                            be.energy.receiveEnergy(100, false);
                            be.status = 1;
                        }
                        if (!level.getBlockState(p).isAir()) break;
                    }
                }
                be.pushEnergy(level, pos, 1000);
            }
            case "oxygen_storage_module" -> {
                IFluidHandler h = be.adjacentFluid(level, pos, ModFluids.OXYGEN.get());
                if (h != null) {
                    int sent = be.tank.fill(new FluidStack(ModFluids.OXYGEN.get(), 500),
                            IFluidHandler.FluidAction.EXECUTE);
                    h.drain(new FluidStack(ModFluids.OXYGEN.get(), sent), IFluidHandler.FluidAction.EXECUTE);
                    be.status = 1;
                } else be.status = be.tank.isEmpty() ? 0 : 1;
            }
            case "nasa_workbench" -> be.status = 1;
            default -> be.status = 0;
        }
        be.setChanged();
    }

    private void smelt(Level level, BlockPos pos, boolean arc) {
        ItemStack in = items.getStackInSlot(0);
        Item out = null;
        if (in.is(Items.RAW_IRON)) out = Items.IRON_INGOT;
        else if (in.is(Items.RAW_COPPER)) out = Items.COPPER_INGOT;
        else if (in.is(Items.RAW_GOLD)) out = Items.GOLD_INGOT;
        else if (in.is(Items.SAND)) out = Items.GLASS;
        else if (in.is(Items.COBBLESTONE)) out = Items.STONE;
        else if (in.is(ModItems.RAW_TIN.get())) out = ModItems.TIN_INGOT.get();
        else if (in.is(ModItems.RAW_ALUMINUM.get())) out = ModItems.ALUMINUM_INGOT.get();
        else if (in.is(ModItems.RAW_TITANIUM.get())) out = ModItems.TITANIUM_INGOT.get();
        else if (in.is(ModItems.RAW_LEAD.get())) out = ModItems.LEAD_INGOT.get();
        if (out != null && takeEnergy(level, pos, arc ? 200 : 100)) {
            in.shrink(1);
            items.setStackInSlot(1, new ItemStack(out, arc ? 2 : 1));
            status = 1;
        } else status = 0;
    }

    private void pushEnergy(Level level, BlockPos pos, int amount) {
        for (Direction dir : Direction.values()) {
            var storage = level.getCapability(Capabilities.EnergyStorage.BLOCK, pos.relative(dir), dir.getOpposite());
            if (storage != null && storage != energy && energy.getEnergyStored() > 0) {
                int sent = storage.receiveEnergy(Math.min(amount, energy.getEnergyStored()), false);
                energy.extractEnergy(sent, false);
            }
        }
    }

    private void pushFluid(Level level, BlockPos pos) {
        if (tank.isEmpty()) return;
        for (Direction dir : Direction.values()) {
            IFluidHandler h = level.getCapability(Capabilities.FluidHandler.BLOCK, pos.relative(dir), dir.getOpposite());
            if (h != null && h != tank) {
                int sent = h.fill(tank.getFluid().copy(), IFluidHandler.FluidAction.EXECUTE);
                tank.drain(sent, IFluidHandler.FluidAction.EXECUTE);
            }
        }
    }

    private void wireTick(Level level, BlockPos pos, int rate) {
        // puxa de geradores encostados na rede e entrega pra consumidores
        Set<BlockPos> seen = new HashSet<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        queue.add(pos);
        seen.add(pos);
        while (!queue.isEmpty() && seen.size() < 256) {
            BlockPos cur = queue.poll();
            for (Direction dir : Direction.values()) {
                BlockPos next = cur.relative(dir);
                String name = level.getBlockState(next).getBlock().builtInRegistryHolder()
                        .key().location().getPath();
                if ((name.equals("aluminum_wire") || name.equals("heavy_aluminum_wire")) && seen.add(next)) {
                    queue.add(next);
                } else {
                    var storage = level.getCapability(Capabilities.EnergyStorage.BLOCK, next, dir.getOpposite());
                    if (storage != null && storage != energy) {
                        int pulled = storage.extractEnergy(rate, false);
                        if (pulled > 0) energy.receiveEnergy(pulled, false);
                    }
                }
            }
        }
        pushEnergy(level, pos, rate);
        status = energy.getEnergyStored() > 0 ? 1 : 0;
    }

    private void pipeTick(Level level, BlockPos pos) {
        IFluidHandler source = adjacentFluid(level, pos, null);
        if (source == null) { status = 0; return; }
        FluidStack fluid = source.getFluidInTank(0);
        for (Direction dir : Direction.values()) {
            IFluidHandler h = level.getCapability(Capabilities.FluidHandler.BLOCK, pos.relative(dir), dir.getOpposite());
            if (h != null && h != source && h != tank) {
                int sent = h.fill(new FluidStack(fluid.getFluid(), Math.min(500, fluid.getAmount())),
                        IFluidHandler.FluidAction.EXECUTE);
                if (sent > 0) source.drain(new FluidStack(fluid.getFluid(), sent), IFluidHandler.FluidAction.EXECUTE);
            }
        }
        status = 1;
    }

    @Override public Component getDisplayName() {
        return Component.translatable("block.universecraft_beyond." + kind());
    }
    @Override public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new GenericMenu(id, inventory, this, data);
    }
    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("items", items.serializeNBT(registries));
        tag.putInt("energy", energy.getEnergyStored());
        tag.put("tank", tank.writeToNBT(registries, new CompoundTag()));
    }
    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        items.deserializeNBT(registries, tag.getCompound("items"));
        energy.receiveEnergy(tag.getInt("energy"), false);
        tank.readFromNBT(registries, tag.getCompound("tank"));
    }
}
