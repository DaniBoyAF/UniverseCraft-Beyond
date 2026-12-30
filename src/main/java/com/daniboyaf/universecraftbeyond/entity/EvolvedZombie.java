package com.daniboyaf.universecraftbeyond.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.Level;

/** Zumbi evoluido da Lua (Galacticraft): nao queima no sol, mais forte. */
public class EvolvedZombie extends Zombie {
    public EvolvedZombie(EntityType<? extends Zombie> type, Level level) {
        super(type, level);
    }

    @Override
    protected boolean isSunSensitive() {
        return false;
    }
}
