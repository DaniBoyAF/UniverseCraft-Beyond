package uc.dependencias;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.DimensionType;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.ChunkPrimer;
import net.minecraft.world.gen.IChunkGenerator;
import micdoodle8.mods.galacticraft.api.galaxies.CelestialBody;
import micdoodle8.mods.galacticraft.api.galaxies.Moon;
import micdoodle8.mods.galacticraft.api.galaxies.Planet;
import micdoodle8.mods.galacticraft.api.prefab.world.gen.WorldProviderSpace;
import micdoodle8.mods.galacticraft.api.vector.Vector3;
import micdoodle8.mods.galacticraft.api.world.AtmosphereInfo;
import micdoodle8.mods.galacticraft.api.world.EnumAtmosphericGas;
import micdoodle8.mods.galacticraft.api.world.ITeleportType;

/**
 * Aneis de Saturno navegaveis (pedido do Daniel, 31/12/2026).
 *
 * Dimensao propria registrada como corpo celeste filho de Saturno
 * (GalaxySpace) no mapa do Galacticraft: foguete Tier 5 seleciona
 * "Aneis de Saturno" igual a uma lua de Saturno. Alternativa de
 * teste/volta: comando /ucaneis.
 *
 * Perfil real da sonda Cassini (NASA), em escala configuravel:
 *   ESCALA = 1.0 -> 1 bloco = 100 km (spawn no Anel B, 26 blocos a oeste da Cassini)
 *   ESCALA = 2.0 -> 1 bloco =  50 km (tudo 2x mais largo)
 *   ESCALA = 10.0 -> 1 bloco = 10 km (tudo 10x mais largo)
 */
public class SaturnRings {

    public static final int DIM_ID = -2207;
    public static final int Y_ANEIS = 64;
    // Periodo sideral real ~10h34m (escala 24000 ticks = 24h; System III radio ~10656L)
    public static final long DAY_LENGTH = 10560L;

    public static final double ESCALA = 1.0D;

    // Geometria base real em unidades de 100 km (multiplicada por ESCALA no mundo)
    public static final double SATURNO_BASE_CX = -1150.0D;
    public static final double SATURNO_CX = SATURNO_BASE_CX * ESCALA;
    public static final double SATURNO_CZ = 0.0D;
    public static final double RAIO_SATURNO_EQ = 602.68D;       // 60.268 km
    public static final double FATOR_POLAR = 0.90204D;          // 54.364 / 60.268

    // Limites reais das regioes dos aneis (km / 100)
    public static final double D_INICIO = 669.0D;
    public static final double C_INICIO = 745.1D;
    public static final double COLOMBO_INICIO = 776.5D;
    public static final double COLOMBO_FIM = 780.0D;
    public static final double TITAN_RINGLET_R = 778.7D;
    public static final double MAXWELL_INICIO = 873.5D;
    public static final double MAXWELL_FIM = 876.5D;
    public static final double MAXWELL_RINGLET_R = 875.0D;

    public static final double B_INICIO = 920.0D;
    public static final double B_BORDA_ESPIRAS = 1168.0D;       // picos verticais na borda (~2,5 km)
    public static final double CASSINI_INICIO = 1175.8D;
    public static final double HUYGENS_FIM = 1180.0D;
    public static final double HUYGENS_RINGLET_R = 1178.5D;

    public static final double A_INICIO = 1221.7D;
    public static final double ENCKE_INICIO = 1334.0D;
    public static final double ENCKE_FIM = 1337.3D;
    public static final double KEELER_INICIO = 1364.6D;
    public static final double KEELER_FIM = 1365.4D;
    public static final double A_FIM = 1367.75D;

    public static final double F_CENTRO = 1401.8D;
    public static final double G_INICIO = 1660.0D;
    public static final double G_FIM = 1750.0D;

    static DimensionType tipo;
    static Moon corpo;

    private static void log(String msg) {
        System.out.println("[UC-ANEIS-SATURNO] " + msg);
    }

    static boolean ehAneis(World world) {
        return world != null && world.field_73011_w instanceof WorldProviderAneisSaturno;
    }

