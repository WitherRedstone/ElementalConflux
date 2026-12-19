package com.chinaex123.elemental_conflux.common.attachment;

import com.chinaex123.elemental_conflux.api.ElementShields;
import com.chinaex123.elemental_conflux.client.element.Element;
import com.chinaex123.elemental_conflux.common.init.ElementRegistry;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.common.util.INBTSerializable;

import javax.annotation.Nullable;
import java.util.Objects;

public final class ElementShield implements INBTSerializable<CompoundTag> {
    private static final String TAG_ELEMENT = "element";
    private static final String TAG_AMOUNT = "amount";
    private static final String TAG_REMAINING_TICKS = "remaining_ticks";

    @Nullable
    private Element element;
    private float amount;
    private int remainingTicks;

    public ElementShield() {
    }

    public ElementShield(@Nullable Element element, float amount, int remainingTicks) {
        this.element = element;
        this.amount = element == null ? 0.0F : Math.max(0.0F, amount);
        this.remainingTicks = element == null ? 0 : Math.max(0, remainingTicks);
    }

    @Nullable
    public Element getElement() {
        return element;
    }

    public float getAmount() {
        return element == null ? 0.0F : amount;
    }

    public int getRemainingTicks() {
        return element == null ? 0 : remainingTicks;
    }

    public boolean isActive() {
        return element != null && amount > 0.0F && remainingTicks > 0;
    }

    public void set(Element element, float amount, int remainingTicks) {
        this.element = Objects.requireNonNull(element, "element");
        this.amount = Math.max(0.0F, amount);
        this.remainingTicks = Math.max(1, remainingTicks);
    }

    public void clear() {
        this.element = null;
        this.amount = 0.0F;
        this.remainingTicks = 0;
    }

    public boolean tick() {
        if (!isActive()) {
            clear();
            return false;
        }
        remainingTicks--;
        if (remainingTicks <= 0) {
            clear();
            return false;
        }
        return true;
    }

    public float absorb(float damage, @Nullable Element damageElement) {
        if (!isActive() || damage <= 0.0F) {
            return damage;
        }

        double efficiency = damageElement != null && damageElement == element
                ? ElementShields.MATCHING_ELEMENT_EFFICIENCY : 1.0D;
        double cost = damage / efficiency;
        if (amount >= cost) {
            amount -= (float) cost;
            if (amount <= 0.0001F) {
                clear();
            }
            return 0.0F;
        }

        float absorbedDamage = (float) (amount * efficiency);
        clear();
        return Math.max(0.0F, damage - absorbedDamage);
    }

    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider provider) {
        CompoundTag tag = new CompoundTag();
        if (element == null) {
            return tag;
        }
        ResourceLocation key = ElementRegistry.REGISTRY.getKey(element);
        if (key != null) {
            tag.putString(TAG_ELEMENT, key.toString());
            tag.putFloat(TAG_AMOUNT, amount);
            tag.putInt(TAG_REMAINING_TICKS, remainingTicks);
        }
        return tag;
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag tag) {
        clear();
        if (!tag.contains(TAG_ELEMENT, Tag.TAG_STRING)) {
            return;
        }
        ResourceLocation key = ResourceLocation.tryParse(tag.getString(TAG_ELEMENT));
        Element loaded = key == null ? null : ElementRegistry.REGISTRY.get(key);
        if (loaded != null) {
            element = loaded;
            amount = Math.max(0.0F, tag.getFloat(TAG_AMOUNT));
            remainingTicks = Math.max(0, tag.getInt(TAG_REMAINING_TICKS));
        }
    }
}
