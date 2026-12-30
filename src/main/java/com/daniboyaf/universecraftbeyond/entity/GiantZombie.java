package com.daniboyaf.universecraftbeyond.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.Level;

/** Gigante: mesmo codigo do zumbi comum, so que enorme. Spawn raro 1/30000. */
public class GiantZombie extends Zombie {
    public GiantZombie(EntityType<? extends Zombie> type, Level level) {
        super(type, level);
        var scale = getAttribute(Attributes.SCALE);
        if (scale != null) scale.setBaseValue(3.0);
        var health = getAttribute(Attributes.MAX_HEALTH);
        if (health != null) {
            health.setBaseValue(100.0);
            setHealth(100.0F);
        }
    }
}
