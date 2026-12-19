package com.chinaex123.elemental_conflux.common.reaction;

import com.chinaex123.elemental_conflux.common.attachment.StellarRadiance;
import com.chinaex123.elemental_conflux.common.entity.StellarVortexEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public final class StellarSwirlReaction {
    private static final double VORTEX_SEARCH_RANGE = 8.0D;

    private StellarSwirlReaction() {
    }

    public static void trigger(ReactionContext context) {
        LivingEntity target = context.target();
        if (!(target.level() instanceof ServerLevel level)) {
            return;
        }
        Entity source = context.source();
        float windDamage = StellarDamage.swirlWindDamage(target, source);
        StellarDamage.dealStellarDamage(target, ElementReaction.STELLAR_SWIRL, windDamage, source);

        List<StellarVortexEntity> vortices = level.getEntitiesOfClass(StellarVortexEntity.class,
                target.getBoundingBox().inflate(VORTEX_SEARCH_RANGE), vortex -> !vortex.isRemoved());
        StellarVortexEntity nearest = null;
        double nearestDist = VORTEX_SEARCH_RANGE * VORTEX_SEARCH_RANGE;
        for (StellarVortexEntity vortex : vortices) {
            double dist = vortex.distanceToSqr(target);
            if (dist <= nearestDist) {
                nearest = vortex;
                nearestDist = dist;
            }
        }
        if (nearest != null) {
            nearest.registerTrigger(level, source);
        } else {
            Vec3 center = target.position().add(0.0D, target.getBbHeight() * 0.5D, 0.0D);
            level.addFreshEntity(new StellarVortexEntity(level, center.x, center.y, center.z,
                    source != null ? source.getUUID() : null));
        }
        StellarRadiance.grantToNearby(level, target, source, StellarRadiance.MODE_SWIRL);
    }
}
