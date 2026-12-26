package com.chinaex123.elemental_conflux.client;

import com.chinaex123.elemental_conflux.ElementalConflux;
import com.chinaex123.elemental_conflux.common.entity.FrozenIceEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;

final class FrozenModelLayer<T extends LivingEntity, M extends EntityModel<T>> extends RenderLayer<T, M> {
    private static final ResourceLocation FROST = ElementalConflux.id("textures/entity/frozen_facets.png");

    private FrozenModelLayer(LivingEntityRenderer<T, M> renderer) {
        super(renderer);
    }

    static void install(EntityRenderer<?> renderer) {
        if (renderer instanceof LivingEntityRenderer<?, ?> living) attach(living);
    }

    private static <E extends LivingEntity, N extends EntityModel<E>> void attach(LivingEntityRenderer<E, N> renderer) {
        renderer.addLayer(new FrozenModelLayer<>(renderer));
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffer, int light, T entity, float swing,
            float amount, float partialTick, float age, float yaw, float pitch) {
        if (entity.getTicksFrozen() <= 0 || !entity.isAlive() || entity.isInvisible()) return;
        for (var ice : entity.level().getEntitiesOfClass(FrozenIceEntity.class, entity.getBoundingBox().inflate(0.6))) {
            if (ice.isRemoved() || ice.getTarget() != entity) continue;
            float growth = Math.min(1F, (ice.tickCount + partialTick + 1) / 5F);
            int alpha = Math.round(195 * growth);
            getParentModel().renderToBuffer(pose, buffer.getBuffer(RenderType.entityTranslucent(FROST)),
                    light, OverlayTexture.NO_OVERLAY, (alpha << 24) | 0xFFFFFF);
            return;
        }
    }
}
