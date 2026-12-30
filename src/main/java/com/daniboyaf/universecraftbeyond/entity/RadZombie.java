package com.daniboyaf.universecraftbeyond.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.Level;

/** Zumbi radioativo (HBM): irradia quem chega perto. */
public class RadZombie extends Zombie {
    public RadZombie(EntityType<? extends Zombie> type, Level level) {
        super(type, level);
    }
}
