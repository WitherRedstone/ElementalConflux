package com.chinaex123.elemental_conflux.common.reaction;

import com.chinaex123.elemental_conflux.api.ElementDisplay;
import com.chinaex123.elemental_conflux.api.ElementalDamage;
import com.chinaex123.elemental_conflux.api.ElementalStats;
import com.chinaex123.elemental_conflux.api.Elements;
import com.chinaex123.elemental_conflux.client.element.Element;
import com.chinaex123.elemental_conflux.common.entity.LunarCageEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

public final class LunarDamage {
    public static final double MC_BASE_DAMAGE = 2.0D;
    public static final double CHARGED_REACTION_MULTIPLIER = 3.0D;
    public static final double CRYSTALLIZE_REACTION_MULTIPLIER = 1.6D;
    public static final double BLOOM_REACTION_MULTIPLIER = 1.0D;

    private LunarDamage() {
    }

    public static double masteryFactor(double mastery) {
        double em = Math.max(0.0D, mastery);
        return 6.0D * em / (em + 2000.0D);
    }

    public static double expectedCritZone(@Nullable Entity source) {
        double rate = Math.max(0.0D, ElementalStats.getCritRate(source));
        double damage = Math.max(0.0D, ElementalStats.getCritDmg(source));
        return 1.0D + rate * damage;
    }

    public static float component(@Nullable Entity source, LivingEntity target, Element element,
            double baseValue, double reactionMultiplier, double specificReactionBonus) {
        double base = baseValue * reactionMultiplier * (1.0D + ElementalStats.getBaseDmgBonus(source));
        double reactionBoost = 1.0D + masteryFactor(ElementalStats.getElementalMastery(source)) + specificReactionBonus;
        double baseZone = base * reactionBoost + Math.max(0.0D, ElementalStats.getAdditionalDamage(source));
        double crit = expectedCritZone(source);
        double resistance = ReactionDamage.resistanceMultiplier(target, element, source);
        double ascension = Math.max(0.0D, 1.0D + ElementalStats.getLunarDmgBonus(source));
        return (float) Math.max(0.0D, baseZone * crit * resistance * ascension);
    }

    public static float chargedComponent(@Nullable Entity source, LivingEntity target) {
        return component(source, target, Elements.electro(), MC_BASE_DAMAGE, CHARGED_REACTION_MULTIPLIER,
                ElementalStats.getLunarChargedDmgBonus(source));
    }

    public static float crystallizeComponent(@Nullable Entity source, LivingEntity target) {
        return component(source, target, Elements.geo(), MC_BASE_DAMAGE, CRYSTALLIZE_REACTION_MULTIPLIER,
                ElementalStats.getLunarCrystallizeDmgBonus(source));
    }

    public static float bloomComponent(@Nullable Entity source, LivingEntity target, double coreBaseDamage) {
        return component(source, target, Elements.dendro(), Math.max(0.0D, coreBaseDamage), BLOOM_REACTION_MULTIPLIER,
                ElementalStats.getLunarBloomDmgBonus(source));
    }

    public static float weightedSum(List<Float> components) {
        if (components == null || components.isEmpty()) {
            return 0.0F;
        }
        List<Float> sorted = new ArrayList<>(components);
        sorted.sort(Comparator.reverseOrder());
        double total = 0.0D;
        for (int i = 0; i < sorted.size(); i++) {
            double weight = i == 0 ? 0.6D : (i == 1 ? 0.3D : 0.05D);
            total += Math.max(0.0D, sorted.get(i)) * weight;
        }
        return (float) Math.max(0.0D, total);
    }

    public static float chargedDamage(LivingEntity target, List<Entity> sources, @Nullable Entity fallbackSource) {
        List<Float> components = new ArrayList<>();
        for (Entity source : normalizeSources(sources, fallbackSource)) {
            components.add(chargedComponent(source, target));
        }
        return weightedSum(components);
    }

    public static float crystallizeDamage(LivingEntity target, List<Entity> sources, @Nullable Entity fallbackSource) {
        List<Float> components = new ArrayList<>();
        for (Entity source : normalizeSources(sources, fallbackSource)) {
            components.add(crystallizeComponent(source, target));
        }
        return weightedSum(components);
    }

    public static float bloomDamage(LivingEntity target, @Nullable Entity source, double coreBaseDamage) {
        return bloomComponent(source, target, coreBaseDamage);
    }

    public static List<Entity> resolveSources(ServerLevel level, List<UUID> sourceUuids, @Nullable Entity fallback) {
        List<Entity> resolved = new ArrayList<>();
        for (UUID uuid : sourceUuids) {
            if (uuid == null) {
                continue;
            }
            Entity entity = level.getEntity(uuid);
            if (entity == null) {
                entity = level.getServer().getPlayerList().getPlayer(uuid);
            }
            if (entity != null && !resolved.contains(entity)) {
                resolved.add(entity);
            }
        }
        if (resolved.isEmpty() && fallback != null) {
            resolved.add(fallback);
        }
        return resolved;
    }

    private static List<Entity> normalizeSources(List<Entity> sources, @Nullable Entity fallback) {
        List<Entity> normalized = new ArrayList<>();
        if (sources != null) {
            for (Entity entity : sources) {
                if (entity != null && !normalized.contains(entity)) {
                    normalized.add(entity);
                }
            }
        }
        if (normalized.isEmpty()) {
            normalized.add(fallback);
        }
        return normalized;
    }

    public static float dealLunarDamage(LivingEntity target, ElementReaction reaction, float damage, @Nullable Entity source) {
        if (target.level().isClientSide() || damage <= 0.0F) {
            return 0.0F;
        }
        ElementalDamage.hurtLunar(target, reaction, damage, source);
        ElementalDamage.showLunarDamage(target, reaction, damage);
        return damage;
    }

    public static void triggerCageResonance(LivingEntity target, List<Entity> sources, @Nullable Entity fallbackSource,
            ServerLevel level) {
        List<LunarCageEntity> cages = new ArrayList<>(level.getEntitiesOfClass(LunarCageEntity.class,
                target.getBoundingBox().inflate(6.0D), cage -> !cage.isRemoved()));
        cages.sort(Comparator.comparingDouble(cage -> cage.distanceToSqr(target)));
        int attacks = Math.min(3, cages.size());
        if (attacks > 0) {
            ElementDisplay.showResonance(target);
        }
        for (int i = 0; i < attacks; i++) {
            LunarCageEntity cage = cages.get(i);
            cage.refreshLifetime();
            float damage = crystallizeDamage(target, sources, fallbackSource);
            Entity source = sources != null && !sources.isEmpty() ? sources.get(0) : fallbackSource;
            if (damage > 0.0F) {
                dealLunarDamage(target, ElementReaction.LUNAR_CRYSTALLIZE, damage, source);
            }
            cage.playResonanceEffects(level, target);
        }
    }
}
