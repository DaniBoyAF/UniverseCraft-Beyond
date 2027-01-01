package uc.dependencias;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.event.world.ChunkEvent;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/**
 * Gerenciador termonuclear persistente para Sundial (10 Gt) e Leviata (30 Gt).
 * Base Tsar Bomba HBM: raio = RAIO_TSAR_BASE * cbrt(potencia / POTENCIA_TSAR_MT)
 *   Sundial (10.000 MT): 500 * cbrt(200) = 2924 blocos
 *   Leviata (30.000 MT): 500 * cbrt(600) = 4217 blocos
 *
 * Para nao travar Java 8 / 6 GB RAM:
 * - Escava imediatamente apenas os chunks ja carregados ao redor.
 * - Salva a cratera em disco (pasta do mundo) e limpa os demais
 *   chunks sob demanda via ChunkEvent.Load + fila no ServerTickEvent.
 * - Radiacao aplicada via SpaceRadiation -> ContaminationUtil do HBM.
 */
@Mod.EventBusSubscriber(modid = "ucdependencias")
public class BombaGigatonManager {

    // Ajuste aqui se o raio real da Tsar no seu hbm.cfg (03_nukes) for diferente.
    public static final int RAIO_TSAR_BASE = 500;
    public static final double POTENCIA_TSAR_MT = 50.0D;       // 50 MT testada (use 100.0D para projeto)
    public static final double POTENCIA_SUNDIAL_MT = 10000.0D; // 10 gigatons (Sundial)
    public static final double POTENCIA_LEVIATA_MT = 30000.0D; // 30 gigatons (Leviata)
    public static final double POTENCIA_BEHEMOTH_MT = 400000000.0D; // 400 Teratons

    public static final int RAIO_SUNDIAL =
            (int) Math.round(RAIO_TSAR_BASE * Math.cbrt(POTENCIA_SUNDIAL_MT / POTENCIA_TSAR_MT)); // 2924
    public static final int RAIO_LEVIATA =
            (int) Math.round(RAIO_TSAR_BASE * Math.cbrt(POTENCIA_LEVIATA_MT / POTENCIA_TSAR_MT)); // 4217
    public static final int RAIO_BEHEMOTH =
        (int) Math.round(RAIO_TSAR_BASE * Math.cbrt(POTENCIA_BEHEMOTH_MT / POTENCIA_TSAR_MT)); // 100000

    private static final int REMOVIDOS_POR_TICK = 4500;
    private static final int CHECAGENS_POR_TICK = 40000;

    private static final Map<String, EstadoMundo> ESTADOS = new HashMap<String, EstadoMundo>();
    private static final Deque<TarefaChunk> FILA = new ArrayDeque<TarefaChunk>();

    private static Method metodoSetBlock;
    private static int argsSetBlock = 0;
    private static boolean buscouSetBlock = false;

    private static class Cratera {
        final int id;
        final int dim;
        final int ox, oy, oz;
        final int raio;
        final long r2;

        Cratera(int id, int dim, int ox, int oy, int oz, int raio) {
            this.id = id;
            this.dim = dim;
            this.ox = ox;
            this.oy = oy;
            this.oz = oz;
            this.raio = raio;
            this.r2 = (long) raio * (long) raio;
        }

        boolean tocaChunk(int cx, int cz) {
            int minX = cx << 4, maxX = minX + 15;
            int minZ = cz << 4, maxZ = minZ + 15;
            int nearX = Math.max(minX, Math.min(ox, maxX));
            int nearZ = Math.max(minZ, Math.min(oz, maxZ));
            long dx = (long) nearX - (long) ox;
            long dz = (long) nearZ - (long) oz;
            return dx * dx + dz * dz <= r2;
        }
    }

    private static class EstadoMundo {
        final File pasta; // null = apenas memoria
        final List<Cratera> crateras = new ArrayList<Cratera>();
        final Set<String> processados = new HashSet<String>();
        final Set<String> naFila = new HashSet<String>();
        int proximoId = 1;

        EstadoMundo(File pasta) {
            this.pasta = pasta;
            carregar();
        }

