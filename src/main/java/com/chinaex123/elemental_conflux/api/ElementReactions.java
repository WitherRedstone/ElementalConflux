package com.chinaex123.elemental_conflux.api;

import com.chinaex123.elemental_conflux.common.attachment.ElementAura;
import com.chinaex123.elemental_conflux.common.init.ModAttachments;
import com.chinaex123.elemental_conflux.common.reaction.ReactionState;
import net.minecraft.world.entity.LivingEntity;

import javax.annotation.Nullable;

public final class ElementReactions {

    @Nullable
    public static ReactionState getState(LivingEntity entity) {
        ElementAura aura = entity.getExistingDataOrNull(ModAttachments.ELEMENT_AURA);
        return aura == null ? null : aura.getState();
    }

    public static boolean hasState(LivingEntity entity, ReactionState state) {
        return getState(entity) == state;
    }

    public static double getStateGauge(LivingEntity entity) {
        ElementAura aura = entity.getExistingDataOrNull(ModAttachments.ELEMENT_AURA);
        return aura == null ? 0.0D : aura.getStateGauge();
    }

    public static int getStateRemainingTicks(LivingEntity entity) {
        ElementAura aura = entity.getExistingDataOrNull(ModAttachments.ELEMENT_AURA);
        return aura == null ? 0 : aura.getStateRemainingTicks();
    }

    public static void clearState(LivingEntity entity) {
        if (entity.level().isClientSide()) {
            return;
        }

        ElementAura aura = entity.getExistingDataOrNull(ModAttachments.ELEMENT_AURA);
        if (aura != null) {
            aura.clearState();
        }
    }
}
