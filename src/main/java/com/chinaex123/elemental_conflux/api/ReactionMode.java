package com.chinaex123.elemental_conflux.api;

import com.chinaex123.elemental_conflux.client.element.Element;
import com.chinaex123.elemental_conflux.common.reaction.ElementReaction;

import javax.annotation.Nullable;
import java.util.Objects;

public enum ReactionMode {
    NORMAL,
    LUNAR,
    STELLAR;

    @Nullable
    public ElementReaction resolve(@Nullable ElementReaction ordinary, @Nullable Element existing, Element incoming) {
        Objects.requireNonNull(incoming, "incoming");
        if (ordinary == null) return null;
        if (this == LUNAR) {
            if (ordinary == ElementReaction.ELECTRO_CHARGED) return ElementReaction.LUNAR_CHARGED;
            if (ordinary == ElementReaction.BLOOM) return ElementReaction.LUNAR_BLOOM;
            if (ordinary == ElementReaction.CRYSTALLIZE && existing == Elements.hydro() && incoming == Elements.geo()) {
                return ElementReaction.LUNAR_CRYSTALLIZE;
            }
        } else if (this == STELLAR) {
            if (ordinary == ElementReaction.SUPERCONDUCT) return ElementReaction.STELLAR_CONDUCT;
            if (ordinary == ElementReaction.SWIRL && existing == Elements.cryo() && incoming == Elements.anemo()) {
                return ElementReaction.STELLAR_SWIRL;
            }
        }
        return ordinary;
    }
}
