package com.daniboyaf.universecraftbeyond.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.level.Level;

/** Aranha evoluida da Lua (Galacticraft). */
public class EvolvedSpider extends Spider {
    public EvolvedSpider(EntityType<? extends Spider> type, Level level) {
        super(type, level);
    }
}