        private void carregar() {
            if (pasta == null) {
                return;
            }
            File fCrateras = new File(pasta, "uc_gigaton_crateras.txt");
            if (fCrateras.isFile()) {
                try (BufferedReader br = new BufferedReader(new FileReader(fCrateras))) {
                    String linha;
                    while ((linha = br.readLine()) != null) {
                        String[] p = linha.trim().split(",");
                        if (p.length != 6) {
                            continue;
                        }
                        int id = Integer.parseInt(p[0]);
                        int dim = Integer.parseInt(p[1]);
                        int ox = Integer.parseInt(p[2]);
                        int oy = Integer.parseInt(p[3]);
                        int oz = Integer.parseInt(p[4]);
                        int raio = Integer.parseInt(p[5]);
                        crateras.add(new Cratera(id, dim, ox, oy, oz, raio));
                        if (id >= proximoId) {
                            proximoId = id + 1;
                        }
                    }
                } catch (Throwable t) {
                    System.out.println("[UC-DEPENDENCIAS] ERRO lendo uc_gigaton_crateras.txt: " + t);
                }
            }
            File fChunks = new File(pasta, "uc_gigaton_chunks.txt");
            if (fChunks.isFile()) {
                try (BufferedReader br = new BufferedReader(new FileReader(fChunks))) {
                    String linha;
                    while ((linha = br.readLine()) != null) {
                        String s = linha.trim();
                        if (s.length() > 0) {
                            processados.add(s);
                        }
                    }
                } catch (Throwable t) {
                    System.out.println("[UC-DEPENDENCIAS] ERRO lendo uc_gigaton_chunks.txt: " + t);
                }
            }
        }

        void registrarCratera(Cratera c) {
            crateras.add(c);
            if (pasta == null) {
                return;
            }
            File f = new File(pasta, "uc_gigaton_crateras.txt");
            try (BufferedWriter bw = new BufferedWriter(new FileWriter(f, true))) {
                bw.write(c.id + "," + c.dim + "," + c.ox + "," + c.oy + "," + c.oz + "," + c.raio);
                bw.newLine();
            } catch (Throwable t) {
                System.out.println("[UC-DEPENDENCIAS] ERRO salvando uc_gigaton_crateras.txt: " + t);
            }
        }

        void marcarChunkConcluido(String chave) {
            processados.add(chave);
            if (pasta == null) {
                return;
            }
            File f = new File(pasta, "uc_gigaton_chunks.txt");
            try (BufferedWriter bw = new BufferedWriter(new FileWriter(f, true))) {
                bw.write(chave);
                bw.newLine();
            } catch (Throwable t) {
                System.out.println("[UC-DEPENDENCIAS] ERRO salvando uc_gigaton_chunks.txt: " + t);
            }
        }
    }

    private static class TarefaChunk {
        final EstadoMundo estado;
        final World world;
        final Cratera cratera;
        final int cx, cz;
        final String chave;
        final IBlockState ar;
        int lx = 0, lz = 0, curY = 0;
        boolean colunaAtiva = false;
        int esperaTicks = 2;

        TarefaChunk(EstadoMundo estado, World world, Cratera cratera, int cx, int cz, IBlockState ar) {
            this.estado = estado;
            this.world = world;
            this.cratera = cratera;
            this.cx = cx;
            this.cz = cz;
            this.chave = cratera.id + "," + cx + "," + cz;
            this.ar = ar;
        }
    }

