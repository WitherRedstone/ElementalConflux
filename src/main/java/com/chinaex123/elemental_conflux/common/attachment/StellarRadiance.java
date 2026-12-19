package com.chinaex123.elemental_conflux.common.attachment;

import com.chinaex123.elemental_conflux.common.init.ModAttachments;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

import javax.annotation.Nullable;
import java.util.LinkedHashSet;
import java.util.Set;

public final class StellarRadiance {
    public static final int MODE_NONE = 0;
    public static final int MODE_SWIRL = 1;
    public static final int MODE_CONDUCT = 2;
    public static final int DURATION_TICKS = 160;

    private int mode = MODE_NONE;
    private int remainingTicks;

    public int getMode() {
        return mode;
    }

    public int getRemainingTicks() {
        return remainingTicks;
    }

    public boolean isActive() {
        return mode != MODE_NONE && remainingTicks > 0;
    }

    public static void grant(LivingEntity target, int mode) {
        if (target.level().isClientSide() || mode == MODE_NONE) {
            return;
        }
        StellarRadiance radiance = target.getData(ModAttachments.STELLAR_RADIANCE);
        radiance.mode = mode;
        radiance.remainingTicks = DURATION_TICKS;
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
        StellarRadiance radiance = entity.getExistingDataOrNull(ModAttachments.STELLAR_RADIANCE);
        if (radiance == null || radiance.remainingTicks <= 0) {
            return;
        }
        radiance.remainingTicks--;
        if (radiance.remainingTicks <= 0) {
            radiance.mode = MODE_NONE;
        }
    }
}
