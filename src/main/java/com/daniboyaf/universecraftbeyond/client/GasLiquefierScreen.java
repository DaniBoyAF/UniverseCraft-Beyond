package com.daniboyaf.universecraftbeyond.client;

import com.daniboyaf.universecraftbeyond.menu.GasLiquefierMenu;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

// Menu igual a imagem: barra de energia, botao Process, Status.
public class GasLiquefierScreen extends AbstractContainerScreen<GasLiquefierMenu> {
    public GasLiquefierScreen(GasLiquefierMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    protected void init() {
        super.init();
        addRenderableWidget(Button.builder(Component.literal("Process"),
                button -> minecraft.gameMode.handleInventoryButtonClick(menu.containerId, 0))
                .bounds(leftPos + 44, topPos + 28, 88, 20).build());
    }

    private void slotBox(GuiGraphics g, int x, int y) {
        g.fill(leftPos + x - 1, topPos + y - 1, leftPos + x + 17, topPos + y + 17, 0xFF555555);
        g.fill(leftPos + x, topPos + y, leftPos + x + 16, topPos + y + 16, 0xFF8B8B8B);
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        g.fill(leftPos, topPos, leftPos + imageWidth, topPos + imageHeight, 0xFFC6C6C6);
        g.drawString(font, "\u26A1", leftPos + 26, topPos + 14, 0xFFCC00, false);
        g.fill(leftPos + 44, topPos + 14, leftPos + 132, topPos + 22, 0xFF555555);
        g.fill(leftPos + 45, topPos + 15, leftPos + 45 + menu.data.get(1) * 86 / 200, topPos + 21, 0xFFFFD633);
        slotBox(g, 44, 62);
        slotBox(g, 134, 62);
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) slotBox(g, 8 + col * 18, 84 + row * 18);
        }
        for (int col = 0; col < 9; col++) slotBox(g, 8 + col * 18, 142);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        g.drawString(font, "Gas Liquefier", 8, 4, 0x404040, false);
        int status = menu.data.get(0);
        String text = status == 1 ? "Pronto" : status == 2 ? "Processando"
                : status == 3 ? "Sem lata" : status == 4 ? "Sem energia" : "No gas";
        g.drawString(font, "Status:", 66, 52, 0x404040, false);
        g.drawString(font, text, 66, 64, status == 1 || status == 2 ? 0x1A8A1A : 0xCC2222, false);
        g.drawString(font, "Inventory", 8, 74, 0x404040, false);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        renderTooltip(g, mouseX, mouseY);
    }
}
