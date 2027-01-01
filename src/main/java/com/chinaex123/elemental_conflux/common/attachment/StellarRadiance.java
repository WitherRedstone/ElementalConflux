package com.chinaex123.elemental_conflux.common.attachment;

import com.chinaex123.elemental_conflux.common.init.ModAttachments;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.common.util.INBTSerializable;

import javax.annotation.Nullable;
import java.util.LinkedHashSet;
import java.util.Set;

public final class StellarRadiance implements INBTSerializable<CompoundTag> {
    public static final int MODE_NONE = 0;
    public static final int MODE_SWIRL = 1;
    public static final int MODE_CONDUCT = 2;
    public static final int DURATION_TICKS = 160;

    private static final String TAG_MODE = "mode";
    private static final String TAG_REMAINING_TICKS = "remaining_ticks";

    private int mode = MODE_NONE;
    private int remainingTicks;
    private boolean dirty;

    public int getMode() {
        return mode;
    }

    public int getRemainingTicks() {
        return remainingTicks;
    }

    public boolean isActive() {
        return mode != MODE_NONE && remainingTicks > 0;
    }

    public boolean consume() {
        if (!isActive()) {
            return false;
        }
        mode = MODE_NONE;
        remainingTicks = 0;
        dirty = true;
        return true;
    }

    public static boolean consume(LivingEntity entity) {
        if (entity.level().isClientSide()) {
            return false;
        }
        StellarRadiance radiance = entity.getExistingDataOrNull(ModAttachments.STELLAR_RADIANCE);
        if (radiance == null || !radiance.consume()) {
            return false;
        }
        radiance.sync(entity);
        return true;
    }

    public void applySync(int mode, int remainingTicks) {
        this.remainingTicks = Math.max(0, remainingTicks);
        this.mode = this.remainingTicks > 0 ? mode : MODE_NONE;
        this.dirty = false;
    }

    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider provider) {
        CompoundTag tag = new CompoundTag();
        tag.putInt(TAG_MODE, mode);
        tag.putInt(TAG_REMAINING_TICKS, remainingTicks);
        return tag;
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag tag) {
        int savedMode = tag.getInt(TAG_MODE);
        int savedTicks = Math.clamp(tag.getInt(TAG_REMAINING_TICKS), 0, DURATION_TICKS);
        if ((savedMode == MODE_SWIRL || savedMode == MODE_CONDUCT) && savedTicks > 0) {
            applySync(savedMode, savedTicks);
        } else {
            applySync(MODE_NONE, 0);
        }
    }

    public static void grant(LivingEntity target, int mode) {
        if (target.level().isClientSide() || mode == MODE_NONE) {
            return;
        }
        StellarRadiance radiance = target.getData(ModAttachments.STELLAR_RADIANCE);
        radiance.mode = mode;
        radiance.remainingTicks = DURATION_TICKS;
        radiance.sync(target);
    }

    public static void grantToNearby(ServerLevel level, LivingEntity center, @Nullable Entity source, int mode) {
        Set<LivingEntity> recipients = new LinkedHashSet<>();
        if (source instanceof LivingEntity living) {
            recipients.add(living);
        }
        recipients.addAll(level.getEntitiesOfClass(Player.class, center.getBoundingBox().inflate(8.0D), Entity::isAlive));
        for (LivingEntity recipient : recipients) {
            grant(recipient, mode);
        }
    }

    public static void tick(LivingEntity entity) {
        if (entity.level().isClientSide()) {
            return;
        }
        StellarRadiance radiance = entity.getExistingDataOrNull(ModAttachments.STELLAR_RADIANCE);
        if (radiance == null) {
            return;
        }
        if (radiance.remainingTicks > 0) {
            radiance.remainingTicks--;
            if (radiance.remainingTicks == 0) {
                radiance.mode = MODE_NONE;
            }
            if (radiance.remainingTicks % 20 == 0) {
                radiance.dirty = true;
            }
        }
        if (radiance.dirty) {
            radiance.sync(entity);
        }
    }

    private void sync(LivingEntity entity) {
        entity.syncData(ModAttachments.STELLAR_RADIANCE);
        dirty = false;
    }
}
