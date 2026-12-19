package com.chinaex123.elemental_conflux.client;

import com.chinaex123.elemental_conflux.api.ElementColors;
import com.chinaex123.elemental_conflux.common.entity.LunarCageEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public final class LunarCageRenderer extends EntityRenderer<LunarCageEntity> {
    public LunarCageRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(LunarCageEntity entity, float entityYaw, float partialTick, PoseStack poseStack,
            MultiBufferSource buffer, int packedLight) {
        float time = entity.tickCount + partialTick;
        VertexConsumer consumer = buffer.getBuffer(RenderType.entityTranslucentEmissive(RenderShapes.WHITE_TEXTURE));
        int color = ElementColors.GEO;
        poseStack.pushPose();
        poseStack.translate(0.0D, Math.sin(time * 0.08D) * 0.06D, 0.0D);
        poseStack.mulPose(Axis.YP.rotationDegrees(time * 2.5F));
        RenderShapes.octahedron(poseStack, consumer, 0.48F, 0.62F, RenderShapes.lighten(color, 0.15F),
                38, LightTexture.FULL_BRIGHT);
        RenderShapes.octahedron(poseStack, consumer, 0.32F, 0.46F, color, 200, LightTexture.FULL_BRIGHT);
        poseStack.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(LunarCageEntity entity) {
        return RenderShapes.WHITE_TEXTURE;
    }
}
