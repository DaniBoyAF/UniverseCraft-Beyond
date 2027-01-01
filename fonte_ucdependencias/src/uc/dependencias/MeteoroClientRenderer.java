package uc.dependencias;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.lwjgl.opengl.GL11;

/**
 * Renderizacao 3D procedural dos meteoros (zero texturas externas):
 * - mini..catastrofico: bola de fogo diagonal com rocha 3D e cauda.
 * - dinossauro / colossal: escala aparente REAL (12 km / 18 km) em 3 fases:
 *   1) estrela com raios em cruz crescendo por perspectiva forçada
 *      (4.200 km -> 68 km) ate revelar a montanha rochosa no espaco;
 *   2) entrada hipersonica acelerada rasgando o ceu com plasma;
 *   3) whiteout cegante cobrindo 100% da tela na hora do impacto,
 *      esfriando para ambar ja revelando a pluma e o inverno de impacto.
 */
@SideOnly(Side.CLIENT)
@Mod.EventBusSubscriber(modid = "ucdependencias", value = Side.CLIENT)
public class MeteoroClientRenderer {

    // 48 blocos fica dentro do far plane mesmo com render distance baixa (4 chunks)
    private static final double DIST_CEU = 48.0D;
    private static final double DIST_MAX_CLIP = 110.0D;
    private static final List<MeteoroVisual> ATIVOS = new ArrayList<MeteoroVisual>();

    private static long invernoInicioMs = 0L;
    private static long invernoDuracaoMs = 0L;
    private static int invernoTier = 0;

    private static final double[][] BRASAS = new double[70][3];
    static {
        Random rng = new Random(65000000L);
        for (int i = 0; i < BRASAS.length; i++) {
            BRASAS[i][0] = (rng.nextDouble() - 0.5D) * 26.0D;
            BRASAS[i][1] = rng.nextDouble() * 14.0D;
            BRASAS[i][2] = (rng.nextDouble() - 0.5D) * 26.0D;
        }
    }

    private static class MeteoroVisual {
        final int dim;
        final int tier;
        final double x0, y0, z0;
        final double x1, y1, z1;
        final int raioCratera;
        final float raioRocha;
        final long inicioMs;
        final long duracaoMs;
        final long plumaMs;
        final long seed;
        boolean invernoAtivado = false;

        MeteoroVisual(PacketMeteoro p) {
            this.dim = p.dim;
            this.tier = p.tier;
            this.x0 = p.x0; this.y0 = p.y0; this.z0 = p.z0;
            this.x1 = p.x1; this.y1 = p.y1; this.z1 = p.z1;
            this.raioCratera = p.raioCratera;
            this.raioRocha = p.raioRocha;
            this.inicioMs = System.currentTimeMillis();
            this.duracaoMs = Math.max(500L, p.duracaoMs);
            this.plumaMs = 15000L + p.tier * 20000L;
            this.seed = p.seed;
        }
    }

    public static void receberPacote(PacketMeteoro pkt) {
        if (pkt == null) {
            return;
        }
        synchronized (ATIVOS) {
            if (pkt.modo == PacketMeteoro.MODO_LIMPAR) {
                invernoDuracaoMs = 0L;
                ATIVOS.clear();
                return;
            }
            ATIVOS.add(new MeteoroVisual(pkt));
        }
    }

