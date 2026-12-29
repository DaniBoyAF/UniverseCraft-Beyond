package com.daniboyaf.universecraftbeyond.registry;

import com.daniboyaf.universecraftbeyond.UniverseCraftBeyond;
import com.daniboyaf.universecraftbeyond.blockentity.CircuitFabricatorBlockEntity;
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
}
