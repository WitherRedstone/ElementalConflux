package com.chinaex123.elemental_conflux.common.reaction;

import com.chinaex123.elemental_conflux.api.*;
import com.chinaex123.elemental_conflux.client.element.Element;
import com.chinaex123.elemental_conflux.common.entity.SwirlEffectEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;

final class SwirlReaction {
    public static final float DAMAGE_MULTIPLIER = 0.6F;

    private static final double RANGE = 3.0;

    private SwirlReaction() {
    }

    static void trigger(ReactionContext context) {
        LivingEntity target = context.target();
        if (!(target.level() instanceof ServerLevel level)) {
            return;
        }

        Element swirled = context.existingElement() != null && context.existingElement() != Elements.anemo()
                ? context.existingElement() : context.incomingElement();
        int color = swirled == null || swirled == Elements.anemo()
                ? ElementColors.ANEMO : ElementColors.get(swirled);

        float radius = Math.max(0.9F, target.getBbWidth() * 0.75F + 0.45F);
        level.addFreshEntity(new SwirlEffectEntity(level, target, radius, color));

        if (swirled != null && swirled != Elements.anemo()) {
            float base = context.triggerDamage() > 0.0F ? context.triggerDamage() : 1.0F;
            float damage = ReactionDamage.transformativeDamage(base, DAMAGE_MULTIPLIER, swirled, target, context.source());
            ElementalDamage.hurt(target, swirled, damage, context.source());
            for (LivingEntity other : level.getEntitiesOfClass(LivingEntity.class, target.getBoundingBox().inflate(RANGE))) {
                if (other == target || other == context.source() || !other.isAlive() || other.isSpectator()
                        || target.distanceToSqr(other) > RANGE * RANGE
                        || (context.source() != null && context.source().isAlliedTo(other))) continue;
                if (swirled == Elements.hydro()) {
                    ElementAuras.apply(other, swirled, ElementAttachment.WEAK, base, context.source());
                } else {
                    float splash = ReactionDamage.transformativeDamage(base, DAMAGE_MULTIPLIER, swirled, other, context.source());
                    ElementalDamage.hurtWithElement(other, swirled, splash, context.source());
                }
            }
        }
    }
}
