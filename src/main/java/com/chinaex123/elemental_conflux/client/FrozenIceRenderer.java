package com.chinaex123.elemental_conflux.client;

import com.chinaex123.elemental_conflux.common.entity.FrozenIceEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public final class FrozenIceRenderer extends EntityRenderer<FrozenIceEntity> {
    public FrozenIceRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(FrozenIceEntity ice, float yaw, float partialTick, PoseStack stack,
            MultiBufferSource buffer, int light) {
        var target = ice.getTarget();
        var mc = Minecraft.getInstance();
        if (target != null && (!target.isAlive()
                || (target == mc.getCameraEntity() && mc.options.getCameraType().isFirstPerson()))) return;

        float width = target == null ? ice.getBbWidth() : target.getBbWidth();
        float height = target == null ? ice.getBbHeight() : target.getBbHeight();
        boolean fallback = target == null || !(mc.getEntityRenderDispatcher().getRenderer(target)
                instanceof LivingEntityRenderer<?, ?>);
        stack.pushPose();
        if (target != null) {
            var offset = target.getPosition(partialTick).subtract(ice.getPosition(partialTick));
            stack.translate(offset.x, offset.y, offset.z);
        }
        var vertices = buffer.getBuffer(RenderType.entityTranslucentEmissive(RenderShapes.WHITE_TEXTURE));
        var pose = stack.last();
        IceSculpture.draw((x, y, z, rgb, alpha) -> vertices.addVertex(pose.pose(), x, y, z)
                        .setColor(rgb >> 16 & 255, rgb >> 8 & 255, rgb & 255, alpha)
                        .setUv(0.5F, 0.5F).setOverlay(OverlayTexture.NO_OVERLAY)
                        .setLight(LightTexture.FULL_BRIGHT).setNormal(pose, 0, 1, 0),
                width, height, ice.tickCount + partialTick, ice.getId(), fallback);
        stack.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(FrozenIceEntity ice) {
        return RenderShapes.WHITE_TEXTURE;
    }
}
