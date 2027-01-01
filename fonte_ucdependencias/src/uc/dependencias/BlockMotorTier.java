package uc.dependencias;

import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * Motor Tier 4-7 colocavel (mesmo comportamento 3D/girar dos motores
 * existentes, via BlockMotor), com TileEntityMotor de entrada/tanque
 * filtrado pelo combustivel do tier. Clique direito com o combustivel
 * na mao insere no motor; mao vazia gira, como os outros motores.
 */
public class BlockMotorTier extends BlockMotor {

    private final int tier;

    public BlockMotorTier(String nome, int tier) {
        this(nome, tier, 0.46875D);
    }

    public BlockMotorTier(String nome, int tier, double meiaLargura) {
        super(nome, meiaLargura);
        this.tier = tier;
        func_149711_c(6.0F + tier);       // setHardness
        func_149752_b(20.0F + 10.0F * tier); // setResistance
    }

    public int getTier() {
        return tier;
    }

    @Override
    public boolean hasTileEntity(IBlockState state) {
        return true;
    }

    @Override
    public TileEntity createTileEntity(World world, IBlockState state) {
        switch (tier) {
            case 1: return new TileEntityMotor.Tier1();
            case 2: return new TileEntityMotor.Tier2();
            case 3: return new TileEntityMotor.Tier3();
            case 9: return new TileEntityMotor.Sublight();
            case 4: return new TileEntityMotor.Tier4();
            case 5: return new TileEntityMotor.Tier5();
            case 6: return new TileEntityMotor.Tier6();
            case CombustivelTier.IONICO: return new TileEntityMotor.Ionico();
            default: return new TileEntityMotor.Tier7();
        }
    }

    @Override
    public boolean func_180639_a(World world, BlockPos pos, IBlockState state,
            EntityPlayer player, EnumHand hand, EnumFacing facing,
            float hitX, float hitY, float hitZ) {
        ItemStack mao = player.func_184586_b(hand); // getHeldItem
        // v2.2.5: recipiente de fluido (galao/balde/celula) abastece o
        // tanque via FluidUtil e nao gira nem entra como item solido -
        // vale pra todo tier com tanque (T1/T2/T3/T6/T7/ionico).
        // Agachado = girar (escape), igual ao BlockMotor.
        if (!player.func_70093_af() && tentarAbastecer(world, pos, player, hand, mao)) {
            return true;
        }
        if (!mao.func_190926_b()) {
            TileEntity te = world.func_175625_s(pos); // getTileEntity
            if (te instanceof TileEntityMotor && ((TileEntityMotor) te).aceitaItem(mao)) {
                if (!world.field_72995_K) {
                    int inseridos = ((TileEntityMotor) te).inserirItem(mao, false);
                    if (inseridos > 0) {
                        mao.func_190918_g(inseridos); // shrink
                    }
                }
                return true;
            }
            // item que nao e combustivel: cai no giro do BlockMotor
        }
        return super.func_180639_a(world, pos, state, player, hand, facing, hitX, hitY, hitZ);
    }
}
