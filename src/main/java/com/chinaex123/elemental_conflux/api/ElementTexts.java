package com.chinaex123.elemental_conflux.api;

import com.chinaex123.elemental_conflux.client.element.Element;
import com.chinaex123.elemental_conflux.common.reaction.ElementReaction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.util.Locale;

public final class ElementTexts {
    public static final String DAMAGE_KEY = "elemental_conflux.text.damage";
    public static final String WET_KEY = "elemental_conflux.text.wet";

    public static Component damage(float amount) {
        return Component.translatable(DAMAGE_KEY, formatAmount(amount));
    }

    public static Component wet() {
        return Component.translatable(WET_KEY);
    }

    public static Component reactionName(ElementReaction reaction) {
        return Component.translatable(reaction.getTranslationKey());
    }

    public static Component elementName(Element element) {
        ResourceLocation key = Elements.getId(element);
        if (key == null) {
            return Component.empty();
        }
        return Component.translatable("element." + key.getNamespace() + "." + key.getPath());
    }

    public static String formatAmount(float amount) {
        float rounded = Math.round(amount * 10.0F) / 10.0F;
        if (rounded <= 0.0F && amount > 0.0F) {
            rounded = 0.1F;
        }
        if (rounded == Math.round(rounded)) {
            return Integer.toString(Math.round(rounded));
        }
        return String.format(Locale.ROOT, "%.1f", rounded);
    }
}
