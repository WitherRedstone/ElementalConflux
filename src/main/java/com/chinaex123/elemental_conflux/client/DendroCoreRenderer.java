package com.chinaex123.elemental_conflux.client;

import com.chinaex123.elemental_conflux.api.ElementColors;
import com.chinaex123.elemental_conflux.common.entity.DendroCoreEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public final class DendroCoreRenderer extends EntityRenderer<DendroCoreEntity> {
    private static final int CORE_BRIGHT = 0xCCFF5C;

    public DendroCoreRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(DendroCoreEntity entity, float entityYaw, float partialTick, PoseStack poseStack,
            MultiBufferSource buffer, int packedLight) {
        float time = entity.tickCount + partialTick;
        int green = ElementColors.DENDRO;
        VertexConsumer consumer = buffer.getBuffer(RenderType.entityTranslucentEmissive(RenderShapes.WHITE_TEXTURE));

        poseStack.pushPose();
        poseStack.translate(0.0D, 0.04D + Math.sin(time * 0.12D) * 0.05D, 0.0D);
        poseStack.mulPose(Axis.YP.rotationDegrees(time * 5.0F));

        // 外层柔和绿色发光光晕
        RenderShapes.dendroCore(poseStack, consumer, 0.23F, RenderShapes.lighten(green, 0.18F),
                34, LightTexture.FULL_BRIGHT);
        // 立体双层发光草原核主体
        RenderShapes.dendroCore(poseStack, consumer, 0.18F, green, 235, LightTexture.FULL_BRIGHT);

        // 顶部 3D 嫩芽
        poseStack.pushPose();
        poseStack.translate(0.0D, 0.27D, 0.0D);
        poseStack.mulPose(Axis.ZP.rotationDegrees((float) Math.sin(time * 0.2D) * 8.0F));
        RenderShapes.octahedron(poseStack, consumer, 0.06F, 0.12F, CORE_BRIGHT, 235, LightTexture.FULL_BRIGHT);
        poseStack.popPose();

        poseStack.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(DendroCoreEntity entity) {
        return RenderShapes.WHITE_TEXTURE;
    }
}
