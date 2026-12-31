package uc.dependencias;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

/**
 * Motor/booster do Galacticraft colocavel em qualquer superficie.
 *
 * FACING = direcao para onde o bocal/exaustao aponta. Na colocacao e a
 * normal da face clicada: no chao aponta pra cima, no teto pra baixo,
 * na parede pra fora. Sem exigencia de bloco solido atras (canPlace*
 * sempre true), entao aceita chao, parede, teto e face de qualquer bloco.
 *
 * Nomes de metodo em SRG (func_*) porque e assim que o Forge 1.12.2
 * carrega as classes vanilla em producao; conferidos no methods.csv
 * do MCP stable-39 e no bytecode do jar do Galacticraft 4.0.7
 * (BlockBrightLamp/BlockWalkway).
 */
public class BlockMotor extends Block {

    public static final PropertyDirection FACING = PropertyDirection.func_177714_a("facing");

    private final double meiaLargura; // metade da largura do motor (0..0.5)

    public BlockMotor(String nome, double meiaLargura) {
        super(Material.field_151573_f); // Material.IRON
        this.meiaLargura = meiaLargura;
        setRegistryName("ucdependencias:" + nome);
        func_149663_c("ucdependencias." + nome);          // setUnlocalizedName
        func_149647_a(DependenciasMod.TAB); // aba propria UniverseCraft
        func_149711_c(3.0F);                              // setHardness
        func_149752_b(10.0F);                             // setResistance
        func_180632_j(field_176227_L.func_177621_b()      // setDefaultState(blockState.getBaseState()
                .func_177226_a(FACING, EnumFacing.UP));   //   .withProperty(FACING, UP))
    }

    @Override
    protected BlockStateContainer func_180661_e() {       // createBlockState
        return new BlockStateContainer(this, new IProperty[] { FACING });
    }

    @Override
    public IBlockState func_176203_a(int meta) {          // getStateFromMeta
        return func_176223_P().func_177226_a(FACING, EnumFacing.func_82600_a(meta));
    }

    @Override
    public int func_176201_c(IBlockState state) {         // getMetaFromState
        return state.func_177229_b(FACING).func_176745_a();
    }

    @Override
    public IBlockState func_180642_a(World world, BlockPos pos, EnumFacing facing,
            float hitX, float hitY, float hitZ, int meta, EntityLivingBase placer, EnumHand hand) {
        // bocal pra fora da superficie clicada
        return func_176223_P().func_177226_a(FACING, facing);
    }

    @Override
    public boolean func_176196_c(World world, BlockPos pos) {              // canPlaceBlockAt
        return true;
    }

    @Override
    public boolean func_176198_a(World world, BlockPos pos, EnumFacing side) { // canPlaceBlockOnSide
        return true;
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
    public AxisAlignedBB func_185496_a(IBlockState state, IBlockAccess world, BlockPos pos) { // getBoundingBox
        double a = 0.5D - meiaLargura;
        double b = 0.5D + meiaLargura;
        EnumFacing f = state.func_177229_b(FACING);
        switch (f) {
            case UP:
            case DOWN:
                return new AxisAlignedBB(a, 0.0D, a, b, 1.0D, b);
            case NORTH:
            case SOUTH:
                return new AxisAlignedBB(a, a, 0.0D, b, b, 1.0D);
            default: // EAST / WEST
                return new AxisAlignedBB(0.0D, a, a, 1.0D, b, b);
        }
    }

    @Override
    public AxisAlignedBB func_180646_a(IBlockState state, IBlockAccess world, BlockPos pos) { // getCollisionBoundingBox
        return func_185496_a(state, world, pos);
    }
}
