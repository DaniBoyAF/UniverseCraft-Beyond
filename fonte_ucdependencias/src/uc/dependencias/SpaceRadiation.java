package uc.dependencias;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Random;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/**
 * Radiacao espacial baseada em dados reais (dose equivalente, mSv/dia):
 *  Terra superficie ~0.007 (fundo natural ~2.4 mSv/ano)
 *  Orbita baixa / ISS ~0.5-0.68 (NASA; Artemis I Nature 2024: 0.68)
 *  Cinturoes de Van Allen: passagem Artemis I somou 1.8-3.9 mSv;
 *    aqui zona de subida y=300..800 com taxa alta equivalente 4.0 mSv/dia
 *  Lua superficie 1.37 (Chang'e-4 LND, 2019) / 0.81 (Nature 2024)
 *  Marte superficie 0.64-0.65 (Curiosity RAD, Gale)
 *  Espaco profundo / transito Marte 1.8 (Curiosity RAD) / 1.58 (Nature)
 *  Mercurio/Venus (sem medicao de superficie): estimativa declarada
 *    Mercurio 2.2 (perto do Sol), Venus superficie ~0 (atmosfera ~90x a da Terra, dose estimada ~0)
 *  Tempestade solar (SPE): evento raro, dose pode chegar a centenas
 *    de mSv em horas sem blindagem; aqui x30 por ~2 min com aviso.
 *
 * Escala jogavel DECLARADA: 1 mSv = 10 RAD do HBM (unidade ficticia
 * do mod) e dose de 20 dias reais por dia do Minecraft (x20 sobre o
 * dia MC; contra o relogio real, ~1440x). Lua sem protecao
 * ~0.23 RAD/s, ~15 min ate 200 RAD = enjoo no HBM.
 * Dose aplicada pelo sistema do HBM (ContaminationUtil por reflexao,
 * hazmat/armadura do HBM protege). Padrao UNICO de blindagem (decisao
 * do Daniel, 30/12/2026): so bloco do HBM com Radiation Shielding
 * (chumbo, concreto/tijolo de concreto, vidro reforcado) ao redor
 * reduz; nossa blindagem de chumbo foi removida do addon.
 */
@Mod.EventBusSubscriber(modid = "ucdependencias")
public class SpaceRadiation {

    private static final double RAD_POR_MSV = 10.0D;
    private static final double ACELERACAO = 20.0D;
    private static final Random RNG = new Random();
    private static long speAteTick = -1L;
    private static boolean speAvisado = false;
    private static boolean hbmOk = false;
    private static boolean hbmTentado = false;
    private static Method contaminate;
    private static Object hazardRadiation;
    private static Object tipoNone;

    private static void log(String msg) {
        System.out.println("[UC-RADIACAO] " + msg);
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        try {
            if (event.phase != TickEvent.Phase.END) return;
            Object player = event.player;
            Object world = campo(player, "field_70170_p"); // world
            if (world == null) return;
            if (Boolean.TRUE.equals(campo(world, "field_72995_K"))) return; // isRemote
            long tick = tempoTotal(world);
            if (tick % 20L != 0L) return; // 1x por segundo
            if (criativo(player)) return;

            double y = campoDouble(player, "field_70163_u"); // posY
            String dim = nomeDimensao(world);
            double mSvDia = doseBase(dim, y);
            if (mSvDia <= 0.01D) return;

            // Tempestade solar: rara, so fora da superficie da Terra
            if (tick > speAteTick && RNG.nextDouble() < 0.00002D) {
                speAteTick = tick + 2400L; // ~2 min
                speAvisado = false;
            }
            boolean spe = tick <= speAteTick;
            if (spe) {
                mSvDia *= 30.0D;
                if (!speAvisado) {
                    speAvisado = true;
                    // v2.2.6: so blindagem do HBM
                    // reduz (padrao unico); terra/pedra acima nao conta.
                    mensagem(player, "Tempestade solar (SPE)! Radiacao subindo - procure blindagem do HBM (chumbo/concreto).");
                    log("SPE comecou, dose x30 por ~2min");
                }
            }

            double blindagem = blindagem(player, world);
            double radPorSegundo = mSvDia * RAD_POR_MSV * ACELERACAO / 1200.0D; // dia MC = 1200s
            radPorSegundo *= (1.0D - blindagem);
            if (radPorSegundo <= 0.0001D) return;
            aplicar(player, (float) radPorSegundo);
        } catch (Throwable t) {
            // nunca derrubar o jogo por causa da radiacao
        }
    }

