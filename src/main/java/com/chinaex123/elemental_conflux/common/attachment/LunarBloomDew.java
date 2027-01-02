package com.chinaex123.elemental_conflux.common.attachment;

import com.chinaex123.elemental_conflux.api.ElementDisplay;
import com.chinaex123.elemental_conflux.common.init.ModAttachments;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.common.util.INBTSerializable;

public final class LunarBloomDew implements INBTSerializable<CompoundTag> {
    public static final int MAX_DEW = 3;
    public static final int WINDOW_TICKS = 50;

    private static final String TAG_DEW = "dew";
    private static final String TAG_ACTIVE = "active";
    private static final String TAG_REMAINING_TICKS = "remaining_ticks";
    private static final String TAG_GRANT_TIMER = "grant_timer";
    private static final String TAG_BLOOM_PREPARED = "bloom_prepared";

    private boolean active;
    private int remainingTicks;
    private int grantTimer;
    private int dew;
    private boolean bloomPrepared;
    private boolean dirty;

    public int getDew() {
        return dew;
    }

    public boolean isActive() {
        return active;
    }

    public int getRemainingTicks() {
        return remainingTicks;
    }

    public boolean isBloomPrepared() {
        return bloomPrepared;
    }

    public boolean prepareBloom() {
        if (bloomPrepared || !consumeDew(1)) {
            return false;
        }
        bloomPrepared = true;
        return true;
    }

    public boolean consumePreparedBloom() {
        if (!bloomPrepared) {
            return false;
        }
        bloomPrepared = false;
        dirty = true;
        return true;
    }

    public boolean consumeDew(int count) {
        if (count <= 0) {
            return true;
        }
        if (dew < count) {
            return false;
        }
        dew -= count;
        dirty = true;
        return true;
    }

    public void addDew(int count) {
        int updated = (int) Math.clamp((long) dew + count, 0L, MAX_DEW);
        if (updated != dew) {
            dew = updated;
            dirty = true;
        }
    }

    public static boolean consumeDew(LivingEntity entity, int count) {
        if (entity.level().isClientSide()) {
            return false;
        }
        if (count <= 0) {
            return true;
        }
        LunarBloomDew state = entity.getExistingDataOrNull(ModAttachments.LUNAR_BLOOM_DEW);
        if (state == null || !state.consumeDew(count)) {
            return false;
        }
        state.sync(entity);
        return true;
    }

    public static void addDew(LivingEntity entity, int count) {
        if (entity.level().isClientSide() || count == 0) {
            return;
        }
        LunarBloomDew state = entity.getData(ModAttachments.LUNAR_BLOOM_DEW);
        state.addDew(count);
        if (state.dirty) {
            state.sync(entity);
        }
    }

    public static boolean prepareBloom(LivingEntity entity) {
        if (entity.level().isClientSide()) {
            return false;
        }
        LunarBloomDew state = entity.getExistingDataOrNull(ModAttachments.LUNAR_BLOOM_DEW);
        if (state == null || !state.prepareBloom()) {
            return false;
        }
        state.sync(entity);
        return true;
    }

    public static boolean consumePreparedBloom(LivingEntity entity) {
        if (entity.level().isClientSide()) {
            return false;
        }
        LunarBloomDew state = entity.getExistingDataOrNull(ModAttachments.LUNAR_BLOOM_DEW);
        if (state == null || !state.consumePreparedBloom()) {
            return false;
        }
        state.sync(entity);
        return true;
    }

    public void applySync(int dew, int remainingTicks, boolean active) {
        applySync(dew, remainingTicks, active, false);
    }

    public void applySync(int dew, int remainingTicks, boolean active, boolean bloomPrepared) {
        this.dew = Math.clamp(dew, 0, MAX_DEW);
        this.remainingTicks = Math.max(0, remainingTicks);
        this.active = active;
        this.bloomPrepared = bloomPrepared;
        this.dirty = false;
    }

    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider provider) {
        CompoundTag tag = new CompoundTag();
        tag.putInt(TAG_DEW, dew);
        tag.putBoolean(TAG_ACTIVE, active);
        tag.putInt(TAG_REMAINING_TICKS, remainingTicks);
        tag.putInt(TAG_GRANT_TIMER, grantTimer);
        tag.putBoolean(TAG_BLOOM_PREPARED, bloomPrepared);
        return tag;
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag tag) {
        dew = Math.clamp(tag.getInt(TAG_DEW), 0, MAX_DEW);
        bloomPrepared = tag.getBoolean(TAG_BLOOM_PREPARED);
        remainingTicks = Math.clamp(tag.getInt(TAG_REMAINING_TICKS), 0, WINDOW_TICKS);
        active = tag.getBoolean(TAG_ACTIVE) && remainingTicks > 0;
        if (active) {
            int savedGrantTimer = tag.getInt(TAG_GRANT_TIMER);
            grantTimer = savedGrantTimer > 0 ? Math.min(savedGrantTimer, WINDOW_TICKS) : WINDOW_TICKS;
        } else {
            remainingTicks = 0;
            grantTimer = 0;
        }
        dirty = false;
    }

    public static void trigger(LivingEntity target) {
        if (target.level().isClientSide()) {
            return;
        }
        LunarBloomDew state = target.getData(ModAttachments.LUNAR_BLOOM_DEW);
        state.active = true;
        state.remainingTicks = WINDOW_TICKS;
        if (state.grantTimer <= 0) {
            state.grantTimer = WINDOW_TICKS;
        }
        state.sync(target);
        ElementDisplay.showDewStart(target);
    }

    public static void tick(LivingEntity entity) {
        if (entity.level().isClientSide()) {
            return;
        }
        LunarBloomDew state = entity.getExistingDataOrNull(ModAttachments.LUNAR_BLOOM_DEW);
        if (state == null) {
            return;
        }
        boolean wasActive = state.active;
        boolean gained = state.tick();
        if (gained) {
            ElementDisplay.showDewGain(entity);
        }
        if (state.dirty || gained || wasActive != state.active) {
            state.sync(entity);
        }
    }

    private void sync(LivingEntity entity) {
        entity.syncData(ModAttachments.LUNAR_BLOOM_DEW);
        dirty = false;
    }

    private boolean tick() {
        if (!active) {
            return false;
        }
        boolean gained = false;
        remainingTicks--;
        grantTimer--;
        if (grantTimer <= 0) {
            if (dew < MAX_DEW) {
                dew++;
                gained = true;
            }
            grantTimer = WINDOW_TICKS;
        }
        if (remainingTicks <= 0) {
            active = false;
            grantTimer = 0;
        }
        return gained;
    }
}
