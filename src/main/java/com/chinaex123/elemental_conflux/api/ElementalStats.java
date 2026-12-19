package com.chinaex123.elemental_conflux.api;

import com.chinaex123.elemental_conflux.client.element.Element;
import com.chinaex123.elemental_conflux.common.init.ModAttributes;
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
        return get(entity, ModAttributes.MAX_HP);
    }

    public static double getAtk(@Nullable Entity entity) {
        return get(entity, ModAttributes.ATK);
    }

    public static double getDef(@Nullable Entity entity) {
        return get(entity, ModAttributes.DEF);
    }

    public static double getElementalMastery(@Nullable Entity entity) {
        return get(entity, ModAttributes.ELEMENTAL_MASTERY);
    }

    public static double getCritRate(@Nullable Entity entity) {
        return get(entity, ModAttributes.CRIT_RATE);
    }

    public static double getCritDmg(@Nullable Entity entity) {
        return get(entity, ModAttributes.CRIT_DMG);
    }

    public static double getEnergyRecharge(@Nullable Entity entity) {
        return get(entity, ModAttributes.ENERGY_RECHARGE);
    }

    public static double getHealingBonus(@Nullable Entity entity) {
        return get(entity, ModAttributes.HEALING_BONUS);
    }

    public static double getIncomingHealingBonus(@Nullable Entity entity) {
        return get(entity, ModAttributes.INCOMING_HEALING_BONUS);
    }

    public static double getCooldownReduction(@Nullable Entity entity) {
        return get(entity, ModAttributes.COOLDOWN_REDUCTION);
    }

    public static double getShieldStrength(@Nullable Entity entity) {
        return get(entity, ModAttributes.SHIELD_STRENGTH);
    }

    public static double getTransformativeReactionBonus(@Nullable Entity entity) {
        return get(entity, ModAttributes.TRANSFORMATIVE_REACTION_BONUS);
    }

    public static double getDmgBonus(@Nullable Entity entity, @Nullable Element element) {
        double bonus = get(entity, ModAttributes.DMG_BONUS);
        if (element == null) {
            return bonus + get(entity, ModAttributes.PHYSICAL_DMG_BONUS);
        }
        Holder<Attribute> elementBonus = elementDmgBonusAttribute(element);
        return elementBonus == null ? bonus : bonus + get(entity, elementBonus);
    }

    public static double getResistance(@Nullable Entity entity, @Nullable Element element) {
        if (element == null) {
            return get(entity, ModAttributes.PHYSICAL_RES);
        }
        double resistance = get(entity, ModAttributes.ELEMENTAL_RES);
        Holder<Attribute> elementRes = elementResistanceAttribute(element);
        return elementRes == null ? resistance : resistance + get(entity, elementRes);
    }

    public static double getResReduction(@Nullable Entity entity) {
        return get(entity, ModAttributes.RES_REDUCTION);
    }

    public static double getDefMultiplier(@Nullable Entity entity) {
        return get(entity, ModAttributes.DEF_MULTIPLIER);
    }

    @Nullable
    private static Holder<Attribute> elementDmgBonusAttribute(Element element) {
        if (element == Elements.pyro()) {
            return ModAttributes.PYRO_DMG_BONUS;
        }
        if (element == Elements.hydro()) {
            return ModAttributes.HYDRO_DMG_BONUS;
        }
        if (element == Elements.anemo()) {
            return ModAttributes.ANEMO_DMG_BONUS;
        }
        if (element == Elements.electro()) {
            return ModAttributes.ELECTRO_DMG_BONUS;
        }
        if (element == Elements.dendro()) {
            return ModAttributes.DENDRO_DMG_BONUS;
        }
        if (element == Elements.cryo()) {
            return ModAttributes.CRYO_DMG_BONUS;
        }
        if (element == Elements.geo()) {
            return ModAttributes.GEO_DMG_BONUS;
        }
        return null;
    }

    @Nullable
    private static Holder<Attribute> elementResistanceAttribute(Element element) {
        if (element == Elements.pyro()) {
            return ModAttributes.PYRO_RES;
        }
        if (element == Elements.hydro()) {
            return ModAttributes.HYDRO_RES;
        }
        if (element == Elements.anemo()) {
            return ModAttributes.ANEMO_RES;
        }
        if (element == Elements.electro()) {
            return ModAttributes.ELECTRO_RES;
        }
        if (element == Elements.dendro()) {
            return ModAttributes.DENDRO_RES;
        }
        if (element == Elements.cryo()) {
            return ModAttributes.CRYO_RES;
        }
        if (element == Elements.geo()) {
            return ModAttributes.GEO_RES;
        }
        return null;
    }

    public static double getBaseDmgBonus(@Nullable Entity entity) {
        return get(entity, ModAttributes.BASE_DMG_BONUS);
    }

    public static double getAdditionalDamage(@Nullable Entity entity) {
        return get(entity, ModAttributes.ADDITIONAL_DAMAGE);
    }

    public static double getLunarDmgBonus(@Nullable Entity entity) {
        return get(entity, ModAttributes.LUNAR_DMG_BONUS);
    }

    public static double getLunarChargedDmgBonus(@Nullable Entity entity) {
        return get(entity, ModAttributes.LUNAR_CHARGED_DMG_BONUS);
    }

    public static double getLunarBloomDmgBonus(@Nullable Entity entity) {
        return get(entity, ModAttributes.LUNAR_BLOOM_DMG_BONUS);
    }

    public static double getLunarCrystallizeDmgBonus(@Nullable Entity entity) {
        return get(entity, ModAttributes.LUNAR_CRYSTALLIZE_DMG_BONUS);
    }

    public static double getStellarBaseDmgBonus(@Nullable Entity entity) {
        return get(entity, ModAttributes.STELLAR_BASE_DMG_BONUS);
    }

    public static double getStellarReactionBonus(@Nullable Entity entity) {
        return get(entity, ModAttributes.STELLAR_REACTION_BONUS);
    }

    public static double getStellarDmgBonus(@Nullable Entity entity) {
        return get(entity, ModAttributes.STELLAR_DMG_BONUS);
    }
}
