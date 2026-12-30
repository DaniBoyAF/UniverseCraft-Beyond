package com.daniboyaf.universecraftbeyond.worldgen;

import com.mojang.serialization.Codec;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/** Cratera: tigela cavada no terreno dos planetas. */
public class CraterFeature extends Feature<NoneFeatureConfiguration> {
    public CraterFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        int cx = origin.getX() + random.nextInt(16);
        int cz = origin.getZ() + random.nextInt(16);
        int radius = 4 + random.nextInt(9);
        int cy = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, cx, cz);
        if (cy <= level.getMinBuildHeight() + 2) return false;
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                double dist = Math.sqrt(dx * dx + dz * dz);
                if (dist > radius) continue;
                int depth = (int) Math.round((1.0 - dist / radius) * radius * 0.45);
                int surface = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, cx + dx, cz + dz);
                for (int y = surface - 1; y >= surface - depth && y > level.getMinBuildHeight() + 1; y--) {
                    level.setBlock(new BlockPos(cx + dx, y, cz + dz),
                            Blocks.AIR.defaultBlockState(), 2);
                }
            }
        }
        return true;
    }
}
