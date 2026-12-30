package com.daniboyaf.universecraftbeyond.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Skeleton;
import net.minecraft.world.level.Level;

/** Esqueleto evoluido da Lua (Galacticraft). */
public class EvolvedSkeleton extends Skeleton {
    public EvolvedSkeleton(EntityType<? extends Skeleton> type, Level level) {
        super(type, level);
    }

}
