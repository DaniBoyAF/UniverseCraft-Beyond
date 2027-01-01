package uc.dependencias;

import java.util.Random;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraftforge.client.IRenderHandler;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.lwjgl.opengl.GL11;

/**
 * Ceu procedural realista dos Aneis de Saturno (dados NASA/Cassini):
 * - Saturno achatado nos polos (0.90204), faixas em creme/ocre, tempestades sutis,
 *   escurecimento de limbo e Hexagono Polar Norte (~78 N) com vortice escuro.
 * - Fase solar real (inclinacao axial 26,73 graus), Saturnshine no lado noturno
 *   e sombra dos aneis nas nuvens (com fendas luminosas de Cassini e Encke).
 * - Aneis D, C (Colombo/Maxwell), B, Huygens Ringlet, Cassini, A (Encke/Keeler),
 *   F e G nascendo exatamente no equador de Saturno, com sombra nitida do planeta.
 * - 6 luas reais (Mimas, Enceladus, Tethys, Dione, Rhea e Titan com halo laranja)
 *   com fase solar e oclusao atras/a frente de Saturno.
 */
@SideOnly(Side.CLIENT)
public class SkyRendererAneisSaturno extends IRenderHandler {

    // Distancias compactas para evitar corte pelo far plane em render distance baixa (4+)
    private static final double SKY_DIST = 36.0D;
    private static final double STAR_DIST = 60.0D;
    private static final double SUN_DIST = 56.0D;
    private static final double MOON_DIST = 52.0D;

    private static final int NUM_ESTRELAS = 900;
    private static final double[][] ESTRELAS = new double[NUM_ESTRELAS][7]; // x,y,z,sz,r,g,b

    // { raioInterno, raioExterno, r, g, b, alpha } alinhado ao SaturnRings (km / 100)
    private static final double[][] BANDAS_ANEL = {
        {  669.0,  745.1, 0.56, 0.52, 0.47, 0.08 }, // D
        {  745.1,  776.5, 0.54, 0.50, 0.44, 0.22 }, // C interno
        {  776.5,  780.0, 0.46, 0.44, 0.42, 0.04 }, // Colombo Gap
        {  780.0,  873.5, 0.61, 0.56, 0.49, 0.30 }, // C medio
        {  873.5,  876.5, 0.48, 0.45, 0.42, 0.05 }, // Maxwell Gap
        {  876.5,  920.0, 0.67, 0.61, 0.53, 0.36 }, // C externo
        {  920.0,  960.0, 0.85, 0.78, 0.65, 0.76 }, // B1
        {  960.0, 1008.0, 0.94, 0.88, 0.76, 0.92 }, // B2
        { 1008.0, 1052.0, 0.87, 0.80, 0.68, 0.84 }, // B3
        { 1052.0, 1102.0, 0.96, 0.91, 0.81, 0.95 }, // B4 (mais brilhante)
        { 1102.0, 1142.0, 0.91, 0.84, 0.72, 0.88 }, // B5
        { 1142.0, 1175.8, 0.84, 0.78, 0.68, 0.78 }, // B6 borda externa
        { 1175.8, 1177.8, 0.45, 0.44, 0.43, 0.03 }, // Huygens Gap interno
        { 1177.8, 1179.4, 0.80, 0.76, 0.68, 0.42 }, // Huygens Ringlet
        { 1179.4, 1221.7, 0.52, 0.49, 0.46, 0.07 }, // Divisao de Cassini
        { 1221.7, 1265.0, 0.80, 0.76, 0.69, 0.68 }, // A1
        { 1265.0, 1304.0, 0.86, 0.82, 0.74, 0.74 }, // A2
        { 1304.0, 1334.0, 0.79, 0.75, 0.69, 0.65 }, // A3
        { 1334.0, 1337.3, 0.45, 0.44, 0.44, 0.02 }, // Encke Gap
        { 1337.3, 1364.6, 0.81, 0.77, 0.71, 0.67 }, // A4
        { 1364.6, 1365.4, 0.44, 0.44, 0.44, 0.02 }, // Keeler Gap
        { 1365.4, 1367.75, 0.78, 0.74, 0.68, 0.58 }, // A borda externa
        { 1399.0, 1404.6, 0.78, 0.74, 0.67, 0.44 }, // F
        { 1660.0, 1750.0, 0.64, 0.61, 0.58, 0.06 }  // G (externo bem tenue)
    };