    /** Dose real em mSv/dia por dimensao/altura. */
    static double doseBase(String dim, double y) {
        String d = dim.toLowerCase();
        // Aneis de Saturno: estimativa declarada 1.6 mSv/dia
        // (espaco profundo 1.8 + cinturao de radiacao de Saturno,
        // parcialmente blindado pelo gelo do anel).
        if (d.contains("aneissaturno") || d.contains("saturn_rings")) return 1.6;
        if (d.contains("moon") || d.contains("lua")) return y > 300 ? 1.55 : 1.37;
        if (d.contains("mars") || d.contains("marte")) return y > 300 ? 1.8 : 0.65;
        if (d.contains("venus")) return y > 300 ? 1.8 : 0.005;
        if (d.contains("mercury") || d.contains("mercurio")) return 2.2;
        if (d.contains("asteroid")) return 1.8;
        if (d.contains("station") || d.contains("orbit")) return 0.68;
        if (d.contains("nether")) return 0.0;
        if (d.contains("end")) return 1.8;
        if (d.contains("overworld") || d.contains("earth") || d.equals("0")) {
            if (y < 150) return 0.007;
            if (y < 300) return 0.05 + (y - 150) / 150.0 * 0.45; // subindo p/ orbita baixa
            if (y <= 800) return 4.0;  // cinturoes de Van Allen (passagem)
            return 1.4;                // espaco livre acima dos cinturoes
        }
        // outros planetas/luas do GalaxySpace/Exoplanets: superficie ~0.9, orbita 1.8
        return y > 300 ? 1.8 : 0.9;
    }

    /**
     * Peso de blindagem anti-radiacao: SO bloco do HBM (padrao unico).
     * Chumbo do HBM = 3, concreto/tijolo de concreto/ducrete/CMB = 2,
     * vidro/pedra reforcada do HBM = 1. Qualquer outro mod/bloco = 0
     * (inclusive as nossas blindagens estruturais).
     */
    static int pesoBlindagemHbm(String nome) {
        if (nome == null || !nome.startsWith("hbm:")) return 0;
        if (nome.contains("lead")) return 3;
        if (nome.contains("concrete") || nome.contains("ducrete")
                || nome.contains("cmb_brick")) return 2;
        if (nome.contains("reinforced_glass") || nome.contains("reinforced_stone")) return 1;
        return 0;
    }

    /** 0..0.9 de reducao: blindagem do HBM ao redor + teto acima. */
    static double blindagem(Object player, Object world) {
        try {
            int px = (int) Math.floor(campoDouble(player, "field_70165_t"));
            int py = (int) Math.floor(campoDouble(player, "field_70163_u"));
            int pz = (int) Math.floor(campoDouble(player, "field_70161_v"));
            int pesados = 0;
            for (int dx = -1; dx <= 1; dx++)
                for (int dy = 0; dy <= 2; dy++)
                    for (int dz = -1; dz <= 1; dz++) {
                        String nome = nomeBloco(world, px + dx, py + dy, pz + dz);
                        pesados += pesoBlindagemHbm(nome);
                    }
            // v2.2.5: teto so reduz se for blindagem do HBM (padrao
            // unico). Antes QUALQUER bloco acima (terra, pedra, nossa
            // blindagem estrutural) contava e anulava a radiacao.
            int tetoPeso = 0;
            for (int dy = 2; dy <= 12; dy++) {
                String nome = nomeBloco(world, px, py + dy, pz);
                tetoPeso += pesoBlindagemHbm(nome);
            }
            double red = Math.min(0.7D, pesados * 0.04D) + Math.min(0.5D, tetoPeso * 0.04D);
            return Math.min(0.9D, red);
        } catch (Throwable t) {
            return 0.0D;
        }
    }

    static void aplicar(Object player, float rad) {
        if (!hbmTentado) {
            hbmTentado = true;
            try {
                Class<?> util = Class.forName("com.hbm.util.ContaminationUtil");
                Class<?> hazard = Class.forName("com.hbm.util.ContaminationUtil$HazardType");
                Class<?> tipo = Class.forName("com.hbm.util.ContaminationUtil$ContaminationType");
                hazardRadiation = Enum.valueOf((Class) hazard, "RADIATION");
                try { tipoNone = Enum.valueOf((Class) tipo, "NONE"); }
                catch (Throwable t) { tipoNone = tipo.getEnumConstants()[0]; }
                Class<?> living = Class.forName("net.minecraft.entity.EntityLivingBase");
                contaminate = util.getMethod("contaminate", living, hazard, tipo, float.class);
                hbmOk = true;
                log("sistema de radiacao do HBM ligado (ContaminationUtil.contaminate)");
            } catch (Throwable t) {
                log("ContaminationUtil nao acessivel (" + t + "); dose propria com efeitos");
            }
        }
        if (hbmOk) {
            try {
                contaminate.invoke(null, player, hazardRadiation, tipoNone, Float.valueOf(rad));
                return;
            } catch (Throwable t) {
                hbmOk = false;
                log("falha ao contaminar pelo HBM, caindo pra dose propria: " + t);
            }
        }
        // Fallback: dose propria em NBT + efeitos por faixa (200/600/1000)
        try {
            Object nbt = metodo(player, "getEntityData").invoke(player); // getEntityData
            Method getDouble = nbt.getClass().getMethod("func_74769_h", String.class);
            Method setDouble = nbt.getClass().getMethod("func_74780_a", String.class, double.class);
            double dose = ((Double) getDouble.invoke(nbt, "uc_rad_dose")).doubleValue() + rad;
            setDouble.invoke(nbt, "uc_rad_dose", Double.valueOf(dose));
            if (dose >= 200.0D) {
                // nausea + fraqueza curtas
                aplicarEfeito(player, 9, 100, 0);
                aplicarEfeito(player, 18, 100, 0);
            }
        } catch (Throwable t) {
            // ignora
        }
    }

