package com.daniboyaf.universecraftbeyond.client;

import com.daniboyaf.universecraftbeyond.registry.ModItems;
import com.daniboyaf.universecraftbeyond.util.Temperature;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

/** HUD de temperatura: aparece com termometro na mao.
 *  Comum: temperatura local. Aco (avancado): local + ambiente + faixa segura. */
public final class ThermometerHud {
    private ThermometerHud() {}

    public static void register(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.HOTBAR,
                ResourceLocation.fromNamespaceAndPath("universecraft_beyond", "thermometer"),
                (graphics, delta) -> {
                    Minecraft mc = Minecraft.getInstance();
                    if (mc.player == null || mc.level == null || mc.options.hideGui) return;
                    boolean basic = mc.player.getInventory().contains(
                            new net.minecraft.world.item.ItemStack(ModItems.PORTABLE_THERMOMETER.get()));
                    boolean advanced = mc.player.getInventory().contains(
                            new net.minecraft.world.item.ItemStack(ModItems.STEEL_PORTABLE_THERMOMETER.get()));
                    if (!basic && !advanced) return;
                    int local = Temperature.of(mc.level, mc.player.blockPosition());
                    int x = 8;
                    int y = 8;
                    graphics.fill(x - 3, y - 3, x + 150, y + (advanced ? 32 : 12), 0x88000000);
                    int color = local < 0 ? 0x66CCFF : local > 60 ? 0xFF6644 : 0xFFFFFF;
                    graphics.drawString(mc.font, "Temperatura: " + local + " C", x, y, color, true);
                    if (advanced) {
                        int ambient = Temperature.of(mc.level, mc.player.blockPosition().above(8));
                        graphics.drawString(mc.font, "Ambiente: " + ambient + " C", x, y + 11, 0xCCCCCC, true);
                        String state = local < -10 ? "Frio perigoso" : local > 60 ? "Calor perigoso" : "Seguro";
                        graphics.drawString(mc.font, state, x, y + 22,
                                state.equals("Seguro") ? 0x55FF55 : 0xFF5555, true);
                    }
                });
    }
}
