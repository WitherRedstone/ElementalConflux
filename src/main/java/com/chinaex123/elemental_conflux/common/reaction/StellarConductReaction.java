package com.chinaex123.elemental_conflux.common.reaction;

import com.chinaex123.elemental_conflux.common.attachment.StellarRadiance;
import com.chinaex123.elemental_conflux.common.entity.StellarPrismEntity;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

public final class StellarConductReaction {

    public static void trigger(ReactionContext context) {
        LivingEntity target = context.target();
        if (!(target.level() instanceof ServerLevel level)) {
            return;
        }
        Entity source = context.source();
        double reactionCoefficient = 1.0D;
        StellarPrismEntity nearestPrism = null;
        double nearestDistance = Double.MAX_VALUE;
        for (StellarPrismEntity prism : level.getEntitiesOfClass(StellarPrismEntity.class,
                target.getBoundingBox().inflate(StellarPrismEntity.FIELD_RADIUS),
                prism -> !prism.isRemoved() && prism.contains(target))) {
            reactionCoefficient = Math.max(reactionCoefficient, 1.0D + prism.getReactionCoefficientBonus());
            double distance = prism.distanceToSqr(target);
            if (distance < nearestDistance) {
                nearestPrism = prism;
                nearestDistance = distance;
            }
        }
        float damage = StellarDamage.conductDamage(target, source, reactionCoefficient);
        StellarDamage.dealStellarDamage(target, ElementReaction.STELLAR_CONDUCT, damage, source);
        if (nearestPrism != null) {
            nearestPrism.refreshDuration();
        } else {
            level.addFreshEntity(new StellarPrismEntity(level, target.getX(), target.getY(), target.getZ(),
                    source != null ? source.getUUID() : null));
        }
        StellarRadiance.grantToNearby(level, target, source, StellarRadiance.MODE_CONDUCT);
    }
}
