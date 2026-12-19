package com.chinaex123.elemental_conflux.common.entity;

import com.chinaex123.elemental_conflux.api.ElementAuras;
import com.chinaex123.elemental_conflux.api.ElementDisplay;
import com.chinaex123.elemental_conflux.api.ElementalDamage;
import com.chinaex123.elemental_conflux.api.Elements;
import com.chinaex123.elemental_conflux.common.attachment.DendroDamageTracker;
import com.chinaex123.elemental_conflux.client.element.Element;
import com.chinaex123.elemental_conflux.common.init.ModAttachments;
import com.chinaex123.elemental_conflux.common.init.ModEntities;
import com.chinaex123.elemental_conflux.common.reaction.DendroCoreExplosionType;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class DendroCoreEntity extends Entity {
    /** 默认自动爆炸时间：6 秒（120 tick） */
    public static final int AUTO_EXPLODE_TICKS = 120;
    /** 场上同时存在的草原核上限 */
    public static final int MAX_ACTIVE_CORES = 5;
    /** 爆炸影响半径（格） */
    public static final double EXPLOSION_RADIUS = 2.5D;
    /** 同一目标受到绽放类伤害的限制窗口：0.5 秒（10 tick） */
    public static final int DAMAGE_WINDOW_TICKS = 10;
    /** 接触判定外扩 */
    private static final double CONTACT_INFLATE = 0.5D;

    private int age;
    @Nullable
    private Entity owner;
    @Nullable
    private UUID ownerUuid;

    public DendroCoreEntity(EntityType<? extends DendroCoreEntity> entityType, Level level) {
        super(entityType, level);
        this.noPhysics = true;
    }

    public DendroCoreEntity(Level level, double x, double y, double z) {
        this(ModEntities.DENDRO_CORE.get(), level);
        setPos(x, y, z);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    public int getAge() {
        return age;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) {
            return;
        }

        if (tryContactDetonation()) {
            return;
        }

        age++;
        if (age >= AUTO_EXPLODE_TICKS) {
            explode(DendroCoreExplosionType.BLOOM, null);
        }
    }

    private boolean tryContactDetonation() {
        if (touchesFireBlock()) {
            explode(DendroCoreExplosionType.BURGEON, null);
            return true;
        }

        LivingEntity electroSource = null;
        AABB contactArea = getBoundingBox().inflate(CONTACT_INFLATE, 0.2D, CONTACT_INFLATE);
        for (LivingEntity other : level().getEntitiesOfClass(LivingEntity.class, contactArea)) {
            if (!other.isAlive() || other.isSpectator()) {
                continue;
            }
            if (other.isOnFire() || ElementAuras.hasElement(other, Elements.pyro())) {
                explode(DendroCoreExplosionType.BURGEON, other);
                return true;
            }
            if (ElementAuras.hasElement(other, Elements.electro()) && electroSource == null) {
                electroSource = other;
            }
        }

        if (electroSource != null) {
            explode(DendroCoreExplosionType.HYPERBLOOM, electroSource);
            return true;
        }
        return false;
    }

    private boolean touchesFireBlock() {
        AABB box = getBoundingBox().inflate(0.08D);
        BlockPos min = BlockPos.containing(box.minX, box.minY, box.minZ);
        BlockPos max = BlockPos.containing(box.maxX, box.maxY, box.maxZ);
        for (BlockPos pos : BlockPos.betweenClosed(min, max)) {
            BlockState state = level().getBlockState(pos);
            if (state.is(Blocks.FIRE) || state.is(Blocks.SOUL_FIRE) || state.is(Blocks.LAVA)
                    || state.is(Blocks.CAMPFIRE) || state.is(Blocks.SOUL_CAMPFIRE)
                    || state.is(Blocks.MAGMA_BLOCK)) {
                return true;
            }
        }
        return false;
    }

    public boolean reactWithElement(Element element, @Nullable Entity source) {
        if (level().isClientSide() || isRemoved()) {
            return false;
        }
        if (element == Elements.pyro()) {
            explode(DendroCoreExplosionType.BURGEON, source);
            return true;
        }
        if (element == Elements.electro()) {
            explode(DendroCoreExplosionType.HYPERBLOOM, source);
            return true;
        }
        return false;
    }

    public void explode(DendroCoreExplosionType type, @Nullable Entity source) {
        if (!(level() instanceof ServerLevel serverLevel) || isRemoved()) {
            return;
        }

        Vec3 center = new Vec3(getX(), getY() + getBbHeight() * 0.5D, getZ());
        discard();

        Entity effectiveSource = source;
        if (effectiveSource == null) {
            effectiveSource = resolveOwner(serverLevel);
        }

        serverLevel.addFreshEntity(new DendroCoreExplosionEntity(serverLevel, center.x, center.y, center.z,
                (float) type.getExplosionRadius(), type.getColor()));
        serverLevel.playSound(null, center.x, center.y, center.z,
                SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 0.9F, type.getSoundPitch());

        double radius = type.getExplosionRadius();
        double radiusSq = radius * radius;
        AABB area = new AABB(center, center).inflate(radius);
        LivingEntity displayTarget = null;
        for (LivingEntity victim : serverLevel.getEntitiesOfClass(LivingEntity.class, area)) {
            if (!victim.isAlive() || victim.isSpectator()) {
                continue;
            }
            Vec3 victimCenter = victim.position().add(0.0D, victim.getBbHeight() * 0.5D, 0.0D);
            if (victimCenter.distanceToSqr(center) > radiusSq) {
                continue;
            }
            if (displayTarget == null) {
                displayTarget = victim;
            }

            DendroDamageTracker tracker = victim.getData(ModAttachments.DENDRO_DAMAGE_TRACKER);
            if (!tracker.tryAccept(serverLevel.getGameTime(), DAMAGE_WINDOW_TICKS)) {
                continue;
            }

            ElementalDamage.hurtBloom(victim, type, type.getBaseDamage(), effectiveSource);
        }
        if (displayTarget != null) {
            ElementDisplay.showReaction(displayTarget, type.getReaction());
        } else if (effectiveSource instanceof LivingEntity livingSource) {
            ElementDisplay.showReaction(livingSource, type.getReaction());
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (level().isClientSide() || isRemoved()) {
            return false;
        }
        Element element = ElementalDamage.getElement(source);
        return element != null && reactWithElement(element, source.getEntity());
    }

    @Override
    public boolean isPickable() {
        return true;
    }

    public static DendroCoreEntity spawn(ServerLevel level, double x, double y, double z) {
        return spawn(level, x, y, z, null);
    }

    public static DendroCoreEntity spawn(ServerLevel level, double x, double y, double z, @Nullable Entity creator) {
        List<DendroCoreEntity> active = getAllActive(level);
        while (active.size() >= MAX_ACTIVE_CORES) {
            DendroCoreEntity oldest = null;
            for (DendroCoreEntity core : active) {
                if (oldest == null || core.age > oldest.age
                        || (core.age == oldest.age && core.getId() < oldest.getId())) {
                    oldest = core;
                }
            }
            if (oldest == null) {
                break;
            }
            active.remove(oldest);
            oldest.explode(DendroCoreExplosionType.BLOOM, null);
        }

        DendroCoreEntity core = new DendroCoreEntity(level, x, y, z);
        if (creator != null) {
            core.owner = creator;
            core.ownerUuid = creator.getUUID();
        }
        level.addFreshEntity(core);
        return core;
    }

    @Nullable
    private Entity resolveOwner(ServerLevel serverLevel) {
        if (owner != null && !owner.isRemoved()) {
            return owner;
        }
        if (ownerUuid == null) {
            return null;
        }
        Entity entity = serverLevel.getEntity(ownerUuid);
        if (entity == null) {
            entity = serverLevel.getServer().getPlayerList().getPlayer(ownerUuid);
        }
        if (entity != null) {
            owner = entity;
        }
        return entity;
    }

    private static List<DendroCoreEntity> getAllActive(ServerLevel level) {
        List<DendroCoreEntity> result = new ArrayList<>();
        for (Entity entity : level.getAllEntities()) {
            if (entity instanceof DendroCoreEntity core && !core.isRemoved()) {
                result.add(core);
            }
        }
        return result;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        age = tag.getInt("Age");
        if (tag.hasUUID("Owner")) {
            ownerUuid = tag.getUUID("Owner");
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("Age", age);
        if (ownerUuid != null) {
            tag.putUUID("Owner", ownerUuid);
        }
    }
}
