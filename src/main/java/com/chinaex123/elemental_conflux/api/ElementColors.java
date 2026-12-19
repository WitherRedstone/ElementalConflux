package com.chinaex123.elemental_conflux.api;

import com.chinaex123.elemental_conflux.client.element.Element;

import net.minecraft.resources.ResourceLocation;

public final class ElementColors {
    /** 火元素颜色 */
    public static final int PYRO = 0xFFA468;
    /** 水元素颜色 */
    public static final int HYDRO = 0x0DDDFC;
    /** 风元素颜色 */
    public static final int ANEMO = 0xA8FBCF;
    /** 雷元素颜色 */
    public static final int ELECTRO = 0xDFBFFF;
    /** 草元素颜色 */
    public static final int DENDRO = 0xB1E739;
    /** 冰元素颜色 */
    public static final int CRYO = 0xCBFFFC;
    /** 岩元素颜色 */
    public static final int GEO = 0xF6D757;

    /** 默认 */
    public static final int DEFAULT = 0xFFFFFF;

    public static int get(Element element) {
        ResourceLocation key = Elements.getId(element);
        if (key == null) {
            return DEFAULT;
        }

        return switch (key.getPath()) {
            case "pyro" -> PYRO;
            case "hydro" -> HYDRO;
            case "anemo" -> ANEMO;
            case "electro" -> ELECTRO;
            case "dendro" -> DENDRO;
            case "cryo" -> CRYO;
            case "geo" -> GEO;
            default -> DEFAULT;
        };
    }
    public static int withAlpha(int rgb, float alpha) {
        int alphaByte = Math.clamp(Math.round(alpha * 255.0F), 0, 255);
        return (alphaByte << 24) | (rgb & 0xFFFFFF);
    }
}
