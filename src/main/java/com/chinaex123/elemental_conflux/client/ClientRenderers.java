package com.chinaex123.elemental_conflux.client;

import com.chinaex123.elemental_conflux.ElementalConflux;
import com.chinaex123.elemental_conflux.common.init.ModEntities;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = ElementalConflux.MODID, value = Dist.CLIENT)
public final class ClientRenderers {

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.FROZEN_ICE.get(), FrozenIceRenderer::new);
        event.registerEntityRenderer(ModEntities.CRYSTALLIZE_CRYSTAL.get(), CrystallizeCrystalRenderer::new);
        event.registerEntityRenderer(ModEntities.DENDRO_CORE.get(), DendroCoreRenderer::new);
        event.registerEntityRenderer(ModEntities.SWIRL_EFFECT.get(), SwirlEffectRenderer::new);
        event.registerEntityRenderer(ModEntities.DENDRO_CORE_EXPLOSION.get(), DendroCoreExplosionRenderer::new);
        event.registerEntityRenderer(ModEntities.QUICKEN_EFFECT.get(), QuickenEffectRenderer::new);
        event.registerEntityRenderer(ModEntities.LUNAR_STORM_CLOUD.get(), LunarStormCloudRenderer::new);
        event.registerEntityRenderer(ModEntities.LUNAR_CAGE.get(), LunarCageRenderer::new);
        event.registerEntityRenderer(ModEntities.STELLAR_VORTEX.get(), StellarVortexRenderer::new);
        event.registerEntityRenderer(ModEntities.STELLAR_PRISM.get(), StellarPrismRenderer::new);
    }
}
