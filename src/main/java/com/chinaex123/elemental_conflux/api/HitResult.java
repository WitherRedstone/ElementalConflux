package com.chinaex123.elemental_conflux.api;

import com.chinaex123.elemental_conflux.common.reaction.ElementReaction;

import javax.annotation.Nullable;

public record HitResult(boolean applied, @Nullable ElementReaction reaction, float calculatedDamage, boolean hurt) {
    public static final HitResult REJECTED = new HitResult(false, null, 0.0F, false);
}