    public static void iniciar(World w, BlockPos origem, int raio, String nomeBomba,
            double radBase, double forcaEmpuxo, float forcaExplosao) {
        if (w == null || w.field_72995_K) {
            return;
        }
        IBlockState ar = estadoAr();
        if (ar != null) {
            colocarBloco(w, origem, ar, 3);
        }

        int ox = origem.func_177958_n();
        int oy = origem.func_177956_o();
        int oz = origem.func_177952_p();
        double cx = ox + 0.5D;
        double cy = oy + 0.5D;
        double cz = oz + 0.5D;

        try {
            Method newExp = w.getClass().getMethod("func_72885_a",
                    Entity.class, double.class, double.class, double.class,
                    float.class, boolean.class, boolean.class);
            newExp.invoke(w, null, Double.valueOf(cx), Double.valueOf(cy), Double.valueOf(cz),
                    Float.valueOf(forcaExplosao), Boolean.TRUE, Boolean.TRUE);
        } catch (Throwable t) {
            System.out.println("[UC-DEPENDENCIAS] ERRO explosao inicial " + nomeBomba + ": " + t);
        }

        double raioRad = raio * 2.0D;
        empurrarEntidades(w, cx, cy, cz, raio, forcaEmpuxo);
        aplicarRadiacao(w, cx, cy, cz, raioRad, radBase, nomeBomba);
        colunaParticulas(w, cx, cy, cz);

        EstadoMundo estado = estadoDoMundo(w);
        int dim = dimensaoId(w);
        Cratera cratera = new Cratera(estado.proximoId++, dim, ox, oy, oz, raio);
        estado.registrarCratera(cratera);

        int ocx = ox >> 4;
        int ocz = oz >> 4;
        int alcanceChunks = Math.min(12, (raio >> 4) + 1);
        for (int dx = -alcanceChunks; dx <= alcanceChunks; dx++) {
            for (int dz = -alcanceChunks; dz <= alcanceChunks; dz++) {
                int cX = ocx + dx;
                int cZ = ocz + dz;
                if (!cratera.tocaChunk(cX, cZ)) {
                    continue;
                }
                if (blocoCarregado(w, (cX << 4) + 8, Math.max(1, Math.min(255, oy)), (cZ << 4) + 8)) {
                    enfileirar(estado, w, cratera, cX, cZ, ar);
                }
            }
        }

        avisoGlobal(w, "DETONACAO " + nomeBomba.toUpperCase() + " iniciada em "
                + ox + ", " + oy + ", " + oz
                + " (base Tsar " + RAIO_TSAR_BASE + " -> raio " + raio + " blocos, cratera persistente sob demanda)!");
        System.out.println("[UC-DEPENDENCIAS] " + nomeBomba + " detonada em "
                + ox + "," + oy + "," + oz + " dim=" + dim + " raio=" + raio);
    }

    @SubscribeEvent
    public static void onChunkLoad(ChunkEvent.Load event) {
        try {
            World w = event.getWorld();
            if (w == null || w.field_72995_K) {
                return;
            }
            EstadoMundo estado = estadoDoMundo(w);
            if (estado.crateras.isEmpty()) {
                return;
            }
            int[] pos = posChunk(event.getChunk());
            if (pos == null) {
                return;
            }
            int dim = dimensaoId(w);
            IBlockState ar = estadoAr();
            for (int i = 0; i < estado.crateras.size(); i++) {
                Cratera c = estado.crateras.get(i);
                if (c.dim == dim && c.tocaChunk(pos[0], pos[1])) {
                    enfileirar(estado, w, c, pos[0], pos[1], ar);
                }
            }
        } catch (Throwable t) {}
    }

