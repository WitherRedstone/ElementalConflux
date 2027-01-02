package com.chinaex123.elemental_conflux.common.network;

import com.chinaex123.elemental_conflux.ElementalConflux;
import com.chinaex123.elemental_conflux.common.item.ElementStaffItem;
import com.chinaex123.elemental_conflux.common.item.StaffSelection;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public record StaffAreaPayload(boolean offhand, int slot, int index) implements CustomPacketPayload {
    public static final Type<StaffAreaPayload> TYPE = new Type<>(ElementalConflux.id("staff_area"));
    public static final StreamCodec<RegistryFriendlyByteBuf, StaffAreaPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, StaffAreaPayload::offhand,
            ByteBufCodecs.VAR_INT, StaffAreaPayload::slot,
            ByteBufCodecs.VAR_INT, StaffAreaPayload::index,
            StaffAreaPayload::new);

    @Override
    public Type<StaffAreaPayload> type() {
        return TYPE;
    }

    public void apply(Player player) {
        if (player.level().isClientSide() || player.isSpectator() || !player.isAlive()
                || !StaffSelection.validArea(index)) return;
        if (!offhand && player.getInventory().selected != slot) return;
        ItemStack stack = player.getItemInHand(offhand ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND);
        if (!(stack.getItem() instanceof ElementStaffItem)) return;
        ElementStaffItem.selectArea(stack, index);
        player.getInventory().setChanged();
        player.inventoryMenu.broadcastChanges();
        player.displayClientMessage(ElementStaffItem.summary(ElementStaffItem.read(stack)), true);
    }
}
