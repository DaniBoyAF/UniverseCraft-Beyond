package uc.dependencias;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ITickable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class TileEntityBombaHbm extends TileEntity implements ITickable {

    private final int tipo;
    private int pavio = -1; // -1 = desarmada
    private boolean detonada = false;

    public TileEntityBombaHbm(int tipo) {
        this.tipo = tipo;
    }

    // Subclasses sem argumento exigidas pelo Forge ao carregar o mundo
    public static class Nuclear extends TileEntityBombaHbm {
        public Nuclear() { super(BlockBombaHbm.NUCLEAR); }
    }

    public static class Antimateria extends TileEntityBombaHbm {
        public Antimateria() { super(BlockBombaHbm.ANTIMATERIA); }
    }

    public static class Gigaton30 extends TileEntityBombaHbm {
        public Gigaton30() { super(BlockBombaHbm.GIGATON_30); }
    }

    public boolean estaArmada() {
        return pavio >= 0 && !detonada;
    }

    public void armar(EntityPlayer autor) {
        if (detonada || pavio >= 0) {
            return;
        }
        pavio = (tipo == BlockBombaHbm.NUCLEAR) ? 100
              : (tipo == BlockBombaHbm.ANTIMATERIA ? 120 : 200); // 5s / 6s / 10s
        func_70296_d();
        String nome = (tipo == BlockBombaHbm.NUCLEAR) ? "Bomba Nuclear"
                    : (tipo == BlockBombaHbm.ANTIMATERIA ? "Bomba de Antimateria" : "Leviat\u00e3");
        avisoProximos(field_145850_b, field_174879_c,
                nome + " armada! Detonacao em " + (pavio / 20) + "s (shift+clique desarma).");
        som(field_145850_b,
                field_174879_c.func_177958_n() + 0.5D,
                field_174879_c.func_177956_o() + 0.5D,
                field_174879_c.func_177952_p() + 0.5D,
                "minecraft:entity.tnt.primed", 1.2F, 1.0F);
    }

    public void armarCurto(int ticks) {
        if (detonada) {
            return;
        }
        if (pavio < 0 || pavio > ticks) {
            pavio = Math.max(1, ticks);
            func_70296_d();
        }
    }

    public void desarmar(EntityPlayer autor) {
        if (detonada || pavio < 0) {
            return;
        }
        pavio = -1;
        func_70296_d();
        if (autor != null) {
            EntityNave.mensagem(autor, "Bomba desarmada.");
        }
    }

    @Override
    public void func_73660_a() { // update
        if (field_145850_b == null || field_145850_b.field_72995_K || detonada) {
            return;
        }
        if (pavio < 0) {
            if (redstoneLigado()) {
                armar(null);
            }
            return;
        }
        if (pavio > 0) {
            if (pavio % 20 == 0) {
                float divisor = (tipo == BlockBombaHbm.GIGATON_30) ? 200.0F
                              : (tipo == BlockBombaHbm.ANTIMATERIA ? 120.0F : 100.0F);
                double cx = field_174879_c.func_177958_n() + 0.5D;
                double cy = field_174879_c.func_177956_o() + 0.5D;
                double cz = field_174879_c.func_177952_p() + 0.5D;
                som(field_145850_b, cx, cy, cz, "minecraft:block.note.pling",
                        1.0F, 1.0F + (1.0F - pavio / divisor));
                avisoProximos(field_145850_b, field_174879_c, "Detonacao em " + (pavio / 20) + "s...");
            }
            if (pavio % 4 == 0) {
                particulasPavio(field_145850_b, field_174879_c);
            }
            pavio--;
            func_70296_d();
        } else {
            detonar();
        }
    }

    private void detonar() {
        if (detonada || field_145850_b == null) {
            return;
        }
        detonada = true;
        pavio = -1;

        if (tipo == BlockBombaHbm.GIGATON_30) {
            BombaGigatonManager.iniciar(field_145850_b, field_174879_c);
            return;
        }

        World w = field_145850_b;
        BlockPos origem = field_174879_c;
        int ox = origem.func_177958_n();
        int oy = origem.func_177956_o();
        int oz = origem.func_177952_p();
        double cx = ox + 0.5D;
        double cy = oy + 0.5D;
        double cz = oz + 0.5D;

        boolean nuclear = (tipo == BlockBombaHbm.NUCLEAR);
        int raioCratera = nuclear ? 10 : 15;
        float forcaExplosao = nuclear ? 10.0F : 16.0F;
        boolean comFogo = nuclear;
        double raioRad = nuclear ? 48.0D : 64.0D;
        double radBase = nuclear ? 400.0D : 800.0D; // HBM: ~200 RAD ja causa enjoo
        double empuxoBase = nuclear ? 2.0D : 3.2D;

        // 1) Apaga a propria bomba primeiro para evitar loop
        IBlockState ar = estadoAr();
        if (ar != null) {
            w.func_175656_a(origem, ar, 3);
        }

        // 2) Escava cratera (respeita bedrock, arma outras bombas e preserva borda de chumbo/concreto HBM)
        int r2 = raioCratera * raioCratera;
        for (int dx = -raioCratera; dx <= raioCratera; dx++) {
            for (int dy = -raioCratera; dy <= raioCratera; dy++) {
                int y = oy + dy;
                if (y < 1 || y > 255) {
                    continue;
                }
                for (int dz = -raioCratera; dz <= raioCratera; dz++) {
                    int d2 = dx * dx + dy * dy + dz * dz;
                    if (d2 > r2) {
                        continue;
                    }
                    double dist = Math.sqrt(d2);
                    double chanceBorda = nuclear ? 0.35D : 0.10D;
                    if (dist > raioCratera - 1.2D && Math.random() < chanceBorda) {
                        continue;
                    }
                    BlockPos p = new BlockPos(ox + dx, y, oz + dz);
                    if (p.equals(origem)) {
                        continue;
                    }
                    String id = nomeBloco(w, p);
                    if (id.length() == 0 || id.equals("minecraft:air") || id.equals("minecraft:bedrock")) {
                        continue;
                    }
                    if (dist > raioCratera * 0.72D && SpaceRadiation.pesoBlindagemHbm(id) >= 2) {
                        continue;
                    }
                    TileEntity outroTe = w.func_175625_s(p);
                    if (outroTe instanceof TileEntityBombaHbm) {
                        ((TileEntityBombaHbm) outroTe).armarCurto(10);
                        continue;
                    }
                    if (ar != null) {
                        w.func_175656_a(p, ar, 2);
                    }
                }
            }
        }

        // 3) Explosao nativa (som, dano, fogo na nuclear)
        try {
            Method newExp = w.getClass().getMethod("func_72885_a",
                    Entity.class, double.class, double.class, double.class,
                    float.class, boolean.class, boolean.class);
            newExp.invoke(w, null,
                    Double.valueOf(cx), Double.valueOf(cy), Double.valueOf(cz),
                    Float.valueOf(forcaExplosao), Boolean.valueOf(comFogo), Boolean.TRUE);
        } catch (Throwable t) {
            System.out.println("[UC-DEPENDENCIAS] ERRO na explosao da bomba: " + t);
        }

        // 4) Onda de choque nas entidades
        empurrarEntidades(w, cx, cy, cz, raioRad * 0.75D, empuxoBase);

        // 5) Pulso de radiacao HBM com blindagem por linha de visada (blocos HBM)
        aplicarRadiacao(w, cx, cy, cz, raioRad, radBase);

        System.out.println("[UC-DEPENDENCIAS] "
                + (nuclear ? "bomba_nuclear" : "bomba_antimateria")
                + " detonada em " + ox + "," + oy + "," + oz);
    }

    private void empurrarEntidades(World w, double cx, double cy, double cz, double raio, double forcaMax) {
        try {
            Field f = w.getClass().getField("field_72996_f");
            List<?> entidades = (List<?>) f.get(w);
            double r2 = raio * raio;
            for (Object e : new ArrayList<Object>(entidades)) {
                double ex = e.getClass().getField("field_70165_t").getDouble(e);
                double ey = e.getClass().getField("field_70163_u").getDouble(e);
                double ez = e.getClass().getField("field_70161_v").getDouble(e);
                double dx = ex - cx;
                double dy = (ey + 0.5D) - cy;
                double dz = ez - cz;
                double d2 = dx * dx + dy * dy + dz * dz;
                if (d2 <= 0.01D || d2 > r2) {
                    continue;
                }
                double dist = Math.sqrt(d2);
                double intensidade = forcaMax * (1.0D - dist / raio);
                Field mx = e.getClass().getField("field_70159_w");
                Field my = e.getClass().getField("field_70181_x");
                Field mz = e.getClass().getField("field_70179_y");
                mx.setDouble(e, mx.getDouble(e) + (dx / dist) * intensidade);
                my.setDouble(e, my.getDouble(e) + (dy / dist) * intensidade + 0.35D * intensidade);
                mz.setDouble(e, mz.getDouble(e) + (dz / dist) * intensidade);
                try { e.getClass().getField("field_70133_I").setBoolean(e, true); } catch (Throwable t) {}
            }
        } catch (Throwable t) {}
    }

    private void aplicarRadiacao(World w, double cx, double cy, double cz, double raio, double radBase) {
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
                double fatorDist = 1.0D / (1.0D + dist * dist * 0.015D);
                double redLinha = reducaoLinhaVisada(w, cx, cy, cz,
                        jogador.field_70165_t, jogador.field_70163_u + 1.0D, jogador.field_70161_v);
                double redLocal = SpaceRadiation.blindagem(jogador, w);
                double rad = radBase * fatorDist * (1.0D - redLinha) * (1.0D - redLocal);
                if (rad > 0.1D) {
                    SpaceRadiation.aplicar(jogador, (float) rad);
                    EntityNave.mensagem(jogador, "Pulso de radiacao! Dose recebida: ~"
                            + (int) Math.round(rad) + " RAD HBM (chumbo/concreto HBM reduz).");
                }
            }
        } catch (Throwable t) {
            System.out.println("[UC-DEPENDENCIAS] ERRO ao aplicar radiacao da bomba: " + t);
        }
    }

    /** Percorre a linha bomba -> jogador somando blindagem do HBM (ate 95%). */
    private double reducaoLinhaVisada(World w, double x0, double y0, double z0,
            double x1, double y1, double z1) {
        double dx = x1 - x0, dy = y1 - y0, dz = z1 - z0;
        double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
        int passos = Math.max(1, (int) Math.ceil(dist));
        int pesoTotal = 0;
        BlockPos anterior = null;
        for (int i = 1; i < passos; i++) {
            double t = (double) i / (double) passos;
            BlockPos p = new BlockPos(
                    (int) Math.floor(x0 + dx * t),
                    (int) Math.floor(y0 + dy * t),
                    (int) Math.floor(z0 + dz * t));
            if (p.equals(anterior)) {
                continue;
            }
            anterior = p;
            pesoTotal += SpaceRadiation.pesoBlindagemHbm(nomeBloco(w, p));
            if (pesoTotal >= 6) {
                return 0.95D;
            }
        }
        return Math.min(0.95D, pesoTotal * 0.16D);
    }

    private void particulasPavio(World w, BlockPos pos) {
        try {
            Class<?> ept = Class.forName("net.minecraft.util.EnumParticleTypes");
            String nome = (tipo == BlockBombaHbm.NUCLEAR) ? "SMOKE_LARGE" : "PORTAL";
            Object particula = Enum.valueOf((Class<Enum>) ept, nome);
            for (Method m : w.getClass().getMethods()) {
                if (m.getName().equals("func_175739_a") && m.getParameterTypes().length == 10) {
                    m.invoke(w, particula,
                            Double.valueOf(pos.func_177958_n() + 0.5D),
                            Double.valueOf(pos.func_177956_o() + 1.1D),
                            Double.valueOf(pos.func_177952_p() + 0.5D),
                            Integer.valueOf(4),
                            Double.valueOf(0.15D), Double.valueOf(0.15D), Double.valueOf(0.15D),
                            Double.valueOf(0.02D), new int[0]);
                    break;
                }
            }
        } catch (Throwable t) {}
    }

    private boolean redstoneLigado() {
        try {
            Object r = field_145850_b.getClass()
                    .getMethod("func_175640_z", BlockPos.class)
                    .invoke(field_145850_b, field_174879_c);
            return Boolean.TRUE.equals(r);
        } catch (Throwable t) {
            return false;
        }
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

    private static void avisoProximos(World w, BlockPos origem, String texto) {
        if (w == null) {
            return;
        }
        double ox = origem.func_177958_n() + 0.5D;
        double oy = origem.func_177956_o() + 0.5D;
        double oz = origem.func_177952_p() + 0.5D;
        for (int i = 0; i < w.field_73010_i.size(); i++) {
            EntityPlayer j = w.field_73010_i.get(i);
            double dx = j.field_70165_t - ox;
            double dy = j.field_70163_u - oy;
            double dz = j.field_70161_v - oz;
            if (dx * dx + dy * dy + dz * dz <= 48.0D * 48.0D) {
                EntityNave.mensagem(j, texto);
            }
        }
    }

    private static void som(World w, double x, double y, double z, String idSom, float vol, float pitch) {
        try {
            Class<?> se = Class.forName("net.minecraft.util.SoundEvent");
            Object registro = se.getField("field_187505_a").get(null);
            Class<?> rl = Class.forName("net.minecraft.util.ResourceLocation");
            Object chave = rl.getConstructor(String.class).newInstance(idSom);
            Object evento = registro.getClass().getMethod("func_82594_a", Object.class).invoke(registro, chave);
            if (evento == null) {
                return;
            }
            Class<?> sc = Class.forName("net.minecraft.util.SoundCategory");
            Object categoria = Enum.valueOf((Class<Enum>) sc, "BLOCKS");
            for (Method m : w.getClass().getMethods()) {
                if (m.getName().equals("func_184133_a") && m.getParameterTypes().length == 8) {
                    m.invoke(w, null, x, y, z, evento, categoria, vol, pitch);
                    break;
                }
            }
        } catch (Throwable t) {}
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

    @Override
    public void func_145839_a(NBTTagCompound nbt) { // readFromNBT
        super.func_145839_a(nbt);
        if (nbt.func_74764_b("pavio")) {
            pavio = nbt.func_74762_e("pavio");
        }
        if (nbt.func_74764_b("detonada")) {
            detonada = nbt.func_74762_e("detonada") != 0;
        }
    }

    @Override
    public NBTTagCompound func_189515_b(NBTTagCompound nbt) { // writeToNBT
        super.func_189515_b(nbt);
        nbt.func_74768_a("pavio", pavio);
        nbt.func_74768_a("detonada", detonada ? 1 : 0);
        return nbt;
    }
}