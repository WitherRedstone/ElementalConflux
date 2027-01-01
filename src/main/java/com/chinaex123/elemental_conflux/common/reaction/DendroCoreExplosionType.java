package com.chinaex123.elemental_conflux.common.reaction;

import com.chinaex123.elemental_conflux.ElementalConflux;
import com.chinaex123.elemental_conflux.api.ElementColors;
import com.chinaex123.elemental_conflux.api.Elements;
import com.chinaex123.elemental_conflux.client.element.Element;
import net.minecraft.resources.ResourceLocation;

import javax.annotation.Nullable;

public enum DendroCoreExplosionType {
    BLOOM(ElementReaction.BLOOM, 2.0F, 2.5D, 1.10F, "bloom_explosion"),
    HYPERBLOOM(ElementReaction.HYPERBLOOM, 3.0F, 1.0D, 1.35F, "hyperbloom_explosion"),
    BURGEON(ElementReaction.BURGEON, 3.0F, 5.0D, 1.25F, "burgeon_explosion");

    public static final float BASE_DAMAGE = ReactionDamage.MC_REACTION_BASE;
    /** 玩家受到的绽放类爆炸伤害倍率 */
    public static final float PLAYER_DAMAGE_MULTIPLIER = 0.1F;

    private final ElementReaction reaction;
    private final float reactionMultiplier;
    private final double explosionRadius;
    private final float soundPitch;
    private final String damageTypePath;

    DendroCoreExplosionType(ElementReaction reaction, float reactionMultiplier, double explosionRadius,
            float soundPitch, String damageTypePath) {
        this.reaction = reaction;
        this.reactionMultiplier = reactionMultiplier;
        this.explosionRadius = explosionRadius;
        this.soundPitch = soundPitch;
        this.damageTypePath = damageTypePath;
    }

    public ElementReaction getReaction() {
        return reaction;
    }

    public Element getElement() {
        return Elements.dendro();
    }

    public int getColor() {
        return ElementColors.get(switch (this) {
            case BLOOM -> Elements.dendro();
            case HYPERBLOOM -> Elements.electro();
            case BURGEON -> Elements.pyro();
        });
    }

    public float getReactionMultiplier() {
        return reactionMultiplier;
    }

    public double getExplosionRadius() {
        return explosionRadius;
    }

    public float getBaseDamage() {
        return BASE_DAMAGE;
    }

    public float getSoundPitch() {
        return soundPitch;
    }

    public ResourceLocation getDamageTypeId() {
        return ElementalConflux.id(damageTypePath);
    }

    @Nullable
    public static DendroCoreExplosionType fromDamageTypeId(ResourceLocation id) {
        if (!ElementalConflux.MODID.equals(id.getNamespace())) {
            return null;
        }
        for (DendroCoreExplosionType type : values()) {
            if (type.damageTypePath.equals(id.getPath())) {
                return type;
            }
        }
        return null;
    }
}
