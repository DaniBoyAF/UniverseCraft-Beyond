// UniverseCraft: Beyond - registro de itens.
// Fase 1: titanio bruto, lingote e placa (a placa vira a base do foguete depois).
package com.daniboyaf.universecraftbeyond.registry;

import com.daniboyaf.universecraftbeyond.UniverseCraftBeyond;

import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.SwordItem;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(UniverseCraftBeyond.MODID);

    // Itens dos blocos (pra poder segurar/colocar o bloco no inventario).
    public static final DeferredItem<BlockItem> TITANIUM_ORE_ITEM =
            ITEMS.registerSimpleBlockItem("titanium_ore", ModBlocks.TITANIUM_ORE);
    public static final DeferredItem<BlockItem> DEEPSLATE_TITANIUM_ORE_ITEM =
            ITEMS.registerSimpleBlockItem("deepslate_titanium_ore", ModBlocks.DEEPSLATE_TITANIUM_ORE);
    public static final DeferredItem<BlockItem> TITANIUM_BLOCK_ITEM =
            ITEMS.registerSimpleBlockItem("titanium_block", ModBlocks.TITANIUM_BLOCK);
    public static final DeferredItem<BlockItem> DENSE_TITANIUM_ORE_ITEM =
            ITEMS.registerSimpleBlockItem("dense_titanium_ore", ModBlocks.DENSE_TITANIUM_ORE);
    public static final DeferredItem<BlockItem> RAW_TITANIUM_BLOCK_ITEM =
            ITEMS.registerSimpleBlockItem("raw_titanium_block", ModBlocks.RAW_TITANIUM_BLOCK);

    // O que cai quando minera o minerio. Fundir vira lingote.
    public static final DeferredItem<Item> PLASTIC =
            ITEMS.registerSimpleItem("plastic", new Item.Properties());
    public static final DeferredItem<Item> FUEL_BUCKET =
            ITEMS.register("fuel_bucket", () -> new net.minecraft.world.item.BucketItem(
                    ModFluids.FUEL.get(), new Item.Properties().stacksTo(1).craftRemainder(Items.BUCKET)));
    public static final DeferredItem<Item> DIESEL_BUCKET =
            ITEMS.register("diesel_bucket", () -> new net.minecraft.world.item.BucketItem(
                    ModFluids.DIESEL.get(), new Item.Properties().stacksTo(1).craftRemainder(Items.BUCKET)));
    public static final DeferredItem<Item> GASOLINE_BUCKET =
            ITEMS.register("gasoline_bucket", () -> new net.minecraft.world.item.BucketItem(
                    ModFluids.GASOLINE.get(), new Item.Properties().stacksTo(1).craftRemainder(Items.BUCKET)));
    public static final DeferredItem<Item> LPG =
            ITEMS.registerSimpleItem("lpg", new Item.Properties());
    public static final DeferredItem<BlockItem> ASPHALT = ITEMS.registerSimpleBlockItem(ModBlocks.ASPHALT);
    public static final DeferredItem<BlockItem> THERMOMETER = ITEMS.registerSimpleBlockItem(ModBlocks.THERMOMETER);
    public static final DeferredItem<Item> PORTABLE_THERMOMETER = ITEMS.register("portable_thermometer",
            () -> new com.daniboyaf.universecraftbeyond.item.ThermometerItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<BlockItem> STEEL_THERMOMETER = ITEMS.registerSimpleBlockItem(ModBlocks.STEEL_THERMOMETER);
    public static final DeferredItem<Item> STEEL_PORTABLE_THERMOMETER = ITEMS.register("steel_portable_thermometer",
            () -> new com.daniboyaf.universecraftbeyond.item.ThermometerItem(new Item.Properties().stacksTo(1), true));
    public static final DeferredItem<BlockItem> DATA_PIPE = ITEMS.registerSimpleBlockItem(ModBlocks.DATA_PIPE);
    public static final DeferredItem<BlockItem> LEAD_ORE = ITEMS.registerSimpleBlockItem(ModBlocks.LEAD_ORE);
    public static final DeferredItem<BlockItem> DEEPSLATE_LEAD_ORE = ITEMS.registerSimpleBlockItem(ModBlocks.DEEPSLATE_LEAD_ORE);
    public static final DeferredItem<BlockItem> LEAD_BLOCK = ITEMS.registerSimpleBlockItem(ModBlocks.LEAD_BLOCK);
    public static final DeferredItem<Item> RAW_LEAD = ITEMS.registerSimpleItem("raw_lead", new Item.Properties());
    public static final DeferredItem<Item> LEAD_INGOT = ITEMS.registerSimpleItem("lead_ingot", new Item.Properties());
    public static final DeferredItem<Item> LEAD_PLATE = ITEMS.registerSimpleItem("lead_plate", new Item.Properties());
    public static final DeferredItem<Item> BASIC_WAFER = ITEMS.registerSimpleItem("basic_wafer", new Item.Properties());
    public static final DeferredItem<Item> ADVANCED_WAFER = ITEMS.registerSimpleItem("advanced_wafer", new Item.Properties());
    public static final DeferredItem<BlockItem> CIRCUIT_FABRICATOR = ITEMS.registerSimpleBlockItem(ModBlocks.CIRCUIT_FABRICATOR);
    public static final DeferredItem<BlockItem> GENERATOR = ITEMS.registerSimpleBlockItem(ModBlocks.GENERATOR);
    public static final DeferredItem<BlockItem> HEATER = ITEMS.registerSimpleBlockItem(ModBlocks.HEATER);
    public static final DeferredItem<Item> SOLAR_MODULE = ITEMS.registerSimpleItem("solar_module", new Item.Properties());
    public static final DeferredItem<BlockItem> INDUSTRIAL_HEATER = ITEMS.registerSimpleBlockItem(ModBlocks.INDUSTRIAL_HEATER);
    public static final DeferredItem<BlockItem> SOLAR_PANEL = ITEMS.registerSimpleBlockItem(ModBlocks.SOLAR_PANEL);
    public static final DeferredItem<BlockItem> GAS_COLLECTOR = ITEMS.registerSimpleBlockItem(ModBlocks.GAS_COLLECTOR);
    public static final DeferredItem<BlockItem> BASIC_TANK = ITEMS.registerSimpleBlockItem(ModBlocks.BASIC_TANK);
    public static final DeferredItem<BlockItem> GAS_TANK = ITEMS.registerSimpleBlockItem(ModBlocks.GAS_TANK);
    public static final DeferredItem<BlockItem> CRYOGENIC_TANK = ITEMS.registerSimpleBlockItem(ModBlocks.CRYOGENIC_TANK);
    public static final DeferredItem<BlockItem> DECANTER = ITEMS.registerSimpleBlockItem(ModBlocks.DECANTER);
    public static final DeferredItem<BlockItem> OIL_PUMP = ITEMS.registerSimpleBlockItem(ModBlocks.OIL_PUMP);
    public static final DeferredItem<BlockItem> OIL_TANK = ITEMS.registerSimpleBlockItem(ModBlocks.OIL_TANK);

    public static final DeferredItem<Item> STEEL_INGOT =
            ITEMS.registerSimpleItem("steel_ingot", new Item.Properties());
    public static final DeferredItem<Item> STEEL_PLATE =
            ITEMS.registerSimpleItem("steel_plate", new Item.Properties());
    public static final DeferredItem<BlockItem> STEEL_BLOCK = ITEMS.registerSimpleBlockItem(ModBlocks.STEEL_BLOCK);
    public static final DeferredItem<BlockItem> ALUMINUM_PIPE = ITEMS.registerSimpleBlockItem(ModBlocks.ALUMINUM_PIPE);
    public static final DeferredItem<BlockItem> IRON_PIPE = ITEMS.registerSimpleBlockItem(ModBlocks.IRON_PIPE);
    public static final DeferredItem<BlockItem> STEEL_PIPE = ITEMS.registerSimpleBlockItem(ModBlocks.STEEL_PIPE);
    public static final DeferredItem<BlockItem> TITANIUM_PIPE = ITEMS.registerSimpleBlockItem(ModBlocks.TITANIUM_PIPE);

    public static final DeferredItem<Item> OIL_BUCKET =
            ITEMS.register("oil_bucket", () -> new net.minecraft.world.item.BucketItem(
                    ModFluids.OIL.get(), new Item.Properties()
                            .stacksTo(1)
                            .craftRemainder(Items.BUCKET)));

    public static final DeferredItem<BlockItem> REINFORCED_GLASS = ITEMS.registerSimpleBlockItem(ModBlocks.REINFORCED_GLASS);
    public static final DeferredItem<BlockItem> ACRYLIC = ITEMS.registerSimpleBlockItem(ModBlocks.ACRYLIC);

    public static final DeferredItem<BlockItem> ALUMINUM_ORE = ITEMS.registerSimpleBlockItem(ModBlocks.ALUMINUM_ORE);
    public static final DeferredItem<BlockItem> DEEPSLATE_ALUMINUM_ORE = ITEMS.registerSimpleBlockItem(ModBlocks.DEEPSLATE_ALUMINUM_ORE);
    public static final DeferredItem<BlockItem> ALUMINUM_BLOCK = ITEMS.registerSimpleBlockItem(ModBlocks.ALUMINUM_BLOCK);

    public static final DeferredItem<Item> RAW_ALUMINUM =
            ITEMS.registerSimpleItem("raw_aluminum", new Item.Properties());
    public static final DeferredItem<Item> ALUMINUM_INGOT =
            ITEMS.registerSimpleItem("aluminum_ingot", new Item.Properties());
    public static final DeferredItem<Item> ALUMINUM_PLATE =
            ITEMS.registerSimpleItem("aluminum_plate", new Item.Properties());

    public static final DeferredItem<BlockItem> SILICON_ORE = ITEMS.registerSimpleBlockItem(ModBlocks.SILICON_ORE);
    public static final DeferredItem<BlockItem> DEEPSLATE_SILICON_ORE = ITEMS.registerSimpleBlockItem(ModBlocks.DEEPSLATE_SILICON_ORE);

    public static final DeferredItem<Item> RAW_SILICON =
            ITEMS.registerSimpleItem("raw_silicon", new Item.Properties());
    public static final DeferredItem<Item> SILICON =
            ITEMS.registerSimpleItem("silicon", new Item.Properties());

    public static final DeferredItem<BlockItem> TIN_ORE = ITEMS.registerSimpleBlockItem(ModBlocks.TIN_ORE);
    public static final DeferredItem<BlockItem> DEEPSLATE_TIN_ORE = ITEMS.registerSimpleBlockItem(ModBlocks.DEEPSLATE_TIN_ORE);
    public static final DeferredItem<BlockItem> TIN_BLOCK = ITEMS.registerSimpleBlockItem(ModBlocks.TIN_BLOCK);

    public static final DeferredItem<Item> RAW_TIN =
            ITEMS.registerSimpleItem("raw_tin", new Item.Properties());
    public static final DeferredItem<Item> TIN_INGOT =
            ITEMS.registerSimpleItem("tin_ingot", new Item.Properties());
    public static final DeferredItem<Item> TIN_PLATE =
            ITEMS.registerSimpleItem("tin_plate", new Item.Properties());

    public static final DeferredItem<Item> RAW_TITANIUM =
            ITEMS.registerSimpleItem("raw_titanium", new Item.Properties());

    // Lingote de titanio: materia-prima das pecas espaciais.
    public static final DeferredItem<Item> TITANIUM_INGOT =
            ITEMS.registerSimpleItem("titanium_ingot", new Item.Properties());

    // Placa de titanio: feita de lingotes, base do casco do foguete nas proximas fases.
    public static final DeferredItem<Item> TITANIUM_PLATE =
            ITEMS.registerSimpleItem("titanium_plate", new Item.Properties());

    // Ferramentas e espada de titanio (acima do diamante).
    public static final DeferredItem<SwordItem> TITANIUM_SWORD =
            ITEMS.register("titanium_sword", () -> new SwordItem(ModMaterials.TITANIUM_TIER,
                    new Item.Properties().attributes(
                            SwordItem.createAttributes(ModMaterials.TITANIUM_TIER, 3, -2.4F))));
    public static final DeferredItem<PickaxeItem> TITANIUM_PICKAXE =
            ITEMS.register("titanium_pickaxe", () -> new PickaxeItem(ModMaterials.TITANIUM_TIER,
                    new Item.Properties().attributes(
                            PickaxeItem.createAttributes(ModMaterials.TITANIUM_TIER, 1.0F, -2.8F))));
    public static final DeferredItem<AxeItem> TITANIUM_AXE =
            ITEMS.register("titanium_axe", () -> new AxeItem(ModMaterials.TITANIUM_TIER,
                    new Item.Properties().attributes(
                            AxeItem.createAttributes(ModMaterials.TITANIUM_TIER, 5.0F, -3.0F))));
    public static final DeferredItem<ShovelItem> TITANIUM_SHOVEL =
            ITEMS.register("titanium_shovel", () -> new ShovelItem(ModMaterials.TITANIUM_TIER,
                    new Item.Properties().attributes(
                            ShovelItem.createAttributes(ModMaterials.TITANIUM_TIER, 1.5F, -3.0F))));
    public static final DeferredItem<HoeItem> TITANIUM_HOE =
            ITEMS.register("titanium_hoe", () -> new HoeItem(ModMaterials.TITANIUM_TIER,
                    new Item.Properties().attributes(
                            HoeItem.createAttributes(ModMaterials.TITANIUM_TIER, -3.5F, 0.0F))));

    // Armadura de titanio. Durabilidade: multiplicador 38 (diamante e 33).
    public static final DeferredItem<ArmorItem> TITANIUM_HELMET =
            ITEMS.register("titanium_helmet", () -> new ArmorItem(ModMaterials.TITANIUM_ARMOR,
                    ArmorItem.Type.HELMET,
                    new Item.Properties().durability(ArmorItem.Type.HELMET.getDurability(38))));
    public static final DeferredItem<ArmorItem> TITANIUM_CHESTPLATE =
            ITEMS.register("titanium_chestplate", () -> new ArmorItem(ModMaterials.TITANIUM_ARMOR,
                    ArmorItem.Type.CHESTPLATE,
                    new Item.Properties().durability(ArmorItem.Type.CHESTPLATE.getDurability(38))));
    public static final DeferredItem<ArmorItem> TITANIUM_LEGGINGS =
            ITEMS.register("titanium_leggings", () -> new ArmorItem(ModMaterials.TITANIUM_ARMOR,
                    ArmorItem.Type.LEGGINGS,
                    new Item.Properties().durability(ArmorItem.Type.LEGGINGS.getDurability(38))));
    public static final DeferredItem<ArmorItem> TITANIUM_BOOTS =
            ITEMS.register("titanium_boots", () -> new ArmorItem(ModMaterials.TITANIUM_ARMOR,
                    ArmorItem.Type.BOOTS,
                    new Item.Properties().durability(ArmorItem.Type.BOOTS.getDurability(38))));

    // Ferramentas, espada e armadura de aco (entre ferro e diamante).
    public static final DeferredItem<SwordItem> STEEL_SWORD =
            ITEMS.register("steel_sword", () -> new SwordItem(ModMaterials.STEEL_TIER,
                    new Item.Properties().attributes(
                            SwordItem.createAttributes(ModMaterials.STEEL_TIER, 3, -2.4F))));
    public static final DeferredItem<PickaxeItem> STEEL_PICKAXE =
            ITEMS.register("steel_pickaxe", () -> new PickaxeItem(ModMaterials.STEEL_TIER,
                    new Item.Properties().attributes(
                            PickaxeItem.createAttributes(ModMaterials.STEEL_TIER, 1.0F, -2.8F))));
    public static final DeferredItem<AxeItem> STEEL_AXE =
            ITEMS.register("steel_axe", () -> new AxeItem(ModMaterials.STEEL_TIER,
                    new Item.Properties().attributes(
                            AxeItem.createAttributes(ModMaterials.STEEL_TIER, 5.0F, -3.0F))));
    public static final DeferredItem<ShovelItem> STEEL_SHOVEL =
            ITEMS.register("steel_shovel", () -> new ShovelItem(ModMaterials.STEEL_TIER,
                    new Item.Properties().attributes(
                            ShovelItem.createAttributes(ModMaterials.STEEL_TIER, 1.5F, -3.0F))));
    public static final DeferredItem<HoeItem> STEEL_HOE =
            ITEMS.register("steel_hoe", () -> new HoeItem(ModMaterials.STEEL_TIER,
                    new Item.Properties().attributes(
                            HoeItem.createAttributes(ModMaterials.STEEL_TIER, -3.0F, 0.0F))));
    public static final DeferredItem<ArmorItem> STEEL_HELMET =
            ITEMS.register("steel_helmet", () -> new ArmorItem(ModMaterials.STEEL_ARMOR,
                    ArmorItem.Type.HELMET,
                    new Item.Properties().durability(ArmorItem.Type.HELMET.getDurability(24))));
    public static final DeferredItem<ArmorItem> STEEL_CHESTPLATE =
            ITEMS.register("steel_chestplate", () -> new ArmorItem(ModMaterials.STEEL_ARMOR,
                    ArmorItem.Type.CHESTPLATE,
                    new Item.Properties().durability(ArmorItem.Type.CHESTPLATE.getDurability(24))));
    public static final DeferredItem<ArmorItem> STEEL_LEGGINGS =
            ITEMS.register("steel_leggings", () -> new ArmorItem(ModMaterials.STEEL_ARMOR,
                    ArmorItem.Type.LEGGINGS,
                    new Item.Properties().durability(ArmorItem.Type.LEGGINGS.getDurability(24))));
    public static final DeferredItem<ArmorItem> STEEL_BOOTS =
            ITEMS.register("steel_boots", () -> new ArmorItem(ModMaterials.STEEL_ARMOR,
                    ArmorItem.Type.BOOTS,
                    new Item.Properties().durability(ArmorItem.Type.BOOTS.getDurability(24))));

    // Ferramentas e espada de cobre (entre pedra e ferro).
    public static final DeferredItem<SwordItem> COPPER_SWORD =
            ITEMS.register("copper_sword", () -> new SwordItem(ModMaterials.COPPER_TIER,
                    new Item.Properties().attributes(
                            SwordItem.createAttributes(ModMaterials.COPPER_TIER, 3, -2.4F))));
    public static final DeferredItem<PickaxeItem> COPPER_PICKAXE =
            ITEMS.register("copper_pickaxe", () -> new PickaxeItem(ModMaterials.COPPER_TIER,
                    new Item.Properties().attributes(
                            PickaxeItem.createAttributes(ModMaterials.COPPER_TIER, 1.0F, -2.8F))));
    public static final DeferredItem<AxeItem> COPPER_AXE =
            ITEMS.register("copper_axe", () -> new AxeItem(ModMaterials.COPPER_TIER,
                    new Item.Properties().attributes(
                            AxeItem.createAttributes(ModMaterials.COPPER_TIER, 5.0F, -3.0F))));
    public static final DeferredItem<ShovelItem> COPPER_SHOVEL =
            ITEMS.register("copper_shovel", () -> new ShovelItem(ModMaterials.COPPER_TIER,
                    new Item.Properties().attributes(
                            ShovelItem.createAttributes(ModMaterials.COPPER_TIER, 1.5F, -3.0F))));
    public static final DeferredItem<HoeItem> COPPER_HOE =
            ITEMS.register("copper_hoe", () -> new HoeItem(ModMaterials.COPPER_TIER,
                    new Item.Properties().attributes(
                            HoeItem.createAttributes(ModMaterials.COPPER_TIER, -3.5F, 0.0F))));

    // Armadura de cobre. Durabilidade: multiplicador 12.
    public static final DeferredItem<ArmorItem> COPPER_HELMET =
            ITEMS.register("copper_helmet", () -> new ArmorItem(ModMaterials.COPPER_ARMOR,
                    ArmorItem.Type.HELMET,
                    new Item.Properties().durability(ArmorItem.Type.HELMET.getDurability(12))));
    public static final DeferredItem<ArmorItem> COPPER_CHESTPLATE =
            ITEMS.register("copper_chestplate", () -> new ArmorItem(ModMaterials.COPPER_ARMOR,
                    ArmorItem.Type.CHESTPLATE,
                    new Item.Properties().durability(ArmorItem.Type.CHESTPLATE.getDurability(12))));
    public static final DeferredItem<ArmorItem> COPPER_LEGGINGS =
            ITEMS.register("copper_leggings", () -> new ArmorItem(ModMaterials.COPPER_ARMOR,
                    ArmorItem.Type.LEGGINGS,
                    new Item.Properties().durability(ArmorItem.Type.LEGGINGS.getDurability(12))));
    public static final DeferredItem<ArmorItem> COPPER_BOOTS =
            ITEMS.register("copper_boots", () -> new ArmorItem(ModMaterials.COPPER_ARMOR,
                    ArmorItem.Type.BOOTS,
                    new Item.Properties().durability(ArmorItem.Type.BOOTS.getDurability(12))));
}
