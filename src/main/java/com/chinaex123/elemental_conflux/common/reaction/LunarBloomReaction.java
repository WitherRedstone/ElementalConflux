package com.chinaex123.elemental_conflux.common.reaction;

import com.chinaex123.elemental_conflux.common.attachment.LunarBloomDew;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public final class LunarBloomReaction {
    private LunarBloomReaction() {
    }

    public static void trigger(ReactionContext context) {
        LivingEntity target = context.target();
        if (!(target.level() instanceof ServerLevel level)) {
            return;
        }
        LivingEntity recipient;
        if (context.source() instanceof LivingEntity living) {
            recipient = living;
        } else {
            Player nearest = level.getNearestPlayer(target, 8.0D);
            recipient = nearest;
        }
        if (recipient != null) {
            LunarBloomDew.trigger(recipient);
        }
    }
}
