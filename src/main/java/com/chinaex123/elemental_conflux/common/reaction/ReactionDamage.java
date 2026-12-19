package com.chinaex123.elemental_conflux.common.reaction;

import com.chinaex123.elemental_conflux.api.ElementalStats;
import com.chinaex123.elemental_conflux.client.element.Element;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

import javax.annotation.Nullable;

public final class ReactionDamage {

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
        double em = Math.max(0.0D, mastery);
        return 1.0D + AMPLIFYING_EM_COEFFICIENT * em / (em + AMPLIFYING_EM_OFFSET);
    }

    public static double catalyzeMasteryFactor(double mastery) {
        double em = Math.max(0.0D, mastery);
        return 1.0D + CATALYZE_EM_COEFFICIENT * em / (em + CATALYZE_EM_OFFSET);
    }

    public static double transformativeMasteryFactor(double mastery, double reactionBonus) {
        double em = Math.max(0.0D, mastery);
        return Math.max(0.0D, 1.0D + TRANSFORMATIVE_EM_COEFFICIENT * em / (em + TRANSFORMATIVE_EM_OFFSET) + reactionBonus);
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
        double multiplier;
        if (resistance < 0.0D) {
            multiplier = 1.0D - resistance / 2.0D;
        } else if (resistance < 0.75D) {
            multiplier = 1.0D - resistance;
        } else {
            multiplier = 1.0D / (4.0D * resistance + 1.0D);
        }
        return Math.max(0.0D, multiplier);
    }

    public static double defenseMultiplier(LivingEntity target) {
        return Math.max(0.0D, ElementalStats.getDefMultiplier(target));
    }

    /** 增幅反应触发一击的完整伤害（不含 MC 原版护甲等后续减伤） */
    public static float amplifyingHitDamage(float triggerDamage, float amplifyingMultiplier, Element element,
            LivingEntity target, @Nullable Entity source) {
        double damage = triggerDamage * amplifyingMultiplier;
        damage *= amplifyingMasteryFactor(ElementalStats.getElementalMastery(source));
        damage *= damageBonusMultiplier(source, element);
        damage *= critMultiplier(source, target);
        damage *= resistanceMultiplier(target, element, source);
        damage *= defenseMultiplier(target);
        return (float) Math.max(0.0D, damage);
    }

    /** 激化反应附加伤害（超激化/蔓激化，独立伤害实例） */
    public static float catalyzeDamage(float triggerDamage, float catalyzeMultiplier, Element element,
            LivingEntity target, @Nullable Entity source) {
        double damage = triggerDamage * catalyzeMultiplier;
        double em = ElementalStats.getElementalMastery(source);
        damage *= catalyzeMasteryFactor(em);
        damage *= damageBonusMultiplier(source, element);
        damage *= critMultiplier(source, target);
        damage *= resistanceMultiplier(target, element, source);
        damage *= defenseMultiplier(target);
        return (float) Math.max(0.0D, damage);
    }

    /** 剧变类反应伤害：精通曲线 + 剧变反应增伤 + 抗性区，不暴击、不吃增伤与防御 */
    public static float transformativeDamage(float triggerDamage, float reactionMultiplier, Element element,
            LivingEntity target, @Nullable Entity source) {
        double damage = triggerDamage * reactionMultiplier;
        double em = ElementalStats.getElementalMastery(source);
        double bonus = ElementalStats.getTransformativeReactionBonus(source);
        damage *= transformativeMasteryFactor(em, bonus);
        damage *= resistanceMultiplier(target, element, source);
        return (float) Math.max(0.0D, damage);
    }
}
