package uc.dependencias;

import java.lang.reflect.Method;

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
    public static class Sundial extends TileEntityBombaHbm {
        public Sundial() { super(BlockBombaHbm.SUNDIAL); }
    }

    public static class Leviata extends TileEntityBombaHbm {
        public Leviata() { super(BlockBombaHbm.LEVIATA); }
    }
    public static class Behemoth extends TileEntityBombaHbm {
    public Behemoth() {
        super(BlockBombaHbm.BEHEMOTH);
    }
}

    public boolean estaArmada() {
        return pavio >= 0 && !detonada;
    }

    private String nomeExibicao() {
    if (tipo == BlockBombaHbm.SUNDIAL) {
        return "Sundial";
    }
    if (tipo == BlockBombaHbm.LEVIATA) {
        return "Leviat\u00e3";
    }
    return "Behemoth";
    }
    private int ticksPavio() {
    if (tipo == BlockBombaHbm.SUNDIAL) {
        return 160; // 8 segundos
    }
    if (tipo == BlockBombaHbm.LEVIATA) {
        return 200; // 10 segundos
    }
    return 300; // 15 segundos
    }

    public void armar(EntityPlayer autor) {
        if (detonada || pavio >= 0) {
            return;
        }
        pavio = ticksPavio();
        func_70296_d();
        avisoProximos(field_145850_b, field_174879_c,
                nomeExibicao() + " armada! Detonacao em " + (pavio / 20) + "s (shift+clique desarma).");
        som(field_145850_b,
                field_174879_c.func_177958_n() + 0.5D,
                field_174879_c.func_177956_o() + 0.5D,
                field_174879_c.func_177952_p() + 0.5D,
                "minecraft:entity.tnt.primed", 1.2F, 1.0F);
    }

    public void desarmar(EntityPlayer autor) {
        if (detonada || pavio < 0) {
            return;
        }
        pavio = -1;
        func_70296_d();
        if (autor != null) {
            EntityNave.mensagem(autor, nomeExibicao() + " desarmada.");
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
                float divisor = (float) ticksPavio();
                double cx = field_174879_c.func_177958_n() + 0.5D;
                double cy = field_174879_c.func_177956_o() + 0.5D;
                double cz = field_174879_c.func_177952_p() + 0.5D;
                som(field_145850_b, cx, cy, cz, "minecraft:block.note.pling",
                        1.0F, 1.0F + (1.0F - pavio / divisor));
                avisoProximos(field_145850_b, field_174879_c,
                        nomeExibicao() + ": detonacao em " + (pavio / 20) + "s...");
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
        if (tipo == BlockBombaHbm.SUNDIAL) {
            BombaGigatonManager.iniciar(
            field_145850_b, field_174879_c,
            BombaGigatonManager.RAIO_SUNDIAL,
            "Sundial (10 Gigatons)",
            1200.0D, 4.5D, 18.0F);
          } else if (tipo == BlockBombaHbm.LEVIATA) {
             BombaGigatonManager.iniciar(
            field_145850_b, field_174879_c,
            BombaGigatonManager.RAIO_LEVIATA,
            "Leviat\u00e3 (30 Gigatons)",
            2000.0D, 6.0D, 24.0F);
           } else {
            BombaGigatonManager.iniciar(
            field_145850_b, field_174879_c,
            BombaGigatonManager.RAIO_BEHEMOTH,
            "Behemoth (400 Teratons)",
            10000.0D, 9.0D, 32.0F);
       }
    }

    private void particulasPavio(World w, BlockPos pos) {
        try {
            Class<?> ept = Class.forName("net.minecraft.util.EnumParticleTypes");
            Object chama = Enum.valueOf((Class<Enum>) ept, "FLAME");
            Object fumaca = Enum.valueOf((Class<Enum>) ept, "SMOKE_LARGE");
            for (Method m : w.getClass().getMethods()) {
                if (m.getName().equals("func_175739_a") && m.getParameterTypes().length == 10) {
                    double px = pos.func_177958_n() + 0.5D;
                    double py = pos.func_177956_o() + 1.1D;
                    double pz = pos.func_177952_p() + 0.5D;
                    m.invoke(w, chama, Double.valueOf(px), Double.valueOf(py), Double.valueOf(pz),
                            Integer.valueOf(4), Double.valueOf(0.15D), Double.valueOf(0.15D),
                            Double.valueOf(0.15D), Double.valueOf(0.02D), new int[0]);
                    m.invoke(w, fumaca, Double.valueOf(px), Double.valueOf(py + 0.2D), Double.valueOf(pz),
                            Integer.valueOf(2), Double.valueOf(0.12D), Double.valueOf(0.12D),
                            Double.valueOf(0.12D), Double.valueOf(0.02D), new int[0]);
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