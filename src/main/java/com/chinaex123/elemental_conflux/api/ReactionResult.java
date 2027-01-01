package com.chinaex123.elemental_conflux.api;

import com.chinaex123.elemental_conflux.common.reaction.ElementReaction;

import javax.annotation.Nullable;

public record ReactionResult(Status status, ElementReaction reaction, @Nullable HitResult hitResult) {
    public enum Status {
        EXECUTED, CLIENT_SIDE, INVALID_REQUEST, INVALID_TARGET
    }

    public boolean executed() {
        return status == Status.EXECUTED;
    }
}
