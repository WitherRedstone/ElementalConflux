package com.chinaex123.elemental_conflux.client;

import com.chinaex123.elemental_conflux.ElementalConflux;
import com.chinaex123.elemental_conflux.common.item.ElementStaffItem;
import com.chinaex123.elemental_conflux.common.network.StaffModePayload;
import com.chinaex123.elemental_conflux.common.network.StaffResourcePayload;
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
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(modid = ElementalConflux.MODID, value = Dist.CLIENT)
public final class StaffControls {
    static final KeyMapping WHEEL = new KeyMapping("key.elemental_conflux.wheel",
            KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_Z, "key.categories.gameplay");
    static final KeyMapping REACTION_MODE = new KeyMapping("key.elemental_conflux.reaction_mode",
            KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_X, "key.categories.gameplay");
    static final KeyMapping CONSUME_RESOURCE = new KeyMapping("key.elemental_conflux.consume_resource",
            KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_V, "key.categories.gameplay");
    static final KeyMapping AREA_WHEEL = new KeyMapping("key.elemental_conflux.area_wheel",
            KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_G, "key.categories.gameplay");

    @EventBusSubscriber(modid = ElementalConflux.MODID, value = Dist.CLIENT)
    public static final class Registration {
        @SubscribeEvent
        public static void register(RegisterKeyMappingsEvent event) {
            event.register(WHEEL);
            event.register(REACTION_MODE);
            event.register(CONSUME_RESOURCE);
            event.register(AREA_WHEEL);
        }
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        boolean pressed = false;
        while (WHEEL.consumeClick()) pressed = true;
        boolean modePressed = false;
        while (REACTION_MODE.consumeClick()) modePressed = true;
        boolean resourcePressed = false;
        while (CONSUME_RESOURCE.consumeClick()) resourcePressed = true;
        boolean areaPressed = false;
        while (AREA_WHEEL.consumeClick()) areaPressed = true;
        if ((!areaPressed && !resourcePressed && !modePressed && (!pressed || !WHEEL.isDown())) || mc.screen != null || !mc.isWindowActive() || mc.player == null
                || !mc.player.isAlive() || mc.player.isSpectator()) return;
        for (InteractionHand hand : InteractionHand.values()) {
            if (mc.player.getItemInHand(hand).getItem() instanceof ElementStaffItem) {
                if (areaPressed) {
                    mc.setScreen(new StaffWheelScreen(hand, StaffWheelScreen.WheelType.AREA, mc.player));
                } else if (resourcePressed) {
                    PacketDistributor.sendToServer(new StaffResourcePayload(hand == InteractionHand.OFF_HAND,
                            mc.player.getInventory().selected));
                } else if (modePressed) {
                    PacketDistributor.sendToServer(new StaffModePayload(hand == InteractionHand.OFF_HAND,
                            mc.player.getInventory().selected));
                } else {
                    mc.setScreen(new StaffWheelScreen(hand, false, mc.player));
                }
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
