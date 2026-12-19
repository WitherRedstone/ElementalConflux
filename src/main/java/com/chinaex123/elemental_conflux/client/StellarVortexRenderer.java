package com.chinaex123.elemental_conflux.client;

import com.chinaex123.elemental_conflux.common.entity.StellarVortexEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public final class StellarVortexRenderer extends EntityRenderer<StellarVortexEntity> {
    private static final int ICE_COLOR = 0xCBFFFC;
    private static final int WIND_COLOR = 0x8CF5DD;
    private static final int CORE_COLOR = 0xF2FFFF;

    public StellarVortexRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(StellarVortexEntity entity, float entityYaw, float partialTick, PoseStack poseStack,
            MultiBufferSource buffer, int packedLight) {
        float time = entity.tickCount + partialTick;
        int level = entity.getLevel();
        float scale = level >= 2 ? 1.35F : 1.0F;
        float alpha = level >= 2 ? 0.62F : 0.48F;
        VertexConsumer consumer = buffer.getBuffer(RenderType.entityTranslucentEmissive(RenderShapes.WHITE_TEXTURE));

        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(time * 4.0F));
        RenderShapes.windRing(poseStack, consumer, 0.95F * scale, ICE_COLOR, alpha, time * 0.25F, time, LightTexture.FULL_BRIGHT);
        RenderShapes.windRing(poseStack, consumer, 0.78F * scale, WIND_COLOR, alpha * 0.8F,
                -time * 0.20F, time + 1.3F, LightTexture.FULL_BRIGHT);

        poseStack.pushPose();
        poseStack.translate(0.0D, Math.sin(time * 0.14D) * 0.06D, 0.0D);
        poseStack.mulPose(Axis.YP.rotationDegrees(time * 3.0F));
        RenderShapes.octahedron(poseStack, consumer, 0.34F * scale, 0.52F * scale, ICE_COLOR, 70, LightTexture.FULL_BRIGHT);
        RenderShapes.octahedron(poseStack, consumer, 0.22F * scale, 0.38F * scale, CORE_COLOR, 175, LightTexture.FULL_BRIGHT);
        poseStack.popPose();
        poseStack.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(StellarVortexEntity entity) {
        return RenderShapes.WHITE_TEXTURE;
    }
}
