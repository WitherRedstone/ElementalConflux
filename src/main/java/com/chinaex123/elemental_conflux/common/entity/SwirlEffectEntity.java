package com.chinaex123.elemental_conflux.common.entity;

import com.chinaex123.elemental_conflux.api.ElementColors;
import com.chinaex123.elemental_conflux.common.init.ModEntities;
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

import javax.annotation.Nullable;
import java.util.UUID;

public final class SwirlEffectEntity extends Entity {
    private static final EntityDataAccessor<Float> DATA_RADIUS =
            SynchedEntityData.defineId(SwirlEffectEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> DATA_COLOR =
            SynchedEntityData.defineId(SwirlEffectEntity.class, EntityDataSerializers.INT);
    private static final int LIFETIME_TICKS = 24;

    @Nullable
    private LivingEntity target;
    @Nullable
    private UUID targetUuid;
    private int age;

    public SwirlEffectEntity(EntityType<? extends SwirlEffectEntity> entityType, Level level) {
        super(entityType, level);
        this.noPhysics = true;
    }

    public SwirlEffectEntity(Level level, LivingEntity target, float radius, int color) {
        this(ModEntities.SWIRL_EFFECT.get(), level);
        this.target = target;
        this.targetUuid = target.getUUID();
        setRadius(radius);
        setColor(color);
        followTarget(target);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_RADIUS, 1.2F);
        builder.define(DATA_COLOR, ElementColors.ANEMO);
    }

    public float getRadius() {
        return entityData.get(DATA_RADIUS);
    }

    public void setRadius(float radius) {
        entityData.set(DATA_RADIUS, Math.max(0.3F, radius));
    }

    public int getColor() {
        return entityData.get(DATA_COLOR);
    }

    public void setColor(int color) {
        entityData.set(DATA_COLOR, color & 0xFFFFFF);
    }

    @Nullable
    private LivingEntity getTarget() {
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

    private void followTarget(LivingEntity target) {
        setPos(target.getX(), target.getY() + target.getBbHeight() * 0.45D, target.getZ());
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel serverLevel)) {
            return;
        }

        LivingEntity target = getTarget();
        if (target != null) {
            followTarget(target);
        }

        if (age == 0) {
            serverLevel.playSound(null, getX(), getY(), getZ(), SoundEvents.BREEZE_WHIRL, SoundSource.PLAYERS, 0.8F, 1.3F);
        }

        age++;
        if (age >= LIFETIME_TICKS) {
            discard();
        }
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        if (tag.contains("Radius")) {
            setRadius(tag.getFloat("Radius"));
        }
        if (tag.contains("Color")) {
            setColor(tag.getInt("Color"));
        }
        if (tag.hasUUID("Target")) {
            targetUuid = tag.getUUID("Target");
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putFloat("Radius", getRadius());
        tag.putInt("Color", getColor());
        if (targetUuid != null) {
            tag.putUUID("Target", targetUuid);
        }
    }
}
