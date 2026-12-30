package com.daniboyaf.universecraftbeyond.system;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Lua: gravidade baixa (1/6) e sem ar - precisa mascara+gear+tanque nos slots G. */
public final class MoonSystem {
    private MoonSystem() {}

    public static final ResourceKey<Level> MOON = ResourceKey.create(Registries.DIMENSION,
            ResourceLocation.fromNamespaceAndPath("universecraft_beyond", "moon"));
    private static final ResourceLocation GRAVITY_ID =
            ResourceLocation.fromNamespaceAndPath("universecraft_beyond", "moon_gravity");

    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        String dim = player.level().dimension().location().toString();
        boolean onMoon = dim.startsWith("universecraft_beyond:");
        AttributeInstance gravity = player.getAttribute(Attributes.GRAVITY);
        if (gravity != null) {
            boolean has = gravity.getModifier(GRAVITY_ID) != null;
            if (onMoon && !has) {
                gravity.addTransientModifier(new AttributeModifier(GRAVITY_ID, -0.83,
                        AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
            } else if (!onMoon && has) {
                gravity.removeModifier(GRAVITY_ID);
            }
        }
        if (onMoon && player.tickCount % 20 == 0 && !player.isCreative() && !player.isSpectator()) {
            var data = player.getPersistentData().getCompound("universecraft_equipment");
            boolean hasMask = data.contains("mask");
            boolean hasGear = data.contains("gear");
            if (!hasMask || !hasGear) {
                player.hurt(player.damageSources().drown(), 1.0F);
                player.displayClientMessage(Component.literal(
                        "Sem ar! Equipe mascara + gear (tecla G)"), true);
            }
        }
    }
}
