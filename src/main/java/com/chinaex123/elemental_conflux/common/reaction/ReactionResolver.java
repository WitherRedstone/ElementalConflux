package com.chinaex123.elemental_conflux.common.reaction;

import com.chinaex123.elemental_conflux.api.Elements;
import com.chinaex123.elemental_conflux.client.element.Element;

import javax.annotation.Nullable;

public final class ReactionResolver {

    public record Outcome(@Nullable ElementReaction reaction, @Nullable Element resultingElement,
            @Nullable ReactionState resultingState, int resultingStateTicks) {
        public boolean isReaction() {
            return reaction != null;
        }
    }

    public static Outcome resolve(@Nullable Element existingElement, @Nullable ReactionState existingState,
            Element incoming) {
        if (existingState == ReactionState.QUICKEN) {
            if (incoming == Elements.electro()) {
                return reaction(ElementReaction.AGGRAVATE, ReactionState.QUICKEN, 0);
            }
            if (incoming == Elements.dendro()) {
                return reaction(ElementReaction.SPREAD, ReactionState.QUICKEN, 0);
            }
            return new Outcome(null, incoming, null, 0);
        }

        if (existingState == ReactionState.ELECTRO_CHARGED) {
            return new Outcome(null, incoming, null, 0);
        }

        if (existingElement == null || existingElement == incoming) {
            return new Outcome(null, incoming, null, 0);
        }

        ElementReaction reaction = reactionBetween(existingElement, incoming);
        if (reaction == null) {
            return new Outcome(null, incoming, null, 0);
        }

        return switch (reaction) {
            case QUICKEN -> reaction(reaction, ReactionState.QUICKEN, 0);
            case ELECTRO_CHARGED -> reaction(reaction, ReactionState.ELECTRO_CHARGED, 0);
            default -> reaction(reaction, null, 0);
        };
    }

    @Nullable
    public static ElementReaction reactionBetween(Element first, Element second) {
        if (first == second) {
            return null;
        }

        if (first == Elements.anemo() || second == Elements.anemo()) {
            Element other = first == Elements.anemo() ? second : first;
            return isSwirlOrCrystallizeTarget(other) ? ElementReaction.SWIRL : null;
        }

        if (first == Elements.geo() || second == Elements.geo()) {
            Element other = first == Elements.geo() ? second : first;
            return isSwirlOrCrystallizeTarget(other) ? ElementReaction.CRYSTALLIZE : null;
        }

        if (isPair(first, second, Elements.pyro(), Elements.hydro())) {
            return ElementReaction.VAPORIZE;
        }
        if (isPair(first, second, Elements.cryo(), Elements.pyro())) {
            return ElementReaction.MELT;
        }
        if (isPair(first, second, Elements.electro(), Elements.pyro())) {
            return ElementReaction.OVERLOADED;
        }
        if (isPair(first, second, Elements.electro(), Elements.cryo())) {
            return ElementReaction.SUPERCONDUCT;
        }
        if (isPair(first, second, Elements.hydro(), Elements.electro())) {
            return ElementReaction.ELECTRO_CHARGED;
        }
        if (isPair(first, second, Elements.hydro(), Elements.cryo())) {
            return ElementReaction.FROZEN;
        }
        if (isPair(first, second, Elements.pyro(), Elements.dendro())) {
            return ElementReaction.BURNING;
        }
        if (isPair(first, second, Elements.electro(), Elements.dendro())) {
            return ElementReaction.QUICKEN;
        }
        if (isPair(first, second, Elements.hydro(), Elements.dendro())) {
            return ElementReaction.BLOOM;
        }
        return null;
    }

    public static boolean isNonAttaching(Element element) {
        return element == Elements.anemo() || element == Elements.geo();
    }

    private static boolean isSwirlOrCrystallizeTarget(Element element) {
        return element == Elements.pyro()
                || element == Elements.hydro()
                || element == Elements.cryo()
                || element == Elements.electro();
    }

    private static boolean isPair(Element first, Element second, Element a, Element b) {
        return (first == a && second == b) || (first == b && second == a);
    }

    private static Outcome reaction(ElementReaction reaction, @Nullable ReactionState state, int stateTicks) {
        return new Outcome(reaction, null, state, stateTicks);
    }
}
