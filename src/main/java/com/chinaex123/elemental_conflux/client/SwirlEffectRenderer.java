package com.chinaex123.elemental_conflux.client;

import com.chinaex123.elemental_conflux.common.entity.SwirlEffectEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public final class SwirlEffectRenderer extends EntityRenderer<SwirlEffectEntity> {
    private static final int LIFETIME_TICKS = 24;

    public SwirlEffectRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(SwirlEffectEntity entity, float entityYaw, float partialTick, PoseStack poseStack,
            MultiBufferSource buffer, int packedLight) {
        float time = entity.tickCount + partialTick;
        float progress = Math.min(1.0F, time / (float) LIFETIME_TICKS);
        float alphaFactor = Math.max(0.0F, 1.0F - progress * progress);
        if (alphaFactor <= 0.01F) {
            return;
        }

        float radius = entity.getRadius() * (0.86F + 0.14F * Math.min(1.0F, progress * 4.0F));
        int color = entity.getColor();
        float bob = (float) Math.sin(progress * Math.PI) * 0.08F;
        VertexConsumer consumer = buffer.getBuffer(RenderType.entityTranslucentEmissive(RenderShapes.WHITE_TEXTURE));

        // 第一条风环，向一侧倾斜
        poseStack.pushPose();
        poseStack.translate(0.0D, bob, 0.0D);
        poseStack.mulPose(Axis.XP.rotationDegrees(34.0F));
        RenderShapes.windRing(poseStack, consumer, radius, color, alphaFactor,
                time * 0.42F, time, LightTexture.FULL_BRIGHT);
        poseStack.popPose();

        // 第二条风环，向另一侧倾斜并与第一条交叉
        poseStack.pushPose();
        poseStack.translate(0.0D, bob, 0.0D);
        poseStack.mulPose(Axis.XP.rotationDegrees(-34.0F));
        poseStack.mulPose(Axis.ZP.rotationDegrees(20.0F));
        RenderShapes.windRing(poseStack, consumer, radius * 0.98F, color, alphaFactor,
                -time * 0.38F, time + 1.7F, LightTexture.FULL_BRIGHT);
        poseStack.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(SwirlEffectEntity entity) {
        return RenderShapes.WHITE_TEXTURE;
    }
}
