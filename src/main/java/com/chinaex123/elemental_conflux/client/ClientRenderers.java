package com.chinaex123.elemental_conflux.client;

import com.chinaex123.elemental_conflux.ElementalConflux;
import com.chinaex123.elemental_conflux.common.init.ECEntities;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

import java.util.Collections;

@EventBusSubscriber(modid = ElementalConflux.MODID, value = Dist.CLIENT)
public final class ClientRenderers {

    @SubscribeEvent
    public static void addFrozenLayers(EntityRenderersEvent.AddLayers event) {
        var seen = Collections.newSetFromMap(new java.util.IdentityHashMap<Object, Boolean>());
        for (var type : event.getEntityTypes()) {
            var renderer = event.getRenderer(type);
            if (seen.add(renderer)) FrozenModelLayer.install(renderer);
        }
        for (var skin : event.getSkins()) {
            var renderer = event.getSkin(skin);
            if (seen.add(renderer)) FrozenModelLayer.install(renderer);
        }
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ECEntities.FROZEN_ICE.get(), FrozenIceRenderer::new);
        event.registerEntityRenderer(ECEntities.CRYSTALLIZE_CRYSTAL.get(), CrystallizeCrystalRenderer::new);
        event.registerEntityRenderer(ECEntities.DENDRO_CORE.get(), DendroCoreRenderer::new);
        event.registerEntityRenderer(ECEntities.SWIRL_EFFECT.get(), SwirlEffectRenderer::new);
        event.registerEntityRenderer(ECEntities.DENDRO_CORE_EXPLOSION.get(), DendroCoreExplosionRenderer::new);
        event.registerEntityRenderer(ECEntities.QUICKEN_EFFECT.get(), QuickenEffectRenderer::new);
        event.registerEntityRenderer(ECEntities.LUNAR_STORM_CLOUD.get(), LunarStormCloudRenderer::new);
        event.registerEntityRenderer(ECEntities.LUNAR_LIGHTNING.get(), LunarLightningRenderer::new);
        event.registerEntityRenderer(ECEntities.LUNAR_CAGE.get(), LunarCageRenderer::new);
        event.registerEntityRenderer(ECEntities.STELLAR_VORTEX.get(), StellarVortexRenderer::new);
        event.registerEntityRenderer(ECEntities.STELLAR_PRISM.get(), StellarPrismRenderer::new);
    }
}
