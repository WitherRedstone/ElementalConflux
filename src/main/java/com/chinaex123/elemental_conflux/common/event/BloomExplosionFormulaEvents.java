package com.chinaex123.elemental_conflux.common.event;

import com.chinaex123.elemental_conflux.ElementalConflux;
import com.chinaex123.elemental_conflux.api.ElementalDamage;
import com.chinaex123.elemental_conflux.api.ElementalStats;
import com.chinaex123.elemental_conflux.common.reaction.DendroCoreExplosionType;
import com.chinaex123.elemental_conflux.common.reaction.ReactionDamage;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

@EventBusSubscriber(modid = ElementalConflux.MODID)
public final class BloomExplosionFormulaEvents {

    /** EM 系数：1 + 16 * EM / (EM + 2000) */
    public static final double EM_COEFFICIENT = ReactionDamage.TRANSFORMATIVE_EM_COEFFICIENT;
    public static final double EM_CONSTANT = ReactionDamage.TRANSFORMATIVE_EM_OFFSET;

    private BloomExplosionFormulaEvents() {
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onLivingDamagePre(LivingDamageEvent.Pre event) {
        LivingEntity target = event.getEntity();
        if (target.level().isClientSide()) {
            return;
        }

        DendroCoreExplosionType type = ElementalDamage.getBloomExplosionType(event.getSource());
        if (type == null) {
            return;
        }

        float mitigatedBase = event.getNewDamage();
        if (mitigatedBase <= 0.0F) {
            event.setNewDamage(0.0F);
            return;
        }

        Entity source = event.getSource().getEntity();
        double mastery = ElementalStats.getElementalMastery(source);
        double bonus = ElementalStats.getTransformativeReactionBonus(source);
        double resistance = ReactionDamage.resistanceMultiplier(target, type.getElement(), source);
        float finalDamage = calculateFinalDamage(mitigatedBase, type, mastery, bonus, resistance, target instanceof Player);

        event.setNewDamage(finalDamage);
    }

    public static float calculateFinalDamage(float mitigatedBase, DendroCoreExplosionType type,
            double mastery, double bonus, boolean playerTarget) {
        return calculateFinalDamage(mitigatedBase, type, mastery, bonus, 1.0D, playerTarget);
    }

    public static float calculateFinalDamage(float mitigatedBase, DendroCoreExplosionType type,
            double mastery, double bonus, double resistanceMultiplier, boolean playerTarget) {
        if (mitigatedBase <= 0.0F) {
            return 0.0F;
        }

        double reactionFactor = ReactionDamage.transformativeMasteryFactor(mastery, bonus);
        double finalDamage = mitigatedBase * type.getReactionMultiplier() * reactionFactor
                * Math.max(0.0D, resistanceMultiplier);
        if (playerTarget) {
            finalDamage *= DendroCoreExplosionType.PLAYER_DAMAGE_MULTIPLIER;
        }
        return (float) Math.max(0.0D, finalDamage);
    }
}
