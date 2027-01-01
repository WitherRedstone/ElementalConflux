package com.chinaex123.elemental_conflux.common.init;

import com.chinaex123.elemental_conflux.ElementalConflux;
import com.chinaex123.elemental_conflux.common.entity.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public interface ModEntities {
    DeferredRegister<EntityType<?>> ENTITY_TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, ElementalConflux.MODID);

    DeferredHolder<EntityType<?>, EntityType<FrozenIceEntity>> FROZEN_ICE = register("frozen_ice",
            EntityType.Builder.<FrozenIceEntity>of(FrozenIceEntity::new, MobCategory.MISC)
                    .sized(0.6F, 1.8F).clientTrackingRange(10).updateInterval(1));

    DeferredHolder<EntityType<?>, EntityType<CrystallizeCrystalEntity>> CRYSTALLIZE_CRYSTAL = register("crystallize_crystal",
            EntityType.Builder.<CrystallizeCrystalEntity>of(CrystallizeCrystalEntity::new, MobCategory.MISC)
                    .sized(0.5F, 0.7F).clientTrackingRange(6).updateInterval(10));

    DeferredHolder<EntityType<?>, EntityType<DendroCoreEntity>> DENDRO_CORE = register("dendro_core",
            EntityType.Builder.<DendroCoreEntity>of(DendroCoreEntity::new, MobCategory.MISC)
                    .sized(0.45F, 0.6F).clientTrackingRange(6).updateInterval(1));

    DeferredHolder<EntityType<?>, EntityType<SwirlEffectEntity>> SWIRL_EFFECT = register("swirl_effect",
            EntityType.Builder.<SwirlEffectEntity>of(SwirlEffectEntity::new, MobCategory.MISC)
                    .sized(0.2F, 0.2F).noSave().clientTrackingRange(8).updateInterval(1));

    DeferredHolder<EntityType<?>, EntityType<DendroCoreExplosionEntity>> DENDRO_CORE_EXPLOSION = register("dendro_core_explosion",
            EntityType.Builder.<DendroCoreExplosionEntity>of(DendroCoreExplosionEntity::new, MobCategory.MISC)
                    .sized(0.2F, 0.2F).noSave().clientTrackingRange(8).updateInterval(20));

    DeferredHolder<EntityType<?>, EntityType<QuickenEffectEntity>> QUICKEN_EFFECT = register("quicken_effect",
            EntityType.Builder.<QuickenEffectEntity>of(QuickenEffectEntity::new, MobCategory.MISC)
                    .sized(0.2F, 0.2F).noSave().clientTrackingRange(10).updateInterval(1));

    DeferredHolder<EntityType<?>, EntityType<LunarStormCloudEntity>> LUNAR_STORM_CLOUD = register("lunar_storm_cloud",
            EntityType.Builder.<LunarStormCloudEntity>of(LunarStormCloudEntity::new, MobCategory.MISC)
                    .sized(0.2F, 0.2F).noSave().clientTrackingRange(10).updateInterval(1));

    DeferredHolder<EntityType<?>, EntityType<LunarLightningEntity>> LUNAR_LIGHTNING = register("lunar_lightning",
            EntityType.Builder.<LunarLightningEntity>of(LunarLightningEntity::new, MobCategory.MISC)
                    .sized(0.2F, 0.2F).noSave().clientTrackingRange(10).updateInterval(1));

    DeferredHolder<EntityType<?>, EntityType<LunarCageEntity>> LUNAR_CAGE = register("lunar_cage",
            EntityType.Builder.<LunarCageEntity>of(LunarCageEntity::new, MobCategory.MISC)
                    .sized(0.2F, 0.2F).noSave().clientTrackingRange(8).updateInterval(20));

    DeferredHolder<EntityType<?>, EntityType<StellarVortexEntity>> STELLAR_VORTEX = register("stellar_vortex",
            EntityType.Builder.<StellarVortexEntity>of(StellarVortexEntity::new, MobCategory.MISC)
                    .sized(0.2F, 0.2F).noSave().clientTrackingRange(10).updateInterval(2));

    DeferredHolder<EntityType<?>, EntityType<StellarPrismEntity>> STELLAR_PRISM = register("stellar_prism",
            EntityType.Builder.<StellarPrismEntity>of(StellarPrismEntity::new, MobCategory.MISC)
                    .sized(0.2F, 0.2F).noSave().clientTrackingRange(10).updateInterval(20));

    private static <T extends Entity> DeferredHolder<EntityType<?>, EntityType<T>> register(String name, EntityType.Builder<T> builder) {
        return ENTITY_TYPES.register(name, () -> builder.build(ElementalConflux.id(name).toString()));
    }

    static void register(IEventBus modEventBus) {
        ENTITY_TYPES.register(modEventBus);
    }
}
