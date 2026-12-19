package com.chinaex123.elemental_conflux.client;

import com.chinaex123.elemental_conflux.ElementalConflux;
import com.chinaex123.elemental_conflux.api.ElementColors;
import com.chinaex123.elemental_conflux.common.attachment.LunarBloomDew;
import com.chinaex123.elemental_conflux.common.init.ModAttachments;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

@EventBusSubscriber(modid = ElementalConflux.MODID, value = Dist.CLIENT)
public final class LunarHud {
    private static final int HUD_X = 10;
    private static final int HUD_Y = 10;

    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null || minecraft.level == null) {
            return;
        }
        LunarBloomDew dew = player.getExistingDataOrNull(ModAttachments.LUNAR_BLOOM_DEW);
        if (dew == null || (!dew.isActive() && dew.getDew() == 0)) {
            return;
        }
        Component text = Component.translatable("message.elemental_conflux.dew_hud",
                dew.getDew(), LunarBloomDew.MAX_DEW);
        event.getGuiGraphics().drawString(minecraft.font, text, HUD_X, HUD_Y, ElementColors.DENDRO);
    }
}
