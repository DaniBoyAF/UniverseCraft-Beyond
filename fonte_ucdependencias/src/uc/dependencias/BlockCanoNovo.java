package uc.dependencias;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

/**
 * Canos novos pedidos pelo Daniel: Titanio (transporte de
 * combustivel/gas mais rapido), Desh Protegido (material de Marte,
 * resistencia alta) e Energia (Tier 3 pra cima, Forge Energy).
 * Mesmo modelo 3D do Bloco de Canos, textura da blindagem do material.
 */
public class BlockCanoNovo extends Block {

    public static final int TITANIO = 0;
    public static final int DESH = 1;
    public static final int ENERGIA = 2;
    private final int tipo;

    public BlockCanoNovo(String nome, int tipo, float dureza, float resistencia) {
        super(Material.field_151573_f); // Material.IRON
        this.tipo = tipo;
        setRegistryName("ucdependencias:" + nome);
        func_149663_c("ucdependencias." + nome);
        func_149647_a(DependenciasMod.TAB);
        func_149711_c(dureza);
        func_149752_b(resistencia);
    }

    @Override public boolean func_149662_c(IBlockState state) { return false; } // isOpaqueCube
    @Override public boolean func_149686_d(IBlockState state) { return false; } // isFullCube
    @Override public boolean hasTileEntity(IBlockState state) { return true; }

    @Override
    public TileEntity createTileEntity(World world, IBlockState state) {
        if (tipo == TITANIO) return new TileEntityCanos.Titanio();
        if (tipo == DESH) return new TileEntityCanos.Desh();
        return new TileEntityCanoEnergia();
    }
}
