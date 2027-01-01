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
        return getElements(entity).contains(element);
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

    public static boolean apply(LivingEntity entity, Element element, ElementAttachment attachment, float triggerDamage,
            @Nullable Entity triggerSource, String icdGroup) {
        return applyInternal(entity, element, attachment, true, triggerDamage, triggerSource, icdGroup, true).applied();
    }

    public static boolean apply(LivingEntity entity, Element element, ReactionMode mode) {
        return apply(entity, element, ElementAttachment.WEAK, mode);
    }

    public static boolean apply(LivingEntity entity, Element element, ElementAttachment attachment, ReactionMode mode) {
        return apply(entity, element, attachment, DEFAULT_APPLICATION_AMOUNT, null, "default", mode);
    }

    public static boolean apply(LivingEntity entity, Element element, ElementAttachment attachment, float triggerDamage,
            @Nullable Entity triggerSource, ReactionMode mode) {
        return apply(entity, element, attachment, triggerDamage, triggerSource, "default", mode);
    }

    public static boolean apply(LivingEntity entity, Element element, ElementAttachment attachment, float triggerDamage,
            @Nullable Entity triggerSource, String icdGroup, ReactionMode mode) {
        return applyResult(entity, element, attachment, triggerDamage, triggerSource, icdGroup, mode).applied();
    }

    public static ApplyResult applyResult(LivingEntity entity, Element element, ElementAttachment attachment,
            float triggerDamage, @Nullable Entity source) {
        return applyResult(entity, element, attachment, triggerDamage, source, "default", ReactionMode.NORMAL);
    }

    public static ApplyResult applyResult(LivingEntity entity, Element element, ElementAttachment attachment,
            float triggerDamage, @Nullable Entity source, String icdGroup) {
        return applyResult(entity, element, attachment, triggerDamage, source, icdGroup, ReactionMode.NORMAL);
    }

    public static ApplyResult applyResult(LivingEntity entity, Element element, ElementAttachment attachment,
            float triggerDamage, @Nullable Entity source, ReactionMode mode) {
        return applyResult(entity, element, attachment, triggerDamage, source, "default", mode);
    }

    public static ApplyResult applyResult(LivingEntity entity, Element element, ElementAttachment attachment,
            float triggerDamage, @Nullable Entity source, String icdGroup, ReactionMode mode) {
        return applyInternal(entity, element, attachment, true, triggerDamage, source, icdGroup, true, mode);
    }

    public static boolean applyOverTime(LivingEntity entity, Element element, ElementAttachment attachment,
            @Nullable Entity source, String icdGroup) {
        return applyInternal(entity, element, attachment, true, DEFAULT_APPLICATION_AMOUNT,
                source, icdGroup, false).applied();
    }

    public static boolean applyOverTime(LivingEntity entity, Element element, ElementAttachment attachment,
            @Nullable Entity source, String icdGroup, ReactionMode mode) {
        return applyInternal(entity, element, attachment, true, DEFAULT_APPLICATION_AMOUNT,
                source, icdGroup, false, mode).applied();
    }

    public static boolean applyOverTime(LivingEntity entity, Element element, ElementAttachment attachment,
            @Nullable Entity source, ReactionMode mode) {
        return applyOverTime(entity, element, attachment, source, "default", mode);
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

    public static boolean applySilently(LivingEntity entity, Element element, ElementAttachment attachment, float triggerDamage,
            @Nullable Entity triggerSource, String icdGroup) {
        return applyInternal(entity, element, attachment, false, triggerDamage, triggerSource, icdGroup, true).applied();
    }

    public static boolean applySilently(LivingEntity entity, Element element, ElementAttachment attachment,
            ReactionMode mode) {
        return applySilently(entity, element, attachment, DEFAULT_APPLICATION_AMOUNT, null, "default", mode);
    }

    public static boolean applySilently(LivingEntity entity, Element element, ElementAttachment attachment,
            float triggerDamage, @Nullable Entity source, ReactionMode mode) {
        return applySilently(entity, element, attachment, triggerDamage, source, "default", mode);
    }

    public static boolean applySilently(LivingEntity entity, Element element, ElementAttachment attachment,
            float triggerDamage, @Nullable Entity source, String icdGroup, ReactionMode mode) {
        return applyInternal(entity, element, attachment, false, triggerDamage, source, icdGroup, true, mode).applied();
    }

    public static ApplyResult applySilentlyForDamage(LivingEntity entity, Element element, ElementAttachment attachment,
            float triggerDamage, @Nullable Entity triggerSource) {
        return applyInternal(entity, element, attachment, false, triggerDamage, triggerSource);
    }

    public static ApplyResult applySilentlyForDamage(LivingEntity entity, Element element, ElementAttachment attachment,
            float triggerDamage, @Nullable Entity triggerSource, String icdGroup) {
        return applyInternal(entity, element, attachment, false, triggerDamage, triggerSource, icdGroup, true);
    }

    public static ApplyResult applySilentlyForDamage(LivingEntity entity, Element element, ElementAttachment attachment,
            float triggerDamage, @Nullable Entity source, ReactionMode mode) {
        return applySilentlyForDamage(entity, element, attachment, triggerDamage, source, "default", mode);
    }

    public static ApplyResult applySilentlyForDamage(LivingEntity entity, Element element, ElementAttachment attachment,
            float triggerDamage, @Nullable Entity source, String icdGroup, ReactionMode mode) {
        return applyInternal(entity, element, attachment, false, triggerDamage, source, icdGroup, true, mode);
    }

    private static ApplyResult applyInternal(LivingEntity entity, Element element, ElementAttachment attachment,
            boolean showFloatingText, float triggerDamage, @Nullable Entity triggerSource) {
        return applyInternal(entity, element, attachment, showFloatingText, triggerDamage, triggerSource, "default", true);
    }

    private static ApplyResult applyInternal(LivingEntity entity, Element element, ElementAttachment attachment,
            boolean showFloatingText, float triggerDamage, @Nullable Entity triggerSource, String icdGroup,
            boolean countHit) {
        return applyInternal(entity, element, attachment, showFloatingText, triggerDamage, triggerSource,
                icdGroup, countHit, ReactionMode.NORMAL);
    }

    private static ApplyResult applyInternal(LivingEntity entity, Element element, ElementAttachment attachment,
            boolean showFloatingText, float triggerDamage, @Nullable Entity triggerSource, String icdGroup,
            boolean countHit, ReactionMode mode) {
        if (entity.level().isClientSide()) {
            return ApplyResult.FAILED;
        }

        Objects.requireNonNull(element, "element");
        Objects.requireNonNull(attachment, "attachment");
        Objects.requireNonNull(icdGroup, "icdGroup");
        Objects.requireNonNull(mode, "mode");

        ElementAura aura = entity.getData(ModAttachments.ELEMENT_AURA);
        long gameTime = entity.level().getGameTime();
        if (!aura.tryPassIcd(element, triggerSource != null ? triggerSource.getUUID() : null, icdGroup,
                gameTime, DEFAULT_ICD_INTERVAL_TICKS, DEFAULT_ICD_HIT_COUNT, countHit)) {
            return ApplyResult.FAILED;
        }

        boolean nonAttaching = ReactionResolver.isNonAttaching(element);

        if (aura.getState() == ReactionState.ELECTRO_CHARGED || aura.getState() == ReactionState.LUNAR_CHARGED) {
            boolean lunar = aura.getState() == ReactionState.LUNAR_CHARGED;
            if (element == Elements.hydro() || element == Elements.electro()) {
                aura.refreshElectroChargedSide(element, attachment,
                        triggerSource != null ? triggerSource.getUUID() : null);
                if (!lunar && mode == ReactionMode.LUNAR) {
                    aura.promoteToLunarCharged();
                    lunar = true;
                }
                entity.syncData(ModAttachments.ELEMENT_AURA);
                if (lunar) {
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
            if (element == Elements.pyro() || element == Elements.dendro()) {
                aura.refreshBurning(element, attachment, triggerDamage,
                        triggerSource != null ? triggerSource.getUUID() : null);
                entity.syncData(ModAttachments.ELEMENT_AURA);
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
            entity.syncData(ModAttachments.ELEMENT_AURA);
            return ApplyResult.NONE;
        }

        ElementReaction reaction = ReactionResolver.reactionBetween(existing, element);
        if (reaction == null) {
            if (nonAttaching) {
                return ApplyResult.NONE;
            }
            aura.applyElement(element, attachment);
            aura.setElementSourceUuid(triggerSource != null ? triggerSource.getUUID() : null);
            entity.syncData(ModAttachments.ELEMENT_AURA);
            if (showFloatingText) {
                ElementDisplay.showElement(entity, element);
            }
            return ApplyResult.NONE;
        }

        reaction = mode.resolve(reaction, existing, element);

        if (reaction == ElementReaction.CRYSTALLIZE && !aura.tryPassCrystallize(gameTime)) {
            return ApplyResult.NONE;
        }

        return executeReaction(entity, element, attachment, triggerDamage, triggerSource, reaction);
    }

    static ApplyResult executeReaction(LivingEntity entity, Element element, ElementAttachment attachment,
            float triggerDamage, @Nullable Entity triggerSource, ElementReaction reaction) {
        ElementAura aura = entity.getData(ModAttachments.ELEMENT_AURA);
        Element existing = aura.getElement();
        double incomingAmount = attachment.getAmountUnits();
        double incomingGauge = attachment.getInitialGauge();
        double incomingDecay = attachment.getDecayPerTick();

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
            case AGGRAVATE, SPREAD -> {
            }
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
                consumedGauge = Math.min(existingGauge, incomingAmount);
                existingResidualGauge = existingGauge - consumedGauge;
                keepExistingResidual = existingResidualGauge > 1.0E-6D;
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
                UUID incomingSource = triggerSource != null ? triggerSource.getUUID() : null;
                aura.startElectroCharged(hydroGauge, electroGauge,
                        existing == Elements.hydro() ? existingDecay : incomingDecay,
                        existing == Elements.electro() ? existingDecay : incomingDecay,
                        triggerDamage, incomingSource != null ? incomingSource : existingSourceUuid,
                        existing == Elements.hydro() ? existingSourceUuid : incomingSource,
                        existing == Elements.electro() ? existingSourceUuid : incomingSource);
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
                aura.startLunarCharged(hydroGauge, electroGauge,
                        existing == Elements.hydro() ? existingDecay : incomingDecay,
                        existing == Elements.electro() ? existingDecay : incomingDecay,
                        triggerDamage, hydroSourceUuid, electroSourceUuid);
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
            aura.setElementSourceUuid(triggerSource != null ? triggerSource.getUUID() : null);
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
        if (entity.isInWaterOrRain()) {
            applyInternal(entity, Elements.hydro(), ElementAttachment.WEAK, true, DEFAULT_APPLICATION_AMOUNT, null,
                    "environment", false);
        } else if (!burning && entity.isOnFire()) {
            applyInternal(entity, Elements.pyro(), ElementAttachment.WEAK, true, DEFAULT_APPLICATION_AMOUNT, null,
                    "environment", false);
        }

        boolean wasBurning = aura.getState() == ReactionState.BURNING;
        Entity reactionSource = resolveReactionSource(entity, aura.getStateSourceUuid());
        boolean changed = aura.tick();

        if (aura.consumePendingBurningTick()) {
            float damage = ReactionDamage.transformativeDamage(0.25F, Elements.pyro(), entity, reactionSource);
            ElementalDamage.hurt(entity, Elements.pyro(), damage, reactionSource);
        }

        if (aura.consumePendingElectroChargedTick() && aura.getState() == ReactionState.ELECTRO_CHARGED) {
            float damage = ReactionDamage.transformativeDamage(2.0F, Elements.electro(), entity, reactionSource);
            aura.deductElectroCharged(ELECTRO_CHARGED_DRAIN_PER_TICK, ELECTRO_CHARGED_DRAIN_PER_TICK);
            ElementalDamage.hurt(entity, Elements.electro(), damage, reactionSource);
            discharge(entity, reactionSource);
            if (aura.getElectroChargedHydroGauge() <= 1.0E-6D
                    || aura.getElectroChargedElectroGauge() <= 1.0E-6D) {
                aura.finishElectroCharged();
            }
            changed = true;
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

    private static void discharge(LivingEntity origin, @Nullable Entity source) {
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
                ReactionDamage.transformativeDamage(2.0F, Elements.electro(), next, source), source);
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