    @SubscribeEvent
    public static void onRenderWorldLast(RenderWorldLastEvent event) {
        long agora = System.currentTimeMillis();
        boolean temInverno = invernoDuracaoMs > 0L && (agora - invernoInicioMs) < invernoDuracaoMs;
        synchronized (ATIVOS) {
            if (ATIVOS.isEmpty() && !temInverno) {
                return;
            }
        }

        try {
            Object player = obterPlayer();
            if (player == null) {
                return;
            }
            float pt = event.getPartialTicks();
            double camX = lerDouble(player, "field_70142_S") + (lerDouble(player, "field_70165_t") - lerDouble(player, "field_70142_S")) * pt;
            double camY = lerDouble(player, "field_70137_T") + (lerDouble(player, "field_70163_u") - lerDouble(player, "field_70137_T")) * pt;
            double camZ = lerDouble(player, "field_70136_U") + (lerDouble(player, "field_70161_v") - lerDouble(player, "field_70136_U")) * pt;
            int dimPlayer = lerDimPlayer(player);

            // Acumula o flash whiteout maximo para desenhar por cima de tudo no final
            float flashAlpha = 0.0F;
            float flashR = 1.0F, flashG = 0.99F, flashB = 0.94F;

            GlStateManager.func_179094_E(); // pushMatrix
            GlStateManager.func_179090_x(); // disableTexture2D
            GlStateManager.func_179140_f(); // disableLighting
            GlStateManager.func_179118_c(); // disableAlpha
            GlStateManager.func_179106_n(); // disableFog
            GlStateManager.func_179132_a(false); // depthMask(false)
            GlStateManager.func_179147_l(); // enableBlend
            GlStateManager.func_179112_b(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
            GlStateManager.func_179129_p(); // disableCull
            GlStateManager.func_179103_j(GL11.GL_SMOOTH); // shadeModel

            Tessellator tess = Tessellator.func_178181_a();
            BufferBuilder buf = tess.func_178180_c();

            synchronized (ATIVOS) {
                Iterator<MeteoroVisual> it = ATIVOS.iterator();
                while (it.hasNext()) {
                    MeteoroVisual m = it.next();
                    long dt = agora - m.inicioMs;
                    if (dt > m.duracaoMs + m.plumaMs) {
                        it.remove();
                        continue;
                    }
                    if (m.dim != dimPlayer) {
                        continue;
                    }
                    if (dt < m.duracaoMs) {
                        double frac = (double) dt / (double) m.duracaoMs;
                        if (m.tier >= MeteoroManager.TIER_DINOSSAURO) {
                            float fPre = renderCinematico(tess, buf, m, frac, camX, camY, camZ, dt);
                            if (fPre > flashAlpha) {
                                flashAlpha = fPre;
                                flashR = 1.0F;
                                flashG = 0.98F;
                                flashB = 0.92F;
                            }
                        } else {
                            renderEmQueda(tess, buf, m, frac, camX, camY, camZ, dt);
                        }
                    } else {
                        long pos = dt - m.duracaoMs;
                        if (!m.invernoAtivado && m.tier >= MeteoroManager.TIER_CATASTROFICO) {
                            m.invernoAtivado = true;
                            invernoInicioMs = m.inicioMs + m.duracaoMs;
                            invernoTier = m.tier;
                            invernoDuracaoMs = (m.tier == MeteoroManager.TIER_COLOSSAL) ? 240000L
                                    : (m.tier == MeteoroManager.TIER_DINOSSAURO ? 120000L : 45000L);
                        }
                        renderImpacto(tess, buf, m, pos, camX, camY, camZ);

                        if (m.tier >= MeteoroManager.TIER_DINOSSAURO) {
                            long holdMs = (m.tier >= MeteoroManager.TIER_COLOSSAL) ? 1100L : 850L;
                            long fadeMs = (m.tier >= MeteoroManager.TIER_COLOSSAL) ? 5200L : 4000L;
                            if (pos < holdMs) {
                                flashAlpha = 1.0F;
                                flashR = 1.0F; flashG = 0.99F; flashB = 0.95F;
                            } else if (pos < holdMs + fadeMs) {
                                double u = (double) (pos - holdMs) / (double) fadeMs;
                                float fPos = (float) Math.pow(1.0D - u, 1.55D);
                                if (fPos > flashAlpha) {
                                    flashAlpha = fPos;
                                    // Esfria do branco puro para ambar-dourado enquanto a visao volta
                                    flashR = 1.0F;
                                    flashG = (float) (0.99D - u * 0.27D);
                                    flashB = (float) (0.95D - u * 0.60D);
                                }
                            }
                        }
                    }
                }
            }

            if (invernoDuracaoMs > 0L && (agora - invernoInicioMs) < invernoDuracaoMs) {
                double fInv = 1.0D - (double) (agora - invernoInicioMs) / (double) invernoDuracaoMs;
                renderInvernoImpacto(tess, buf, fInv, agora, invernoTier);
            }

            if (flashAlpha > 0.005F) {
                renderTelaCheia(tess, buf, flashR, flashG, flashB, flashAlpha);
            }

            GlStateManager.func_179103_j(GL11.GL_FLAT);
            GlStateManager.func_179089_o(); // enableCull
            GlStateManager.func_179084_k(); // disableBlend
            GlStateManager.func_179126_j(); // enableDepth
            GlStateManager.func_179132_a(true); // depthMask(true)
            GlStateManager.func_179127_m(); // enableFog
            GlStateManager.func_179141_d(); // enableAlpha
            GlStateManager.func_179145_e(); // enableLighting
            GlStateManager.func_179098_w(); // enableTexture2D
            GlStateManager.func_179131_c(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.func_179121_F(); // popMatrix
        } catch (Throwable t) { }
    }

    /**
     * Aproximacao realista em 3 fases para dinossauro (12 km) e colossal (18 km).
     * Retorna a intensidade (0..1) do whiteout que sobe nos instantes finais.
     */
    private static float renderCinematico(Tessellator tess, BufferBuilder buf,
            MeteoroVisual m, double frac, double camX, double camY, double camZ, long dt) {
        // Direcao radiante de onde o asteroide vem no espaco (garante >= 35 graus acima do horizonte)
        double rx = m.x0 - m.x1;
        double ry = Math.max(0.0D, m.y0 - m.y1);
        double rz = m.z0 - m.z1;
        double rLen = Math.sqrt(rx * rx + ry * ry + rz * rz);
        if (rLen < 0.001D) { rx = 0.60D; ry = 0.72D; rz = 0.35D; rLen = 1.0D; }
        rx /= rLen; ry /= rLen; rz /= rLen;
        if (ry < 0.58D) {
            double hLen = Math.sqrt(rx * rx + rz * rz);
            double alvoH = Math.sqrt(1.0D - 0.58D * 0.58D);
            if (hLen < 0.001D) { rx = alvoH; rz = 0.0D; }
            else { rx = (rx / hLen) * alvoH; rz = (rz / hLen) * alvoH; }
            ry = 0.58D;
        }

        // Direcao real do ponto de impacto relativo a camera
        double ix = m.x1 - camX;
        double iy = m.y1 - camY;
        double iz = m.z1 - camZ;
        double iLen = Math.sqrt(ix * ix + iy * iy + iz * iz);
        if (iLen < 0.001D) { ix = -rx; iy = -0.85D; iz = -rz; iLen = 1.0D; }
        ix /= iLen; iy /= iLen; iz /= iLen;

        // Raio fisico real em km (Chicxulub = 6 km raio / 12 km larg; colossal = 9 km raio)
        double raioKm = (m.tier >= MeteoroManager.TIER_COLOSSAL) ? 9.0D : 6.0D;

        double dirVisX, dirVisY, dirVisZ;
        double distKm;
        double calor = 0.0D; // 0 = frio no espaco, 1 = plasma incandescente
        double picoEstrela = 0.0D;
        double tremor = 0.0D;

        if (frac < 0.68D) {
            // FASE 1: Estrela nova crescendo devagar no ceu -> rocha gigante
            double u = frac / 0.68D;
            distKm = 68.0D + (4200.0D - 68.0D) * Math.pow(1.0D - u, 2.0D);
            // Leve deriva inicial ja apontando para a direcao da queda
            double[] d = slerpDir(rx, ry, rz, ix, iy, iz, u * u * 0.10D);
            dirVisX = d[0]; dirVisY = d[1]; dirVisZ = d[2];
            // Raios de estrela brilham forte no inicio e somem quando a rocha resolve
            picoEstrela = Math.max(0.0D, 1.0D - u * 1.45D);
            // Leve aquecimento nas bordas nos ultimos instantes da Fase 1
            if (u > 0.80D) {
                calor = ((u - 0.80D) / 0.20D) * 0.28D;
            }
        } else {
            // FASE 2: Entrada hipersonica rasgando o ceu cada vez mais rapido
            double s = (frac - 0.68D) / 0.32D;
            double sCurva = Math.pow(s, 2.4D);
            double[] d = slerpDir(rx, ry, rz, ix, iy, iz, 0.10D + sCurva * 0.90D);
            dirVisX = d[0]; dirVisY = d[1]; dirVisZ = d[2];
            distKm = 68.0D - sCurva * 58.0D; // 68 km -> 10 km
            calor = Math.min(1.0D, 0.28D + Math.pow(s, 0.72D) * 0.72D);
            if (s > 0.35D) {
                tremor = ((s - 0.35D) / 0.65D) * ((s - 0.35D) / 0.65D) * 1.1D;
            }
        }

        // Diametro angular real projetado na esfera do ceu (teto 20.0 evita cortar na camera)
        double rVis = DIST_CEU * (raioKm / Math.max(1.0D, distKm));
        if (rVis < 0.09D) rVis = 0.09D;
        if (rVis > 20.0D) rVis = 20.0D;

        double px = dirVisX * DIST_CEU;
        double py = dirVisY * DIST_CEU;
        double pz = dirVisZ * DIST_CEU;
        if (tremor > 0.0D) {
            px += Math.sin(dt * 0.091D) * tremor;
            py += Math.cos(dt * 0.113D) * tremor;
            pz += Math.sin(dt * 0.077D) * tremor;
        }

        double[] camBase = baseOrtogonal(-dirVisX, -dirVisY, -dirVisZ);

        // 1) Rastro gigante de plasma rasgando o ceu na Fase 2 (aponta de volta ao radiante)
        if (calor > 0.28D) {
            double fCauda = Math.min(1.0D, (calor - 0.28D) / 0.72D);
            double compCauda = 10.0D + fCauda * 42.0D;
            double[] rBase = baseOrtogonal(rx, ry, rz);
            int segs = 10;
            for (int i = 0; i < segs; i++) {
                double t0 = (double) i / segs;
                double t1 = (double) (i + 1) / segs;
                double cx0 = px + rx * (compCauda * t0);
                double cy0 = py + ry * (compCauda * t0);
                double cz0 = pz + rz * (compCauda * t0);
                double cx1 = px + rx * (compCauda * t1);
                double cy1 = py + ry * (compCauda * t1);
                double cz1 = pz + rz * (compCauda * t1);
                double w0 = rVis * (0.95D + t0 * 1.4D);
                double w1 = rVis * (0.95D + t1 * 1.4D);
                if (w0 > 18.0D) w0 = 18.0D;
                if (w1 > 18.0D) w1 = 18.0D;

                float r = 1.0F;
                float g = (float) Math.max(0.24D, 0.92D - t0 * 0.65D);
                float b = (float) Math.max(0.14D, 0.70D - t0 * 0.56D);
                float a0 = (float) ((1.0D - t0) * fCauda * 0.72D);
                float a1 = (float) ((1.0D - t1) * fCauda * 0.72D);

                GlStateManager.func_179112_b(GL11.GL_SRC_ALPHA, t0 < 0.55D ? GL11.GL_ONE : GL11.GL_ONE_MINUS_SRC_ALPHA);
                buf.func_181668_a(GL11.GL_QUADS, DefaultVertexFormats.field_181706_f);
                emitirFitaCauda(buf, cx0, cy0, cz0, cx1, cy1, cz1, rBase[0], rBase[1], rBase[2], w0, w1, r, g, b, a0, a1);
                emitirFitaCauda(buf, cx0, cy0, cz0, cx1, cy1, cz1, rBase[3], rBase[4], rBase[5], w0, w1, r, g, b, a0, a1);
                tess.func_78381_a();
            }
        }

        // 2) Brilho de estrela (Fase 1) ou coma de plasma (Fase 2)
        GlStateManager.func_179112_b(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
        if (picoEstrela > 0.01D) {
            float aEst = (float) (0.78D * picoEstrela);
            desenharHalo(tess, buf, px, py, pz, camBase, 0.9D + (1.0D - picoEstrela) * 1.4D, 0.92F, 0.95F, 1.0F, aEst);
            double compSpike = 2.4D + 1.8D * picoEstrela;
            desenharCruzEstrela(tess, buf, px, py, pz, camBase, compSpike, 0.14D, 0.96F, 0.98F, 1.0F, (float) (0.85D * picoEstrela));
        }
        if (calor > 0.05D) {
            desenharHalo(tess, buf, px, py, pz, camBase, rVis * (1.85D + calor * 1.45D),
                    1.0F, (float) (0.72D - (1.0D - calor) * 0.12D), (float) (0.28D + calor * 0.35D),
                    (float) (0.25D + calor * 0.58D));
            desenharHalo(tess, buf, px, py, pz, camBase, rVis * 1.45D,
                    1.0F, 0.96F, 0.80F, (float) (calor * 0.85D));
        }

        // 3) Rocha 3D irregular em rotacao (iluminada pelo Sol na Fase 1, incandescente na Fase 2)
        GlStateManager.func_179112_b(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        double rot = dt * 0.00055D;
        double cosR = Math.cos(rot), sinR = Math.sin(rot);
        int lats = 10, lons = 16;
        // Direcao do avanco para incandescer o nariz da rocha
        double avX = -rx, avY = -ry, avZ = -rz;
        buf.func_181668_a(GL11.GL_QUADS, DefaultVertexFormats.field_181706_f);
        for (int i = 0; i < lats; i++) {
            double la0 = -Math.PI * 0.5D + Math.PI * ((double) i / lats);
            double la1 = -Math.PI * 0.5D + Math.PI * ((double) (i + 1) / lats);
            for (int j = 0; j < lons; j++) {
                double lo0 = Math.PI * 2.0D * ((double) j / lons);
                double lo1 = Math.PI * 2.0D * ((double) (j + 1) / lons);
                emitirVerticeRochaReal(buf, px, py, pz, rVis, avX, avY, avZ, cosR, sinR, m.seed, calor, picoEstrela, la0, lo0);
                emitirVerticeRochaReal(buf, px, py, pz, rVis, avX, avY, avZ, cosR, sinR, m.seed, calor, picoEstrela, la0, lo1);
                emitirVerticeRochaReal(buf, px, py, pz, rVis, avX, avY, avZ, cosR, sinR, m.seed, calor, picoEstrela, la1, lo1);
                emitirVerticeRochaReal(buf, px, py, pz, rVis, avX, avY, avZ, cosR, sinR, m.seed, calor, picoEstrela, la1, lo0);
            }
        }
        tess.func_78381_a();

        // 4) Rampa rapida para branco puro (whiteout) nos ultimos 6% antes do impacto
        if (frac > 0.94D) {
            double f = (frac - 0.94D) / 0.06D;
            return (float) (f * f * (3.0D - 2.0D * f));
        }
        return 0.0F;
    }

    private static void emitirVerticeRochaReal(BufferBuilder buf,
            double px, double py, double pz, double raio,
            double avX, double avY, double avZ, double cosR, double sinR,
            long seed, double calor, double picoEstrela, double lat, double lon) {
        double cl = Math.cos(lat), sl = Math.sin(lat);
        double bx = cl * Math.cos(lon), by = sl, bz = cl * Math.sin(lon);
        double nx = bx * cosR - bz * sinR;
        double ny = by;
        double nz = bx * sinR + bz * cosR;
        double irreg = 0.84D + 0.19D * Math.sin(bx * 5.0D + seed * 0.01D) * Math.cos(by * 4.0D - bz * 3.0D);
        double rr = raio * irreg;

        // Luz solar lateral (cria crescente de rocha no espaco como asteroide real)
        double solDot = Math.max(0.0D, nx * 0.62D + ny * 0.56D + nz * 0.55D);
        double baseR = 0.12D + solDot * 0.52D + picoEstrela * 0.65D;
        double baseG = 0.11D + solDot * 0.48D + picoEstrela * 0.68D;
        double baseB = 0.10D + solDot * 0.44D + picoEstrela * 0.72D;

        // Aquecimento atmosferico no nariz voltado para o avanco
        double frente = Math.max(0.0D, nx * avX + ny * avY + nz * avZ);
        double plasma = calor * (0.35D + 0.85D * Math.pow(frente, 0.9D));

        float r = (float) Math.min(1.0D, baseR + plasma * 1.15D);
        float g = (float) Math.min(1.0D, baseG + plasma * 0.92D);
        float b = (float) Math.min(1.0D, baseB + plasma * 0.68D);

        buf.func_181662_b(px + nx * rr, py + ny * rr, pz + nz * rr)
                .func_181666_a(r, g, b, 1.0F).func_181675_d();
    }

    private static void desenharCruzEstrela(Tessellator tess, BufferBuilder buf,
            double cx, double cy, double cz, double[] base,
            double comp, double larg, float r, float g, float b, float alpha) {
        buf.func_181668_a(GL11.GL_TRIANGLES, DefaultVertexFormats.field_181706_f);
        desenharRaioEstrela(buf, cx, cy, cz, base[0], base[1], base[2], base[3], base[4], base[5], comp, larg, r, g, b, alpha);
        desenharRaioEstrela(buf, cx, cy, cz, -base[0], -base[1], -base[2], base[3], base[4], base[5], comp, larg, r, g, b, alpha);
        desenharRaioEstrela(buf, cx, cy, cz, base[3], base[4], base[5], base[0], base[1], base[2], comp * 0.82D, larg, r, g, b, alpha);
        desenharRaioEstrela(buf, cx, cy, cz, -base[3], -base[4], -base[5], base[0], base[1], base[2], comp * 0.82D, larg, r, g, b, alpha);
        tess.func_78381_a();
    }

    private static void desenharRaioEstrela(BufferBuilder buf,
            double cx, double cy, double cz,
            double ax, double ay, double az, double px, double py, double pz,
            double comp, double larg, float r, float g, float b, float alpha) {
        double tx = cx + ax * comp, ty = cy + ay * comp, tz = cz + az * comp;
        double lx = cx - px * larg, ly = cy - py * larg, lz = cz - pz * larg;
        double rx = cx + px * larg, ry = cy + py * larg, rz = cz + pz * larg;

        buf.func_181662_b(cx, cy, cz).func_181666_a(r, g, b, alpha).func_181675_d();
        buf.func_181662_b(lx, ly, lz).func_181666_a(r, g, b, 0.0F).func_181675_d();
        buf.func_181662_b(tx, ty, tz).func_181666_a(r, g, b, 0.0F).func_181675_d();

        buf.func_181662_b(cx, cy, cz).func_181666_a(r, g, b, alpha).func_181675_d();
        buf.func_181662_b(tx, ty, tz).func_181666_a(r, g, b, 0.0F).func_181675_d();
        buf.func_181662_b(rx, ry, rz).func_181666_a(r, g, b, 0.0F).func_181675_d();
    }

    private static void renderTelaCheia(Tessellator tess, BufferBuilder buf,
            float r, float g, float b, float a) {
        GlStateManager.func_179097_i(); // disableDepth
        GlStateManager.func_179112_b(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        double d = 4.0D;
        buf.func_181668_a(GL11.GL_QUADS, DefaultVertexFormats.field_181706_f);
        emitirCubo(buf, d, r, g, b, a);
        tess.func_78381_a();
        GlStateManager.func_179126_j(); // enableDepth
    }

    private static void emitirCubo(BufferBuilder buf, double d, float r, float g, float b, float a) {
        buf.func_181662_b(-d, -d, -d).func_181666_a(r, g, b, a).func_181675_d();
        buf.func_181662_b( d, -d, -d).func_181666_a(r, g, b, a).func_181675_d();
        buf.func_181662_b( d,  d, -d).func_181666_a(r, g, b, a).func_181675_d();
        buf.func_181662_b(-d,  d, -d).func_181666_a(r, g, b, a).func_181675_d();

        buf.func_181662_b( d, -d,  d).func_181666_a(r, g, b, a).func_181675_d();
        buf.func_181662_b(-d, -d,  d).func_181666_a(r, g, b, a).func_181675_d();
        buf.func_181662_b(-d,  d,  d).func_181666_a(r, g, b, a).func_181675_d();
        buf.func_181662_b( d,  d,  d).func_181666_a(r, g, b, a).func_181675_d();

        buf.func_181662_b(-d, -d,  d).func_181666_a(r, g, b, a).func_181675_d();
        buf.func_181662_b(-d, -d, -d).func_181666_a(r, g, b, a).func_181675_d();
        buf.func_181662_b(-d,  d, -d).func_181666_a(r, g, b, a).func_181675_d();
        buf.func_181662_b(-d,  d,  d).func_181666_a(r, g, b, a).func_181675_d();

        buf.func_181662_b( d, -d, -d).func_181666_a(r, g, b, a).func_181675_d();
        buf.func_181662_b( d, -d,  d).func_181666_a(r, g, b, a).func_181675_d();
        buf.func_181662_b( d,  d,  d).func_181666_a(r, g, b, a).func_181675_d();
        buf.func_181662_b( d,  d, -d).func_181666_a(r, g, b, a).func_181675_d();

        buf.func_181662_b(-d,  d, -d).func_181666_a(r, g, b, a).func_181675_d();
        buf.func_181662_b( d,  d, -d).func_181666_a(r, g, b, a).func_181675_d();
        buf.func_181662_b( d,  d,  d).func_181666_a(r, g, b, a).func_181675_d();
        buf.func_181662_b(-d,  d,  d).func_181666_a(r, g, b, a).func_181675_d();

        buf.func_181662_b(-d, -d,  d).func_181666_a(r, g, b, a).func_181675_d();
        buf.func_181662_b( d, -d,  d).func_181666_a(r, g, b, a).func_181675_d();
        buf.func_181662_b( d, -d, -d).func_181666_a(r, g, b, a).func_181675_d();
        buf.func_181662_b(-d, -d, -d).func_181666_a(r, g, b, a).func_181675_d();
    }

    private static void renderEmQueda(Tessellator tess, BufferBuilder buf,
            MeteoroVisual m, double frac, double camX, double camY, double camZ, long dt) {
        double wx = m.x0 + (m.x1 - m.x0) * frac;
        double wy = m.y0 + (m.y1 - m.y0) * frac;
        double wz = m.z0 + (m.z1 - m.z0) * frac;

        double vx = m.x1 - m.x0;
        double vy = m.y1 - m.y0;
        double vz = m.z1 - m.z0;
        double vLen = Math.sqrt(vx * vx + vy * vy + vz * vz);
        if (vLen < 0.001D) vLen = 1.0D;
        double dirX = vx / vLen, dirY = vy / vLen, dirZ = vz / vLen;

        double dx = wx - camX, dy = wy - camY, dz = wz - camZ;
        double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
        double esc = (dist > DIST_MAX_CLIP) ? (DIST_MAX_CLIP / dist) : 1.0D;
        double px = dx * esc, py = dy * esc, pz = dz * esc;
        double rRocha = m.raioRocha * esc;

        double[] base = baseOrtogonal(dirX, dirY, dirZ);
        double compCauda = rRocha * (10.0D + m.tier * 2.5D);
        int segs = 10;
        for (int i = 0; i < segs; i++) {
            double t0 = (double) i / segs;
            double t1 = (double) (i + 1) / segs;
            double cx0 = px - dirX * (compCauda * t0);
            double cy0 = py - dirY * (compCauda * t0);
            double cz0 = pz - dirZ * (compCauda * t0);
            double cx1 = px - dirX * (compCauda * t1);
            double cy1 = py - dirY * (compCauda * t1);
            double cz1 = pz - dirZ * (compCauda * t1);
            double w0 = rRocha * (1.2D + t0 * 2.6D);
            double w1 = rRocha * (1.2D + t1 * 2.6D);

            float r = (float) (1.0D - t0 * 0.72D);
            float g = (float) Math.max(0.18D, 0.78D - t0 * 0.78D);
            float b = (float) Math.max(0.14D, 0.35D - t0 * 0.30D);
            float a0 = (float) ((1.0D - t0) * 0.72D);
            float a1 = (float) ((1.0D - t1) * 0.72D);

            GlStateManager.func_179112_b(GL11.GL_SRC_ALPHA, t0 < 0.45D ? GL11.GL_ONE : GL11.GL_ONE_MINUS_SRC_ALPHA);
            buf.func_181668_a(GL11.GL_QUADS, DefaultVertexFormats.field_181706_f);
            emitirFitaCauda(buf, cx0, cy0, cz0, cx1, cy1, cz1, base[0], base[1], base[2], w0, w1, r, g, b, a0, a1);
            emitirFitaCauda(buf, cx0, cy0, cz0, cx1, cy1, cz1, base[3], base[4], base[5], w0, w1, r, g, b, a0, a1);
            tess.func_78381_a();
        }

        GlStateManager.func_179112_b(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
        double[] camBase = baseOrtogonal(-px, -py, -pz);
        desenharHalo(tess, buf, px, py, pz, camBase, rRocha * 3.8D, 1.0F, 0.62F, 0.22F, 0.50F);
        desenharHalo(tess, buf, px, py, pz, camBase, rRocha * 1.9D, 1.0F, 0.94F, 0.72F, 0.80F);

        GlStateManager.func_179112_b(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        double rot = dt * 0.0018D;
        double cosR = Math.cos(rot), sinR = Math.sin(rot);
        int lats = 8, lons = 12;
        buf.func_181668_a(GL11.GL_QUADS, DefaultVertexFormats.field_181706_f);
        for (int i = 0; i < lats; i++) {
            double la0 = -Math.PI * 0.5D + Math.PI * ((double) i / lats);
            double la1 = -Math.PI * 0.5D + Math.PI * ((double) (i + 1) / lats);
            for (int j = 0; j < lons; j++) {
                double lo0 = Math.PI * 2.0D * ((double) j / lons);
                double lo1 = Math.PI * 2.0D * ((double) (j + 1) / lons);
                emitirVerticeRocha(buf, px, py, pz, rRocha, dirX, dirY, dirZ, cosR, sinR, m.seed, la0, lo0);
                emitirVerticeRocha(buf, px, py, pz, rRocha, dirX, dirY, dirZ, cosR, sinR, m.seed, la0, lo1);
                emitirVerticeRocha(buf, px, py, pz, rRocha, dirX, dirY, dirZ, cosR, sinR, m.seed, la1, lo1);
                emitirVerticeRocha(buf, px, py, pz, rRocha, dirX, dirY, dirZ, cosR, sinR, m.seed, la1, lo0);
            }
        }
        tess.func_78381_a();
    }

    private static void emitirFitaCauda(BufferBuilder buf,
            double x0, double y0, double z0, double x1, double y1, double z1,
            double ax, double ay, double az, double w0, double w1,
            float r, float g, float b, float a0, float a1) {
        buf.func_181662_b(x0 - ax * w0, y0 - ay * w0, z0 - az * w0).func_181666_a(r, g, b, a0).func_181675_d();
        buf.func_181662_b(x0 + ax * w0, y0 + ay * w0, z0 + az * w0).func_181666_a(r, g, b, a0).func_181675_d();
        buf.func_181662_b(x1 + ax * w1, y1 + ay * w1, z1 + az * w1).func_181666_a(r * 0.65F, g * 0.55F, b * 0.55F, a1).func_181675_d();
        buf.func_181662_b(x1 - ax * w1, y1 - ay * w1, z1 - az * w1).func_181666_a(r * 0.65F, g * 0.55F, b * 0.55F, a1).func_181675_d();
    }

    private static void emitirVerticeRocha(BufferBuilder buf,
            double px, double py, double pz, double raio,
            double dirX, double dirY, double dirZ, double cosR, double sinR,
            long seed, double lat, double lon) {
        double cl = Math.cos(lat), sl = Math.sin(lat);
        double bx = cl * Math.cos(lon), by = sl, bz = cl * Math.sin(lon);
        double nx = bx * cosR - bz * sinR;
        double ny = by;
        double nz = bx * sinR + bz * cosR;
        double irreg = 0.80D + 0.25D * Math.sin(bx * 5.0D + seed * 0.01D)
                * Math.cos(by * 4.0D - bz * 3.0D);
        double rr = raio * irreg;

        double quente = Math.max(0.0D, nx * dirX + ny * dirY + nz * dirZ);
        float r = (float) Math.min(1.0D, 0.20D + quente * 0.95D);
        float g = (float) Math.min(1.0D, 0.16D + Math.pow(quente, 1.4D) * 0.85D);
        float b = (float) Math.min(1.0D, 0.14D + Math.pow(quente, 2.8D) * 0.72D);
        buf.func_181662_b(px + nx * rr, py + ny * rr, pz + nz * rr)
                .func_181666_a(r, g, b, 1.0F).func_181675_d();
    }

    private static void renderImpacto(Tessellator tess, BufferBuilder buf,
            MeteoroVisual m, long posMs, double camX, double camY, double camZ) {
        double dx = m.x1 - camX, dy = m.y1 - camY, dz = m.z1 - camZ;
        double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
        double esc = (dist > DIST_MAX_CLIP) ? (DIST_MAX_CLIP / dist) : 1.0D;
        double px = dx * esc, py = dy * esc, pz = dz * esc;
        double[] camBase = baseOrtogonal(-px, -py, -pz);

        long flashDur = 1400L + m.tier * 450L;
        if (posMs < flashDur) {
            double f = 1.0D - (double) posMs / (double) flashDur;
            GlStateManager.func_179112_b(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
            double rFlash = (m.raioCratera * 0.9D + 16.0D) * esc * (0.4D + (1.0D - f) * 2.2D);
            desenharHalo(tess, buf, px, py, pz, camBase, rFlash, 1.0F, 0.95F, 0.78F, (float) (f * 0.85D));
        }

        long fogoDur = 4500L + m.tier * 2800L;
        if (posMs < fogoDur) {
            double t = (double) posMs / (double) fogoDur;
            double rDome = (m.raioCratera * 0.55D + 8.0D) * esc * (0.25D + Math.sqrt(t) * 1.15D);
            GlStateManager.func_179112_b(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
            desenharHalo(tess, buf, px, py + rDome * 0.28D, pz, camBase, rDome,
                    1.0F, (float) (0.62D - t * 0.35D), (float) (0.22D - t * 0.16D), (float) ((1.0D - t) * 0.72D));
        }

        double tPluma = (double) posMs / (double) m.plumaMs;
        if (tPluma < 1.0D) {
            double fade = 1.0D - tPluma * tPluma;
            double alt = (30.0D + m.tier * 45.0D) * esc * (0.15D + Math.sqrt(tPluma));
            double larg = (m.raioCratera * 0.25D + 6.0D) * esc * (0.5D + tPluma * 1.5D);
            GlStateManager.func_179112_b(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
            desenharHalo(tess, buf, px, py + alt * 0.5D, pz, camBase, larg * 0.85D,
                    0.26F, 0.20F, 0.17F, (float) (0.42D * fade));
            desenharHalo(tess, buf, px, py + alt, pz, camBase, larg * 1.85D,
                    0.22F, 0.18F, 0.16F, (float) (0.52D * fade));
        }
    }

    private static void renderInvernoImpacto(Tessellator tess, BufferBuilder buf,
            double fator, long agora, int tier) {
        double alphaBase = (tier >= MeteoroManager.TIER_COLOSSAL) ? 0.58D
                : (tier >= MeteoroManager.TIER_DINOSSAURO ? 0.44D : 0.22D);
        float a = (float) Math.min(0.62D, alphaBase * Math.min(1.0D, fator * 1.6D));
        float r = (tier >= MeteoroManager.TIER_COLOSSAL) ? 0.22F : 0.16F;
        float g = (tier >= MeteoroManager.TIER_COLOSSAL) ? 0.08F : 0.12F;
        float b = (tier >= MeteoroManager.TIER_COLOSSAL) ? 0.06F : 0.10F;

        GlStateManager.func_179097_i(); // disableDepth
        GlStateManager.func_179112_b(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        buf.func_181668_a(GL11.GL_QUADS, DefaultVertexFormats.field_181706_f);
        emitirCubo(buf, 6.0D, r, g, b, a);
        tess.func_78381_a();

        if (tier >= MeteoroManager.TIER_DINOSSAURO) {
            GlStateManager.func_179112_b(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
            double t = (agora % 10000L) / 1000.0D;
            buf.func_181668_a(GL11.GL_QUADS, DefaultVertexFormats.field_181706_f);
            for (int i = 0; i < BRASAS.length; i++) {
                double ex = BRASAS[i][0] + Math.sin(t * 0.8D + i) * 1.4D;
                double ey = ((BRASAS[i][1] - t * 1.2D) % 14.0D + 14.0D) % 14.0D - 4.0D;
                double ez = BRASAS[i][2] + Math.cos(t * 0.6D + i) * 1.4D;
                double sz = 0.08D;
                float ea = (float) (0.75D * Math.min(1.0D, fator * 1.5D));
                buf.func_181662_b(ex - sz, ey - sz, ez).func_181666_a(1.0F, 0.55F, 0.16F, ea).func_181675_d();
                buf.func_181662_b(ex + sz, ey - sz, ez).func_181666_a(1.0F, 0.55F, 0.16F, ea).func_181675_d();
                buf.func_181662_b(ex + sz, ey + sz, ez).func_181666_a(1.0F, 0.80F, 0.35F, ea).func_181675_d();
                buf.func_181662_b(ex - sz, ey + sz, ez).func_181666_a(1.0F, 0.80F, 0.35F, ea).func_181675_d();
            }
            tess.func_78381_a();
        }
        GlStateManager.func_179126_j(); // enableDepth
    }

    private static void desenharHalo(Tessellator tess, BufferBuilder buf,
            double cx, double cy, double cz, double[] base, double raio,
            float r, float g, float b, float alpha) {
        buf.func_181668_a(GL11.GL_TRIANGLE_FAN, DefaultVertexFormats.field_181706_f);
        buf.func_181662_b(cx, cy, cz).func_181666_a(r, g, b, alpha).func_181675_d();
        for (int i = 0; i <= 16; i++) {
            double ang = i * (Math.PI * 2.0D / 16.0D);
            double ca = Math.cos(ang) * raio;
            double sa = Math.sin(ang) * raio;
            buf.func_181662_b(
                    cx + base[0] * ca + base[3] * sa,
                    cy + base[1] * ca + base[4] * sa,
                    cz + base[2] * ca + base[5] * sa
            ).func_181666_a(r, g, b, 0.0F).func_181675_d();
        }
        tess.func_78381_a();
    }

    private static double[] slerpDir(double ax, double ay, double az,
            double bx, double by, double bz, double t) {
        double dot = Math.max(-0.999D, Math.min(0.999D, ax * bx + ay * by + az * bz));
        double theta = Math.acos(dot);
        double sinT = Math.sin(theta);
        double wa = (sinT > 1.0E-4D) ? (Math.sin((1.0D - t) * theta) / sinT) : (1.0D - t);
        double wb = (sinT > 1.0E-4D) ? (Math.sin(t * theta) / sinT) : t;
        double ox = ax * wa + bx * wb;
        double oy = ay * wa + by * wb;
        double oz = az * wa + bz * wb;
        double l = Math.sqrt(ox * ox + oy * oy + oz * oz);
        if (l > 1.0E-6D) { ox /= l; oy /= l; oz /= l; }
        return new double[] { ox, oy, oz };
    }

    private static double[] baseOrtogonal(double nx, double ny, double nz) {
        double len = Math.sqrt(nx * nx + ny * ny + nz * nz);
        if (len > 1.0E-6D) { nx /= len; ny /= len; nz /= len; }
        double ax = Math.abs(ny) < 0.95D ? 0.0D : 1.0D;
        double ay = Math.abs(ny) < 0.95D ? 1.0D : 0.0D;
        double az = 0.0D;
        double t1x = ay * nz - az * ny;
        double t1y = az * nx - ax * nz;
        double t1z = ax * ny - ay * nx;
        double l1 = Math.sqrt(t1x * t1x + t1y * t1y + t1z * t1z);
        if (l1 > 1.0E-6D) { t1x /= l1; t1y /= l1; t1z /= l1; }
        double t2x = ny * t1z - nz * t1y;
        double t2y = nz * t1x - nx * t1z;
        double t2z = nx * t1y - ny * t1x;
        return new double[] { t1x, t1y, t1z, t2x, t2y, t2z };
    }

    private static Object obterPlayer() {
        try {
            Class<?> mcCls = Class.forName("net.minecraft.client.Minecraft");
            Object mc = null;
            String[] nomes = { "func_71410_x", "getMinecraft" };
            for (int i = 0; i < nomes.length && mc == null; i++) {
                try {
                    Method m = mcCls.getMethod(nomes[i]);
                    mc = m.invoke(null);
                } catch (Throwable t) { }
            }
            if (mc == null) return null;
            return mcCls.getField("field_71439_g").get(mc);
        } catch (Throwable t) {
            return null;
        }
    }

    private static double lerDouble(Object obj, String nome) {
        try {
            Field f = obj.getClass().getField(nome);
            return f.getDouble(obj);
        } catch (Throwable t) {
            return 0.0D;
        }
    }

    private static int lerDimPlayer(Object player) {
        String[] campos = { "field_70170_p", "world" };
        for (int i = 0; i < campos.length; i++) {
            Class<?> c = player.getClass();
            while (c != null) {
                try {
                    Field f = c.getDeclaredField(campos[i]);
                    f.setAccessible(true);
                    Object w = f.get(player);
                    if (w != null) {
                        Field fp = w.getClass().getField("field_73011_w");
                        Object prov = fp.get(w);
                        Object dt = prov.getClass().getMethod("func_186058_p").invoke(prov);
                        return ((Number) dt.getClass().getMethod("func_186068_a").invoke(dt)).intValue();
                    }
                    return 0;
                } catch (NoSuchFieldException e) {
                    c = c.getSuperclass();
                } catch (Throwable t) {
                    return 0;
                }
            }
        }
        return 0;
    }
}