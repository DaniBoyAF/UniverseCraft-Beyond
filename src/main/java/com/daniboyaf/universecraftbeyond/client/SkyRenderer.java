package com.daniboyaf.universecraftbeyond.client;

import java.util.Random;

import org.joml.Matrix4f;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

// Ceu da Terra estilo Galacticraft: muito mais estrelas, faixa da Via Lactea
// e planetas visiveis (Marte vermelho, Venus brilhante, Jupiter, Saturno).
public class SkyRenderer {
    private static final float[][] STARS = new float[2500][4];
    private static final float[][] MILKY = new float[900][4];

    static {
        Random random = new Random(42L);
        for (int i = 0; i < STARS.length; i++) {
            double theta = random.nextDouble() * Math.PI * 2;
            double phi = Math.acos(2 * random.nextDouble() - 1);
            STARS[i][0] = (float) (Math.sin(phi) * Math.cos(theta));
            STARS[i][1] = (float) Math.cos(phi);
            STARS[i][2] = (float) (Math.sin(phi) * Math.sin(theta));
            STARS[i][3] = 0.4F + random.nextFloat() * 0.6F;
        }
        for (int i = 0; i < MILKY.length; i++) {
            double t = random.nextDouble() * Math.PI * 2;
            double spread = (random.nextGaussian()) * 0.08;
            MILKY[i][0] = (float) Math.cos(t);
            MILKY[i][1] = (float) (Math.sin(t) * 0.45 + spread);
            MILKY[i][2] = (float) (Math.sin(t) * 0.89 + spread);
            float len = (float) Math.sqrt(MILKY[i][0] * MILKY[i][0]
                    + MILKY[i][1] * MILKY[i][1] + MILKY[i][2] * MILKY[i][2]);
            MILKY[i][0] /= len;
            MILKY[i][1] /= len;
            MILKY[i][2] /= len;
            MILKY[i][3] = 0.15F + random.nextFloat() * 0.3F;
        }
    }

    public static void onRenderSky(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_SKY) return;
        Minecraft mc = Minecraft.getInstance();
        Level level = mc.level;
        if (level == null || level.dimension() != Level.OVERWORLD) return;
        float tod = level.getTimeOfDay(event.getPartialTick().getGameTimeDeltaPartialTick(false));
        float brightness = Math.max(0.0F, Math.min(1.0F, (float) -Math.sin(tod * Math.PI * 2.0) * 2.0F));
        if (brightness <= 0.01F) return;

        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        float angle = level.getTimeOfDay(event.getPartialTick().getGameTimeDeltaPartialTick(false)) * 360.0F;
        pose.mulPose(Axis.XP.rotationDegrees(angle));

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.depthMask(false);
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        Matrix4f matrix = pose.last().pose();

        BufferBuilder buffer = Tesselator.getInstance().begin(
                VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        for (float[] star : STARS) {
            quad(buffer, matrix, star[0] * 100, star[1] * 100, star[2] * 100,
                    0.35F, 255, 255, 255, (int) (brightness * star[3] * 255));
        }
        for (float[] star : MILKY) {
            quad(buffer, matrix, star[0] * 100, star[1] * 100, star[2] * 100,
                    0.8F, 200, 215, 255, (int) (brightness * star[3] * 255));
        }
        // planetas: Marte, Venus, Jupiter, Saturno
        planet(buffer, matrix, 0.55F, 0.62F, -0.56F, 1.1F, 255, 120, 70, brightness);
        planet(buffer, matrix, -0.72F, 0.45F, -0.53F, 1.4F, 255, 240, 200, brightness);
        planet(buffer, matrix, 0.18F, 0.85F, 0.49F, 1.6F, 235, 205, 165, brightness);
        planet(buffer, matrix, -0.35F, 0.78F, 0.52F, 1.3F, 225, 205, 160, brightness);
        BufferUploader.drawWithShader(buffer.buildOrThrow());

        RenderSystem.depthMask(true);
        RenderSystem.disableBlend();
        pose.popPose();
    }

    private static void planet(BufferBuilder buffer, Matrix4f matrix, float x, float y, float z,
            float size, int r, int g, int b, float brightness) {
        quad(buffer, matrix, x * 100, y * 100, z * 100, size, r, g, b, (int) (brightness * 255));
    }

    private static void quad(BufferBuilder buffer, Matrix4f matrix, float x, float y, float z,
            float size, int r, int g, int b, int a) {
        buffer.addVertex(matrix, x - size, y - size, z).setColor(r, g, b, a);
        buffer.addVertex(matrix, x + size, y - size, z).setColor(r, g, b, a);
        buffer.addVertex(matrix, x + size, y + size, z).setColor(r, g, b, a);
        buffer.addVertex(matrix, x - size, y + size, z).setColor(r, g, b, a);
    }
}
