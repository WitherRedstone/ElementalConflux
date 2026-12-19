package com.chinaex123.elemental_conflux.common.reaction;

import com.chinaex123.elemental_conflux.common.entity.LunarStormCloudEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public final class LunarChargedReaction {
    private static final double REFRESH_RANGE = 8.0D;
    private static final double MIN_CLOUD_DISTANCE = 2.5D;

    private LunarChargedReaction() {
    }

    public static void trigger(ReactionContext context) {
        LivingEntity target = context.target();
        if (!(target.level() instanceof ServerLevel level)) {
            return;
        }
        Vec3 spawnPos = target.position().add(0.0D, target.getBbHeight() + 1.2D, 0.0D);

        List<LunarStormCloudEntity> clouds = level.getEntitiesOfClass(LunarStormCloudEntity.class,
                target.getBoundingBox().inflate(REFRESH_RANGE), cloud -> !cloud.isRemoved());
        LunarStormCloudEntity nearest = null;
        double nearestDist = REFRESH_RANGE * REFRESH_RANGE;
        for (LunarStormCloudEntity cloud : clouds) {
            double dist = cloud.getSpawnPos().distanceToSqr(spawnPos);
            if (dist <= nearestDist) {
                nearest = cloud;
                nearestDist = dist;
            }
        }

        if (nearest != null) {
            nearest.refreshLifetime();
            Vec3 keptPos = nearest.getSpawnPos();
            for (LunarStormCloudEntity cloud : clouds) {
                if (cloud != nearest && cloud.getSpawnPos().distanceToSqr(keptPos) <= MIN_CLOUD_DISTANCE * MIN_CLOUD_DISTANCE) {
                    cloud.discard();
                }
            }
            return;
        }

        for (LunarStormCloudEntity cloud : clouds) {
            if (cloud.getSpawnPos().distanceToSqr(spawnPos) <= MIN_CLOUD_DISTANCE * MIN_CLOUD_DISTANCE) {
                cloud.discard();
            }
        }
        level.addFreshEntity(new LunarStormCloudEntity(level, spawnPos,
                context.source() != null ? context.source().getUUID() : null));
    }
}
