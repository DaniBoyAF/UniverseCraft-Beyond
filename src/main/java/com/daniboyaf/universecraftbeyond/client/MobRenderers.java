package com.daniboyaf.universecraftbeyond.client;

import com.daniboyaf.universecraftbeyond.registry.ModEntities;
import net.minecraft.client.renderer.entity.SkeletonRenderer;
import net.minecraft.client.renderer.entity.SpiderRenderer;
import net.minecraft.client.renderer.entity.ZombieRenderer;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Renderers dos mobs reaproveitando os modelos vanilla. */
public final class MobRenderers {
    private MobRenderers() {}

    public static void register(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.EVOLVED_ZOMBIE.get(), ZombieRenderer::new);
        event.registerEntityRenderer(ModEntities.EVOLVED_SKELETON.get(), SkeletonRenderer::new);
        event.registerEntityRenderer(ModEntities.EVOLVED_SPIDER.get(), SpiderRenderer::new);
        event.registerEntityRenderer(ModEntities.RAD_ZOMBIE.get(), ZombieRenderer::new);
        event.registerEntityRenderer(ModEntities.GIANT_ZOMBIE.get(), ZombieRenderer::new);
        event.registerEntityRenderer(ModEntities.BUGGY.get(), net.minecraft.client.renderer.entity.HorseRenderer::new);
    }
}
