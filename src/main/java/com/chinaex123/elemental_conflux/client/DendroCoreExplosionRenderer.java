package com.chinaex123.elemental_conflux.client;

import com.chinaex123.elemental_conflux.common.entity.DendroCoreExplosionEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.chinaex123.elemental_conflux.common.reaction.OverloadedReaction;
import com.chinaex123.elemental_conflux.common.reaction.ElementReaction;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public final class DendroCoreExplosionRenderer extends EntityRenderer<DendroCoreExplosionEntity> {
    private static final ElementReaction[] REACTIONS = ElementReaction.values();

    public DendroCoreExplosionRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(DendroCoreExplosionEntity entity, float entityYaw, float partialTick, PoseStack poseStack,
            MultiBufferSource buffer, int packedLight) {
        double t = (entity.tickCount + partialTick) / DendroCoreExplosionEntity.LIFETIME_TICKS;
        if (t >= 1) return;
        int id = entity.effectId();
        boolean core = id < 0;
        int index = core ? -1 - id : id;
        if (index >= REACTIONS.length) return;
        int tint = entity.getColor();
        ElementReaction reaction = REACTIONS[index];
        var vertices = buffer.getBuffer(RenderType.entityTranslucentEmissive(RenderShapes.WHITE_TEXTURE));
        poseStack.pushPose();
        float scale = entity.getRadius();
        if (!core && reaction != ElementReaction.OVERLOADED) poseStack.scale(scale, scale, scale);
        double radius = core ? scale : OverloadedReaction.RADIUS;
        new ReactionArt(new Mesh(poseStack, vertices), t, entity.getId()).draw(reaction, tint, radius, core);
        poseStack.popPose();
    }

    private record Mesh(PoseStack pose, VertexConsumer vertices) implements ReactionArt.Sink {
        @Override
        public void line(double x, double y, double z, double u, double v, double w,
                double width, int color, int alpha) {
            RenderShapes.ribbon(pose, vertices, (float)x, (float)y, (float)z, (float)u, (float)v, (float)w,
                    (float)width, color, alpha, LightTexture.FULL_BRIGHT);
        }

        @Override
        public void gem(double x, double y, double z, double width, double height, double tilt, int color, int alpha) {
            if (width < 0.001 || alpha <= 0) return;
            pose.pushPose();
            pose.translate(x, y, z);
            pose.mulPose(Axis.YP.rotation((float)-Math.atan2(z, x)));
            pose.mulPose(Axis.ZP.rotation((float)-tilt));
            RenderShapes.octahedron(pose, vertices, (float)width, (float)height, color, alpha, LightTexture.FULL_BRIGHT);
            pose.popPose();
        }
    }

    @Override
    public ResourceLocation getTextureLocation(DendroCoreExplosionEntity entity) {
        return RenderShapes.WHITE_TEXTURE;
    }
}
