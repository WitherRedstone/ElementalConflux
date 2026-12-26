package com.chinaex123.elemental_conflux.client;

import com.chinaex123.elemental_conflux.ElementalConflux;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;

final class RenderShapes {
    static final ResourceLocation WHITE_TEXTURE = ElementalConflux.id("textures/misc/white.png");

    static void diamond(PoseStack poseStack, VertexConsumer consumer, float halfWidth, float halfHeight,
            int rgb, int alpha, int light) {
        int r = (rgb >> 16) & 0xFF;
        int g = (rgb >> 8) & 0xFF;
        int b = rgb & 0xFF;
        Matrix4f pose = poseStack.last().pose();
        PoseStack.Pose last = poseStack.last();

        // XY 平面
        quadVertex(consumer, pose, last, 0.0F, halfHeight, 0.0F, 0.5F, 0.0F, r, g, b, alpha, light, 0.0F, 0.0F, 1.0F);
        quadVertex(consumer, pose, last, halfWidth, 0.0F, 0.0F, 1.0F, 0.5F, r * 4 / 5, g * 4 / 5, b * 4 / 5, alpha, light, 0.0F, 0.0F, 1.0F);
        quadVertex(consumer, pose, last, 0.0F, -halfHeight, 0.0F, 0.5F, 1.0F, r * 3 / 5, g * 3 / 5, b * 3 / 5, alpha, light, 0.0F, 0.0F, 1.0F);
        quadVertex(consumer, pose, last, -halfWidth, 0.0F, 0.0F, 0.0F, 0.5F, r * 4 / 5, g * 4 / 5, b * 4 / 5, alpha, light, 0.0F, 0.0F, 1.0F);

        // ZY 平面
        quadVertex(consumer, pose, last, 0.0F, halfHeight, 0.0F, 0.5F, 0.0F, r, g, b, alpha, light, 1.0F, 0.0F, 0.0F);
        quadVertex(consumer, pose, last, 0.0F, 0.0F, halfWidth, 1.0F, 0.5F, r * 4 / 5, g * 4 / 5, b * 4 / 5, alpha, light, 1.0F, 0.0F, 0.0F);
        quadVertex(consumer, pose, last, 0.0F, -halfHeight, 0.0F, 0.5F, 1.0F, r * 3 / 5, g * 3 / 5, b * 3 / 5, alpha, light, 1.0F, 0.0F, 0.0F);
        quadVertex(consumer, pose, last, 0.0F, 0.0F, -halfWidth, 0.0F, 0.5F, r * 4 / 5, g * 4 / 5, b * 4 / 5, alpha, light, 1.0F, 0.0F, 0.0F);
    }

