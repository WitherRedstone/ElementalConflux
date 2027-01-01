package com.chinaex123.elemental_conflux.common.reaction;

import com.chinaex123.elemental_conflux.api.ElementalStats;
import com.chinaex123.elemental_conflux.client.element.Element;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

import javax.annotation.Nullable;

public final class ReactionDamage {

    public static final float MC_REACTION_BASE = DamageFormula.REACTION_BASE;

    /** 增幅反应 EM 曲线：2.78 × EM / (EM + 1400) */
    public static final double AMPLIFYING_EM_COEFFICIENT = 2.78D;
    public static final double AMPLIFYING_EM_OFFSET = 1400.0D;
    /** 激化反应 EM 曲线：5 × EM / (EM + 1200) */
    public static final double CATALYZE_EM_COEFFICIENT = 5.0D;
    public static final double CATALYZE_EM_OFFSET = 1200.0D;
    /** 剧变反应 EM 曲线：16 × EM / (EM + 2000) */
    public static final double TRANSFORMATIVE_EM_COEFFICIENT = 16.0D;
    public static final double TRANSFORMATIVE_EM_OFFSET = 2000.0D;

    public static double amplifyingMasteryFactor(double mastery) {
        return DamageFormula.masteryFactor(mastery, AMPLIFYING_EM_COEFFICIENT, AMPLIFYING_EM_OFFSET);
    }

    public static double catalyzeMasteryFactor(double mastery) {
        return DamageFormula.masteryFactor(mastery, CATALYZE_EM_COEFFICIENT, CATALYZE_EM_OFFSET);
    }

    public static double transformativeMasteryFactor(double mastery, double reactionBonus) {
        return Math.max(0.0D, DamageFormula.masteryFactor(mastery,
                TRANSFORMATIVE_EM_COEFFICIENT, TRANSFORMATIVE_EM_OFFSET) + reactionBonus);
    }

    /** 增伤区：1 + 通用伤害加成 + 对应元素/物理伤害加成 */
    public static double damageBonusMultiplier(@Nullable Entity source, @Nullable Element element) {
        return Math.max(0.0D, 1.0D + ElementalStats.getDmgBonus(source, element));
    }

    /** 暴击区：按来源实体的暴击率与暴击伤害随机结算 */
    public static double critMultiplier(@Nullable Entity source, LivingEntity target) {
        double critRate = ElementalStats.getCritRate(source);
        if (critRate <= 0.0D) {
            return 1.0D;
        }
        double critDmg = Math.max(0.0D, ElementalStats.getCritDmg(source));
        RandomSource random = source instanceof LivingEntity living ? living.getRandom() : target.getRandom();
        boolean crit = critRate >= 1.0D || random.nextDouble() < critRate;
        return crit ? 1.0D + critDmg : 1.0D;
    }

    /**
     * 抗性区：有效抗性 = 目标对应抗性 - 来源抗性降低。
     * RES&lt;0 时 1-RES/2；0≤RES&lt;0.75 时 1-RES；RES≥0.75 时 1/(4×RES+1)。
     */
    public static double resistanceMultiplier(LivingEntity target, @Nullable Element element, @Nullable Entity source) {
        double resistance = ElementalStats.getResistance(target, element) - ElementalStats.getResReduction(source);
        return DamageFormula.resistanceMultiplier(resistance);
    }

    public static double defenseMultiplier(LivingEntity target) {
        return Math.max(0.0D, ElementalStats.getDefMultiplier(target));
    }

    public static float directHitDamage(float base, double additive, double amplification, @Nullable Element element,
            LivingEntity target, @Nullable Entity source) {
        return DamageFormula.directDamage(base, additive, amplification, ElementalStats.getDmgBonus(source, element),
                critMultiplier(source, target), resistanceMultiplier(target, element, source), defenseMultiplier(target));
    }

    public static double catalyzeBonus(@Nullable ElementReaction reaction, @Nullable Entity source) {
        double multiplier = reaction == ElementReaction.AGGRAVATE ? 1.15D
                : reaction == ElementReaction.SPREAD ? 1.25D : 0.0D;
        return DamageFormula.catalyzeBonus(multiplier, ElementalStats.getElementalMastery(source));
    }

    public static double transformativeBase(float multiplier, @Nullable Entity source) {
        return DamageFormula.transformativeBase(multiplier, ElementalStats.getElementalMastery(source),
                ElementalStats.getTransformativeReactionBonus(source));
    }

    public static float transformativeDamage(float reactionMultiplier, @Nullable Element element,
            LivingEntity target, @Nullable Entity source) {
        return (float) Math.max(0.0D, transformativeBase(reactionMultiplier, source)
                * resistanceMultiplier(target, element, source));
    }

    /** 增幅反应触发一击的完整伤害（不含 MC 原版护甲等后续减伤） */
    public static float amplifyingHitDamage(float triggerDamage, float amplifyingMultiplier, Element element,
            LivingEntity target, @Nullable Entity source) {
        return directHitDamage(triggerDamage, 0.0D,
                amplifyingMultiplier * amplifyingMasteryFactor(ElementalStats.getElementalMastery(source)),
                element, target, source);
    }

    @Deprecated
    public static float catalyzeDamage(float triggerDamage, float catalyzeMultiplier, Element element,
            LivingEntity target, @Nullable Entity source) {
        return directHitDamage(0.0F, DamageFormula.catalyzeBonus(catalyzeMultiplier,
                ElementalStats.getElementalMastery(source)), 1.0D, element, target, source);
    }

    @Deprecated
    public static float transformativeDamage(float triggerDamage, float reactionMultiplier, Element element,
            LivingEntity target, @Nullable Entity source) {
        return transformativeDamage(reactionMultiplier, element, target, source);
    }
}