    /**
     * Registro no preInit (depois do GalaxySpace, antes do postInit do GC).
     * v2.3.4: NAO chamar GalacticraftRegistry.registerDimension aqui;
     * autoRegister=true mantem as listas do GC sincronizadas sem deslocar
     * nenhum outro planeta ou lua.
     */
    static void registrar() {
        try {
            Class<?> reg = Class.forName("micdoodle8.mods.galacticraft.api.GalacticraftRegistry");
            Method regTeleport = reg.getMethod("registerTeleportType", Class.class,
                    Class.forName("micdoodle8.mods.galacticraft.api.world.ITeleportType"));
            regTeleport.invoke(null, WorldProviderAneisSaturno.class, new TeleportAneisSaturno());
            log("teleporte dos aneis de Saturno registrado (dimensao " + DIM_ID
                    + " entra pelo autoRegister do GC, sem deslocar os outros corpos).");
        } catch (Throwable t) {
            log("ERRO ao registrar teleporte dos aneis: " + t);
            t.printStackTrace();
            return;
        }
        try {
            Planet saturno = saturno();
            corpo = new Moon("saturn_rings");
            if (saturno != null) corpo.setParentPlanet(saturno);
            corpo.setTierRequired(5);
            corpo.setRelativeSize(1.4F);
            corpo.setRelativeDistanceFromCenter(new CelestialBody.ScalableDistance(12.0F, 12.0F));
            corpo.setPhaseShift(0.6F);
            corpo.setRelativeOrbitTime(35.0F);
            corpo.setAtmosphere(new AtmosphereInfo(Boolean.FALSE, false, false, -6.0F, 0.0F, 0.0F));
            corpo.setDimensionInfo(DIM_ID, WorldProviderAneisSaturno.class, true);
            corpo.setDimensionSuffix("_saturn_rings");
            corpo.setForceStaticLoad(false);
            corpo.setBodyIcon(new ResourceLocation("galaxyspace",
                    "textures/gui/celestialbodies/sol/saturn_rings.png"));
            corpo.setRingColorRGB(0.85F, 0.78F, 0.62F);
            try {
                Class<?> biomeMoon = Class.forName("micdoodle8.mods.galacticraft.core.world.gen.BiomeMoon");
                Biome biome = (Biome) biomeMoon.getField("moonFlat").get(null);
                corpo.setBiomeInfo(biome);
                log("biome dos aneis: BiomeMoon.moonFlat (adaptativo do GC).");
            } catch (Throwable t) {
                log("ERRO ao setar biome dos aneis: " + t);
            }
            if (saturno == null) {
                log("Saturno do GalaxySpace nao encontrado: dimensao existe (/ucaneis), "
                        + "mas sem entrada no mapa celeste.");
                return;
            }
            Class<?> galaxy = Class.forName("micdoodle8.mods.galacticraft.api.galaxies.GalaxyRegistry");
            Object ok = galaxy.getMethod("registerMoon", Moon.class).invoke(null, corpo);
            log("corpo celeste saturn_rings filho de Saturno registrado no mapa: " + ok
                    + " (Tier 5, dimensao " + DIM_ID + ").");
        } catch (Throwable t) {
            log("ERRO ao registrar corpo celeste dos aneis: " + t);
            t.printStackTrace();
        }
    }

    private static Planet saturno() {
        try {
            Class<?> bodies = Class.forName("galaxyspace.systems.SolarSystem.SolarSystemBodies");
            Object p = bodies.getField("planetSaturn").get(null);
            if (p instanceof Planet) return (Planet) p;
        } catch (Throwable t) {
            log("planetSaturn nao acessivel: " + t);
        }
        try {
            Class<?> galaxy = Class.forName("micdoodle8.mods.galacticraft.api.galaxies.GalaxyRegistry");
            Object p = galaxy.getMethod("getCelestialBodyFromUnlocalizedName", String.class)
                    .invoke(null, "planet.saturn");
            if (p instanceof Planet) return (Planet) p;
        } catch (Throwable t) {
            log("saturn nao encontrado no GalaxyRegistry: " + t);
        }
        return null;
    }

    static void posInit() {
        tipo = resolverTipo();
        log("tipo dos aneis resolvido no postInit: " + tipo
                + " (id " + (tipo != null ? String.valueOf(tipo.func_186068_a()) : "?") + ").");
    }

