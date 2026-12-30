package com.daniboyaf.universecraftbeyond.client;

import com.daniboyaf.universecraftbeyond.menu.GenericMenu;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

// Menu no estilo Galacticraft: painel cinza, barra de energia amarela
// com raio a esquerda, barra de tanque azul a direita, Status colorido.
public class GenericScreen extends AbstractContainerScreen<GenericMenu> {
    public GenericScreen(GenericMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    private void slotBox(GuiGraphics g, int x, int y) {
        g.fill(leftPos + x - 1, topPos + y - 1, leftPos + x + 17, topPos + y + 17, 0xFF373737);
        g.fill(leftPos + x, topPos + y, leftPos + x + 16, topPos + y + 16, 0xFF8B8B8B);
        g.fill(leftPos + x, topPos + y, leftPos + x + 16, topPos + y + 1, 0xFFB5B5B5);
    }

    private String originalGui() {
        String t = title.getString().toLowerCase();
        if (t.contains("fabricador") || t.contains("circuit")) return "circuit_fabricator";
        if (t.contains("carvao") || t.contains("coal")) return "coal_generator";
        if (t.contains("descompressor") || t.contains("decompressor")) return "decompressor";
        if (t.contains("desconstrutor") || t.contains("deconstructor")) return "deconstructor";
        if (t.contains("arco") || t.contains("arc")) return "electric_arc_furnace";
        if (t.contains("fornalha eletrica") || t.contains("electric furnace")) return "electric_furnace";
        if (t.contains("compressor")) return "ingot_compressor";
        if (t.contains("armazenamento de energia") || t.contains("energy storage")) return "energy_storage_module";
        if (t.contains("combustivel") || t.contains("fuel loader")) return "fuel_loader";
        if (t.contains("distribuidor") || t.contains("bubble")) return "oxygen_distributor";
        if (t.contains("selador") || t.contains("sealer")) return "oxygen_sealer";
        if (t.contains("oxigenio") || t.contains("oxygen")) return "oxygen_storage_module";
        if (t.contains("refinaria") || t.contains("refinery")) return "refinery";
        if (t.contains("nasa") || t.contains("workbench")) return "rocketbench";
        if (t.contains("solar")) return "solar";
        if (t.contains("caldeira") || t.contains("boiler")) return "gui_boiler";
        if (t.contains("sirene") || t.contains("siren")) return "gui_siren";
        if (t.contains("chaves") || t.contains("keyforge")) return "gui_keyforge";
        if (t.contains("missil") || t.contains("missile")) return "gui_missile_assembly";
        if (t.contains("satelite") || t.contains("sat")) return "gui_sat_linker";
        if (t.contains("laser")) return "gui_laser_miner";
        if (t.contains("rtg")) return "gui_rtg";
        if (t.contains("turbina") || t.contains("turbine")) return "gui_turbine_large";
        if (t.contains("campo") || t.contains("force")) return "gui_field";
        if (t.contains("radar")) return "gui_radar_nt";
        return null;
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        String gui = originalGui();
        if (gui != null) {
            g.blit(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
                    "universecraft_beyond", "textures/gui/" + gui + ".png"),
                    leftPos, topPos, 0, 0, imageWidth, imageHeight, 256, 256);
            slotBox(g, 44, 35);
            slotBox(g, 116, 35);
            for (int row = 0; row < 3; row++) {
                for (int col = 0; col < 9; col++) slotBox(g, 8 + col * 18, 84 + row * 18);
            }
            for (int col = 0; col < 9; col++) slotBox(g, 8 + col * 18, 142);
            return;
        }
        // fundo cinza claro estilo GC com borda
        g.fill(leftPos, topPos, leftPos + imageWidth, topPos + imageHeight, 0xFFC6C6C6);
        g.fill(leftPos, topPos, leftPos + imageWidth, topPos + 1, 0xFFFFFFFF);
        g.fill(leftPos, topPos, leftPos + 1, topPos + imageHeight, 0xFFFFFFFF);
        g.fill(leftPos, topPos + imageHeight - 1, leftPos + imageWidth, topPos + imageHeight, 0xFF555555);
        g.fill(leftPos + imageWidth - 1, topPos, leftPos + imageWidth, topPos + imageHeight, 0xFF555555);
        // barra de energia vertical amarela (esquerda)
        int energy = Math.min(1000, menu.data.get(1));
        g.fill(leftPos + 8, topPos + 18, leftPos + 20, topPos + 78, 0xFF373737);
        int eh = energy * 58 / 1000;
        g.fill(leftPos + 9, topPos + 77 - eh, leftPos + 19, topPos + 77, 0xFFFFD633);
        g.drawString(font, "\u26A1", leftPos + 9, topPos + 6, 0xFFCC00, false);
        // barra de tanque vertical azul (direita)
        int tank = Math.min(16000, menu.data.get(2));
        g.fill(leftPos + 156, topPos + 18, leftPos + 168, topPos + 78, 0xFF373737);
        int th = tank * 58 / 16000;
        g.fill(leftPos + 157, topPos + 77 - th, leftPos + 167, topPos + 77, 0xFF33AAFF);
        // seta de processo entre os slots
        g.drawString(font, "\u25B6", leftPos + 82, topPos + 38, 0xFF555555, false);
        slotBox(g, 44, 35);
        slotBox(g, 116, 35);
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) slotBox(g, 8 + col * 18, 84 + row * 18);
        }
        for (int col = 0; col < 9; col++) slotBox(g, 8 + col * 18, 142);
    }

    private boolean isReactor() {
        String t = title.getString().toLowerCase();
        return t.contains("reator") || t.contains("nuclear") || t.contains("centrifuga")
                || t.contains("centrifuge");
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        if (isReactor()) {
            // console estilo RBMK do HBM: fundo escuro, texto verde
            g.fill(24, 16, 152, 72, 0xFF101410);
            g.fill(24, 16, 152, 17, 0xFF33AA33);
            boolean on = menu.data.get(0) == 1;
            g.drawString(font, "RBMK CONTROL", 28, 20, 0x55FF55, false);
            g.drawString(font, on ? "Status: OPERANDO" : "Status: PARADO / SEM RESFRIAMENTO",
                    28, 32, on ? 0x55FF55 : 0xFF5555, false);
            g.drawString(font, "Energia: " + menu.data.get(1) + "k gJ", 28, 44, 0xAAFFAA, false);
            g.drawString(font, "Temp: " + (on ? "850 C" : "25 C"), 28, 56, 0xFFCC55, false);
            g.drawString(font, title, 28, 6, 0x404040, false);
            g.drawString(font, "Inventory", 8, 74, 0x404040, false);
            return;
        }
        g.drawString(font, title, 28, 6, 0x404040, false);
        boolean on = menu.data.get(0) == 1;
        g.drawString(font, "Status:", 72, 54, 0x404040, false);
        g.drawString(font, on ? "Funcionando" : "Parado", 62, 64,
                on ? 0x1A8A1A : 0xCC2222, false);
        g.drawString(font, menu.data.get(1) + "k gJ", 6, 68, 0x404040, false);
        g.drawString(font, menu.data.get(2) + " mB", 140, 68, 0x404040, false);
        g.drawString(font, "Inventory", 8, 74, 0x404040, false);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        renderTooltip(g, mouseX, mouseY);
    }
}
