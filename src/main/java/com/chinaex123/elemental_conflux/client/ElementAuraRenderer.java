package com.chinaex123.elemental_conflux.client;

import com.chinaex123.elemental_conflux.ElementalConflux;
import com.chinaex123.elemental_conflux.api.ElementAuras;
import com.chinaex123.elemental_conflux.client.element.Element;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import org.joml.Matrix4f;

import java.util.List;

@EventBusSubscriber(modid = ElementalConflux.MODID, value = Dist.CLIENT)
public final class ElementAuraRenderer {
    private static final float ICON_SIZE = 0.50F;
    private static final float ICON_SPACING = ICON_SIZE * 1.05F;
    private static final float HEIGHT_OFFSET = 0.50F;
    private static final float BOB_AMPLITUDE = 0.04F;
    private static final float BOB_SPEED = 0.15F;

    @SubscribeEvent
    public static void onRenderLivingPost(RenderLivingEvent.Post<?, ?> event) {
        LivingEntity entity = event.getEntity();
        List<Element> elements = ElementAuras.getElements(entity);
        if (elements.isEmpty()) {
            return;
        }

        EntityRenderDispatcher dispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
        PoseStack poseStack = event.getPoseStack();
        float bob = (float) Math.sin((entity.tickCount + event.getPartialTick()) * BOB_SPEED) * BOB_AMPLITUDE;
        int count = elements.size();

        for (int i = 0; i < count; i++) {
            Element element = elements.get(i);
            float offsetX = (i - (count - 1) / 2.0F) * ICON_SPACING;

            poseStack.pushPose();
            poseStack.translate(0.0F, entity.getBbHeight() + HEIGHT_OFFSET + bob, 0.0F);
            poseStack.mulPose(dispatcher.cameraOrientation());
            poseStack.translate(offsetX, 0.0F, 0.0F);
            poseStack.scale(ICON_SIZE, -ICON_SIZE, ICON_SIZE);

            Matrix4f pose = poseStack.last().pose();
            VertexConsumer consumer = event.getMultiBufferSource().getBuffer(RenderType.entityTranslucent(element.icon()));
            addIconVertex(consumer, poseStack, pose, -0.5F, -0.5F, 0.0F, 0.0F, 255);
            addIconVertex(consumer, poseStack, pose, -0.5F, 0.5F, 0.0F, 1.0F, 255);
            addIconVertex(consumer, poseStack, pose, 0.5F, 0.5F, 1.0F, 1.0F, 255);
            addIconVertex(consumer, poseStack, pose, 0.5F, -0.5F, 1.0F, 0.0F, 255);
            poseStack.popPose();
        }
    }

    private static void addIconVertex(VertexConsumer consumer, PoseStack poseStack, Matrix4f pose,
            float x, float y, float u, float v, int alpha) {
        consumer.addVertex(pose, x, y, 0.0F)
                .setColor(255, 255, 255, alpha)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(LightTexture.FULL_BRIGHT)
                .setNormal(poseStack.last(), 0.0F, 0.0F, 1.0F);
    }
}
