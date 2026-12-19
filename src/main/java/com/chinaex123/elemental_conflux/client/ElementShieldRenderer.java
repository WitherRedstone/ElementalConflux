package com.chinaex123.elemental_conflux.client;

import com.chinaex123.elemental_conflux.ElementalConflux;
import com.chinaex123.elemental_conflux.api.ElementColors;
import com.chinaex123.elemental_conflux.common.attachment.ElementShield;
import com.chinaex123.elemental_conflux.client.element.Element;
import com.chinaex123.elemental_conflux.common.init.ModAttachments;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLivingEvent;

@EventBusSubscriber(modid = ElementalConflux.MODID, value = Dist.CLIENT)
public final class ElementShieldRenderer {

    @SubscribeEvent
    public static void onRenderLivingPost(RenderLivingEvent.Post<?, ?> event) {
        LivingEntity entity = event.getEntity();
        ElementShield shield = entity.getExistingDataOrNull(ModAttachments.ELEMENT_SHIELD);
        if (shield == null || !shield.isActive()) {
            return;
        }
        Element element = shield.getElement();
        if (element == null) {
            return;
        }

        int rgb = ElementColors.get(element);
        int r = (rgb >> 16) & 0xFF;
        int g = (rgb >> 8) & 0xFF;
        int b = rgb & 0xFF;
        int alpha = 210;

        PoseStack poseStack = event.getPoseStack();
        VertexConsumer consumer = event.getMultiBufferSource().getBuffer(RenderType.lines());
        float radius = Math.max(entity.getBbWidth() * 0.8F, 0.6F);
        float height = entity.getBbHeight();
        float centerY = height * 0.5F;
        float halfHeight = height * 0.55F + 0.05F;
        float bottomY = Math.max(0.05F, centerY - halfHeight);
        float topY = centerY + halfHeight;

        float topX = 0.0F;
        float topZ = 0.0F;
        float bottomX = 0.0F;
        float bottomZ = 0.0F;
        float[] ex = { radius, 0.0F, -radius, 0.0F };
        float[] ez = { 0.0F, radius, 0.0F, -radius };

        for (int i = 0; i < 4; i++) {
            int next = (i + 1) & 3;
            RenderShapes.line(poseStack, consumer, topX, topY, topZ, ex[i], centerY, ez[i], r, g, b, alpha);
            RenderShapes.line(poseStack, consumer, bottomX, bottomY, bottomZ, ex[i], centerY, ez[i], r, g, b, alpha);
            RenderShapes.line(poseStack, consumer, ex[i], centerY, ez[i], ex[next], centerY, ez[next], r, g, b, alpha);
        }
    }
}
