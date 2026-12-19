package com.chinaex123.elemental_conflux.common.reaction;

import com.chinaex123.elemental_conflux.common.attachment.LunarCrystallizeTracker;
import com.chinaex123.elemental_conflux.common.entity.LunarCageEntity;
import com.chinaex123.elemental_conflux.common.init.ModAttachments;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

import java.util.List;

public final class LunarCrystallizeReaction {
    private static final double CAGE_SEARCH_RANGE = 6.0D;
    private static final double CAGE_SPAWN_RADIUS = 3.2D;

    private LunarCrystallizeReaction() {
    }

    public static void trigger(ReactionContext context) {
        LivingEntity target = context.target();
        if (!(target.level() instanceof ServerLevel level)) {
            return;
        }

        LunarCrystallizeTracker tracker = target.getData(ModAttachments.LUNAR_CRYSTALLIZE_TRACKER);
        List<LunarCageEntity> cages = level.getEntitiesOfClass(LunarCageEntity.class,
                target.getBoundingBox().inflate(CAGE_SEARCH_RANGE), cage -> !cage.isRemoved());
        boolean initialSpawn = cages.isEmpty();
        int toSpawn = Math.max(0, 3 - Math.min(3, cages.size()));

        if (toSpawn > 0) {
            double baseAngle = target.getRandom().nextDouble() * Math.PI * 2.0D;
            for (int i = 0; i < toSpawn; i++) {
                double angle = baseAngle + i * (Math.PI * 2.0D / toSpawn);
                double x = target.getX() + Math.cos(angle) * CAGE_SPAWN_RADIUS;
                double z = target.getZ() + Math.sin(angle) * CAGE_SPAWN_RADIUS;
                double groundY = ReactionSpawnUtil.findGroundY(level, x, target.getY(), z);
                level.addFreshEntity(new LunarCageEntity(level, x, groundY + 0.65D, z));
            }
        }

        if (initialSpawn) {
            tracker.reset();
            return;
        }

        Entity source = context.source();
        if (source != null) {
            tracker.addContributor(source.getUUID());
        }
        tracker.incrementProgress();
        if (tracker.getProgress() >= 3) {
            tracker.setProgress(tracker.getProgress() - 3);
            List<Entity> contributors = LunarDamage.resolveSources(level, tracker.getContributors(), source);
            LunarDamage.triggerCageResonance(target, contributors, source, level);
            tracker.clearContributors();
        }
    }
}
