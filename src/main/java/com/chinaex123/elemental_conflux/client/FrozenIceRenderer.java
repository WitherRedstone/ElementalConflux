package com.chinaex123.elemental_conflux.client;

import com.chinaex123.elemental_conflux.common.entity.FrozenIceEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public final class FrozenIceRenderer extends EntityRenderer<FrozenIceEntity> {
    private static final ResourceLocation ICE_TEXTURE = ResourceLocation.withDefaultNamespace("textures/block/ice.png");

    public FrozenIceRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(FrozenIceEntity entity, float entityYaw, float partialTick, PoseStack poseStack,
            MultiBufferSource buffer, int packedLight) {
        float halfWidth = entity.getBbWidth() * 0.5F;
        float height = entity.getBbHeight();
        VertexConsumer iceConsumer = buffer.getBuffer(RenderType.entityTranslucent(ICE_TEXTURE));
        RenderShapes.box(poseStack, iceConsumer, halfWidth, height, 205, 232, 255, 190, packedLight);

        VertexConsumer lineConsumer = buffer.getBuffer(RenderType.lines());
        int r = 225;
        int g = 245;
        int b = 255;
        int a = 220;
        float hw = halfWidth + 0.002F;
        float hh = height + 0.002F;
        RenderShapes.line(poseStack, lineConsumer, -hw, 0, hw, hw, 0, hw, r, g, b, a);
        RenderShapes.line(poseStack, lineConsumer, hw, 0, hw, hw, 0, -hw, r, g, b, a);
        RenderShapes.line(poseStack, lineConsumer, hw, 0, -hw, -hw, 0, -hw, r, g, b, a);
        RenderShapes.line(poseStack, lineConsumer, -hw, 0, -hw, -hw, 0, hw, r, g, b, a);
        RenderShapes.line(poseStack, lineConsumer, -hw, hh, hw, hw, hh, hw, r, g, b, a);
        RenderShapes.line(poseStack, lineConsumer, hw, hh, hw, hw, hh, -hw, r, g, b, a);
        RenderShapes.line(poseStack, lineConsumer, hw, hh, -hw, -hw, hh, -hw, r, g, b, a);
        RenderShapes.line(poseStack, lineConsumer, -hw, hh, -hw, -hw, hh, hw, r, g, b, a);
        RenderShapes.line(poseStack, lineConsumer, -hw, 0, hw, -hw, hh, hw, r, g, b, a);
        RenderShapes.line(poseStack, lineConsumer, hw, 0, hw, hw, hh, hw, r, g, b, a);
        RenderShapes.line(poseStack, lineConsumer, hw, 0, -hw, hw, hh, -hw, r, g, b, a);
        RenderShapes.line(poseStack, lineConsumer, -hw, 0, -hw, -hw, hh, -hw, r, g, b, a);
    }

    @Override
    public ResourceLocation getTextureLocation(FrozenIceEntity entity) {
        return ICE_TEXTURE;
    }
}
