package com.chinaex123.elemental_conflux.client;

import com.chinaex123.elemental_conflux.common.entity.DendroCoreExplosionEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public final class DendroCoreExplosionRenderer extends EntityRenderer<DendroCoreExplosionEntity> {
    private static final int LIFETIME_TICKS = 12;

    public DendroCoreExplosionRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(DendroCoreExplosionEntity entity, float entityYaw, float partialTick, PoseStack poseStack,
            MultiBufferSource buffer, int packedLight) {
        float time = entity.tickCount + partialTick;
        float progress = Math.min(1.0F, time / (float) LIFETIME_TICKS);
        float alphaFactor = (float) Math.pow(Math.max(0.0D, 1.0D - progress), 1.3D);
        if (alphaFactor <= 0.01F) {
            return;
        }

        float radius = entity.getRadius() * (0.35F + 0.75F * progress);
        int color = entity.getColor();
        VertexConsumer consumer = buffer.getBuffer(RenderType.entityTranslucentEmissive(RenderShapes.WHITE_TEXTURE));

        poseStack.pushPose();
        RenderShapes.sphere(poseStack, consumer, radius, RenderShapes.lighten(color, 0.15F),
                Math.min(255, Math.round(80.0F * alphaFactor)), LightTexture.FULL_BRIGHT);
        RenderShapes.sphere(poseStack, consumer, radius * 0.56F, RenderShapes.lighten(color, 0.45F),
                Math.min(255, Math.round(190.0F * alphaFactor)), LightTexture.FULL_BRIGHT);
        poseStack.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(DendroCoreExplosionEntity entity) {
        return RenderShapes.WHITE_TEXTURE;
    }
}
