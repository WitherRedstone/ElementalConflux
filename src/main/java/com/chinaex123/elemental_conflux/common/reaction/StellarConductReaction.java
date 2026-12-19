package com.chinaex123.elemental_conflux.common.reaction;

import com.chinaex123.elemental_conflux.common.attachment.StellarRadiance;
import com.chinaex123.elemental_conflux.common.entity.StellarPrismEntity;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

public final class StellarConductReaction {
    private StellarConductReaction() {
    }

    public static void trigger(ReactionContext context) {
        LivingEntity target = context.target();
        if (!(target.level() instanceof ServerLevel level)) {
            return;
        }
        Entity source = context.source();
        double reactionCoefficient = 1.0D;
        for (StellarPrismEntity prism : level.getEntitiesOfClass(StellarPrismEntity.class,
                target.getBoundingBox().inflate(12.0D), prism -> !prism.isRemoved() && prism.contains(target))) {
            reactionCoefficient = Math.max(reactionCoefficient, 1.0D + prism.getReactionCoefficientBonus());
        }
        float damage = StellarDamage.conductDamage(target, source, reactionCoefficient);
        StellarDamage.dealStellarDamage(target, ElementReaction.STELLAR_CONDUCT, damage, source);
        level.addFreshEntity(new StellarPrismEntity(level, target.getX(), target.getY(), target.getZ(),
                source != null ? source.getUUID() : null));
        StellarRadiance.grantToNearby(level, target, source, StellarRadiance.MODE_CONDUCT);
    }
}
