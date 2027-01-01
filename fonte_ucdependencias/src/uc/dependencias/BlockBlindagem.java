package uc.dependencias;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
public class BlockBlindagem extends Block {
    public BlockBlindagem(String nome, float dureza, float resistencia) {
        super(Material.field_151573_f);
        setRegistryName("ucdependencias:" + nome);
        func_149663_c("ucdependencias." + nome);
        func_149647_a(DependenciasMod.TAB);
        func_149711_c(dureza);
        func_149752_b(resistencia);
    }
}
