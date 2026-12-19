package com.chinaex123.elemental_conflux.common.reaction;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;

final class BurningReaction {
    private BurningReaction() {
    }

    static void trigger(LivingEntity target) {
        target.setRemainingFireTicks(5);
        if (!(target.level() instanceof ServerLevel level)) {
            return;
        }

        double x = target.getX();
        double y = target.getY() + target.getBbHeight() * 0.5D;
        double z = target.getZ();
        level.sendParticles(ParticleTypes.FLAME, x, y, z, 24,
                target.getBbWidth() * 0.4D, target.getBbHeight() * 0.3D, target.getBbWidth() * 0.4D, 0.08D);
        level.sendParticles(ParticleTypes.LARGE_SMOKE, x, y + target.getBbHeight() * 0.2D, z, 6,
                target.getBbWidth() * 0.3D, target.getBbHeight() * 0.25D, target.getBbWidth() * 0.3D, 0.03D);
        level.playSound(null, x, y, z, SoundEvents.FIRE_AMBIENT, SoundSource.PLAYERS, 0.8F, 1.0F);
    }
}
