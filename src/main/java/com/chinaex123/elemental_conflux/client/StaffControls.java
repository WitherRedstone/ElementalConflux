package com.chinaex123.elemental_conflux.client;

import com.chinaex123.elemental_conflux.ElementalConflux;
import com.chinaex123.elemental_conflux.common.item.ElementStaffItem;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(modid = ElementalConflux.MODID, value = Dist.CLIENT)
public final class StaffControls {
    static final KeyMapping WHEEL = new KeyMapping("key.elemental_conflux.wheel",
            KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_Z, "key.categories.gameplay");

    @EventBusSubscriber(modid = ElementalConflux.MODID, value = Dist.CLIENT)
    public static final class Registration {
        @SubscribeEvent
        public static void register(RegisterKeyMappingsEvent event) {
            event.register(WHEEL);
        }
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        boolean pressed = false;
        while (WHEEL.consumeClick()) pressed = true;
        if (!pressed || !WHEEL.isDown() || mc.screen != null || mc.player == null || mc.player.isSpectator()) return;
        for (InteractionHand hand : InteractionHand.values()) {
            if (mc.player.getItemInHand(hand).getItem() instanceof ElementStaffItem) {
                mc.setScreen(new StaffWheelScreen(hand, false, mc.player));
                return;
            }
        }
    }

    @SubscribeEvent
    public static void use(InputEvent.InteractionKeyMappingTriggered event) {
        if (!event.isUseItem()) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen != null || mc.player == null || mc.gameMode == null || mc.player.isSpectator()) return;
        InteractionHand hand = event.getHand();
        ItemStack stack = mc.player.getItemInHand(hand);
        if (!(stack.getItem() instanceof ElementStaffItem)) return;
        event.setSwingHand(false);
        event.setCanceled(true);
        if (mc.player.isShiftKeyDown() || mc.options.keyShift.isDown()) {
            mc.setScreen(new StaffWheelScreen(hand, true, mc.player));
        } else if (!mc.player.getCooldowns().isOnCooldown(stack.getItem())) {
            if (mc.gameMode.useItem(mc.player, hand).shouldSwing()) mc.player.swing(hand);
        }
    }
}