    private static void aplicarEfeito(Object player, int id, int dur, int amp) {
        try {
            Class<?> potion = Class.forName("net.minecraft.potion.Potion");
            Method byId = potion.getMethod("func_188412_a", int.class); // getPotionById
            Object p = byId.invoke(null, Integer.valueOf(id));
            Class<?> effect = Class.forName("net.minecraft.potion.PotionEffect");
            Object e = effect.getConstructor(potion, int.class, int.class)
                    .newInstance(p, Integer.valueOf(dur), Integer.valueOf(amp));
            metodo(player, "func_70690_d", effect).invoke(player, e); // addPotionEffect
        } catch (Throwable t) {
            // ignora
        }
    }

    // ---------- reflexao / SRG ----------

    private static Object campo(Object obj, String nome) throws Exception {
        Class<?> c = obj.getClass();
        while (c != null) {
            try {
                Field f = c.getDeclaredField(nome);
                f.setAccessible(true);
                return f.get(obj);
            } catch (NoSuchFieldException e) {
                c = c.getSuperclass();
            }
        }
        return null;
    }

    private static double campoDouble(Object obj, String nome) throws Exception {
        Object v = campo(obj, nome);
        return v instanceof Number ? ((Number) v).doubleValue() : 0.0D;
    }

    private static Method metodo(Object obj, String nome, Class<?>... params) throws Exception {
        Class<?> c = obj.getClass();
        while (c != null) {
            try {
                Method m = c.getDeclaredMethod(nome, params);
                m.setAccessible(true);
                return m;
            } catch (NoSuchMethodException e) {
                c = c.getSuperclass();
            }
        }
        throw new NoSuchMethodException(nome);
    }

    private static long tempoTotal(Object world) {
        try {
            Object v = metodo(world, "func_82737_E").invoke(world); // getTotalWorldTime
            return ((Number) v).longValue();
        } catch (Throwable t) {
            return System.currentTimeMillis() / 50L;
        }
    }

    private static boolean criativo(Object player) {
        try {
            Object caps = campo(player, "field_71075_bZ"); // capabilities
            if (caps == null) return false;
            Object v = campo(caps, "field_75098_d"); // isCreativeMode
            return Boolean.TRUE.equals(v);
        } catch (Throwable t) {
            return false;
        }
    }

    private static String nomeDimensao(Object world) {
        try {
            Object provider = campo(world, "field_73011_w"); // provider
            if (provider != null) {
                try {
                    Object tipo = metodo(provider, "func_186058_p").invoke(provider); // getDimensionType
                    Object dim = metodo(tipo, "func_186068_a").invoke(tipo); // DimensionType.getId
                    int id = ((Number) dim).intValue();
                    if (id == 0) return "overworld";
                    if (id == -1) return "nether";
                    if (id == 1) return "end";
                } catch (Throwable t) { /* segue pelo nome da classe */ }
                return provider.getClass().getName();
            }
        } catch (Throwable t) { /* ignora */ }
        return "";
    }

    private static String nomeBloco(Object world, int x, int y, int z) {
        try {
            Class<?> posClass = Class.forName("net.minecraft.util.math.BlockPos");
            Object pos = posClass.getConstructor(int.class, int.class, int.class)
                    .newInstance(Integer.valueOf(x), Integer.valueOf(y), Integer.valueOf(z));
            Object state = metodo(world, "func_180495_p", posClass).invoke(world, pos); // getBlockState
            Object block = metodo(state, "func_177230_c").invoke(state); // getBlock
            Object nome = metodo(block, "getRegistryName").invoke(block);
            return nome == null ? "" : String.valueOf(nome).toLowerCase();
        } catch (Throwable t) {
            return "";
        }
    }

    private static void mensagem(Object player, String texto) {
        try {
            Class<?> tcs = Class.forName("net.minecraft.util.text.TextComponentString");
            Object comp = tcs.getConstructor(String.class).newInstance(texto);
            Class<?> itc = Class.forName("net.minecraft.util.text.ITextComponent");
            metodo(player, "func_145747_a", itc).invoke(player, comp);
        } catch (Throwable t) {
            log(texto);
        }
    }
}