    static DimensionType resolverTipo() {
        if (tipo != null) return tipo;
        try {
            Class<?> worldUtil = Class.forName("micdoodle8.mods.galacticraft.core.util.WorldUtil");
            Object t = worldUtil.getMethod("getDimensionTypeById", int.class)
                    .invoke(null, Integer.valueOf(DIM_ID));
            tipo = (DimensionType) t;
        } catch (Throwable t) {
            log("ERRO ao resolver DimensionType dos aneis: " + t);
        }
        return tipo;
    }

    // ---------- provider ----------

    public static class WorldProviderAneisSaturno extends WorldProviderSpace {
        private boolean skyTentado = false;

        @Override
        protected void func_76572_b() { // init
            super.func_76572_b();
            garantirSkyRenderer();
        }

        private void garantirSkyRenderer() {
            if (skyTentado || field_76579_a == null || !field_76579_a.field_72995_K) {
                return;
            }
            skyTentado = true;
            try {
                Class<?> skyCls = Class.forName("uc.dependencias.SkyRendererAneisSaturno");
                Object handler = skyCls.getDeclaredConstructor().newInstance();
                Class<?> irh = Class.forName("net.minecraftforge.client.IRenderHandler");
                WorldProviderAneisSaturno.class.getMethod("setSkyRenderer", irh)
                        .invoke(this, handler);
                log("SkyRendererAneisSaturno ativado no cliente.");
            } catch (Throwable t) {
                log("SkyRenderer dos aneis indisponivel: " + t);
            }
        }

        public DimensionType func_186058_p() { return resolverTipo(); }
        public Vector3 getFogColor() { return new Vector3(0.0D, 0.0D, 0.0D); }
        public Vector3 getSkyColor() { return new Vector3(0.0D, 0.0D, 0.0D); }
        public boolean hasSunset() { return false; }
        public long getDayLength() { return DAY_LENGTH; }
        public Class<? extends IChunkGenerator> getChunkProviderClass() {
            return ChunkProviderAneisSaturno.class;
        }
        public float getGravity() { return 0.08F; }
        public double getFuelUsageMultiplier() { return 1.0D; }
        public boolean canSpaceshipTierPass(int tier) { return tier >= 5; }
        public float getFallDamageModifier() { return 0.1F; }
        public CelestialBody getCelestialBody() { return corpo; }
        public int getDungeonSpacing() { return 0; }
        public ResourceLocation getDungeonChestType() { return null; }
        public List<Block> getSurfaceBlocks() {
            List<Block> lista = new ArrayList<Block>();
            if (DependenciasMod.anelGelo != null) lista.add(DependenciasMod.anelGelo);
            if (DependenciasMod.anelRocha != null) lista.add(DependenciasMod.anelRocha);
            return lista;
        }
        public boolean isGasPresent(EnumAtmosphericGas gas) { return false; }
        public float getThermalLevelModifier() { return -6.0F; }
        public float getSolarSize() { return 0.105F; } // ~1/9,54 AU
        public double getMeteorFrequency() { return 0.0D; }
    }

    // ---------- gerador realista dos aneis ----------

    public static class ChunkProviderAneisSaturno implements IChunkGenerator {
        private final World world;

        public ChunkProviderAneisSaturno(World world, long seed, boolean mapFeatures) {
            this.world = world;
        }

        public Chunk func_185932_a(int chunkX, int chunkZ) { // generateChunk
            ChunkPrimer primer = new ChunkPrimer();
            for (int x = 0; x < 16; x++) {
                for (int z = 0; z < 16; z++) {
                    int wx = chunkX * 16 + x;
                    int wz = chunkZ * 16 + z;
                    gerarColuna(primer, x, z, wx, wz);
                }
            }
            Chunk chunk = new Chunk(world, primer, chunkX, chunkZ);
            try {
                Class<?> adapt = Class.forName("micdoodle8.mods.galacticraft.api.prefab.world.gen.BiomeAdaptive");
                Object biome = adapt.getField("biomeDefault").get(null);
                if (biome != null) {
                    int id = Biome.func_185362_a((Biome) biome);
                    byte[] arr = chunk.func_76605_m();
                    if (arr != null) java.util.Arrays.fill(arr, (byte) id);
                }
            } catch (Throwable t) { /* biome array zerado nao derruba */ }
            chunk.func_76603_b();
            return chunk;
        }

