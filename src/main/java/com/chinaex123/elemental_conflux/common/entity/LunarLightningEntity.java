package com.chinaex123.elemental_conflux.common.entity;

import com.chinaex123.elemental_conflux.common.init.ModEntities;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

public final class LunarLightningEntity extends Entity {
    public static final int LIFETIME_TICKS = 10;
    private static final EntityDataAccessor<Vector3f> TARGET_OFFSET =
            SynchedEntityData.defineId(LunarLightningEntity.class, EntityDataSerializers.VECTOR3);
    private static final EntityDataAccessor<Integer> SEED =
            SynchedEntityData.defineId(LunarLightningEntity.class, EntityDataSerializers.INT);

    public LunarLightningEntity(EntityType<? extends LunarLightningEntity> entityType, Level level) {
        super(entityType, level);
        noPhysics = true;
    }

    public LunarLightningEntity(Level level, Vec3 start, Vec3 end) {
        this(ModEntities.LUNAR_LIGHTNING.get(), level);
        setPos(start);
        Vec3 offset = end.subtract(start);
        entityData.set(TARGET_OFFSET, new Vector3f((float) offset.x, (float) offset.y, (float) offset.z));
        entityData.set(SEED, random.nextInt());
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(TARGET_OFFSET, new Vector3f());
        builder.define(SEED, 0);
    }

    public Vec3 getTargetOffset() {
        Vector3f offset = entityData.get(TARGET_OFFSET);
        return new Vec3(offset.x(), offset.y(), offset.z());
    }

    public int getSeed() {
        return entityData.get(SEED);
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        return new AABB(position(), position().add(getTargetOffset())).inflate(1.5D);
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 96.0D * 96.0D;
    }

    @Override
    public void tick() {
        super.tick();
        if (tickCount >= LIFETIME_TICKS) discard();
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }
}
