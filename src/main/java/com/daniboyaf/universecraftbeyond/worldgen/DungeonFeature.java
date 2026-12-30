package com.daniboyaf.universecraftbeyond.worldgen;

import com.daniboyaf.universecraftbeyond.registry.ModBlocks;
import com.mojang.serialization.Codec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.storage.loot.LootTable;

/** Dungeon subterranea: salas, corredores, spawners, baus e sala final (sem boss). */
public class DungeonFeature extends Feature<NoneFeatureConfiguration> {
    public DungeonFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        if (random.nextInt(40) != 0) return false;
        int cx = origin.getX() + 8;
        int cz = origin.getZ() + 8;
        int surface = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, cx, cz);
        int baseY = surface - 18;
        if (baseY <= level.getMinBuildHeight() + 4) return false;
        // 3 salas ligadas por corredor, sala final maior no fim
        room(level, cx, baseY, cz, 5, random, true);
        corridor(level, cx + 6, baseY, cz, 8);
        room(level, cx + 18, baseY, cz, 5, random, true);
        corridor(level, cx + 24, baseY, cz, 8);
        room(level, cx + 38, baseY, cz, 7, random, false);
        // bau do tesouro na sala final
        BlockPos chestPos = new BlockPos(cx + 38, baseY + 1, cz);
        level.setBlock(chestPos, Blocks.CHEST.defaultBlockState(), 2);
        if (level.getBlockEntity(chestPos) instanceof ChestBlockEntity chest) {
            chest.setLootTable(ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath("universecraft_beyond", "chests/dungeon_treasure")),
                    random.nextLong());
        }
        // escada de entrada da superficie ate a primeira sala
        for (int y = surface; y > baseY; y--) {
            level.setBlock(new BlockPos(cx, y, cz), Blocks.AIR.defaultBlockState(), 2);
            level.setBlock(new BlockPos(cx + 1, y, cz),
                    ModBlocks.DUNGEON_BRICK.get().defaultBlockState(), 2);
        }
        return true;
    }

    private void room(WorldGenLevel level, int cx, int baseY, int cz, int half,
            RandomSource random, boolean spawner) {
        for (int dx = -half; dx <= half; dx++) {
            for (int dz = -half; dz <= half; dz++) {
                for (int dy = 0; dy <= 5; dy++) {
                    BlockPos pos = new BlockPos(cx + dx, baseY + dy, cz + dz);
                    boolean shell = Math.abs(dx) == half || Math.abs(dz) == half || dy == 0 || dy == 5;
                    level.setBlock(pos, shell
                            ? ModBlocks.DUNGEON_BRICK.get().defaultBlockState()
                            : Blocks.AIR.defaultBlockState(), 2);
                }
            }
        }
        if (spawner) {
            BlockPos spawnerPos = new BlockPos(cx, baseY + 1, cz);
            level.setBlock(spawnerPos, Blocks.SPAWNER.defaultBlockState(), 2);
            if (level.getBlockEntity(spawnerPos) instanceof SpawnerBlockEntity spawnerBe) {
                spawnerBe.getSpawner().setEntityId(
                        com.daniboyaf.universecraftbeyond.registry.ModEntities.EVOLVED_ZOMBIE.get(),
                        level.getLevel(), random, spawnerPos);
            }
            BlockPos chestPos = new BlockPos(cx + half - 1, baseY + 1, cz + half - 1);
            level.setBlock(chestPos, Blocks.CHEST.defaultBlockState(), 2);
            if (level.getBlockEntity(chestPos) instanceof ChestBlockEntity chest) {
                chest.setLootTable(ResourceKey.create(Registries.LOOT_TABLE,
                        ResourceLocation.fromNamespaceAndPath("universecraft_beyond", "chests/dungeon")),
                        random.nextLong());
            }
        }
    }

    private void corridor(WorldGenLevel level, int startX, int baseY, int cz, int length) {
        for (int i = 0; i < length; i++) {
            for (int dz = -1; dz <= 1; dz++) {
                for (int dy = 0; dy <= 4; dy++) {
                    BlockPos pos = new BlockPos(startX + i, baseY + dy, cz + dz);
                    boolean shell = Math.abs(dz) == 1 || dy == 0 || dy == 4;
                    level.setBlock(pos, shell
                            ? ModBlocks.DUNGEON_BRICK.get().defaultBlockState()
                            : Blocks.AIR.defaultBlockState(), 2);
                }
            }
        }
    }
}