        private void gerarColuna(ChunkPrimer primer, int x, int z, int wx, int wz) {
            // Plataforma de chegada garantida na origem (pouso/desmontar).
            if (Math.abs(wx) <= 4 && Math.abs(wz) <= 4) {
                primer.func_177855_a(x, Y_ANEIS, z, DependenciasMod.anelGelo.func_176223_P());
                if (Math.abs(wx) == 4 || Math.abs(wz) == 4) {
                    primer.func_177855_a(x, Y_ANEIS - 1, z, DependenciasMod.anelRocha.func_176223_P());
                }
                return;
            }

            double dx = wx - SATURNO_CX;
            double dz = wz - SATURNO_CZ;
            double r = Math.sqrt(dx * dx + dz * dz) / ESCALA;
            if (r < D_INICIO || (r > F_CENTRO + 10.0D && r < G_INICIO) || r > G_FIM) {
                return;
            }

            double angulo = Math.atan2(dz, dx);

            // Estrias concentricas multi-frequencia (ringlets finos reais da Cassini)
            double ringlet = Math.sin(r * 0.92D) * 0.40D
                    + Math.sin(r * 0.28D + 1.3D) * 0.30D
                    + Math.sin(r * 2.25D + 0.7D) * 0.18D
                    + Math.sin(r * 5.40D + 2.1D) * 0.12D;
            double ringlet01 = ringlet * 0.5D + 0.5D;

            // Ruido coerente 2D para aglomerados de gelo e poeira (sem chiado solto)
            double grumo = fbm(wx * 0.085D, wz * 0.085D);

            double densidade = 0.0D;
            double chanceRocha = 0.02D;
            boolean podeMatacao = false;
            boolean bordaVertical = false;

            if (r < C_INICIO) {
                // Anel D: tenue e poeirento
                densidade = 0.035D + ringlet01 * 0.030D;
                chanceRocha = 0.14D;
            } else if (r < B_INICIO) {
                // Anel C ("Crepe Ring"): translucido e mais rico em poeira/silicatos
                if (r >= COLOMBO_INICIO && r <= COLOMBO_FIM) {
                    // Colombo Gap + Titan Ringlet excentrico
                    double rTitan = TITAN_RINGLET_R + Math.cos(angulo - 0.8D) * 0.4D;
                    if (Math.abs(r - rTitan) <= 0.45D) {
                        densidade = 0.40D;
                        chanceRocha = 0.06D;
                    } else {
                        densidade = 0.010D;
                        chanceRocha = 0.18D;
                    }
                } else if (r >= MAXWELL_INICIO && r <= MAXWELL_FIM) {
                    // Maxwell Gap + Maxwell Ringlet excentrico
                    double rMax = MAXWELL_RINGLET_R + Math.cos(angulo + 0.5D) * 0.6D;
                    if (Math.abs(r - rMax) <= 0.50D) {
                        densidade = 0.46D;
                        chanceRocha = 0.05D;
                    } else {
                        densidade = 0.010D;
                        chanceRocha = 0.18D;
                    }
                } else {
                    densidade = 0.16D + ringlet01 * 0.13D;
                    chanceRocha = 0.24D;
                }
            } else if (r < CASSINI_INICIO) {
                // Anel B: o mais denso, brilhante e ~98.8% gelo puro
                double corpoB = 0.68D + 0.16D * Math.sin((r - B_INICIO) * 0.038D);
                // Raios radiais sutis ("spokes") observados pela Voyager/Cassini
                double spoke = 0.0D;
                if (r > 1040.0D && r < 1150.0D) {
                    spoke = Math.max(0.0D, Math.sin(angulo * 42.0D) - 0.55D) * 0.10D;
                }
                densidade = corpoB + (ringlet01 - 0.5D) * 0.24D - spoke;
                chanceRocha = 0.012D;
                podeMatacao = true;
                if (r >= B_BORDA_ESPIRAS) {
                    bordaVertical = true; // picos verticais reais na borda da Cassini
                }
            } else if (r < A_INICIO) {
                // Divisao de Cassini: nao totalmente vazia — Huygens Gap/Ringlet + poeira sutil
                if (r < HUYGENS_FIM) {
                    double rHuy = HUYGENS_RINGLET_R + Math.cos(angulo + 1.2D) * 0.45D;
                    if (Math.abs(r - rHuy) <= 0.55D) {
                        densidade = 0.48D;
                        chanceRocha = 0.03D;
                    } else {
                        densidade = 0.008D;
                        chanceRocha = 0.10D;
                    }
                } else {
                    double faixaCassini = 0.5D + 0.5D * Math.sin((r - HUYGENS_FIM) * 0.55D);
                    densidade = 0.015D + faixaCassini * 0.045D;
                    chanceRocha = 0.09D;
                }
            } else if (r <= A_FIM) {
                // Anel A com ondas gravitacionais de Pan (Encke) e Daphnis (Keeler)
                double ondaPan = Math.sin(angulo * 160.0D + r * 0.8D) * 0.35D;
                double eIn = ENCKE_INICIO + ondaPan;
                double eOut = ENCKE_FIM + ondaPan;
                double ondaDaphnis = Math.sin(angulo * 220.0D) * 0.18D;

                if (r >= eIn && r <= eOut) {
                    // Encke Gap + fino Pan Ringlet central
                    double rPan = (eIn + eOut) * 0.5D;
                    if (Math.abs(r - rPan) <= 0.25D) {
                        densidade = 0.22D;
                        chanceRocha = 0.04D;
                    } else {
                        densidade = 0.006D;
                        chanceRocha = 0.06D;
                    }
                } else if (r >= KEELER_INICIO + ondaDaphnis && r <= KEELER_FIM + ondaDaphnis) {
                    densidade = 0.005D;
                    chanceRocha = 0.05D;
                } else {
                    densidade = 0.50D + (ringlet01 - 0.5D) * 0.22D;
                    chanceRocha = 0.020D;
                    podeMatacao = true;
                }
            } else if (r >= F_CENTRO - 8.0D && r <= F_CENTRO + 8.0D) {
                // Anel F: dois fios trancados com nozinhos densos (Prometheus e Pandora)
                double core = F_CENTRO
                        + Math.sin(angulo * 65.0D) * 2.0D
                        + Math.sin(angulo * 130.0D + 1.1D) * 0.9D;
                double strand = F_CENTRO + Math.cos(angulo * 58.0D - 0.7D) * 3.2D;
                double dF = Math.min(Math.abs(r - core), Math.abs(r - strand) * 1.45D);
                if (dF > 2.4D) {
                    return;
                }
                double nozinho = 0.5D + 0.5D * Math.sin(angulo * 28.0D + 0.4D);
                densidade = Math.max(0.0D, (0.58D + 0.28D * nozinho) - dF * 0.25D);
                chanceRocha = 0.04D;
                podeMatacao = true;
            } else if (r >= G_INICIO && r <= G_FIM) {
                // Anel G externo: poeira bem esparsa
                densidade = 0.012D + 0.008D * ringlet01;
                chanceRocha = 0.20D;
            } else {
                return;
            }

            long h = hash(wx, wz);
            double micro = (h & 0xFFFFFFL) / (double) 0xFFFFFFL;

            // Aglomerado coerente (72%) + variacao fina (28%)
            double limiar = grumo * 0.72D + micro * 0.28D;
            if (limiar > densidade) {
                return;
            }

            boolean rocha = ((h >> 24) & 0xFFL) < (long) (chanceRocha * 256.0D);
            Block bloco = rocha ? DependenciasMod.anelRocha : DependenciasMod.anelGelo;

            // Plano extremamente fino (como os aneis reais de 10-30 m)
            int ondula = (int) Math.round((noise2D(wx * 0.045D + 17.3D, wz * 0.045D - 9.1D) - 0.5D) * 2.0D);
            int base = Y_ANEIS + ondula;
            int espessura = 1;

            if (densidade >= 0.45D && grumo > 0.58D) {
                espessura = 2;
            }
            if (podeMatacao && grumo > 0.79D && micro < 0.35D) {
                espessura = 3 + (int) ((h >> 32) & 1L); // raro moonlet/iceberg
                base -= 1;
            }
            if (bordaVertical && grumo > 0.60D && micro < 0.55D) {
                int altura = 3 + (int) ((h >> 33) & 0x3L); // 3..6 blocos na borda do Anel B
                base = Y_ANEIS - (altura / 2);
                espessura = altura;
            }

            for (int i = 0; i < espessura; i++) {
                int y = base + i;
                if (y >= 1 && y <= 255) {
                    primer.func_177855_a(x, y, z, bloco.func_176223_P());
                }
            }

            // Raros fragmentos soltos acima/abaixo do plano principal
            if (densidade >= 0.20D && ((h >> 48) & 0xFFL) < 3L) {
                int dy = ((h >> 56) & 1L) == 0L ? (3 + (int) ((h >> 57) & 1L)) : -(3 + (int) ((h >> 57) & 1L));
                int y = Y_ANEIS + dy;
                if (y >= 1 && y <= 255) {
                    primer.func_177855_a(x, y, z, DependenciasMod.anelGelo.func_176223_P());
                }
            }
        }

