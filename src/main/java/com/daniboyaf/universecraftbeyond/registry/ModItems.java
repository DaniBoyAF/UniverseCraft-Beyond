// UniverseCraft: Beyond - registro de itens.
// Fase 1: titanio bruto, lingote e placa (a placa vira a base do foguete depois).
package com.daniboyaf.universecraftbeyond.registry;

import com.daniboyaf.universecraftbeyond.UniverseCraftBeyond;

import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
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
