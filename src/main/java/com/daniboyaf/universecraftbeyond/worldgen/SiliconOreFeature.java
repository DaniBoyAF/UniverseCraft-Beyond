package com.daniboyaf.universecraftbeyond.worldgen;

import com.daniboyaf.universecraftbeyond.registry.ModBlocks;
import com.mojang.serialization.Codec;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

// Minerio de silicio: so nasce embaixo de lago de lava com mais de 5 blocos
// de altura (coluna de lava acima do ponto). Veio de uns 5 blocos.
public class SiliconOreFeature extends Feature<NoneFeatureConfiguration> {

    public SiliconOreFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        RandomSource random = context.random();

        // Procura lava acima do ponto (ate 24 blocos) e mede a altura da coluna.
        BlockPos.MutableBlockPos cursor = origin.mutable();
        int lavaHeight = 0;
        boolean foundLava = false;
        for (int i = 0; i < 24; i++) {
            cursor.move(0, 1, 0);
            if (level.getBlockState(cursor).is(Blocks.LAVA)) {
                foundLava = true;
                lavaHeight++;
            } else if (foundLava) {
                break;
            }
        }
        if (!foundLava || lavaHeight <= 5) {
            return false;
        }

        // Veio de ~5 blocos ao redor do ponto, trocando pedra/ardosia.
        int placed = 0;
        for (int attempt = 0; attempt < 24 && placed < 5; attempt++) {
            BlockPos pos = origin.offset(
                    random.nextInt(3) - 1,
                    random.nextInt(3) - 1,
                    random.nextInt(3) - 1);
            BlockState current = level.getBlockState(pos);
            if (current.is(Blocks.STONE) || current.is(Blocks.ANDESITE)
                    || current.is(Blocks.DIORITE) || current.is(Blocks.GRANITE)
                    || current.is(Blocks.TUFF)) {
                level.setBlock(pos, ModBlocks.SILICON_ORE.get().defaultBlockState(), 2);
                placed++;
            } else if (current.is(Blocks.DEEPSLATE)) {
                level.setBlock(pos, ModBlocks.DEEPSLATE_SILICON_ORE.get().defaultBlockState(), 2);
                placed++;
            }
        }
        return placed > 0;
    }
}
