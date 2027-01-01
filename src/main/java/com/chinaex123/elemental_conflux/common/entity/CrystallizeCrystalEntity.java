package com.chinaex123.elemental_conflux.common.entity;

import com.chinaex123.elemental_conflux.api.ElementShields;
import com.chinaex123.elemental_conflux.api.Elements;
import com.chinaex123.elemental_conflux.client.element.Element;
import com.chinaex123.elemental_conflux.common.init.ModEntities;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;

public final class CrystallizeCrystalEntity extends Entity {
    private static final EntityDataAccessor<String> DATA_ELEMENT =
            SynchedEntityData.defineId(CrystallizeCrystalEntity.class, EntityDataSerializers.STRING);
    private static final int PICKUP_DELAY = 8;
    private static final int LIFETIME_TICKS = 340;

    private int age;
    private float shieldAmount = ElementShields.DEFAULT_AMOUNT;

    public void setShieldAmount(float amount) {
        shieldAmount = Math.max(0.0F, amount);
    }

    public CrystallizeCrystalEntity(EntityType<? extends CrystallizeCrystalEntity> entityType, Level level) {
        super(entityType, level);
        this.noPhysics = true;
    }

    public CrystallizeCrystalEntity(Level level, Element element, double x, double y, double z) {
        this(ModEntities.CRYSTALLIZE_CRYSTAL.get(), level);
        setElement(element);
        setPos(x, y, z);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_ELEMENT, "");
    }

    public void setElement(Element element) {
        ResourceLocation id = Elements.getId(element);
        if (id != null) {
            entityData.set(DATA_ELEMENT, id.toString());
        }
    }

    @Nullable
    public Element getElement() {
        String value = entityData.get(DATA_ELEMENT);
        if (value.isEmpty()) {
            return null;
        }
        ResourceLocation id = ResourceLocation.tryParse(value);
        return id == null ? null : Elements.get(id);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) {
            return;
        }

        age++;
        if (age >= LIFETIME_TICKS) {
            discard();
            return;
        }

        Element element = getElement();
        if (element == null) {
            discard();
            return;
        }

        if (age >= PICKUP_DELAY) {
            for (Player player : level().getEntitiesOfClass(Player.class, getBoundingBox().inflate(0.65D, 0.8D, 0.65D))) {
                if (!player.isAlive() || player.isSpectator()) {
                    continue;
                }
                if (ElementShields.grant(player, element, shieldAmount, ElementShields.DEFAULT_DURATION_TICKS)) {
                    playPickupSound(player);
                    discard();
                    return;
                }
            }
        }
    }

    private void playPickupSound(Player player) {
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.8F, 1.4F);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        age = tag.getInt("Age");
        shieldAmount = tag.contains("ShieldAmount") ? Math.max(0.0F, tag.getFloat("ShieldAmount"))
                : ElementShields.DEFAULT_AMOUNT;
        if (tag.contains("Element")) {
            entityData.set(DATA_ELEMENT, tag.getString("Element"));
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("Age", age);
        tag.putFloat("ShieldAmount", shieldAmount);
        tag.putString("Element", entityData.get(DATA_ELEMENT));
    }
}
