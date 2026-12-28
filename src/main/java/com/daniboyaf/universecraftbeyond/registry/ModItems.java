// UniverseCraft: Beyond - registro de itens.
// Fase 1: titanio bruto, lingote e placa (a placa vira a base do foguete depois).
package com.daniboyaf.universecraftbeyond.registry;

import com.daniboyaf.universecraftbeyond.UniverseCraftBeyond;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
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

    // O que cai quando minera o minerio. Fundir vira lingote.
    public static final DeferredItem<Item> RAW_TITANIUM =
            ITEMS.registerSimpleItem("raw_titanium", new Item.Properties());

    // Lingote de titanio: materia-prima das pecas espaciais.
    public static final DeferredItem<Item> TITANIUM_INGOT =
            ITEMS.registerSimpleItem("titanium_ingot", new Item.Properties());

    // Placa de titanio: feita de lingotes, base do casco do foguete nas proximas fases.
    public static final DeferredItem<Item> TITANIUM_PLATE =
            ITEMS.registerSimpleItem("titanium_plate", new Item.Properties());
}
