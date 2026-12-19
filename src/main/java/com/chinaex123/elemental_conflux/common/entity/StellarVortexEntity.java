package com.chinaex123.elemental_conflux.common.entity;

import com.chinaex123.elemental_conflux.common.init.ModEntities;
import com.chinaex123.elemental_conflux.common.reaction.ElementReaction;
import com.chinaex123.elemental_conflux.common.reaction.StellarDamage;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.UUID;

public final class StellarVortexEntity extends Entity {
    private static final EntityDataAccessor<Integer> DATA_LEVEL =
            SynchedEntityData.defineId(StellarVortexEntity.class, EntityDataSerializers.INT);
    public static final int LIFETIME_TICKS = 160;
    public static final int LEVEL2_TRIGGERS = 2;
    public static final int DETONATE_TRIGGERS = 4;
    public static final double LEVEL1_RADIUS = 3.0D;
    public static final double LEVEL2_RADIUS = 5.0D;

    private int remainingTicks = LIFETIME_TICKS;
    private int triggerCount = 1;
    @Nullable
    private UUID sourceUuid;

    public StellarVortexEntity(EntityType<? extends StellarVortexEntity> entityType, Level level) {
        super(entityType, level);
        this.noPhysics = true;
    }

    public StellarVortexEntity(Level level, double x, double y, double z, @Nullable UUID sourceUuid) {
        this(ModEntities.STELLAR_VORTEX.get(), level);
        this.sourceUuid = sourceUuid;
        setLevel(1);
        setPos(x, y, z);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_LEVEL, 1);
    }

    public int getLevel() {
        return entityData.get(DATA_LEVEL);
    }

    public void setLevel(int level) {
        entityData.set(DATA_LEVEL, Math.clamp(level, 1, 2));
    }

    public int getTriggerCount() {
        return triggerCount;
    }

    public int getRemainingTicks() {
        return remainingTicks;
    }

    public void registerTrigger(ServerLevel level, @Nullable Entity source) {
        if (isRemoved()) {
            return;
        }
        if (source != null) {
            sourceUuid = source.getUUID();
        }
        triggerCount++;
        if (getLevel() == 1 && triggerCount >= LEVEL2_TRIGGERS) {
            setLevel(2);
        }
        if (triggerCount >= DETONATE_TRIGGERS) {
            detonate(level);
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel serverLevel)) {
            return;
        }
        if (--remainingTicks <= 0) {
            detonate(serverLevel);
        }
    }

    private void detonate(ServerLevel level) {
        if (isRemoved()) {
            return;
        }
        int vortexLevel = getLevel();
        double radius = vortexLevel >= 2 ? LEVEL2_RADIUS : LEVEL1_RADIUS;
        Entity source = resolveSource(level);
        Vec3 center = position();
        double radiusSq = radius * radius;
        for (LivingEntity victim : level.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(radius))) {
            if (!victim.isAlive()) {
                continue;
            }
            Vec3 victimCenter = victim.position().add(0.0D, victim.getBbHeight() * 0.5D, 0.0D);
            if (victimCenter.distanceToSqr(center) > radiusSq) {
                continue;
            }
            float damage = StellarDamage.swirlBurstDamage(victim, source, vortexLevel);
            StellarDamage.dealStellarDamage(victim, ElementReaction.STELLAR_SWIRL, damage, source);
        }
        level.playSound(null, center.x, center.y, center.z, SoundEvents.BREEZE_WHIRL, SoundSource.PLAYERS,
                0.8F, vortexLevel >= 2 ? 1.5F : 1.2F);
        discard();
    }

    @Nullable
    private Entity resolveSource(ServerLevel level) {
        if (sourceUuid == null) {
            return null;
        }
        Entity entity = level.getEntity(sourceUuid);
        if (entity == null) {
            entity = level.getServer().getPlayerList().getPlayer(sourceUuid);
        }
        return entity;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        triggerCount = tag.getInt("TriggerCount");
        remainingTicks = tag.getInt("RemainingTicks");
        if (tag.hasUUID("Source")) {
            sourceUuid = tag.getUUID("Source");
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("TriggerCount", triggerCount);
        tag.putInt("RemainingTicks", remainingTicks);
        if (sourceUuid != null) {
            tag.putUUID("Source", sourceUuid);
        }
    }
}
