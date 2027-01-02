package com.chinaex123.elemental_conflux.common.entity;

import com.chinaex123.elemental_conflux.ElementalConflux;
import com.chinaex123.elemental_conflux.api.Elements;
import com.chinaex123.elemental_conflux.client.element.Element;
import com.chinaex123.elemental_conflux.common.init.ECAttributes;
import com.chinaex123.elemental_conflux.common.init.ECEntities;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

import javax.annotation.Nullable;
import java.lang.ref.WeakReference;
import java.util.*;

public final class StellarPrismEntity extends Entity {
    public static final int LIFETIME_TICKS = 200;
    public static final double FIELD_RADIUS = 8.0D;
    public static final double FIELD_BASE_BONUS = 0.20D;
    public static final double ENEMY_PHYSICAL_RES_REDUCTION = -0.20D;
    public static final int RELEASE_INTERVAL_TICKS = 80;
    public static final int RELEASE_DURATION_TICKS = 80;
    public static final double STORED_BONUS_PER_ELEMENT = 0.04D;
    public static final double MAX_RELEASED_BONUS = 0.50D;
    public static final int MAX_STORED_ELEMENTS = 8;

    private int remainingTicks = LIFETIME_TICKS;
    private int releaseTimer = RELEASE_INTERVAL_TICKS;
    private int releaseRemainingTicks;
    private int storedElements;
    private double releasedBonus;
    @Nullable
    private UUID sourceUuid;

    private final Map<UUID, Double> playerBonusApplied = new HashMap<>();
    private final Set<UUID> enemyResApplied = new HashSet<>();
    private final Map<UUID, WeakReference<LivingEntity>> affectedEntities = new HashMap<>();

    public StellarPrismEntity(EntityType<? extends StellarPrismEntity> entityType, Level level) {
        super(entityType, level);
        this.noPhysics = true;
    }

    public StellarPrismEntity(Level level, double x, double y, double z, @Nullable UUID sourceUuid) {
        this(ECEntities.STELLAR_PRISM.get(), level);
        this.sourceUuid = sourceUuid;
        setPos(x, y, z);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    public int getRemainingTicks() {
        return remainingTicks;
    }

    public void refreshDuration() {
        remainingTicks = LIFETIME_TICKS;
    }

    public double getFieldBonus() {
        return FIELD_BASE_BONUS + (releaseRemainingTicks > 0 ? releasedBonus : 0.0D);
    }

    public double getReactionCoefficientBonus() {
        return releaseRemainingTicks > 0 ? releasedBonus : 0.0D;
    }

    public boolean contains(Entity entity) {
        return entity.position().distanceToSqr(position()) <= FIELD_RADIUS * FIELD_RADIUS;
    }

    public void storeElement(Element element) {
        if (element == Elements.cryo() || element == Elements.electro()) {
            storedElements = Math.min(MAX_STORED_ELEMENTS, storedElements + 1);
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel serverLevel)) {
            return;
        }
        if (remainingTicks-- <= 0) {
            discard();
            return;
        }

        releaseTimer--;
        if (releaseTimer <= 0) {
            releaseTimer = RELEASE_INTERVAL_TICKS;
            if (storedElements > 0) {
                releasedBonus = Math.min(MAX_RELEASED_BONUS, storedElements * STORED_BONUS_PER_ELEMENT);
                releaseRemainingTicks = RELEASE_DURATION_TICKS;
                storedElements = 0;
            }
        }
        if (releaseRemainingTicks > 0) {
            releaseRemainingTicks--;
            if (releaseRemainingTicks <= 0) {
                releasedBonus = 0.0D;
            }
        }
        updateField(serverLevel);
    }

    @Override
    public void remove(RemovalReason reason) {
        if (level() instanceof ServerLevel serverLevel) {
            cleanupModifiers(serverLevel);
        }
        super.remove(reason);
    }

    @Override
    public void onRemovedFromLevel() {
        if (level() instanceof ServerLevel serverLevel) {
            cleanupModifiers(serverLevel);
        }
        super.onRemovedFromLevel();
    }

