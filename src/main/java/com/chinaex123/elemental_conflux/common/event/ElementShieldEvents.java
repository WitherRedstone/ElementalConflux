package com.chinaex123.elemental_conflux.common.event;

import com.chinaex123.elemental_conflux.ElementalConflux;
import com.chinaex123.elemental_conflux.api.ElementColors;
import com.chinaex123.elemental_conflux.api.ElementalDamage;
import com.chinaex123.elemental_conflux.client.element.Element;
import com.chinaex123.elemental_conflux.common.attachment.ElementShield;
import com.chinaex123.elemental_conflux.common.init.ModAttachments;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

@EventBusSubscriber(modid = ElementalConflux.MODID)
public final class ElementShieldEvents {

    @SubscribeEvent
    public static void onLivingDamagePre(LivingDamageEvent.Pre event) {
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide()) {
            return;
        }

        ElementShield shield = entity.getExistingDataOrNull(ModAttachments.ELEMENT_SHIELD);
        if (shield == null || !shield.isActive()) {
            return;
        }

        float damage = event.getNewDamage();
        if (damage <= 0.0F) {
            return;
        }

        Element shieldElement = shield.getElement();
        Element damageElement = ElementalDamage.getElement(event.getSource());
        float remaining = shield.absorb(damage, damageElement);
        event.setNewDamage(remaining);
        entity.syncData(ModAttachments.ELEMENT_SHIELD);

        if (remaining < damage && shieldElement != null && entity.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(
                    ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT,
                            ElementColors.withAlpha(ElementColors.get(shieldElement), 1.0F)),
                    entity.getX(), entity.getY() + entity.getBbHeight() * 0.55D, entity.getZ(),
                    10, entity.getBbWidth() * 0.4D, entity.getBbHeight() * 0.3D, entity.getBbWidth() * 0.4D, 0.03D);
        }
    }

    @SubscribeEvent
    public static void onEntityTick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof LivingEntity living) || living.level().isClientSide()) {
            return;
        }

        ElementShield shield = living.getExistingDataOrNull(ModAttachments.ELEMENT_SHIELD);
        if (shield == null || !shield.isActive()) {
            return;
        }

        if (!shield.tick()) {
            living.syncData(ModAttachments.ELEMENT_SHIELD);
            return;
        }
        if (shield.getRemainingTicks() % 20 == 0) {
            living.syncData(ModAttachments.ELEMENT_SHIELD);
        }

        if (living.tickCount % 10 == 0 && living.level() instanceof ServerLevel serverLevel) {
            Element element = shield.getElement();
            if (element != null) {
                serverLevel.sendParticles(
                        ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT,
                                ElementColors.withAlpha(ElementColors.get(element), 1.0F)),
                        living.getX(), living.getY() + living.getBbHeight() * 0.55D, living.getZ(),
                        3, living.getBbWidth() * 0.45D, living.getBbHeight() * 0.3D, living.getBbWidth() * 0.45D, 0.0D);
            }
        }
    }
}