    static void box(PoseStack poseStack, VertexConsumer consumer, float halfWidth, float height,
            int r, int g, int b, int alpha, int light) {
        Matrix4f pose = poseStack.last().pose();
        PoseStack.Pose last = poseStack.last();

        // 前（+Z）
        quadVertex(consumer, pose, last, -halfWidth, 0.0F, halfWidth, 0.0F, 1.0F, r, g, b, alpha, light, 0.0F, 0.0F, 1.0F);
        quadVertex(consumer, pose, last, halfWidth, 0.0F, halfWidth, 1.0F, 1.0F, r, g, b, alpha, light, 0.0F, 0.0F, 1.0F);
        quadVertex(consumer, pose, last, halfWidth, height, halfWidth, 1.0F, 0.0F, r, g, b, alpha, light, 0.0F, 0.0F, 1.0F);
        quadVertex(consumer, pose, last, -halfWidth, height, halfWidth, 0.0F, 0.0F, r, g, b, alpha, light, 0.0F, 0.0F, 1.0F);
        // 后（-Z）
        quadVertex(consumer, pose, last, halfWidth, 0.0F, -halfWidth, 0.0F, 1.0F, r, g, b, alpha, light, 0.0F, 0.0F, -1.0F);
        quadVertex(consumer, pose, last, -halfWidth, 0.0F, -halfWidth, 1.0F, 1.0F, r, g, b, alpha, light, 0.0F, 0.0F, -1.0F);
        quadVertex(consumer, pose, last, -halfWidth, height, -halfWidth, 1.0F, 0.0F, r, g, b, alpha, light, 0.0F, 0.0F, -1.0F);
        quadVertex(consumer, pose, last, halfWidth, height, -halfWidth, 0.0F, 0.0F, r, g, b, alpha, light, 0.0F, 0.0F, -1.0F);
        // 右（+X）
        quadVertex(consumer, pose, last, halfWidth, 0.0F, halfWidth, 0.0F, 1.0F, r, g, b, alpha, light, 1.0F, 0.0F, 0.0F);
        quadVertex(consumer, pose, last, halfWidth, 0.0F, -halfWidth, 1.0F, 1.0F, r, g, b, alpha, light, 1.0F, 0.0F, 0.0F);
        quadVertex(consumer, pose, last, halfWidth, height, -halfWidth, 1.0F, 0.0F, r, g, b, alpha, light, 1.0F, 0.0F, 0.0F);
        quadVertex(consumer, pose, last, halfWidth, height, halfWidth, 0.0F, 0.0F, r, g, b, alpha, light, 1.0F, 0.0F, 0.0F);
        // 左（-X）
        quadVertex(consumer, pose, last, -halfWidth, 0.0F, -halfWidth, 0.0F, 1.0F, r, g, b, alpha, light, -1.0F, 0.0F, 0.0F);
        quadVertex(consumer, pose, last, -halfWidth, 0.0F, halfWidth, 1.0F, 1.0F, r, g, b, alpha, light, -1.0F, 0.0F, 0.0F);
        quadVertex(consumer, pose, last, -halfWidth, height, halfWidth, 1.0F, 0.0F, r, g, b, alpha, light, -1.0F, 0.0F, 0.0F);
        quadVertex(consumer, pose, last, -halfWidth, height, -halfWidth, 0.0F, 0.0F, r, g, b, alpha, light, -1.0F, 0.0F, 0.0F);
        // 上（+Y）
        quadVertex(consumer, pose, last, -halfWidth, height, halfWidth, 0.0F, 1.0F, r, g, b, alpha, light, 0.0F, 1.0F, 0.0F);
        quadVertex(consumer, pose, last, halfWidth, height, halfWidth, 1.0F, 1.0F, r, g, b, alpha, light, 0.0F, 1.0F, 0.0F);
        quadVertex(consumer, pose, last, halfWidth, height, -halfWidth, 1.0F, 0.0F, r, g, b, alpha, light, 0.0F, 1.0F, 0.0F);
        quadVertex(consumer, pose, last, -halfWidth, height, -halfWidth, 0.0F, 0.0F, r, g, b, alpha, light, 0.0F, 1.0F, 0.0F);
        // 下（-Y）
        quadVertex(consumer, pose, last, -halfWidth, 0.0F, -halfWidth, 0.0F, 1.0F, r, g, b, alpha, light, 0.0F, -1.0F, 0.0F);
        quadVertex(consumer, pose, last, halfWidth, 0.0F, -halfWidth, 1.0F, 1.0F, r, g, b, alpha, light, 0.0F, -1.0F, 0.0F);
        quadVertex(consumer, pose, last, halfWidth, 0.0F, halfWidth, 1.0F, 0.0F, r, g, b, alpha, light, 0.0F, -1.0F, 0.0F);
        quadVertex(consumer, pose, last, -halfWidth, 0.0F, halfWidth, 0.0F, 0.0F, r, g, b, alpha, light, 0.0F, -1.0F, 0.0F);
    }

