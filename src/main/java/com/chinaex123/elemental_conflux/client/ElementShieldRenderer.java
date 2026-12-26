package com.chinaex123.elemental_conflux.client;

import com.chinaex123.elemental_conflux.ElementalConflux;
import com.chinaex123.elemental_conflux.api.ElementColors;
import com.chinaex123.elemental_conflux.common.attachment.ElementShield;
import com.chinaex123.elemental_conflux.common.init.ModAttachments;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLivingEvent;

@EventBusSubscriber(modid = ElementalConflux.MODID, value = Dist.CLIENT)
public final class ElementShieldRenderer {
    private static final ShieldSphere SPHERE = new ShieldSphere();

    @SubscribeEvent
    public static void onRenderLivingPost(RenderLivingEvent.Post<?, ?> event) {
        LivingEntity entity = event.getEntity();
        ElementShield shield = entity.getExistingDataOrNull(ModAttachments.ELEMENT_SHIELD);
        if (shield == null || !shield.isActive() || shield.getElement() == null) return;

        float height = entity.getBbHeight();
        float radius = ShieldSphere.radius(entity.getBbWidth(), height);
        Vec3 center = entity.getPosition(event.getPartialTick()).add(0, height * 0.5, 0);
        Vec3 camera = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        Vec3 view = camera.subtract(center).scale(1.0 / radius);
        if (view.lengthSqr() <= 1.0) return;

        PoseStack stack = event.getPoseStack();
        VertexConsumer buffer = event.getMultiBufferSource()
                .getBuffer(RenderType.entityTranslucentEmissive(RenderShapes.WHITE_TEXTURE));
        stack.pushPose();
        stack.translate(0, height * 0.5F, 0);
        stack.scale(radius, radius, radius);
        PoseStack.Pose pose = stack.last();
        SPHERE.draw((float) view.x, (float) view.y, (float) view.z, ElementColors.get(shield.getElement()),
                (x, y, z, r, g, b, a) -> buffer.addVertex(pose.pose(), x, y, z)
                        .setColor(r, g, b, a).setUv(0.5F, 0.5F)
                        .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT)
                        .setNormal(pose, x, y, z));
        stack.popPose();
    }
}
