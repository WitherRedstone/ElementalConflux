package com.chinaex123.elemental_conflux.common.attachment;

import com.chinaex123.elemental_conflux.api.ElementDisplay;
import com.chinaex123.elemental_conflux.common.init.ModAttachments;

import net.minecraft.world.entity.LivingEntity;

public final class LunarBloomDew {
    public static final int MAX_DEW = 3;
    public static final int WINDOW_TICKS = 50;

    private boolean active;
    private int remainingTicks;
    private int grantTimer;
    private int dew;

    public int getDew() {
        return dew;
    }

    public boolean isActive() {
        return active;
    }

    public int getRemainingTicks() {
        return remainingTicks;
    }

    public boolean consumeDew(int count) {
        if (count <= 0) {
            return true;
        }
        if (dew < count) {
            return false;
        }
        dew -= count;
        return true;
    }

    public void addDew(int count) {
        dew = Math.clamp(dew + count, 0, MAX_DEW);
    }

    /** 客户端同步用 */
    public void applySync(int dew, int remainingTicks, boolean active) {
        this.dew = Math.clamp(dew, 0, MAX_DEW);
        this.remainingTicks = Math.max(0, remainingTicks);
        this.active = active;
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
        target.syncData(ModAttachments.LUNAR_BLOOM_DEW);
        ElementDisplay.showDewStart(target);
    }

    public static void tick(LivingEntity entity) {
        LunarBloomDew state = entity.getExistingDataOrNull(ModAttachments.LUNAR_BLOOM_DEW);
        if (state == null) {
            return;
        }
        boolean gained = state.tick();
        if (gained) {
            ElementDisplay.showDewGain(entity);
        }
        if (gained || !state.active) {
            entity.syncData(ModAttachments.LUNAR_BLOOM_DEW);
        }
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
