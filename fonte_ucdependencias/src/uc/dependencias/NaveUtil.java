package uc.dependencias;

import java.lang.reflect.Method;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import net.minecraft.block.state.IBlockState;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Captura/restaura a estrutura da nave (BFS a partir do manche). */
public class NaveUtil {

    public static final int MAX_BLOCOS = 512;

    /** Monta a lista de blocos conectados ao manche; null se passar do limite. */
    public static List<EntityNave.BlocoNave> capturar(World world, BlockPos manche) {
        List<EntityNave.BlocoNave> lista = new ArrayList<EntityNave.BlocoNave>();
        Set<String> vistos = new HashSet<String>();
        ArrayDeque<int[]> fila = new ArrayDeque<int[]>();
        int[] inicio = {manche.func_177958_n(), manche.func_177956_o(), manche.func_177952_p()};
        fila.add(inicio);
        vistos.add(chave(inicio));
        int[][] dirs = {{1,0,0},{-1,0,0},{0,1,0},{0,-1,0},{0,0,1},{0,0,-1}};
        while (!fila.isEmpty()) {
            int[] p = fila.poll();
            BlockPos pos = new BlockPos(p[0], p[1], p[2]);
            String id = idBloco(world, pos);
            if (id == null) continue;
            EntityNave.BlocoNave b = new EntityNave.BlocoNave();
            b.id = id;
            b.meta = metaBloco(world, pos);
            b.dx = p[0] - inicio[0]; b.dy = p[1] - inicio[1]; b.dz = p[2] - inicio[2];
            TileEntity te = world.func_175625_s(pos);
            if (te != null) {
                try { b.te = te.func_189515_b(new NBTTagCompound()); } catch (Throwable t) { b.te = null; }
            }
            lista.add(b);
            if (lista.size() > MAX_BLOCOS) return null;
            for (int[] d : dirs) {
                int[] q = {p[0] + d[0], p[1] + d[1], p[2] + d[2]};
                if (vistos.add(chave(q)) && idBloco(world, new BlockPos(q[0], q[1], q[2])) != null) {
                    fila.add(q);
                }
            }
        }
        return lista;
    }

    public static void apagar(World world, BlockPos manche, List<EntityNave.BlocoNave> lista) {
        Object ar = estadoAr();
        for (EntityNave.BlocoNave b : lista) {
            BlockPos pos = new BlockPos(manche.func_177958_n() + b.dx,
                    manche.func_177956_o() + b.dy, manche.func_177952_p() + b.dz);
            // v2.2.5: remove a TE ANTES de apagar o bloco. Sem isso, bau/
            // maquina derrubava o conteudo no chao E o conteudo ia junto
            // na nave (duplicacao) ao virar ar.
            removerTileEntity(world, pos);
            setEstado(world, pos, ar);
        }
    }

    /** World.removeTileEntity = func_175713_t (reflexao, fora do stub). */
    public static void removerTileEntity(World world, BlockPos pos) {
        try {
            world.getClass().getMethod("func_175713_t", BlockPos.class).invoke(world, pos);
        } catch (Throwable t) { /* sem TE ou metodo ausente: segue */ }
    }

    /** Recoloca um bloco; false se nao conseguiu (nada de sucesso silencioso). */
    public static boolean colocar(World world, BlockPos pos, EntityNave.BlocoNave b) {
        Object bloco = blocoPorId(b.id);
        if (bloco == null) {
            System.out.println("[UC-DEPENDENCIAS] ERRO ao recolocar " + b.id + ": bloco nao existe no registro.");
            return false;
        }
        try {
            Object state = bloco.getClass().getMethod("func_176203_a", int.class)
                    .invoke(bloco, Integer.valueOf(b.meta)); // getStateFromMeta
            setEstado(world, pos, state);
            if (b.te != null) {
                TileEntity te = world.func_175625_s(pos);
                if (te != null) {
                    NBTTagCompound nbt = b.te;
                    // posicao dentro do NBT tem que ser a nova
                    nbt.func_74768_a("x", pos.func_177958_n());
                    nbt.func_74768_a("y", pos.func_177956_o());
                    nbt.func_74768_a("z", pos.func_177952_p());
                    te.func_145839_a(nbt);
                    te.func_70296_d();
                }
            }
            return true;
        } catch (Throwable t) {
            System.out.println("[UC-DEPENDENCIAS] ERRO ao recolocar " + b.id + ": " + t);
            return false;
        }
    }

    public static boolean ehAr(World world, BlockPos pos) {
        try {
            Method m = world.getClass().getMethod("func_175623_d", BlockPos.class); // isAirBlock
            return Boolean.TRUE.equals(m.invoke(world, pos));
        } catch (Throwable t) {
            return false;
        }
    }

