package com.chinaex123.elemental_conflux.common.reaction;

import com.chinaex123.elemental_conflux.api.ElementAuras;
import com.chinaex123.elemental_conflux.api.ElementalDamage;
import com.chinaex123.elemental_conflux.api.Elements;
import com.chinaex123.elemental_conflux.common.attachment.DendroDamageTracker;
import com.chinaex123.elemental_conflux.common.init.ModAttachments;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;

public final class OverloadedReaction {
    /** 反应倍率 ×2.75 */
    public static final float DAMAGE_MULTIPLIER = 2.75F;
    /** 同一目标 0.5 秒内最多承受的超载伤害次数 */
    public static final int DAMAGE_WINDOW_TICKS = 10;
    /** 爆炸影响半径（格） */
    public static final double RADIUS = 2.5;
    /** 爆炸击退强度 */
    public static final double KNOCKBACK_STRENGTH = 0.7;
    /** 击退附带的向上速度 */
    public static final double KNOCKBACK_LIFT = 0.35;

    public static void trigger(LivingEntity centerEntity, float triggerDamage, @Nullable Entity source) {
        if (!(centerEntity.level() instanceof ServerLevel level)) {
            return;
        }

        Vec3 center = centerEntity.position().add(0.0, centerEntity.getBbHeight() * 0.5, 0.0);
        float baseDamage = triggerDamage > 0.0F ? triggerDamage : ElementAuras.DEFAULT_APPLICATION_AMOUNT;

        playExplosionEffects(level, center);

        AABB area = new AABB(center, center).inflate(RADIUS);
        double radiusSq = RADIUS * RADIUS;
        long gameTime = level.getGameTime();
        for (LivingEntity victim : level.getEntitiesOfClass(LivingEntity.class, area)) {
            if (!victim.isAlive() || victim.isSpectator()) {
                continue;
            }
            if (victim == source && victim != centerEntity) {
                continue;
            }

            Vec3 victimCenter = victim.position().add(0.0, victim.getBbHeight() * 0.5, 0.0);
            if (victimCenter.distanceToSqr(center) > radiusSq) {
                continue;
            }

            DendroDamageTracker tracker = victim.getData(ModAttachments.OVERLOADED_DAMAGE_TRACKER);
            if (tracker.tryAccept(gameTime, DAMAGE_WINDOW_TICKS)) {
                float explosionDamage = ReactionDamage.transformativeDamage(baseDamage, DAMAGE_MULTIPLIER, Elements.pyro(), victim, source);
                ElementalDamage.hurt(victim, Elements.pyro(), explosionDamage, source);
            }
            if (victim.isAlive()) {
                applyKnockback(victim, center);
            }
        }
    }

    private static void playExplosionEffects(ServerLevel level, Vec3 center) {
        double x = center.x;
        double y = center.y;
        double z = center.z;

        level.sendParticles(ParticleTypes.EXPLOSION, x, y, z, 1, 0.0, 0.0, 0.0, 0.0);
        level.sendParticles(ParticleTypes.FLAME, x, y, z, 32, 0.35, 0.35, 0.35, 0.16);
        level.sendParticles(ParticleTypes.LAVA, x, y, z, 12, 0.30, 0.30, 0.30, 0.35);
        level.sendParticles(ParticleTypes.CRIT, x, y, z, 18, 0.40, 0.40, 0.40, 0.25);
        level.sendParticles(ParticleTypes.LARGE_SMOKE, x, y + 0.1, z, 10, 0.35, 0.25, 0.35, 0.04);
        level.playSound(null, x, y, z, SoundEvents.GENERIC_EXPLODE, SoundSource.BLOCKS, 0.9F, 1.25F);
    }

    private static void applyKnockback(LivingEntity victim, Vec3 center) {
        double dx = victim.getX() - center.x;
        double dz = victim.getZ() - center.z;
        double length = Math.sqrt(dx * dx + dz * dz);
        if (length < 1.0E-4) {
            double angle = victim.getRandom().nextDouble() * Math.PI * 2.0;
            dx = Math.cos(angle);
            dz = Math.sin(angle);
        } else {
            dx /= length;
            dz /= length;
        }

        victim.push(dx * KNOCKBACK_STRENGTH, KNOCKBACK_LIFT, dz * KNOCKBACK_STRENGTH);
    }
}
