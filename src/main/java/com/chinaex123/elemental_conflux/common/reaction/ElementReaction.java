package com.chinaex123.elemental_conflux.common.reaction;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.VarInt;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;

public enum ElementReaction {
    /** 扩散反应 */
    SWIRL("swirl"),
    /** 结晶反应 */
    CRYSTALLIZE("crystallize"),
    /** 蒸发反应 */
    VAPORIZE("vaporize"),
    /** 融化反应 */
    MELT("melt"),
    /** 超载反应 */
    OVERLOADED("overloaded"),
    /** 超导反应 */
    SUPERCONDUCT("superconduct"),
    /** 感电反应 */
    ELECTRO_CHARGED("electro_charged"),
    /** 冻结反应 */
    FROZEN("frozen"),
    /** 燃烧反应 */
    BURNING("burning"),
    /** 原激化反应 */
    QUICKEN("quicken"),
    /** 超激化反应 */
    AGGRAVATE("aggravate"),
    /** 蔓激化反应 */
    SPREAD("spread"),
    /** 绽放反应 */
    BLOOM("bloom"),
    /** 超绽放反应 */
    HYPERBLOOM("hyperbloom"),
    /** 烈绽放反应 */
    BURGEON("burgeon"),
    /** 月感电反应 */
    LUNAR_CHARGED("lunar_charged"),
    /** 月绽放反应 */
    LUNAR_BLOOM("lunar_bloom"),
    /** 月结晶反应 */
    LUNAR_CRYSTALLIZE("lunar_crystallize"),
    /** 星扩散反应 */
    STELLAR_SWIRL("stellar_swirl"),
    /** 星超导反应 */
    STELLAR_CONDUCT("stellar_conduct"),
    /** MC近战/岩命中冻结目标时的物理剧变伤害 */
    SHATTERED("shattered");

    public static final StreamCodec<ByteBuf, ElementReaction> STREAM_CODEC = StreamCodec.of(
            (buf, reaction) -> VarInt.write(buf, reaction.ordinal()),
            buf -> fromOrdinal(VarInt.read(buf)));

    private final String id;
    private final String translationKey;

    ElementReaction(String id) {
        this.id = id;
        this.translationKey = "reaction.elemental_conflux." + id;
    }

    public String getId() {
        return id;
    }

    public String getTranslationKey() {
        return translationKey;
    }

    public Component getDisplayName() {
        return Component.translatable(translationKey);
    }

    public boolean isLunar() {
        return this == LUNAR_CHARGED || this == LUNAR_BLOOM || this == LUNAR_CRYSTALLIZE;
    }

    public boolean isStellar() {
        return this == STELLAR_SWIRL || this == STELLAR_CONDUCT;
    }

    public static ElementReaction fromOrdinal(int ordinal) {
        ElementReaction[] values = values();
        if (ordinal < 0 || ordinal >= values.length) {
            throw new IllegalArgumentException("Unknown reaction ordinal: " + ordinal);
        }
        return values[ordinal];
    }
}