    /** ID do bloco se ele entra na nave; null pra ar/bedrock/fluido. */
    public static String idBloco(World world, BlockPos pos) {
        try {
            if (ehAr(world, pos)) return null;
            Object state = estado(world, pos);
            Object bloco = state.getClass().getMethod("func_177230_c").invoke(state); // getBlock
            Object nome = bloco.getClass().getMethod("getRegistryName").invoke(bloco);
            if (nome == null) return null;
            String id = String.valueOf(nome);
            if (id.equals("minecraft:bedrock") || id.equals("minecraft:water")
                    || id.equals("minecraft:flowing_water") || id.equals("minecraft:lava")
                    || id.equals("minecraft:flowing_lava")) {
                return null;
            }
            // Terreno natural nao entra nem serve de ponte: manche
            // encostado no chao capturava o mapa inteiro (teste da
            // 2.2.0: "estrutura grande demais" com a nave pequena).
            // Bloco de construcao (pedra talhada, tijolo, blindagem,
            // maquina, motor, cano) entra normal.
            if (id.equals("minecraft:grass") || id.equals("minecraft:dirt")
                    || id.equals("minecraft:stone") || id.equals("minecraft:sand")
                    || id.equals("minecraft:gravel") || id.equals("minecraft:clay")
                    || id.equals("minecraft:mycelium") || id.equals("minecraft:snow")
                    || id.equals("minecraft:snow_layer") || id.equals("minecraft:ice")
                    || id.equals("minecraft:packed_ice") || id.equals("minecraft:netherrack")
                    || id.equals("minecraft:soul_sand") || id.equals("minecraft:end_stone")
                    || id.equals("minecraft:leaves") || id.equals("minecraft:leaves2")
                    || id.equals("minecraft:tallgrass") || id.equals("minecraft:double_plant")
                    // v2.2.5 (auditoria): tambem fora, sao o chao mais
                    // comum de base improvisada e serviam de ponte pro
                    // terreno (pedregulho/arenito/obsidiana naturais).
                    || id.equals("minecraft:cobblestone")
                    || id.equals("minecraft:mossy_cobblestone")
                    || id.equals("minecraft:sandstone")
                    || id.equals("minecraft:red_sandstone")
                    || id.equals("minecraft:obsidian")) {
                return null;
            }
            // v2.3.0: bloco dos aneis de Saturno e terreno do anel:
            // pousar/desmontar sobre ele, captura nao come o anel.
            if (id.equals("ucdependencias:anel_gelo_saturno")
                    || id.equals("ucdependencias:anel_rocha_saturno")) {
                return null;
            }
            // v2.2.5: terreno dos planetas (Galacticraft/GalaxySpace/
            // Exoplanets) idem - manche na Lua/Marte capturava o chao.
            if (ehTerrenoEspacial(id)) {
                return null;
            }
            return id;
        } catch (Throwable t) {
            return null;
        }
    }

