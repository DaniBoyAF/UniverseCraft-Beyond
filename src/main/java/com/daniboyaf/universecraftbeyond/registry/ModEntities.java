package com.daniboyaf.universecraftbeyond.registry;

import com.daniboyaf.universecraftbeyond.UniverseCraftBeyond;
import com.daniboyaf.universecraftbeyond.entity.EvolvedSkeleton;
import com.daniboyaf.universecraftbeyond.entity.GiantZombie;
import com.daniboyaf.universecraftbeyond.entity.Buggy;
import com.daniboyaf.universecraftbeyond.entity.EvolvedSpider;
import com.daniboyaf.universecraftbeyond.entity.EvolvedZombie;
import com.daniboyaf.universecraftbeyond.entity.RadZombie;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.monster.Skeleton;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.entity.monster.Zombie;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(Registries.ENTITY_TYPE, UniverseCraftBeyond.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<EvolvedZombie>> EVOLVED_ZOMBIE =
            ENTITIES.register("evolved_zombie", () -> EntityType.Builder
                    .of(EvolvedZombie::new, MobCategory.MONSTER).sized(0.6F, 1.95F)
                    .build("evolved_zombie"));
    public static final DeferredHolder<EntityType<?>, EntityType<EvolvedSkeleton>> EVOLVED_SKELETON =
            ENTITIES.register("evolved_skeleton", () -> EntityType.Builder
                    .of(EvolvedSkeleton::new, MobCategory.MONSTER).sized(0.6F, 1.99F)
                    .build("evolved_skeleton"));
    public static final DeferredHolder<EntityType<?>, EntityType<EvolvedSpider>> EVOLVED_SPIDER =
            ENTITIES.register("evolved_spider", () -> EntityType.Builder
                    .of(EvolvedSpider::new, MobCategory.MONSTER).sized(1.4F, 0.9F)
                    .build("evolved_spider"));
    public static final DeferredHolder<EntityType<?>, EntityType<RadZombie>> RAD_ZOMBIE =
            ENTITIES.register("rad_zombie", () -> EntityType.Builder
                    .of(RadZombie::new, MobCategory.MONSTER).sized(0.6F, 1.95F)
                    .build("rad_zombie"));

    public static final DeferredHolder<EntityType<?>, EntityType<GiantZombie>> GIANT_ZOMBIE =
            ENTITIES.register("giant_zombie", () -> EntityType.Builder
                    .of(GiantZombie::new, MobCategory.MONSTER).sized(1.8F, 5.85F)
                    .build("giant_zombie"));

    public static final DeferredHolder<EntityType<?>, EntityType<Buggy>> BUGGY =
            ENTITIES.register("buggy", () -> EntityType.Builder
                    .of(Buggy::new, MobCategory.CREATURE).sized(1.4F, 1.2F)
                    .build("buggy"));

    public static void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(EVOLVED_ZOMBIE.get(), Zombie.createAttributes().build());
        event.put(EVOLVED_SKELETON.get(), Skeleton.createAttributes().build());
        event.put(EVOLVED_SPIDER.get(), Spider.createAttributes().build());
        event.put(RAD_ZOMBIE.get(), Zombie.createAttributes().build());
        event.put(GIANT_ZOMBIE.get(), Zombie.createAttributes().build());
        event.put(BUGGY.get(), net.minecraft.world.entity.animal.horse.AbstractHorse.createBaseHorseAttributes().build());
    }
}
