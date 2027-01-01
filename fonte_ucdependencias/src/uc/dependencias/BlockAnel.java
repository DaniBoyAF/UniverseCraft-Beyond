package uc.dependencias;

import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;

/**
 * Bloco dos aneis de Saturno: gelo compacto (escorregadio, som de vidro/gelo)
 * ou rocha silicatica (som de pedra).
 */
public class BlockAnel extends Block {
    public BlockAnel(String nome, boolean gelo) {
        super(gelo ? Material.field_151598_x : Material.field_151576_e);
        setRegistryName("ucdependencias:" + nome);
        func_149663_c("ucdependencias." + nome);
        func_149647_a(DependenciasMod.TAB);
        func_149711_c(gelo ? 0.5F : 1.5F);
        func_149752_b(gelo ? 2.5F : 6.0F);
        func_149672_a(gelo ? SoundType.field_185853_f : SoundType.field_185851_d);
        if (gelo) {
            field_149765_K = 0.98F; // slipperiness do gelo vanilla
        }
    }
}