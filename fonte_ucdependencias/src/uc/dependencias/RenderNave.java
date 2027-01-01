package uc.dependencias;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.ResourceLocation;

/** Desenha os blocos da estrutura como cubos texturizados na entidade. */
public class RenderNave extends Render<EntityNave> {

    private static final ResourceLocation ATLAS =
            new ResourceLocation("minecraft:textures/atlas/blocks.png");
    private final Map<String, float[]> cacheUv = new HashMap<String, float[]>();

    public RenderNave(RenderManager manager) {
        super(manager);
    }

    @Override
    protected ResourceLocation func_110775_a(EntityNave nave) { // getEntityTexture
        return ATLAS;
    }

    @Override
    public void func_76986_a(EntityNave nave, double x, double y, double z, float yaw, float partial) { // doRender
        List<EntityNave.BlocoNave> lista = nave.blocosParaRender();
        if (lista.isEmpty()) return;
        func_110776_a(ATLAS); // bindTexture
        GlStateManager.func_179094_E(); // pushMatrix
        GlStateManager.func_179137_b(x, y, z); // translate
        GlStateManager.func_179114_b(-(nave.field_70177_z - nave.yawBaseSincronizado()), 0.0F, 1.0F, 0.0F); // gira so o giro desde a montagem
        GlStateManager.func_179131_c(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.func_179091_B(); // enableRescaleNormal
        GlStateManager.func_179129_p(); // disableCull (winding nao some com a face)
        GlStateManager.func_179140_f(); // disableLighting (sem normal no vertice)
        // SRG reais (MCP39 + bytecode do GC): getInstance/getBuffer/draw.
        // Os nomes antigos nao existem no
        // runtime e crashariam o render no primeiro frame da nave.
        Tessellator tess = Tessellator.func_178181_a();
        BufferBuilder buf = tess.func_178180_c();
        buf.func_181668_a(7, DefaultVertexFormats.field_181707_g); // begin QUADS POSITION_TEX
        for (EntityNave.BlocoNave b : lista) {
            float[] uv = uvDoBloco(b);
            cubo(buf, b.dx - 0.5D, b.dy - 0.5D, b.dz - 0.5D, uv);
        }
        tess.func_78381_a(); // draw
        GlStateManager.func_179145_e(); // enableLighting
        GlStateManager.func_179089_o(); // enableCull
        GlStateManager.func_179101_C(); // disableRescaleNormal
        GlStateManager.func_179121_F(); // popMatrix
    }

    private void cubo(BufferBuilder buf, double x, double y, double z, float[] uv) {
        double x2 = x + 1, y2 = y + 1, z2 = z + 1;
        float u0 = uv[0], v0 = uv[1], u1 = uv[2], v1 = uv[3];
        // norte / sul / oeste / leste / cima / baixo, CCW visto de fora
        // (antes era o contrario: face virada pra dentro, sumia com cull)
        face(buf, x2, y, z, x, y, z, x, y2, z, x2, y2, z, u0, v0, u1, v1);
        face(buf, x, y, z2, x2, y, z2, x2, y2, z2, x, y2, z2, u0, v0, u1, v1);
        face(buf, x, y, z2, x, y, z, x, y2, z, x, y2, z2, u0, v0, u1, v1);
        face(buf, x2, y, z, x2, y, z2, x2, y2, z2, x2, y2, z, u0, v0, u1, v1);
        face(buf, x, y2, z2, x2, y2, z2, x2, y2, z, x, y2, z, u0, v0, u1, v1);
        face(buf, x, y, z, x2, y, z, x2, y, z2, x, y, z2, u0, v0, u1, v1);
    }

    private void face(BufferBuilder buf,
            double ax, double ay, double az, double bx, double by, double bz,
            double cx, double cy, double cz, double dx, double dy, double dz,
            float u0, float v0, float u1, float v1) {
        buf.func_181662_b(ax, ay, az).func_187315_a(u0, v1).func_181675_d();
        buf.func_181662_b(bx, by, bz).func_187315_a(u1, v1).func_181675_d();
        buf.func_181662_b(cx, cy, cz).func_187315_a(u1, v0).func_181675_d();
        buf.func_181662_b(dx, dy, dz).func_187315_a(u0, v0).func_181675_d();
    }

    /** UV do sprite do bloco no atlas (reflection); fallback: textura inteira. */
    private float[] uvDoBloco(EntityNave.BlocoNave b) {
        String chave = b.id + "|" + b.meta;
        float[] pronto = cacheUv.get(chave);
        if (pronto != null) return pronto;
        float[] uv = new float[] {0.0F, 0.0F, 0.0625F, 0.0625F};
        try {
            Object bloco = NaveUtil.blocoPorId(b.id);
            Object state = bloco.getClass().getMethod("func_176203_a", int.class)
                    .invoke(bloco, Integer.valueOf(b.meta));
            Class<?> mc = Class.forName("net.minecraft.client.Minecraft");
            Object minecraft = mc.getMethod("func_71410_x").invoke(null); // getMinecraft
            Object dispatcher = mc.getMethod("func_175602_ab").invoke(minecraft); // getBlockRendererDispatcher
            Object shapes = dispatcher.getClass().getMethod("func_175023_a").invoke(dispatcher); // getBlockModelShapes
            Object sprite = null;
            for (Method m : shapes.getClass().getMethods()) {
                if (m.getName().equals("func_178122_a") && m.getParameterTypes().length == 1) {
                    sprite = m.invoke(shapes, state); // getTexture(state)
                    break;
                }
            }
            if (sprite != null) {
                uv[0] = numero(sprite, "func_94209_e"); // getMinU
                uv[1] = numero(sprite, "func_94206_g"); // getMinV
                uv[2] = numero(sprite, "func_94212_f"); // getMaxU
                uv[3] = numero(sprite, "func_94210_h"); // getMaxV
            }
        } catch (Throwable t) {
            // fallback mantido
        }
        cacheUv.put(chave, uv);
        return uv;
    }

    private float numero(Object obj, String metodo) throws Exception {
        Object r = obj.getClass().getMethod(metodo).invoke(obj);
        return r instanceof Number ? ((Number) r).floatValue() : 0.0F;
    }
}
