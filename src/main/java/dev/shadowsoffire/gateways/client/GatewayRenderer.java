package dev.shadowsoffire.gateways.client;

import org.joml.Quaternionf;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import dev.shadowsoffire.gateways.entity.GatewayEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

public class GatewayRenderer extends EntityRenderer<GatewayEntity> {

    public GatewayRenderer(EntityRendererProvider.Context mgr) {
        super(mgr);
    }

    @Override
    public ResourceLocation getTextureLocation(GatewayEntity entity) {
        return TrialPalette.of(entity.getGateway().color().getValue()).base();
    }

    @Override
    public void render(GatewayEntity gate, float yaw, float partialTicks, PoseStack matrix, MultiBufferSource buf, int packedLight) {
        if (!gate.isValid()) return;

        matrix.pushPose();
        TrialPalette theme = TrialPalette.of(gate.getGateway().color().getValue());
        int age = gate.tickCount;
        int frame = Math.floorMod(age, 40);
        float radius = gate.getGateway().size().getScale() * 1.12F;
        matrix.translate(0, gate.getBbHeight() * .5F, 0);
        Vec3 eye = this.entityRenderDispatcher.camera.getPosition();
        matrix.mulPose(new Quaternionf().rotationY((float) Math.atan2(eye.x - gate.getX(), eye.z - gate.getZ())));
        matrix.scale(radius, radius, 1);
        drawFrame(matrix, buf.getBuffer(RenderType.entityCutoutNoCull(theme.base())), frame, 0, packedLight);
        drawFrame(matrix, buf.getBuffer(RenderType.entityTranslucentEmissive(theme.emission())), frame, .002F, LightTexture.FULL_BRIGHT);
        matrix.popPose();

        if (gate.getGateway().bossSettings().drawAsName()) {
            matrix.pushPose();

            matrix.translate(0.0F, gate.getBbHeight() + 1, 0.0F);
            matrix.mulPose(this.entityRenderDispatcher.cameraOrientation());
            matrix.scale(-0.02F, -0.02F, 0.02F);
            GuiGraphics gfx = new GuiGraphics(Minecraft.getInstance(), matrix, Minecraft.getInstance().renderBuffers().bufferSource());
            RenderSystem.enableDepthTest();
            gate.getGateway().renderBossBar(gate, gfx, -100, 0, true);
            gfx.flush();
            matrix.popPose();
        }

    }

    private static void drawFrame(PoseStack pose, VertexConsumer out, int frame, float z, int light) {
        float top = frame / 40F;
        float bottom = (frame + 1) / 40F;
        vertex(pose, out, -1, -1, z, 0, bottom, light);
        vertex(pose, out, 1, -1, z, 1, bottom, light);
        vertex(pose, out, 1, 1, z, 1, top, light);
        vertex(pose, out, -1, 1, z, 0, top, light);
    }

    private static void vertex(PoseStack pose, VertexConsumer out, float x, float y, float z, float u, float v, int light) {
        out.vertex(pose.last().pose(), x, y, z).color(255, 255, 255, 255).uv(u, v)
            .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(pose.last().normal(), 0, 0, 1).endVertex();
    }
}