    static void windRing(PoseStack poseStack, VertexConsumer consumer, float radius, int rgb,
            float alphaFactor, float rotation, float time, int light) {
        int r = (rgb >> 16) & 0xFF;
        int g = (rgb >> 8) & 0xFF;
        int b = rgb & 0xFF;
        Matrix4f pose = poseStack.last().pose();
        PoseStack.Pose last = poseStack.last();
        int segments = 36;
        float band = 0.085F;

        for (int i = 0; i < segments; i++) {
            double a1 = rotation + Math.PI * 2.0D * i / segments;
            double a2 = rotation + Math.PI * 2.0D * (i + 1) / segments;
            float rr1 = radius + (float) Math.sin(a1 * 2.0D - time * 0.9D) * 0.04F;
            float rr2 = radius + (float) Math.sin(a2 * 2.0D - time * 0.9D) * 0.04F;
            float x1 = (float) Math.cos(a1) * rr1;
            float z1 = (float) Math.sin(a1) * rr1;
            float x2 = (float) Math.cos(a2) * rr2;
            float z2 = (float) Math.sin(a2) * rr2;
            float y1 = (float) Math.sin(a1 * 2.0D + time * 1.1D) * 0.10F;
            float y2 = (float) Math.sin(a2 * 2.0D + time * 1.1D) * 0.10F;

            float highlight1 = 0.55F + 0.45F * (float) Math.pow(Math.max(0.0D, Math.cos(a1 - rotation * 1.6D)), 2.0D);
            float highlight2 = 0.55F + 0.45F * (float) Math.pow(Math.max(0.0D, Math.cos(a2 - rotation * 1.6D)), 2.0D);
            int midAlpha1 = Math.min(255, Math.round(215.0F * alphaFactor * highlight1));
            int midAlpha2 = Math.min(255, Math.round(215.0F * alphaFactor * highlight2));
            int edgeAlpha1 = Math.min(255, Math.round(28.0F * alphaFactor * highlight1));
            int edgeAlpha2 = Math.min(255, Math.round(28.0F * alphaFactor * highlight2));

            // 下半条带（边缘透明过渡到中心高亮）
            quadVertex(consumer, pose, last, x1, y1 - band, z1, 0.5F, 0.5F, r, g, b, edgeAlpha1, light, 0.0F, 1.0F, 0.0F);
            quadVertex(consumer, pose, last, x2, y2 - band, z2, 0.5F, 0.5F, r, g, b, edgeAlpha2, light, 0.0F, 1.0F, 0.0F);
            quadVertex(consumer, pose, last, x2, y2, z2, 0.5F, 0.5F, r, g, b, midAlpha2, light, 0.0F, 1.0F, 0.0F);
            quadVertex(consumer, pose, last, x1, y1, z1, 0.5F, 0.5F, r, g, b, midAlpha1, light, 0.0F, 1.0F, 0.0F);
            // 上半条带
            quadVertex(consumer, pose, last, x1, y1, z1, 0.5F, 0.5F, r, g, b, midAlpha1, light, 0.0F, 1.0F, 0.0F);
            quadVertex(consumer, pose, last, x2, y2, z2, 0.5F, 0.5F, r, g, b, midAlpha2, light, 0.0F, 1.0F, 0.0F);
            quadVertex(consumer, pose, last, x2, y2 + band, z2, 0.5F, 0.5F, r, g, b, edgeAlpha2, light, 0.0F, 1.0F, 0.0F);
            quadVertex(consumer, pose, last, x1, y1 + band, z1, 0.5F, 0.5F, r, g, b, edgeAlpha1, light, 0.0F, 1.0F, 0.0F);
        }
    }

    static void line(PoseStack poseStack, VertexConsumer consumer, float x1, float y1, float z1,
            float x2, float y2, float z2, int r, int g, int b, int alpha) {
        PoseStack.Pose last = poseStack.last();
        consumer.addVertex(last, x1, y1, z1).setColor(r, g, b, alpha).setNormal(last, 0.0F, 1.0F, 0.0F);
        consumer.addVertex(last, x2, y2, z2).setColor(r, g, b, alpha).setNormal(last, 0.0F, 1.0F, 0.0F);
    }

