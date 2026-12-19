package com.chinaex123.elemental_conflux.client;

import com.chinaex123.elemental_conflux.common.entity.QuickenEffectEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public final class QuickenEffectRenderer extends EntityRenderer<QuickenEffectEntity> {
    private static final int GLOW_COLOR = 0x7C3AED;
    private static final int CORE_COLOR = 0xD8B4FE;
    private static final int STRAND_COUNT = 4;
    private static final int SEGMENTS = 16;

    public QuickenEffectRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(QuickenEffectEntity entity, float entityYaw, float partialTick, PoseStack poseStack,
            MultiBufferSource buffer, int packedLight) {
        float time = entity.tickCount + partialTick;
        int lifetime = Math.max(1, entity.getLifetime());
        float progress = Math.min(1.0F, time / (float) lifetime);
        if (progress >= 1.0F) {
            return;
        }
        float fade = Math.min(1.0F, time / 6.0F) * Math.min(1.0F, (lifetime - time) / 10.0F);
        if (fade <= 0.01F) {
            return;
        }

        float radius = entity.getRadius();
        float height = entity.getHeight();
        float verticalHalf = Math.max(0.24F, height * 0.34F);
        float seedTime = (float) Math.floor(time * 0.6F);
        VertexConsumer consumer = buffer.getBuffer(RenderType.entityTranslucentEmissive(RenderShapes.WHITE_TEXTURE));

        poseStack.pushPose();
        for (int strand = 0; strand < STRAND_COUNT; strand++) {
            float phase = strand * (float) (Math.PI * 2.0D / STRAND_COUNT) + time * 0.11F + strand * 0.7F;
            float pulse = 0.78F + 0.22F * (float) Math.sin(time * 0.75F + strand * 1.9F);
            float glowAlpha = Math.max(0.0F, Math.min(1.0F, fade * pulse * 0.24F));
            float coreAlpha = Math.max(0.0F, Math.min(1.0F, fade * pulse));

            float[] px = new float[SEGMENTS + 1];
            float[] py = new float[SEGMENTS + 1];
            float[] pz = new float[SEGMENTS + 1];
            for (int i = 0; i <= SEGMENTS; i++) {
                double angle = phase + Math.PI * 2.0D * i / SEGMENTS;
                float n1 = noise(strand * 17.13F + i * 3.71F + seedTime * 7.3F);
                float n2 = noise(strand * 9.37F + i * 5.19F + seedTime * 11.1F);
                float r = radius * (1.0F + n1 * 0.12F) + 0.04F;
                px[i] = (float) Math.cos(angle) * r + n1 * 0.035F;
                pz[i] = (float) Math.sin(angle) * r + n2 * 0.035F;
                py[i] = (float) Math.sin(angle * 1.5D + strand * 1.9D + time * 0.3D) * verticalHalf * 0.62F
                        + (strand - 1.5F) * 0.045F + n2 * 0.045F;
            }

            for (int i = 0; i < SEGMENTS; i++) {
                int j = i + 1;
                if (noise(strand * 31.7F + i * 7.13F + seedTime * 13.7F) > 0.82F) {
                    continue;
                }
                RenderShapes.ribbon(poseStack, consumer, px[i], py[i], pz[i], px[j], py[j], pz[j],
                        0.075F, GLOW_COLOR, Math.round(glowAlpha * 255.0F), LightTexture.FULL_BRIGHT);
                RenderShapes.ribbon(poseStack, consumer, px[i], py[i], pz[i], px[j], py[j], pz[j],
                        0.028F, CORE_COLOR, Math.round(coreAlpha * 225.0F), LightTexture.FULL_BRIGHT);

                if (i == 4 || i == 11) {
                    float bx = px[i] + px[i] * 0.18F + noise(i * 4.1F + strand * 3.3F + seedTime) * 0.12F;
                    float by = py[i] + 0.16F + noise(i * 2.7F + strand * 8.1F + seedTime) * 0.10F;
                    float bz = pz[i] + pz[i] * 0.18F + noise(i * 6.3F + strand * 5.7F + seedTime) * 0.12F;
                    float bx2 = bx + px[i] * 0.16F + noise(i * 9.1F + seedTime) * 0.08F;
                    float by2 = by + 0.12F;
                    float bz2 = bz + pz[i] * 0.16F + noise(i * 8.3F + seedTime) * 0.08F;
                    RenderShapes.ribbon(poseStack, consumer, px[i], py[i], pz[i], bx, by, bz,
                            0.05F, GLOW_COLOR, Math.round(glowAlpha * 200.0F), LightTexture.FULL_BRIGHT);
                    RenderShapes.ribbon(poseStack, consumer, px[i], py[i], pz[i], bx, by, bz,
                            0.02F, CORE_COLOR, Math.round(coreAlpha * 160.0F), LightTexture.FULL_BRIGHT);
                    RenderShapes.ribbon(poseStack, consumer, bx, by, bz, bx2, by2, bz2,
                            0.018F, CORE_COLOR, Math.round(coreAlpha * 130.0F), LightTexture.FULL_BRIGHT);
                }
            }
        }

        poseStack.popPose();
    }

    private static float noise(float x) {
        float value = (float) Math.sin(x * 12.9898F) * 43758.5453F;
        return (value - (float) Math.floor(value)) * 2.0F - 1.0F;
    }

    @Override
    public ResourceLocation getTextureLocation(QuickenEffectEntity entity) {
        return RenderShapes.WHITE_TEXTURE;
    }
}
