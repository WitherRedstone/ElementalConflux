package com.chinaex123.elemental_conflux.client;

import com.chinaex123.elemental_conflux.api.ElementColors;
import com.chinaex123.elemental_conflux.client.element.Element;
import com.chinaex123.elemental_conflux.common.entity.CrystallizeCrystalEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public final class CrystallizeCrystalRenderer extends EntityRenderer<CrystallizeCrystalEntity> {

    public CrystallizeCrystalRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(CrystallizeCrystalEntity entity, float entityYaw, float partialTick, PoseStack poseStack,
            MultiBufferSource buffer, int packedLight) {
        Element element = entity.getElement();
        int color = element == null ? ElementColors.DEFAULT : ElementColors.get(element);
        float time = entity.tickCount + partialTick;

        poseStack.pushPose();
        poseStack.translate(0.0D, 0.42D + Math.sin(time * 0.1D) * 0.05D, 0.0D);
        poseStack.mulPose(Axis.YP.rotationDegrees(time * 3.0F));
        VertexConsumer consumer = buffer.getBuffer(RenderType.entityTranslucentEmissive(RenderShapes.WHITE_TEXTURE));

        // 外层柔和光晕
        RenderShapes.octahedron(poseStack, consumer, 0.33F, 0.47F,
                RenderShapes.lighten(color, 0.35F), 38, LightTexture.FULL_BRIGHT);
        // 主体晶体
        RenderShapes.octahedron(poseStack, consumer, 0.24F, 0.36F, color, 235, LightTexture.FULL_BRIGHT);
        // 内部高光核心
        RenderShapes.octahedron(poseStack, consumer, 0.11F, 0.17F,
                RenderShapes.lighten(color, 0.65F), 125, LightTexture.FULL_BRIGHT);
        poseStack.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(CrystallizeCrystalEntity entity) {
        return RenderShapes.WHITE_TEXTURE;
    }
}
