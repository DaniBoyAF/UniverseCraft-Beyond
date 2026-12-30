package com.daniboyaf.universecraftbeyond.registry;

import com.daniboyaf.universecraftbeyond.UniverseCraftBeyond;
import com.daniboyaf.universecraftbeyond.worldgen.MethaneVentFeature;
import com.daniboyaf.universecraftbeyond.worldgen.PlutoniumUnderLavaFeature;
import com.daniboyaf.universecraftbeyond.worldgen.CraterFeature;
import com.daniboyaf.universecraftbeyond.worldgen.DungeonFeature;
import com.daniboyaf.universecraftbeyond.worldgen.SiliconOreFeature;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModFeatures {
    public static final DeferredRegister<Feature<?>> FEATURES =
            DeferredRegister.create(Registries.FEATURE, UniverseCraftBeyond.MODID);

    public static final DeferredHolder<Feature<?>, SiliconOreFeature> SILICON_ORE =
            FEATURES.register("silicon_ore",
                    () -> new SiliconOreFeature(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, MethaneVentFeature> METHANE_VENT =
            FEATURES.register("methane_vent",
                    () -> new MethaneVentFeature(NoneFeatureConfiguration.CODEC));
    public static final DeferredHolder<Feature<?>, PlutoniumUnderLavaFeature> PLUTONIUM_UNDER_LAVA =
            FEATURES.register("plutonium_under_lava",
                    () -> new PlutoniumUnderLavaFeature(NoneFeatureConfiguration.CODEC));
    public static final DeferredHolder<Feature<?>, CraterFeature> CRATER =
            FEATURES.register("crater",
                    () -> new CraterFeature(NoneFeatureConfiguration.CODEC));
    public static final DeferredHolder<Feature<?>, DungeonFeature> DUNGEON =
            FEATURES.register("dungeon",
                    () -> new DungeonFeature(NoneFeatureConfiguration.CODEC));
}
