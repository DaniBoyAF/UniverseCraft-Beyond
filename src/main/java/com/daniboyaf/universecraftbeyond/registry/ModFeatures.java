package com.daniboyaf.universecraftbeyond.registry;

import com.daniboyaf.universecraftbeyond.UniverseCraftBeyond;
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
}
