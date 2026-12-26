package com.chinaex123.elemental_conflux.api;

import com.chinaex123.elemental_conflux.ElementalConflux;
import com.chinaex123.elemental_conflux.client.element.Element;
import com.chinaex123.elemental_conflux.common.reaction.DendroCoreExplosionType;
import com.chinaex123.elemental_conflux.common.reaction.ElementReaction;
import com.chinaex123.elemental_conflux.common.reaction.ReactionDamage;
import com.chinaex123.elemental_conflux.common.reaction.FrozenReaction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

import javax.annotation.Nullable;
import java.util.Objects;

public final class ElementalDamage {

    public static ResourceKey<DamageType> damageTypeKey(Element element) {
        ResourceLocation id = Objects.requireNonNull(Elements.getId(element), "unregistered element");
        return ResourceKey.create(Registries.DAMAGE_TYPE, id);
    }

    public static void hurt(LivingEntity target, Element element, float amount, @Nullable Entity attacker) {
        if (target.level().isClientSide() || amount <= 0.0F) {
            return;
        }

        DamageSource source = target.damageSources().source(damageTypeKey(element), attacker);
        target.hurt(source, amount);
    }

    public static boolean hurtWithElement(LivingEntity target, Element element, float amount, ElementAttachment attachment,
            @Nullable Entity attacker) {
        if (target.level().isClientSide()) {
            return false;
        }

        ElementAuras.ApplyResult result = ElementAuras.applySilentlyForDamage(target, element, attachment, amount, attacker);
        float hitDamage = amount;
        if (result.reaction() == ElementReaction.VAPORIZE || result.reaction() == ElementReaction.MELT) {
            hitDamage = ReactionDamage.amplifyingHitDamage(amount, result.amplifyingMultiplier(), element, target, attacker);
        }
        if (result.applied() && result.reaction() == null && element == Elements.hydro()) {
            ElementDisplay.showElement(target, element);
        }
        if (result.reaction() == ElementReaction.FROZEN && hitDamage > 0 && target.level() instanceof ServerLevel level) {
            var ice = FrozenReaction.findIce(level, target);
            if (ice != null && ice.tickCount == 0) {
                DamageSource source = target.damageSources().source(damageTypeKey(element), attacker);
                ice.applyFormingHit(target, source, hitDamage);
                return result.applied();
            }
        }
        hurt(target, element, hitDamage, attacker);
        return result.applied();
    }

    public static boolean hurtWithElement(LivingEntity target, Element element, float amount, @Nullable Entity attacker) {
        return hurtWithElement(target, element, amount, ElementAttachment.WEAK, attacker);
    }

    public static void hurtBloom(LivingEntity target, DendroCoreExplosionType type, float baseDamage,
            @Nullable Entity attacker) {
        if (target.level().isClientSide() || baseDamage <= 0.0F) {
            return;
        }

        ResourceKey<DamageType> key = ResourceKey.create(Registries.DAMAGE_TYPE, type.getDamageTypeId());
        DamageSource source = target.damageSources().source(key, attacker);
        target.hurt(source, baseDamage);
    }

    public static void hurtLunar(LivingEntity target, ElementReaction reaction, float amount, @Nullable Entity attacker) {
        if (target.level().isClientSide() || amount <= 0.0F) {
            return;
        }
        ResourceLocation id = switch (reaction) {
            case LUNAR_CHARGED -> ElementalConflux.id("lunar_charged");
            case LUNAR_BLOOM -> ElementalConflux.id("lunar_bloom");
            case LUNAR_CRYSTALLIZE -> ElementalConflux.id("lunar_crystallize");
            default -> throw new IllegalArgumentException("Not a lunar reaction: " + reaction);
        };
        ResourceKey<DamageType> key = ResourceKey.create(Registries.DAMAGE_TYPE, id);
        DamageSource source = target.damageSources().source(key, attacker);
        target.hurt(source, amount);
    }

    public static void showLunarDamage(LivingEntity target, ElementReaction reaction, float amount) {
        ElementDisplay.showLunarDamage(target, reaction, amount);
    }

    public static void hurtStellar(LivingEntity target, ElementReaction reaction, float amount, @Nullable Entity attacker) {
        if (target.level().isClientSide() || amount <= 0.0F) {
            return;
        }
        ResourceLocation id = switch (reaction) {
            case STELLAR_SWIRL -> ElementalConflux.id("stellar_swirl");
            case STELLAR_CONDUCT -> ElementalConflux.id("stellar_conduct");
            default -> throw new IllegalArgumentException("Not a stellar reaction: " + reaction);
        };
        ResourceKey<DamageType> key = ResourceKey.create(Registries.DAMAGE_TYPE, id);
        DamageSource source = target.damageSources().source(key, attacker);
        target.hurt(source, amount);
    }

    public static void showStellarDamage(LivingEntity target, ElementReaction reaction, float amount) {
        ElementDisplay.showStellarDamage(target, reaction, amount);
    }

    @Nullable
    public static DendroCoreExplosionType getBloomExplosionType(DamageSource source) {
        ResourceKey<DamageType> key = source.typeHolder().unwrapKey().orElse(null);
        if (key == null || !ElementalConflux.MODID.equals(key.location().getNamespace())) {
            return null;
        }
        return DendroCoreExplosionType.fromDamageTypeId(key.location());
    }

    @Nullable
    public static Element getElement(DamageSource source) {
        ResourceKey<DamageType> key = source.typeHolder().unwrapKey().orElse(null);
        if (key == null || !ElementalConflux.MODID.equals(key.location().getNamespace())) {
            return null;
        }
        Element element = Elements.get(key.location());
        if (element != null) {
            return element;
        }
        DendroCoreExplosionType explosionType = DendroCoreExplosionType.fromDamageTypeId(key.location());
        return explosionType == null ? null : explosionType.getElement();
    }
}
