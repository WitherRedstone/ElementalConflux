package com.chinaex123.elemental_conflux.client;

import com.chinaex123.elemental_conflux.ElementalConflux;
import com.chinaex123.elemental_conflux.api.ElementColors;
import com.chinaex123.elemental_conflux.api.ElementTexts;
import com.chinaex123.elemental_conflux.common.attachment.ElementShield;
import com.chinaex123.elemental_conflux.common.attachment.LunarBloomDew;
import com.chinaex123.elemental_conflux.common.attachment.StellarRadiance;
import com.chinaex123.elemental_conflux.common.init.ModAttachments;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

@EventBusSubscriber(modid = ElementalConflux.MODID, value = Dist.CLIENT)
public final class LunarHud {
    private static final double RELATIVE_X = 0.015D;
    private static final double RELATIVE_Y = 0.78D;
    private static final int SPACING = 2;
    private static final int PADDING_HORIZONTAL = 3;
    private static final int PADDING_VERTICAL = 2;
    private static final int ACCENT_WIDTH = 2;
    private static final int BACKGROUND_COLOR = 0x88000000;
    private static final int RADIANCE_COLOR = 0xC4AEFF;

    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null || minecraft.level == null || minecraft.options.hideGui) {
            return;
        }
        LunarBloomDew dew = player.getExistingDataOrNull(ModAttachments.LUNAR_BLOOM_DEW);
        Component dewText = null;
        if (dew != null && (dew.isActive() || dew.getDew() > 0 || dew.isBloomPrepared())) {
            dewText = Component.translatable(dew.isBloomPrepared()
                            ? "message.elemental_conflux.dew_hud_prepared" : "message.elemental_conflux.dew_hud",
                    dew.getDew(), LunarBloomDew.MAX_DEW);
        }
        StellarRadiance radiance = player.getExistingDataOrNull(ModAttachments.STELLAR_RADIANCE);
        Component radianceText = null;
        if (radiance != null && radiance.isActive()) {
            String reactionKey = radiance.getMode() == StellarRadiance.MODE_SWIRL
                    ? "reaction.elemental_conflux.stellar_swirl" : "reaction.elemental_conflux.stellar_conduct";
            int seconds = (radiance.getRemainingTicks() + 19) / 20;
            radianceText = Component.translatable("message.elemental_conflux.radiance_hud",
                    Component.translatable(reactionKey), seconds);
        }
        ElementShield shield = player.getExistingDataOrNull(ModAttachments.ELEMENT_SHIELD);
        Component shieldText = null;
        if (shield != null && shield.isActive() && shield.getElement() != null) {
            shieldText = Component.translatable("message.elemental_conflux.shield_hud",
                    ElementTexts.elementName(shield.getElement()), Math.ceilDiv(shield.getRemainingTicks(), 20));
        }
        if (dewText == null && radianceText == null && shieldText == null) return;

        var graphics = event.getGuiGraphics();
        var font = minecraft.font;
        int screenWidth = minecraft.getWindow().getGuiScaledWidth();
        int screenHeight = minecraft.getWindow().getGuiScaledHeight();
        int rows = (dewText != null ? 1 : 0) + (radianceText != null ? 1 : 0) + (shieldText != null ? 1 : 0);
        int textWidth = Math.max(dewText == null ? 0 : font.width(dewText),
                radianceText == null ? 0 : font.width(radianceText));
        textWidth = Math.max(textWidth, shieldText == null ? 0 : font.width(shieldText));
        int width = ACCENT_WIDTH + PADDING_HORIZONTAL * 2 + textWidth;
        int rowHeight = font.lineHeight + PADDING_VERTICAL * 2;
        int height = rows * rowHeight + (rows - 1) * SPACING;
        int x = Math.clamp((int) (screenWidth * RELATIVE_X), 0, Math.max(0, screenWidth - width));
        int y = Math.clamp((int) (screenHeight * RELATIVE_Y) + SPACING, 0, Math.max(0, screenHeight - height));
        if (dewText != null) {
            drawPanel(graphics, font, dewText, x, y, ElementColors.DENDRO);
            y += rowHeight + SPACING;
        }
        if (radianceText != null) {
            drawPanel(graphics, font, radianceText, x, y, RADIANCE_COLOR);
            y += rowHeight + SPACING;
        }
        if (shieldText != null) {
            drawPanel(graphics, font, shieldText, x, y, ElementColors.get(shield.getElement()));
        }
    }

    private static void drawPanel(GuiGraphics graphics, Font font, Component text, int x, int y, int tint) {
        int width = ACCENT_WIDTH + PADDING_HORIZONTAL * 2 + font.width(text);
        int height = font.lineHeight + PADDING_VERTICAL * 2;
        int color = 0xFF000000 | tint;
        graphics.fill(x, y, x + width, y + height, BACKGROUND_COLOR);
        graphics.fill(x, y, x + ACCENT_WIDTH, y + height, color);
        graphics.drawString(font, text, x + ACCENT_WIDTH + PADDING_HORIZONTAL,
                y + PADDING_VERTICAL, color, true);
    }
}
