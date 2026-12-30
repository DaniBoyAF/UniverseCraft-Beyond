package com.daniboyaf.universecraftbeyond.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.horse.Horse;
import net.minecraft.world.level.Level;

/** Buggy lunar do Galacticraft: veiculo montavel. */
public class Buggy extends Horse {
    public Buggy(EntityType<? extends Horse> type, Level level) {
        super(type, level);
        setTamed(true);
    }

    @Override
    public boolean isFood(net.minecraft.world.item.ItemStack stack) {
        return false;
    }
}
