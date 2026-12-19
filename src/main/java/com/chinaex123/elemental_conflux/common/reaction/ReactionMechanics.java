package com.chinaex123.elemental_conflux.common.reaction;

public final class ReactionMechanics {

    public static void trigger(ReactionContext context) {
        switch (context.reaction()) {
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
                // 其余反应（原激化、感电、蒸发、融化）由元素状态与触发伤害倍率处理
            }
        }
    }
}
