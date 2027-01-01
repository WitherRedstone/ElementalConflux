package com.chinaex123.elemental_conflux.common.init;

import com.chinaex123.elemental_conflux.ElementalConflux;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;

public interface ModAttributes {
    DeferredRegister<Attribute> ATTRIBUTES = DeferredRegister.create(Registries.ATTRIBUTE, ElementalConflux.MODID);

    // ===== 基础面板 =====
    /** 生命值上限：纯数值，默认 20 */
    DeferredHolder<Attribute, Attribute> MAX_HP = stat("max_hp", 20.0D, 1.0D, 1_000_000.0D);
    /** 攻击力：支持数值 + 百分比，默认 1 */
    DeferredHolder<Attribute, Attribute> ATK = stat("atk", 1.0D, 0.0D, 1_000_000.0D);
    /** 防御力：支持数值 + 百分比，默认 0 */
    DeferredHolder<Attribute, Attribute> DEF = stat("def", 0.0D, 0.0D, 1_000_000.0D);
    /** 元素精通：纯数值，默认 0，参与绽放类公式 EM 项 */
    DeferredHolder<Attribute, Attribute> ELEMENTAL_MASTERY = stat("elemental_mastery", 0.0D, 0.0D, 10_000.0D);
    /** 暴击率：百分比，默认 5% */
    DeferredHolder<Attribute, Attribute> CRIT_RATE = stat("crit_rate", 0.05D, 0.0D, 10.0D);
    /** 暴击伤害：百分比，默认 50% */
    DeferredHolder<Attribute, Attribute> CRIT_DMG = stat("crit_dmg", 0.5D, 0.0D, 100.0D);
    /** 元素充能效率：百分比，默认 100%（暂未接入玩法） */
    DeferredHolder<Attribute, Attribute> ENERGY_RECHARGE = stat("energy_recharge", 1.0D, 0.0D, 100.0D);
    /** 治疗加成：百分比，默认 0% */
    DeferredHolder<Attribute, Attribute> HEALING_BONUS = stat("healing_bonus", 0.0D, -1.0D, 100.0D);
    /** 受治疗加成：百分比，默认 0% */
    DeferredHolder<Attribute, Attribute> INCOMING_HEALING_BONUS = stat("incoming_healing_bonus", 0.0D, -1.0D, 100.0D);
    /** 冷却缩减：百分比，默认 0%（暂未接入玩法） */
    DeferredHolder<Attribute, Attribute> COOLDOWN_REDUCTION = stat("cooldown_reduction", 0.0D, 0.0D, 1.0D);
    /** 护盾强效：百分比，默认 0%，提高护盾厚度，不延长持续时间 */
    DeferredHolder<Attribute, Attribute> SHIELD_STRENGTH = stat("shield_strength", 0.0D, 0.0D, 100.0D);

    // ===== 伤害加成 =====
    /** 伤害加成（通用）：百分比，默认 0% */
    DeferredHolder<Attribute, Attribute> DMG_BONUS = stat("dmg_bonus", 0.0D, -1.0D, 100.0D);
    DeferredHolder<Attribute, Attribute> PYRO_DMG_BONUS = stat("pyro_dmg_bonus", 0.0D, -1.0D, 100.0D);
    DeferredHolder<Attribute, Attribute> HYDRO_DMG_BONUS = stat("hydro_dmg_bonus", 0.0D, -1.0D, 100.0D);
    DeferredHolder<Attribute, Attribute> ANEMO_DMG_BONUS = stat("anemo_dmg_bonus", 0.0D, -1.0D, 100.0D);
    DeferredHolder<Attribute, Attribute> ELECTRO_DMG_BONUS = stat("electro_dmg_bonus", 0.0D, -1.0D, 100.0D);
    DeferredHolder<Attribute, Attribute> DENDRO_DMG_BONUS = stat("dendro_dmg_bonus", 0.0D, -1.0D, 100.0D);
    DeferredHolder<Attribute, Attribute> CRYO_DMG_BONUS = stat("cryo_dmg_bonus", 0.0D, -1.0D, 100.0D);
    DeferredHolder<Attribute, Attribute> GEO_DMG_BONUS = stat("geo_dmg_bonus", 0.0D, -1.0D, 100.0D);
    /** 物理伤害加成：百分比，默认 0%，对应没有元素的普通攻击 */
    DeferredHolder<Attribute, Attribute> PHYSICAL_DMG_BONUS = stat("physical_dmg_bonus", 0.0D, -1.0D, 100.0D);

    // ===== 抗性与防御 =====
    /** 元素抗性（通用）：百分比，默认 0% */
    DeferredHolder<Attribute, Attribute> ELEMENTAL_RES = stat("elemental_res", 0.0D, -10.0D, 10.0D);
    /** 物理抗性：百分比，默认 0% */
    DeferredHolder<Attribute, Attribute> PHYSICAL_RES = stat("physical_res", 0.0D, -10.0D, 10.0D);
    DeferredHolder<Attribute, Attribute> PYRO_RES = stat("pyro_res", 0.0D, -10.0D, 10.0D);
    DeferredHolder<Attribute, Attribute> HYDRO_RES = stat("hydro_res", 0.0D, -10.0D, 10.0D);
    DeferredHolder<Attribute, Attribute> ANEMO_RES = stat("anemo_res", 0.0D, -10.0D, 10.0D);
    DeferredHolder<Attribute, Attribute> ELECTRO_RES = stat("electro_res", 0.0D, -10.0D, 10.0D);
    DeferredHolder<Attribute, Attribute> DENDRO_RES = stat("dendro_res", 0.0D, -10.0D, 10.0D);
    DeferredHolder<Attribute, Attribute> CRYO_RES = stat("cryo_res", 0.0D, -10.0D, 10.0D);
    DeferredHolder<Attribute, Attribute> GEO_RES = stat("geo_res", 0.0D, -10.0D, 10.0D);
    /** 抗性降低：百分比，默认 0%，后续抗性公式使用 */
    DeferredHolder<Attribute, Attribute> RES_REDUCTION = stat("res_reduction", 0.0D, -10.0D, 10.0D);
    /** 防御力倍率：倍率数值，默认 1.0（无减免） */
    DeferredHolder<Attribute, Attribute> DEF_MULTIPLIER = stat("def_multiplier", 1.0D, 0.0D, 1000.0D);

