package com.daniboyaf.universecraftbeyond.client;

import com.daniboyaf.universecraftbeyond.UniverseCraftBeyond;
import com.daniboyaf.universecraftbeyond.blockentity.SolarPanelBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;

// Painel solar 3D: placa inclinada em cima da base, girando conforme o sol
// (leste de manha, deitada no meio-dia, oeste a tarde).
public class SolarPanelRenderer implements BlockEntityRenderer<SolarPanelBlockEntity> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
            UniverseCraftBeyond.MODID, "textures/block/solar_plate.png");

    public SolarPanelRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(SolarPanelBlockEntity be, float partialTick, PoseStack pose,
            MultiBufferSource buffers, int light, int overlay) {
        light = 15728880; // placa sempre clara, sem ficar preta
        Level level = be.getLevel();
        float angle = 0;
        if (level != null) {
            long time = level.getDayTime() % 24000L;
            angle = (time / 12000.0F) * 180.0F - 90.0F;
            angle = Math.max(-55, Math.min(55, angle));
        }
        VertexConsumer consumer = buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
        pose.pushPose();
        pose.translate(0.5, 2.3, 0.5);
        pose.mulPose(Axis.ZP.rotationDegrees(angle));
        // placa 1.4 x 0.06 x 1.0
        float x = 1.1F, y = 0.03F, z = 0.65F;
        quad(consumer, pose, -x, y, -z, x, y, -z, x, y, z, -x, y, z, light, overlay, 0, 1, 0);
        quad(consumer, pose, -x, -y, z, x, -y, z, x, -y, -z, -x, -y, -z, light, overlay, 0, -1, 0);
        quad(consumer, pose, -x, -y, -z, x, -y, -z, x, y, -z, -x, y, -z, light, overlay, 0, 0, -1);
        quad(consumer, pose, x, -y, z, -x, -y, z, -x, y, z, x, y, z, light, overlay, 0, 0, 1);
        quad(consumer, pose, -x, -y, z, -x, -y, -z, -x, y, -z, -x, y, z, light, overlay, -1, 0, 0);
        quad(consumer, pose, x, -y, -z, x, -y, z, x, y, z, x, y, -z, light, overlay, 1, 0, 0);
        pose.popPose();
        // mastro
        pose.pushPose();
        pose.translate(0.5, 0.5, 0.5);
        float m = 0.09F;
        quad(consumer, pose, -m, 0, -m, m, 0, -m, m, 1.8F, -m, -m, 1.8F, -m, light, overlay, 0, 0, -1);
        quad(consumer, pose, m, 0, m, -m, 0, m, -m, 1.8F, m, m, 1.8F, m, light, overlay, 0, 0, 1);
        quad(consumer, pose, -m, 0, m, -m, 0, -m, -m, 1.8F, -m, -m, 1.8F, m, light, overlay, -1, 0, 0);
        quad(consumer, pose, m, 0, -m, m, 0, m, m, 1.8F, m, m, 1.8F, -m, light, overlay, 1, 0, 0);
        pose.popPose();
    }

    private void quad(VertexConsumer consumer, PoseStack pose,
            float x1, float y1, float z1, float x2, float y2, float z2,
            float x3, float y3, float z3, float x4, float y4, float z4,
            int light, int overlay, float nx, float ny, float nz) {
        PoseStack.Pose last = pose.last();
        vertex(consumer, last, x1, y1, z1, 0, 0, light, overlay, nx, ny, nz);
        vertex(consumer, last, x2, y2, z2, 1, 0, light, overlay, nx, ny, nz);
        vertex(consumer, last, x3, y3, z3, 1, 1, light, overlay, nx, ny, nz);
        vertex(consumer, last, x4, y4, z4, 0, 1, light, overlay, nx, ny, nz);
    }

    private void vertex(VertexConsumer consumer, PoseStack.Pose pose, float x, float y, float z,
            float u, float v, int light, int overlay, float nx, float ny, float nz) {
        consumer.addVertex(pose, x, y, z).setColor(255, 255, 255, 255).setUv(u, v)
                .setOverlay(overlay).setLight(light).setNormal(pose, nx, ny, nz);
    }
}
