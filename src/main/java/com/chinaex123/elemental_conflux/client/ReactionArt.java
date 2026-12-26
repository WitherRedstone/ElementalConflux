package com.chinaex123.elemental_conflux.client;

import com.chinaex123.elemental_conflux.common.reaction.ElementReaction;
import static java.lang.Math.*;

final class ReactionArt {
    interface Sink {
        void line(double x, double y, double z, double u, double v, double w, double width, int color, int alpha);
        void gem(double x, double y, double z, double width, double height, double tilt, int color, int alpha);
    }

    private static final int ICE = 0xA0F6FF, WATER = 0x35BBFF, GOLD = 0xFFCB55, FIRE = 0xFF6236,
            LEAF = 0xAAFA39, VOLT = 0xB976FF, WHITE = 0xFFFFEC, WIND = 0x61FFD1, MOON = 0xC9DEFF;
    private final Sink out;
    private final double t, reach, phase, fade;

    ReactionArt(Sink sink, double progress, int seed) {
        out = sink;
        t = clamp(progress, 0.0, 1.0);
        reach = 1 - pow(1 - t, 3);
        phase = (seed & 255) * 0.37;
        fade = 1 - t * t;
    }

    void draw(ElementReaction reaction, int tint, double scale, boolean core) {
        switch (reaction) {
            case VAPORIZE -> {
                double power = tint == 0x0DDDFC ? 1.25 : 0.95;
                arc(WATER, power * reach, -0.14, 0.08, 2, 0.045);
                for (int i = 0; i < 9; i++) {
                    double a = phase + i * 2.4 + t, r = power * (0.28 + reach * (0.25 + i % 3 * 0.14));
                    double y = t * (1.1 + i % 4 * 0.32) - 0.2, size = 0.07 + t * 0.24;
                    gem(a, r, y, size, size * 1.3, 0.2, i % 3 == 0 ? 0xFFE3B4 : 0xD6F7FF, 115);
                    gem(a, r, y - t * t * 2, 0.036, 0.084, 0, WATER, 220);
                }
            }
            case MELT -> {
                arc(GOLD, reach, -0.2, 0.18, 3, 0.04);
                spray(ICE, WATER, 12, 1.15, 0.72, 1.7);
                flames(tint == 0xFFA468 ? 7 : 4, 1.25);
            }
            case OVERLOADED -> {
                arc(0xFF3861, scale * reach, 0, 0.09, 1, 0.095);
                arc(GOLD, scale * reach * 0.83, 0.08, 0.22, 3, 0.048);
                spray(FIRE, GOLD, 19, scale, 1.4, 1.55);
                bolts(5, reach * 1.6, 0.55, VOLT);
            }
            case SUPERCONDUCT -> {
                snow(1.55 * reach);
                bolts(6, reach * 1.55, 0.35, VOLT);
                spray(ICE, WHITE, 12, 1.6, 0.85, 1.65);
            }
            case ELECTRO_CHARGED -> {
                arc(WATER, 0.68, -0.26, 0.14, 3, 0.032);
                bolts(4, 0.82, 1.45, VOLT);
            }
            case FROZEN -> {
                for (int i = 0; i < 10; i++) {
                    double h = reach * (0.38 + i % 3 * 0.22);
                    gem(phase + i * PI / 5, 0.68, h - 0.75, 0.13, h, 0.29, i % 2 == 0 ? ICE : WATER, 172);
                }
                snow(0.99 * reach);
            }
            case SWIRL, STELLAR_SWIRL -> {
                arc(WIND, 1.55 * reach, t - 0.55, 0.39, 3, 0.062);
                arc(tint, 1.23 * reach, 1.75 * t - 0.43, 0.34, 3, 0.041);
                if (reaction == ElementReaction.STELLAR_SWIRL) stars(5, 1.46, 0.65);
            }
            case CRYSTALLIZE, LUNAR_CRYSTALLIZE -> {
                int count = reaction == ElementReaction.CRYSTALLIZE ? 4 : 3;
                for (int i = 0; i < count; i++) {
                    double a = phase + i * 2 * PI / count + reach;
                    gem(a, 0.86 * reach, t - 0.36, 0.19, 0.4, 0.33, GOLD, 122);
                    gem(a, 0.86 * reach, t - 0.36, 0.12, 0.3, 0.33, tint, 250);
                }
                polygon(count, 0.89 * reach, GOLD);
                if (count == 3) crescent(GOLD);
            }
            case BURNING -> {
                flames(9, 2.12);
                spray(GOLD, FIRE, 12, 0.89, 2.3, 0.24);
            }
            case QUICKEN -> {
                arc(LEAF, 0.84, 0, 0.57, 2, 0.041);
                bolts(3, 0.95, 0.88, VOLT);
            }
            case AGGRAVATE -> {
                bolts(7, 1.22 * reach, 1.84, VOLT);
                star(phase, 0.55, 0.2, 0.72, LEAF);
            }
            case SPREAD -> {
                petals(7, 1.48, LEAF, 1.45);
                spray(LEAF, GOLD, 11, 1.5, 1.25, 1.4);
            }
            case BLOOM, LUNAR_BLOOM, HYPERBLOOM, BURGEON -> {
                double r = core ? scale : 0.86;
                int accent = reaction == ElementReaction.BURGEON ? FIRE :
                        reaction == ElementReaction.HYPERBLOOM ? VOLT : reaction.isLunar() ? MOON : WATER;
                petals(5, min(r, 2.4), LEAF, core ? 1.68 : 0.89);
                arc(accent, r * reach, 0.04, 0.12, 1, core ? 0.07 : 0.032);
                if (core) spray(LEAF, accent, 16, r, 1.6, 1.55);
                if (reaction == ElementReaction.BURGEON) flames(12, 2.9);
                if (reaction == ElementReaction.HYPERBLOOM) bolts(4, 0.88, 1.42, VOLT);
                if (reaction.isLunar()) crescent(LEAF);
            }
            case LUNAR_CHARGED -> {
                crescent(VOLT);
                bolts(3, 0.75, 2.18, 0x9977FF);
                arc(WATER, reach * 1.21, -0.22, 0.11, 2, 0.05);
            }
            case STELLAR_CONDUCT -> {
                polygon(6, 1.25 * reach, VOLT);
                snow(1.25 * reach);
                stars(6, 1.25 * reach, 0);
            }
        }
    }

