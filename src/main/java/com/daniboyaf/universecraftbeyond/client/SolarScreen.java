package com.daniboyaf.universecraftbeyond.client;

import com.daniboyaf.universecraftbeyond.UniverseCraftBeyond;
import com.daniboyaf.universecraftbeyond.menu.SolarMenu;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public class SolarScreen extends AbstractContainerScreen<SolarMenu> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
            UniverseCraftBeyond.MODID, "textures/gui/machine.png");

    public SolarScreen(SolarMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        int filled = menu.energy() * 100 / 25000;
        graphics.fill(leftPos + 38, topPos + 30, leftPos + 38 + filled, topPos + 40, 0xFF33CC66);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, 8, 6, 0x404040, false);
        graphics.drawString(font, "Bateria: " + menu.energy() + " / 25000 gJ", 8, 46, 0x404040, false);
        graphics.drawString(font, "Gerando: " + menu.rate() + " gJ/s", 8, 58, 0x404040, false);
        graphics.drawString(font, "Angulo do painel: " + menu.angle() + " graus (segue o sol)", 8, 70, 0x606060, false);
        graphics.drawString(font, playerInventoryTitle, 8, imageHeight - 94, 0x404040, false);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }
}
