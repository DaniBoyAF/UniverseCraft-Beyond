package com.daniboyaf.universecraftbeyond.client;

import com.daniboyaf.universecraftbeyond.network.OpenEquipmentPayload;
import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.KeyMapping;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

// Tecla G: menu de equipamentos espaciais (igual Galacticraft).
public class KeyBindings {
    public static final KeyMapping OPEN_EQUIPMENT = new KeyMapping(
            "key.universecraft_beyond.equipment", InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_G, "key.categories.universecraft_beyond");

    public static void register(RegisterKeyMappingsEvent event) {
        event.register(OPEN_EQUIPMENT);
    }

    public static void onClientTick(ClientTickEvent.Post event) {
        while (OPEN_EQUIPMENT.consumeClick()) {
            PacketDistributor.sendToServer(new OpenEquipmentPayload());
        }
    }
}