    @SubscribeEvent
    public static void onWorldUnload(WorldEvent.Unload event) {
        try {
            World w = event.getWorld();
            if (w == null || w.field_72995_K) {
                return;
            }
            Iterator<TarefaChunk> it = FILA.iterator();
            while (it.hasNext()) {
                TarefaChunk t = it.next();
                if (t.world == w) {
                    t.estado.naFila.remove(t.chave);
                    it.remove();
                }
            }
            if (dimensaoId(w) == 0) {
                File pasta = diretorioMundo(w);
                if (pasta != null) {
                    String chave = pasta.getAbsolutePath();
                    EstadoMundo alvo = ESTADOS.get(chave);
                    boolean emUso = false;
                    for (TarefaChunk t : FILA) {
                        if (t.estado == alvo) {
                            emUso = true;
                            break;
                        }
                    }
                    if (!emUso) {
                        ESTADOS.remove(chave);
                    }
                }
            }
        } catch (Throwable t) {}
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || FILA.isEmpty()) {
            return;
        }
        int removidos = 0;
        int checados = 0;
        Iterator<TarefaChunk> it = FILA.iterator();
        while (it.hasNext() && removidos < REMOVIDOS_POR_TICK && checados < CHECAGENS_POR_TICK) {
            TarefaChunk t = it.next();
            if (t.esperaTicks > 0) {
                t.esperaTicks--;
                continue;
            }
            if (t.ar == null || t.world == null || t.world.field_72995_K) {
                t.estado.naFila.remove(t.chave);
                it.remove();
                continue;
            }
            if (!blocoCarregado(t.world, (t.cx << 4) + 8, Math.max(1, Math.min(255, t.cratera.oy)), (t.cz << 4) + 8)) {
                t.estado.naFila.remove(t.chave);
                it.remove();
                continue;
            }

            int baseX = t.cx << 4;
            int baseZ = t.cz << 4;
            while (t.lx < 16 && removidos < REMOVIDOS_POR_TICK && checados < CHECAGENS_POR_TICK) {
                if (t.lz >= 16) {
                    t.lz = 0;
                    t.lx++;
                    continue;
                }
                int wx = baseX + t.lx;
                int wz = baseZ + t.lz;
                long dx = (long) wx - (long) t.cratera.ox;
                long dz = (long) wz - (long) t.cratera.oz;
                long xz2 = dx * dx + dz * dz;
                if (xz2 > t.cratera.r2) {
                    t.lz++;
                    checados++;
                    continue;
                }
                int dyMax = (int) Math.floor(Math.sqrt((double) (t.cratera.r2 - xz2)));
                int yMin = Math.max(1, t.cratera.oy - dyMax);
                int yMax = Math.min(255, t.cratera.oy + dyMax);
                if (!t.colunaAtiva) {
                    t.curY = yMax;
                    t.colunaAtiva = true;
                }
                while (t.curY >= yMin && removidos < REMOVIDOS_POR_TICK && checados < CHECAGENS_POR_TICK) {
                    checados++;
                    BlockPos p = new BlockPos(wx, t.curY, wz);
                    if (!t.world.func_175623_d(p)) {
                        String id = nomeBloco(t.world, p);
                        if (id.length() > 0 && !id.equals("minecraft:bedrock")) {
                            colocarBloco(t.world, p, t.ar, 2);
                            removidos++;
                        }
                    }
                    t.curY--;
                }
                if (t.curY < yMin) {
                    t.lz++;
                    t.colunaAtiva = false;
                }
            }

            if (t.lx >= 16) {
                t.estado.naFila.remove(t.chave);
                t.estado.marcarChunkConcluido(t.chave);
                it.remove();
            }
        }
    }

    private static void colocarBloco(World w, BlockPos pos, IBlockState state, int flags) {
        if (w == null || pos == null || state == null) {
            return;
        }
        if (!buscouSetBlock) {
            buscouSetBlock = true;
            String[] nomes3 = { "func_180501_a", "setBlockState" };
            for (int i = 0; i < nomes3.length && metodoSetBlock == null; i++) {
                try {
                    metodoSetBlock = World.class.getMethod(nomes3[i], BlockPos.class, IBlockState.class, int.class);
                    argsSetBlock = 3;
                } catch (Throwable t) {}
            }
            if (metodoSetBlock == null) {
                String[] nomes2 = { "func_175656_a", "setBlockState" };
                for (int i = 0; i < nomes2.length && metodoSetBlock == null; i++) {
                    try {
                        metodoSetBlock = World.class.getMethod(nomes2[i], BlockPos.class, IBlockState.class);
                        argsSetBlock = 2;
                    } catch (Throwable t) {}
                }
            }
        }
        if (metodoSetBlock == null) {
            return;
        }
        try {
            if (argsSetBlock == 3) {
                metodoSetBlock.invoke(w, pos, state, Integer.valueOf(flags));
            } else {
                metodoSetBlock.invoke(w, pos, state);
            }
        } catch (Throwable t) {}
    }

    private static void enfileirar(EstadoMundo estado, World w, Cratera c, int cx, int cz, IBlockState ar) {
        if (ar == null) {
            return;
        }
        String chave = c.id + "," + cx + "," + cz;
        if (estado.processados.contains(chave) || !estado.naFila.add(chave)) {
            return;
        }
        FILA.add(new TarefaChunk(estado, w, c, cx, cz, ar));
    }

    private static EstadoMundo estadoDoMundo(World w) {
        File pasta = diretorioMundo(w);
        String chave = pasta == null ? "__memoria__" : pasta.getAbsolutePath();
        EstadoMundo e = ESTADOS.get(chave);
        if (e == null) {
            e = new EstadoMundo(pasta);
            ESTADOS.put(chave, e);
        }
        return e;
    }

    private static File diretorioMundo(World w) {
        try {
            Object handler = invocarPrimeiro(w, "func_72860_G", "getSaveHandler");
            if (handler == null) {
                return null;
            }
            Object dir = invocarPrimeiro(handler, "func_75765_b", "getWorldDirectory");
            return dir instanceof File ? (File) dir : null;
        } catch (Throwable t) {
            return null;
        }
    }

    private static Object invocarPrimeiro(Object obj, String srg, String mcp) {
        String[] nomes = { srg, mcp };
        for (int i = 0; i < nomes.length; i++) {
            Class<?> c = obj.getClass();
            while (c != null) {
                try {
                    Method m = c.getDeclaredMethod(nomes[i]);
                    m.setAccessible(true);
                    return m.invoke(obj);
                } catch (NoSuchMethodException e) {
                    c = c.getSuperclass();
                } catch (Throwable t) {
                    return null;
                }
            }
        }
        return null;
    }

    private static int[] posChunk(Object chunk) {
        String[] nomesX = { "field_76635_g", "x" };
        String[] nomesZ = { "field_76647_h", "z" };
        Integer cx = lerInt(chunk, nomesX);
        Integer cz = lerInt(chunk, nomesZ);
        if (cx == null || cz == null) {
            return null;
        }
        return new int[] { cx.intValue(), cz.intValue() };
    }

    private static Integer lerInt(Object obj, String[] nomes) {
        for (int i = 0; i < nomes.length; i++) {
            Class<?> c = obj.getClass();
            while (c != null) {
                try {
                    Field f = c.getDeclaredField(nomes[i]);
                    f.setAccessible(true);
                    return Integer.valueOf(f.getInt(obj));
                } catch (NoSuchFieldException e) {
                    c = c.getSuperclass();
                } catch (Throwable t) {
                    break;
                }
            }
        }
        return null;
    }

    private static Object lerCampo(Object obj, String nome) {
        Class<?> c = obj.getClass();
        while (c != null) {
            try {
                Field f = c.getDeclaredField(nome);
                f.setAccessible(true);
                return f.get(obj);
            } catch (NoSuchFieldException e) {
                c = c.getSuperclass();
            } catch (Throwable t) {
                return null;
            }
        }
        return null;
    }

    private static boolean blocoCarregado(World w, int x, int y, int z) {
        BlockPos pos = new BlockPos(x, y, z);
        String[] nomes = { "func_175667_e", "isBlockLoaded" };
        for (int i = 0; i < nomes.length; i++) {
            try {
                Method m = w.getClass().getMethod(nomes[i], BlockPos.class);
                return Boolean.TRUE.equals(m.invoke(w, pos));
            } catch (Throwable t) {}
        }
        return false;
    }

    private static int dimensaoId(World w) {
        try {
            Object provider = lerCampo(w, "field_73011_w"); // provider
            if (provider == null) {
                return 0;
            }
            Object tipo = provider.getClass().getMethod("func_186058_p").invoke(provider);
            Object id = tipo.getClass().getMethod("func_186068_a").invoke(tipo);
            return ((Number) id).intValue();
        } catch (Throwable t) {
            return 0;
        }
    }

    private static void empurrarEntidades(World w, double cx, double cy, double cz, double raio, double forcaMax) {
        try {
            Field f = w.getClass().getField("field_72996_f");
            List<?> entidades = (List<?>) f.get(w);
            double r2 = raio * raio;
            for (Object e : new ArrayList<Object>(entidades)) {
                double ex = e.getClass().getField("field_70165_t").getDouble(e);
                double ey = e.getClass().getField("field_70163_u").getDouble(e);
                double ez = e.getClass().getField("field_70161_v").getDouble(e);
                double dx = ex - cx, dy = (ey + 0.5D) - cy, dz = ez - cz;
                double d2 = dx * dx + dy * dy + dz * dz;
                if (d2 <= 0.01D || d2 > r2) {
                    continue;
                }
                double dist = Math.sqrt(d2);
                double forca = forcaMax * (1.0D - dist / raio);
                Field mx = e.getClass().getField("field_70159_w");
                Field my = e.getClass().getField("field_70181_x");
                Field mz = e.getClass().getField("field_70179_y");
                mx.setDouble(e, mx.getDouble(e) + (dx / dist) * forca);
                my.setDouble(e, my.getDouble(e) + (dy / dist) * forca + 0.4D * forca);
                mz.setDouble(e, mz.getDouble(e) + (dz / dist) * forca);
                try { e.getClass().getField("field_70133_I").setBoolean(e, true); } catch (Throwable t) {}
            }
        } catch (Throwable t) {}
    }

    private static void aplicarRadiacao(World w, double cx, double cy, double cz,
            double raio, double radBase, String nomeBomba) {
        try {
            for (int i = 0; i < w.field_73010_i.size(); i++) {
                EntityPlayer jogador = w.field_73010_i.get(i);
                if (criativo(jogador)) {
                    continue;
                }
                double dx = jogador.field_70165_t - cx;
                double dy = (jogador.field_70163_u + 1.0D) - cy;
                double dz = jogador.field_70161_v - cz;
                double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
                if (dist > raio) {
                    continue;
                }
                double escalada = dist / 120.0D;
                double fator = 1.0D / (1.0D + escalada * escalada);
                double redLocal = SpaceRadiation.blindagem(jogador, w);
                double rad = radBase * fator * (1.0D - redLocal);
                if (rad > 0.5D) {
                    SpaceRadiation.aplicar(jogador, (float) rad);
                    EntityNave.mensagem(jogador, "Pulso de " + nomeBomba + "! Dose: ~"
                            + (int) Math.round(rad) + " RAD HBM (chumbo/concreto HBM reduz).");
                }
            }
        } catch (Throwable t) {}
    }

    private static void colunaParticulas(World w, double cx, double cy, double cz) {
        try {
            Class<?> ept = Class.forName("net.minecraft.util.EnumParticleTypes");
            Object explosao = Enum.valueOf((Class<Enum>) ept, "EXPLOSION_HUGE");
            Object chama = Enum.valueOf((Class<Enum>) ept, "FLAME");
            Object nuvem = Enum.valueOf((Class<Enum>) ept, "SMOKE_LARGE");
            Method spawn = null;
            for (Method m : w.getClass().getMethods()) {
                if (m.getName().equals("func_175739_a") && m.getParameterTypes().length == 10) {
                    spawn = m;
                    break;
                }
            }
            if (spawn == null) {
                return;
            }
            for (int h = 0; h <= 90; h += 15) {
                double py = Math.min(250.0D, cy + h);
                spawn.invoke(w, explosao,
                        Double.valueOf(cx), Double.valueOf(py), Double.valueOf(cz),
                        Integer.valueOf(4), Double.valueOf(10.0D), Double.valueOf(3.0D), Double.valueOf(10.0D),
                        Double.valueOf(0.05D), new int[0]);
                spawn.invoke(w, chama,
                        Double.valueOf(cx), Double.valueOf(py), Double.valueOf(cz),
                        Integer.valueOf(18), Double.valueOf(8.0D), Double.valueOf(4.0D), Double.valueOf(8.0D),
                        Double.valueOf(0.08D), new int[0]);
            }
            spawn.invoke(w, nuvem,
                    Double.valueOf(cx), Double.valueOf(Math.min(250.0D, cy + 100.0D)), Double.valueOf(cz),
                    Integer.valueOf(60), Double.valueOf(28.0D), Double.valueOf(8.0D), Double.valueOf(28.0D),
                    Double.valueOf(0.02D), new int[0]);
        } catch (Throwable t) {}
    }

    private static IBlockState estadoAr() {
        try {
            Class<?> blocks = Class.forName("net.minecraft.init.Blocks");
            Object ar = blocks.getField("field_150350_a").get(null);
            return (IBlockState) ar.getClass().getMethod("func_176223_P").invoke(ar);
        } catch (Throwable t) {
            return null;
        }
    }

    private static String nomeBloco(World w, BlockPos pos) {
        try {
            Object state = w.getClass().getMethod("func_180495_p", BlockPos.class).invoke(w, pos);
            Object block = state.getClass().getMethod("func_177230_c").invoke(state);
            Object nome = block.getClass().getMethod("getRegistryName").invoke(block);
            return nome == null ? "" : String.valueOf(nome).toLowerCase();
        } catch (Throwable t) {
            return "";
        }
    }

    private static boolean criativo(EntityPlayer jogador) {
        try {
            Field f = jogador.getClass().getField("field_71075_bZ");
            Object caps = f.get(jogador);
            return Boolean.TRUE.equals(caps.getClass().getField("field_75098_d").get(caps));
        } catch (Throwable t) {
            return false;
        }
    }

    private static void avisoGlobal(World w, String texto) {
        for (int i = 0; i < w.field_73010_i.size(); i++) {
            EntityNave.mensagem(w.field_73010_i.get(i), texto);
        }
    }
}