package com.chinaex123.elemental_conflux.api;

import com.chinaex123.elemental_conflux.common.attachment.ElementShield;
import com.chinaex123.elemental_conflux.client.element.Element;
import com.chinaex123.elemental_conflux.common.init.ModAttachments;
import net.minecraft.world.entity.LivingEntity;

import javax.annotation.Nullable;

public final class ElementShields {

    /** 默认护盾量 */
    public static final float DEFAULT_AMOUNT = 30.0F;
    /** 默认护盾持续时间（15 秒） */
    public static final int DEFAULT_DURATION_TICKS = 300;
    /** 同元素伤害的吸收效率倍率 */
    public static final double MATCHING_ELEMENT_EFFICIENCY = 2.5D;

    public static boolean grant(LivingEntity entity, Element element) {
        return grant(entity, element, DEFAULT_AMOUNT, DEFAULT_DURATION_TICKS);
    }

    public static boolean grant(LivingEntity entity, Element element, float amount, int durationTicks) {
        if (entity.level().isClientSide() || amount <= 0.0F || durationTicks <= 0) {
            return false;
        }

        double shieldStrength = Math.max(0.0D, ElementalStats.getShieldStrength(entity));
        double strengthMultiplier = 1.0D + shieldStrength;
        float finalAmount = (float) (amount * strengthMultiplier);
        int finalDurationTicks = Math.max(1, (int) Math.round(durationTicks * strengthMultiplier));

        ElementShield shield = entity.getData(ModAttachments.ELEMENT_SHIELD);
        shield.set(element, finalAmount, finalDurationTicks);
        entity.syncData(ModAttachments.ELEMENT_SHIELD);
        return true;
    }

    @Nullable
    public static Element getElement(LivingEntity entity) {
        ElementShield shield = entity.getExistingDataOrNull(ModAttachments.ELEMENT_SHIELD);
        return shield != null && shield.isActive() ? shield.getElement() : null;
    }

    public static boolean hasShield(LivingEntity entity) {
        return getElement(entity) != null;
    }

    public static float getAmount(LivingEntity entity) {
        ElementShield shield = entity.getExistingDataOrNull(ModAttachments.ELEMENT_SHIELD);
        return shield != null && shield.isActive() ? shield.getAmount() : 0.0F;
    }

    public static int getRemainingTicks(LivingEntity entity) {
        ElementShield shield = entity.getExistingDataOrNull(ModAttachments.ELEMENT_SHIELD);
        return shield != null && shield.isActive() ? shield.getRemainingTicks() : 0;
    }

    public static void clear(LivingEntity entity) {
        if (entity.level().isClientSide()) {
            return;
        }
        ElementShield shield = entity.getExistingDataOrNull(ModAttachments.ELEMENT_SHIELD);
        if (shield != null && shield.isActive()) {
            shield.clear();
            entity.syncData(ModAttachments.ELEMENT_SHIELD);
        }
    }
}
