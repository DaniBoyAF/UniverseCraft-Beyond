package com.daniboyaf.universecraftbeyond.system;

import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Giant;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;

/** Faz o gigante vanilla funcionar: ele nasce sem IA nenhuma,
 *  entao recebe as mesmas metas do zumbi comum ao entrar no mundo. */
public final class VanillaGiantFix {
    private VanillaGiantFix() {}

    public static void onEntityJoin(EntityJoinLevelEvent event) {
        if (!(event.getEntity() instanceof Giant giant)) return;
        if (giant.getPersistentData().getBoolean("universecraft_giant_fixed")) return;
        giant.getPersistentData().putBoolean("universecraft_giant_fixed", true);
        giant.goalSelector.addGoal(0, new FloatGoal(giant));
        giant.goalSelector.addGoal(2, new MeleeAttackGoal(giant, 1.0, false));
        giant.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(giant, 1.0));
        giant.goalSelector.addGoal(8, new LookAtPlayerGoal(giant, Player.class, 8.0F));
        giant.goalSelector.addGoal(8, new RandomLookAroundGoal(giant));
        giant.targetSelector.addGoal(1, new HurtByTargetGoal(giant));
        giant.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(giant, Player.class, true));
        giant.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(giant, Villager.class, false));
        var speed = giant.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED);
        if (speed != null && speed.getBaseValue() < 0.2) speed.setBaseValue(0.23);
    }
}
