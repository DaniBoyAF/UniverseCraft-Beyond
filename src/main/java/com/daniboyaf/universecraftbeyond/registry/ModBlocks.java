// UniverseCraft: Beyond - registro de blocos.
// Fase 1: minerio de titanio (pedra e ardosi profunda) e bloco de titanio.
package com.daniboyaf.universecraftbeyond.registry;

import com.daniboyaf.universecraftbeyond.UniverseCraftBeyond;

import com.daniboyaf.universecraftbeyond.block.ExplosiveBlock;
import com.daniboyaf.universecraftbeyond.block.MachineBlock;
import com.daniboyaf.universecraftbeyond.block.MethaneVentBlock;
import com.daniboyaf.universecraftbeyond.block.OilBlock;
import com.daniboyaf.universecraftbeyond.block.DataPipeBlock;
import com.daniboyaf.universecraftbeyond.block.LeadBlock;
import com.daniboyaf.universecraftbeyond.block.ThermometerBlock;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(UniverseCraftBeyond.MODID);

    // Minerio de titanio na pedra comum. Dureza parecida com a do minerio de ferro.
    public static final DeferredBlock<OilBlock> FUEL = BLOCKS.register("fuel",
            () -> new OilBlock(ModFluids.FUEL.get(), BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_ORANGE).strength(100.0F).replaceable().noCollission()
                    .liquid().ignitedByLava().randomTicks().noLootTable().sound(SoundType.EMPTY)
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)));
    public static final DeferredBlock<OilBlock> DIESEL = BLOCKS.register("diesel",
            () -> new OilBlock(ModFluids.DIESEL.get(), BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_YELLOW).strength(100.0F).replaceable().noCollission()
                    .liquid().ignitedByLava().randomTicks().noLootTable().sound(SoundType.EMPTY)
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)));
    public static final DeferredBlock<OilBlock> GASOLINE = BLOCKS.register("gasoline",
            () -> new OilBlock(ModFluids.GASOLINE.get(), BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_YELLOW).strength(100.0F).replaceable().noCollission()
                    .liquid().ignitedByLava().randomTicks().noLootTable().sound(SoundType.EMPTY)
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)));
    public static final DeferredBlock<Block> ASPHALT = BLOCKS.register("asphalt",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLACK).strength(1.5F, 6.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.STONE)));
    public static final DeferredBlock<Block> THERMOMETER = BLOCKS.register("thermometer",
            () -> new ThermometerBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(3.0F, 6.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<Block> STEEL_THERMOMETER = BLOCKS.register("steel_thermometer",
            () -> new ThermometerBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(6.0F, 1200.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL), true));
    public static final DeferredBlock<Block> DATA_PIPE = BLOCKS.register("data_pipe",
            () -> new DataPipeBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(3.0F, 6.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL).noOcclusion()));
    public static final DeferredBlock<Block> LEAD_ORE = BLOCKS.registerSimpleBlock("lead_ore",
            BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(3.0F, 3.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.STONE));
    public static final DeferredBlock<Block> DEEPSLATE_LEAD_ORE = BLOCKS.registerSimpleBlock("deepslate_lead_ore",
            BlockBehaviour.Properties.of().mapColor(MapColor.DEEPSLATE).strength(4.5F, 3.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.DEEPSLATE));
    public static final DeferredBlock<Block> LEAD_BLOCK = BLOCKS.register("lead_block",
            () -> new LeadBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL)
                    .strength(5.0F, 6.0F).requiresCorrectToolForDrops().sound(SoundType.METAL)
                    .randomTicks()));
    public static final DeferredBlock<OilBlock> MOLTEN_LEAD = BLOCKS.register("molten_lead",
            () -> new OilBlock(ModFluids.MOLTEN_LEAD.get(), BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(100.0F).replaceable().noCollission()
                    .liquid().ignitedByLava().randomTicks().noLootTable().sound(SoundType.EMPTY)
                    .lightLevel(state -> 10)
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)));
    public static final DeferredBlock<Block> CIRCUIT_FABRICATOR = BLOCKS.register("circuit_fabricator",
            () -> new MachineBlock(3, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(5.0F, 10.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<Block> GENERATOR = BLOCKS.register("generator",
            () -> new MachineBlock(4, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(5.0F, 10.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<Block> HEATER = BLOCKS.register("heater",
            () -> new MachineBlock(5, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(5.0F, 10.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<Block> INDUSTRIAL_HEATER = BLOCKS.register("industrial_heater",
            () -> new MachineBlock(6, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(6.0F, 12.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<Block> SOLAR_PANEL = BLOCKS.register("solar_panel",
            () -> new MachineBlock(7, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLUE).strength(3.0F, 6.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<Block> GAS_COLLECTOR = BLOCKS.register("gas_collector",
            () -> new MachineBlock(8, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(5.0F, 10.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<Block> BASIC_TANK = BLOCKS.register("basic_tank",
            () -> new MachineBlock(9, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(5.0F, 10.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<Block> GAS_TANK = BLOCKS.register("gas_tank",
            () -> new MachineBlock(10, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(5.0F, 10.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<Block> CRYOGENIC_TANK = BLOCKS.register("cryogenic_tank",
            () -> new MachineBlock(11, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(5.0F, 10.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<Block> COMPRESSOR = BLOCKS.register("compressor",
            () -> new MachineBlock(12, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(5.0F, 10.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<Block> OXYGEN_COMPRESSOR = BLOCKS.register("oxygen_compressor",
            () -> new MachineBlock(13, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(5.0F, 10.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<Block> GAS_LIQUEFIER = BLOCKS.register("gas_liquefier",
            () -> new MachineBlock(14, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(5.0F, 10.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<Block> ALUMINUM_WIRE = BLOCKS.register("aluminum_wire",
            () -> new MachineBlock(15, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(3.0F, 6.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<Block> HEAVY_ALUMINUM_WIRE = BLOCKS.register("heavy_aluminum_wire",
            () -> new MachineBlock(15, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(3.0F, 6.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<Block> BATTERY_BLOCK = BLOCKS.register("battery_block",
            () -> new MachineBlock(15, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(3.0F, 6.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<Block> ENERGY_STORAGE_MODULE = BLOCKS.register("energy_storage_module",
            () -> new MachineBlock(15, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(3.0F, 6.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<Block> BASIC_SOLAR_PANEL = BLOCKS.register("basic_solar_panel",
            () -> new MachineBlock(15, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(3.0F, 6.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<Block> COAL_GENERATOR = BLOCKS.register("coal_generator",
            () -> new MachineBlock(15, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(3.0F, 6.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<Block> GEOTHERMAL_GENERATOR = BLOCKS.register("geothermal_generator",
            () -> new MachineBlock(15, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(3.0F, 6.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<Block> OXYGEN_FAN = BLOCKS.register("oxygen_fan",
            () -> new MachineBlock(15, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(3.0F, 6.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<Block> OXYGEN_VENT = BLOCKS.register("oxygen_vent",
            () -> new MachineBlock(15, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(3.0F, 6.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<Block> OXYGEN_CONCENTRATOR = BLOCKS.register("oxygen_concentrator",
            () -> new MachineBlock(15, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(3.0F, 6.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<Block> OXYGEN_PIPE = BLOCKS.register("oxygen_pipe",
            () -> new MachineBlock(15, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(3.0F, 6.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<Block> FLUID_PIPE = BLOCKS.register("fluid_pipe",
            () -> new MachineBlock(15, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(3.0F, 6.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<Block> OXYGEN_SEALER = BLOCKS.register("oxygen_sealer",
            () -> new MachineBlock(15, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(3.0F, 6.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<Block> OXYGEN_BUBBLE_DISTRIBUTOR = BLOCKS.register("oxygen_bubble_distributor",
            () -> new MachineBlock(15, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(3.0F, 6.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<Block> OXYGEN_DECOMPRESSOR = BLOCKS.register("oxygen_decompressor",
            () -> new MachineBlock(15, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(3.0F, 6.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<Block> OXYGEN_DETECTOR = BLOCKS.register("oxygen_detector",
            () -> new MachineBlock(15, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(3.0F, 6.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<Block> REFINERY = BLOCKS.register("refinery",
            () -> new MachineBlock(15, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(3.0F, 6.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<Block> ELECTRIC_FURNACE = BLOCKS.register("electric_furnace",
            () -> new MachineBlock(15, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(3.0F, 6.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<Block> ELECTRIC_ARC_FURNACE = BLOCKS.register("electric_arc_furnace",
            () -> new MachineBlock(15, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(3.0F, 6.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<Block> DECONSTRUCTOR = BLOCKS.register("deconstructor",
            () -> new MachineBlock(15, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(3.0F, 6.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<Block> WATER_ELECTROLYZER = BLOCKS.register("water_electrolyzer",
            () -> new MachineBlock(15, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(3.0F, 6.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<Block> METHANE_SYNTHESIZER = BLOCKS.register("methane_synthesizer",
            () -> new MachineBlock(15, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(3.0F, 6.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<Block> TERRAFORMER = BLOCKS.register("terraformer",
            () -> new MachineBlock(15, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(3.0F, 6.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<Block> NUCLEAR_REACTOR = BLOCKS.register("nuclear_reactor",
            () -> new MachineBlock(15, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(10.0F, 1200.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL).lightLevel(state -> 7)));
    public static final DeferredBlock<Block> GAS_CENTRIFUGE = BLOCKS.register("gas_centrifuge",
            () -> new MachineBlock(15, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(3.0F, 6.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<Block> NASA_WORKBENCH = BLOCKS.register("nasa_workbench",
            () -> new MachineBlock(15, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(3.0F, 6.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<Block> FUEL_LOADER = BLOCKS.register("fuel_loader",
            () -> new MachineBlock(15, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(3.0F, 6.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<Block> SEALABLE_ALUMINUM_WIRE = BLOCKS.register("sealable_aluminum_wire",
            () -> new MachineBlock(15, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(3.0F, 6.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<Block> SWITCHABLE_ALUMINUM_WIRE = BLOCKS.register("switchable_aluminum_wire",
            () -> new MachineBlock(15, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(3.0F, 6.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<Block> ENERGY_STORAGE_CLUSTER = BLOCKS.register("energy_storage_cluster",
            () -> new MachineBlock(15, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(3.0F, 6.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<Block> ENERGY_BEAM_RECEIVER = BLOCKS.register("energy_beam_receiver",
            () -> new MachineBlock(15, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(3.0F, 6.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<Block> ENERGY_BEAM_REFLECTOR = BLOCKS.register("energy_beam_reflector",
            () -> new MachineBlock(15, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(3.0F, 6.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<Block> HYDROGEN_PIPE = BLOCKS.register("hydrogen_pipe",
            () -> new MachineBlock(15, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(3.0F, 6.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<Block> SEALABLE_OXYGEN_PIPE = BLOCKS.register("sealable_oxygen_pipe",
            () -> new MachineBlock(15, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(3.0F, 6.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<Block> OXYGEN_STORAGE_MODULE = BLOCKS.register("oxygen_storage_module",
            () -> new MachineBlock(15, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(3.0F, 6.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<Block> METHANE_VENT = BLOCKS.register("methane_vent",
            () -> new MethaneVentBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE).strength(1.5F, 6.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.STONE)));
    public static final DeferredBlock<Block> DECANTER = BLOCKS.register("decanter",
            () -> new MachineBlock(2, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(5.0F, 10.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL)));

    public static final DeferredBlock<Block> OIL_PUMP = BLOCKS.register("oil_pump",
            () -> new MachineBlock(0, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(5.0F, 10.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<Block> OIL_TANK = BLOCKS.register("oil_tank",
            () -> new MachineBlock(1, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(5.0F, 10.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL)));

    public static final DeferredBlock<Block> STEEL_BLOCK = BLOCKS.registerSimpleBlock("steel_block",
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(6.0F, 12.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL));

    public static final DeferredBlock<Block> ALUMINUM_PIPE = BLOCKS.register("aluminum_pipe",
            () -> new RotatedPillarBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(3.0F, 6.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL).noOcclusion()));
    public static final DeferredBlock<Block> IRON_PIPE = BLOCKS.register("iron_pipe",
            () -> new RotatedPillarBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(4.0F, 8.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL).noOcclusion()));
    public static final DeferredBlock<Block> STEEL_PIPE = BLOCKS.register("steel_pipe",
            () -> new RotatedPillarBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(6.0F, 12.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL).noOcclusion()));
    public static final DeferredBlock<Block> TITANIUM_PIPE = BLOCKS.register("titanium_pipe",
            () -> new RotatedPillarBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(8.0F, 20.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL).noOcclusion()));

    public static final DeferredBlock<OilBlock> OIL = BLOCKS.register("oil",
            () -> new OilBlock(ModFluids.OIL.get(), BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLACK)
                    .strength(100.0F)
                    .replaceable()
                    .noCollission()
                    .liquid()
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)
                    .ignitedByLava()
                    .randomTicks()
                    .noLootTable()
                    .sound(SoundType.EMPTY)));

    public static final DeferredBlock<Block> REINFORCED_GLASS = BLOCKS.registerSimpleBlock("reinforced_glass",
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.NONE)
                    .strength(10.0F, 1200.0F)
                    .sound(SoundType.GLASS)
                    .noOcclusion());

    public static final DeferredBlock<Block> ACRYLIC = BLOCKS.registerSimpleBlock("acrylic",
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.NONE)
                    .strength(2.0F, 6.0F)
                    .sound(SoundType.GLASS)
                    .noOcclusion());

    public static final DeferredBlock<Block> ALUMINUM_ORE = BLOCKS.registerSimpleBlock("aluminum_ore",
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(3.0F, 3.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE));

    public static final DeferredBlock<Block> DEEPSLATE_ALUMINUM_ORE = BLOCKS.registerSimpleBlock("deepslate_aluminum_ore",
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.DEEPSLATE)
                    .strength(4.5F, 3.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.DEEPSLATE));

    public static final DeferredBlock<Block> ALUMINUM_BLOCK = BLOCKS.registerSimpleBlock("aluminum_block",
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(5.0F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL));

    public static final DeferredBlock<Block> SILICON_ORE = BLOCKS.registerSimpleBlock("silicon_ore",
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(3.0F, 3.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE));

    public static final DeferredBlock<Block> DEEPSLATE_SILICON_ORE = BLOCKS.registerSimpleBlock("deepslate_silicon_ore",
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.DEEPSLATE)
                    .strength(4.5F, 3.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.DEEPSLATE));

    public static final DeferredBlock<Block> URANIUM_ORE = BLOCKS.registerSimpleBlock("uranium_ore",
            BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(4.0F, 8.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.STONE).lightLevel(state -> 5));
    public static final DeferredBlock<Block> DEEPSLATE_URANIUM_ORE = BLOCKS.registerSimpleBlock("deepslate_uranium_ore",
            BlockBehaviour.Properties.of().mapColor(MapColor.DEEPSLATE).strength(5.0F, 9.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.DEEPSLATE).lightLevel(state -> 5));
    public static final DeferredBlock<Block> URANIUM_BLOCK = BLOCKS.registerSimpleBlock("uranium_block",
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GREEN).strength(5.0F, 10.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL).lightLevel(state -> 8));
    public static final DeferredBlock<Block> TIN_ORE = BLOCKS.registerSimpleBlock("tin_ore",
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(3.0F, 3.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE));

    public static final DeferredBlock<Block> DEEPSLATE_TIN_ORE = BLOCKS.registerSimpleBlock("deepslate_tin_ore",
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.DEEPSLATE)
                    .strength(4.5F, 3.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.DEEPSLATE));

    public static final DeferredBlock<Block> TIN_BLOCK = BLOCKS.registerSimpleBlock("tin_block",
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(5.0F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL));

    public static final DeferredBlock<Block> TITANIUM_ORE = BLOCKS.registerSimpleBlock("titanium_ore",
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(3.0F, 3.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE));

    // Minerio de titanio na ardosi profunda (deepslate), um pouco mais duro.
    public static final DeferredBlock<Block> DEEPSLATE_TITANIUM_ORE = BLOCKS.registerSimpleBlock("deepslate_titanium_ore",
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.DEEPSLATE)
                    .strength(4.5F, 3.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.DEEPSLATE));

    // Minerio denso (veio denso): raro, dropa varios titanios brutos de uma vez.
    public static final DeferredBlock<Block> DENSE_TITANIUM_ORE = BLOCKS.registerSimpleBlock("dense_titanium_ore",
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(3.0F, 3.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE));

    // Bloco de titanio bruto: 9 brutos viram 1 bloco (igual bloco de ferro bruto).
    public static final DeferredBlock<Block> RAW_TITANIUM_BLOCK = BLOCKS.registerSimpleBlock("raw_titanium_block",
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(5.0F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL));

    // Bloco de titanio: 9 lingotes viram 1 bloco (armazenamento e construcao).
    public static final DeferredBlock<Block> TITANIUM_BLOCK = BLOCKS.registerSimpleBlock("titanium_block",
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(5.0F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL));
    public static final DeferredBlock<Block> THORIUM_ORE = BLOCKS.registerSimpleBlock(
            "thorium_ore", BlockBehaviour.Properties.of().strength(3.0F, 3.0F)
                    .requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> DEEPSLATE_THORIUM_ORE = BLOCKS.registerSimpleBlock(
            "deepslate_thorium_ore", BlockBehaviour.Properties.of().strength(3.0F, 3.0F)
                    .requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> BERYLLIUM_ORE = BLOCKS.registerSimpleBlock(
            "beryllium_ore", BlockBehaviour.Properties.of().strength(3.0F, 3.0F)
                    .requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> DEEPSLATE_BERYLLIUM_ORE = BLOCKS.registerSimpleBlock(
            "deepslate_beryllium_ore", BlockBehaviour.Properties.of().strength(3.0F, 3.0F)
                    .requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> FLUORITE_ORE = BLOCKS.registerSimpleBlock(
            "fluorite_ore", BlockBehaviour.Properties.of().strength(3.0F, 3.0F)
                    .requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> DEEPSLATE_FLUORITE_ORE = BLOCKS.registerSimpleBlock(
            "deepslate_fluorite_ore", BlockBehaviour.Properties.of().strength(3.0F, 3.0F)
                    .requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> SULFUR_ORE = BLOCKS.registerSimpleBlock(
            "sulfur_ore", BlockBehaviour.Properties.of().strength(3.0F, 3.0F)
                    .requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> DEEPSLATE_SULFUR_ORE = BLOCKS.registerSimpleBlock(
            "deepslate_sulfur_ore", BlockBehaviour.Properties.of().strength(3.0F, 3.0F)
                    .requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> NITER_ORE = BLOCKS.registerSimpleBlock(
            "niter_ore", BlockBehaviour.Properties.of().strength(3.0F, 3.0F)
                    .requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> DEEPSLATE_NITER_ORE = BLOCKS.registerSimpleBlock(
            "deepslate_niter_ore", BlockBehaviour.Properties.of().strength(3.0F, 3.0F)
                    .requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> ASBESTOS_ORE = BLOCKS.registerSimpleBlock(
            "asbestos_ore", BlockBehaviour.Properties.of().strength(3.0F, 3.0F)
                    .requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> DEEPSLATE_ASBESTOS_ORE = BLOCKS.registerSimpleBlock(
            "deepslate_asbestos_ore", BlockBehaviour.Properties.of().strength(3.0F, 3.0F)
                    .requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> LIGNITE_ORE = BLOCKS.registerSimpleBlock(
            "lignite_ore", BlockBehaviour.Properties.of().strength(3.0F, 3.0F)
                    .requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> DEEPSLATE_LIGNITE_ORE = BLOCKS.registerSimpleBlock(
            "deepslate_lignite_ore", BlockBehaviour.Properties.of().strength(3.0F, 3.0F)
                    .requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> COBALT_ORE = BLOCKS.registerSimpleBlock(
            "cobalt_ore", BlockBehaviour.Properties.of().strength(3.0F, 3.0F)
                    .requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> DEEPSLATE_COBALT_ORE = BLOCKS.registerSimpleBlock(
            "deepslate_cobalt_ore", BlockBehaviour.Properties.of().strength(3.0F, 3.0F)
                    .requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> TUNGSTEN_ORE = BLOCKS.registerSimpleBlock(
            "tungsten_ore", BlockBehaviour.Properties.of().strength(3.0F, 3.0F)
                    .requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> DEEPSLATE_TUNGSTEN_ORE = BLOCKS.registerSimpleBlock(
            "deepslate_tungsten_ore", BlockBehaviour.Properties.of().strength(3.0F, 3.0F)
                    .requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> LITHIUM_ORE = BLOCKS.registerSimpleBlock(
            "lithium_ore", BlockBehaviour.Properties.of().strength(3.0F, 3.0F)
                    .requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> DEEPSLATE_LITHIUM_ORE = BLOCKS.registerSimpleBlock(
            "deepslate_lithium_ore", BlockBehaviour.Properties.of().strength(3.0F, 3.0F)
                    .requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> SCHRABIDIUM_ORE = BLOCKS.registerSimpleBlock(
            "schrabidium_ore", BlockBehaviour.Properties.of().strength(4.0F, 4.0F)
                    .requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> DEEPSLATE_SCHRABIDIUM_ORE = BLOCKS.registerSimpleBlock(
            "deepslate_schrabidium_ore", BlockBehaviour.Properties.of().strength(4.0F, 4.0F)
                    .requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> AUSTRALIUM_ORE = BLOCKS.registerSimpleBlock(
            "australium_ore", BlockBehaviour.Properties.of().strength(4.0F, 4.0F)
                    .requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> DEEPSLATE_AUSTRALIUM_ORE = BLOCKS.registerSimpleBlock(
            "deepslate_australium_ore", BlockBehaviour.Properties.of().strength(4.0F, 4.0F)
                    .requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> ALEXANDRITE_ORE = BLOCKS.registerSimpleBlock(
            "alexandrite_ore", BlockBehaviour.Properties.of().strength(4.0F, 4.0F)
                    .requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> DEEPSLATE_ALEXANDRITE_ORE = BLOCKS.registerSimpleBlock(
            "deepslate_alexandrite_ore", BlockBehaviour.Properties.of().strength(4.0F, 4.0F)
                    .requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> CINNEBAR_ORE = BLOCKS.registerSimpleBlock(
            "cinnebar_ore", BlockBehaviour.Properties.of().strength(4.0F, 4.0F)
                    .requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> DEEPSLATE_CINNEBAR_ORE = BLOCKS.registerSimpleBlock(
            "deepslate_cinnebar_ore", BlockBehaviour.Properties.of().strength(4.0F, 4.0F)
                    .requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> COLTAN_ORE = BLOCKS.registerSimpleBlock(
            "coltan_ore", BlockBehaviour.Properties.of().strength(4.0F, 4.0F)
                    .requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> DEEPSLATE_COLTAN_ORE = BLOCKS.registerSimpleBlock(
            "deepslate_coltan_ore", BlockBehaviour.Properties.of().strength(4.0F, 4.0F)
                    .requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> RARE_EARTH_ORE = BLOCKS.registerSimpleBlock(
            "rare_earth_ore", BlockBehaviour.Properties.of().strength(4.0F, 4.0F)
                    .requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> DEEPSLATE_RARE_EARTH_ORE = BLOCKS.registerSimpleBlock(
            "deepslate_rare_earth_ore", BlockBehaviour.Properties.of().strength(4.0F, 4.0F)
                    .requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> TIKITE_ORE = BLOCKS.registerSimpleBlock(
            "tikite_ore", BlockBehaviour.Properties.of().strength(4.0F, 4.0F)
                    .requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> DEEPSLATE_TIKITE_ORE = BLOCKS.registerSimpleBlock(
            "deepslate_tikite_ore", BlockBehaviour.Properties.of().strength(4.0F, 4.0F)
                    .requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> NETHER_SULFUR_ORE = BLOCKS.registerSimpleBlock(
            "nether_sulfur_ore", BlockBehaviour.Properties.of().strength(4.0F, 4.0F)
                    .requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> DEEPSLATE_NETHER_SULFUR_ORE = BLOCKS.registerSimpleBlock(
            "deepslate_nether_sulfur_ore", BlockBehaviour.Properties.of().strength(4.0F, 4.0F)
                    .requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> NETHER_COBALT_ORE = BLOCKS.registerSimpleBlock(
            "nether_cobalt_ore", BlockBehaviour.Properties.of().strength(4.0F, 4.0F)
                    .requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> DEEPSLATE_NETHER_COBALT_ORE = BLOCKS.registerSimpleBlock(
            "deepslate_nether_cobalt_ore", BlockBehaviour.Properties.of().strength(4.0F, 4.0F)
                    .requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> NETHER_TUNGSTEN_ORE = BLOCKS.registerSimpleBlock(
            "nether_tungsten_ore", BlockBehaviour.Properties.of().strength(4.0F, 4.0F)
                    .requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> DEEPSLATE_NETHER_TUNGSTEN_ORE = BLOCKS.registerSimpleBlock(
            "deepslate_nether_tungsten_ore", BlockBehaviour.Properties.of().strength(4.0F, 4.0F)
                    .requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> NETHER_PLUTONIUM_ORE = BLOCKS.registerSimpleBlock(
            "nether_plutonium_ore", BlockBehaviour.Properties.of().strength(4.0F, 4.0F)
                    .requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> DEEPSLATE_NETHER_PLUTONIUM_ORE = BLOCKS.registerSimpleBlock(
            "deepslate_nether_plutonium_ore", BlockBehaviour.Properties.of().strength(4.0F, 4.0F)
                    .requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> NETHER_SCHRABIDIUM_ORE = BLOCKS.registerSimpleBlock(
            "nether_schrabidium_ore", BlockBehaviour.Properties.of().strength(4.0F, 4.0F)
                    .requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> DEEPSLATE_NETHER_SCHRABIDIUM_ORE = BLOCKS.registerSimpleBlock(
            "deepslate_nether_schrabidium_ore", BlockBehaviour.Properties.of().strength(4.0F, 4.0F)
                    .requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> BASALT_ASBESTOS_ORE = BLOCKS.registerSimpleBlock(
            "basalt_asbestos_ore", BlockBehaviour.Properties.of().strength(4.0F, 4.0F)
                    .requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> BASALT_FLUORITE_ORE = BLOCKS.registerSimpleBlock(
            "basalt_fluorite_ore", BlockBehaviour.Properties.of().strength(4.0F, 4.0F)
                    .requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> BASALT_SULFUR_ORE = BLOCKS.registerSimpleBlock(
            "basalt_sulfur_ore", BlockBehaviour.Properties.of().strength(4.0F, 4.0F)
                    .requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> GNEISS_COPPER_ORE = BLOCKS.registerSimpleBlock(
            "gneiss_copper_ore", BlockBehaviour.Properties.of().strength(4.0F, 4.0F)
                    .requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> GNEISS_GOLD_ORE = BLOCKS.registerSimpleBlock(
            "gneiss_gold_ore", BlockBehaviour.Properties.of().strength(4.0F, 4.0F)
                    .requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> GNEISS_IRON_ORE = BLOCKS.registerSimpleBlock(
            "gneiss_iron_ore", BlockBehaviour.Properties.of().strength(4.0F, 4.0F)
                    .requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> GNEISS_LITHIUM_ORE = BLOCKS.registerSimpleBlock(
            "gneiss_lithium_ore", BlockBehaviour.Properties.of().strength(4.0F, 4.0F)
                    .requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> GNEISS_URANIUM_ORE = BLOCKS.registerSimpleBlock(
            "gneiss_uranium_ore", BlockBehaviour.Properties.of().strength(4.0F, 4.0F)
                    .requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> GNEISS_SCHRABIDIUM_ORE = BLOCKS.registerSimpleBlock(
            "gneiss_schrabidium_ore", BlockBehaviour.Properties.of().strength(4.0F, 4.0F)
                    .requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> DEPTH_BORAX_ORE = BLOCKS.registerSimpleBlock(
            "depth_borax_ore", BlockBehaviour.Properties.of().strength(4.0F, 4.0F)
                    .requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> DEPTH_CINNEBAR_ORE = BLOCKS.registerSimpleBlock(
            "depth_cinnebar_ore", BlockBehaviour.Properties.of().strength(4.0F, 4.0F)
                    .requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> DEPTH_ZIRCONIUM_ORE = BLOCKS.registerSimpleBlock(
            "depth_zirconium_ore", BlockBehaviour.Properties.of().strength(4.0F, 4.0F)
                    .requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> BEDROCK_COLTAN_ORE = BLOCKS.registerSimpleBlock(
            "bedrock_coltan_ore", BlockBehaviour.Properties.of().strength(4.0F, 4.0F)
                    .requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> BEDROCK_OIL_ORE = BLOCKS.registerSimpleBlock(
            "bedrock_oil_ore", BlockBehaviour.Properties.of().strength(4.0F, 4.0F)
                    .requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> OIL_SAND_ORE = BLOCKS.registerSimpleBlock(
            "oil_sand_ore", BlockBehaviour.Properties.of().strength(4.0F, 4.0F)
                    .requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> URANIUM_SCORCHED_ORE = BLOCKS.registerSimpleBlock(
            "uranium_scorched_ore", BlockBehaviour.Properties.of().strength(4.0F, 4.0F)
                    .requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> METEOR_IRON_ORE = BLOCKS.registerSimpleBlock(
            "meteor_iron_ore", BlockBehaviour.Properties.of().strength(4.0F, 4.0F)
                    .requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> METEOR_COPPER_ORE = BLOCKS.registerSimpleBlock(
            "meteor_copper_ore", BlockBehaviour.Properties.of().strength(4.0F, 4.0F)
                    .requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> METEOR_COBALT_ORE = BLOCKS.registerSimpleBlock(
            "meteor_cobalt_ore", BlockBehaviour.Properties.of().strength(4.0F, 4.0F)
                    .requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> MOON_TURF = BLOCKS.registerSimpleBlock(
            "moon_turf", BlockBehaviour.Properties.of().strength(1.5F, 3.0F));
    public static final DeferredBlock<Block> MOON_DIRT = BLOCKS.registerSimpleBlock(
            "moon_dirt", BlockBehaviour.Properties.of().strength(1.5F, 3.0F));
    public static final DeferredBlock<Block> MOON_ROCK = BLOCKS.registerSimpleBlock(
            "moon_rock", BlockBehaviour.Properties.of().strength(1.5F, 3.0F));
    public static final DeferredBlock<Block> MOON_CHEESE_ORE = BLOCKS.registerSimpleBlock(
            "moon_cheese_ore", BlockBehaviour.Properties.of().strength(1.5F, 3.0F));
    public static final DeferredBlock<Block> MOON_SAPPHIRE_ORE = BLOCKS.registerSimpleBlock(
            "moon_sapphire_ore", BlockBehaviour.Properties.of().strength(1.5F, 3.0F));
    public static final DeferredBlock<Block> MOON_COPPER_ORE = BLOCKS.registerSimpleBlock(
            "moon_copper_ore", BlockBehaviour.Properties.of().strength(1.5F, 3.0F));
    public static final DeferredBlock<Block> MOON_TIN_ORE = BLOCKS.registerSimpleBlock(
            "moon_tin_ore", BlockBehaviour.Properties.of().strength(1.5F, 3.0F));
    public static final DeferredBlock<Block> CHEESE_BLOCK = BLOCKS.registerSimpleBlock(
            "cheese_block", BlockBehaviour.Properties.of().strength(1.5F, 3.0F));
    public static final DeferredBlock<Block> BLAST_FURNACE = BLOCKS.register("blast_furnace",
            () -> new MachineBlock(15, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(5.0F, 10.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<Block> PRESS = BLOCKS.register("press",
            () -> new MachineBlock(15, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(5.0F, 10.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<Block> ELECTRIC_PRESS = BLOCKS.register("electric_press",
            () -> new MachineBlock(15, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(5.0F, 10.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<Block> CRYSTALLIZER = BLOCKS.register("crystallizer",
            () -> new MachineBlock(15, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(5.0F, 10.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<Block> AUTOCRAFTER = BLOCKS.register("autocrafter",
            () -> new MachineBlock(15, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(5.0F, 10.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<Block> BOILER = BLOCKS.register("boiler",
            () -> new MachineBlock(15, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(5.0F, 10.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<Block> RADAR = BLOCKS.register("radar",
            () -> new MachineBlock(15, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(5.0F, 10.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<Block> MICROWAVE = BLOCKS.register("microwave",
            () -> new MachineBlock(15, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(5.0F, 10.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<Block> MINING_LASER = BLOCKS.register("mining_laser",
            () -> new MachineBlock(15, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(5.0F, 10.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<Block> FORCEFIELD = BLOCKS.register("forcefield",
            () -> new MachineBlock(15, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(5.0F, 10.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<Block> RADGEN = BLOCKS.register("radgen",
            () -> new MachineBlock(15, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(5.0F, 10.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<Block> RTG_FURNACE = BLOCKS.register("rtg_furnace",
            () -> new MachineBlock(15, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(5.0F, 10.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<Block> LARGE_TURBINE = BLOCKS.register("large_turbine",
            () -> new MachineBlock(15, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(5.0F, 10.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<Block> FENSU = BLOCKS.register("fensu",
            () -> new MachineBlock(15, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(5.0F, 10.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<Block> HBM_FLUID_TANK = BLOCKS.register("hbm_fluid_tank",
            () -> new MachineBlock(15, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(5.0F, 10.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<ExplosiveBlock> DYNAMITE = BLOCKS.register("dynamite",
            () -> new ExplosiveBlock(BlockBehaviour.Properties.of().strength(0.5F)));
    public static final DeferredBlock<ExplosiveBlock> C4_BLOCK = BLOCKS.register("c4_block",
            () -> new ExplosiveBlock(BlockBehaviour.Properties.of().strength(0.5F)));
    public static final DeferredBlock<ExplosiveBlock> MINE_HE = BLOCKS.register("mine_he",
            () -> new ExplosiveBlock(BlockBehaviour.Properties.of().strength(0.5F)));
    public static final DeferredBlock<ExplosiveBlock> MINE_AP = BLOCKS.register("mine_ap",
            () -> new ExplosiveBlock(BlockBehaviour.Properties.of().strength(0.5F)));
    public static final DeferredBlock<ExplosiveBlock> MINE_NAVAL = BLOCKS.register("mine_naval",
            () -> new ExplosiveBlock(BlockBehaviour.Properties.of().strength(0.5F)));
    public static final DeferredBlock<ExplosiveBlock> BOMB_EMP = BLOCKS.register("bomb_emp",
            () -> new ExplosiveBlock(BlockBehaviour.Properties.of().strength(0.5F)));
    public static final DeferredBlock<ExplosiveBlock> FISSURE_BOMB = BLOCKS.register("fissure_bomb",
            () -> new ExplosiveBlock(BlockBehaviour.Properties.of().strength(0.5F)));
    public static final DeferredBlock<ExplosiveBlock> NUKE_FATMAN = BLOCKS.register("nuke_fatman",
            () -> new ExplosiveBlock(BlockBehaviour.Properties.of().strength(0.5F)));
    public static final DeferredBlock<ExplosiveBlock> NUKE_N2 = BLOCKS.register("nuke_n2",
            () -> new ExplosiveBlock(BlockBehaviour.Properties.of().strength(0.5F)));
    public static final DeferredBlock<ExplosiveBlock> NUKE_SOLINIUM = BLOCKS.register("nuke_solinium",
            () -> new ExplosiveBlock(BlockBehaviour.Properties.of().strength(0.5F)));
    public static final DeferredBlock<ExplosiveBlock> TSAR_BOMBA = BLOCKS.register("tsar_bomba",
            () -> new ExplosiveBlock(BlockBehaviour.Properties.of().strength(0.5F)));
    public static final DeferredBlock<Block> SHREDDER = BLOCKS.register("shredder",
            () -> new MachineBlock(15, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(3.0F, 6.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<Block> HBM_REFINERY = BLOCKS.register("hbm_refinery",
            () -> new MachineBlock(15, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(3.0F, 6.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<Block> KEYFORGE = BLOCKS.register("keyforge",
            () -> new MachineBlock(15, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(3.0F, 6.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<Block> SIREN = BLOCKS.register("siren",
            () -> new MachineBlock(15, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(3.0F, 6.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<Block> SOLAR_BOILER = BLOCKS.register("solar_boiler",
            () -> new MachineBlock(15, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(3.0F, 6.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<Block> STORAGE_DRUM = BLOCKS.register("storage_drum",
            () -> new MachineBlock(15, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(3.0F, 6.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<Block> TRANSFORMER = BLOCKS.register("transformer",
            () -> new MachineBlock(15, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(3.0F, 6.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<Block> FUNNEL = BLOCKS.register("funnel",
            () -> new MachineBlock(15, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(3.0F, 6.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<Block> MACHINE_CONTROLLER = BLOCKS.register("machine_controller",
            () -> new MachineBlock(15, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(3.0F, 6.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<Block> HBM_DETECTOR = BLOCKS.register("hbm_detector",
            () -> new MachineBlock(15, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(3.0F, 6.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<Block> ENERGY_CONVERTER = BLOCKS.register("energy_converter",
            () -> new MachineBlock(15, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(3.0F, 6.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<Block> CHUNGUS = BLOCKS.register("chungus",
            () -> new MachineBlock(15, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(3.0F, 6.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<Block> ICF_PRESS = BLOCKS.register("icf_press",
            () -> new MachineBlock(15, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(3.0F, 6.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<Block> MISSILE_ASSEMBLY = BLOCKS.register("missile_assembly",
            () -> new MachineBlock(15, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(3.0F, 6.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<Block> SATLINKER = BLOCKS.register("satlinker",
            () -> new MachineBlock(15, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(3.0F, 6.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<Block> UF6_TANK = BLOCKS.register("uf6_tank",
            () -> new MachineBlock(15, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(3.0F, 6.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<Block> PUF6_TANK = BLOCKS.register("puf6_tank",
            () -> new MachineBlock(15, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(3.0F, 6.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<Block> CONCRETE_BLOCK = BLOCKS.registerSimpleBlock("concrete_block", BlockBehaviour.Properties.of().strength(2.0F, 6.0F));
    public static final DeferredBlock<Block> BRICK_CONCRETE_BLOCK = BLOCKS.registerSimpleBlock("brick_concrete_block", BlockBehaviour.Properties.of().strength(2.0F, 6.0F));
    public static final DeferredBlock<Block> CONCRETE_TILE_BLOCK = BLOCKS.registerSimpleBlock("concrete_tile_block", BlockBehaviour.Properties.of().strength(2.0F, 6.0F));
    public static final DeferredBlock<Block> TILE_LAB_BLOCK = BLOCKS.registerSimpleBlock("tile_lab_block", BlockBehaviour.Properties.of().strength(2.0F, 6.0F));
    public static final DeferredBlock<Block> FLUORESCENT_LAMP = BLOCKS.registerSimpleBlock("fluorescent_lamp", BlockBehaviour.Properties.of().strength(2.0F, 6.0F));
    public static final DeferredBlock<Block> FLOOD_LAMP = BLOCKS.registerSimpleBlock("flood_lamp", BlockBehaviour.Properties.of().strength(2.0F, 6.0F));
    public static final DeferredBlock<Block> CRATE_BLOCK = BLOCKS.registerSimpleBlock("crate_block", BlockBehaviour.Properties.of().strength(2.0F, 6.0F));
    public static final DeferredBlock<Block> BARREL_IRON_BLOCK = BLOCKS.registerSimpleBlock("barrel_iron_block", BlockBehaviour.Properties.of().strength(2.0F, 6.0F));
    public static final DeferredBlock<Block> BARREL_STEEL_BLOCK = BLOCKS.registerSimpleBlock("barrel_steel_block", BlockBehaviour.Properties.of().strength(2.0F, 6.0F));
    public static final DeferredBlock<Block> STEEL_WALL_BLOCK = BLOCKS.registerSimpleBlock("steel_wall_block", BlockBehaviour.Properties.of().strength(2.0F, 6.0F));
    public static final DeferredBlock<Block> STEEL_ROOF_BLOCK = BLOCKS.registerSimpleBlock("steel_roof_block", BlockBehaviour.Properties.of().strength(2.0F, 6.0F));
    public static final DeferredBlock<Block> FENCE_METAL_BLOCK = BLOCKS.registerSimpleBlock("fence_metal_block", BlockBehaviour.Properties.of().strength(2.0F, 6.0F));
    public static final DeferredBlock<Block> MARS_ROCK = BLOCKS.registerSimpleBlock("mars_rock", BlockBehaviour.Properties.of().strength(2.0F, 6.0F));
    public static final DeferredBlock<Block> MARS_COPPER_ORE = BLOCKS.registerSimpleBlock("mars_copper_ore", BlockBehaviour.Properties.of().strength(2.0F, 6.0F));
    public static final DeferredBlock<Block> MARS_TIN_ORE = BLOCKS.registerSimpleBlock("mars_tin_ore", BlockBehaviour.Properties.of().strength(2.0F, 6.0F));
    public static final DeferredBlock<Block> VENUS_ROCK = BLOCKS.registerSimpleBlock("venus_rock", BlockBehaviour.Properties.of().strength(2.0F, 6.0F));
    public static final DeferredBlock<Block> VENUS_COPPER_ORE = BLOCKS.registerSimpleBlock("venus_copper_ore", BlockBehaviour.Properties.of().strength(2.0F, 6.0F));
    public static final DeferredBlock<Block> ASTEROID_ROCK = BLOCKS.registerSimpleBlock("asteroid_rock", BlockBehaviour.Properties.of().strength(2.0F, 6.0F));
    public static final DeferredBlock<Block> ASTEROID_IRON_ORE = BLOCKS.registerSimpleBlock("asteroid_iron_ore", BlockBehaviour.Properties.of().strength(2.0F, 6.0F));
    public static final DeferredBlock<Block> ASTEROID_ALUMINUM_ORE = BLOCKS.registerSimpleBlock("asteroid_aluminum_ore", BlockBehaviour.Properties.of().strength(2.0F, 6.0F));
    public static final DeferredBlock<Block> DUNGEON_BRICK = BLOCKS.registerSimpleBlock("dungeon_brick", BlockBehaviour.Properties.of().strength(5.0F, 1200.0F));
    public static final DeferredBlock<Block> DUNGEON_BRICK_DARK = BLOCKS.registerSimpleBlock("dungeon_brick_dark", BlockBehaviour.Properties.of().strength(5.0F, 1200.0F));
    public static final DeferredBlock<Block> SHIP_HELM = BLOCKS.registerSimpleBlock("ship_helm", BlockBehaviour.Properties.of().strength(2.0F, 6.0F));
    public static final DeferredBlock<Block> SHIP_ENGINE = BLOCKS.registerSimpleBlock("ship_engine", BlockBehaviour.Properties.of().strength(2.0F, 6.0F));
    public static final DeferredBlock<Block> SHIP_FLOATER = BLOCKS.registerSimpleBlock("ship_floater", BlockBehaviour.Properties.of().strength(2.0F, 6.0F));
    public static final DeferredBlock<Block> SHIP_BALLOON = BLOCKS.registerSimpleBlock("ship_balloon", BlockBehaviour.Properties.of().strength(2.0F, 6.0F));
    public static final DeferredBlock<Block> SHIP_SEAT = BLOCKS.registerSimpleBlock("ship_seat", BlockBehaviour.Properties.of().strength(2.0F, 6.0F));
    public static final DeferredBlock<Block> SHIP_GAUGE = BLOCKS.registerSimpleBlock("ship_gauge", BlockBehaviour.Properties.of().strength(2.0F, 6.0F));
    public static final DeferredBlock<Block> SHIP_MARKER = BLOCKS.registerSimpleBlock("ship_marker", BlockBehaviour.Properties.of().strength(2.0F, 6.0F));
    public static final DeferredBlock<Block> SHIP_BUFFER = BLOCKS.registerSimpleBlock("ship_buffer", BlockBehaviour.Properties.of().strength(2.0F, 6.0F));
    public static final DeferredBlock<Block> MOON_IRON_ORE = BLOCKS.registerSimpleBlock("moon_iron_ore", BlockBehaviour.Properties.of().strength(3.0F, 3.0F));
    public static final DeferredBlock<Block> MARS_IRON_ORE = BLOCKS.registerSimpleBlock("mars_iron_ore", BlockBehaviour.Properties.of().strength(3.0F, 3.0F));
    public static final DeferredBlock<Block> MARS_DESH_ORE = BLOCKS.registerSimpleBlock("mars_desh_ore", BlockBehaviour.Properties.of().strength(3.0F, 3.0F));
    public static final DeferredBlock<Block> ASTEROID_ILMENITE_ORE = BLOCKS.registerSimpleBlock("asteroid_ilmenite_ore", BlockBehaviour.Properties.of().strength(3.0F, 3.0F));
    public static final DeferredBlock<Block> VENUS_ALUMINUM_ORE = BLOCKS.registerSimpleBlock("venus_aluminum_ore", BlockBehaviour.Properties.of().strength(3.0F, 3.0F));
    public static final DeferredBlock<Block> VENUS_TIN_ORE = BLOCKS.registerSimpleBlock("venus_tin_ore", BlockBehaviour.Properties.of().strength(3.0F, 3.0F));
    public static final DeferredBlock<Block> VENUS_SILICON_ORE = BLOCKS.registerSimpleBlock("venus_silicon_ore", BlockBehaviour.Properties.of().strength(3.0F, 3.0F));
    public static final DeferredBlock<Block> VENUS_GALENA_ORE = BLOCKS.registerSimpleBlock("venus_galena_ore", BlockBehaviour.Properties.of().strength(3.0F, 3.0F));
    public static final DeferredBlock<Block> VENUS_SOLAR_ORE = BLOCKS.registerSimpleBlock("venus_solar_ore", BlockBehaviour.Properties.of().strength(3.0F, 3.0F));
    public static final DeferredBlock<Block> VENUS_QUARTZ_ORE = BLOCKS.registerSimpleBlock("venus_quartz_ore", BlockBehaviour.Properties.of().strength(3.0F, 3.0F));
    public static final DeferredBlock<Block> AIR_LOCK_CONTROLLER = BLOCKS.registerSimpleBlock("air_lock_controller", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> AIR_LOCK_FRAME = BLOCKS.registerSimpleBlock("air_lock_frame", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> AIR_LOCK_SEAL = BLOCKS.registerSimpleBlock("air_lock_seal", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> ALU_WIRE = BLOCKS.registerSimpleBlock("alu_wire", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> ALU_WIRE_HEAVY = BLOCKS.registerSimpleBlock("alu_wire_heavy", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> ALU_WIRE_SWITCH = BLOCKS.registerSimpleBlock("alu_wire_switch", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> ALU_WIRE_SWITCH_HEAVY = BLOCKS.registerSimpleBlock("alu_wire_switch_heavy", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> ARCLAMP = BLOCKS.registerSimpleBlock("arclamp", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> BLOCK_ALUMINUM_GC = BLOCKS.registerSimpleBlock("block_aluminum_gc", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> BLOCK_COPPER_GC = BLOCKS.registerSimpleBlock("block_copper_gc", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> BLOCK_METEORIC_IRON_GC = BLOCKS.registerSimpleBlock("block_meteoric_iron_gc", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> BLOCK_TIN_GC = BLOCKS.registerSimpleBlock("block_tin_gc", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> BLOCK_SILICON_GC = BLOCKS.registerSimpleBlock("block_silicon_gc", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> DECO_BLOCK_0 = BLOCKS.registerSimpleBlock("deco_block_0", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> DECO_BLOCK_1 = BLOCKS.registerSimpleBlock("deco_block_1", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> ORE_ALUMINUM_GC = BLOCKS.registerSimpleBlock("ore_aluminum_gc", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> ORE_COPPER_GC = BLOCKS.registerSimpleBlock("ore_copper_gc", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> ORE_SILICON = BLOCKS.registerSimpleBlock("ore_silicon", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> ORE_TIN_GC = BLOCKS.registerSimpleBlock("ore_tin_gc", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> BRICKS = BLOCKS.registerSimpleBlock("bricks", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> CHEESESTONE = BLOCKS.registerSimpleBlock("cheesestone", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> COPPERMOON = BLOCKS.registerSimpleBlock("coppermoon", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> MOONDIRT = BLOCKS.registerSimpleBlock("moondirt", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> MOONGRASS = BLOCKS.registerSimpleBlock("moongrass", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> MOONSTONE = BLOCKS.registerSimpleBlock("moonstone", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> SAPPHIREMOON = BLOCKS.registerSimpleBlock("sapphiremoon", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> TINMOON = BLOCKS.registerSimpleBlock("tinmoon", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> LOADER = BLOCKS.registerSimpleBlock("loader", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> UNLOADER = BLOCKS.registerSimpleBlock("unloader", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> CHEESE = BLOCKS.registerSimpleBlock("cheese", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> COLLECTOR = BLOCKS.registerSimpleBlock("collector", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> CONCEALED_DETECTOR = BLOCKS.registerSimpleBlock("concealed_detector", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> CONCEALED_REDSTONE = BLOCKS.registerSimpleBlock("concealed_redstone", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> CONCEALED_REPEATER = BLOCKS.registerSimpleBlock("concealed_repeater", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> CRUDE_OIL = BLOCKS.registerSimpleBlock("crude_oil", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> CRUDE_OIL_MOVING = BLOCKS.registerSimpleBlock("crude_oil_moving", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> CRUDE_OIL_STILL = BLOCKS.registerSimpleBlock("crude_oil_still", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> DISHBASE = BLOCKS.registerSimpleBlock("dishbase", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> DISTRIBUTOR = BLOCKS.registerSimpleBlock("distributor", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> CRYOGENIC_CHAMBER = BLOCKS.registerSimpleBlock("cryogenic_chamber", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> LAUNCH_PAD = BLOCKS.registerSimpleBlock("launch_pad", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> SOLAR = BLOCKS.registerSimpleBlock("solar", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> SPACE_STATION_BASE = BLOCKS.registerSimpleBlock("space_station_base", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> FILLED = BLOCKS.registerSimpleBlock("filled", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> EMERGENCY_BOX = BLOCKS.registerSimpleBlock("emergency_box", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> COPPER_CABLE = BLOCKS.registerSimpleBlock("copper_cable", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> GLASS_FIBRE_CABLE = BLOCKS.registerSimpleBlock("glass_fibre_cable", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> GOLD_CABLE = BLOCKS.registerSimpleBlock("gold_cable", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> HV_CABLE = BLOCKS.registerSimpleBlock("hv_cable", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> LV_CABLE = BLOCKS.registerSimpleBlock("lv_cable", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> ME_CABLE = BLOCKS.registerSimpleBlock("me_cable", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> PIPE_FLUIDS_COBBLESTONE = BLOCKS.registerSimpleBlock("pipe_fluids_cobblestone", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> PIPE_FLUIDS_STONE = BLOCKS.registerSimpleBlock("pipe_fluids_stone", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> PIPE_ITEMS_COBBLESTONE = BLOCKS.registerSimpleBlock("pipe_items_cobblestone", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> PIPE_ITEMS_STONE = BLOCKS.registerSimpleBlock("pipe_items_stone", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> PIPE_POWER_GOLD = BLOCKS.registerSimpleBlock("pipe_power_gold", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> PIPE_POWER_STONE = BLOCKS.registerSimpleBlock("pipe_power_stone", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> FALLEN_METEOR = BLOCKS.registerSimpleBlock("fallen_meteor", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> FLUID_PIPE_PULL = BLOCKS.registerSimpleBlock("fluid_pipe_pull", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> FLUID_TANK = BLOCKS.registerSimpleBlock("fluid_tank", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> FUEL_BLOCK = BLOCKS.registerSimpleBlock("fuel_block", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> GLOWSTONE_TORCH = BLOCKS.registerSimpleBlock("glowstone_torch", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> GRATING = BLOCKS.registerSimpleBlock("grating", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> BUGGY_FUELER = BLOCKS.registerSimpleBlock("buggy_fueler", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> CARGO_PAD = BLOCKS.registerSimpleBlock("cargo_pad", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> LANDING_PAD = BLOCKS.registerSimpleBlock("landing_pad", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> LANDING_PAD_FULL = BLOCKS.registerSimpleBlock("landing_pad_full", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> 0 = BLOCKS.registerSimpleBlock("0", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> 1 = BLOCKS.registerSimpleBlock("1", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> 2 = BLOCKS.registerSimpleBlock("2", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> 3 = BLOCKS.registerSimpleBlock("3", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> 7 = BLOCKS.registerSimpleBlock("7", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> 8 = BLOCKS.registerSimpleBlock("8", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> 4 = BLOCKS.registerSimpleBlock("4", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> 5 = BLOCKS.registerSimpleBlock("5", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> 6 = BLOCKS.registerSimpleBlock("6", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> 10 = BLOCKS.registerSimpleBlock("10", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> 9 = BLOCKS.registerSimpleBlock("9", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> 11 = BLOCKS.registerSimpleBlock("11", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> MAGNETIC_TABLE = BLOCKS.registerSimpleBlock("magnetic_table", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> MOON_STAIRS_BRICK = BLOCKS.registerSimpleBlock("moon_stairs_brick", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> MOON_STAIRS_STONE = BLOCKS.registerSimpleBlock("moon_stairs_stone", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> ORE_COPPER = BLOCKS.registerSimpleBlock("ore_copper", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> ORE_TIN = BLOCKS.registerSimpleBlock("ore_tin", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> PANEL_LIGHTING_0 = BLOCKS.registerSimpleBlock("panel_lighting_0", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> PANEL_LIGHTING_1 = BLOCKS.registerSimpleBlock("panel_lighting_1", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> PANEL_LIGHTING_2 = BLOCKS.registerSimpleBlock("panel_lighting_2", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> PANEL_LIGHTING_3 = BLOCKS.registerSimpleBlock("panel_lighting_3", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> PANEL_LIGHTING_4 = BLOCKS.registerSimpleBlock("panel_lighting_4", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> PARACHEST = BLOCKS.registerSimpleBlock("parachest", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> PLATFORM = BLOCKS.registerSimpleBlock("platform", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> ROCKET_WORKBENCH = BLOCKS.registerSimpleBlock("rocket_workbench", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> BIRCH = BLOCKS.registerSimpleBlock("birch", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> JUNGLE = BLOCKS.registerSimpleBlock("jungle", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> OAK = BLOCKS.registerSimpleBlock("oak", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> SPRUCE = BLOCKS.registerSimpleBlock("spruce", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> SEALER = BLOCKS.registerSimpleBlock("sealer", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> MOON_BRICKS_SLAB = BLOCKS.registerSimpleBlock("moon_bricks_slab", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> MOON_SLAB = BLOCKS.registerSimpleBlock("moon_slab", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> TIN_SLAB_1 = BLOCKS.registerSimpleBlock("tin_slab_1", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> TIN_SLAB_2 = BLOCKS.registerSimpleBlock("tin_slab_2", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> ADVANCED_SOLAR = BLOCKS.registerSimpleBlock("advanced_solar", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> BASIC_SOLAR = BLOCKS.registerSimpleBlock("basic_solar", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> SPACE_GLASS_CLEAR = BLOCKS.registerSimpleBlock("space_glass_clear", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> SPACE_GLASS_VANILLA = BLOCKS.registerSimpleBlock("space_glass_vanilla", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> SPACE_GLASS_STRONG = BLOCKS.registerSimpleBlock("space_glass_strong", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> SPIN_THRUSTER = BLOCKS.registerSimpleBlock("spin_thruster", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> TELEMETRY = BLOCKS.registerSimpleBlock("telemetry", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> TIN_STAIRS_1 = BLOCKS.registerSimpleBlock("tin_stairs_1", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> TIN_STAIRS_2 = BLOCKS.registerSimpleBlock("tin_stairs_2", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> TREASURE_CHEST = BLOCKS.registerSimpleBlock("treasure_chest", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> UNLIT_TORCH = BLOCKS.registerSimpleBlock("unlit_torch", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> UNLIT_TORCH_STONE = BLOCKS.registerSimpleBlock("unlit_torch_stone", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> UNLIT_TORCH_LIT = BLOCKS.registerSimpleBlock("unlit_torch_lit", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> UNLIT_TORCH_STONE_LIT = BLOCKS.registerSimpleBlock("unlit_torch_stone_lit", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> VIEW_SCREEN = BLOCKS.registerSimpleBlock("view_screen", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> MOON = BLOCKS.registerSimpleBlock("moon", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> MOON_BRICKS = BLOCKS.registerSimpleBlock("moon_bricks", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> TIN = BLOCKS.registerSimpleBlock("tin", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> COMPACT_WORKBENCH = BLOCKS.registerSimpleBlock("compact_workbench", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> ASTEROID_ROCK_0 = BLOCKS.registerSimpleBlock("asteroid_rock_0", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> ASTEROID_ROCK_1 = BLOCKS.registerSimpleBlock("asteroid_rock_1", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> ASTEROID_ROCK_2 = BLOCKS.registerSimpleBlock("asteroid_rock_2", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> ORE_ALUMINUM_ASTEROIDS = BLOCKS.registerSimpleBlock("ore_aluminum_asteroids", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> ORE_ILMENITE_ASTEROIDS = BLOCKS.registerSimpleBlock("ore_ilmenite_asteroids", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> ORE_IRON_ASTEROIDS = BLOCKS.registerSimpleBlock("ore_iron_asteroids", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> ASTEROID_DECO = BLOCKS.registerSimpleBlock("asteroid_deco", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> BEAM_RECEIVER = BLOCKS.registerSimpleBlock("beam_receiver", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> BEAM_REFLECTOR = BLOCKS.registerSimpleBlock("beam_reflector", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> CAVERN_VINES = BLOCKS.registerSimpleBlock("cavern_vines", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> CRASHED_PROBE = BLOCKS.registerSimpleBlock("crashed_probe", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> CREEPER_EGG = BLOCKS.registerSimpleBlock("creeper_egg", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> DENSE_ICE = BLOCKS.registerSimpleBlock("dense_ice", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> LASER_TURRET = BLOCKS.registerSimpleBlock("laser_turret", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> COPPERMARS = BLOCKS.registerSimpleBlock("coppermars", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> DESHMARS = BLOCKS.registerSimpleBlock("deshmars", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> IRONMARS = BLOCKS.registerSimpleBlock("ironmars", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> MARSCOBBLESTONE = BLOCKS.registerSimpleBlock("marscobblestone", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> MARSDECO = BLOCKS.registerSimpleBlock("marsdeco", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> MARSDIRT = BLOCKS.registerSimpleBlock("marsdirt", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> MARSDUNGEON = BLOCKS.registerSimpleBlock("marsdungeon", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> MARSGRASS = BLOCKS.registerSimpleBlock("marsgrass", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> MARSSTONE = BLOCKS.registerSimpleBlock("marsstone", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> TINMARS = BLOCKS.registerSimpleBlock("tinmars", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> MARS_STAIRS_BRICK = BLOCKS.registerSimpleBlock("mars_stairs_brick", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> MARS_STAIRS_COBBLESTONE = BLOCKS.registerSimpleBlock("mars_stairs_cobblestone", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> MINER_BASE = BLOCKS.registerSimpleBlock("miner_base", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> MINER_BASE_FULL = BLOCKS.registerSimpleBlock("miner_base_full", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> MARS_BRICKS_SLAB = BLOCKS.registerSimpleBlock("mars_bricks_slab", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> MARS_SLAB = BLOCKS.registerSimpleBlock("mars_slab", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> ASTEROIDS_SLAB = BLOCKS.registerSimpleBlock("asteroids_slab", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> BLUE = BLOCKS.registerSimpleBlock("blue", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> RED = BLOCKS.registerSimpleBlock("red", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> YELLOW = BLOCKS.registerSimpleBlock("yellow", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> SLUDGE = BLOCKS.registerSimpleBlock("sludge", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> SOLAR_ARRAY_CONTROLLER = BLOCKS.registerSimpleBlock("solar_array_controller", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> SOLAR_ARRAY_MODULE = BLOCKS.registerSimpleBlock("solar_array_module", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> SPOUT = BLOCKS.registerSimpleBlock("spout", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> SULPHURIC_ACID = BLOCKS.registerSimpleBlock("sulphuric_acid", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> TELEPAD_SHORT = BLOCKS.registerSimpleBlock("telepad_short", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> TREASURE_T2 = BLOCKS.registerSimpleBlock("treasure_t2", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> TREASURE_T3 = BLOCKS.registerSimpleBlock("treasure_t3", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> DUNGEON_BRICK_VENUS_1 = BLOCKS.registerSimpleBlock("dungeon_brick_venus_1", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> DUNGEON_BRICK_VENUS_2 = BLOCKS.registerSimpleBlock("dungeon_brick_venus_2", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> VENUS_ORE_ALUMINUM = BLOCKS.registerSimpleBlock("venus_ore_aluminum", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> VENUS_ORE_COPPER = BLOCKS.registerSimpleBlock("venus_ore_copper", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> VENUS_ORE_GALENA = BLOCKS.registerSimpleBlock("venus_ore_galena", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> VENUS_ORE_QUARTZ = BLOCKS.registerSimpleBlock("venus_ore_quartz", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> VENUS_ORE_SILICON = BLOCKS.registerSimpleBlock("venus_ore_silicon", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> VENUS_ORE_SOLAR = BLOCKS.registerSimpleBlock("venus_ore_solar", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> VENUS_ORE_TIN = BLOCKS.registerSimpleBlock("venus_ore_tin", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> VENUS_ROCK_0 = BLOCKS.registerSimpleBlock("venus_rock_0", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> VENUS_ROCK_1 = BLOCKS.registerSimpleBlock("venus_rock_1", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> VENUS_ROCK_2 = BLOCKS.registerSimpleBlock("venus_rock_2", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> VENUS_ROCK_3 = BLOCKS.registerSimpleBlock("venus_rock_3", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> VENUS_ROCK_SCORCHED = BLOCKS.registerSimpleBlock("venus_rock_scorched", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> WALKWAY = BLOCKS.registerSimpleBlock("walkway", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> WALKWAY_PIPE = BLOCKS.registerSimpleBlock("walkway_pipe", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> WALKWAY_WIRE = BLOCKS.registerSimpleBlock("walkway_wire", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> MARS = BLOCKS.registerSimpleBlock("mars", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> MARS_BRICKS = BLOCKS.registerSimpleBlock("mars_bricks", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> WEB_TORCH_0 = BLOCKS.registerSimpleBlock("web_torch_0", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> WEB_TORCH_1 = BLOCKS.registerSimpleBlock("web_torch_1", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> MERCURY_SURFACE = BLOCKS.registerSimpleBlock("mercury_surface", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> MERCURY_SUBSURFACE = BLOCKS.registerSimpleBlock("mercury_subsurface", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> MERCURY_STONE = BLOCKS.registerSimpleBlock("mercury_stone", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> MERCURY_IRON_ORE = BLOCKS.registerSimpleBlock("mercury_iron_ore", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> MERCURY_NICKEL_ORE = BLOCKS.registerSimpleBlock("mercury_nickel_ore", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> MERCURY_MAGNESIUM_ORE = BLOCKS.registerSimpleBlock("mercury_magnesium_ore", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> DECO_COBALTUM = BLOCKS.registerSimpleBlock("deco_cobaltum", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> DECO_MAGNESIUM = BLOCKS.registerSimpleBlock("deco_magnesium", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> DECO_NICKEL = BLOCKS.registerSimpleBlock("deco_nickel", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> DECO_COPPER = BLOCKS.registerSimpleBlock("deco_copper", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> DECO_ALUMINUM = BLOCKS.registerSimpleBlock("deco_aluminum", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> COBALT_BLOCK = BLOCKS.registerSimpleBlock("cobalt_block", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> NICKEL_BLOCK = BLOCKS.registerSimpleBlock("nickel_block", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> MAGNESIUM_BLOCK = BLOCKS.registerSimpleBlock("magnesium_block", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> COBALTUM_ORE = BLOCKS.registerSimpleBlock("cobaltum_ore", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> NICKEL_ORE = BLOCKS.registerSimpleBlock("nickel_ore", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> COAL_ORE = BLOCKS.registerSimpleBlock("coal_ore", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> IRON_ORE = BLOCKS.registerSimpleBlock("iron_ore", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> GOLD_ORE = BLOCKS.registerSimpleBlock("gold_ore", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> REDSTONE_ORE = BLOCKS.registerSimpleBlock("redstone_ore", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> LAPIS_ORE = BLOCKS.registerSimpleBlock("lapis_ore", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> DIAMOND_ORE = BLOCKS.registerSimpleBlock("diamond_ore", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> COPPER_ORE = BLOCKS.registerSimpleBlock("copper_ore", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> QUARTZ_ORE = BLOCKS.registerSimpleBlock("quartz_ore", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> OXYGEN_ICE = BLOCKS.registerSimpleBlock("oxygen_ice", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> NITROGEN_ICE = BLOCKS.registerSimpleBlock("nitrogen_ice", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> METHANE_ICE = BLOCKS.registerSimpleBlock("methane_ice", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> HYDROGEN_ICE = BLOCKS.registerSimpleBlock("hydrogen_ice", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> DRY_ICE = BLOCKS.registerSimpleBlock("dry_ice", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> DRY_LEAVES = BLOCKS.registerSimpleBlock("dry_leaves", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> FUTUREGLASS_NONE = BLOCKS.registerSimpleBlock("futureglass_none", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> FUTUREGLASS_BLACK = BLOCKS.registerSimpleBlock("futureglass_black", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> FUTUREGLASS_RED = BLOCKS.registerSimpleBlock("futureglass_red", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> FUTUREGLASS_GREEN = BLOCKS.registerSimpleBlock("futureglass_green", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> FUTUREGLASS_BROWN = BLOCKS.registerSimpleBlock("futureglass_brown", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> FUTUREGLASS_BLUE = BLOCKS.registerSimpleBlock("futureglass_blue", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> FUTUREGLASS_PURPLE = BLOCKS.registerSimpleBlock("futureglass_purple", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> FUTUREGLASS_CYAN = BLOCKS.registerSimpleBlock("futureglass_cyan", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> FUTUREGLASS_LIGHTGRAY = BLOCKS.registerSimpleBlock("futureglass_lightgray", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> FUTUREGLASS_GRAY = BLOCKS.registerSimpleBlock("futureglass_gray", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> FUTUREGLASS_PINK = BLOCKS.registerSimpleBlock("futureglass_pink", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> FUTUREGLASS_LIME = BLOCKS.registerSimpleBlock("futureglass_lime", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> FUTUREGLASS_YELLOW = BLOCKS.registerSimpleBlock("futureglass_yellow", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> FUTUREGLASS_LIGHTBLUE = BLOCKS.registerSimpleBlock("futureglass_lightblue", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> FUTUREGLASS_MAGNETA = BLOCKS.registerSimpleBlock("futureglass_magneta", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> FUTUREGLASS_ORANGE = BLOCKS.registerSimpleBlock("futureglass_orange", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> FUTUREGLASS_WHITE = BLOCKS.registerSimpleBlock("futureglass_white", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> MARS_DIAMOND = BLOCKS.registerSimpleBlock("mars_diamond", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> MARS_GOLD = BLOCKS.registerSimpleBlock("mars_gold", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> MARS_COAL = BLOCKS.registerSimpleBlock("mars_coal", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> MARS_REDSTONE = BLOCKS.registerSimpleBlock("mars_redstone", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> MARS_SILICON = BLOCKS.registerSimpleBlock("mars_silicon", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> MARS_ALUMINUM = BLOCKS.registerSimpleBlock("mars_aluminum", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> CERES_GRUNT = BLOCKS.registerSimpleBlock("ceres_grunt", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> CERES_SUBGRUNT = BLOCKS.registerSimpleBlock("ceres_subgrunt", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> CERES_DOLOMITE_ORE = BLOCKS.registerSimpleBlock("ceres_dolomite_ore", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> CERES_METEORICIRON_ORE = BLOCKS.registerSimpleBlock("ceres_meteoriciron_ore", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> CERES_DUNGEON_TOP = BLOCKS.registerSimpleBlock("ceres_dungeon_top", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> CERES_DUNGEON_FLOOR = BLOCKS.registerSimpleBlock("ceres_dungeon_floor", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> PLUTO_GRUNT = BLOCKS.registerSimpleBlock("pluto_grunt", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> PLUTO_SUBGRUNT = BLOCKS.registerSimpleBlock("pluto_subgrunt", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> PLUTO_STONE = BLOCKS.registerSimpleBlock("pluto_stone", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> HAUMEA_GROUND = BLOCKS.registerSimpleBlock("haumea_ground", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> HAUMEA_STONE = BLOCKS.registerSimpleBlock("haumea_stone", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> HAUMEA_COBBLESTONE = BLOCKS.registerSimpleBlock("haumea_cobblestone", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> HAUMEA_ALUMINUM_ORE = BLOCKS.registerSimpleBlock("haumea_aluminum_ore", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> PHOBOS_REGOLITE = BLOCKS.registerSimpleBlock("phobos_regolite", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> PHOBOS_STONE = BLOCKS.registerSimpleBlock("phobos_stone", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> PHOBOS_IRON_ORE = BLOCKS.registerSimpleBlock("phobos_iron_ore", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> PHOBOS_METEORICIRON_ORE = BLOCKS.registerSimpleBlock("phobos_meteoriciron_ore", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> PHOBOS_NICKEL_ORE = BLOCKS.registerSimpleBlock("phobos_nickel_ore", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> PHOBOS_DESH_ORE = BLOCKS.registerSimpleBlock("phobos_desh_ore", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> IO_GRUNT = BLOCKS.registerSimpleBlock("io_grunt", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> IO_STONE = BLOCKS.registerSimpleBlock("io_stone", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> IO_ASH = BLOCKS.registerSimpleBlock("io_ash", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> IO_COPPER_ORE = BLOCKS.registerSimpleBlock("io_copper_ore", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> IO_SULFUR_ORE = BLOCKS.registerSimpleBlock("io_sulfur_ore", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> IO_VOLCANIC_ORE = BLOCKS.registerSimpleBlock("io_volcanic_ore", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> IO_LAVA_GEYSER = BLOCKS.registerSimpleBlock("io_lava_geyser", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> IO_SULFUR_GEYSER = BLOCKS.registerSimpleBlock("io_sulfur_geyser", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> IO_TOP = BLOCKS.registerSimpleBlock("io_top", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> IO_FLOOR = BLOCKS.registerSimpleBlock("io_floor", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> IO_DUNGEON_BRICKS = BLOCKS.registerSimpleBlock("io_dungeon_bricks", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> EUROPA_SURFACE_ICE_2 = BLOCKS.registerSimpleBlock("europa_surface_ice_2", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> EUROPA_GRUNT = BLOCKS.registerSimpleBlock("europa_grunt", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> EUROPA_STONE = BLOCKS.registerSimpleBlock("europa_stone", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> EUROPA_BROWN_ICE = BLOCKS.registerSimpleBlock("europa_brown_ice", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> EUROPA_EMERALD_ORE = BLOCKS.registerSimpleBlock("europa_emerald_ore", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> EUROPA_SILICON_ORE = BLOCKS.registerSimpleBlock("europa_silicon_ore", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> EUROPA_ALUMINUM_ORE = BLOCKS.registerSimpleBlock("europa_aluminum_ore", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> EUROPA_GEYSER = BLOCKS.registerSimpleBlock("europa_geyser", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> EUROPA_UWGEYSER = BLOCKS.registerSimpleBlock("europa_uwgeyser", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> GANYMEDE_GRUNT = BLOCKS.registerSimpleBlock("ganymede_grunt", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> GANYMEDE_STONE = BLOCKS.registerSimpleBlock("ganymede_stone", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> GANYMEDE_MAGNESIUM_ORE = BLOCKS.registerSimpleBlock("ganymede_magnesium_ore", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> GANYMEDE_TITANIUM_ORE = BLOCKS.registerSimpleBlock("ganymede_titanium_ore", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> CALLISTO_GRUNT = BLOCKS.registerSimpleBlock("callisto_grunt", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> CALLISTO_STONE = BLOCKS.registerSimpleBlock("callisto_stone", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> ENCELADUS_SNOW = BLOCKS.registerSimpleBlock("enceladus_snow", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> ENCELADUS_GRUNT = BLOCKS.registerSimpleBlock("enceladus_grunt", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> ENCELADUS_COAL_ORE = BLOCKS.registerSimpleBlock("enceladus_coal_ore", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> ENCELADUS_CRYSTAL = BLOCKS.registerSimpleBlock("enceladus_crystal", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> TITAN_GRUNT = BLOCKS.registerSimpleBlock("titan_grunt", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> TITAN_SUBGRUNT = BLOCKS.registerSimpleBlock("titan_subgrunt", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> TITAN_STONE = BLOCKS.registerSimpleBlock("titan_stone", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> TITAN_SAPPHIRE_ORE = BLOCKS.registerSimpleBlock("titan_sapphire_ore", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> TITAN_EMERALD_ORE = BLOCKS.registerSimpleBlock("titan_emerald_ore", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> TITAN_DIAMOND_ORE = BLOCKS.registerSimpleBlock("titan_diamond_ore", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> TITAN_COAL_ORE = BLOCKS.registerSimpleBlock("titan_coal_ore", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> TITAN_LAPIS_ORE = BLOCKS.registerSimpleBlock("titan_lapis_ore", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> TITAN_REDSTONE_ORE = BLOCKS.registerSimpleBlock("titan_redstone_ore", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> MIRANDA_GRUNT = BLOCKS.registerSimpleBlock("miranda_grunt", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> MIRANDA_SUBGRUNT = BLOCKS.registerSimpleBlock("miranda_subgrunt", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> MIRANDA_STONE = BLOCKS.registerSimpleBlock("miranda_stone", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> MIRANDA_ICE = BLOCKS.registerSimpleBlock("miranda_ice", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> MIRANDA_IRON_ORE = BLOCKS.registerSimpleBlock("miranda_iron_ore", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> MIRANDA_DOLOMITE_ORE = BLOCKS.registerSimpleBlock("miranda_dolomite_ore", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> MIRANDA_DIAMOND_ORE = BLOCKS.registerSimpleBlock("miranda_diamond_ore", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> MIRANDA_QUARTZ_ORE = BLOCKS.registerSimpleBlock("miranda_quartz_ore", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> MIRANDA_COBALT_ORE = BLOCKS.registerSimpleBlock("miranda_cobalt_ore", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> MIRANDA_NICKEL_ORE = BLOCKS.registerSimpleBlock("miranda_nickel_ore", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> TRITON_GRUNT = BLOCKS.registerSimpleBlock("triton_grunt", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> TRITON_SUBGRUNT = BLOCKS.registerSimpleBlock("triton_subgrunt", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> TRITON_STONE = BLOCKS.registerSimpleBlock("triton_stone", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> TRITON_GEYSER = BLOCKS.registerSimpleBlock("triton_geyser", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> TRITON_GEYSER_2 = BLOCKS.registerSimpleBlock("triton_geyser_2", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> PROXIMA_B_SURFACE = BLOCKS.registerSimpleBlock("proxima_b_surface", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> PROXIMA_B_SUBSURFACE = BLOCKS.registerSimpleBlock("proxima_b_subsurface", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> PROXIMA_B_STONE = BLOCKS.registerSimpleBlock("proxima_b_stone", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> PROXIMA_B_ICE_SURFACE = BLOCKS.registerSimpleBlock("proxima_b_ice_surface", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> PROXIMA_B_ASH_ROCK = BLOCKS.registerSimpleBlock("proxima_b_ash_rock", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> PROXIMA_B_GOLD_ORE = BLOCKS.registerSimpleBlock("proxima_b_gold_ore", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> PROXIMA_B_TIN_ORE = BLOCKS.registerSimpleBlock("proxima_b_tin_ore", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> PROXIMA_B_COPPER_ORE = BLOCKS.registerSimpleBlock("proxima_b_copper_ore", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> PROXIMA_B_COAL_ORE = BLOCKS.registerSimpleBlock("proxima_b_coal_ore", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> PROXIMA_B_SILICON_ORE = BLOCKS.registerSimpleBlock("proxima_b_silicon_ore", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> PROXIMA_B_DIAMOND_ORE = BLOCKS.registerSimpleBlock("proxima_b_diamond_ore", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> PROXIMA_B_ROCKY_SURFACE = BLOCKS.registerSimpleBlock("proxima_b_rocky_surface", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> PROXIMA_B_MUSHROOM_SKIN = BLOCKS.registerSimpleBlock("proxima_b_mushroom_skin", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> PROXIMA_B_MUSHROOM_GEYSER = BLOCKS.registerSimpleBlock("proxima_b_mushroom_geyser", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> PROXIMA_B_MUD = BLOCKS.registerSimpleBlock("proxima_b_mud", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> PROXIMA_B_MUSHROOM_LOG = BLOCKS.registerSimpleBlock("proxima_b_mushroom_log", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> PROXIMA_B_GRASSES = BLOCKS.registerSimpleBlock("proxima_b_grasses", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> PROXIMA_B_TALLGRASS = BLOCKS.registerSimpleBlock("proxima_b_tallgrass", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> PROXIMA_B_TALLGRASS_2 = BLOCKS.registerSimpleBlock("proxima_b_tallgrass_2", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> PROXIMA_B_LOG_1 = BLOCKS.registerSimpleBlock("proxima_b_log_1", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> PROXIMA_B_LOG_2 = BLOCKS.registerSimpleBlock("proxima_b_log_2", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> BARNARDA_C_GRASS = BLOCKS.registerSimpleBlock("barnarda_c_grass", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> BARNARDA_C_DIRT = BLOCKS.registerSimpleBlock("barnarda_c_dirt", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> BARNARDA_C_STONE = BLOCKS.registerSimpleBlock("barnarda_c_stone", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> BARNARDA_C_SANDSTONE = BLOCKS.registerSimpleBlock("barnarda_c_sandstone", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> BARNARDA_C_DIRT_1 = BLOCKS.registerSimpleBlock("barnarda_c_dirt_1", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> BARNARDA_C_COBBLESTONE = BLOCKS.registerSimpleBlock("barnarda_c_cobblestone", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> BARNARDA_C_STONE_BRICKS = BLOCKS.registerSimpleBlock("barnarda_c_stone_bricks", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> BARNARDA_C_OAK_PLANKS = BLOCKS.registerSimpleBlock("barnarda_c_oak_planks", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> BARNARDA_C_SAND = BLOCKS.registerSimpleBlock("barnarda_c_sand", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> BARNARDA_C_TEST_LOG = BLOCKS.registerSimpleBlock("barnarda_c_test_log", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> BARNARDA_C_TEST_GLOW_LOG = BLOCKS.registerSimpleBlock("barnarda_c_test_glow_log", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> BARNARDA_C_TALL_GRASS = BLOCKS.registerSimpleBlock("barnarda_c_tall_grass", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> BARNARDA_C_HOPPER_FLOWER = BLOCKS.registerSimpleBlock("barnarda_c_hopper_flower", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> BARNARDA_C_GREEN_FERN = BLOCKS.registerSimpleBlock("barnarda_c_green_fern", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> BARNARDA_C_RED_FERN = BLOCKS.registerSimpleBlock("barnarda_c_red_fern", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> BARNARDA_C_LIGHT_BALLS = BLOCKS.registerSimpleBlock("barnarda_c_light_balls", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> BARNARDA_C_LEAVES_BALLS = BLOCKS.registerSimpleBlock("barnarda_c_leaves_balls", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> BARNARDA_C_DESERT_DOWN = BLOCKS.registerSimpleBlock("barnarda_c_desert_down", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> BARNARDA_C_DESERT_UP = BLOCKS.registerSimpleBlock("barnarda_c_desert_up", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> BARNARDA_C_YELLOW_GRASS_DOWN = BLOCKS.registerSimpleBlock("barnarda_c_yellow_grass_down", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> BARNARDA_C_YELLOW_GRASS_UP = BLOCKS.registerSimpleBlock("barnarda_c_yellow_grass_up", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> BARNARDA_C_VIOLET_SAPLING = BLOCKS.registerSimpleBlock("barnarda_c_violet_sapling", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> BARNARDA_C_LEAVES_1 = BLOCKS.registerSimpleBlock("barnarda_c_leaves_1", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> BARNARDA_C_FARMLAND = BLOCKS.registerSimpleBlock("barnarda_c_farmland", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> BARNARDA_C_GLOW_DANDELIONS = BLOCKS.registerSimpleBlock("barnarda_c_glow_dandelions", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> BARNARDA_C_VIOLET_TRAPDOOR = BLOCKS.registerSimpleBlock("barnarda_c_violet_trapdoor", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> BARNARDA_C_CACTUS = BLOCKS.registerSimpleBlock("barnarda_c_cactus", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> BARNARDA_C1_SNOWY_SURFACE = BLOCKS.registerSimpleBlock("barnarda_c1_snowy_surface", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> BARNARDA_C1_SNOWY_SUBSURFACE = BLOCKS.registerSimpleBlock("barnarda_c1_snowy_subsurface", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> BARNARDA_C1_ICY_SUBSURFACE = BLOCKS.registerSimpleBlock("barnarda_c1_icy_subsurface", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> BARNARDA_C1_STONE = BLOCKS.registerSimpleBlock("barnarda_c1_stone", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> BARNARDA_C1_ONYX_ORE = BLOCKS.registerSimpleBlock("barnarda_c1_onyx_ore", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> BARNARDA_C1_IRON_ORE = BLOCKS.registerSimpleBlock("barnarda_c1_iron_ore", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> BARNARDA_C1_COPPER_ORE = BLOCKS.registerSimpleBlock("barnarda_c1_copper_ore", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> BARNARDA_C1_TIN_ORE = BLOCKS.registerSimpleBlock("barnarda_c1_tin_ore", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> BARNARDA_C1_DRIPSTONE_BASE = BLOCKS.registerSimpleBlock("barnarda_c1_dripstone_base", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> BARNARDA_C1_DRIPSTONE_LARGE = BLOCKS.registerSimpleBlock("barnarda_c1_dripstone_large", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> BARNARDA_C1_DRIPSTONE_MEDIUM = BLOCKS.registerSimpleBlock("barnarda_c1_dripstone_medium", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> BARNARDA_C1_DRIPSTONE_SMALL = BLOCKS.registerSimpleBlock("barnarda_c1_dripstone_small", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> BARNARDA_C1_DRIPSTONE_THIN = BLOCKS.registerSimpleBlock("barnarda_c1_dripstone_thin", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> TAUCETI_F_GRASS = BLOCKS.registerSimpleBlock("tauceti_f_grass", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> TAUCETI_F_DIRT = BLOCKS.registerSimpleBlock("tauceti_f_dirt", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> TAUCETI_F_STONE = BLOCKS.registerSimpleBlock("tauceti_f_stone", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> WATERGRASS_RED = BLOCKS.registerSimpleBlock("watergrass_red", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> WATERGRASS_STANDART_BOTTOM = BLOCKS.registerSimpleBlock("watergrass_standart_bottom", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> WATERGRASS_STANDART_MIDDLE = BLOCKS.registerSimpleBlock("watergrass_standart_middle", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> WATERGRASS_STANDART_TOP = BLOCKS.registerSimpleBlock("watergrass_standart_top", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> WATERGRASS_SLIME_BOTTOM = BLOCKS.registerSimpleBlock("watergrass_slime_bottom", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> WATERGRASS_SLIME_TOP = BLOCKS.registerSimpleBlock("watergrass_slime_top", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> WATERGRASS_THICK_GREEN = BLOCKS.registerSimpleBlock("watergrass_thick_green", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> KELP = BLOCKS.registerSimpleBlock("kelp", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> BRAIN_CORAL = BLOCKS.registerSimpleBlock("brain_coral", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> BRAIN_CORAL_FAN = BLOCKS.registerSimpleBlock("brain_coral_fan", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> BUBBLE_CORAL = BLOCKS.registerSimpleBlock("bubble_coral", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> BUBBLE_CORAL_FAN = BLOCKS.registerSimpleBlock("bubble_coral_fan", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> FIRE_CORAL = BLOCKS.registerSimpleBlock("fire_coral", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> FIRE_CORAL_FAN = BLOCKS.registerSimpleBlock("fire_coral_fan", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> HORN_CORAL = BLOCKS.registerSimpleBlock("horn_coral", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> HORN_CORAL_FAN = BLOCKS.registerSimpleBlock("horn_coral_fan", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> TUBE_CORAL = BLOCKS.registerSimpleBlock("tube_coral", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> TUBE_CORAL_FAN = BLOCKS.registerSimpleBlock("tube_coral_fan", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> SPONGE_CORAL = BLOCKS.registerSimpleBlock("sponge_coral", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> ASSEMBLY_MACHINE = BLOCKS.registerSimpleBlock("assembly_machine", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> FUEL_GENERATOR = BLOCKS.registerSimpleBlock("fuel_generator", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> MODERN_SOLARPANEL = BLOCKS.registerSimpleBlock("modern_solarpanel", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> GRAVITATION_MODULE = BLOCKS.registerSimpleBlock("gravitation_module", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> WIND_GENERATOR = BLOCKS.registerSimpleBlock("wind_generator", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> ADV_WIND_GENERATOR = BLOCKS.registerSimpleBlock("adv_wind_generator", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> ROCKET_ASSEMBLER = BLOCKS.registerSimpleBlock("rocket_assembler", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> UNIVERSAL_RECYCLER = BLOCKS.registerSimpleBlock("universal_recycler", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> LIQUID_EXTRACTOR = BLOCKS.registerSimpleBlock("liquid_extractor", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> LIQUID_SEPARATOR = BLOCKS.registerSimpleBlock("liquid_separator", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> HYDROPONIC_BASE = BLOCKS.registerSimpleBlock("hydroponic_base", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> HYDROPONIC_FARM = BLOCKS.registerSimpleBlock("hydroponic_farm", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> RADIATION_STABILISER = BLOCKS.registerSimpleBlock("radiation_stabiliser", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> PANEL_CONTROLLER = BLOCKS.registerSimpleBlock("panel_controller", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> SINGLE_SOLARPANEL = BLOCKS.registerSimpleBlock("single_solarpanel", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> MODERN_SINGLE_SOLARPANEL = BLOCKS.registerSimpleBlock("modern_single_solarpanel", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> MODERN_STORAGE_MODULE = BLOCKS.registerSimpleBlock("modern_storage_module", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> MODIFICATION_TABLE = BLOCKS.registerSimpleBlock("modification_table", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> GAS_BURNER = BLOCKS.registerSimpleBlock("gas_burner", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> OXYGEN_STORAGE_MODULE_1 = BLOCKS.registerSimpleBlock("oxygen_storage_module_1", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> SOLARWIND_PANEL = BLOCKS.registerSimpleBlock("solarwind_panel", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> ADVANCED_LANDING_PAD = BLOCKS.registerSimpleBlock("advanced_landing_pad", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> ADV_CIRCUIT_FABRICATOR = BLOCKS.registerSimpleBlock("adv_circuit_fabricator", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> ADV_ELECTRIC_COMPRESSOR = BLOCKS.registerSimpleBlock("adv_electric_compressor", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> PLANET_SHIELD = BLOCKS.registerSimpleBlock("planet_shield", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> ENERGY_PAD = BLOCKS.registerSimpleBlock("energy_pad", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> GAS_GENERATOR = BLOCKS.registerSimpleBlock("gas_generator", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> PORT_NUCLEAR_REACTOR = BLOCKS.registerSimpleBlock("port_nuclear_reactor", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> BASIC_FRAME = BLOCKS.registerSimpleBlock("basic_frame", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> ADVANCE_FRAME = BLOCKS.registerSimpleBlock("advance_frame", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> MODERN_FRAME = BLOCKS.registerSimpleBlock("modern_frame", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> CERES_BRICKS = BLOCKS.registerSimpleBlock("ceres_bricks", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> IO_BRICKS = BLOCKS.registerSimpleBlock("io_bricks", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> TREASURE_T4 = BLOCKS.registerSimpleBlock("treasure_t4", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> TREASURE_T5 = BLOCKS.registerSimpleBlock("treasure_t5", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> EUROPA_ICE_2 = BLOCKS.registerSimpleBlock("europa_ice_2", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
    public static final DeferredBlock<Block> SURFACE_ICE = BLOCKS.registerSimpleBlock("surface_ice", BlockBehaviour.Properties.of().strength(3.0F, 6.0F));
}
