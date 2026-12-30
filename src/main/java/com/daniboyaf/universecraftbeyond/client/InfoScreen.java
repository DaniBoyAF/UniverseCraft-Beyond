package com.daniboyaf.universecraftbeyond.client;

import com.daniboyaf.universecraftbeyond.menu.InfoMenu;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

// Interface igual as imagens: painel de status, numeros e inventario.
public class InfoScreen extends AbstractContainerScreen<InfoMenu> {
    private final String kind;

    public InfoScreen(InfoMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageHeight = 200;
        this.kind = title.getString();
    }

    private void slotBox(GuiGraphics g, int x, int y) {
        g.fill(leftPos + x - 1, topPos + y - 1, leftPos + x + 17, topPos + y + 17, 0xFF555555);
        g.fill(leftPos + x, topPos + y, leftPos + x + 16, topPos + y + 16, 0xFF8B8B8B);
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        g.fill(leftPos, topPos, leftPos + imageWidth, topPos + imageHeight, 0xFFC6C6C6);
        g.fill(leftPos + 6, topPos + 18, leftPos + imageWidth - 6, topPos + 104, 0xFFD8D8D8);
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) slotBox(g, 8 + col * 18, 118 + row * 18);
        }
        for (int col = 0; col < 9; col++) slotBox(g, 8 + col * 18, 176);
        if (kind.contains("Gerador")) {
            int fuel = menu.data.get(0) * 70 / 16000;
            g.fill(leftPos + 60, topPos + 30, leftPos + 72, topPos + 100, 0xFF555555);
            g.fill(leftPos + 61, topPos + 100 - fuel, leftPos + 71, topPos + 100, 0xFFFF8C1A);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        g.drawString(font, title, 8, 6, 0x404040, false);
        if (kind.contains("Gerador")) {
            g.drawString(font, "Tanque: " + menu.data.get(0) + " / 16.000 mB", 80, 30, 0x404040, false);
            g.drawString(font, "Geracao: " + menu.data.get(2) + " gJ/s", 80, 52, 0x404040, false);
            g.drawString(font, menu.data.get(2) > 0 ? "(Gerando Energia)" : "(Parado)", 80, 64, 0x606060, false);
            g.drawString(font, "Capacidade: " + menu.data.get(1) + " / 500.000 gJ", 80, 84, 0x404040, false);
        } else {
            boolean sealed = menu.data.get(0) == 1;
            boolean industrial = kind.contains("Industrial");
            g.drawString(font, sealed ? "\u2714 AMBIENTE SELADO" : "\u2718 AMBIENTE ABERTO", 12, 26,
                    sealed ? 0x1A8A1A : 0xCC2222, false);
            if (industrial) {
                g.drawString(font, sealed ? "(VERIFICADO - OK)" : "(ERRO: vazamento)", 12, 38, 0x606060, false);
            }
            g.drawString(font, "Temp. Alvo: " + (industrial ? "24" : "22") + " \u00B0C  [+][-]", 12, 54, 0x404040, false);
            g.drawString(font, "Fora: " + menu.data.get(1) + " \u00B0C", 12, 68, 0x404040, false);
            g.drawString(font, "Consumo: " + menu.data.get(2) + " a cada 5 min", 12, 82, 0x404040, false);
            g.drawString(font, "Area: " + (industrial ? "33x33x33" : "11x11x11") + " blocos", 100, 82, 0x606060, false);
            if (!sealed) {
                g.drawString(font, "\u26A0 ALERTA DE VEDACAO: desligado", 12, 94, 0xCC2222, false);
            }
        }
        g.drawString(font, "Inventory", 8, 108, 0x404040, false);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        renderTooltip(g, mouseX, mouseY);
    }
}
