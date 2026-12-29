// UniverseCraft: Beyond - registro de blocos.
// Fase 1: minerio de titanio (pedra e ardosi profunda) e bloco de titanio.
package com.daniboyaf.universecraftbeyond.registry;

import com.daniboyaf.universecraftbeyond.UniverseCraftBeyond;

import com.daniboyaf.universecraftbeyond.block.MachineBlock;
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
}
