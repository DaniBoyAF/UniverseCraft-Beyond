package com.daniboyaf.universecraftbeyond.client;

import com.daniboyaf.universecraftbeyond.menu.EquipmentMenu;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

// Tela de equipamentos do Galacticraft: mascara + gear ao lado da armadura.
public class EquipmentScreen extends AbstractContainerScreen<EquipmentMenu> {
    public EquipmentScreen(EquipmentMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    private void slotBox(GuiGraphics g, int x, int y) {
        g.fill(leftPos + x - 1, topPos + y - 1, leftPos + x + 17, topPos + y + 17, 0xFF373737);
        g.fill(leftPos + x, topPos + y, leftPos + x + 16, topPos + y + 16, 0xFF8B8B8B);
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        g.fill(leftPos, topPos, leftPos + imageWidth, topPos + imageHeight, 0xFFC6C6C6);
        g.fill(leftPos, topPos, leftPos + imageWidth, topPos + 1, 0xFFFFFFFF);
        g.fill(leftPos, topPos + imageHeight - 1, leftPos + imageWidth, topPos + imageHeight, 0xFF555555);
        slotBox(g, 44, 35);
        slotBox(g, 116, 35);
        for (int i = 0; i < 4; i++) slotBox(g, 26 + i * 36, 58);
        g.drawString(font, "Forro termico", leftPos + 62, topPos + 48, 0x404040, false);
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) slotBox(g, 8 + col * 18, 84 + row * 18);
        }
        for (int col = 0; col < 9; col++) slotBox(g, 8 + col * 18, 142);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        g.drawString(font, "Equipamentos Espaciais", 28, 6, 0x404040, false);
        g.drawString(font, "Mascara", 38, 24, 0x404040, false);
        g.drawString(font, "Gear/Paraquedas", 92, 24, 0x404040, false);
        g.drawString(font, "Inventory", 8, 74, 0x404040, false);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        renderTooltip(g, mouseX, mouseY);
    }
}