    private void updateField(ServerLevel level) {
        double desiredBonus = getFieldBonus();
        AABB area = new AABB(position(), position()).inflate(FIELD_RADIUS);
        Set<UUID> playersSeen = new HashSet<>();
        Set<UUID> enemiesSeen = new HashSet<>();
        for (LivingEntity living : level.getEntitiesOfClass(LivingEntity.class, area)) {
            if (!living.isAlive() || !contains(living)) {
                continue;
            }
            UUID uuid = living.getUUID();
            affectedEntities.put(uuid, new WeakReference<>(living));
            if (living instanceof Player) {
                playersSeen.add(uuid);
                Double applied = playerBonusApplied.get(uuid);
                if (applied == null || Math.abs(applied - desiredBonus) > 1.0E-6D) {
                    applyModifier(living, ECAttributes.CRYO_DMG_BONUS, cryoModifierId(), desiredBonus);
                    applyModifier(living, ECAttributes.ELECTRO_DMG_BONUS, electroModifierId(), desiredBonus);
                    playerBonusApplied.put(uuid, desiredBonus);
                }
            } else {
                enemiesSeen.add(uuid);
                if (enemyResApplied.add(uuid)) {
                    applyModifier(living, ECAttributes.PHYSICAL_RES, physicalResModifierId(), ENEMY_PHYSICAL_RES_REDUCTION);
                }
            }
        }

        playerBonusApplied.keySet().removeIf(uuid -> {
            if (playersSeen.contains(uuid)) {
                return false;
            }
            LivingEntity living = resolveLiving(level, uuid);
            if (living != null) {
                removeModifier(living, ECAttributes.CRYO_DMG_BONUS, cryoModifierId());
                removeModifier(living, ECAttributes.ELECTRO_DMG_BONUS, electroModifierId());
            }
            affectedEntities.remove(uuid);
            return true;
        });
        enemyResApplied.removeIf(uuid -> {
            if (enemiesSeen.contains(uuid)) {
                return false;
            }
            LivingEntity living = resolveLiving(level, uuid);
            if (living != null) {
                removeModifier(living, ECAttributes.PHYSICAL_RES, physicalResModifierId());
            }
            affectedEntities.remove(uuid);
            return true;
        });
    }

    private void cleanupModifiers(ServerLevel level) {
        for (UUID uuid : playerBonusApplied.keySet()) {
            LivingEntity living = resolveLiving(level, uuid);
            if (living != null) {
                removeModifier(living, ECAttributes.CRYO_DMG_BONUS, cryoModifierId());
                removeModifier(living, ECAttributes.ELECTRO_DMG_BONUS, electroModifierId());
            }
        }
        for (UUID uuid : enemyResApplied) {
            LivingEntity living = resolveLiving(level, uuid);
            if (living != null) {
                removeModifier(living, ECAttributes.PHYSICAL_RES, physicalResModifierId());
            }
        }
        playerBonusApplied.clear();
        enemyResApplied.clear();
        affectedEntities.clear();
    }

    @Nullable
    private LivingEntity resolveLiving(ServerLevel level, UUID uuid) {
        WeakReference<LivingEntity> reference = affectedEntities.get(uuid);
        LivingEntity affected = reference == null ? null : reference.get();
        if (affected != null) {
            return affected;
        }
        Entity entity = level.getEntity(uuid);
        if (entity == null) {
            entity = level.getServer().getPlayerList().getPlayer(uuid);
        }
        return entity instanceof LivingEntity living ? living : null;
    }

    private void applyModifier(LivingEntity living, Holder<Attribute> attribute, ResourceLocation id, double amount) {
        AttributeInstance instance = living.getAttribute(attribute);
        if (instance != null) {
            instance.removeModifier(id);
            instance.addTransientModifier(new AttributeModifier(id, amount, AttributeModifier.Operation.ADD_VALUE));
        }
    }

    private void removeModifier(LivingEntity living, Holder<Attribute> attribute, ResourceLocation id) {
        AttributeInstance instance = living.getAttribute(attribute);
        if (instance != null) {
            instance.removeModifier(id);
        }
    }

    private ResourceLocation cryoModifierId() {
        return ElementalConflux.id("stellar_field_" + getId() + "_cryo");
    }

    private ResourceLocation electroModifierId() {
        return ElementalConflux.id("stellar_field_" + getId() + "_electro");
    }

    private ResourceLocation physicalResModifierId() {
        return ElementalConflux.id("stellar_field_" + getId() + "_physical_res");
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }
}
