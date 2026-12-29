package com.daniboyaf.universecraftbeyond.util;

import com.daniboyaf.universecraftbeyond.blockentity.DecanterBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

// Temperatura estimada de um bloco, em graus Celsius.
public final class Temperature {
    private Temperature() {
    }

    public static int of(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        String name = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        boolean lit = state.hasProperty(BlockStateProperties.LIT)
                && state.getValue(BlockStateProperties.LIT);
        switch (name) {
            case "lava": return 1100;
            case "fire": case "soul_fire": return 700;
            case "magma_block": return 600;
            case "campfire": case "soul_campfire": return lit ? 450 : 25;
            case "furnace": case "smoker": return lit ? 800 : 25;
            case "blast_furnace": return lit ? 1200 : 25;
            case "torch": case "wall_torch": case "lantern": return 80;
            case "oil": return 40;
            case "diesel": return 60;
            case "fuel": return 50;
            case "gasoline": return 30;
            case "water": return 20;
            case "ice": case "packed_ice": case "blue_ice": case "frosted_ice": return -5;
            case "snow": case "snow_block": case "powder_snow": return -10;
            default:
                break;
        }
        // Base da torre: quente se tiver calor embaixo.
        if (level.getBlockEntity(pos) instanceof DecanterBlockEntity decanter) {
            return decanter.heated(level) ? 380 : 25;
        }
        // Dentro da coluna da torre: esfria conforme sobe.
        for (int y = 1; y <= 12; y++) {
            if (level.getBlockEntity(pos.below(y)) instanceof DecanterBlockEntity decanter) {
                return decanter.heated(level) ? Math.max(20, 380 - 45 * y) : 25;
            }
        }
        // Ambiente do bioma.
        return Math.round(level.getBiome(pos).value().getBaseTemperature() * 25);
    }

    public static String label(int temp) {
        if (temp < 50) return "Frio";
        if (temp < 150) return "Morno";
        if (temp < 250) return "Quente";
        if (temp <= 350) return "Muito quente";
        return "Critico";
    }
}
