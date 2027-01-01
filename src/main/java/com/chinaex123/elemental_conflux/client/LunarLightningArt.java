package com.chinaex123.elemental_conflux.client;

final class LunarLightningArt {
    interface Sink {
        void line(double x, double y, double z, double u, double v, double w,
                double width, int color, int alpha);
    }

    private static final int HALO = 0x8240EA;
    private static final int LAVENDER = 0xC59AFF;
    private static final int WHITE = 0xFAF3FF;
    private final Sink sink;
    private final double t;
    private final int seed;
    private final int phase;
    private final double flash;

    LunarLightningArt(Sink sink, double progress, int seed) {
        this.sink = sink;
        this.t = Double.isFinite(progress) ? Math.max(0.0D, Math.min(1.0D, progress)) : 1.0D;
        this.seed = seed;
        phase = t < 0.26D ? 0 : 1;
        flash = t < 0.16D ? 1.0D - t * 0.7D
                : t < 0.26D ? 0.22D
                : t < 0.43D ? 0.95D - (t - 0.26D) * 1.7D
                : 0.5D * Math.pow((1.0D - t) / 0.57D, 1.7D);
    }

    void draw(double tx, double ty, double tz) {
        double length = Math.sqrt(tx * tx + ty * ty + tz * tz);
        if (t >= 1.0D || !Double.isFinite(length) || length < 1.0E-4D) return;

        double dx = tx / length, dy = ty / length, dz = tz / length;
        double ux = Math.abs(dy) > 0.9D ? 0.0D : -dz;
        double uy = Math.abs(dy) > 0.9D ? dz : 0.0D;
        double uz = Math.abs(dy) > 0.9D ? -dy : dx;
        double uLength = Math.sqrt(ux * ux + uy * uy + uz * uz);
        ux /= uLength;
        uy /= uLength;
        uz /= uLength;
        double vx = dy * uz - dz * uy;
        double vy = dz * ux - dx * uz;
        double vz = dx * uy - dy * ux;

        int nodes = Math.clamp((int) Math.ceil(length * 2.8D), 9, 28);
        double spread = Math.min(0.42D, length * 0.095D);
        double px = 0.0D, py = 0.0D, pz = 0.0D;
        for (int i = 1; i <= nodes; i++) {
            double f = (double) i / nodes;
            double edge = i == nodes ? 0.0D : Math.sin(Math.PI * f);
            double a = noise(i * 2) * spread * edge;
            double b = noise(i * 2 + 1) * spread * edge;
            double x = tx * f + ux * a + vx * b;
            double y = ty * f + uy * a + vy * b;
            double z = tz * f + uz * a + vz * b;
            double width = 0.78D + 0.22D * Math.sin(Math.PI * f);
            stroke(px, py, pz, x, y, z, width, flash);

            if (i == nodes / 4 || i == nodes / 2 || i == nodes * 3 / 4) {
                double angle = noise(200 + i) * Math.PI;
                double reach = 0.42D + 0.38D * (noise(300 + i) + 1.0D) * 0.5D;
                double along = Math.min(length * (1.0D - f) * 0.65D, 0.9D);
                double bx = dx * along + (ux * Math.cos(angle) + vx * Math.sin(angle)) * reach;
                double by = dy * along + (uy * Math.cos(angle) + vy * Math.sin(angle)) * reach;
                double bz = dz * along + (uz * Math.cos(angle) + vz * Math.sin(angle)) * reach;
                fork(x, y, z, bx, by, bz, ux, uy, uz, i);
            }
            px = x;
            py = y;
            pz = z;
        }
        impact(tx, ty, tz);
    }

    private void fork(double x, double y, double z, double dx, double dy, double dz,
            double ux, double uy, double uz, int key) {
        double px = x, py = y, pz = z;
        for (int i = 1; i <= 4; i++) {
            double f = i / 4.0D;
            double jitter = noise(400 + key * 5 + i) * 0.16D * Math.sin(Math.PI * f);
            double nx = x + dx * f + ux * jitter;
            double ny = y + dy * f + uy * jitter;
            double nz = z + dz * f + uz * jitter;
            stroke(px, py, pz, nx, ny, nz, 0.48D * (1.0D - f * 0.75D), flash * 0.72D);
            px = nx;
            py = ny;
            pz = nz;
        }
    }

    private void impact(double x, double y, double z) {
        double fade = (1.0D - t) * (1.0D - t);
        double radius = 0.16D + 1.05D * Math.sqrt(t);
        for (int i = 0; i < 28; i++) {
            double a = Math.PI * 2.0D * i / 28.0D;
            double b = Math.PI * 2.0D * (i + 1) / 28.0D;
            double r1 = radius * (1.0D + noise(700 + i) * 0.07D);
            double r2 = radius * (1.0D + noise(700 + (i + 1) % 28) * 0.07D);
            stroke(x + Math.cos(a) * r1, y + 0.015D, z + Math.sin(a) * r1,
                    x + Math.cos(b) * r2, y + 0.015D, z + Math.sin(b) * r2, 0.43D, fade * 0.85D);
        }
        for (int i = 0; i < 7; i++) {
            double a = i * Math.PI * 2.0D / 7.0D + noise(850) * Math.PI;
            double reach = (0.35D + t * 0.9D) * (0.8D + noise(800 + i) * 0.2D);
            double lift = (0.28D + (noise(820 + i) + 1.0D) * 0.18D) * (1.0D - t);
            double mx = x + Math.cos(a + 0.14D) * reach * 0.55D;
            double mz = z + Math.sin(a + 0.14D) * reach * 0.55D;
            stroke(x + Math.cos(a) * reach * 0.22D, y + lift * 0.4D,
                    z + Math.sin(a) * reach * 0.22D, mx, y + lift, mz, 0.35D, fade);
            stroke(mx, y + lift, mz, x + Math.cos(a) * reach,
                    y + lift * 0.65D, z + Math.sin(a) * reach, 0.2D, fade);
        }
        double hit = flash * (1.0D - t);
        stroke(x, y - 0.04D, z, x, y + 0.56D * (1.0D - t), z, 1.25D, hit);
        stroke(x - 0.27D * (1.0D - t), y + 0.08D, z,
                x + 0.27D * (1.0D - t), y + 0.08D, z, 0.9D, hit);
    }

    private void stroke(double x, double y, double z, double u, double v, double w,
            double width, double opacity) {
        if (opacity <= 0.001D) return;
        sink.line(x, y, z, u, v, w, 0.115D * width, HALO, (int) (72.0D * opacity));
        sink.line(x, y, z, u, v, w, 0.043D * width, LAVENDER, (int) (190.0D * opacity));
        sink.line(x, y, z, u, v, w, 0.012D * width, WHITE, (int) (255.0D * opacity));
    }

    private double noise(int index) {
        int n = seed ^ index * 0x9E3779B9 ^ phase * 0x632BE5AB;
        n ^= n >>> 16;
        n *= 0x7FEB352D;
        n ^= n >>> 15;
        n *= 0x846CA68B;
        n ^= n >>> 16;
        return (n & 0xFFFFFF) / 8388607.5D - 1.0D;
    }
}
