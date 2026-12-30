package com.daniboyaf.universecraftbeyond.worldgen;

import com.daniboyaf.universecraftbeyond.registry.ModBlocks;
import com.mojang.serialization.Codec;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/** Plutonio do Nether so embaixo de lava: acha lava e poe o veio no netherrack abaixo. */
public class PlutoniumUnderLavaFeature extends Feature<NoneFeatureConfiguration> {
    public PlutoniumUnderLavaFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        for (int attempt = 0; attempt < 32; attempt++) {
            int x = origin.getX() + random.nextInt(16);
            int z = origin.getZ() + random.nextInt(16);
            // desce a coluna procurando lava com netherrack embaixo
            for (int y = 100; y > 8; y--) {
                BlockPos pos = new BlockPos(x, y, z);
                if (!level.getBlockState(pos).is(Blocks.LAVA)) continue;
                BlockPos below = pos.below(random.nextInt(3) + 1);
                if (!level.getBlockState(below).is(Blocks.NETHERRACK)) continue;
                int placed = 0;
                for (int i = 0; i < 6; i++) {
                    BlockPos vein = below.offset(random.nextInt(3) - 1,
                            random.nextInt(3) - 1, random.nextInt(3) - 1);
                    if (level.getBlockState(vein).is(Blocks.NETHERRACK)) {
                        level.setBlock(vein,
                                ModBlocks.NETHER_PLUTONIUM_ORE.get().defaultBlockState(), 2);
                        placed++;
                    }
                }
                if (placed > 0) return true;
            }
        }
        return false;
    }
}
