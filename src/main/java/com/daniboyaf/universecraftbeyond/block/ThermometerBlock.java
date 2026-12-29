package com.daniboyaf.universecraftbeyond.block;

import com.daniboyaf.universecraftbeyond.util.Temperature;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

// Bloco de termometro: le a temperatura dos vizinhos e emite sinal redstone
// proporcional (frio 0, aquecido ~7, critico 15).
public class ThermometerBlock extends Block {
    public static final IntegerProperty POWER = BlockStateProperties.POWER;

    private final boolean steel;

    public ThermometerBlock(Properties properties) {
        this(properties, false);
    }

    public ThermometerBlock(Properties properties, boolean steel) {
        super(properties);
        this.steel = steel;
        registerDefaultState(stateDefinition.any().setValue(POWER, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(POWER);
    }

    @Override
    protected boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return state.getValue(POWER);
    }

    @Override
    protected int getDirectSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return state.getValue(POWER);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean moved) {
        level.scheduleTick(pos, this, 10);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block,
            BlockPos fromPos, boolean moved) {
        level.scheduleTick(pos, this, 10);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        int temp = Temperature.of(level, pos);
        for (Direction dir : Direction.values()) {
            temp = Math.max(temp, Temperature.of(level, pos.relative(dir)));
        }
        int power = steel ? (temp < 100 ? temp / 25 : Math.min(15, 4 + temp / 100))
                : temp < 40 ? 0 : Math.min(15, temp / 25);
        if (power != state.getValue(POWER)) {
            level.setBlock(pos, state.setValue(POWER, power), 3);
        }
        level.scheduleTick(pos, this, 20);
    }
}
