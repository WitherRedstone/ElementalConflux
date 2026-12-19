package com.chinaex123.elemental_conflux.common.reaction;

import com.chinaex123.elemental_conflux.api.ElementalDamage;
import com.chinaex123.elemental_conflux.api.Elements;
import com.chinaex123.elemental_conflux.client.element.Element;

import net.minecraft.server.level.ServerLevel;

final class CatalyzeReaction {
    private CatalyzeReaction() {
    }

    static void trigger(ReactionContext context) {
        if (!(context.target().level() instanceof ServerLevel)) {
            return;
        }
        float base = context.triggerDamage() > 0.0F ? context.triggerDamage() : 1.0F;
        Element element;
        float multiplier;
        if (context.reaction() == ElementReaction.AGGRAVATE) {
            element = Elements.electro();
            multiplier = 1.15F;
        } else if (context.reaction() == ElementReaction.SPREAD) {
            element = Elements.dendro();
            multiplier = 1.25F;
        } else {
            return;
        }
        float damage = ReactionDamage.catalyzeDamage(base, multiplier, element, context.target(), context.source());
        ElementalDamage.hurt(context.target(), element, damage, context.source());
    }
}