        private static double fbm(double x, double z) {
            return noise2D(x, z) * 0.60D
                    + noise2D(x * 2.1D + 31.7D, z * 2.1D - 14.3D) * 0.28D
                    + noise2D(x * 4.3D - 11.2D, z * 4.3D + 27.9D) * 0.12D;
        }

        private static double noise2D(double x, double z) {
            int ix = (int) Math.floor(x);
            int iz = (int) Math.floor(z);
            double fx = x - ix;
            double fz = z - iz;
            double u = fx * fx * (3.0D - 2.0D * fx);
            double v = fz * fz * (3.0D - 2.0D * fz);

            double n00 = hash01(ix, iz);
            double n10 = hash01(ix + 1, iz);
            double n01 = hash01(ix, iz + 1);
            double n11 = hash01(ix + 1, iz + 1);

            double nx0 = n00 + (n10 - n00) * u;
            double nx1 = n01 + (n11 - n01) * u;
            return nx0 + (nx1 - nx0) * v;
        }

        private static double hash01(int x, int z) {
            return (hash(x, z) & 0xFFFFFFL) / (double) 0xFFFFFFL;
        }

        private static long hash(int x, int z) {
            long h = (x * 341873128712L) ^ (z * 132897987541L) ^ 0x5DEECE66DL;
            h ^= h >>> 33; h *= 0xff51afd7ed558ccdL;
            h ^= h >>> 33; h *= 0xc4ceb9fe1a85ec53L;
            h ^= h >>> 33;
            return h;
        }