    private void gem(double a, double r, double y, double w, double h, double tilt, int color, int alpha) {
        out.gem(cos(a) * r, y, sin(a) * r, w, h, tilt, color, (int)(fade * alpha));
    }

    private void stroke(double a, double r, double y, double b, double s, double v, double width, int color) {
        double x = cos(a) * r, z = sin(a) * r, u = cos(b) * s, w = sin(b) * s;
        out.line(x, y, z, u, v, w, width * 1.85, color, (int)(64 * fade));
        out.line(x, y, z, u, v, w, width * 0.68, color, (int)(246 * fade));
    }

    private void arc(int color, double r, double y, double lift, int arms, double width) {
        int n = 36 / arms;
        for (int k = 0; k < arms; k++) {
            double base = phase + 4 * t + 2 * PI * k / arms;
            double step = 2 * PI * (arms == 1 ? 1 : 0.83) / (arms * n);
            for (int j = 0; j < n; j++) {
                double a = base + step * j, b = a + step;
                stroke(a, r, y + lift * sin(a), b, r, y + lift * sin(b),
                        width * (arms == 1 ? 1 : (j + 1.0) / n), color);
            }
        }
    }

    private void spray(int c, int d, int count, double radius, double lift, double gravity) {
        for (int i = 0; i < count; i++) {
            double a = phase + 2.4 * i, r = radius * reach * (0.63 + 0.09 * (i % 5));
            double h = lift * (0.64 + i % 4 * 0.35);
            double y = t * (h - gravity * t);
            int color = i % 3 == 0 ? d : c;
            stroke(a, r * 0.8, y - 0.13 * (h - 2 * gravity * t), a, r, y, 0.022, color);
            gem(a, r, y, 0.048, 0.107, 1.9 * t, color, 240);
        }
    }

