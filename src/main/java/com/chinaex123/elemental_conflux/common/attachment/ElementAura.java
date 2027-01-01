package com.chinaex123.elemental_conflux.common.attachment;

import com.chinaex123.elemental_conflux.api.ElementAttachment;
import com.chinaex123.elemental_conflux.client.element.Element;
import com.chinaex123.elemental_conflux.common.init.ElementRegistry;
import com.chinaex123.elemental_conflux.common.reaction.ReactionState;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.common.util.INBTSerializable;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public final class ElementAura implements INBTSerializable<CompoundTag> {
    private static final String TAG_ELEMENT = "element";
    private static final String TAG_ELEMENT_GAUGE = "element_gauge";
    private static final String TAG_ELEMENT_DECAY = "element_decay";
    private static final String TAG_STATE = "reaction_state";
    private static final String TAG_STATE_TICKS = "reaction_state_ticks";
    private static final String TAG_STATE_GAUGE = "reaction_state_gauge";
    private static final String TAG_STATE_SECOND_GAUGE = "reaction_state_second_gauge";
    private static final String TAG_STATE_DECAY = "reaction_state_decay";
    private static final String TAG_STATE_SECOND_DECAY = "reaction_state_second_decay";
    private static final String TAG_HYDRO_SOURCE = "reaction_hydro_source";
    private static final String TAG_ELECTRO_SOURCE = "reaction_electro_source";
    private static final String TAG_STATE_TIMER = "reaction_state_timer";
    private static final String TAG_STATE_DAMAGE = "reaction_state_damage";
    private static final String TAG_STATE_SOURCE = "reaction_state_source";
    private static final String TAG_STATE_SECONDARY_SOURCE = "reaction_state_secondary_source";
    private static final String TAG_ELEMENT_SOURCE = "element_source";

    /**
     * 燃烧每 0.25 秒（5 tick）结算一次
     */
    public static final int BURNING_TICK_INTERVAL = 5;
    /**
     * 燃烧每秒消耗 0.4U 草元素
     */
    public static final double BURNING_DRAIN_PER_SECOND = 0.4D;
    public static final double BURNING_DRAIN_PER_TICK = BURNING_DRAIN_PER_SECOND / 20.0D;
    /**
     * 感电每 1 秒（20 tick）结算一次
     */
    public static final int ELECTRO_CHARGED_TICK_INTERVAL = 20;
    /**
     * 结晶反应每目标 1 秒触发冷却
     */
    public static final int CRYSTALLIZE_COOLDOWN_TICKS = 20;

    @Nullable
    private Element element;
    private double elementGauge;
    private double elementDecayPerTick;

    @Nullable
    private ReactionState state;
    private int stateRemainingTicks;
    private double stateGauge;
    private double stateSecondGauge;
    private double stateDecayPerTick;
    private double stateSecondDecayPerTick;
    private float stateDamage;
    @Nullable
    private UUID stateSourceUuid;
    @Nullable
    private UUID stateSecondarySourceUuid;
    @Nullable
    private UUID elementSourceUuid;
    @Nullable
    private UUID hydroSourceUuid;
    @Nullable
    private UUID electroSourceUuid;
    private int stateTickTimer;
    private boolean pendingBurningTick;
    private boolean pendingElectroChargedTick;
    private float pendingBurningDamage;

    private long lastCrystallizeTime = Long.MIN_VALUE;

    private final Map<IcdKey, IcdState> icdStates = new HashMap<>();

    public ElementAura() {
    }

    public ElementAura(Element element, ElementAttachment attachment) {
        applyElement(element, attachment);
    }

    @Nullable
    public Element getElement() {
        return element;
    }

    public boolean isActive() {
        return element != null;
    }

    public double getElementGauge() {
        return element == null ? 0.0D : elementGauge;
    }

    public double getElementDecayPerSecond() {
        return element == null ? 0.0D : elementDecayPerTick * 20.0D;
    }

    public double getElementDecayPerTick() {
        return element == null ? 0.0D : elementDecayPerTick;
    }

    public int getRemainingTicks() {
        return element == null ? 0 : remainingTicks(elementGauge, elementDecayPerTick);
    }

    @Nullable
    public ReactionState getState() {
        return state;
    }

    public boolean hasState() {
        return state != null;
    }

    public double getStateGauge() {
        if (state == ReactionState.QUICKEN || state == ReactionState.BURNING
                || state == ReactionState.ELECTRO_CHARGED || state == ReactionState.LUNAR_CHARGED) {
            return stateGauge;
        }
        return 0.0D;
    }

    public double getElectroChargedHydroGauge() {
        return state == ReactionState.ELECTRO_CHARGED || state == ReactionState.LUNAR_CHARGED ? stateGauge : 0.0D;
    }

    public double getElectroChargedElectroGauge() {
        return state == ReactionState.ELECTRO_CHARGED || state == ReactionState.LUNAR_CHARGED ? stateSecondGauge : 0.0D;
    }

    public float getStateDamage() {
        return stateDamage;
    }

    @Nullable
    public UUID getStateSourceUuid() {
        return stateSourceUuid;
    }

    @Nullable
    public UUID getStateSecondarySourceUuid() {
        return stateSecondarySourceUuid;
    }

    @Nullable
    public UUID getElementSourceUuid() {
        return elementSourceUuid;
    }

    public void setElementSourceUuid(@Nullable UUID sourceUuid) {
        this.elementSourceUuid = sourceUuid;
    }

    public int getStateRemainingTicks() {
        return switch (state) {
            case null -> 0;
            case QUICKEN -> stateRemainingTicks;
            case BURNING -> remainingTicks(stateGauge, stateDecayPerTick);
            case ELECTRO_CHARGED, LUNAR_CHARGED -> {
                int interval = state == ReactionState.LUNAR_CHARGED ? 40 : ELECTRO_CHARGED_TICK_INTERVAL;
                double hydroTicks = stateGauge / (stateDecayPerTick + 0.4D / interval);
                double electroTicks = stateSecondGauge / (stateSecondDecayPerTick + 0.4D / interval);
                yield Math.max(1, (int) Math.ceil(Math.min(hydroTicks, electroTicks)));
            }
        };
    }

    public void applyElement(Element element, ElementAttachment attachment) {
        Objects.requireNonNull(element, "element");
        Objects.requireNonNull(attachment, "attachment");

        double initialGauge = attachment.getInitialGauge();
        double decayPerTick = attachment.getDecayPerTick();
        if (this.element == element) {
            this.elementGauge = Math.max(this.elementGauge, initialGauge);
            if (element == ElementRegistry.PYRO.get()) {
                this.elementDecayPerTick = decayPerTick;
            }
        } else {
            this.element = element;
            this.elementGauge = initialGauge;
            this.elementDecayPerTick = decayPerTick;
            this.elementSourceUuid = null;
        }
    }

    public void setElementResidual(Element element, double gauge, double decayPerTick) {
        if (gauge <= 0.0D) {
            clearElement();
            return;
        }
        this.element = element;
        this.elementGauge = gauge;
        this.elementDecayPerTick = Math.max(1.0E-6D, decayPerTick);
    }

    public static int quickenDurationTicks(double gauge) {
        return Math.max(1, (int) Math.round((5.0D * Math.max(0.0D, gauge) + 6.0D) * 20.0D));
    }

    public void startQuicken(double gauge) {
        clearState();
        this.state = ReactionState.QUICKEN;
        this.stateGauge = Math.max(0.0D, gauge);
        this.stateRemainingTicks = quickenDurationTicks(this.stateGauge);
    }

    public void startBurning(double fuelGauge, float triggerDamage) {
        startBurning(fuelGauge, triggerDamage, null);
    }

    public void startBurning(double fuelGauge, float triggerDamage, @Nullable UUID sourceUuid) {
        clearState();
        this.state = ReactionState.BURNING;
        this.stateGauge = Math.max(0.0D, fuelGauge);
        this.stateDecayPerTick = BURNING_DRAIN_PER_TICK;
        this.stateDamage = triggerDamage > 0.0F ? triggerDamage : 1.0F;
        this.stateSourceUuid = sourceUuid;
        this.stateTickTimer = BURNING_TICK_INTERVAL;
    }

    public void refreshBurning(Element element, ElementAttachment attachment, float triggerDamage,
            @Nullable UUID sourceUuid) {
        if (state != ReactionState.BURNING) return;
        if (element == ElementRegistry.DENDRO.get()) {
            stateGauge = Math.max(stateGauge, attachment.getInitialGauge());
        }
        stateDamage = triggerDamage > 0.0F ? triggerDamage : 1.0F;
        stateSourceUuid = sourceUuid;
    }

    public void startLunarCharged(double hydroGauge, double electroGauge, float triggerDamage,
                                  @Nullable UUID hydroSourceUuid, @Nullable UUID electroSourceUuid) {
        startLunarCharged(hydroGauge, electroGauge, ElementAttachment.WEAK.getDecayPerTick(),
                ElementAttachment.WEAK.getDecayPerTick(), triggerDamage, hydroSourceUuid, electroSourceUuid);
    }

    public void startLunarCharged(double hydroGauge, double electroGauge, double hydroDecay, double electroDecay,
            float triggerDamage, @Nullable UUID hydroSourceUuid, @Nullable UUID electroSourceUuid) {
        clearState();
        this.state = ReactionState.LUNAR_CHARGED;
        this.stateGauge = Math.max(0.0D, hydroGauge);
        this.stateSecondGauge = Math.max(0.0D, electroGauge);
        this.stateDamage = triggerDamage > 0.0F ? triggerDamage : 1.0F;
        this.stateSourceUuid = hydroSourceUuid;
        this.stateSecondarySourceUuid = electroSourceUuid;
        this.stateDecayPerTick = Math.max(0.0D, hydroDecay);
        this.stateSecondDecayPerTick = Math.max(0.0D, electroDecay);
        this.hydroSourceUuid = hydroSourceUuid;
        this.electroSourceUuid = electroSourceUuid;
    }

    public void startElectroCharged(double hydroGauge, double electroGauge, float triggerDamage) {
        startElectroCharged(hydroGauge, electroGauge, triggerDamage, null);
    }

    public void startElectroCharged(double hydroGauge, double electroGauge, float triggerDamage, @Nullable UUID sourceUuid) {
        startElectroCharged(hydroGauge, electroGauge, ElementAttachment.WEAK.getDecayPerTick(),
                ElementAttachment.WEAK.getDecayPerTick(), triggerDamage, sourceUuid, sourceUuid, sourceUuid);
    }

    public void startElectroCharged(double hydroGauge, double electroGauge, double hydroDecay, double electroDecay,
            float triggerDamage, @Nullable UUID sourceUuid, @Nullable UUID hydroSourceUuid,
            @Nullable UUID electroSourceUuid) {
        clearState();
        this.state = ReactionState.ELECTRO_CHARGED;
        this.stateGauge = Math.max(0.0D, hydroGauge);
        this.stateSecondGauge = Math.max(0.0D, electroGauge);
        this.stateDamage = triggerDamage > 0.0F ? triggerDamage : 1.0F;
        this.stateSourceUuid = sourceUuid;
        this.stateDecayPerTick = Math.max(0.0D, hydroDecay);
        this.stateSecondDecayPerTick = Math.max(0.0D, electroDecay);
        this.hydroSourceUuid = hydroSourceUuid;
        this.electroSourceUuid = electroSourceUuid;
        this.stateTickTimer = ELECTRO_CHARGED_TICK_INTERVAL;
    }

    public void refreshElectroChargedSide(Element element, ElementAttachment attachment) {
        refreshElectroChargedSide(element, attachment, null);
    }

    public void promoteToLunarCharged() {
        if (state != ReactionState.ELECTRO_CHARGED) return;
        state = ReactionState.LUNAR_CHARGED;
        stateSourceUuid = hydroSourceUuid;
        stateSecondarySourceUuid = electroSourceUuid;
        pendingElectroChargedTick = false;
    }

    public void refreshElectroChargedSide(Element element, ElementAttachment attachment, @Nullable UUID sourceUuid) {
        if (state != ReactionState.ELECTRO_CHARGED && state != ReactionState.LUNAR_CHARGED) {
            return;
        }
        double initial = attachment.getInitialGauge();
        if (element == ElementRegistry.HYDRO.get()) {
            stateGauge = Math.max(stateGauge, initial);
            if (sourceUuid != null) hydroSourceUuid = sourceUuid;
            if (sourceUuid != null && state == ReactionState.LUNAR_CHARGED) {
                stateSourceUuid = sourceUuid;
            }
        } else if (element == ElementRegistry.ELECTRO.get()) {
            stateSecondGauge = Math.max(stateSecondGauge, initial);
            if (sourceUuid != null) electroSourceUuid = sourceUuid;
            if (sourceUuid != null && state == ReactionState.LUNAR_CHARGED) {
                stateSecondarySourceUuid = sourceUuid;
            }
        }
        if (state == ReactionState.ELECTRO_CHARGED && sourceUuid != null) {
            stateSourceUuid = sourceUuid;
        }
    }

    public void finishElectroCharged() {
        if (state != ReactionState.ELECTRO_CHARGED && state != ReactionState.LUNAR_CHARGED) return;
        boolean keepHydro = stateGauge > stateSecondGauge;
        double residual = keepHydro ? stateGauge : stateSecondGauge;
        double decay = keepHydro ? stateDecayPerTick : stateSecondDecayPerTick;
        UUID source = keepHydro ? hydroSourceUuid : electroSourceUuid;
        clearState();
        if (residual > 1.0E-6D) {
            setElementResidual(keepHydro ? ElementRegistry.HYDRO.get() : ElementRegistry.ELECTRO.get(), residual, decay);
            elementSourceUuid = source;
        }
    }

    public void deductElectroCharged(double hydroDeduct, double electroDeduct) {
        if (state == ReactionState.ELECTRO_CHARGED || state == ReactionState.LUNAR_CHARGED) {
            stateGauge = Math.max(0.0D, stateGauge - hydroDeduct);
            stateSecondGauge = Math.max(0.0D, stateSecondGauge - electroDeduct);
        }
    }

    public boolean consumePendingBurningTick() {
        boolean pending = pendingBurningTick;
        pendingBurningTick = false;
        return pending;
    }

    public float getPendingBurningDamage() {
        return pendingBurningDamage;
    }

    public boolean consumePendingElectroChargedTick() {
        boolean pending = pendingElectroChargedTick;
        pendingElectroChargedTick = false;
        return pending;
    }

    public boolean tryPassCrystallize(long gameTime) {
        if (lastCrystallizeTime != Long.MIN_VALUE && gameTime - lastCrystallizeTime < CRYSTALLIZE_COOLDOWN_TICKS) {
            return false;
        }
        lastCrystallizeTime = gameTime;
        return true;
    }

    public void setState(ReactionState state, int durationTicks) {
        clearState();
        this.state = Objects.requireNonNull(state, "state");
        this.stateRemainingTicks = Math.max(1, durationTicks);
    }

    public void clearElement() {
        this.element = null;
        this.elementGauge = 0.0D;
        this.elementDecayPerTick = 0.0D;
        this.elementSourceUuid = null;
    }

    public void clearState() {
        this.state = null;
        this.stateRemainingTicks = 0;
        this.stateGauge = 0.0D;
        this.stateSecondGauge = 0.0D;
        this.stateDecayPerTick = 0.0D;
        this.stateSecondDecayPerTick = 0.0D;
        this.stateDamage = 0.0F;
        this.stateSourceUuid = null;
        this.stateSecondarySourceUuid = null;
        this.hydroSourceUuid = null;
        this.electroSourceUuid = null;
        this.stateTickTimer = 0;
        this.pendingBurningTick = false;
        this.pendingElectroChargedTick = false;
        this.pendingBurningDamage = 0.0F;
    }

    public void clear() {
        clearElement();
        clearState();
    }

    public boolean tick() {
        boolean changed = false;

        if (element != null) {
            elementGauge -= elementDecayPerTick;
            if (elementGauge <= elementDecayPerTick * 0.5D) {
                clearElement();
                changed = true;
            }
        }

        if (state == null) {
            return changed;
        }

        switch (state) {
            case QUICKEN -> {
                stateRemainingTicks--;
                if (stateRemainingTicks <= 0) {
                    clearState();
                    changed = true;
                }
            }
            case BURNING -> {
                stateTickTimer--;
                boolean timerFired = stateTickTimer <= 0;
                if (timerFired) {
                    stateTickTimer = BURNING_TICK_INTERVAL;
                }
                float damage = stateDamage;
                stateGauge -= stateDecayPerTick;
                boolean expired = stateGauge <= stateDecayPerTick * 0.5D;
                if (expired) {
                    clearState();
                    changed = true;
                }
                if (timerFired) {
                    pendingBurningTick = true;
                    pendingBurningDamage = damage;
                }
            }
            case ELECTRO_CHARGED -> {
                decayChargedGauges();
                if (stateGauge <= 1.0E-6D || stateSecondGauge <= 1.0E-6D) {
                    finishElectroCharged();
                    changed = true;
                    break;
                }
                stateTickTimer--;
                if (stateTickTimer <= 0) {
                    stateTickTimer = ELECTRO_CHARGED_TICK_INTERVAL;
                    pendingElectroChargedTick = true;
                }
            }
            case LUNAR_CHARGED -> {
                decayChargedGauges();
                if (stateGauge <= 1.0E-6D || stateSecondGauge <= 1.0E-6D) {
                    finishElectroCharged();
                    changed = true;
                }
            }
        }

        return changed;
    }

    public boolean tryPassIcd(Element element, long gameTime, int intervalTicks, int hitCount) {
        return tryPassIcd(element, null, "default", gameTime, intervalTicks, hitCount, true);
    }

    private void decayChargedGauges() {
        stateGauge = Math.max(0.0D, stateGauge - stateDecayPerTick);
        stateSecondGauge = Math.max(0.0D, stateSecondGauge - stateSecondDecayPerTick);
    }

    public boolean tryPassIcd(Element element, @Nullable UUID source, String group, long gameTime,
            int intervalTicks, int hitCount, boolean countHit) {
        if (icdStates.size() > 64) {
            icdStates.entrySet().removeIf(entry -> gameTime - entry.getValue().lastSeenTime > 1200L);
        }
        IcdState icd = icdStates.computeIfAbsent(new IcdKey(element, source, group), key -> new IcdState());
        icd.lastSeenTime = gameTime;
        if (!icd.used) {
            icd.used = true;
            icd.lastApplyTime = gameTime;
            icd.hitsSinceApply = 0;
            return true;
        }

        if (countHit) icd.hitsSinceApply++;
        if (gameTime - icd.lastApplyTime >= intervalTicks || (countHit && icd.hitsSinceApply >= hitCount)) {
            icd.lastApplyTime = gameTime;
            icd.hitsSinceApply = 0;
            return true;
        }
        return false;
    }

    private static int remainingTicks(double gauge, double decayPerTick) {
        if (gauge <= 0.0D || decayPerTick <= 0.0D) {
            return 0;
        }
        return Math.max(0, (int) Math.round(gauge / decayPerTick));
    }

    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider provider) {
        CompoundTag tag = new CompoundTag();

        if (element != null) {
            ResourceLocation key = ElementRegistry.REGISTRY.getKey(element);
            if (key != null) {
                tag.putString(TAG_ELEMENT, key.toString());
                tag.putDouble(TAG_ELEMENT_GAUGE, elementGauge);
                tag.putDouble(TAG_ELEMENT_DECAY, elementDecayPerTick);
                if (elementSourceUuid != null) {
                    tag.putUUID(TAG_ELEMENT_SOURCE, elementSourceUuid);
                }
            }
        }

        if (state != null) {
            tag.putString(TAG_STATE, state.getId());
            if (state == ReactionState.ELECTRO_CHARGED || state == ReactionState.LUNAR_CHARGED) {
                tag.putDouble(TAG_STATE_DECAY, stateDecayPerTick);
                tag.putDouble(TAG_STATE_SECOND_DECAY, stateSecondDecayPerTick);
                if (hydroSourceUuid != null) tag.putUUID(TAG_HYDRO_SOURCE, hydroSourceUuid);
                if (electroSourceUuid != null) tag.putUUID(TAG_ELECTRO_SOURCE, electroSourceUuid);
            }
            switch (state) {
                case QUICKEN -> {
                    tag.putInt(TAG_STATE_TICKS, stateRemainingTicks);
                    tag.putDouble(TAG_STATE_GAUGE, stateGauge);
                }
                case BURNING -> {
                    tag.putDouble(TAG_STATE_GAUGE, stateGauge);
                    tag.putDouble(TAG_STATE_DECAY, stateDecayPerTick);
                    tag.putInt(TAG_STATE_TIMER, stateTickTimer);
                    tag.putFloat(TAG_STATE_DAMAGE, stateDamage);
                    if (stateSourceUuid != null) {
                        tag.putUUID(TAG_STATE_SOURCE, stateSourceUuid);
                    }
                }
                case ELECTRO_CHARGED -> {
                    tag.putDouble(TAG_STATE_GAUGE, stateGauge);
                    tag.putDouble(TAG_STATE_SECOND_GAUGE, stateSecondGauge);
                    tag.putInt(TAG_STATE_TIMER, stateTickTimer);
                    tag.putFloat(TAG_STATE_DAMAGE, stateDamage);
                    if (stateSourceUuid != null) {
                        tag.putUUID(TAG_STATE_SOURCE, stateSourceUuid);
                    }
                }
                case LUNAR_CHARGED -> {
                    tag.putDouble(TAG_STATE_GAUGE, stateGauge);
                    tag.putDouble(TAG_STATE_SECOND_GAUGE, stateSecondGauge);
                    if (stateSourceUuid != null) {
                        tag.putUUID(TAG_STATE_SOURCE, stateSourceUuid);
                    }
                    if (stateSecondarySourceUuid != null) {
                        tag.putUUID(TAG_STATE_SECONDARY_SOURCE, stateSecondarySourceUuid);
                    }
                }
            }
        }

        return tag;
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag tag) {
        clear();

        if (tag.contains(TAG_ELEMENT, Tag.TAG_STRING) && tag.contains(TAG_ELEMENT_GAUGE)) {
            ResourceLocation key = ResourceLocation.tryParse(tag.getString(TAG_ELEMENT));
            Element loaded = key == null ? null : ElementRegistry.REGISTRY.get(key);
            double gauge = tag.getDouble(TAG_ELEMENT_GAUGE);
            double decay = tag.getDouble(TAG_ELEMENT_DECAY);
            if (loaded != null && gauge > 0.0D && decay > 0.0D) {
                element = loaded;
                elementGauge = gauge;
                elementDecayPerTick = decay;
                if (tag.hasUUID(TAG_ELEMENT_SOURCE)) {
                    elementSourceUuid = tag.getUUID(TAG_ELEMENT_SOURCE);
                }
            }
        }

        if (tag.contains(TAG_STATE, Tag.TAG_STRING)) {
            ReactionState loaded = ReactionState.byId(tag.getString(TAG_STATE));
            if (loaded == null) {
                return;
            }
            switch (loaded) {
                case QUICKEN -> {
                    double gauge = tag.getDouble(TAG_STATE_GAUGE);
                    int ticks = tag.getInt(TAG_STATE_TICKS);
                    if (gauge > 0.0D && ticks > 0) {
                        state = ReactionState.QUICKEN;
                        stateGauge = gauge;
                        stateRemainingTicks = ticks;
                    }
                }
                case BURNING -> {
                    double gauge = tag.getDouble(TAG_STATE_GAUGE);
                    if (gauge > 0.0D) {
                        state = ReactionState.BURNING;
                        stateGauge = gauge;
                        stateDecayPerTick = BURNING_DRAIN_PER_TICK;
                        stateTickTimer = tag.contains(TAG_STATE_TIMER) ? Math.max(1, tag.getInt(TAG_STATE_TIMER)) : BURNING_TICK_INTERVAL;
                        stateDamage = Math.max(0.1F, tag.getFloat(TAG_STATE_DAMAGE));
                        if (tag.hasUUID(TAG_STATE_SOURCE)) {
                            stateSourceUuid = tag.getUUID(TAG_STATE_SOURCE);
                        }
                    }
                }
                case ELECTRO_CHARGED -> {
                    double hydro = tag.getDouble(TAG_STATE_GAUGE);
                    double electro = tag.getDouble(TAG_STATE_SECOND_GAUGE);
                    if (hydro > 0.0D && electro > 0.0D) {
                        state = ReactionState.ELECTRO_CHARGED;
                        stateGauge = hydro;
                        stateSecondGauge = electro;
                        stateTickTimer = tag.contains(TAG_STATE_TIMER) ? Math.max(1, tag.getInt(TAG_STATE_TIMER)) : ELECTRO_CHARGED_TICK_INTERVAL;
                        stateDamage = Math.max(0.1F, tag.getFloat(TAG_STATE_DAMAGE));
                        if (tag.hasUUID(TAG_STATE_SOURCE)) {
                            stateSourceUuid = tag.getUUID(TAG_STATE_SOURCE);
                        }
                    }
                }
                case LUNAR_CHARGED -> {
                    double hydro = tag.getDouble(TAG_STATE_GAUGE);
                    double electro = tag.getDouble(TAG_STATE_SECOND_GAUGE);
                    if (hydro > 0.0D && electro > 0.0D) {
                        state = ReactionState.LUNAR_CHARGED;
                        stateGauge = hydro;
                        stateSecondGauge = electro;
                        stateDamage = Math.max(0.1F, tag.getFloat(TAG_STATE_DAMAGE));
                        if (tag.hasUUID(TAG_STATE_SOURCE)) {
                            stateSourceUuid = tag.getUUID(TAG_STATE_SOURCE);
                        }
                        if (tag.hasUUID(TAG_STATE_SECONDARY_SOURCE)) {
                            stateSecondarySourceUuid = tag.getUUID(TAG_STATE_SECONDARY_SOURCE);
                        }
                    }
                }
            }
            if (state == ReactionState.ELECTRO_CHARGED || state == ReactionState.LUNAR_CHARGED) {
                stateDecayPerTick = tag.contains(TAG_STATE_DECAY)
                        ? Math.max(0.0D, tag.getDouble(TAG_STATE_DECAY)) : ElementAttachment.WEAK.getDecayPerTick();
                stateSecondDecayPerTick = tag.contains(TAG_STATE_SECOND_DECAY)
                        ? Math.max(0.0D, tag.getDouble(TAG_STATE_SECOND_DECAY)) : ElementAttachment.WEAK.getDecayPerTick();
                hydroSourceUuid = tag.hasUUID(TAG_HYDRO_SOURCE) ? tag.getUUID(TAG_HYDRO_SOURCE) : stateSourceUuid;
                electroSourceUuid = tag.hasUUID(TAG_ELECTRO_SOURCE) ? tag.getUUID(TAG_ELECTRO_SOURCE)
                        : (state == ReactionState.LUNAR_CHARGED ? stateSecondarySourceUuid : stateSourceUuid);
            }
        }
    }

    private record IcdKey(Element element, @Nullable UUID source, String group) {
    }

    private static final class IcdState {
        private boolean used;
        private long lastApplyTime;
        private long lastSeenTime;
        private int hitsSinceApply;
    }
}
