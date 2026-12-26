package com.chinaex123.elemental_conflux.api;

import com.chinaex123.elemental_conflux.client.element.Element;
import com.chinaex123.elemental_conflux.common.attachment.ElementAura;
import com.chinaex123.elemental_conflux.common.entity.DendroCoreExplosionEntity;
import com.chinaex123.elemental_conflux.common.init.ModAttachments;
import com.chinaex123.elemental_conflux.common.reaction.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public final class ElementAuras {

    /** 没有伴随伤害事件时，反应机制默认使用的触发伤害量 */
    public static final float DEFAULT_APPLICATION_AMOUNT = 1.0F;
    /** 默认 ICD 时间间隔：2.5 秒 */
    public static final int DEFAULT_ICD_INTERVAL_TICKS = 50;
    /** 默认 ICD 命中次数：3 次 */
    public static final int DEFAULT_ICD_HIT_COUNT = 3;
    /** 感电每跳各扣除的元素量 */
    public static final double ELECTRO_CHARGED_DRAIN_PER_TICK = 0.4D;

    public record ApplyResult(boolean applied, float amplifyingMultiplier, @Nullable ElementReaction reaction) {
        public static final ApplyResult FAILED = new ApplyResult(false, 1.0F, null);
        public static final ApplyResult NONE = new ApplyResult(true, 1.0F, null);
    }

    @Nullable
    public static Element getElement(LivingEntity entity) {
        ElementAura aura = entity.getExistingDataOrNull(ModAttachments.ELEMENT_AURA);
        return aura == null ? null : aura.getElement();
    }

    public static boolean hasElement(LivingEntity entity, Element element) {
        return getElement(entity) == element;
    }

    public static List<Element> getElements(LivingEntity entity) {
        ElementAura aura = entity.getExistingDataOrNull(ModAttachments.ELEMENT_AURA);
        if (aura == null) {
            return List.of();
        }
        if (aura.getElement() != null) {
            return List.of(aura.getElement());
        }
        if (aura.getState() == ReactionState.ELECTRO_CHARGED || aura.getState() == ReactionState.LUNAR_CHARGED) {
            return List.of(Elements.hydro(), Elements.electro());
        }
        return List.of();
    }

    public static double getGauge(LivingEntity entity) {
        ElementAura aura = entity.getExistingDataOrNull(ModAttachments.ELEMENT_AURA);
        return aura == null ? 0.0D : aura.getElementGauge();
    }

    public static double getDecayPerSecond(LivingEntity entity) {
        ElementAura aura = entity.getExistingDataOrNull(ModAttachments.ELEMENT_AURA);
        return aura == null ? 0.0D : aura.getElementDecayPerSecond();
    }

    public static int getRemainingTicks(LivingEntity entity) {
        ElementAura aura = entity.getExistingDataOrNull(ModAttachments.ELEMENT_AURA);
        return aura == null ? 0 : aura.getRemainingTicks();
    }

    public static boolean apply(LivingEntity entity, Element element) {
        return apply(entity, element, ElementAttachment.WEAK);
    }

    public static boolean apply(LivingEntity entity, Element element, ElementAttachment attachment) {
        return apply(entity, element, attachment, DEFAULT_APPLICATION_AMOUNT, null);
    }

    public static boolean apply(LivingEntity entity, Element element, ElementAttachment attachment, float triggerDamage,
            @Nullable Entity triggerSource) {
        return applyInternal(entity, element, attachment, true, triggerDamage, triggerSource).applied();
    }

    public static boolean applySilently(LivingEntity entity, Element element) {
        return applySilently(entity, element, ElementAttachment.WEAK);
    }

    public static boolean applySilently(LivingEntity entity, Element element, ElementAttachment attachment) {
        return applySilently(entity, element, attachment, DEFAULT_APPLICATION_AMOUNT, null);
    }

    public static boolean applySilently(LivingEntity entity, Element element, ElementAttachment attachment, float triggerDamage,
            @Nullable Entity triggerSource) {
        return applyInternal(entity, element, attachment, false, triggerDamage, triggerSource).applied();
    }

    public static ApplyResult applySilentlyForDamage(LivingEntity entity, Element element, ElementAttachment attachment,
            float triggerDamage, @Nullable Entity triggerSource) {
        return applyInternal(entity, element, attachment, false, triggerDamage, triggerSource);
    }

    private static ApplyResult applyInternal(LivingEntity entity, Element element, ElementAttachment attachment,
            boolean showFloatingText, float triggerDamage, @Nullable Entity triggerSource) {
        if (entity.level().isClientSide()) {
            return ApplyResult.FAILED;
        }

        Objects.requireNonNull(element, "element");
        Objects.requireNonNull(attachment, "attachment");

        ElementAura aura = entity.getData(ModAttachments.ELEMENT_AURA);
        long gameTime = entity.level().getGameTime();
        if (!aura.tryPassIcd(element, gameTime, DEFAULT_ICD_INTERVAL_TICKS, DEFAULT_ICD_HIT_COUNT)) {
            return ApplyResult.FAILED;
        }

        boolean nonAttaching = ReactionResolver.isNonAttaching(element);
        double incomingAmount = attachment.getAmountUnits();
        double incomingGauge = attachment.getInitialGauge();
        double incomingDecay = attachment.getDecayPerTick();

        if (aura.getState() == ReactionState.ELECTRO_CHARGED || aura.getState() == ReactionState.LUNAR_CHARGED) {
            boolean lunar = aura.getState() == ReactionState.LUNAR_CHARGED;
            if (element == Elements.hydro() || element == Elements.electro()) {
                aura.refreshElectroChargedSide(element, attachment,
                        triggerSource != null ? triggerSource.getUUID() : null);
                if (lunar && triggerSource != null) {
                    ElementDisplay.showLunarReaction(entity, ElementReaction.LUNAR_CHARGED);
                    ReactionMechanics.trigger(new ReactionContext(entity, ElementReaction.LUNAR_CHARGED, element, null,
                            attachment, 0.0D, 0.0D, 0.0D, 0, triggerDamage, triggerSource));
                    return new ApplyResult(true, 1.0F, ElementReaction.LUNAR_CHARGED);
                }
                return ApplyResult.NONE;
            }
            if (nonAttaching) {
                return ApplyResult.NONE;
            }
            aura.clearState();
        }

        if (aura.getState() == ReactionState.QUICKEN) {
            if (element == Elements.electro() || element == Elements.dendro()) {
                ElementReaction reaction = element == Elements.electro()
                        ? ElementReaction.AGGRAVATE : ElementReaction.SPREAD;
                ElementDisplay.showReaction(entity, reaction);
                ReactionMechanics.trigger(new ReactionContext(entity, reaction, element, null, attachment,
                        0.0D, 0.0D, 0.0D, 0, triggerDamage, triggerSource));
                return new ApplyResult(true, 1.0F, reaction);
            }
            if (nonAttaching) {
                return ApplyResult.NONE;
            }
            aura.clearState();
        } else if (aura.getState() == ReactionState.BURNING) {
            if (nonAttaching) {
                return ApplyResult.NONE;
            }
            aura.clearState();
            entity.clearFire();
        }

        Element existing = aura.getElement();
        if (existing == null) {
            if (nonAttaching) {
                return ApplyResult.NONE;
            }
            aura.applyElement(element, attachment);
            if (triggerSource != null) {
                aura.setElementSourceUuid(triggerSource.getUUID());
            }
            entity.syncData(ModAttachments.ELEMENT_AURA);
            if (showFloatingText) {
                ElementDisplay.showElement(entity, element);
            }
            return ApplyResult.NONE;
        }

        if (existing == element) {
            aura.applyElement(element, attachment);
            if (triggerSource != null) {
                aura.setElementSourceUuid(triggerSource.getUUID());
            }
            return ApplyResult.NONE;
        }

        ElementReaction reaction = ReactionResolver.reactionBetween(existing, element);
        if (reaction == null) {
            if (nonAttaching) {
                return ApplyResult.NONE;
            }
            aura.applyElement(element, attachment);
            entity.syncData(ModAttachments.ELEMENT_AURA);
            if (showFloatingText) {
                ElementDisplay.showElement(entity, element);
            }
            return ApplyResult.NONE;
        }

        if (StellarEnvironment.isStellarEnvironment(entity.level())) {
            if (reaction == ElementReaction.SWIRL && existing == Elements.cryo() && element == Elements.anemo()) {
                reaction = ElementReaction.STELLAR_SWIRL;
            } else if (reaction == ElementReaction.SUPERCONDUCT) {
                reaction = ElementReaction.STELLAR_CONDUCT;
            }
        }

        if (LunarEnvironment.isLunarEnvironment(entity.level()) && triggerSource != null) {
            if (reaction == ElementReaction.ELECTRO_CHARGED) {
                reaction = ElementReaction.LUNAR_CHARGED;
            } else if (reaction == ElementReaction.BLOOM) {
                reaction = ElementReaction.LUNAR_BLOOM;
            } else if (reaction == ElementReaction.CRYSTALLIZE
                    && existing == Elements.hydro() && element == Elements.geo()) {
                reaction = ElementReaction.LUNAR_CRYSTALLIZE;
            }
        }

        if (reaction == ElementReaction.CRYSTALLIZE && !aura.tryPassCrystallize(gameTime)) {
            return ApplyResult.NONE;
        }

        double existingGauge = aura.getElementGauge();
        double existingDecay = aura.getElementDecayPerTick();
        double consumedGauge = 0.0D;
        float amplifyingMultiplier = 1.0F;
        boolean keepExistingResidual = false;
        boolean keepIncomingResidual = false;
        double existingResidualGauge = 0.0D;
        double incomingResidualGauge = 0.0D;
        double incomingResidualDecay = incomingDecay;
        int reactionDurationTicks = 0;
        UUID existingSourceUuid = aura.getElementSourceUuid();

        switch (reaction) {
            case VAPORIZE -> {
                aura.clearElement();
                if (element == Elements.hydro()) {
                    consumedGauge = Math.min(existingGauge, 2.0D * incomingAmount);
                    amplifyingMultiplier = 2.0F;
                } else {
                    consumedGauge = Math.min(existingGauge, 0.5D * incomingAmount);
                    amplifyingMultiplier = 1.5F;
                }
                existingResidualGauge = existingGauge - consumedGauge;
                keepExistingResidual = existingResidualGauge > 1.0E-6D;
            }
            case MELT -> {
                aura.clearElement();
                if (element == Elements.pyro()) {
                    consumedGauge = Math.min(existingGauge, 2.0D * incomingAmount);
                    amplifyingMultiplier = 2.0F;
                } else {
                    consumedGauge = Math.min(existingGauge, 0.5D * incomingAmount);
                    amplifyingMultiplier = 1.5F;
                }
                existingResidualGauge = existingGauge - consumedGauge;
                keepExistingResidual = existingResidualGauge > 1.0E-6D;
            }
            case SWIRL, CRYSTALLIZE, LUNAR_CRYSTALLIZE, STELLAR_SWIRL -> {
                aura.clearElement();
                consumedGauge = Math.min(existingGauge, 0.5D * incomingAmount);
                existingResidualGauge = existingGauge - consumedGauge;
                keepExistingResidual = existingResidualGauge > 1.0E-6D;
            }
            case OVERLOADED, SUPERCONDUCT, STELLAR_CONDUCT -> {
                aura.clearElement();
                aura.clearState();
                consumedGauge = existingGauge;
            }
            case FROZEN -> {
                aura.clearElement();
                double consumed = Math.min(existingGauge, incomingGauge);
                consumedGauge = consumed;
                reactionDurationTicks = FrozenReaction.durationTicksFor(consumed);
                double existingLeft = existingGauge - consumed;
                double incomingLeft = incomingGauge - consumed;
                if (existingLeft > 1.0E-6D) {
                    existingResidualGauge = existingLeft;
                    keepExistingResidual = true;
                } else if (incomingLeft > 1.0E-6D) {
                    incomingResidualGauge = incomingLeft;
                    keepIncomingResidual = true;
                }
            }
            case BURNING -> {
                aura.clearElement();
                aura.clearState();
                double fuel = existing == Elements.dendro() ? existingGauge : incomingGauge;
                consumedGauge = existing == Elements.dendro() ? existingGauge : 0.0D;
                aura.startBurning(fuel, triggerDamage, triggerSource != null ? triggerSource.getUUID() : null);
            }
            case QUICKEN -> {
                aura.clearElement();
                aura.clearState();
                double a = Math.min(existingGauge, incomingGauge);
                consumedGauge = a;
                reactionDurationTicks = ElementAura.quickenDurationTicks(a);
                aura.startQuicken(a);
            }
            case BLOOM, LUNAR_BLOOM -> {
                aura.clearElement();
                if (existing == Elements.dendro()) {
                    consumedGauge = Math.min(existingGauge, 0.5D * incomingAmount);
                } else {
                    consumedGauge = Math.min(existingGauge, 2.0D * incomingAmount);
                }
                existingResidualGauge = existingGauge - consumedGauge;
                keepExistingResidual = existingResidualGauge > 1.0E-6D;
                aura.clearState();
            }
            case ELECTRO_CHARGED -> {
                aura.clearElement();
                aura.clearState();
                double hydroGauge;
                double electroGauge;
                if (existing == Elements.hydro()) {
                    hydroGauge = existingGauge;
                    electroGauge = incomingGauge;
                } else {
                    hydroGauge = incomingGauge;
                    electroGauge = existingGauge;
                }
                consumedGauge = existingGauge;
                aura.startElectroCharged(hydroGauge, electroGauge, triggerDamage, triggerSource != null ? triggerSource.getUUID() : null);
            }
            case LUNAR_CHARGED -> {
                aura.clearElement();
                aura.clearState();
                double hydroGauge;
                double electroGauge;
                UUID incomingSourceUuid = triggerSource != null ? triggerSource.getUUID() : null;
                UUID hydroSourceUuid;
                UUID electroSourceUuid;
                if (existing == Elements.hydro()) {
                    hydroGauge = existingGauge;
                    electroGauge = incomingGauge;
                    hydroSourceUuid = existingSourceUuid;
                    electroSourceUuid = incomingSourceUuid;
                } else {
                    hydroGauge = incomingGauge;
                    electroGauge = existingGauge;
                    hydroSourceUuid = incomingSourceUuid;
                    electroSourceUuid = existingSourceUuid;
                }
                consumedGauge = existingGauge;
                aura.startLunarCharged(hydroGauge, electroGauge, triggerDamage, hydroSourceUuid, electroSourceUuid);
            }
            default -> {
                aura.clearElement();
                aura.clearState();
                consumedGauge = existingGauge;
            }
        }

        if (keepExistingResidual) {
            aura.setElementResidual(existing, existingResidualGauge, existingDecay);
            aura.setElementSourceUuid(existingSourceUuid);
        } else if (keepIncomingResidual) {
            aura.setElementResidual(element, incomingResidualGauge, incomingResidualDecay);
        }

        entity.syncData(ModAttachments.ELEMENT_AURA);
        ElementDisplay.showReaction(entity, reaction);
        ReactionMechanics.trigger(new ReactionContext(entity, reaction, element, existing, attachment,
                existingGauge, existingDecay, consumedGauge, reactionDurationTicks, triggerDamage, triggerSource));
        return new ApplyResult(true, amplifyingMultiplier, reaction);
    }

    public static void clear(LivingEntity entity) {
        if (entity.level().isClientSide()) {
            return;
        }

        ElementAura aura = entity.getExistingDataOrNull(ModAttachments.ELEMENT_AURA);
        if (aura != null && (aura.isActive() || aura.hasState())) {
            aura.clear();
            entity.syncData(ModAttachments.ELEMENT_AURA);
        }
    }

    public static void tick(LivingEntity entity) {
        if (entity.level().isClientSide()) {
            return;
        }

        ElementAura aura = entity.getData(ModAttachments.ELEMENT_AURA);
        boolean burning = aura.getState() == ReactionState.BURNING;
        boolean environmental = false;
        if (!burning) {
            if (entity.isOnFire()) {
                applyInternal(entity, Elements.pyro(), ElementAttachment.WEAK, true, DEFAULT_APPLICATION_AMOUNT, null);
                environmental = true;
            } else if (entity.isInWaterOrRain()) {
                applyInternal(entity, Elements.hydro(), ElementAttachment.WEAK, true, DEFAULT_APPLICATION_AMOUNT, null);
                environmental = true;
            }
        }

        if (!environmental) {
            boolean wasBurning = aura.getState() == ReactionState.BURNING;
            Entity reactionSource = resolveReactionSource(entity, aura.getStateSourceUuid());
            boolean changed = aura.tick();

            if (aura.consumePendingBurningTick()) {
                float base = Math.max(0.05F, aura.getPendingBurningDamage());
                float damage = ReactionDamage.transformativeDamage(base, 0.25F, Elements.pyro(), entity, reactionSource);
                ElementalDamage.hurt(entity, Elements.pyro(), damage, reactionSource);
            }

            if (aura.consumePendingElectroChargedTick() && aura.getState() == ReactionState.ELECTRO_CHARGED) {
                double hydro = aura.getElectroChargedHydroGauge();
                double electro = aura.getElectroChargedElectroGauge();
                if (hydro < ELECTRO_CHARGED_DRAIN_PER_TICK - 1.0E-6D
                        || electro < ELECTRO_CHARGED_DRAIN_PER_TICK - 1.0E-6D) {
                    aura.clearState();
                    changed = true;
                } else {
                    float base = Math.max(0.05F, aura.getStateDamage());
                    aura.deductElectroCharged(ELECTRO_CHARGED_DRAIN_PER_TICK, ELECTRO_CHARGED_DRAIN_PER_TICK);
                    boolean depleted = aura.getElectroChargedHydroGauge() <= 1.0E-6D
                            || aura.getElectroChargedElectroGauge() <= 1.0E-6D;
                    float damage = ReactionDamage.transformativeDamage(base, 2.0F, Elements.electro(), entity, reactionSource);
                    ElementalDamage.hurt(entity, Elements.electro(), damage, reactionSource);
                    discharge(entity, reactionSource, base);
                    if (depleted) {
                        aura.clearState();
                        changed = true;
                    }
                }
            }

            boolean stillBurning = aura.getState() == ReactionState.BURNING;
            if (wasBurning && !stillBurning) {
                entity.clearFire();
            }
            if (stillBurning) {
                entity.setRemainingFireTicks(5);
            }
            if (changed) {
                entity.syncData(ModAttachments.ELEMENT_AURA);
            }
        }
    }

    private static void discharge(LivingEntity origin, @Nullable Entity source, float base) {
        if (!(origin.level() instanceof ServerLevel level)) return;
        DendroCoreExplosionEntity.flash(origin, ElementReaction.ELECTRO_CHARGED, ElementColors.ELECTRO);
        LivingEntity next = null;
        double nearest = 16.0;
        for (LivingEntity other : level.getEntitiesOfClass(LivingEntity.class, origin.getBoundingBox().inflate(4))) {
            if (other == origin || other == source || other.isSpectator() || !other.isAlive()
                    || (source != null && source.isAlliedTo(other))) continue;
            double d = origin.distanceToSqr(other);
            if (d < nearest && (hasElement(other, Elements.hydro()) || other.isInWaterOrRain())
                    && origin.hasLineOfSight(other)) {
                next = other;
                nearest = d;
            }
        }
        if (next == null) return;
        Vec3 start = origin.getBoundingBox().getCenter();
        Vec3 end = next.getBoundingBox().getCenter();
        for (int i = 1; i <= 10; i++) {
            Vec3 point = start.lerp(end, i / 10.0);
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, point.x, point.y + 0.09 * Math.sin(4 * i),
                    point.z, 1, 0.025, 0.025, 0.025, 0.005);
        }
        ElementalDamage.hurt(next, Elements.electro(),
                ReactionDamage.transformativeDamage(base, 2.0F, Elements.electro(), next, source), source);
    }

    @Nullable
    private static Entity resolveReactionSource(LivingEntity entity, @Nullable UUID sourceUuid) {
        if (sourceUuid == null || !(entity.level() instanceof ServerLevel serverLevel)) {
            return null;
        }
        Entity source = serverLevel.getEntity(sourceUuid);
        if (source == null) {
            source = serverLevel.getServer().getPlayerList().getPlayer(sourceUuid);
        }
        return source;
    }
}
