package com.chinaex123.elemental_conflux.client;

import com.chinaex123.elemental_conflux.common.entity.LunarStormCloudEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public final class LunarStormCloudRenderer extends EntityRenderer<LunarStormCloudEntity> {
    private static final int CLOUD_DARK = 0x3B2A6B;
    private static final int CLOUD_PURPLE = 0x6D4AC4;
    private static final int CLOUD_GLOW = 0xA78BFA;
    private static final float[][] OFFSETS = {
            {0.0F, 0.0F, 0.0F, 0.48F},
            {0.42F, 0.06F, 0.08F, 0.34F},
            {-0.40F, 0.04F, -0.06F, 0.36F},
            {0.10F, 0.18F, -0.32F, 0.32F},
            {-0.12F, 0.16F, 0.34F, 0.30F}
    };

    public LunarStormCloudRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(LunarStormCloudEntity entity, float entityYaw, float partialTick, PoseStack poseStack,
            MultiBufferSource buffer, int packedLight) {
        float time = entity.tickCount + partialTick;
        float bob = (float) Math.sin(time * 0.12D) * 0.06F;
        float flash = entity.getDischargeFlash(partialTick);
        VertexConsumer consumer = buffer.getBuffer(RenderType.entityTranslucentEmissive(RenderShapes.WHITE_TEXTURE));
        poseStack.pushPose();
        poseStack.translate(0.0D, bob, 0.0D);
        for (float[] part : OFFSETS) {
            poseStack.pushPose();
            poseStack.translate(part[0], part[1], part[2]);
            RenderShapes.sphere(poseStack, consumer, part[3] * (1.18F + flash * 0.10F), CLOUD_GLOW,
                    58 + (int) (flash * 65), LightTexture.FULL_BRIGHT);
            RenderShapes.sphere(poseStack, consumer, part[3], RenderShapes.lighten(CLOUD_DARK, flash * 0.5F),
                    185, LightTexture.FULL_BRIGHT);
            RenderShapes.sphere(poseStack, consumer, part[3] * 0.62F,
                    RenderShapes.lighten(CLOUD_PURPLE, flash * 0.65F), 120 + (int) (flash * 90), LightTexture.FULL_BRIGHT);
            poseStack.popPose();
        }
        poseStack.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(LunarStormCloudEntity entity) {
        return RenderShapes.WHITE_TEXTURE;
    }
}
