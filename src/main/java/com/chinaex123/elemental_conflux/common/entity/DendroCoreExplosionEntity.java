package com.chinaex123.elemental_conflux.common.entity;

import com.chinaex123.elemental_conflux.api.ElementColors;
import com.chinaex123.elemental_conflux.common.init.ModEntities;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public final class DendroCoreExplosionEntity extends Entity {
    private static final EntityDataAccessor<Integer> DATA_COLOR =
            SynchedEntityData.defineId(DendroCoreExplosionEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> DATA_RADIUS =
            SynchedEntityData.defineId(DendroCoreExplosionEntity.class, EntityDataSerializers.FLOAT);
    private static final int LIFETIME_TICKS = 12;

    private int age;

    public DendroCoreExplosionEntity(EntityType<? extends DendroCoreExplosionEntity> entityType, Level level) {
        super(entityType, level);
        this.noPhysics = true;
    }

    public DendroCoreExplosionEntity(Level level, double x, double y, double z, float radius, int color) {
        this(ModEntities.DENDRO_CORE_EXPLOSION.get(), level);
        setColor(color);
        setRadius(radius);
        setPos(x, y, z);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_COLOR, ElementColors.DENDRO);
        builder.define(DATA_RADIUS, 2.5F);
    }

    public int getColor() {
        return entityData.get(DATA_COLOR);
    }

    public void setColor(int color) {
        entityData.set(DATA_COLOR, color & 0xFFFFFF);
    }

    public float getRadius() {
        return entityData.get(DATA_RADIUS);
    }

    public void setRadius(float radius) {
        entityData.set(DATA_RADIUS, Math.max(0.2F, radius));
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel)) {
            return;
        }
        age++;
        if (age >= LIFETIME_TICKS) {
            discard();
        }
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        if (tag.contains("Color")) {
            setColor(tag.getInt("Color"));
        }
        if (tag.contains("Radius")) {
            setRadius(tag.getFloat("Radius"));
        }
        age = tag.getInt("Age");
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("Color", getColor());
        tag.putFloat("Radius", getRadius());
        tag.putInt("Age", age);
    }
}
