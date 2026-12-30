package com.daniboyaf.universecraftbeyond.client;

import com.daniboyaf.universecraftbeyond.menu.FabricatorMenu;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

// Menu igual a imagem do Galacticraft: titulo, slots ligados por trilhas,
// barra escura no topo, Status amarelo, barra de energia com raio.
public class FabricatorScreen extends AbstractContainerScreen<FabricatorMenu> {
    public FabricatorScreen(FabricatorMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageHeight = 200;
    }

    private void slotBox(GuiGraphics g, int x, int y) {
        g.fill(leftPos + x - 1, topPos + y - 1, leftPos + x + 17, topPos + y + 17, 0xFF555555);
        g.fill(leftPos + x, topPos + y, leftPos + x + 16, topPos + y + 16, 0xFF8B8B8B);
    }

    private void track(GuiGraphics g, int x1, int y1, int x2, int y2) {
        g.fill(leftPos + Math.min(x1, x2), topPos + Math.min(y1, y2),
                leftPos + Math.max(x1, x2) + 4, topPos + Math.max(y1, y2) + 4, 0xFF9A9A9A);
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        g.fill(leftPos, topPos, leftPos + imageWidth, topPos + imageHeight, 0xFFC6C6C6);
        g.fill(leftPos, topPos, leftPos + imageWidth, topPos + 1, 0xFFFFFFFF);
        // barra escura do topo
        g.fill(leftPos + 96, topPos + 20, leftPos + 142, topPos + 36, 0xFF3A3A3A);
        // trilhas ligando os slots, igual a imagem
        track(g, 30, 26, 84, 26);
        track(g, 84, 26, 84, 44);
        track(g, 96, 68, 118, 68);
        track(g, 118, 60, 118, 68);
        track(g, 134, 50, 150, 50);
        track(g, 156, 36, 156, 50);
        track(g, 156, 50, 156, 84);
        int[][] slots = {{14, 20}, {80, 44}, {80, 64}, {118, 44}, {150, 20}, {150, 84}};
        for (int[] s : slots) {
            slotBox(g, s[0], s[1]);
        }
        // barra de energia amarela com raio
        g.drawString(font, "\u26A1", leftPos + 8, topPos + 92, 0xFFCC00, false);
        g.fill(leftPos + 22, topPos + 92, leftPos + 86, topPos + 102, 0xFF555555);
        int filled = menu.energy() * 62 / 10000;
        g.fill(leftPos + 23, topPos + 93, leftPos + 23 + filled, topPos + 101, 0xFFFFD633);
        // slots do inventario
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                slotBox(g, 8 + col * 18, 118 + row * 18);
            }
        }
        for (int col = 0; col < 9; col++) {
            slotBox(g, 8 + col * 18, 176);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        g.drawString(font, "Circuit Fabricator", 8, 6, 0x404040, false);
        g.drawString(font, "Status:", 96, 84, 0x404040, false);
        String status = menu.progress() > 0 ? "Fabricando" : "Idle";
        g.drawString(font, status, 106, 96, 0xE6B800, false);
        g.drawString(font, "Inventory", 8, 108, 0x404040, false);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        renderTooltip(g, mouseX, mouseY);
    }
}
