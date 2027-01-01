package uc.dependencias;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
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
        // getStateForPlacement: bocal SEMPRE pra fora da face clicada:
        // chao -> pra cima, teto -> pra baixo, parede -> pra fora.
        // (Antes, colocar agachado apontava pra onde o jogador olhava,
        // ou seja, pra dentro da parede - parecia que nao colocava.)
        return func_176223_P().func_177226_a(FACING, facing);
    }


    private static final EnumFacing[] ORDEM = {
        EnumFacing.UP, EnumFacing.NORTH, EnumFacing.EAST,
        EnumFacing.SOUTH, EnumFacing.WEST, EnumFacing.DOWN
    };

    @Override
    public boolean func_180639_a(World world, BlockPos pos, IBlockState state,
            EntityPlayer player, EnumHand hand, EnumFacing facing,
            float hitX, float hitY, float hitZ) {
        // Clique direito numa face: o bocal passa a apontar pra FORA
        // daquela face (direita/esquerda/cima/baixo/frente/tras, modelo
        // gira junto pelo blockstate). Clicando de novo na mesma face,
        // gira pelas 6 direcoes (shift = ao contrario). Agachado gira
        // mesmo segurando bloco; sem agachar e segurando bloco, coloca
        // encostado normalmente.
        ItemStack mao = player.func_184586_b(hand);
        boolean agachado = player.func_70093_af();
        // v2.2.5: galao/balde/celula de fluido abastece o tanque e
        // NAO gira o motor (antes girava e nunca abastecia no clique).
        // Agachado continua girando, como escape pra orientar segurando
        // o galao.
        if (!agachado && tentarAbastecer(world, pos, player, hand, mao)) {
            return true;
        }
        if (!agachado && !mao.func_190926_b() && mao.func_77973_b() instanceof ItemBlock) {
            return false;
        }
        if (!world.field_72995_K) {
            EnumFacing atual = state.func_177229_b(FACING);
            EnumFacing novo;
            if (!agachado && facing != null && atual != facing) {
                novo = facing;
            } else {
                int i = 0;
                for (int k = 0; k < ORDEM.length; k++) {
                    if (ORDEM[k] == atual) i = k;
                }
                int passo = agachado ? ORDEM.length - 1 : 1;
                novo = ORDEM[(i + passo) % ORDEM.length];
            }
            world.func_175656_a(pos, state.func_177226_a(FACING, novo), 3);
        }
        return true;
    }

    /**
     * Clique com recipiente de fluido (galao, balde, celula): tenta
     * transferir pro tanque do motor via FluidUtil do Forge
     * (interactWithFluidHandler), que converte o item em mB no tanque
     * e devolve o recipiente vazio pro jogador - e o caminho certo
     * pras celulas de deuterio/tritio/gas do T6/ionico, que nao entram
     * mais como item solido (v2.2.5). Devolve true se o item E um
     * recipiente de fluido (mesmo se a transferencia nao couber ou o
     * fluido for errado pro tier: ai nao gira, o clique foi de
     * abastecer). Reflexao porque FluidUtil nao esta nos stubs; os
     * metodos sao os reais do Forge 1.12.2.
     */
    protected static boolean tentarAbastecer(World world, BlockPos pos,
            EntityPlayer player, EnumHand hand, ItemStack mao) {
        if (mao == null || mao.func_190926_b()) {
            return false;
        }
        try {
            Object te = world.func_175625_s(pos); // getTileEntity
            if (!(te instanceof TileEntityMotor)) {
                return false;
            }
            Class<?> fluidUtil = Class.forName("net.minecraftforge.fluids.FluidUtil");
            // E recipiente de fluido? (cheio ou vazio)
            Object contido = fluidUtil.getMethod("getFluidContained", ItemStack.class)
                    .invoke(null, mao);
            Object handlerItem = contido != null ? contido
                    : fluidUtil.getMethod("getFluidHandler", ItemStack.class).invoke(null, mao);
            if (handlerItem == null) {
                // Recipiente sem capability Forge (ex. galao proprio de
                // outro mod): nao gira mesmo assim, o clique era de
                // abastecer - MENOS se o item entra como combustivel
                // solido do tier (celula de antimateria do T7), que
                // segue pro inserirItem.
                String id = TileEntityMotor.idDoItem(mao).toLowerCase();
                boolean recipiente = id.contains("bucket") || id.contains("canister")
                        || id.contains("galao") || id.contains("jerrycan")
                        || id.contains("cell") || id.contains("bottle")
                        || id.contains("capsule");
                return recipiente && !((TileEntityMotor) te).aceitaItem(mao);
            }
            if (!world.field_72995_K) {
                Class<?> iFluidHandler = Class.forName(
                        "net.minecraftforge.fluids.capability.IFluidHandler");
                fluidUtil.getMethod("interactWithFluidHandler",
                        EntityPlayer.class, EnumHand.class, iFluidHandler)
                        .invoke(null, player, hand, te);
            }
            return true;
        } catch (Throwable t) {
            return false;
        }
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
        // Nucleo central 0.5x0.5x0.5: a caixa quase cheia do modelo
        // fazia o World.mayPlace recusar colocar o motor na parede/teto
        // encostado no jogador. A caixa de selecao continua a do modelo.
        return new AxisAlignedBB(0.25D, 0.25D, 0.25D, 0.75D, 0.75D, 0.75D);
    }
}