    // { orbita(km/100), raio(km/100), faseInicial(rad), velAngular, r, g, b, temHalo }
    private static final double[][] LUAS = {
        {  1855.4,  1.98, 0.45, 0.00018, 0.76, 0.76, 0.78, 0.0 }, // Mimas
        {  2380.2,  2.52, 1.35, 0.00013, 0.94, 0.96, 1.00, 0.0 }, // Enceladus
        {  2946.2,  5.31, 2.75, 0.00009, 0.85, 0.84, 0.83, 0.0 }, // Tethys
        {  3774.0,  5.61, 4.10, 0.00006, 0.83, 0.82, 0.80, 0.0 }, // Dione
        {  5271.1,  7.64, 5.20, 0.00004, 0.86, 0.84, 0.81, 0.0 }, // Rhea
        { 12218.7, 25.75, 0.92, 0.000015, 0.86, 0.66, 0.36, 1.0 } // Titan (halo laranja)
    };

    static {
        Random rng = new Random(16102026L);
        for (int i = 0; i < NUM_ESTRELAS; i++) {
            double u;
            double ang = rng.nextDouble() * Math.PI * 2.0D;
            // Concentra ~30% das estrelas numa faixa inclinada tipo Via Lactea
            if (i % 3 == 0) {
                u = (rng.nextDouble() - 0.5D) * 0.36D;
                double sr = Math.sqrt(Math.max(0.0D, 1.0D - u * u));
                double gx = sr * Math.cos(ang);
                double gy = u;
                double gz = sr * Math.sin(ang);
                // Inclina o plano galactico em ~55 graus
                ESTRELAS[i][0] = gx;
                ESTRELAS[i][1] = gy * 0.57D - gz * 0.82D;
                ESTRELAS[i][2] = gy * 0.82D + gz * 0.57D;
            } else {
                u = rng.nextDouble() * 2.0D - 1.0D;
                double sr = Math.sqrt(Math.max(0.0D, 1.0D - u * u));
                ESTRELAS[i][0] = sr * Math.cos(ang);
                ESTRELAS[i][1] = u;
                ESTRELAS[i][2] = sr * Math.sin(ang);
            }
            double mag = Math.pow(rng.nextDouble(), 2.2D);
            ESTRELAS[i][3] = 0.06D + mag * 0.14D;
            double tint = rng.nextDouble();
            if (tint < 0.22D) {
                ESTRELAS[i][4] = 0.78D; ESTRELAS[i][5] = 0.86D; ESTRELAS[i][6] = 1.00D;
            } else if (tint > 0.84D) {
                ESTRELAS[i][4] = 1.00D; ESTRELAS[i][5] = 0.87D; ESTRELAS[i][6] = 0.68D;
            } else {
                ESTRELAS[i][4] = 0.96D; ESTRELAS[i][5] = 0.96D; ESTRELAS[i][6] = 0.98D;
            }
        }
    }