    static int lighten(int rgb, float factor) {
        int r = (rgb >> 16) & 0xFF;
        int g = (rgb >> 8) & 0xFF;
        int b = rgb & 0xFF;
        r = Math.min(255, Math.round(r + (255 - r) * factor));
        g = Math.min(255, Math.round(g + (255 - g) * factor));
        b = Math.min(255, Math.round(b + (255 - b) * factor));
        return (r << 16) | (g << 8) | b;
    }

    static void octahedron(PoseStack poseStack, VertexConsumer consumer, float halfWidth, float halfHeight,
            int rgb, int alpha, int light) {
        int r = (rgb >> 16) & 0xFF;
        int g = (rgb >> 8) & 0xFF;
        int b = rgb & 0xFF;
        Matrix4f pose = poseStack.last().pose();
        PoseStack.Pose last = poseStack.last();
        float[][] equator = {
                { halfWidth, 0.0F },
                { 0.0F, halfWidth },
                { -halfWidth, 0.0F },
                { 0.0F, -halfWidth }
        };
        float[] shades = { 1.0F, 0.72F, 0.9F, 0.62F };

        for (int i = 0; i < 4; i++) {
            float[] e1 = equator[i];
            float[] e2 = equator[(i + 1) % 4];
            float topShade = shades[i];
            float bottomShade = shades[(i + 2) % 4];

            // 上半三角面
            triangleAsQuad(consumer, pose, last,
                    0.0F, halfHeight, 0.0F,
                    e1[0], 0.0F, e1[1],
                    e2[0], 0.0F, e2[1],
                    r, g, b, alpha, light, topShade);
            // 下半三角面
            triangleAsQuad(consumer, pose, last,
                    0.0F, -halfHeight, 0.0F,
                    e2[0], 0.0F, e2[1],
                    e1[0], 0.0F, e1[1],
                    r, g, b, alpha, light, bottomShade);
        }
    }

