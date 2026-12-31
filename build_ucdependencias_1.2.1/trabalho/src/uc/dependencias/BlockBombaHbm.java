package uc.dependencias;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * Bombas explosivas do addon integradas ao HBM (itens confirmados no log
 * e radiacao aplicada via SpaceRadiation -> ContaminationUtil do HBM).
 * Mao vazia arma; shift+clique desarma; sinal de redstone tambem arma.
 */
public class BlockBombaHbm extends Block {

    public static final int NUCLEAR = 0;
    public static final int ANTIMATERIA = 1;
    public static final int GIGATON_30 = 2; // Leviata

    private final int tipo;

    public BlockBombaHbm(String nome, int tipo, float dureza, float resistencia) {
        super(Material.field_151573_f); // Material.IRON
        this.tipo = tipo;
        setRegistryName("ucdependencias:" + nome);
        func_149663_c("ucdependencias." + nome);
        func_149647_a(DependenciasMod.TAB);
        func_149711_c(dureza);
        func_149752_b(resistencia);
    }

    public int getTipo() {
        return tipo;
    }

    @Override
    public boolean hasTileEntity(IBlockState state) {
        return true;
    }

    @Override
    public TileEntity createTileEntity(World world, IBlockState state) {
        if (tipo == NUCLEAR) {
            return new TileEntityBombaHbm.Nuclear();
        }
        if (tipo == ANTIMATERIA) {
            return new TileEntityBombaHbm.Antimateria();
        }
        return new TileEntityBombaHbm.Gigaton30();
    }

    @Override
    public boolean func_180639_a(World world, BlockPos pos, IBlockState state,
            EntityPlayer player, EnumHand hand, EnumFacing facing,
            float hitX, float hitY, float hitZ) {
        if (hand != EnumHand.MAIN_HAND) {
            return true;
        }
        TileEntity te = world.func_175625_s(pos);
        if (!(te instanceof TileEntityBombaHbm)) {
            return false;
        }
        TileEntityBombaHbm bomba = (TileEntityBombaHbm) te;

        if (player.func_70093_af()) { // shift+clique: desarma se estiver armada
            if (!bomba.estaArmada()) {
                return false;
            }
            if (!world.field_72995_K) {
                bomba.desarmar(player);
            }
            return true;
        }

        if (!player.func_184586_b(hand).func_190926_b()) {
            return false; // segurando item/bloco: deixa construir encostado
        }

        if (!world.field_72995_K) {
            bomba.armar(player);
        }
        return true;
    }
}