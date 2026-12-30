package com.daniboyaf.universecraftbeyond.client;

import com.daniboyaf.universecraftbeyond.menu.OxygenCompressorMenu;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

// Menu igual a imagem do Galacticraft.
public class OxygenCompressorScreen extends AbstractContainerScreen<OxygenCompressorMenu> {
    public OxygenCompressorScreen(OxygenCompressorMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    private void slotBox(GuiGraphics g, int x, int y) {
        g.fill(leftPos + x - 1, topPos + y - 1, leftPos + x + 17, topPos + y + 17, 0xFF555555);
        g.fill(leftPos + x, topPos + y, leftPos + x + 16, topPos + y + 16, 0xFF8B8B8B);
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        g.fill(leftPos, topPos, leftPos + imageWidth, topPos + imageHeight, 0xFFC6C6C6);
        slotBox(g, 26, 20);
        slotBox(g, 62, 20);
        slotBox(g, 134, 62);
        // barras In:
        g.fill(leftPos + 104, topPos + 20, leftPos + 168, topPos + 28, 0xFF555555);
        g.fill(leftPos + 104, topPos + 34, leftPos + 168, topPos + 42, 0xFF555555);
        int fill = Math.min(62, menu.data.get(1) * 62 / 2700);
        g.fill(leftPos + 105, topPos + 21, leftPos + 105 + fill, topPos + 27, 0xFF7FD4FF);
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) slotBox(g, 8 + col * 18, 84 + row * 18);
        }
        for (int col = 0; col < 9; col++) slotBox(g, 8 + col * 18, 142);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        g.drawString(font, "Compressor de Gases", 8, 6, 0x404040, false);
        g.drawString(font, "In:", 88, 20, 0x404040, false);
        g.drawString(font, "In:", 88, 34, 0x404040, false);
        int status = menu.data.get(0);
        String text = status == 1 ? "Status: Enchendo tanque"
                : status == 2 ? "Status: Sem gas entrando"
                : status == 3 ? "Status: Tanque cheio"
                : status == 4 ? "Status: Gas diferente no tanque" : "Status: Sem tanque valido";
        g.drawString(font, text, 8, 48, status == 1 || status == 3 ? 0x1A8A1A : 0xCC2222, false);
        g.drawString(font, "Uso de gas: 48/s", 8, 62, 0x404040, false);
        g.drawString(font, "Inventory", 8, 74, 0x404040, false);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        renderTooltip(g, mouseX, mouseY);
    }
}
