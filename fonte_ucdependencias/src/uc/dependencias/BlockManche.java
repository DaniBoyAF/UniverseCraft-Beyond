package uc.dependencias;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * Manche da Nave (nosso, sem DaVinci): monte a nave bloco a bloco,
 * bote o manche e clique nele - a estrutura conectada vira a
 * entidade pilotavel EntityNave. Shift+clique na nave desmonta.
 */
public class BlockManche extends Block {

    public BlockManche() {
        super(Material.field_151573_f); // Material.IRON
        setRegistryName("ucdependencias:manche_nave");
        func_149663_c("ucdependencias.manche_nave");
        func_149647_a(DependenciasMod.TAB);
        func_149711_c(5.0F);
        func_149752_b(30.0F);
    }

    @Override public boolean func_149662_c(IBlockState state) { return false; } // isOpaqueCube
    @Override public boolean func_149686_d(IBlockState state) { return false; } // isFullCube

    @Override
    public boolean func_180639_a(World world, BlockPos pos, IBlockState state, EntityPlayer jogador,
            EnumHand mao, EnumFacing face, float hitX, float hitY, float hitZ) { // onBlockActivated
        if (world.field_72995_K) return true;
        if (mao != EnumHand.MAIN_HAND) return true; // nao repete com a mao secundaria
        // So mao vazia monta a nave: segurando bloco/item o clique
        // continua servindo pra colocar/construir encostado no manche,
        // e agachado tambem (colocar contra o manche).
        if (jogador.func_70093_af()) return false;
        if (!jogador.func_184586_b(mao).func_190926_b()) return false;
        List<EntityNave.BlocoNave> lista = NaveUtil.capturar(world, pos);
        if (lista == null) {
            EntityNave.mensagem(jogador, "Estrutura grande demais pra virar nave (max " + NaveUtil.MAX_BLOCOS + " blocos conectados).");
            return true;
        }
        if (lista.size() < 2) {
            EntityNave.mensagem(jogador, "Monte a nave bloco a bloco encostada no manche primeiro (motores, blindagem, canos...).");
            return true;
        }
        EntityNave nave = new EntityNave(world);
        nave.definirBlocos(lista);
        nave.definirYawBase(jogador.field_70177_z);
        nave.func_70080_a(pos.func_177958_n() + 0.5D, pos.func_177956_o() + 0.5D,
                pos.func_177952_p() + 0.5D, jogador.field_70177_z, 0.0F);
        NaveUtil.apagar(world, pos, lista);
        world.func_72838_d(nave); // spawnEntity
        jogador.func_184205_a(nave, true); // startRiding
        EntityNave.mensagem(jogador, "Nave montada (" + lista.size() + " blocos)! W/S frente/tras, A/D lados, espaco sobe. Shift sai; shift+clique na nave desmonta de volta em bloco.");
        int minDy = 0, camadaBaixo = 0;
        for (EntityNave.BlocoNave b : lista) minDy = Math.min(minDy, b.dy);
        for (EntityNave.BlocoNave b : lista) if (b.dy == minDy) camadaBaixo++;
        if (camadaBaixo >= 25) {
            EntityNave.mensagem(jogador, "Aviso: " + camadaBaixo + " blocos na camada de baixo entraram junto - se a base/plataforma nao era pra ir, desmonta, separa a nave da base e monta de novo.");
        }
        int motores = 0;
        for (EntityNave.BlocoNave b : lista) {
            if (b.id.startsWith("ucdependencias:")
                    && (b.id.endsWith("_engine") || b.id.endsWith(":rocket_booster"))) motores++;
        }
        System.out.println("[UC-DEPENDENCIAS] nave montada com " + lista.size() + " blocos (" + motores + " motores) pelo manche.");
        return true;
    }
}
