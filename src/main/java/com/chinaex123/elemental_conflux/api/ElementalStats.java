package com.chinaex123.elemental_conflux.api;

import com.chinaex123.elemental_conflux.client.element.Element;
import com.chinaex123.elemental_conflux.common.init.ECAttributes;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;

import javax.annotation.Nullable;

public final class ElementalStats {

    private static double get(@Nullable Entity entity, Holder<Attribute> attribute) {
        if (entity instanceof LivingEntity living) {
            AttributeInstance instance = living.getAttribute(attribute);
            return instance == null ? 0.0D : instance.getValue();
        }
        return 0.0D;
    }

    public static double getMaxHp(@Nullable Entity entity) {
        return get(entity, ECAttributes.MAX_HP);
    }

    public static double getAtk(@Nullable Entity entity) {
        return get(entity, ECAttributes.ATK);
    }

    public static double getDef(@Nullable Entity entity) {
        return get(entity, ECAttributes.DEF);
    }

    public static double getElementalMastery(@Nullable Entity entity) {
        return get(entity, ECAttributes.ELEMENTAL_MASTERY);
    }

    public static double getCritRate(@Nullable Entity entity) {
        return get(entity, ECAttributes.CRIT_RATE);
    }

    public static double getCritDmg(@Nullable Entity entity) {
        return get(entity, ECAttributes.CRIT_DMG);
    }

    public static double getEnergyRecharge(@Nullable Entity entity) {
        return get(entity, ECAttributes.ENERGY_RECHARGE);
    }

    public static double getHealingBonus(@Nullable Entity entity) {
        return get(entity, ECAttributes.HEALING_BONUS);
    }

    public static double getIncomingHealingBonus(@Nullable Entity entity) {
        return get(entity, ECAttributes.INCOMING_HEALING_BONUS);
    }

    public static double getCooldownReduction(@Nullable Entity entity) {
        return get(entity, ECAttributes.COOLDOWN_REDUCTION);
    }

    public static double getShieldStrength(@Nullable Entity entity) {
        return get(entity, ECAttributes.SHIELD_STRENGTH);
    }

    public static double getTransformativeReactionBonus(@Nullable Entity entity) {
        return get(entity, ECAttributes.TRANSFORMATIVE_REACTION_BONUS);
    }

    public static double getDmgBonus(@Nullable Entity entity, @Nullable Element element) {
        double bonus = get(entity, ECAttributes.DMG_BONUS);
        if (element == null) {
            return bonus + get(entity, ECAttributes.PHYSICAL_DMG_BONUS);
        }
        Holder<Attribute> elementBonus = elementDmgBonusAttribute(element);
        return elementBonus == null ? bonus : bonus + get(entity, elementBonus);
    }

    public static double getResistance(@Nullable Entity entity, @Nullable Element element) {
        if (element == null) {
            return get(entity, ECAttributes.PHYSICAL_RES);
        }
        double resistance = get(entity, ECAttributes.ELEMENTAL_RES);
        Holder<Attribute> elementRes = elementResistanceAttribute(element);
        return elementRes == null ? resistance : resistance + get(entity, elementRes);
    }

    public static double getResReduction(@Nullable Entity entity) {
        return get(entity, ECAttributes.RES_REDUCTION);
    }

    public static double getDefMultiplier(@Nullable Entity entity) {
        return get(entity, ECAttributes.DEF_MULTIPLIER);
    }

    @Nullable
    private static Holder<Attribute> elementDmgBonusAttribute(Element element) {
        if (element == Elements.pyro()) {
            return ECAttributes.PYRO_DMG_BONUS;
        }
        if (element == Elements.hydro()) {
            return ECAttributes.HYDRO_DMG_BONUS;
        }
        if (element == Elements.anemo()) {
            return ECAttributes.ANEMO_DMG_BONUS;
        }
        if (element == Elements.electro()) {
            return ECAttributes.ELECTRO_DMG_BONUS;
        }
        if (element == Elements.dendro()) {
            return ECAttributes.DENDRO_DMG_BONUS;
        }
        if (element == Elements.cryo()) {
            return ECAttributes.CRYO_DMG_BONUS;
        }
        if (element == Elements.geo()) {
            return ECAttributes.GEO_DMG_BONUS;
        }
        return null;
    }

    @Nullable
    private static Holder<Attribute> elementResistanceAttribute(Element element) {
        if (element == Elements.pyro()) {
            return ECAttributes.PYRO_RES;
        }
        if (element == Elements.hydro()) {
            return ECAttributes.HYDRO_RES;
        }
        if (element == Elements.anemo()) {
            return ECAttributes.ANEMO_RES;
        }
        if (element == Elements.electro()) {
            return ECAttributes.ELECTRO_RES;
        }
        if (element == Elements.dendro()) {
            return ECAttributes.DENDRO_RES;
        }
        if (element == Elements.cryo()) {
            return ECAttributes.CRYO_RES;
        }
        if (element == Elements.geo()) {
            return ECAttributes.GEO_RES;
        }
        return null;
    }

    public static double getBaseDmgBonus(@Nullable Entity entity) {
        return get(entity, ECAttributes.BASE_DMG_BONUS);
    }

    public static double getAdditionalDamage(@Nullable Entity entity) {
        return get(entity, ECAttributes.ADDITIONAL_DAMAGE);
    }

    public static double getLunarDmgBonus(@Nullable Entity entity) {
        return get(entity, ECAttributes.LUNAR_DMG_BONUS);
    }

    public static double getLunarChargedDmgBonus(@Nullable Entity entity) {
        return get(entity, ECAttributes.LUNAR_CHARGED_DMG_BONUS);
    }

    public static double getLunarBloomDmgBonus(@Nullable Entity entity) {
        return get(entity, ECAttributes.LUNAR_BLOOM_DMG_BONUS);
    }

    public static double getLunarCrystallizeDmgBonus(@Nullable Entity entity) {
        return get(entity, ECAttributes.LUNAR_CRYSTALLIZE_DMG_BONUS);
    }

    public static double getStellarBaseDmgBonus(@Nullable Entity entity) {
        return get(entity, ECAttributes.STELLAR_BASE_DMG_BONUS);
    }

    public static double getStellarReactionBonus(@Nullable Entity entity) {
        return get(entity, ECAttributes.STELLAR_REACTION_BONUS);
    }

    public static double getStellarDmgBonus(@Nullable Entity entity) {
        return get(entity, ECAttributes.STELLAR_DMG_BONUS);
    }
}
