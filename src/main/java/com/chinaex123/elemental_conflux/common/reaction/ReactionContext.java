package com.chinaex123.elemental_conflux.common.reaction;

import com.chinaex123.elemental_conflux.api.ElementAttachment;
import com.chinaex123.elemental_conflux.client.element.Element;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

import javax.annotation.Nullable;

public record ReactionContext(LivingEntity target, ElementReaction reaction, Element incomingElement,
        @Nullable Element existingElement, ElementAttachment incomingAttachment,
        double existingGauge, double existingDecayPerTick, double consumedGauge, int reactionDurationTicks,
        float triggerDamage, @Nullable Entity source) {
}
