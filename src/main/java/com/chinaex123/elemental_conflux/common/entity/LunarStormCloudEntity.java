package com.chinaex123.elemental_conflux.common.entity;

import com.chinaex123.elemental_conflux.common.attachment.ElementAura;
import com.chinaex123.elemental_conflux.common.init.ModAttachments;
import com.chinaex123.elemental_conflux.common.init.ModEntities;
import com.chinaex123.elemental_conflux.common.reaction.ElementReaction;
import com.chinaex123.elemental_conflux.common.reaction.LunarDamage;
import com.chinaex123.elemental_conflux.common.reaction.ReactionState;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.*;

public final class LunarStormCloudEntity extends Entity {
    public static final int LIFETIME_TICKS = 120;
    public static final int FIRST_ATTACK_DELAY = 6;
    public static final int ATTACK_COOLDOWN_TICKS = 40;
    public static final double ATTACK_RANGE = 8.0D;
    public static final double MAX_DRIFT = 5.0D;

    private Vec3 spawnPos;
    @Nullable
    private UUID ownerUuid;
    private int remainingTicks = LIFETIME_TICKS;
    private int age;
    private final Map<UUID, Long> nextAttackTimes = new HashMap<>();

    public LunarStormCloudEntity(EntityType<? extends LunarStormCloudEntity> entityType, Level level) {
        super(entityType, level);
        this.noPhysics = true;
        this.spawnPos = Vec3.ZERO;
        this.ownerUuid = null;
    }

    public LunarStormCloudEntity(Level level, Vec3 spawnPos, @Nullable UUID ownerUuid) {
        this(ModEntities.LUNAR_STORM_CLOUD.get(), level);
        this.spawnPos = spawnPos;
        this.ownerUuid = ownerUuid;
        setPos(spawnPos.x, spawnPos.y, spawnPos.z);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    public Vec3 getSpawnPos() {
        return spawnPos;
    }

    public int getRemainingTicks() {
        return remainingTicks;
    }

    public void refreshLifetime() {
        remainingTicks = LIFETIME_TICKS;
    }

    @Nullable
    private Entity resolveOwner(ServerLevel level) {
        if (ownerUuid == null) {
            return null;
        }
        Entity entity = level.getEntity(ownerUuid);
        if (entity == null) {
            entity = level.getServer().getPlayerList().getPlayer(ownerUuid);
        }
        return entity;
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
        age++;
        moveTowardOwner(serverLevel);
        if (age < FIRST_ATTACK_DELAY) {
            return;
        }

        long gameTime = serverLevel.getGameTime();
        for (LivingEntity victim : findTargets(serverLevel)) {
            if (!victim.isAlive() || victim.isSpectator()) {
                continue;
            }
            ElementAura aura = victim.getExistingDataOrNull(ModAttachments.ELEMENT_AURA);
            if (aura == null || aura.getState() != ReactionState.LUNAR_CHARGED) {
                continue;
            }
            Long next = nextAttackTimes.get(victim.getUUID());
            if (next != null && gameTime < next) {
                continue;
            }

            double hydro = aura.getElectroChargedHydroGauge();
            double electro = aura.getElectroChargedElectroGauge();
            if (hydro <= 1.0E-6D || electro <= 1.0E-6D) {
                aura.finishElectroCharged();
                victim.syncData(ModAttachments.ELEMENT_AURA);
                continue;
            }

            aura.deductElectroCharged(0.4D, 0.4D);
            List<UUID> sourceIds = new ArrayList<>();
            if (aura.getStateSourceUuid() != null) {
                sourceIds.add(aura.getStateSourceUuid());
            }
            if (aura.getStateSecondarySourceUuid() != null) {
                sourceIds.add(aura.getStateSecondarySourceUuid());
            }
            Entity owner = resolveOwner(serverLevel);
            List<Entity> sources = LunarDamage.resolveSources(serverLevel, sourceIds, owner);
            float damage = LunarDamage.chargedDamage(victim, sources, owner);
            Entity mainSource = sources.isEmpty() ? owner : sources.get(0);
            LunarDamage.dealLunarDamage(victim, ElementReaction.LUNAR_CHARGED, damage, mainSource);
            nextAttackTimes.put(victim.getUUID(), gameTime + ATTACK_COOLDOWN_TICKS);

            boolean depleted = aura.getElectroChargedHydroGauge() <= 1.0E-6D
                    || aura.getElectroChargedElectroGauge() <= 1.0E-6D;
            if (depleted) {
                aura.finishElectroCharged();
            }
            victim.syncData(ModAttachments.ELEMENT_AURA);
        }
    }

    private List<LivingEntity> findTargets(ServerLevel level) {
        Set<LivingEntity> targets = new LinkedHashSet<>();
        targets.addAll(level.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(ATTACK_RANGE)));
        AABB spawnArea = new AABB(spawnPos, spawnPos).inflate(ATTACK_RANGE);
        targets.addAll(level.getEntitiesOfClass(LivingEntity.class, spawnArea));
        return new ArrayList<>(targets);
    }

    private void moveTowardOwner(ServerLevel serverLevel) {
        Entity owner = resolveOwner(serverLevel);
        if (owner == null) {
            return;
        }
        Vec3 look = owner.getLookAngle();
        Vec3 desired = new Vec3(
                owner.getX() + look.x * 1.6D,
                owner.getY() + owner.getBbHeight() + 1.4D,
                owner.getZ() + look.z * 1.6D);
        Vec3 offset = desired.subtract(spawnPos);
        if (offset.lengthSqr() > MAX_DRIFT * MAX_DRIFT) {
            offset = offset.normalize().scale(MAX_DRIFT);
        }
        Vec3 target = spawnPos.add(offset);
        Vec3 current = position();
        Vec3 next = current.add(target.subtract(current).scale(0.12D));
        setPos(next.x, next.y, next.z);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }
}