    private void flames(int count, double height) {
        for (int i = 0; i < count; i++) {
            double a = phase + i * 2.4 + t * 0.53, r = 0.46 + (i % 4) * 0.11;
            double u = (t + i * 0.13) % 1, y = height * u - 0.54;
            double w = 0.14 * sin(PI * u);
            gem(a, r, y, w, w * 3.25, 0.2, FIRE, 197);
            gem(a, r, y - w, w * 0.6, w * 1.89, 0.2, GOLD, 244);
        }
    }

    private void bolts(int count, double radius, double height, int color) {
        for (int i = 0; i < count; i++) {
            double a = phase + 2 * PI * i / count, r = 0.34, y = height * 0.7;
            for (int j = 1; j <= 6; j++) {
                double jitter = sin(17 * j + i * 7 + floor(t * 9) * 5);
                double b = a + 0.18 + 0.39 * jitter;
                double s = radius * (0.45 + j * 0.09) + jitter * 0.14;
                double v = height * (0.7 - j / 6.0);
                stroke(a, r, y, b, s, v, 0.055, color);
                stroke(a, r, y, b, s, v, 0.018, WHITE);
                a = b;
                r = s;
                y = v;
            }
        }
    }

    private void petals(int count, double radius, int color, double lift) {
        for (int i = 0; i < count; i++) {
            double a = phase + i * 2 * PI / count + t;
            for (int side = -1; side <= 1; side += 2) {
                double b = a;
                for (int j = 1; j <= 6; j++) {
                    double u = j / 6.0, c = a + side * sin(PI * u) * 0.32;
                    stroke(b, radius * reach * (u - 1.0 / 6), lift * reach * pow(u - 1.0 / 6, 2),
                            c, radius * reach * u, lift * reach * u * u, 0.038, color);
                    b = c;
                }
            }
            gem(a, radius * reach, lift * reach, 0.058, 0.14, 0.8, GOLD, 245);
        }
    }

    private void polygon(int n, double r, int color) {
        for (int i = 0; i < n; i++) {
            double a = phase + reach + 2 * PI * i / n;
            stroke(a, r, 0, a + 2 * PI / n, r, 0, 0.032, color);
        }
    }

    private void snow(double r) {
        for (int i = 0; i < 6; i++) {
            double a = phase + reach + PI * i / 3;
            stroke(a, 0, 0, a, r, 0, 0.042, ICE);
            for (int side = -1; side <= 1; side += 2)
                stroke(a, 0.6 * r, 0, a + side * 0.25, r * 0.86, 0, 0.029, ICE);
        }
    }

    private void star(double a, double r, double y, double size, int color) {
        gem(a, r, y, size * 0.21, size, 0, color, 236);
        gem(a, r, y, size * 0.17, size * 0.76, PI / 2, WHITE, 244);
    }

    private void stars(int n, double r, double y) {
        for (int i = 0; i < n; i++)
            star(phase + reach + i * 2 * PI / n, r, y, 0.24 + 0.08 * sin(15 * t + i), ICE);
    }

    private void crescent(int color) {
        for (int k = 0; k < 2; k++) {
            double a = phase + k * PI / 2 + t;
            for (int j = 0; j < 20; j++) {
                double u = (j - 10) * 0.225, v = u + 0.225, h = 0.45 + t * 0.62;
                stroke(a, cos(u), h + sin(u), a, cos(v), h + sin(v), 0.105 * sin(PI * (j + 0.5) / 20), color);
            }
            star(a, -0.52, 1.15 + t * 0.62, 0.19, MOON);
        }
    }
}