    static void dendroCore(PoseStack poseStack, VertexConsumer consumer, float scale, int rgb, int alpha, int light) {
        int r = (rgb >> 16) & 0xFF;
        int g = (rgb >> 8) & 0xFF;
        int b = rgb & 0xFF;
        int centerR = Math.min(255, r + 40);
        int centerG = Math.min(255, g + 30);
        int centerB = Math.min(255, b + 28);
        int midR = Math.min(255, r + 18);
        int midG = Math.min(255, g + 16);
        int midB = Math.min(255, b + 14);
        int edgeR = r * 3 / 4;
        int edgeG = g * 3 / 4;
        int edgeB = b * 3 / 4;
        int backEdgeR = r * 3 / 5;
        int backEdgeG = g * 3 / 5;
        int backEdgeB = b * 3 / 5;
        int backMidR = r * 7 / 10;
        int backMidG = g * 7 / 10;
        int backMidB = b * 7 / 10;
        int backCenterR = r * 4 / 5;
        int backCenterG = g * 4 / 5;
        int backCenterB = b * 4 / 5;

        Matrix4f pose = poseStack.last().pose();
        PoseStack.Pose last = poseStack.last();
        int segments = 20;
        float[] xs = new float[segments];
        float[] ys = new float[segments];
        for (int i = 0; i < segments; i++) {
            double t = Math.PI * 2.0D * i / segments;
            double sin = Math.sin(t);
            double x = sin * sin * sin;
            double y = (13.0D * Math.cos(t) - 5.0D * Math.cos(2.0D * t)
                    - 2.0D * Math.cos(3.0D * t) - Math.cos(4.0D * t)) / 16.0D;
            xs[i] = (float) (x * scale);
            ys[i] = (float) ((y + 0.32D) * scale);
        }

        float depth = scale * 0.55F;
        float innerDepth = depth * 0.62F;
        float innerFactor = 0.55F;
        for (int i = 0; i < segments; i++) {
            int j = (i + 1) % segments;
            float ixs = xs[i] * innerFactor;
            float iys = ys[i] * innerFactor;
            float jxs = xs[j] * innerFactor;
            float jys = ys[j] * innerFactor;

            // 正面外层曲面
            quadGradient(consumer, pose, last,
                    xs[i], ys[i], 0.0F, edgeR, edgeG, edgeB,
                    xs[j], ys[j], 0.0F, edgeR, edgeG, edgeB,
                    jxs, jys, innerDepth, midR, midG, midB,
                    ixs, iys, innerDepth, midR, midG, midB,
                    alpha, light);
            // 正面内层曲面到中心
            triangleGradient(consumer, pose, last,
                    ixs, iys, innerDepth, midR, midG, midB,
                    jxs, jys, innerDepth, midR, midG, midB,
                    0.0F, 0.0F, depth, centerR, centerG, centerB,
                    alpha, light);
            // 背面外层曲面
            quadGradient(consumer, pose, last,
                    xs[j], ys[j], 0.0F, backEdgeR, backEdgeG, backEdgeB,
                    xs[i], ys[i], 0.0F, backEdgeR, backEdgeG, backEdgeB,
                    ixs, iys, -innerDepth, backMidR, backMidG, backMidB,
                    jxs, jys, -innerDepth, backMidR, backMidG, backMidB,
                    alpha, light);
            // 背面内层曲面到中心
            triangleGradient(consumer, pose, last,
                    jxs, jys, -innerDepth, backMidR, backMidG, backMidB,
                    ixs, iys, -innerDepth, backMidR, backMidG, backMidB,
                    0.0F, 0.0F, -depth, backCenterR, backCenterG, backCenterB,
                    alpha, light);
        }
    }

    static void sphere(PoseStack poseStack, VertexConsumer consumer, float radius, int rgb, int alpha, int light) {
        int r = (rgb >> 16) & 0xFF;
        int g = (rgb >> 8) & 0xFF;
        int b = rgb & 0xFF;
        Matrix4f pose = poseStack.last().pose();
        PoseStack.Pose last = poseStack.last();
        int stacks = 6;
        int slices = 12;

        for (int stack = 0; stack < stacks; stack++) {
            double lat1 = Math.PI * 0.5D - Math.PI * stack / stacks;
            double lat2 = Math.PI * 0.5D - Math.PI * (stack + 1) / stacks;
            for (int slice = 0; slice < slices; slice++) {
                double lon1 = Math.PI * 2.0D * slice / slices;
                double lon2 = Math.PI * 2.0D * (slice + 1) / slices;

                float x11 = (float) (Math.cos(lat1) * Math.cos(lon1) * radius);
                float y11 = (float) (Math.sin(lat1) * radius);
                float z11 = (float) (Math.cos(lat1) * Math.sin(lon1) * radius);
                float x12 = (float) (Math.cos(lat1) * Math.cos(lon2) * radius);
                float y12 = y11;
                float z12 = (float) (Math.cos(lat1) * Math.sin(lon2) * radius);
                float x22 = (float) (Math.cos(lat2) * Math.cos(lon2) * radius);
                float y22 = (float) (Math.sin(lat2) * radius);
                float z22 = (float) (Math.cos(lat2) * Math.sin(lon2) * radius);
                float x21 = (float) (Math.cos(lat2) * Math.cos(lon1) * radius);
                float y21 = y22;
                float z21 = (float) (Math.cos(lat2) * Math.sin(lon1) * radius);

                quadVertex(consumer, pose, last, x11, y11, z11, 0.5F, 0.5F, r, g, b, alpha, light, 0.0F, 1.0F, 0.0F);
                quadVertex(consumer, pose, last, x12, y12, z12, 0.5F, 0.5F, r, g, b, alpha, light, 0.0F, 1.0F, 0.0F);
                quadVertex(consumer, pose, last, x22, y22, z22, 0.5F, 0.5F, r, g, b, alpha, light, 0.0F, 1.0F, 0.0F);
                quadVertex(consumer, pose, last, x21, y21, z21, 0.5F, 0.5F, r, g, b, alpha, light, 0.0F, 1.0F, 0.0F);
            }
        }
    }

