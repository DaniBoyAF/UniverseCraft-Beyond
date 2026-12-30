package com.daniboyaf.universecraftbeyond.client;

import com.daniboyaf.universecraftbeyond.menu.CompressorMenu;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class CompressorScreen extends AbstractContainerScreen<CompressorMenu> {
    public CompressorScreen(CompressorMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    private void slotBox(GuiGraphics g, int x, int y) {
        g.fill(leftPos + x - 1, topPos + y - 1, leftPos + x + 17, topPos + y + 17, 0xFF555555);
        g.fill(leftPos + x, topPos + y, leftPos + x + 16, topPos + y + 16, 0xFF8B8B8B);
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        g.fill(leftPos, topPos, leftPos + imageWidth, topPos + imageHeight, 0xFFC6C6C6);
        slotBox(g, 44, 35);
        slotBox(g, 116, 35);
        // barra de progresso
        g.fill(leftPos + 66, topPos + 40, leftPos + 110, topPos + 48, 0xFF555555);
        g.fill(leftPos + 67, topPos + 41, leftPos + 67 + menu.progress() * 42 / 100, topPos + 47, 0xFF2ECC40);
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) slotBox(g, 8 + col * 18, 84 + row * 18);
        }
        for (int col = 0; col < 9; col++) slotBox(g, 8 + col * 18, 142);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        g.drawString(font, "Compressor", 8, 6, 0x404040, false);
        g.drawString(font, "2 lingotes -> 1 comprimido", 30, 20, 0x606060, false);
        g.drawString(font, menu.progress() > 0 ? "Status: Comprimindo" : "Status: Idle", 44, 60, 0xE6B800, false);
        g.drawString(font, "Inventory", 8, 74, 0x404040, false);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        renderTooltip(g, mouseX, mouseY);
    }
}
