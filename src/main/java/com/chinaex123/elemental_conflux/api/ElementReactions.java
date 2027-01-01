package com.chinaex123.elemental_conflux.api;

import com.chinaex123.elemental_conflux.client.element.Element;
import com.chinaex123.elemental_conflux.common.attachment.ElementAura;
import com.chinaex123.elemental_conflux.common.entity.DendroCoreEntity;
import com.chinaex123.elemental_conflux.common.init.ModAttachments;
import com.chinaex123.elemental_conflux.common.reaction.DendroCoreExplosionType;
import com.chinaex123.elemental_conflux.common.reaction.ElementReaction;
import com.chinaex123.elemental_conflux.common.reaction.FrozenReaction;
import com.chinaex123.elemental_conflux.common.reaction.ReactionState;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

import javax.annotation.Nullable;
import java.util.Objects;

public final class ElementReactions {

    public static ReactionResult trigger(LivingEntity target, ElementReaction reaction, @Nullable Entity source) {
        return trigger(target, ReactionRequest.of(reaction, source));
    }

    public static ReactionResult trigger(LivingEntity target, ElementReaction reaction, Element incoming,
            ElementAttachment attachment, float baseDamage, @Nullable Entity source) {
        return trigger(target, ReactionRequest.builder(reaction).incoming(incoming).attachment(attachment)
                .baseDamage(baseDamage).source(source).build());
    }

    public static ReactionResult trigger(LivingEntity target, ReactionRequest request) {
        Objects.requireNonNull(target, "target");
        Objects.requireNonNull(request, "request");
        ElementReaction reaction = request.reaction();
        if (!(target.level() instanceof ServerLevel level)) {
            return new ReactionResult(ReactionResult.Status.CLIENT_SIDE, reaction, null);
        }
        if (!target.isAlive() || target.isRemoved()) {
            return new ReactionResult(ReactionResult.Status.INVALID_TARGET, reaction, null);
        }
        Inputs inputs = resolveInputs(target, request);
        if (inputs == null) {
            return new ReactionResult(ReactionResult.Status.INVALID_REQUEST, reaction, null);
        }

        ElementAura aura = target.getData(ModAttachments.ELEMENT_AURA);
        if (aura.getState() == ReactionState.BURNING) target.clearFire();
        var ice = FrozenReaction.findIce(level, target);
        if (ice != null) ice.shatter();
        aura.clear();

        if (reaction == ElementReaction.SHATTERED) {
            target.syncData(ModAttachments.ELEMENT_AURA);
            ElementalDamage.hurtShatter(target, request.source());
            return new ReactionResult(ReactionResult.Status.EXECUTED, reaction, null);
        }
        if (reaction == ElementReaction.HYPERBLOOM || reaction == ElementReaction.BURGEON) {
            target.syncData(ModAttachments.ELEMENT_AURA);
            DendroCoreEntity core = new DendroCoreEntity(level, target.getX(),
                    target.getY() + target.getBbHeight() * 0.5D, target.getZ());
            core.explode(reaction == ElementReaction.HYPERBLOOM
                    ? DendroCoreExplosionType.HYPERBLOOM : DendroCoreExplosionType.BURGEON, request.source());
            return new ReactionResult(ReactionResult.Status.EXECUTED, reaction, null);
        }

        if (reaction == ElementReaction.AGGRAVATE || reaction == ElementReaction.SPREAD) {
            aura.startQuicken(request.auraAttachment().getInitialGauge());
        } else {
            aura.setElementResidual(inputs.aura(), request.auraAttachment().getInitialGauge(),
                    request.auraAttachment().getDecayPerTick());
            aura.setElementSourceUuid(request.auraSource() == null ? null : request.auraSource().getUUID());
        }
        ElementAuras.ApplyResult applied = ElementAuras.executeReaction(target, inputs.incoming(),
                request.attachment(), request.baseDamage(), request.source(), reaction);
        HitResult hit = switch (reaction) {
            case VAPORIZE, MELT, AGGRAVATE, SPREAD -> ElementalDamage.hurtResolvedHit(target, inputs.incoming(),
                    request.baseDamage(), applied, request.source());
            default -> null;
        };
        return new ReactionResult(ReactionResult.Status.EXECUTED, reaction, hit);
    }

