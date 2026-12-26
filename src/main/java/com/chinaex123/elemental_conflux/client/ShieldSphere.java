package com.chinaex123.elemental_conflux.client;

final class ShieldSphere {
    private static final int SIDES = 48;
    private static final int BANDS = 24;
    private static final int COUNT = (BANDS - 1) * SIDES + 2;
    private static final float[] X = new float[COUNT];
    private static final float[] Y = new float[COUNT];
    private static final float[] Z = new float[COUNT];
    private static final int[] QUADS = new int[BANDS * SIDES * 4];

    static {
        Y[0] = -1;
        Y[COUNT - 1] = 1;
        for (int j = 1; j < BANDS; j++) {
            double lat = Math.PI * (j / (double) BANDS - 0.5);
            for (int i = 0; i < SIDES; i++) {
                int k = index(j, i);
                double a = 2 * Math.PI * i / SIDES;
                X[k] = (float) (Math.cos(lat) * Math.cos(a));
                Y[k] = (float) Math.sin(lat);
                Z[k] = (float) (Math.cos(lat) * Math.sin(a));
            }
        }
        int n = 0;
        for (int j = 0; j < BANDS; j++) {
            for (int i = 0; i < SIDES; i++) {
                QUADS[n++] = index(j, i);
                QUADS[n++] = index(j + 1, i);
                QUADS[n++] = index(j + 1, i + 1);
                QUADS[n++] = index(j, i + 1);
            }
        }
    }

    private static int index(int band, int side) {
        if (band == 0) return 0;
        if (band == BANDS) return COUNT - 1;
        return 1 + (band - 1) * SIDES + side % SIDES;
    }

    static float radius(float width, float height) {
        return Math.max(0.78F, 0.5F * (float) Math.sqrt(height * height + 2 * width * width) + 0.15F);
    }

    interface Sink {
        void vertex(float x, float y, float z, int r, int g, int b, int alpha);
    }

    private final int[] colors = new int[COUNT];

    void draw(float cx, float cy, float cz, int tint, Sink sink) {
        int r = tint >> 16 & 255, g = tint >> 8 & 255, b = tint & 255;
        float distanceSq = cx * cx + cy * cy + cz * cz;
        for (int i = 0; i < COUNT; i++) {
            float dot = cx * X[i] + cy * Y[i] + cz * Z[i];
            float length = (float) Math.sqrt(Math.max(0.00001F, distanceSq + 1 - 2 * dot));
            float edge = 1 - Math.min(1, Math.abs(dot - 1) / length);
            float glow = edge * edge * edge;
            float white = 0.56F * glow * edge;
            int alpha = Math.round((dot > 1 ? 23 : 10) + 126 * glow);
            colors[i] = (alpha << 24) | (Math.round(r + (255 - r) * white) << 16)
                    | (Math.round(g + (255 - g) * white) << 8) | Math.round(b + (255 - b) * white);
        }
        for (int i : QUADS) {
            int c = colors[i];
            sink.vertex(X[i], Y[i], Z[i], c >> 16 & 255, c >> 8 & 255, c & 255, c >>> 24);
        }
    }
}
