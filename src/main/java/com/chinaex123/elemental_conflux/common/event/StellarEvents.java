package com.chinaex123.elemental_conflux.common.event;

import com.chinaex123.elemental_conflux.ElementalConflux;
import com.chinaex123.elemental_conflux.api.ElementalDamage;
import com.chinaex123.elemental_conflux.api.Elements;
import com.chinaex123.elemental_conflux.client.element.Element;
import com.chinaex123.elemental_conflux.common.attachment.StellarRadiance;
import com.chinaex123.elemental_conflux.common.entity.StellarPrismEntity;

import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

@EventBusSubscriber(modid = ElementalConflux.MODID)
public final class StellarEvents {

    @SubscribeEvent
    public static void onEntityTick(EntityTickEvent.Post event) {
        if (event.getEntity().level().isClientSide()) {
            return;
        }
        if (event.getEntity() instanceof LivingEntity living) {
            StellarRadiance.tick(living);
        }
    }

    @SubscribeEvent
    public static void onLivingDamagePost(LivingDamageEvent.Post event) {
        LivingEntity target = event.getEntity();
        if (target.level().isClientSide()) {
            return;
        }
        Element element = ElementalDamage.getElement(event.getSource());
        if (element != Elements.cryo() && element != Elements.electro()) {
            return;
        }
        for (StellarPrismEntity prism : target.level().getEntitiesOfClass(StellarPrismEntity.class,
                target.getBoundingBox().inflate(StellarPrismEntity.FIELD_RADIUS + 1.0D),
                prism -> !prism.isRemoved() && prism.contains(target))) {
            prism.storeElement(element);
        }
    }
}