        public void func_185931_b(int x, int z) { }
        public boolean func_185933_a(Chunk c, int x, int z) { return false; }
        public List<Biome.SpawnListEntry> func_177458_a(EnumCreatureType t, BlockPos p) {
            return Collections.emptyList();
        }
        public void func_180514_a(Chunk c, int x, int z) { }
        public boolean func_193414_a(World w, String n, BlockPos p) { return false; }
        public BlockPos func_180513_a(World w, String n, BlockPos p, boolean b) { return null; }
    }

    // ---------- teleporte (foguete do mapa celeste) ----------

    public static class TeleportAneisSaturno implements ITeleportType {
        public boolean useParachute() { return false; }
        public Vector3 getPlayerSpawnLocation(WorldServer w, EntityPlayerMP p) {
            return new Vector3(0.5D, Y_ANEIS + 2.0D, 0.5D);
        }
        public Vector3 getEntitySpawnLocation(WorldServer w, Entity e) {
            return new Vector3(0.5D, Y_ANEIS + 2.0D, 0.5D);
        }
        public Vector3 getParaChestSpawnLocation(WorldServer w, EntityPlayerMP p, Random r) {
            return new Vector3(2.5D, Y_ANEIS + 1.0D, 2.5D);
        }
        public void onSpaceDimensionChanged(World w, EntityPlayerMP p, boolean b) { }
        public void setupAdventureSpawn(EntityPlayerMP p) { }
    }
}