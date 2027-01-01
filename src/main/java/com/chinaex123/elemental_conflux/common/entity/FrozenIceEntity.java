package com.chinaex123.elemental_conflux.common.entity;

import com.chinaex123.elemental_conflux.common.init.ModEntities;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

import javax.annotation.Nullable;
import java.util.UUID;

public final class FrozenIceEntity extends Entity {
    private static final EntityDataAccessor<Float> DATA_WIDTH =
            SynchedEntityData.defineId(FrozenIceEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_HEIGHT =
            SynchedEntityData.defineId(FrozenIceEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> DATA_TARGET =
            SynchedEntityData.defineId(FrozenIceEntity.class, EntityDataSerializers.INT);
    @Nullable
    private DamageSource formingHit;
    private static final float INFLATE = 0.12F;
    private int maxLifetimeTicks = 100;
    private static final int CONTACT_FREEZE_TICKS = 100;

    @Nullable
    private LivingEntity target;
    @Nullable
    private UUID targetUuid;
    private int lifeTicks;

    public FrozenIceEntity(EntityType<? extends FrozenIceEntity> entityType, Level level) {
        super(entityType, level);
        this.noPhysics = true;
    }

    public FrozenIceEntity(Level level, LivingEntity target) {
        this(level, target, 100);
    }

    public FrozenIceEntity(Level level, LivingEntity target, int maxLifetimeTicks) {
        this(ModEntities.FROZEN_ICE.get(), level);
        this.maxLifetimeTicks = Math.max(1, maxLifetimeTicks);
        setTarget(target);
    }

    public void setTarget(LivingEntity target) {
        this.target = target;
        this.targetUuid = target.getUUID();
        entityData.set(DATA_TARGET, target.getId());
        updateSize(target);
        setPos(target.getX(), target.getY() - INFLATE * 0.5D, target.getZ());
        refreshDimensions();
    }

    @Nullable
    public LivingEntity getTarget() {
        if (level().isClientSide()) {
            Entity owner = level().getEntity(entityData.get(DATA_TARGET));
            return owner instanceof LivingEntity living && !living.isRemoved() ? living : null;
        }
        if (target != null && !target.isRemoved()) {
            return target;
        }
        if (targetUuid != null && level() instanceof ServerLevel serverLevel) {
            Entity entity = serverLevel.getEntity(targetUuid);
            if (entity instanceof LivingEntity living && living.isAlive()) {
                target = living;
                entityData.set(DATA_TARGET, living.getId());
                return living;
            }
        }
        return null;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_TARGET, -1);
        builder.define(DATA_WIDTH, 0.72F);
        builder.define(DATA_HEIGHT, 1.92F);
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        return EntityDimensions.scalable(entityData.get(DATA_WIDTH), entityData.get(DATA_HEIGHT));
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (DATA_WIDTH.equals(key) || DATA_HEIGHT.equals(key)) {
            refreshDimensions();
        }
    }

    private void updateSize(LivingEntity target) {
        float width = Math.max(0.2F, target.getBbWidth() + INFLATE);
        float height = Math.max(0.2F, target.getBbHeight() + INFLATE);
        entityData.set(DATA_WIDTH, width);
        entityData.set(DATA_HEIGHT, height);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) {
            return;
        }

        LivingEntity target = getTarget();
        if (target == null || !target.isAlive()) {
            discard();
            return;
        }

        lifeTicks++;
        if (lifeTicks > maxLifetimeTicks) {
            shatter();
            return;
        }

        updateSize(target);
        setPos(target.getX(), target.getY() - INFLATE * 0.5D, target.getZ());
        refreshDimensions();

        target.setDeltaMovement(0.0D, Math.min(0.0D, target.getDeltaMovement().y), 0.0D);
        target.hurtMarked = true;
        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 10, 6, false, false, false));
        if (target.getTicksFrozen() < 100) {
            target.setTicksFrozen(100);
        }

        AABB iceBox = getBoundingBox();
        for (LivingEntity other : level().getEntitiesOfClass(LivingEntity.class, iceBox.inflate(0.05D))) {
            if (other == target || !other.isAlive() || other.isSpectator()) {
                continue;
            }
            if (!other.getBoundingBox().intersects(iceBox)) {
                continue;
            }
            other.setTicksFrozen(Math.max(other.getTicksFrozen(), CONTACT_FREEZE_TICKS));
            other.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 1, false, false, true));
            if (tickCount % 8 == 0 && level() instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(ParticleTypes.SNOWFLAKE, other.getX(),
                        other.getY() + other.getBbHeight() * 0.6D, other.getZ(), 4, 0.2D, 0.2D, 0.2D, 0.02D);
            }
        }
    }

    public void applyFormingHit(LivingEntity victim, DamageSource source, float amount) {
        tryApplyFormingHit(victim, source, amount);
    }

    public boolean tryApplyFormingHit(LivingEntity victim, DamageSource source, float amount) {
        DamageSource previous = formingHit;
        formingHit = source;
        try {
            return victim.hurt(source, amount);
        } finally {
            formingHit = previous;
        }
    }

    public boolean isFormingHit(DamageSource source) {
        return source == formingHit;
    }

    public void shatter() {
        if (isRemoved()) {
            return;
        }

        if (level() instanceof ServerLevel serverLevel) {
            double x = getX();
            double y = getY() + getBbHeight() * 0.5D;
            double z = getZ();
            serverLevel.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.ICE.defaultBlockState()),
                    x, y, z, 28, getBbWidth() * 0.45D, getBbHeight() * 0.35D, getBbWidth() * 0.45D, 0.12D);
            serverLevel.sendParticles(ParticleTypes.SNOWFLAKE, x, y, z, 16,
                    getBbWidth() * 0.4D, getBbHeight() * 0.35D, getBbWidth() * 0.4D, 0.08D);
            serverLevel.playSound(null, x, y, z, SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 1.0F, 0.9F);
        }

        LivingEntity target = getTarget();
        if (target != null) {
            target.setTicksFrozen(0);
            target.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
        }
        discard();
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (level().isClientSide() || amount <= 0.0F || isRemoved()) {
            return false;
        }
        LivingEntity victim = getTarget();
        return victim != null && victim.hurt(source, amount);
    }

    @Override
    public boolean isPickable() {
        return true;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        if (tag.hasUUID("Target")) {
            targetUuid = tag.getUUID("Target");
        }
        lifeTicks = tag.getInt("LifeTicks");
        if (tag.contains("MaxLifetime")) {
            maxLifetimeTicks = Math.max(1, tag.getInt("MaxLifetime"));
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        if (targetUuid != null) {
            tag.putUUID("Target", targetUuid);
        }
        tag.putInt("LifeTicks", lifeTicks);
        tag.putInt("MaxLifetime", maxLifetimeTicks);
    }
}
