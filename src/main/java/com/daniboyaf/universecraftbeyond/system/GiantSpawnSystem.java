package com.daniboyaf.universecraftbeyond.system;

import com.daniboyaf.universecraftbeyond.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Gigante na Terra: 1 em 30000 por segundo, a noite, perto do jogador. */
public final class GiantSpawnSystem {
    private GiantSpawnSystem() {}

    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (player.tickCount % 20 != 0) return;
        if (!player.level().dimension().equals(Level.OVERWORLD)) return;
        ServerLevel level = player.serverLevel();
        if (level.isDay()) return;
        if (level.random.nextInt(30000) != 0) return;
        BlockPos pos = player.blockPosition().offset(
                level.random.nextInt(33) - 16, 0, level.random.nextInt(33) - 16);
        BlockPos ground = level.getHeightmapPos(
                net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, pos);
        var giant = ModEntities.GIANT_ZOMBIE.get().create(level);
        if (giant != null) {
            giant.moveTo(ground.getX() + 0.5, ground.getY(), ground.getZ() + 0.5, 0, 0);
            level.addFreshEntity(giant);
        }
    }
}
