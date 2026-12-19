package com.chinaex123.elemental_conflux.api;

import com.chinaex123.elemental_conflux.client.element.Element;
import com.chinaex123.elemental_conflux.common.network.*;
import com.chinaex123.elemental_conflux.common.network.LunarStatusTextPayload.LunarStatusTextType;
import com.chinaex123.elemental_conflux.common.reaction.ElementReaction;
import net.minecraft.world.entity.LivingEntity;

public final class ElementDisplay {

    public static void showElement(LivingEntity target, Element element) {
        if (element == Elements.hydro()) {
            ElementFloatingTextPayload.sendWet(target);
            return;
        }
        showFloatingText(target, element, ElementAuras.DEFAULT_APPLICATION_AMOUNT);
    }

    public static void showDamage(LivingEntity target, Element element, float amount) {
        showFloatingText(target, element, amount);
    }

    public static void showFloatingText(LivingEntity target, Element element, float amount) {
        ElementFloatingTextPayload.send(target, element, amount);
    }

    public static void showReaction(LivingEntity target, ElementReaction reaction) {
        if (reaction.isLunar()) {
            LunarFloatingTextPayload.sendReaction(target, reaction);
            return;
        }
        if (reaction.isStellar()) {
            StellarFloatingTextPayload.sendReaction(target, reaction, stellarTopColor(), stellarBottomColor(reaction));
            return;
        }
        ReactionFloatingTextPayload.send(target, reaction);
    }

    public static void showLunarReaction(LivingEntity target, ElementReaction reaction) {
        LunarFloatingTextPayload.sendReaction(target, reaction);
    }

    public static void showLunarDamage(LivingEntity target, ElementReaction reaction, float amount) {
        LunarFloatingTextPayload.sendDamage(target, reaction, amount);
    }

    public static void showStellarDamage(LivingEntity target, ElementReaction reaction, float amount) {
        StellarFloatingTextPayload.sendDamage(target, reaction, amount, stellarTopColor(), stellarBottomColor(reaction));
    }

    public static void showDewStart(LivingEntity target) {
        LunarStatusTextPayload.send(target, LunarStatusTextType.DEW_START);
    }

    public static void showDewGain(LivingEntity target) {
        LunarStatusTextPayload.send(target, LunarStatusTextType.DEW_GAIN);
    }

    public static void showResonance(LivingEntity target) {
        LunarStatusTextPayload.send(target, LunarStatusTextType.RESONANCE);
    }

    private static int stellarTopColor() {
        return ElementColors.CRYO;
    }

    private static int stellarBottomColor(ElementReaction reaction) {
        return reaction == ElementReaction.STELLAR_CONDUCT ? ElementColors.ELECTRO : ElementColors.ANEMO;
    }
}
