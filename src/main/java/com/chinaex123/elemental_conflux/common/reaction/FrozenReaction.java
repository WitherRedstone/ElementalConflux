package com.chinaex123.elemental_conflux.common.reaction;

import com.chinaex123.elemental_conflux.common.entity.FrozenIceEntity;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;

import javax.annotation.Nullable;

public final class FrozenReaction {

    public static int durationTicksFor(double consumedGauge) {
        if (consumedGauge <= 0.0D) {
            return 70;
        }
        int ticks;
        if (consumedGauge <= 0.8D) {
            ticks = 70;
        } else if (consumedGauge <= 1.6D) {
            double ratio = (consumedGauge - 0.8D) / 0.8D;
            ticks = (int) Math.round(70.0D + ratio * (116.0D - 70.0D));
        } else if (consumedGauge <= 3.2D) {
            double ratio = (consumedGauge - 1.6D) / 1.6D;
            ticks = (int) Math.round(116.0D + ratio * (186.0D - 116.0D));
        } else {
            ticks = 186;
        }
        return Math.max(1, ticks);
    }

    public static void trigger(LivingEntity target, int durationTicks) {
        if (!(target.level() instanceof ServerLevel level)) {
            return;
        }
        if (findIce(level, target) != null) {
            return;
        }

        level.addFreshEntity(new FrozenIceEntity(level, target, durationTicks));
        level.sendParticles(ParticleTypes.SNOWFLAKE, target.getX(),
                target.getY() + target.getBbHeight() * 0.5D, target.getZ(), 20,
                target.getBbWidth() * 0.5D, target.getBbHeight() * 0.4D, target.getBbWidth() * 0.5D, 0.04D);
        level.playSound(null, target.getX(), target.getY(), target.getZ(),
                SoundEvents.GLASS_PLACE, SoundSource.PLAYERS, 0.9F, 1.4F);
    }

    @Nullable
    public static FrozenIceEntity findIce(ServerLevel level, LivingEntity target) {
        for (FrozenIceEntity ice : level.getEntitiesOfClass(FrozenIceEntity.class, target.getBoundingBox().inflate(1.0D))) {
            if (!ice.isRemoved() && ice.getTarget() == target) {
                return ice;
            }
        }
        return null;
    }
}