    // ===== 月曜反应 =====
    /** 基础伤害提升：百分比，默认 0% */
    DeferredHolder<Attribute, Attribute> BASE_DMG_BONUS = stat("base_dmg_bonus", 0.0D, -1.0D, 100.0D);
    /** 附加伤害：固定数值，默认 0 */
    DeferredHolder<Attribute, Attribute> ADDITIONAL_DAMAGE = stat("additional_damage", 0.0D, 0.0D, 1_000_000.0D);
    /** 月曜反应伤害提升（曜升区）：百分比，默认 0% */
    DeferredHolder<Attribute, Attribute> LUNAR_DMG_BONUS = stat("lunar_dmg_bonus", 0.0D, -1.0D, 100.0D);
    /** 月感电反应伤害提升：百分比，默认 0% */
    DeferredHolder<Attribute, Attribute> LUNAR_CHARGED_DMG_BONUS = stat("lunar_charged_dmg_bonus", 0.0D, -1.0D, 100.0D);
    /** 月绽放反应伤害提升：百分比，默认 0% */
    DeferredHolder<Attribute, Attribute> LUNAR_BLOOM_DMG_BONUS = stat("lunar_bloom_dmg_bonus", 0.0D, -1.0D, 100.0D);
    /** 月结晶反应伤害提升：百分比，默认 0% */
    DeferredHolder<Attribute, Attribute> LUNAR_CRYSTALLIZE_DMG_BONUS = stat("lunar_crystallize_dmg_bonus", 0.0D, -1.0D, 100.0D);

    // ===== 星烁反应 =====
    /** 星烁反应基础伤害提升（加伤区）：百分比，默认 0% */
    DeferredHolder<Attribute, Attribute> STELLAR_BASE_DMG_BONUS = stat("stellar_base_dmg_bonus", 0.0D, -1.0D, 100.0D);
    /** 星烁反应提升（增伤区）：百分比，默认 0% */
    DeferredHolder<Attribute, Attribute> STELLAR_REACTION_BONUS = stat("stellar_reaction_bonus", 0.0D, -1.0D, 100.0D);
    /** 星烁反应伤害提升（曜升区）：百分比，默认 0% */
    DeferredHolder<Attribute, Attribute> STELLAR_DMG_BONUS = stat("stellar_dmg_bonus", 0.0D, -1.0D, 100.0D);

    // ===== 反应增伤 =====
    /** 剧变反应增伤：百分比，默认 0%，直接加入绽放类公式增伤项 */
    DeferredHolder<Attribute, Attribute> TRANSFORMATIVE_REACTION_BONUS = stat("transformative_reaction_bonus",
            0.0D, -1.0D, 100.0D);

    List<DeferredHolder<Attribute, Attribute>> ALL = List.of(
            MAX_HP, ATK, DEF, ELEMENTAL_MASTERY, CRIT_RATE, CRIT_DMG, ENERGY_RECHARGE,
            HEALING_BONUS, INCOMING_HEALING_BONUS, COOLDOWN_REDUCTION, SHIELD_STRENGTH,
            DMG_BONUS, PYRO_DMG_BONUS, HYDRO_DMG_BONUS, ANEMO_DMG_BONUS, ELECTRO_DMG_BONUS,
            DENDRO_DMG_BONUS, CRYO_DMG_BONUS, GEO_DMG_BONUS, PHYSICAL_DMG_BONUS,
            ELEMENTAL_RES, PHYSICAL_RES, PYRO_RES, HYDRO_RES, ANEMO_RES, ELECTRO_RES,
            DENDRO_RES, CRYO_RES, GEO_RES, RES_REDUCTION, DEF_MULTIPLIER,
            BASE_DMG_BONUS, ADDITIONAL_DAMAGE, LUNAR_DMG_BONUS, LUNAR_CHARGED_DMG_BONUS,
            LUNAR_BLOOM_DMG_BONUS, LUNAR_CRYSTALLIZE_DMG_BONUS,
            STELLAR_BASE_DMG_BONUS, STELLAR_REACTION_BONUS, STELLAR_DMG_BONUS,
            TRANSFORMATIVE_REACTION_BONUS);

    private static DeferredHolder<Attribute, Attribute> stat(String id, double defaultValue, double minValue, double maxValue) {
        return ATTRIBUTES.register(id, () -> new RangedAttribute(
                "attribute.elemental_conflux." + id, defaultValue, minValue, maxValue).setSyncable(true));
    }

    static void register(IEventBus modEventBus) {
        ATTRIBUTES.register(modEventBus);
        modEventBus.addListener(ModAttributes::onEntityAttributeModification);
    }

    static void onEntityAttributeModification(EntityAttributeModificationEvent event) {
        for (EntityType<? extends LivingEntity> type : event.getTypes()) {
            addAll(event, type);
        }
        addAll(event, EntityType.PLAYER);
    }

    private static void addAll(EntityAttributeModificationEvent event, EntityType<? extends LivingEntity> type) {
        for (Holder<Attribute> attribute : ALL) {
            if (!event.has(type, attribute)) {
                event.add(type, attribute);
            }
        }
    }
}