    /**
     * 绘制一条发光的细长丝带（用于闪电、能量弧等），由两个交叉平面组成，任何角度都可见。
     */
    static void ribbon(PoseStack poseStack, VertexConsumer consumer, float x1, float y1, float z1,
            float x2, float y2, float z2, float halfWidth, int rgb, int alpha, int light) {
        if (alpha <= 0) {
            return;
        }
        float dx = x2 - x1;
        float dy = y2 - y1;
        float dz = z2 - z1;
        float length = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (length < 1.0E-4F || halfWidth <= 0.0F) {
            return;
        }
        dx /= length;
        dy /= length;
        dz /= length;

        float hx = 0.0F;
        float hy = 1.0F;
        float hz = 0.0F;
        if (Math.abs(dy) > 0.9F) {
            hx = 1.0F;
            hy = 0.0F;
        }
        // u = normalize(d × h)
        float ux = dy * hz - dz * hy;
        float uy = dz * hx - dx * hz;
        float uz = dx * hy - dy * hx;
        float ulen = (float) Math.sqrt(ux * ux + uy * uy + uz * uz);
        if (ulen < 1.0E-4F) {
            return;
        }
        ux /= ulen;
        uy /= ulen;
        uz /= ulen;
        float vx = dy * uz - dz * uy;
        float vy = dz * ux - dx * uz;
        float vz = dx * uy - dy * ux;
        float vlen = (float) Math.sqrt(vx * vx + vy * vy + vz * vz);
        if (vlen < 1.0E-4F) {
            return;
        }
        vx /= vlen;
        vy /= vlen;
        vz /= vlen;

        int r = (rgb >> 16) & 0xFF;
        int g = (rgb >> 8) & 0xFF;
        int b = rgb & 0xFF;
        Matrix4f pose = poseStack.last().pose();
        PoseStack.Pose last = poseStack.last();

        float w = halfWidth;
        quadVertex(consumer, pose, last, x1 + ux * w, y1 + uy * w, z1 + uz * w, 0.5F, 0.5F, r, g, b, alpha, light, 0.0F, 1.0F, 0.0F);
        quadVertex(consumer, pose, last, x1 - ux * w, y1 - uy * w, z1 - uz * w, 0.5F, 0.5F, r, g, b, alpha, light, 0.0F, 1.0F, 0.0F);
        quadVertex(consumer, pose, last, x2 - ux * w, y2 - uy * w, z2 - uz * w, 0.5F, 0.5F, r, g, b, alpha, light, 0.0F, 1.0F, 0.0F);
        quadVertex(consumer, pose, last, x2 + ux * w, y2 + uy * w, z2 + uz * w, 0.5F, 0.5F, r, g, b, alpha, light, 0.0F, 1.0F, 0.0F);

        w = halfWidth * 0.85F;
        quadVertex(consumer, pose, last, x1 + vx * w, y1 + vy * w, z1 + vz * w, 0.5F, 0.5F, r, g, b, alpha, light, 0.0F, 1.0F, 0.0F);
        quadVertex(consumer, pose, last, x1 - vx * w, y1 - vy * w, z1 - vz * w, 0.5F, 0.5F, r, g, b, alpha, light, 0.0F, 1.0F, 0.0F);
        quadVertex(consumer, pose, last, x2 - vx * w, y2 - vy * w, z2 - vz * w, 0.5F, 0.5F, r, g, b, alpha, light, 0.0F, 1.0F, 0.0F);
        quadVertex(consumer, pose, last, x2 + vx * w, y2 + vy * w, z2 + vz * w, 0.5F, 0.5F, r, g, b, alpha, light, 0.0F, 1.0F, 0.0F);
    }

