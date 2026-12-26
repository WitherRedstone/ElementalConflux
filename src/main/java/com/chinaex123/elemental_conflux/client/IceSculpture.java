package com.chinaex123.elemental_conflux.client;

final class IceSculpture {
    interface Sink {
        void vertex(float x, float y, float z, int color, int alpha);
    }

    private static final int[] BLUES = {0x47AAE5, 0x91E1FF, 0x6FC9FB, 0xB2F2FF, 0x56B5ED, 0x82D6FA};
    private static final float[] LENGTHS = {0.32F, 0.61F, 0.28F, 0.43F, 0.23F, 0.52F, 0.35F, 0.24F};
    private static final float[] COS = {1, 0.5F, -0.5F, -1, -0.5F, 0.5F, 1};
    private static final float[] SIN = {0, 0.8660254F, 0.8660254F, 0, -0.8660254F, -0.8660254F, 0};

    static void draw(Sink out, float width, float height, float age, int seed, boolean fallback) {
        float grow = Math.clamp((age + 1) / 6F, 0F, 1F);
        grow = 1 - (1 - grow) * (1 - grow);
        float half = width * 0.5F;
        float thickness = Math.min(width * 0.21F, height * 0.18F);
        float phase = (seed & 31) * 0.71F;
        prism(out, 0, 0, half * 1.24F, Math.min(height * 0.16F, width * 0.26F) * grow, 0, 0, 125);
        for (int i = 0; i < LENGTHS.length; i++) {
            double a = phase + Math.PI * 2 * i / LENGTHS.length;
            float dx = (float) Math.cos(a), dz = (float) Math.sin(a);
            float h = Math.min(height * LENGTHS[i], width * 1.6F) * grow;
            float lean = thickness * (i % 2 == 0 ? 0.94F : 0.48F);
            prism(out, dx * half * 0.95F, dz * half * 0.95F, thickness * (0.71F + 0.14F * (i % 3)),
                    h, dx * lean, dz * lean, 172);
        }
        if (fallback) prism(out, 0, 0, half * 1.48F, height * 1.24F * grow, 0, 0, 79);
    }

    private static void prism(Sink out, float x, float z, float r, float h, float leanX, float leanZ, int opacity) {
        float sx = x + leanX * 0.57F, sz = z + leanZ * 0.57F;
        float shoulder = h * 0.67F;
        for (int i = 0; i < 6; i++) {
            int j = i + 1;
            float ax = sx + r * COS[i] * 0.86F, az = sz + r * SIN[i] * 0.86F;
            float bx = sx + r * COS[j] * 0.86F, bz = sz + r * SIN[j] * 0.86F;
            int blue = BLUES[i];
            out.vertex(x + r * COS[i], 0, z + r * SIN[i], 0x267BBA, opacity);
            out.vertex(ax, shoulder, az, blue, opacity);
            out.vertex(bx, shoulder, bz, blue, opacity);
            out.vertex(x + r * COS[j], 0, z + r * SIN[j], 0x267BBA, opacity);
            out.vertex(ax, shoulder, az, blue, opacity);
            out.vertex(x + leanX, h, z + leanZ, 0xF1FFFF, Math.min(255, opacity + 47));
            out.vertex(bx, shoulder, bz, 0xC6F5FF, opacity);
            out.vertex(bx, shoulder, bz, 0xC6F5FF, opacity);
        }
    }
}
