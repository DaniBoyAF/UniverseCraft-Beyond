// UniverseCraft: Beyond - classe principal do mod.
// Minecraft 1.21.1 + NeoForge. Autor: Daniel (DaniBoyAF).
package com.daniboyaf.universecraftbeyond;

import org.slf4j.Logger;

import com.daniboyaf.universecraftbeyond.registry.ModBlocks;
import com.daniboyaf.universecraftbeyond.registry.ModCreativeTabs;
import com.daniboyaf.universecraftbeyond.registry.ModFeatures;
import com.daniboyaf.universecraftbeyond.registry.ModItems;
import com.daniboyaf.universecraftbeyond.registry.ModMaterials;
import com.mojang.logging.LogUtils;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;

// O valor aqui tem que bater com o modId do META-INF/neoforge.mods.toml
// e com o mod_id do gradle.properties.
@Mod(UniverseCraftBeyond.MODID)
public class UniverseCraftBeyond {
    public static final String MODID = "universecraft_beyond";
    public static final Logger LOGGER = LogUtils.getLogger();

    public UniverseCraftBeyond(IEventBus modEventBus, ModContainer modContainer) {
        // Registra blocos, itens e a aba do criativo no barramento do mod.
        ModMaterials.ARMOR_MATERIALS.register(modEventBus);
        ModBlocks.BLOCKS.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModCreativeTabs.CREATIVE_MODE_TABS.register(modEventBus);
        ModFeatures.FEATURES.register(modEventBus);

        LOGGER.info("UniverseCraft: Beyond carregado - rumo as estrelas!");
    }
}
