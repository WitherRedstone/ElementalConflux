package com.chinaex123.elemental_conflux.client;

import com.chinaex123.elemental_conflux.common.entity.StellarPrismEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public final class StellarPrismRenderer extends EntityRenderer<StellarPrismEntity> {
    private static final int ICE_COLOR = 0xCBFFFC;
    private static final int ELECTRO_COLOR = 0xDFBFFF;
    private static final int FIELD_COLOR = 0xA78BFA;

    public StellarPrismRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(StellarPrismEntity entity, float entityYaw, float partialTick, PoseStack poseStack,
            MultiBufferSource buffer, int packedLight) {
        float time = entity.tickCount + partialTick;
        VertexConsumer consumer = buffer.getBuffer(RenderType.entityTranslucentEmissive(RenderShapes.WHITE_TEXTURE));
        poseStack.pushPose();
        RenderShapes.windRing(poseStack, consumer, 4.5F, FIELD_COLOR, 0.16F, time * 0.06F, time, LightTexture.FULL_BRIGHT);

        poseStack.pushPose();
        poseStack.translate(0.0D, 1.0D + Math.sin(time * 0.10D) * 0.08D, 0.0D);
        poseStack.mulPose(Axis.YP.rotationDegrees(time * 2.5F));
        RenderShapes.octahedron(poseStack, consumer, 0.52F, 0.86F, ICE_COLOR, 62, LightTexture.FULL_BRIGHT);
        RenderShapes.octahedron(poseStack, consumer, 0.34F, 0.62F, ICE_COLOR, 205, LightTexture.FULL_BRIGHT);
        poseStack.mulPose(Axis.XP.rotationDegrees(45.0F));
        RenderShapes.octahedron(poseStack, consumer, 0.24F, 0.44F, ELECTRO_COLOR, 210, LightTexture.FULL_BRIGHT);
        poseStack.popPose();
        poseStack.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(StellarPrismEntity entity) {
        return RenderShapes.WHITE_TEXTURE;
    }
}
