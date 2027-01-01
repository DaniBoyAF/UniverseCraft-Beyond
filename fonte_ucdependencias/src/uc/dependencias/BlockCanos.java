package uc.dependencias;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * Bloco de Canos: placas de blindagem de aco em cima/embaixo e tres
 * canos no meio (modelo 3D em elements). Conduz combustivel/gas (fluido Forge) entre vizinhos via TileEntityCanos.
 * Nomes SRG conferidos em BlockMotor.
 */
public class BlockCanos extends Block {
    public BlockCanos() {
        super(Material.field_151573_f); // Material.IRON
        setRegistryName("ucdependencias:bloco_canos");
        func_149663_c("ucdependencias.bloco_canos");
        func_149647_a(DependenciasMod.TAB);
        func_149711_c(8.0F);
        func_149752_b(30.0F);
    }

    @Override
    public boolean func_149662_c(IBlockState state) {     // isOpaqueCube
        return false;
    }

    @Override
    public boolean func_149686_d(IBlockState state) {     // isFullCube
        return false;
    }

    @Override
    public boolean hasTileEntity(IBlockState state) {
        return true;
    }

    @Override
    public TileEntity createTileEntity(World world, IBlockState state) {
        return new TileEntityCanos();
    }
}
