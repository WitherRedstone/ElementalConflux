package com.chinaex123.elemental_conflux.common.entity;

import com.chinaex123.elemental_conflux.api.ElementAuras;
import com.chinaex123.elemental_conflux.api.ElementDisplay;
import com.chinaex123.elemental_conflux.api.ElementalDamage;
import com.chinaex123.elemental_conflux.api.Elements;
import com.chinaex123.elemental_conflux.client.element.Element;
import com.chinaex123.elemental_conflux.common.attachment.DendroDamageTracker;
import com.chinaex123.elemental_conflux.common.init.ModAttachments;
import com.chinaex123.elemental_conflux.common.init.ModEntities;
import com.chinaex123.elemental_conflux.common.reaction.DendroCoreExplosionType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class DendroCoreEntity extends Entity {
    /** 默认自动爆炸时间：6 秒（120 tick） */
    public static final int AUTO_EXPLODE_TICKS = 120;
    /** 同一战斗区域内同时存在的草原核上限 */
    public static final int MAX_ACTIVE_CORES = 5;
    /** 草原核上限只统计生成点周围 32 格，避免远处玩家互相引爆。 */
    public static final double CORE_LIMIT_RANGE = 32.0D;
    /** 爆炸影响半径（格） */
    public static final double EXPLOSION_RADIUS = 2.5D;
    /** 同一目标受到绽放类伤害的限制窗口：0.5 秒（10 tick） */
    public static final int DAMAGE_WINDOW_TICKS = 10;
    /** 接触判定外扩 */
    private static final double CONTACT_INFLATE = 0.5D;

    private int age;
    private UUID homingTarget;
    private UUID triggerId;
    private int flightTicks;
    private static final double SEEK_RANGE = 12.0;
    private static final int MAX_FLIGHT = 20;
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

        if (homingTarget != null) {
            fly((ServerLevel) level());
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
            launch(electroSource);
            return true;
        }
        return false;
    }

    private void launch(@Nullable Entity source) {
        ServerLevel level = (ServerLevel) level();
        Entity creator = resolveOwner(level);
        LivingEntity best = null;
        double nearest = SEEK_RANGE * SEEK_RANGE;
        for (LivingEntity candidate : level.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(SEEK_RANGE))) {
            if (!candidate.isAlive() || candidate.isSpectator() || candidate == creator || candidate == source
                    || (source != null && source.isAlliedTo(candidate))
                    || (creator != null && creator.isAlliedTo(candidate))) continue;
            if (!(candidate instanceof Enemy) && !(source instanceof Enemy && candidate instanceof Player player
                    && !player.isCreative())) continue;
            double d = distanceToSqr(candidate);
            if (d < nearest && candidate.hasLineOfSight(this)) {
                nearest = d;
                best = candidate;
            }
        }
        if (best == null) {
            explode(DendroCoreExplosionType.HYPERBLOOM, source);
            return;
        }
        homingTarget = best.getUUID();
        triggerId = source == null ? null : source.getUUID();
    }

    private void fly(ServerLevel level) {
        Entity source = triggerId == null ? null : level.getEntity(triggerId);
        Entity target = level.getEntity(homingTarget);
        if (!(target instanceof LivingEntity living) || !living.isAlive() || living.isSpectator()
                || ++flightTicks > MAX_FLIGHT) {
            explode(DendroCoreExplosionType.HYPERBLOOM, source);
            return;
        }
        Vec3 start = getBoundingBox().getCenter();
        Vec3 delta = living.getBoundingBox().getCenter().subtract(start);
        boolean hit = delta.lengthSqr() <= 0.81;
        Vec3 step = hit ? delta : delta.normalize().scale(0.9).add(0, flightTicks <= 3 ? 0.32 : 0, 0);
        var clip = level.clip(new ClipContext(start, start.add(step), ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE, this));
        boolean blocked = clip.getType() != HitResult.Type.MISS;
        if (blocked) step = clip.getLocation().subtract(start);
        setPos(position().add(step));
        for (int i = 0; i < 3; i++) {
            Vec3 point = start.add(step.scale(i / 3.0));
            level.sendParticles(i == 0 ? ParticleTypes.ELECTRIC_SPARK : ParticleTypes.HAPPY_VILLAGER,
                    point.x, point.y, point.z, 1, 0.025, 0.025, 0.025, 0.005);
        }
        if (hit || blocked) explode(DendroCoreExplosionType.HYPERBLOOM, source);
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
        if (level().isClientSide() || isRemoved() || homingTarget != null) {
            return false;
        }
        if (element == Elements.pyro()) {
            explode(DendroCoreExplosionType.BURGEON, source);
            return true;
        }
        if (element == Elements.electro()) {
            launch(source);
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

        DendroCoreExplosionEntity.burst(serverLevel, center.x, center.y, center.z, type);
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

            ElementalDamage.hurtBloom(victim, type, effectiveSource);
        }
        if (displayTarget != null) {
            ElementDisplay.showReaction(displayTarget, type.getReaction());
        } else if (effectiveSource instanceof LivingEntity livingSource) {
            ElementDisplay.showReaction(livingSource, type.getReaction());
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (level().isClientSide() || isRemoved() || homingTarget != null) {
            return false;
        }
        Element element = ElementalDamage.getElement(source);
        return element != null && reactWithElement(element, source.getEntity());
    }

    @Override
    public boolean isPickable() {
        return homingTarget == null;
    }

    public static DendroCoreEntity spawn(ServerLevel level, double x, double y, double z) {
        return spawn(level, x, y, z, null);
    }

    public static DendroCoreEntity spawn(ServerLevel level, double x, double y, double z, @Nullable Entity creator) {
        List<DendroCoreEntity> active = getNearbyActive(level, new Vec3(x, y, z));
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

    private static List<DendroCoreEntity> getNearbyActive(ServerLevel level, Vec3 center) {
        AABB area = new AABB(center, center).inflate(CORE_LIMIT_RANGE);
        return new ArrayList<>(level.getEntitiesOfClass(DendroCoreEntity.class, area,
                core -> !core.isRemoved() && core.homingTarget == null
                        && core.position().distanceToSqr(center) <= CORE_LIMIT_RANGE * CORE_LIMIT_RANGE));
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        age = tag.getInt("Age");
        if (tag.hasUUID("HomingTarget")) homingTarget = tag.getUUID("HomingTarget");
        if (tag.hasUUID("TriggerId")) triggerId = tag.getUUID("TriggerId");
        flightTicks = tag.getInt("FlightTicks");
        if (tag.hasUUID("Owner")) {
            ownerUuid = tag.getUUID("Owner");
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("Age", age);
        if (homingTarget != null) tag.putUUID("HomingTarget", homingTarget);
        if (triggerId != null) tag.putUUID("TriggerId", triggerId);
        tag.putInt("FlightTicks", flightTicks);
        if (ownerUuid != null) {
            tag.putUUID("Owner", ownerUuid);
        }
    }
}