    /**
     * Terreno natural dos mods espaciais, pelo id de registro.
     * So vale nos namespaces galacticraft*, galaxyspace, exoplanets
     * e roxs_42bb (um bloco "mars" de outro mod nao e excluido).
     * Construcao legitima desses mods NUNCA e excluida, mesmo com
     * nome de corpo/material no id: machine/wire/pipe/decorative/
     * sealable no caminho entra na nave normal (v2.2.6).
     * Regras: (a) palavra de terreno: terrain/surface/regolith/turf/
     * topsoil; (b) sufixo natural *_sand/*_stone/*_cobblestone/
     * *_sandstone e *_surface* nesses namespaces; (c) nome do corpo
     * celeste sozinho ou com sufixo de bloco natural (mars, venus,
     * moon_block, io_block, europa_block, titan_block...);
     * (d) material natural solto no nome (dirt/grass/soil/ground).
     */
    static boolean ehTerrenoEspacial(String id) {
        int sep = id.indexOf(':');
        if (sep < 0) return false;
        String ns = id.substring(0, sep).toLowerCase();
        if (!ns.startsWith("galacticraft") && !ns.equals("galaxyspace")
                && !ns.equals("exoplanets") && !ns.equals("roxs_42bb")) {
            return false;
        }
        String caminho = id.substring(sep + 1).toLowerCase();
        // Construcao legitima primeiro: nao excluir mesmo que o nome
        // carregue corpo/material (ex. decorative_moon_block,
        // sealable_stone, machine_*, aluminum_wire, fluid_pipe).
        if (caminho.contains("machine") || caminho.contains("wire")
                || caminho.contains("pipe") || caminho.contains("decorative")
                || caminho.contains("sealable")) {
            return false;
        }
        if (caminho.contains("terrain") || caminho.contains("surface")
                || caminho.contains("regolith") || caminho.contains("turf")
                || caminho.contains("topsoil")) {
            return true;
        }
        // v2.2.6: sufixos naturais sem nome de corpo no id
        // (ex. galaxyspace:kepler_sand, exoplanets:*_cobblestone,
        // roxs_42bb:*_stone) - antes so casavam com corpo/block.
        if (caminho.endsWith("_sand") || caminho.endsWith("_stone")
                || caminho.endsWith("_cobblestone")
                || caminho.endsWith("_sandstone")
                || caminho.equals("sand") || caminho.equals("stone")
                || caminho.equals("cobblestone")
                || caminho.equals("sandstone")
                || caminho.contains("_surface")) {
            return true;
        }
        String[] tokens = caminho.split("[^a-z0-9]+");
        boolean corpo = false;
        boolean natural = false;
        boolean blocoGenerico = false;
        for (int i = 0; i < tokens.length; i++) {
            String t = tokens[i];
            if (t.equals("moon") || t.equals("mars") || t.equals("venus")
                    || t.equals("mercury") || t.equals("asteroid")
                    || t.equals("asteroids")
                    // v2.2.6: luas/corpos do GalaxySpace/Exoplanets
                    // (io_block, europa_block, titan_block...)
                    || t.equals("io") || t.equals("europa")
                    || t.equals("ganymede") || t.equals("callisto")
                    || t.equals("titan") || t.equals("enceladus")
                    || t.equals("pluto") || t.equals("ceres")
                    || t.equals("phobos") || t.equals("deimos")
                    || t.equals("triton") || t.equals("charon")
                    || t.equals("makemake") || t.equals("haumea")
                    || t.equals("eris") || t.equals("sedna")
                    || t.equals("oberon") || t.equals("titania")
                    || t.equals("umbriel") || t.equals("ariel")
                    || t.equals("miranda") || t.equals("rhea")
                    || t.equals("iapetus") || t.equals("dione")
                    || t.equals("tethys") || t.equals("mimas")
                    || t.equals("hyperion") || t.equals("phoebe")
                    || t.equals("proteus") || t.equals("nereid")
                    || t.equals("jupiter") || t.equals("saturn")
                    || t.equals("uranus") || t.equals("neptune")
                    || t.equals("kepler") || t.equals("proxima")
                    || t.equals("roxs") || t.equals("42bb")) {
                corpo = true;
            } else if (t.equals("dirt") || t.equals("grass") || t.equals("soil")
                    || t.equals("ground") || t.equals("sand") || t.equals("gravel")
                    || t.equals("stone") || t.equals("rock") || t.equals("ice")
                    || t.equals("snow") || t.equals("clay")
                    || t.equals("cobblestone") || t.equals("sandstone")
                    || t.equals("surface")) {
                natural = true;
            } else if (t.equals("block") || t.equals("blocks")) {
                blocoGenerico = true;
            }
        }
        if (corpo && (natural || blocoGenerico || tokens.length == 1)) {
            return true;
        }
        if (natural && blocoGenerico) {
            return true; // ex. *_stone_blocks / *_sand_block de planeta
        }
        // material natural sem nome de planeta (ex. exoplanets:*_dirt)
        return caminho.contains("dirt") || caminho.contains("grass")
                || caminho.contains("soil");
    }

    private static int metaBloco(World world, BlockPos pos) {
        try {
            Object state = estado(world, pos);
            Object bloco = state.getClass().getMethod("func_177230_c").invoke(state);
            for (Method m : bloco.getClass().getMethods()) {
                if (m.getName().equals("func_176201_c") && m.getParameterTypes().length == 1) {
                    Object r = m.invoke(bloco, state); // getMetaFromState
                    return r instanceof Number ? ((Number) r).intValue() : 0;
                }
            }
        } catch (Throwable t) { /* meta 0 */ }
        return 0;
    }

    public static Object estado(World world, BlockPos pos) throws Exception {
        return world.getClass().getMethod("func_180495_p", BlockPos.class).invoke(world, pos);
    }

    public static Object blocoPorId(String id) {
        try {
            String[] partes = id.split(":", 2);
            Class<?> rl = Class.forName("net.minecraft.util.ResourceLocation");
            Object chave = rl.getConstructor(String.class, String.class).newInstance(partes[0], partes[1]);
            Class<?> registries = Class.forName("net.minecraftforge.fml.common.registry.ForgeRegistries");
            Object blocks = registries.getField("BLOCKS").get(null);
            return blocks.getClass().getMethod("getValue", rl).invoke(blocks, chave);
        } catch (Throwable t) {
            return null;
        }
    }

    private static Object estadoAr() {
        try {
            Class<?> blocks = Class.forName("net.minecraft.init.Blocks");
            Object ar = blocks.getField("field_150350_a").get(null); // AIR
            return ar.getClass().getMethod("func_176223_P").invoke(ar); // getDefaultState
        } catch (Throwable t) {
            return null;
        }
    }

    private static void setEstado(World world, BlockPos pos, Object state) {
        if (state == null) return;
        try {
            world.func_175656_a(pos, (IBlockState) state, 3);
        } catch (Throwable t) {
            System.out.println("[UC-DEPENDENCIAS] erro setBlockState: " + t);
        }
    }

    private static String chave(int[] p) { return p[0] + "," + p[1] + "," + p[2]; }
}
