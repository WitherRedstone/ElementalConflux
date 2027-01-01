package com.chinaex123.elemental_conflux.common.event;

import com.chinaex123.elemental_conflux.ElementalConflux;
import com.chinaex123.elemental_conflux.api.ElementDisplay;
import com.chinaex123.elemental_conflux.api.ElementalDamage;
import com.chinaex123.elemental_conflux.client.element.Element;
import com.chinaex123.elemental_conflux.common.reaction.ReactionDamage;

import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

@EventBusSubscriber(modid = ElementalConflux.MODID)
public final class ElementDamageEvents {

    @SubscribeEvent
    public static void onPhysicalAttack(LivingIncomingDamageEvent event) {
        LivingEntity target = event.getEntity();
        if (!target.level().isClientSide() && event.getAmount() > 0.0F
                && ElementalDamage.isPhysicalAttack(event.getSource())) {
            event.setAmount(ReactionDamage.directHitDamage(event.getAmount(), 0.0D, 1.0D,
                    null, target, event.getSource().getEntity()));
        }
    }

    @SubscribeEvent
    public static void onLivingDamagePost(LivingDamageEvent.Post event) {
        LivingEntity target = event.getEntity();
        if (target.level().isClientSide()) {
            return;
        }

        Element element = ElementalDamage.getElement(event.getSource());
        if (element == null) {
            return;
        }

        float damage = event.getNewDamage();
        if (damage <= 0.0F) {
            return;
        }

        ElementDisplay.showDamage(target, element, damage);
    }
}