    private static void quadGradient(VertexConsumer consumer, Matrix4f pose, PoseStack.Pose last,
            float ax, float ay, float az, int ar, int ag, int ab,
            float bx, float by, float bz, int br, int bg, int bb,
            float cx, float cy, float cz, int cr, int cg, int cb,
            float dx, float dy, float dz, int dr, int dg, int db,
            int alpha, int light) {
        quadVertex(consumer, pose, last, ax, ay, az, 0.5F, 0.5F, ar, ag, ab, alpha, light, 0.0F, 0.0F, 1.0F);
        quadVertex(consumer, pose, last, bx, by, bz, 0.5F, 0.5F, br, bg, bb, alpha, light, 0.0F, 0.0F, 1.0F);
        quadVertex(consumer, pose, last, cx, cy, cz, 0.5F, 0.5F, cr, cg, cb, alpha, light, 0.0F, 0.0F, 1.0F);
        quadVertex(consumer, pose, last, dx, dy, dz, 0.5F, 0.5F, dr, dg, db, alpha, light, 0.0F, 0.0F, 1.0F);
    }

    private static void triangleAsQuad(VertexConsumer consumer, Matrix4f pose, PoseStack.Pose last,
            float ax, float ay, float az, float bx, float by, float bz, float cx, float cy, float cz,
            int r, int g, int b, int alpha, int light, float shade) {
        int sr = Math.min(255, Math.round(r * shade));
        int sg = Math.min(255, Math.round(g * shade));
        int sb = Math.min(255, Math.round(b * shade));
        quadVertex(consumer, pose, last, ax, ay, az, 0.5F, 0.5F, sr, sg, sb, alpha, light, 0.0F, 1.0F, 0.0F);
        quadVertex(consumer, pose, last, bx, by, bz, 0.5F, 0.5F, sr, sg, sb, alpha, light, 0.0F, 1.0F, 0.0F);
        quadVertex(consumer, pose, last, cx, cy, cz, 0.5F, 0.5F, sr, sg, sb, alpha, light, 0.0F, 1.0F, 0.0F);
        quadVertex(consumer, pose, last, cx, cy, cz, 0.5F, 0.5F, sr, sg, sb, alpha, light, 0.0F, 1.0F, 0.0F);
    }

    private static void triangleGradient(VertexConsumer consumer, Matrix4f pose, PoseStack.Pose last,
            float ax, float ay, float az, int ar, int ag, int ab,
            float bx, float by, float bz, int br, int bg, int bb,
            float cx, float cy, float cz, int cr, int cg, int cb,
            int alpha, int light) {
        quadVertex(consumer, pose, last, ax, ay, az, 0.5F, 0.5F, ar, ag, ab, alpha, light, 0.0F, 0.0F, 1.0F);
        quadVertex(consumer, pose, last, bx, by, bz, 0.5F, 0.5F, br, bg, bb, alpha, light, 0.0F, 0.0F, 1.0F);
        quadVertex(consumer, pose, last, cx, cy, cz, 0.5F, 0.5F, cr, cg, cb, alpha, light, 0.0F, 0.0F, 1.0F);
        quadVertex(consumer, pose, last, cx, cy, cz, 0.5F, 0.5F, cr, cg, cb, alpha, light, 0.0F, 0.0F, 1.0F);
    }

    private static void quadVertex(VertexConsumer consumer, Matrix4f pose, PoseStack.Pose last,
            float x, float y, float z, float u, float v, int r, int g, int b, int alpha, int light,
            float nx, float ny, float nz) {
        consumer.addVertex(pose, x, y, z)
                .setColor(r, g, b, alpha)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light)
                .setNormal(last, nx, ny, nz);
    }
}
