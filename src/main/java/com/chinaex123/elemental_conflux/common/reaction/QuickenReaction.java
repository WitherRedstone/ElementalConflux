package com.chinaex123.elemental_conflux.common.reaction;

import com.chinaex123.elemental_conflux.common.entity.QuickenEffectEntity;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;

final class QuickenReaction {

    static void trigger(ReactionContext context) {
        LivingEntity target = context.target();
        if (!(target.level() instanceof ServerLevel level)) {
            return;
        }
        int duration = context.reactionDurationTicks();
        if (duration <= 0) {
            return;
        }

        for (QuickenEffectEntity old : level.getEntitiesOfClass(QuickenEffectEntity.class,
                target.getBoundingBox().inflate(2.0D))) {
            if (!old.isRemoved() && old.getTarget() == target) {
                old.discard();
            }
        }
        level.addFreshEntity(new QuickenEffectEntity(level, target, duration));
    }
}
