package com.chinaex123.elemental_conflux.common.reaction;

import com.chinaex123.elemental_conflux.api.ElementalDamage;
import com.chinaex123.elemental_conflux.api.ElementalStats;
import com.chinaex123.elemental_conflux.api.Elements;
import com.chinaex123.elemental_conflux.client.element.Element;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

import javax.annotation.Nullable;

public final class StellarDamage {
    public static final double MASTERY_COEFFICIENT = 6.0D;
    public static final double MASTERY_OFFSET = 2000.0D;
    public static final double SWIRL_WIND_MULTIPLIER = 1.0D;
    public static final double SWIRL_BURST_LEVEL1_MULTIPLIER = 1.0D;
    public static final double SWIRL_BURST_LEVEL2_MULTIPLIER = 1.5D;
    public static final double CONDUCT_MULTIPLIER = 1.0D;

    private StellarDamage() {
    }

    /** 精通提升 = 元素精通 × 6 / (元素精通 + 2000) */
    public static double masteryBonus(double mastery) {
        double em = Math.max(0.0D, mastery);
        return MASTERY_COEFFICIENT * em / (em + MASTERY_OFFSET);
    }

    /** 暴击区（星烁公式）：1 + 暴击伤害 × 暴击率 */
    public static double critZone(@Nullable Entity source) {
        double critDamage = Math.max(0.0D, ElementalStats.getCritDmg(source));
        double critRate = Math.max(0.0D, ElementalStats.getCritRate(source));
        return 1.0D + critDamage * critRate;
    }

    public static float component(@Nullable Entity source, LivingEntity target, Element element,
            double multiplier, double reactionCoefficient) {
        double panel = Math.max(0.0D, ElementalStats.getAtk(source));
        double multiplierZone = reactionCoefficient * panel * multiplier;
        double increaseZone = 1.0D + masteryBonus(ElementalStats.getElementalMastery(source))
                + ElementalStats.getStellarReactionBonus(source);
        double addZone = 1.0D + ElementalStats.getStellarBaseDmgBonus(source);
        double critZone = critZone(source);
        double resistanceZone = ReactionDamage.resistanceMultiplier(target, element, source);
        double ascensionZone = 1.0D + ElementalStats.getStellarDmgBonus(source);
        double damage = multiplierZone * Math.max(0.0D, increaseZone) * Math.max(0.0D, addZone)
                * critZone * resistanceZone * Math.max(0.0D, ascensionZone);
        return (float) Math.max(0.0D, damage);
    }

    public static float swirlWindDamage(LivingEntity target, @Nullable Entity source) {
        return component(source, target, Elements.anemo(), SWIRL_WIND_MULTIPLIER, 1.0D);
    }

    public static float swirlBurstDamage(LivingEntity target, @Nullable Entity source, int level) {
        double multiplier = level >= 2 ? SWIRL_BURST_LEVEL2_MULTIPLIER : SWIRL_BURST_LEVEL1_MULTIPLIER;
        return component(source, target, Elements.cryo(), multiplier, 1.0D);
    }

    public static float conductDamage(LivingEntity target, @Nullable Entity source, double reactionCoefficient) {
        return component(source, target, Elements.cryo(), CONDUCT_MULTIPLIER, reactionCoefficient);
    }

    public static float dealStellarDamage(LivingEntity target, ElementReaction reaction, float damage,
            @Nullable Entity source) {
        if (target.level().isClientSide() || damage <= 0.0F) {
            return 0.0F;
        }
        ElementalDamage.hurtStellar(target, reaction, damage, source);
        ElementalDamage.showStellarDamage(target, reaction, damage);
        return damage;
    }
}