    @Nullable
    private static Inputs resolveInputs(LivingEntity target, ReactionRequest request) {
        return switch (request.reaction()) {
            case VAPORIZE -> paired(request, Elements.hydro(), Elements.pyro(), Elements.hydro());
            case MELT -> paired(request, Elements.pyro(), Elements.cryo(), Elements.pyro());
            case OVERLOADED -> paired(request, Elements.electro(), Elements.pyro(), Elements.electro());
            case SUPERCONDUCT, STELLAR_CONDUCT -> paired(request, Elements.electro(), Elements.cryo(), Elements.electro());
            case ELECTRO_CHARGED, LUNAR_CHARGED -> paired(request, Elements.electro(), Elements.hydro(), Elements.electro());
            case FROZEN -> paired(request, Elements.cryo(), Elements.hydro(), Elements.cryo());
            case BURNING -> paired(request, Elements.pyro(), Elements.dendro(), Elements.pyro());
            case QUICKEN -> paired(request, Elements.electro(), Elements.dendro(), Elements.electro());
            case BLOOM, LUNAR_BLOOM -> paired(request, Elements.hydro(), Elements.dendro(), Elements.hydro());
            case AGGRAVATE -> fixed(request, Elements.electro(), Elements.dendro());
            case SPREAD -> fixed(request, Elements.dendro(), Elements.electro());
            case LUNAR_CRYSTALLIZE -> fixed(request, Elements.geo(), Elements.hydro());
            case STELLAR_SWIRL -> fixed(request, Elements.anemo(), Elements.cryo());
            case HYPERBLOOM -> fixed(request, Elements.electro(), Elements.dendro());
            case BURGEON -> fixed(request, Elements.pyro(), Elements.dendro());
            case SHATTERED -> fixed(request, Elements.geo(), Elements.cryo());
            case SWIRL, CRYSTALLIZE -> {
                Element incoming = request.reaction() == ElementReaction.SWIRL ? Elements.anemo() : Elements.geo();
                Element underlying = request.auraElement() != null ? request.auraElement() : ElementAuras.getElement(target);
                yield (request.incomingElement() == null || request.incomingElement() == incoming)
                        && isSwirlable(underlying) ? new Inputs(incoming, underlying) : null;
            }
        };
    }

    @Nullable
    private static Inputs paired(ReactionRequest request, Element first, Element second, Element defaultIncoming) {
        Element incoming = request.incomingElement();
        Element underlying = request.auraElement();
        if (incoming == null) incoming = underlying == first ? second : underlying == second ? first : defaultIncoming;
        if (underlying == null) underlying = incoming == first ? second : incoming == second ? first : null;
        return (incoming == first && underlying == second) || (incoming == second && underlying == first)
                ? new Inputs(incoming, underlying) : null;
    }

    @Nullable
    private static Inputs fixed(ReactionRequest request, Element incoming, Element underlying) {
        return (request.incomingElement() == null || request.incomingElement() == incoming)
                && (request.auraElement() == null || request.auraElement() == underlying)
                ? new Inputs(incoming, underlying) : null;
    }

    private static boolean isSwirlable(@Nullable Element element) {
        return element != null && (element == Elements.pyro() || element == Elements.hydro()
                || element == Elements.cryo() || element == Elements.electro());
    }

    private record Inputs(Element incoming, Element aura) {
    }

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
            if (aura.getState() == ReactionState.BURNING) entity.clearFire();
            aura.clearState();
            entity.syncData(ModAttachments.ELEMENT_AURA);
        }
    }
}
