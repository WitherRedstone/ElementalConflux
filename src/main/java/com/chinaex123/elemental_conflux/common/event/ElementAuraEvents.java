package com.chinaex123.elemental_conflux.common.event;

import com.chinaex123.elemental_conflux.ElementalConflux;
import com.chinaex123.elemental_conflux.api.ElementAttachment;
import com.chinaex123.elemental_conflux.api.ElementAuras;
import com.chinaex123.elemental_conflux.api.Elements;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

@EventBusSubscriber(modid = ElementalConflux.MODID)
public final class ElementAuraEvents {
    private static final double SPLASH_RADIUS = 4.0;
    private static final double SPLASH_RADIUS_SQ = SPLASH_RADIUS * SPLASH_RADIUS;

    @SubscribeEvent
    public static void onEntityTick(EntityTickEvent.Post event) {
        if (event.getEntity().level().isClientSide()) {
            return;
        }

        if (event.getEntity() instanceof LivingEntity living) {
            ElementAuras.tick(living);
            com.chinaex123.elemental_conflux.common.reaction.SuperconductReaction.tickDebuff(living);
            com.chinaex123.elemental_conflux.common.attachment.LunarBloomDew.tick(living);
        } else if (event.getEntity() instanceof ThrownPotion potion) {
            applyHydroFromThrownPotion(potion);
        } else if (event.getEntity() instanceof AreaEffectCloud cloud) {
            applyHydroFromLingeringCloud(cloud);
        }
    }

    private static void applyHydroFromThrownPotion(ThrownPotion potion) {
        if (!potion.isRemoved()) {
            return;
        }

        AABB splashArea = potion.getBoundingBox().inflate(SPLASH_RADIUS, 2.0, SPLASH_RADIUS);
        for (LivingEntity target : potion.level().getEntitiesOfClass(LivingEntity.class, splashArea)) {
            if (target.isAffectedByPotions() && potion.distanceToSqr(target) < SPLASH_RADIUS_SQ) {
                ElementAuras.apply(target, Elements.hydro(), ElementAttachment.WEAK,
                        ElementAuras.DEFAULT_APPLICATION_AMOUNT, potion.getOwner(), "splash_potion");
            }
        }
    }

    private static void applyHydroFromLingeringCloud(AreaEffectCloud cloud) {
        if (cloud.isRemoved() || cloud.isWaiting() || cloud.getParticle().getType() != ParticleTypes.ENTITY_EFFECT) {
            return;
        }

        double radiusSq = (double) cloud.getRadius() * cloud.getRadius();
        for (LivingEntity target : cloud.level().getEntitiesOfClass(LivingEntity.class, cloud.getBoundingBox())) {
            if (!target.isAffectedByPotions()) {
                continue;
            }

            double dx = target.getX() - cloud.getX();
            double dz = target.getZ() - cloud.getZ();
            if (dx * dx + dz * dz <= radiusSq) {
                ElementAuras.applyOverTime(target, Elements.hydro(), ElementAttachment.WEAK,
                        cloud.getOwner(), "lingering_potion");
            }
        }
    }
}
