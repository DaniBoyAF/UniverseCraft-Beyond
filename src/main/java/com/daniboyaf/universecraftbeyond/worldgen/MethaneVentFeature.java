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

// Metano aparece mais em caverna SEM lava por perto:
// procura chao de caverna e so coloca se nao houver lava num raio de 700 blocos.
public class MethaneVentFeature extends Feature<NoneFeatureConfiguration> {
    public MethaneVentFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        for (int attempt = 0; attempt < 24; attempt++) {
            BlockPos pos = origin.offset(random.nextInt(16), random.nextInt(40) - 20, random.nextInt(16));
            if (pos.getY() < -50 || pos.getY() > 10) continue;
            // precisa ser chao de caverna: ar em cima, pedra embaixo
            if (!level.getBlockState(pos).isAir()) continue;
            BlockPos floor = pos.below();
            if (!level.getBlockState(floor).isSolid()) continue;
            // sem lava num raio de 700 blocos (amostrado de 8 em 8 pra nao travar)
            boolean lavaNear = false;
            for (int dx = -700; dx <= 700 && !lavaNear; dx += 8) {
                for (int dz = -700; dz <= 700; dz += 8) {
                    if (dx * dx + dz * dz > 700 * 700) continue;
                    BlockPos p = pos.offset(dx, 0, dz);
                    if (level.getBlockState(p).is(Blocks.LAVA)
                            || level.getBlockState(p.below(10)).is(Blocks.LAVA)
                            || level.getBlockState(p.above(10)).is(Blocks.LAVA)) {
                        lavaNear = true;
                        break;
                    }
                }
            }
            if (lavaNear) continue;
            level.setBlock(floor, ModBlocks.METHANE_VENT.get().defaultBlockState(), 2);
            return true;
        }
        return false;
    }
}
