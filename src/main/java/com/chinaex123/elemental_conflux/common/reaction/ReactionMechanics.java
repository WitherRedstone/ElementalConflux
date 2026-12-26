package com.chinaex123.elemental_conflux.common.reaction;

import com.chinaex123.elemental_conflux.api.ElementColors;
import com.chinaex123.elemental_conflux.api.Elements;
import com.chinaex123.elemental_conflux.common.entity.DendroCoreExplosionEntity;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.particles.ParticleTypes;

public final class ReactionMechanics {

    public static void trigger(ReactionContext context) {
        int tint = switch (context.reaction()) {
            case SWIRL, STELLAR_SWIRL, CRYSTALLIZE, LUNAR_CRYSTALLIZE ->
                    context.existingElement() == null || context.existingElement() == Elements.anemo()
                            || context.existingElement() == Elements.geo()
                            ? ElementColors.get(context.incomingElement()) : ElementColors.get(context.existingElement());
            default -> ElementColors.get(context.incomingElement());
        };
        DendroCoreExplosionEntity.flash(context.target(), context.reaction(), tint);
        switch (context.reaction()) {
            case VAPORIZE, MELT -> {
                var target = context.target();
                if (target.level() instanceof ServerLevel level) {
                    boolean steam = context.reaction() == ElementReaction.VAPORIZE;
                    level.sendParticles(steam ? ParticleTypes.CLOUD : ParticleTypes.SPLASH,
                            target.getX(), target.getY() + target.getBbHeight() * 0.52, target.getZ(),
                            steam ? 8 : 12, 0.32, 0.19, 0.32, 0.055);
                }
            }
            case SWIRL -> SwirlReaction.trigger(context);
            case CRYSTALLIZE -> CrystallizeReaction.trigger(context);
            case FROZEN -> FrozenReaction.trigger(context.target(), context.reactionDurationTicks());
            case OVERLOADED -> OverloadedReaction.trigger(context.target(), context.triggerDamage(), context.source());
            case SUPERCONDUCT -> SuperconductReaction.trigger(context);
            case BURNING -> BurningReaction.trigger(context.target());
            case AGGRAVATE, SPREAD -> CatalyzeReaction.trigger(context);
            case QUICKEN -> QuickenReaction.trigger(context);
            case BLOOM -> BloomReaction.trigger(context);
            case LUNAR_CHARGED -> LunarChargedReaction.trigger(context);
            case LUNAR_BLOOM -> {
                BloomReaction.trigger(context);
                LunarBloomReaction.trigger(context);
            }
            case LUNAR_CRYSTALLIZE -> LunarCrystallizeReaction.trigger(context);
            case STELLAR_SWIRL -> StellarSwirlReaction.trigger(context);
            case STELLAR_CONDUCT -> StellarConductReaction.trigger(context);
            default -> {
                // 其余反应（感电）由元素状态与触发伤害倍率处理
            }
        }
    }
}
