package com.daniboyaf.universecraftbeyond.registry;

import com.daniboyaf.universecraftbeyond.UniverseCraftBeyond;
import com.daniboyaf.universecraftbeyond.blockentity.CircuitFabricatorBlockEntity;
import com.daniboyaf.universecraftbeyond.blockentity.CompressorBlockEntity;
import com.daniboyaf.universecraftbeyond.blockentity.GasLiquefierBlockEntity;
import com.daniboyaf.universecraftbeyond.blockentity.GenericMachineBlockEntity;
import com.daniboyaf.universecraftbeyond.blockentity.OxygenCompressorBlockEntity;
import com.daniboyaf.universecraftbeyond.blockentity.GeneratorBlockEntity;
import com.daniboyaf.universecraftbeyond.blockentity.HeaterBlockEntity;
import com.daniboyaf.universecraftbeyond.blockentity.IndustrialHeaterBlockEntity;
import com.daniboyaf.universecraftbeyond.blockentity.GasCollectorBlockEntity;
import com.daniboyaf.universecraftbeyond.blockentity.IndustrialTankBlockEntity;
import com.daniboyaf.universecraftbeyond.blockentity.SolarPanelBlockEntity;
import com.daniboyaf.universecraftbeyond.blockentity.DecanterBlockEntity;
import com.daniboyaf.universecraftbeyond.blockentity.OilPumpBlockEntity;
import com.daniboyaf.universecraftbeyond.blockentity.OilTankBlockEntity;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, UniverseCraftBeyond.MODID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<OilPumpBlockEntity>> OIL_PUMP =
            BLOCK_ENTITIES.register("oil_pump", () -> BlockEntityType.Builder
                    .of(OilPumpBlockEntity::new, ModBlocks.OIL_PUMP.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<OilTankBlockEntity>> OIL_TANK =
            BLOCK_ENTITIES.register("oil_tank", () -> BlockEntityType.Builder
                    .of(OilTankBlockEntity::new, ModBlocks.OIL_TANK.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DecanterBlockEntity>> DECANTER =
            BLOCK_ENTITIES.register("decanter", () -> BlockEntityType.Builder
                    .of(DecanterBlockEntity::new, ModBlocks.DECANTER.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CircuitFabricatorBlockEntity>> CIRCUIT_FABRICATOR =
            BLOCK_ENTITIES.register("circuit_fabricator", () -> BlockEntityType.Builder
                    .of(CircuitFabricatorBlockEntity::new, ModBlocks.CIRCUIT_FABRICATOR.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GeneratorBlockEntity>> GENERATOR =
            BLOCK_ENTITIES.register("generator", () -> BlockEntityType.Builder
                    .of(GeneratorBlockEntity::new, ModBlocks.GENERATOR.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<HeaterBlockEntity>> HEATER =
            BLOCK_ENTITIES.register("heater", () -> BlockEntityType.Builder
                    .of(HeaterBlockEntity::new, ModBlocks.HEATER.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<IndustrialHeaterBlockEntity>> INDUSTRIAL_HEATER =
            BLOCK_ENTITIES.register("industrial_heater", () -> BlockEntityType.Builder
                    .of(IndustrialHeaterBlockEntity::new, ModBlocks.INDUSTRIAL_HEATER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SolarPanelBlockEntity>> SOLAR_PANEL =
            BLOCK_ENTITIES.register("solar_panel", () -> BlockEntityType.Builder
                    .of(SolarPanelBlockEntity::new, ModBlocks.SOLAR_PANEL.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GasCollectorBlockEntity>> GAS_COLLECTOR =
            BLOCK_ENTITIES.register("gas_collector", () -> BlockEntityType.Builder
                    .of(GasCollectorBlockEntity::new, ModBlocks.GAS_COLLECTOR.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<IndustrialTankBlockEntity>> INDUSTRIAL_TANK =
            BLOCK_ENTITIES.register("industrial_tank", () -> BlockEntityType.Builder
                    .of(IndustrialTankBlockEntity::new, ModBlocks.BASIC_TANK.get(),
                            ModBlocks.GAS_TANK.get(), ModBlocks.CRYOGENIC_TANK.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CompressorBlockEntity>> COMPRESSOR =
            BLOCK_ENTITIES.register("compressor", () -> BlockEntityType.Builder
                    .of(CompressorBlockEntity::new, ModBlocks.COMPRESSOR.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<OxygenCompressorBlockEntity>> OXYGEN_COMPRESSOR =
            BLOCK_ENTITIES.register("oxygen_compressor", () -> BlockEntityType.Builder
                    .of(OxygenCompressorBlockEntity::new, ModBlocks.OXYGEN_COMPRESSOR.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GasLiquefierBlockEntity>> GAS_LIQUEFIER =
            BLOCK_ENTITIES.register("gas_liquefier", () -> BlockEntityType.Builder
                    .of(GasLiquefierBlockEntity::new, ModBlocks.GAS_LIQUEFIER.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GenericMachineBlockEntity>> GENERIC_MACHINE =
            BLOCK_ENTITIES.register("generic_machine", () -> BlockEntityType.Builder
                    .of(GenericMachineBlockEntity::new, ModBlocks.ALUMINUM_WIRE.get(), ModBlocks.HEAVY_ALUMINUM_WIRE.get(), ModBlocks.BATTERY_BLOCK.get(), ModBlocks.ENERGY_STORAGE_MODULE.get(), ModBlocks.BASIC_SOLAR_PANEL.get(), ModBlocks.COAL_GENERATOR.get(), ModBlocks.GEOTHERMAL_GENERATOR.get(), ModBlocks.OXYGEN_FAN.get(), ModBlocks.OXYGEN_VENT.get(), ModBlocks.OXYGEN_CONCENTRATOR.get(), ModBlocks.OXYGEN_PIPE.get(), ModBlocks.FLUID_PIPE.get(), ModBlocks.OXYGEN_SEALER.get(), ModBlocks.OXYGEN_BUBBLE_DISTRIBUTOR.get(), ModBlocks.OXYGEN_DECOMPRESSOR.get(), ModBlocks.OXYGEN_DETECTOR.get(), ModBlocks.REFINERY.get(), ModBlocks.ELECTRIC_FURNACE.get(), ModBlocks.ELECTRIC_ARC_FURNACE.get(), ModBlocks.DECONSTRUCTOR.get(), ModBlocks.WATER_ELECTROLYZER.get(), ModBlocks.METHANE_SYNTHESIZER.get(), ModBlocks.TERRAFORMER.get(), ModBlocks.NASA_WORKBENCH.get(), ModBlocks.FUEL_LOADER.get(), ModBlocks.SEALABLE_ALUMINUM_WIRE.get(), ModBlocks.SWITCHABLE_ALUMINUM_WIRE.get(), ModBlocks.ENERGY_STORAGE_CLUSTER.get(), ModBlocks.ENERGY_BEAM_RECEIVER.get(), ModBlocks.ENERGY_BEAM_REFLECTOR.get(), ModBlocks.HYDROGEN_PIPE.get(), ModBlocks.SEALABLE_OXYGEN_PIPE.get(), ModBlocks.OXYGEN_STORAGE_MODULE.get()).build(null));
}
