package com.chinaex123.elemental_conflux.common.reaction;

import com.chinaex123.elemental_conflux.ElementalConflux;
import com.chinaex123.elemental_conflux.api.ElementalDamage;
import com.chinaex123.elemental_conflux.api.Elements;
import com.chinaex123.elemental_conflux.common.attachment.SuperconductDebuff;
import com.chinaex123.elemental_conflux.common.init.ModAttachments;
import com.chinaex123.elemental_conflux.common.init.ModAttributes;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

public final class SuperconductReaction {
    public static final double RADIUS = 2.5;
    public static final float DAMAGE_MULTIPLIER = 1.5F;
    public static final ResourceLocation PHYSICAL_RES_MODIFIER_ID = ElementalConflux.id("superconduct_physical_res");

    private SuperconductReaction() {
    }

    static void trigger(ReactionContext context) {
        LivingEntity target = context.target();
        if (!(target.level() instanceof ServerLevel level)) {
            return;
        }

        float base = context.triggerDamage() > 0.0F ? context.triggerDamage() : 1.0F;
        for (LivingEntity victim : level.getEntitiesOfClass(LivingEntity.class, target.getBoundingBox().inflate(RADIUS))) {
            if (!victim.isAlive() || victim.isSpectator() || victim.distanceToSqr(target) > RADIUS * RADIUS) continue;
            if (victim != target && context.source() != null
                    && (victim == context.source() || context.source().isAlliedTo(victim))) continue;
            float damage = ReactionDamage.transformativeDamage(base, DAMAGE_MULTIPLIER, Elements.cryo(), victim, context.source());
            ElementalDamage.hurt(victim, Elements.cryo(), damage, context.source());
            applyPhysicalResDebuff(victim);
        }

        level.sendParticles(ParticleTypes.SNOWFLAKE, target.getX(),
                target.getY() + target.getBbHeight() * 0.5D, target.getZ(), 16,
                target.getBbWidth() * 0.4D, target.getBbHeight() * 0.3D, target.getBbWidth() * 0.4D, 0.03D);
        level.playSound(null, target.getX(), target.getY(), target.getZ(),
                SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 0.6F, 1.6F);
    }

    public static void applyPhysicalResDebuff(LivingEntity target) {
        if (target.level().isClientSide()) {
            return;
        }
        SuperconductDebuff debuff = target.getData(ModAttachments.SUPERCONDUCT_DEBUFF);
        debuff.setRemainingTicks(SuperconductDebuff.DURATION_TICKS);

        AttributeInstance instance = target.getAttribute(ModAttributes.PHYSICAL_RES);
        if (instance != null) {
            instance.removeModifier(PHYSICAL_RES_MODIFIER_ID);
            instance.addTransientModifier(new AttributeModifier(PHYSICAL_RES_MODIFIER_ID,
                    SuperconductDebuff.PHYSICAL_RES_REDUCTION, AttributeModifier.Operation.ADD_VALUE));
        }
    }

    public static void tickDebuff(LivingEntity entity) {
        SuperconductDebuff debuff = entity.getExistingDataOrNull(ModAttachments.SUPERCONDUCT_DEBUFF);
        if (debuff == null || debuff.getRemainingTicks() <= 0) {
            return;
        }
        debuff.setRemainingTicks(debuff.getRemainingTicks() - 1);
        if (debuff.getRemainingTicks() <= 0) {
            AttributeInstance instance = entity.getAttribute(ModAttributes.PHYSICAL_RES);
            if (instance != null) {
                instance.removeModifier(PHYSICAL_RES_MODIFIER_ID);
            }
        }
    }
}
