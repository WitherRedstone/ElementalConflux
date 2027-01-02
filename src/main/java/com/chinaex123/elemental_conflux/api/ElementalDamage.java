package com.chinaex123.elemental_conflux.api;

import com.chinaex123.elemental_conflux.ElementalConflux;
import com.chinaex123.elemental_conflux.client.element.Element;
import com.chinaex123.elemental_conflux.common.reaction.DendroCoreExplosionType;
import com.chinaex123.elemental_conflux.common.reaction.ElementReaction;
import com.chinaex123.elemental_conflux.common.reaction.FrozenReaction;
import com.chinaex123.elemental_conflux.common.reaction.ReactionDamage;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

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
        return hurtWithElement(target, element, amount, attachment, attacker, "default");
    }

    public static boolean hurtWithElement(LivingEntity target, Element element, float amount, ElementAttachment attachment,
            @Nullable Entity attacker, String icdGroup) {
        return hitWithElement(target, element, amount, attachment, attacker, icdGroup, ReactionMode.NORMAL).applied();
    }

    public static boolean hurtWithElement(LivingEntity target, Element element, float amount, ElementAttachment attachment,
            @Nullable Entity attacker, ReactionMode mode) {
        return hitWithElement(target, element, amount, attachment, attacker, "default", mode).applied();
    }

    public static boolean hurtWithElement(LivingEntity target, Element element, float amount, ElementAttachment attachment,
            @Nullable Entity attacker, String icdGroup, ReactionMode mode) {
        return hitWithElement(target, element, amount, attachment, attacker, icdGroup, mode).applied();
    }

    public static boolean hurtWithElement(LivingEntity target, Element element, float amount,
            @Nullable Entity attacker, ReactionMode mode) {
        return hitWithElement(target, element, amount, ElementAttachment.WEAK, attacker, "default", mode).applied();
    }

    public static HitResult hitWithElement(LivingEntity target, Element element, float amount, @Nullable Entity attacker) {
        return hitWithElement(target, element, amount, ElementAttachment.WEAK, attacker, "default", ReactionMode.NORMAL);
    }

    public static HitResult hitWithElement(LivingEntity target, Element element, float amount,
            @Nullable Entity attacker, ReactionMode mode) {
        return hitWithElement(target, element, amount, ElementAttachment.WEAK, attacker, "default", mode);
    }

    public static HitResult hitWithElement(LivingEntity target, Element element, float amount, ElementAttachment attachment,
            @Nullable Entity attacker) {
        return hitWithElement(target, element, amount, attachment, attacker, "default", ReactionMode.NORMAL);
    }

    public static HitResult hitWithElement(LivingEntity target, Element element, float amount, ElementAttachment attachment,
            @Nullable Entity attacker, ReactionMode mode) {
        return hitWithElement(target, element, amount, attachment, attacker, "default", mode);
    }

    public static HitResult hitWithElement(LivingEntity target, Element element, float amount, ElementAttachment attachment,
            @Nullable Entity attacker, String icdGroup) {
        return hitWithElement(target, element, amount, attachment, attacker, icdGroup, ReactionMode.NORMAL);
    }

    public static HitResult hitWithElement(LivingEntity target, Element element, float amount, ElementAttachment attachment,
            @Nullable Entity attacker, String icdGroup, ReactionMode mode) {
        Objects.requireNonNull(target, "target");
        Objects.requireNonNull(element, "element");
        Objects.requireNonNull(attachment, "attachment");
        Objects.requireNonNull(icdGroup, "icdGroup");
        Objects.requireNonNull(mode, "mode");
        if (target.level().isClientSide() || amount <= 0.0F || !Float.isFinite(amount)) {
            return HitResult.REJECTED;
        }

        ElementAuras.ApplyResult result = ElementAuras.applySilentlyForDamage(target, element, attachment, amount,
                attacker, icdGroup, mode);
        return hurtResolvedHit(target, element, amount, result, attacker);
    }

    static HitResult hurtResolvedHit(LivingEntity target, Element element, float amount,
            ElementAuras.ApplyResult result, @Nullable Entity attacker) {
        if (target.level().isClientSide() || amount < 0.0F || !Float.isFinite(amount)) {
            return HitResult.REJECTED;
        }
        double amplification = 1.0D;
        if (result.reaction() == ElementReaction.VAPORIZE || result.reaction() == ElementReaction.MELT) {
            amplification = result.amplifyingMultiplier()
                    * ReactionDamage.amplifyingMasteryFactor(ElementalStats.getElementalMastery(attacker));
        }
        float hitDamage = ReactionDamage.directHitDamage(amount, ReactionDamage.catalyzeBonus(result.reaction(), attacker),
                amplification, element, target, attacker);
        if (result.applied() && result.reaction() == null && element == Elements.hydro()) {
            ElementDisplay.showElement(target, element);
        }
        if (result.reaction() == ElementReaction.FROZEN && hitDamage > 0 && target.level() instanceof ServerLevel level) {
            var ice = FrozenReaction.findIce(level, target);
            if (ice != null && ice.tickCount == 0) {
                DamageSource source = target.damageSources().source(damageTypeKey(element), attacker);
                boolean accepted = ice.tryApplyFormingHit(target, source, hitDamage);
                return new HitResult(result.applied(), result.reaction(), hitDamage, accepted);
            }
        }
        boolean accepted = hitDamage > 0.0F
                && target.hurt(target.damageSources().source(damageTypeKey(element), attacker), hitDamage);
        return new HitResult(result.applied(), result.reaction(), hitDamage, accepted);
    }

    public static boolean hurtWithElement(LivingEntity target, Element element, float amount, @Nullable Entity attacker) {
        return hurtWithElement(target, element, amount, ElementAttachment.WEAK, attacker);
    }

    public static void hurtSwirl(LivingEntity target, Element element, @Nullable Entity attacker) {
        ElementAuras.ApplyResult result = ElementAuras.applySilentlyForDamage(target, element,
                ElementAttachment.WEAK, ReactionDamage.MC_REACTION_BASE, attacker, "swirl");
        double damage = ReactionDamage.transformativeBase(0.6F, attacker);
        damage += ReactionDamage.catalyzeBonus(result.reaction(), attacker);
        if (result.reaction() == ElementReaction.VAPORIZE || result.reaction() == ElementReaction.MELT) {
            damage *= result.amplifyingMultiplier()
                    * ReactionDamage.amplifyingMasteryFactor(ElementalStats.getElementalMastery(attacker));
        }
        damage *= ReactionDamage.resistanceMultiplier(target, element, attacker);
        hurt(target, element, (float) damage, attacker);
    }

    public static boolean isPhysicalAttack(DamageSource source) {
        return source.is(DamageTypes.PLAYER_ATTACK) || source.is(DamageTypes.MOB_ATTACK)
                || source.is(DamageTypes.MOB_ATTACK_NO_AGGRO) || source.is(DamageTypes.ARROW)
                || source.is(DamageTypes.TRIDENT);
    }

    public static boolean isMeleeAttack(DamageSource source) {
        return source.is(DamageTypes.PLAYER_ATTACK) || source.is(DamageTypes.MOB_ATTACK)
                || source.is(DamageTypes.MOB_ATTACK_NO_AGGRO);
    }

    public static void hurtShatter(LivingEntity target, @Nullable Entity attacker) {
        if (target.level().isClientSide()) return;
        ResourceKey<DamageType> key = ResourceKey.create(Registries.DAMAGE_TYPE, ElementalConflux.id("shattered"));
        float damage = ReactionDamage.transformativeDamage(3.0F, null, target, attacker);
        target.hurt(target.damageSources().source(key, attacker), damage);
        ElementDisplay.showReaction(target, ElementReaction.SHATTERED);
    }

    public static void hurtBloom(LivingEntity target, DendroCoreExplosionType type, float baseDamage,
            @Nullable Entity attacker) {
        if (target.level().isClientSide() || baseDamage <= 0.0F) {
            return;
        }
        hurtBloom(target, type, attacker);
    }

    public static void hurtBloom(LivingEntity target, DendroCoreExplosionType type, @Nullable Entity attacker) {
        if (target.level().isClientSide()) return;

        ResourceKey<DamageType> key = ResourceKey.create(Registries.DAMAGE_TYPE, type.getDamageTypeId());
        DamageSource source = target.damageSources().source(key, attacker);
        float damage = ReactionDamage.transformativeDamage(type.getReactionMultiplier(), type.getElement(), target, attacker);
        if (target instanceof Player) damage *= DendroCoreExplosionType.PLAYER_DAMAGE_MULTIPLIER;
        target.hurt(source, damage);
    }

    public static void hurtLunar(LivingEntity target, ElementReaction reaction, float amount, @Nullable Entity attacker) {
        tryHurtLunar(target, reaction, amount, attacker);
    }

    public static boolean tryHurtLunar(LivingEntity target, ElementReaction reaction, float amount,
            @Nullable Entity attacker) {
        if (target.level().isClientSide() || amount <= 0.0F || !Float.isFinite(amount)) {
            return false;
        }
        ResourceLocation id = switch (reaction) {
            case LUNAR_CHARGED -> ElementalConflux.id("lunar_charged");
            case LUNAR_BLOOM -> ElementalConflux.id("lunar_bloom");
            case LUNAR_CRYSTALLIZE -> ElementalConflux.id("lunar_crystallize");
            default -> throw new IllegalArgumentException("Not a lunar reaction: " + reaction);
        };
        ResourceKey<DamageType> key = ResourceKey.create(Registries.DAMAGE_TYPE, id);
        DamageSource source = target.damageSources().source(key, attacker);
        return target.hurt(source, amount);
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
