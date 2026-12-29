package com.daniboyaf.universecraftbeyond.block;

import com.daniboyaf.universecraftbeyond.registry.ModBlocks;
import com.daniboyaf.universecraftbeyond.util.Temperature;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

// Bloco de chumbo: derrete a 327,5 C. Encostou em fonte quente o bastante
// (lava, fogo, fornalha acesa, base da torre), vira chumbo derretido.
public class LeadBlock extends Block {
    public LeadBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        for (Direction dir : Direction.values()) {
            if (Temperature.of(level, pos.relative(dir)) >= 328) {
                level.setBlock(pos, ModBlocks.MOLTEN_LEAD.get().defaultBlockState(), 3);
                return;
            }
        }
    }
}
