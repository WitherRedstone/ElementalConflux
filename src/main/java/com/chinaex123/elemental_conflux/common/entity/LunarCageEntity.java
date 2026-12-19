package com.chinaex123.elemental_conflux.common.entity;

import com.chinaex123.elemental_conflux.common.init.ModEntities;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

public final class LunarCageEntity extends Entity {
    public static final int LIFETIME_TICKS = 180;

    private int remainingTicks = LIFETIME_TICKS;

    public LunarCageEntity(EntityType<? extends LunarCageEntity> entityType, Level level) {
        super(entityType, level);
        this.noPhysics = true;
    }

    public LunarCageEntity(Level level, double x, double y, double z) {
        this(ModEntities.LUNAR_CAGE.get(), level);
        setPos(x, y, z);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    public void refreshLifetime() {
        remainingTicks = LIFETIME_TICKS;
    }

    public int getRemainingTicks() {
        return remainingTicks;
    }

    public void playResonanceEffects(ServerLevel level, LivingEntity target) {
        level.playSound(null, target.getX(), target.getY() + target.getBbHeight() * 0.5D, target.getZ(),
                SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.7F, 1.35F);
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel)) {
            return;
        }
        remainingTicks--;
        if (remainingTicks <= 0) {
            discard();
        }
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        remainingTicks = tag.getInt("RemainingTicks");
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("RemainingTicks", remainingTicks);
    }
}
