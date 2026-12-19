package com.chinaex123.elemental_conflux.common.reaction;

import com.chinaex123.elemental_conflux.common.entity.DendroCoreEntity;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;

final class BloomReaction {

    private static final int SEED_COUNT = 1;

    private BloomReaction() {
    }

    static void trigger(ReactionContext context) {
        LivingEntity target = context.target();
        if (!(target.level() instanceof ServerLevel level)) {
            return;
        }

        double angle = target.getRandom().nextDouble() * Math.PI * 2.0D;
        for (int i = 0; i < SEED_COUNT; i++) {
            double offsetAngle = i == 0 ? angle : angle + i * (Math.PI * 2.0D / SEED_COUNT);
            double radius = 1.1D + i * 0.12D;
            double x = target.getX() + Math.cos(offsetAngle) * radius;
            double z = target.getZ() + Math.sin(offsetAngle) * radius;
            double groundY = ReactionSpawnUtil.findGroundY(level, x, target.getY(), z);
            DendroCoreEntity.spawn(level, x, groundY + 0.24D, z, context.source());
        }
    }
}
