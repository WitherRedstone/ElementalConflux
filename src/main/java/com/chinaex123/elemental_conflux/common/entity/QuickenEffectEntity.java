package com.chinaex123.elemental_conflux.common.entity;

import com.chinaex123.elemental_conflux.api.ElementReactions;
import com.chinaex123.elemental_conflux.common.init.ModEntities;
import com.chinaex123.elemental_conflux.common.reaction.ReactionState;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.UUID;

public final class QuickenEffectEntity extends Entity {
    private static final EntityDataAccessor<Float> DATA_RADIUS =
            SynchedEntityData.defineId(QuickenEffectEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_HEIGHT =
            SynchedEntityData.defineId(QuickenEffectEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> DATA_LIFETIME =
            SynchedEntityData.defineId(QuickenEffectEntity.class, EntityDataSerializers.INT);

    @Nullable
    private LivingEntity target;
    @Nullable
    private UUID targetUuid;
    private int age;

    public QuickenEffectEntity(EntityType<? extends QuickenEffectEntity> entityType, Level level) {
        super(entityType, level);
        this.noPhysics = true;
    }

    public QuickenEffectEntity(Level level, LivingEntity target, int lifetimeTicks) {
        this(ModEntities.QUICKEN_EFFECT.get(), level);
        this.target = target;
        this.targetUuid = target.getUUID();
        setLifetime(Math.max(1, lifetimeTicks));
        updateSize(target);
        follow(target);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_RADIUS, 0.8F);
        builder.define(DATA_HEIGHT, 1.0F);
        builder.define(DATA_LIFETIME, 100);
    }

    public float getRadius() {
        return entityData.get(DATA_RADIUS);
    }

    public float getHeight() {
        return entityData.get(DATA_HEIGHT);
    }

    public int getLifetime() {
        return entityData.get(DATA_LIFETIME);
    }

    public void setLifetime(int lifetimeTicks) {
        entityData.set(DATA_LIFETIME, Math.max(1, lifetimeTicks));
    }

    private void updateSize(LivingEntity target) {
        entityData.set(DATA_RADIUS, Math.max(0.55F, target.getBbWidth() * 0.7F + 0.25F));
        entityData.set(DATA_HEIGHT, Math.max(0.4F, target.getBbHeight()));
    }

    @Nullable
    public LivingEntity getTarget() {
        if (target != null && !target.isRemoved()) {
            return target;
        }
        if (targetUuid != null && level() instanceof ServerLevel serverLevel) {
            Entity entity = serverLevel.getEntity(targetUuid);
            if (entity instanceof LivingEntity living) {
                target = living;
                return living;
            }
        }
        return null;
    }

    private void follow(LivingEntity target) {
        setPos(target.getX(), target.getY() + target.getBbHeight() * 0.5D, target.getZ());
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel)) {
            return;
        }

        LivingEntity target = getTarget();
        if (target == null || !target.isAlive()) {
            discard();
            return;
        }

        if (age >= getLifetime() || !ElementReactions.hasState(target, ReactionState.QUICKEN)) {
            discard();
            return;
        }

        age++;
        if (age % 5 == 0) {
            updateSize(target);
        }
        follow(target);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }
}
