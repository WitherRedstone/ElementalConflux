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

public record StaffChoicePayload(boolean offhand, int slot, boolean amounts, int index) implements CustomPacketPayload {
    public static final Type<StaffChoicePayload> TYPE = new Type<>(ElementalConflux.id("staff_choice"));
    public static final StreamCodec<RegistryFriendlyByteBuf, StaffChoicePayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, StaffChoicePayload::offhand,
            ByteBufCodecs.VAR_INT, StaffChoicePayload::slot,
            ByteBufCodecs.BOOL, StaffChoicePayload::amounts,
            ByteBufCodecs.VAR_INT, StaffChoicePayload::index,
            StaffChoicePayload::new);

    @Override
    public Type<StaffChoicePayload> type() {
        return TYPE;
    }

    public void apply(Player player) {
        if (player.isSpectator() || !player.isAlive() || !StaffSelection.valid(amounts, index)) return;
        if (!offhand && player.getInventory().selected != slot) return;
        ItemStack stack = player.getItemInHand(offhand ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND);
        if (!(stack.getItem() instanceof ElementStaffItem)) return;
        ElementStaffItem.select(stack, amounts, index);
        player.getInventory().setChanged();
        player.inventoryMenu.broadcastChanges();
        player.displayClientMessage(ElementStaffItem.summary(ElementStaffItem.read(stack)), true);
    }
}
