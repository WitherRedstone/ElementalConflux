package com.chinaex123.elemental_conflux.common.event;

import com.chinaex123.elemental_conflux.ElementalConflux;
import com.chinaex123.elemental_conflux.api.ElementalDamage;
import com.chinaex123.elemental_conflux.api.Elements;
import com.chinaex123.elemental_conflux.common.entity.FrozenIceEntity;
import com.chinaex123.elemental_conflux.common.reaction.FrozenReaction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

@EventBusSubscriber(modid = ElementalConflux.MODID)
public final class ElementReactionEvents {

    @SubscribeEvent
    public static void onLivingDamagePost(LivingDamageEvent.Post event) {
        LivingEntity target = event.getEntity();
        if (!(target.level() instanceof ServerLevel level)) {
            return;
        }
        FrozenIceEntity ice = FrozenReaction.findIce(level, target);
        if (ice == null || ice.isFormingHit(event.getSource()) || event.getNewDamage() <= 0.0F) {
            return;
        }
        var element = ElementalDamage.getElement(event.getSource());
        if (ElementalDamage.isMeleeAttack(event.getSource()) || element == Elements.geo()) {
            ice.shatter();
            ElementalDamage.hurtShatter(target, event.getSource().getEntity());
        } else if (element == Elements.pyro()) {
            ice.shatter();
        }
    }
}
