package com.chinaex123.elemental_conflux.client;

import com.chinaex123.elemental_conflux.common.entity.LunarLightningEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public final class LunarLightningRenderer extends EntityRenderer<LunarLightningEntity> {
    public LunarLightningRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(LunarLightningEntity entity, float entityYaw, float partialTick, PoseStack poseStack,
            MultiBufferSource buffer, int packedLight) {
        double progress = (entity.tickCount + partialTick) / LunarLightningEntity.LIFETIME_TICKS;
        if (progress >= 1.0D) return;
        var target = entity.getTargetOffset();
        var vertices = buffer.getBuffer(RenderType.entityTranslucentEmissive(RenderShapes.WHITE_TEXTURE));
        new LunarLightningArt(new Mesh(poseStack, vertices), progress, entity.getSeed())
                .draw(target.x, target.y, target.z);
    }

    private record Mesh(PoseStack pose, VertexConsumer vertices) implements LunarLightningArt.Sink {
        @Override
        public void line(double x, double y, double z, double u, double v, double w,
                double width, int color, int alpha) {
            RenderShapes.ribbon(pose, vertices, (float) x, (float) y, (float) z,
                    (float) u, (float) v, (float) w, (float) width, color, alpha, LightTexture.FULL_BRIGHT);
        }
    }

    @Override
    public ResourceLocation getTextureLocation(LunarLightningEntity entity) {
        return RenderShapes.WHITE_TEXTURE;
    }
}
