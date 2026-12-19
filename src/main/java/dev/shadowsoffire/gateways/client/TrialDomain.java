package dev.shadowsoffire.gateways.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.shadowsoffire.gateways.Gateways;
import dev.shadowsoffire.gateways.entity.GatewayEntity;
import dev.shadowsoffire.gateways.gate.BossEventSettings;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;

final class TrialDomain {
    private static final ResourceLocation DOME = new ResourceLocation(Gateways.MODID, "textures/entity/dome.png");
    private static final ResourceLocation CURTAIN = new ResourceLocation(Gateways.MODID, "textures/entity/curtain.png");
    private static final int SIDES = 96;

    static void drawDomains(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        var camera = event.getCamera().getPosition();
        var buffers = mc.renderBuffers().bufferSource();
        PoseStack pose = event.getPoseStack();
        for (var entity : mc.level.entitiesForRendering()) {
            if (!(entity instanceof GatewayEntity gate) || !gate.isValid() || gate.isRemoved()) continue;
            var settings = gate.getGateway().bossSettings();
            if (settings.domain().equals("none") || !event.getFrustum().isVisible(gate.getBoundingBox().inflate(settings.radius()))) continue;
            pose.pushPose();
            pose.translate(gate.getX() - camera.x, gate.getY() - camera.y, gate.getZ() - camera.z);
            render(gate, event.getPartialTick(), pose, buffers);
            pose.popPose();
        }
    }

    private static void render(GatewayEntity gate, float partial, PoseStack pose, MultiBufferSource.BufferSource buffers) {
        BossEventSettings settings = gate.getGateway().bossSettings();
        boolean dome = settings.domain().equals("dome");
        if (!dome && !settings.domain().equals("curtain")) return;
        float age = gate.tickCount + partial;
        float open = Math.min(age / 22F, 1F);
        float r = settings.radius() * (1 - (1 - open) * (1 - open));
        float pulse = Math.max(0, 1 - (gate.getTicksActive() + partial) / 25F);
        float light = (dome ? .48F : .85F) + .07F * Mth.sin(age * .09F) + pulse * .2F;
        int color = settings.tint() < 0 ? TrialPalette.accent(gate.getGateway().color().getValue()) : settings.tint();
        int tint = 0xff000000 | ((color & 0xfcfcfc) >>> 2) * 3 + 0x404040;
        RenderType layer = RenderType.entityTranslucentEmissive(dome ? DOME : CURTAIN);
        VertexConsumer out = buffers.getBuffer(layer);
        Matrix4f matrix = pose.last().pose();
        int levels = dome ? 24 : 1;
        float prevRadius = r;
        float prevY = -1.5F;
        for (int row = 1; row <= levels; row++) {
            float t = row / (float) levels;
            float radius = dome ? r * Mth.cos(t * Mth.HALF_PI) : r;
            float y = dome ? (r + 1.5F) * Mth.sin(t * Mth.HALF_PI) - 1.5F : r * .65F;
            float u = age * .0009F;
            float v = 1 - t;
            for (int i = 0; i < SIDES; i++) {
                float angle = i * Mth.TWO_PI / SIDES;
                float next = (i + 1) * Mth.TWO_PI / SIDES;
                float step = (dome ? 4F : 9F) / SIDES;
                int alpha = (int) (Math.min(1, light) * 255 * open);
                vertex(out, matrix, prevRadius, prevY, angle, u, v + 1F / levels, tint, alpha);
                vertex(out, matrix, radius, y, angle, u, v, tint, alpha);
                vertex(out, matrix, radius, y, next, u + step, v, tint, alpha);
                vertex(out, matrix, prevRadius, prevY, next, u + step, v + 1F / levels, tint, alpha);
                u += step;
            }
            prevRadius = radius;
            prevY = y;
        }
        if (!dome && r > 0) sparks(out, matrix, age, r, tint);
        buffers.endBatch(layer);
    }

    private static void sparks(VertexConsumer out, Matrix4f matrix, float age, float r, int tint) {
        for (int i = 0; i < 256; i++) {
            float t = (i * .618034F + age * (.005F + i % 7 * .0007F)) % 1;
            float y = t * r * .49F;
            float angle = i * 2.4F + age * .001F;
            float w = .1F / r;
            int alpha = (int) (255 * Mth.sin(t * Mth.PI));
            vertex(out, matrix, r, y, angle, .01F, .928F, tint, alpha);
            vertex(out, matrix, r, y + .28F, angle, .01F, .928F, tint, alpha);
            vertex(out, matrix, r, y + .28F, angle + w, .01F, .928F, tint, alpha);
            vertex(out, matrix, r, y, angle + w, .01F, .928F, tint, alpha);
        }
    }

    private static void vertex(VertexConsumer out, Matrix4f matrix, float r, float y, float angle, float u, float v, int tint, int alpha) {
        out.vertex(matrix, r * Mth.cos(angle), y, r * Mth.sin(angle)).color(tint >> 16 & 255, tint >> 8 & 255, tint & 255, alpha)
            .uv(u, v).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(15728880).normal(0, 1, 0).endVertex();
    }
}
