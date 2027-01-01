package com.chinaex123.elemental_conflux.api;

import com.chinaex123.elemental_conflux.common.reaction.ElementReaction;

public final class ReactionColors {
    /** 扩散反应 */
    public static final int SWIRL = 0x69AB90;
    /** 结晶反应 */
    public static final int CRYSTALLIZE = 0xD5A853;
    /** 蒸发反应 */
    public static final int VAPORIZE = 0xD49F41;
    /** 融化反应 */
    public static final int MELT = 0xE7A141;
    /** 超载反应 */
    public static final int OVERLOADED = 0xC05E41;
    /** 超导反应 */
    public static final int SUPERCONDUCT = 0x6ECBDA;
    /** 感电反应 */
    public static final int ELECTRO_CHARGED = 0xBE83F1;
    /** 冻结反应 */
    public static final int FROZEN = 0x498FC0;
    /** 燃烧反应 */
    public static final int BURNING = 0xB4472A;
    /** 原激化反应 */
    public static final int QUICKEN = 0x50A56C;
    /** 超激化反应 */
    public static final int AGGRAVATE = 0x603988;
    /** 蔓激化反应 */
    public static final int SPREAD = 0x64B77F;
    /** 绽放反应 */
    public static final int BLOOM = 0x48A064;
    /** 超绽放反应 */
    public static final int HYPERBLOOM = 0x6A3E95;
    /** 烈绽放反应 */
    public static final int BURGEON = 0xD6A24C;
    /** 月感电反应（上雷色） */
    public static final int LUNAR_CHARGED = 0xDFBFFF;
    /** 月绽放反应（上草色） */
    public static final int LUNAR_BLOOM = 0xB1E739;
    /** 月结晶反应（上岩色） */
    public static final int LUNAR_CRYSTALLIZE = 0xF6D757;
    /** 星扩散反应（上冰色） */
    public static final int STELLAR_SWIRL = 0xCBFFFC;
    /** 星超导反应（上冰色） */
    public static final int STELLAR_CONDUCT = 0xCBFFFC;

    /** 默认反应颜色 */
    public static final int DEFAULT = 0xFFFFFF;

    public static int get(ElementReaction reaction) {
        return switch (reaction) {
            case SWIRL -> SWIRL;
            case CRYSTALLIZE -> CRYSTALLIZE;
            case VAPORIZE -> VAPORIZE;
            case MELT -> MELT;
            case OVERLOADED -> OVERLOADED;
            case SUPERCONDUCT -> SUPERCONDUCT;
            case ELECTRO_CHARGED -> ELECTRO_CHARGED;
            case FROZEN -> FROZEN;
            case SHATTERED -> 0xFFFFFF;
            case BURNING -> BURNING;
            case QUICKEN -> QUICKEN;
            case AGGRAVATE -> AGGRAVATE;
            case SPREAD -> SPREAD;
            case BLOOM -> BLOOM;
            case HYPERBLOOM -> HYPERBLOOM;
            case BURGEON -> BURGEON;
            case LUNAR_CHARGED -> LUNAR_CHARGED;
            case LUNAR_BLOOM -> LUNAR_BLOOM;
            case LUNAR_CRYSTALLIZE -> LUNAR_CRYSTALLIZE;
            case STELLAR_SWIRL -> STELLAR_SWIRL;
            case STELLAR_CONDUCT -> STELLAR_CONDUCT;
        };
    }
}
