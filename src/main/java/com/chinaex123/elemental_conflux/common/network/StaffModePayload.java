package com.chinaex123.elemental_conflux.common.network;

import com.chinaex123.elemental_conflux.ElementalConflux;
import com.chinaex123.elemental_conflux.common.item.ElementStaffItem;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public record StaffModePayload(boolean offhand, int slot) implements CustomPacketPayload {
    public static final Type<StaffModePayload> TYPE = new Type<>(ElementalConflux.id("staff_mode"));
    public static final StreamCodec<RegistryFriendlyByteBuf, StaffModePayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, StaffModePayload::offhand,
            ByteBufCodecs.VAR_INT, StaffModePayload::slot,
            StaffModePayload::new);

    @Override
    public Type<StaffModePayload> type() {
        return TYPE;
    }

    public void apply(Player player) {
        if (player.isSpectator() || !player.isAlive()) return;
        if (!offhand && player.getInventory().selected != slot) return;
        ItemStack stack = player.getItemInHand(offhand ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND);
        if (!(stack.getItem() instanceof ElementStaffItem)) return;
        ElementStaffItem.cycleMode(stack);
        player.getInventory().setChanged();
        player.inventoryMenu.broadcastChanges();
        player.displayClientMessage(ElementStaffItem.summary(ElementStaffItem.read(stack)), true);
    }
}