    @Override
    public void render(float partialTicks, WorldClient world, Minecraft mc) {
        try {
            double px = 0.0D;
            double py = SaturnRings.Y_ANEIS;
            double pz = 0.0D;
            try {
                if (mc != null && mc.field_71439_g != null) {
                    px = mc.field_71439_g.field_70165_t;
                    py = mc.field_71439_g.field_70163_u;
                    pz = mc.field_71439_g.field_70161_v;
                }
            } catch (Throwable t) { }

            double pxBase = px / SaturnRings.ESCALA;
            double pzBase = pz / SaturnRings.ESCALA;
            double dx = SaturnRings.SATURNO_BASE_CX - pxBase;
            double dz = SaturnRings.SATURNO_CZ - pzBase;
            double rReal = Math.sqrt(dx * dx + dz * dz);
            if (rReal < 1.0D) {
                dx = -1.0D;
                dz = 0.0D;
                rReal = 1.0D;
            }
            double ux = dx / rReal;
            double uz = dz / rReal;
            double rEfetivo = Math.max(660.0D, rReal);
            double scale = SKY_DIST / rEfetivo;
            double scX = ux * SKY_DIST;
            double scZ = uz * SKY_DIST;

            // Equator de Saturno exatamente alinhado ao plano dos aneis (zero fenda)
            double dyMundo = SaturnRings.Y_ANEIS - py;
            double scY = -1.35D + dyMundo * scale * 2.5D;
            if (scY < -14.0D) scY = -14.0D;
            if (scY > 14.0D) scY = 14.0D;

            double rEq = SaturnRings.RAIO_SATURNO_EQ * scale;
            double rPol = rEq * SaturnRings.FATOR_POLAR;

            // Direcao do Sol com inclinacao axial real de Saturno (26,73 graus)
            double sunAngle = world.func_72826_c(partialTicks) * Math.PI * 2.0D;
            double theta = sunAngle + Math.PI * 0.65D;
            double inc = Math.toRadians(26.73D);
            double sunX = Math.sin(theta);
            double sunY = Math.cos(theta) * Math.sin(inc);
            double sunZ = Math.cos(theta) * Math.cos(inc);

            long wTime = 0L;
            try { wTime = world.func_72820_D(); } catch (Throwable t) { }

            GlStateManager.func_179094_E(); // pushMatrix
            GlStateManager.func_179090_x(); // disableTexture2D
            GlStateManager.func_179140_f(); // disableLighting
            GlStateManager.func_179118_c(); // disableAlpha
            GlStateManager.func_179106_n(); // disableFog
            GlStateManager.func_179132_a(false); // depthMask(false)
            GlStateManager.func_179097_i(); // disableDepth
            GlStateManager.func_179147_l(); // enableBlend
            GlStateManager.func_179112_b(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
            GlStateManager.func_179129_p(); // disableCull
            GlStateManager.func_179103_j(GL11.GL_SMOOTH); // shadeModel

            Tessellator tess = Tessellator.func_178181_a();
            BufferBuilder buf = tess.func_178180_c();

            renderEstrelas(tess, buf, sunAngle);
            renderSol(tess, buf, sunX, sunY, sunZ);
            renderLuas(tess, buf, pxBase, pzBase, scY, rReal, ux, uz, wTime, sunX, sunY, sunZ, true);
            renderAneis(tess, buf, scX, scY, scZ, ux, uz, scale, rEq, rPol, sunX, sunY, sunZ, true);
            renderSaturno(tess, buf, scX, scY, scZ, scale, rEq, rPol, sunX, sunY, sunZ);
            renderAneis(tess, buf, scX, scY, scZ, ux, uz, scale, rEq, rPol, sunX, sunY, sunZ, false);
            renderLuas(tess, buf, pxBase, pzBase, scY, rReal, ux, uz, wTime, sunX, sunY, sunZ, false);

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
        } catch (Throwable t) {
            // nunca derruba o cliente se algum shader alterar o pipeline OpenGL
        }
    }

    private void renderEstrelas(Tessellator tess, BufferBuilder buf, double rot) {
        double cosR = Math.cos(rot);
        double sinR = Math.sin(rot);

        buf.func_181668_a(GL11.GL_QUADS, DefaultVertexFormats.field_181706_f);
        for (int i = 0; i < NUM_ESTRELAS; i++) {
            double sx = ESTRELAS[i][0] * cosR - ESTRELAS[i][2] * sinR;
            double sy = ESTRELAS[i][1];
            double sz = ESTRELAS[i][0] * sinR + ESTRELAS[i][2] * cosR;
            double cx = sx * STAR_DIST;
            double cy = sy * STAR_DIST;
            double cz = sz * STAR_DIST;
            double q = ESTRELAS[i][3];

            double[] base = baseOrtogonal(sx, sy, sz);
            double t1x = base[0] * q, t1y = base[1] * q, t1z = base[2] * q;
            double t2x = base[3] * q, t2y = base[4] * q, t2z = base[5] * q;

            float r = (float) ESTRELAS[i][4];
            float g = (float) ESTRELAS[i][5];
            float b = (float) ESTRELAS[i][6];
            float a = (float) (0.35D + (i % 6) * 0.11D);

            buf.func_181662_b(cx - t1x - t2x, cy - t1y - t2y, cz - t1z - t2z).func_181666_a(r, g, b, a).func_181675_d();
            buf.func_181662_b(cx + t1x - t2x, cy + t1y - t2y, cz + t1z - t2z).func_181666_a(r, g, b, a).func_181675_d();
            buf.func_181662_b(cx + t1x + t2x, cy + t1y + t2y, cz + t1z + t2z).func_181666_a(r, g, b, a).func_181675_d();
            buf.func_181662_b(cx - t1x + t2x, cy - t1y + t2y, cz - t1z + t2z).func_181666_a(r, g, b, a).func_181675_d();
        }
        tess.func_78381_a();
    }

    private void renderSol(Tessellator tess, BufferBuilder buf, double sunX, double sunY, double sunZ) {
        double cx = sunX * SUN_DIST;
        double cy = sunY * SUN_DIST;
        double cz = sunZ * SUN_DIST;
        double[] base = baseOrtogonal(sunX, sunY, sunZ);

        // Corona externa suave + halo brilhante compacto (Sol a 9,54 UA)
        GlStateManager.func_179112_b(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
        desenharHalo(tess, buf, cx, cy, cz, base, 5.5D, 1.0F, 0.90F, 0.72F, 0.11F);
        desenharHalo(tess, buf, cx, cy, cz, base, 1.9D, 1.0F, 0.96F, 0.86F, 0.55F);

        // Nucleo compacto ofuscante
        GlStateManager.func_179112_b(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        double rCore = 0.14D;
        buf.func_181668_a(GL11.GL_TRIANGLE_FAN, DefaultVertexFormats.field_181706_f);
        buf.func_181662_b(cx, cy, cz).func_181666_a(1.0F, 1.0F, 0.97F, 1.0F).func_181675_d();
        for (int i = 0; i <= 12; i++) {
            double ang = i * (Math.PI * 2.0D / 12.0D);
            double ca = Math.cos(ang) * rCore;
            double sa = Math.sin(ang) * rCore;
            buf.func_181662_b(
                    cx + base[0] * ca + base[3] * sa,
                    cy + base[1] * ca + base[4] * sa,
                    cz + base[2] * ca + base[5] * sa
            ).func_181666_a(1.0F, 0.96F, 0.84F, 0.96F).func_181675_d();
        }
        tess.func_78381_a();
    }

    private void desenharHalo(Tessellator tess, BufferBuilder buf,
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

    private void renderLuas(Tessellator tess, BufferBuilder buf,
            double pxBase, double pzBase, double scY, double distSaturno,
            double satUx, double satUz, long wTime,
            double sunX, double sunY, double sunZ, boolean atrasDeSaturno) {
        for (int i = 0; i < LUAS.length; i++) {
            double[] lua = LUAS[i];
            double ang = lua[2] + wTime * lua[3];
            double mx = SaturnRings.SATURNO_BASE_CX + Math.cos(ang) * lua[0];
            double mz = SaturnRings.SATURNO_CZ + Math.sin(ang) * lua[0];

            double vx = mx - pxBase;
            double vz = mz - pzBase;
            double distHoriz = Math.sqrt(vx * vx + vz * vz);
            if (distHoriz < 1.0D) {
                continue;
            }
            double projSat = vx * satUx + vz * satUz;
            boolean estaAtras = projSat > distSaturno;
            if (atrasDeSaturno != estaAtras) {
                continue;
            }

            // Projecao angular real no plano dos aneis
            double dyElev = scY * (distHoriz / Math.max(660.0D, distSaturno));
            double len = Math.sqrt(vx * vx + dyElev * dyElev + vz * vz);
            double dxU = vx / len;
            double dyU = dyElev / len;
            double dzU = vz / len;

            double cx = dxU * MOON_DIST;
            double cy = dyU * MOON_DIST;
            double cz = dzU * MOON_DIST;

            // Tamanho angular proporcional (piso minimo para manter pontos legiveis em 1080p)
            double raioAparente = MOON_DIST * (lua[1] / distHoriz);
            if (raioAparente < 0.085D) {
                raioAparente = 0.085D;
            }
            double[] base = baseOrtogonal(dxU, dyU, dzU);

            // Halo atmosferico alaranjado para Titan
            if (lua[7] > 0.5D) {
                GlStateManager.func_179112_b(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
                desenharHalo(tess, buf, cx, cy, cz, base, raioAparente * 1.9D,
                        (float) lua[4], (float) lua[5], (float) lua[6], 0.34F);
                GlStateManager.func_179112_b(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
            }

            // Disco sombreado pela fase solar real
            double cDot = (-dxU) * sunX + (-dyU) * sunY + (-dzU) * sunZ;
            double cLuz = 0.06D + Math.max(0.0D, cDot) * 0.94D;
            buf.func_181668_a(GL11.GL_TRIANGLE_FAN, DefaultVertexFormats.field_181706_f);
            buf.func_181662_b(cx, cy, cz)
                    .func_181666_a(clamp01(lua[4] * cLuz), clamp01(lua[5] * cLuz), clamp01(lua[6] * cLuz), 1.0F)
                    .func_181675_d();
            for (int s = 0; s <= 12; s++) {
                double a = s * (Math.PI * 2.0D / 12.0D);
                double ca = Math.cos(a);
                double sa = Math.sin(a);
                double rx = base[0] * ca + base[3] * sa;
                double ry = base[1] * ca + base[4] * sa;
                double rz = base[2] * ca + base[5] * sa;
                double nx = rx * 0.92D - dxU * 0.39D;
                double ny = ry * 0.92D - dyU * 0.39D;
                double nz = rz * 0.92D - dzU * 0.39D;
                double ndl = nx * sunX + ny * sunY + nz * sunZ;
                double luz = 0.06D + Math.max(0.0D, ndl) * 0.94D;
                buf.func_181662_b(cx + rx * raioAparente, cy + ry * raioAparente, cz + rz * raioAparente)
                        .func_181666_a(clamp01(lua[4] * luz), clamp01(lua[5] * luz), clamp01(lua[6] * luz), 1.0F)
                        .func_181675_d();
            }
            tess.func_78381_a();
        }
    }

    private void renderSaturno(Tessellator tess, BufferBuilder buf,
            double scX, double scY, double scZ,
            double scale, double rEq, double rPol,
            double sunX, double sunY, double sunZ) {
        int latSteps = 34;
        int lonSteps = 56;

        buf.func_181668_a(GL11.GL_QUADS, DefaultVertexFormats.field_181706_f);
        for (int i = 0; i < latSteps; i++) {
            double lat0 = -Math.PI * 0.5D + Math.PI * ((double) i / latSteps);
            double lat1 = -Math.PI * 0.5D + Math.PI * ((double) (i + 1) / latSteps);
            double y0 = Math.sin(lat0), c0 = Math.cos(lat0);
            double y1 = Math.sin(lat1), c1 = Math.cos(lat1);

            for (int j = 0; j < lonSteps; j++) {
                double lon0 = Math.PI * 2.0D * ((double) j / lonSteps);
                double lon1 = Math.PI * 2.0D * ((double) (j + 1) / lonSteps);

                double latMid = (lat0 + lat1) * 0.5D;
                double lonMid = (lon0 + lon1) * 0.5D;
                double mc = Math.cos(latMid);
                double vx = scX + mc * Math.cos(lonMid) * rEq;
                double vy = scY + Math.sin(latMid) * rPol;
                double vz = scZ + mc * Math.sin(lonMid) * rEq;
                double nx = mc * Math.cos(lonMid);
                double ny = Math.sin(latMid) / SaturnRings.FATOR_POLAR;
                double nz = mc * Math.sin(lonMid);
                double vLen = Math.sqrt(vx * vx + vy * vy + vz * vz);
                if (nx * (-vx) + ny * (-vy) + nz * (-vz) < -0.10D * vLen) {
                    continue;
                }

                emitirVerticeSaturno(buf, scX, scY, scZ, scale, rEq, rPol, sunX, sunY, sunZ, lat0, c0, y0, lon0);
                emitirVerticeSaturno(buf, scX, scY, scZ, scale, rEq, rPol, sunX, sunY, sunZ, lat0, c0, y0, lon1);
                emitirVerticeSaturno(buf, scX, scY, scZ, scale, rEq, rPol, sunX, sunY, sunZ, lat1, c1, y1, lon1);
                emitirVerticeSaturno(buf, scX, scY, scZ, scale, rEq, rPol, sunX, sunY, sunZ, lat1, c1, y1, lon0);
            }
        }
        tess.func_78381_a();
    }

    private void emitirVerticeSaturno(BufferBuilder buf,
            double scX, double scY, double scZ,
            double scale, double rEq, double rPol,
            double sunX, double sunY, double sunZ,
            double lat, double cosLat, double sinLat, double lon) {
        double ux = cosLat * Math.cos(lon);
        double uz = cosLat * Math.sin(lon);
        double lx = ux * rEq;
        double ly = sinLat * rPol;
        double lz = uz * rEq;

        // Normal corrigida para elipsoide achatado
        double nx = ux;
        double ny = sinLat / SaturnRings.FATOR_POLAR;
        double nz = uz;
        double nl = Math.sqrt(nx * nx + ny * ny + nz * nz);
        if (nl > 1.0E-6D) {
            nx /= nl; ny /= nl; nz /= nl;
        }

        // Paleta real das bandas da Cassini (creme, ocre suave, bege-oliva)
        double aLat = Math.abs(lat);
        double faixa = Math.sin(lat * 26.0D) * 0.35D
                + Math.sin(lat * 11.0D + 0.5D) * 0.45D
                + Math.sin(lat * 42.0D + 1.4D) * 0.20D;
        double tempestade = Math.sin(lon * 5.0D + lat * 14.0D) * 0.015D;

        double r = 0.85D + faixa * 0.075D + tempestade;
        double g = 0.78D + faixa * 0.072D + tempestade;
        double b = 0.60D + faixa * 0.062D + tempestade * 0.5D;

        if (aLat < 0.22D) {
            // Zona equatorial creme-brilhante
            double t = 1.0D - aLat / 0.22D;
            r += 0.07D * t; g += 0.07D * t; b += 0.06D * t;
        } else if (aLat < 0.44D) {
            // Cinturoes equatoriais ligeiramente mais quentes/ocre
            double t = 1.0D - Math.abs(aLat - 0.33D) / 0.11D;
            r -= 0.04D * t; g -= 0.06D * t; b -= 0.07D * t;
        }

        // Hexagono Polar Norte (~78 N) e calota azul-acinzentada
        if (lat > 1.18D) {
            double hexLat = lat - 0.030D * Math.cos(6.0D * lon + 0.35D);
            double t = Math.min(1.0D, Math.max(0.0D, (hexLat - 1.18D) / 0.20D));
            r = r + (0.46D - r) * t;
            g = g + (0.52D - g) * t;
            b = b + (0.54D - b) * t;
            if (hexLat > 1.32D && hexLat < 1.39D) {
                // Borda mais contrastada da corrente de jato hexagonal
                r *= 0.86D; g *= 0.89D; b *= 0.92D;
            }
            if (lat > 1.48D) {
                double olho = Math.min(1.0D, (lat - 1.48D) / 0.08D);
                r *= (1.0D - 0.42D * olho);
                g *= (1.0D - 0.38D * olho);
                b *= (1.0D - 0.30D * olho);
            }
        } else if (lat < -1.24D) {
            double t = Math.min(1.0D, (-lat - 1.24D) / 0.28D);
            r = r + (0.50D - r) * t;
            g = g + (0.53D - g) * t;
            b = b + (0.54D - b) * t;
        }

        // Iluminacao solar + Saturnshine (brilho suave dos aneis no lado noturno)
        double dot = nx * sunX + ny * sunY + nz * sunZ;
        double luz;
        if (dot > 0.0D) {
            double sombraAnel = sombraAneisEmSaturno(lx, ly, lz, scale, sunX, sunY, sunZ);
            luz = (0.04D + dot * 0.96D) * sombraAnel;
        } else {
            double ladoAnel = (ly * sunY >= 0.0D) ? 1.0D : 0.28D;
            double saturnshine = (0.03D + Math.abs(sunY) * 0.14D) * (1.0D - Math.abs(ny) * 0.65D) * ladoAnel;
            luz = Math.min(0.16D, saturnshine);
        }

        // Escurecimento realista no limbo atmosferico
        double vx = scX + lx, vy = scY + ly, vz = scZ + lz;
        double vLen = Math.sqrt(vx * vx + vy * vy + vz * vz);
        double facing = vLen > 1.0E-5D ? Math.max(0.0D, (nx * (-vx) + ny * (-vy) + nz * (-vz)) / vLen) : 1.0D;
        luz *= (0.76D + 0.24D * Math.sqrt(facing));

        buf.func_181662_b(vx, vy, vz)
                .func_181666_a(clamp01(r * luz), clamp01(g * luz), clamp01(b * luz), 1.0F)
                .func_181675_d();
    }

    private double sombraAneisEmSaturno(double px, double py, double pz,
            double scale, double sunX, double sunY, double sunZ) {
        if (Math.abs(sunY) < 0.012D) {
            // Equinocio: sombra ultra fina no equador
            return (Math.abs(py) < 0.15D) ? 0.35D : 1.0D;
        }
        if ((py > 0.0D && sunY > 0.0D) || (py < 0.0D && sunY < 0.0D)) {
            return 1.0D;
        }
        double t = -py / sunY;
        if (t <= 0.0D) {
            return 1.0D;
        }
        double ix = px + t * sunX;
        double iz = pz + t * sunZ;
        double rHit = Math.sqrt(ix * ix + iz * iz) / scale;

        if (rHit < SaturnRings.D_INICIO || rHit > SaturnRings.F_CENTRO + 4.0D) {
            return 1.0D;
        }
        if (rHit < SaturnRings.C_INICIO) {
            return 0.94D; // Anel D
        }
        if (rHit < SaturnRings.B_INICIO) {
            if ((rHit >= SaturnRings.COLOMBO_INICIO && rHit <= SaturnRings.COLOMBO_FIM)
                    || (rHit >= SaturnRings.MAXWELL_INICIO && rHit <= SaturnRings.MAXWELL_FIM)) {
                return 0.96D;
            }
            return 0.70D; // Anel C
        }
        if (rHit < SaturnRings.CASSINI_INICIO) {
            return 0.24D; // sombra densa do Anel B
        }
        if (rHit < SaturnRings.A_INICIO) {
            if (rHit >= 1177.8D && rHit <= 1179.4D) {
                return 0.62D; // Huygens Ringlet
            }
            return 0.93D; // fenda brilhante da Cassini
        }
        if (rHit <= SaturnRings.A_FIM) {
            if (rHit >= SaturnRings.ENCKE_INICIO && rHit <= SaturnRings.ENCKE_FIM) {
                return 0.95D; // risco luminoso da Encke Gap
            }
            if (rHit >= SaturnRings.KEELER_INICIO && rHit <= SaturnRings.KEELER_FIM) {
                return 0.94D;
            }
            return 0.45D; // Anel A
        }
        if (rHit >= 1399.0D && rHit <= 1405.0D) {
            return 0.82D; // Anel F
        }
        return 1.0D;
    }

    private void renderAneis(Tessellator tess, BufferBuilder buf,
            double scX, double scY, double scZ, double ux, double uz,
            double scale, double rEq, double rPol,
            double sunX, double sunY, double sunZ, boolean metadeTraseira) {
        int segs = 128;
        double brilhoSolar = 0.36D + Math.min(1.0D, Math.abs(sunY) * 2.15D) * 0.64D;

        buf.func_181668_a(GL11.GL_QUADS, DefaultVertexFormats.field_181706_f);
        for (int s = 0; s < segs; s++) {
            double a0 = Math.PI * 2.0D * ((double) s / segs);
            double a1 = Math.PI * 2.0D * ((double) (s + 1) / segs);
            double am = (a0 + a1) * 0.5D;
            double dot = Math.cos(am) * ux + Math.sin(am) * uz;
            if (metadeTraseira ? (dot <= 0.0D) : (dot > 0.0D)) {
                continue;
            }
            double ca0 = Math.cos(a0), sa0 = Math.sin(a0);
            double ca1 = Math.cos(a1), sa1 = Math.sin(a1);

            for (int b = 0; b < BANDAS_ANEL.length; b++) {
                double[] bd = BANDAS_ANEL[b];
                double r0 = bd[0] * scale;
                double r1 = bd[1] * scale;
                emitirVerticeAnel(buf, scX, scY, scZ, ca0 * r0, sa0 * r0, bd, brilhoSolar, rEq, rPol, sunX, sunY, sunZ);
                emitirVerticeAnel(buf, scX, scY, scZ, ca1 * r0, sa1 * r0, bd, brilhoSolar, rEq, rPol, sunX, sunY, sunZ);
                emitirVerticeAnel(buf, scX, scY, scZ, ca1 * r1, sa1 * r1, bd, brilhoSolar, rEq, rPol, sunX, sunY, sunZ);
                emitirVerticeAnel(buf, scX, scY, scZ, ca0 * r1, sa0 * r1, bd, brilhoSolar, rEq, rPol, sunX, sunY, sunZ);
            }
        }
        tess.func_78381_a();
    }

    private void emitirVerticeAnel(BufferBuilder buf,
            double scX, double scY, double scZ,
            double relX, double relZ, double[] bd, double brilhoSolar,
            double rEq, double rPol, double sunX, double sunY, double sunZ) {
        double wx = scX + relX;
        double wz = scZ + relZ;

        // Sombra nitida curva de Saturno sobre os aneis (Sol ~0,056 grau = borda seca)
        double sombra = 1.0D;
        double proj = relX * sunX + relZ * sunZ;
        if (proj < 0.0D) {
            double qx = relX - proj * sunX;
            double qy = -proj * sunY;
            double qz = relZ - proj * sunZ;
            double e = Math.sqrt((qx * qx + qz * qz) / (rEq * rEq) + (qy * qy) / (rPol * rPol));
            if (e <= 0.985D) {
                sombra = 0.04D;
            } else if (e < 1.015D) {
                sombra = 0.04D + (e - 0.985D) / 0.030D * 0.96D;
            }
        }

        double distCam = Math.sqrt(wx * wx + wz * wz);
        double dist3 = Math.sqrt(distCam * distCam + scY * scY);
        if (dist3 < 0.001D) {
            dist3 = 0.001D;
        }

        // Opposition surge para gelo denso; leve forward scatter para poeira (D/G/F)
        double dotOpp = ((-wx) * sunX + (-scY) * sunY + (-wz) * sunZ) / dist3;
        double faseAnel = (bd[5] <= 0.12D)
                ? (0.82D + 0.35D * (0.5D - 0.5D * dotOpp))
                : (0.88D + 0.16D * (0.5D + 0.5D * dotOpp));

        double fade = Math.max(0.0D, Math.min(1.0D, (distCam - 2.0D) / 8.0D));
        double luz = brilhoSolar * sombra * faseAnel;

        buf.func_181662_b(wx, scY, wz)
                .func_181666_a(clamp01(bd[2] * luz), clamp01(bd[3] * luz), clamp01(bd[4] * luz),
                        clamp01(bd[5] * fade))
                .func_181675_d();
    }

    private static double[] baseOrtogonal(double nx, double ny, double nz) {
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

    private static float clamp01(double v) {
        if (v < 0.0D) return 0.0F;
        if (v > 1.0D) return 1.0F;
        return (float) v;
    }
}