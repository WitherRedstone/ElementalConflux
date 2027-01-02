package com.chinaex123.elemental_conflux.common.network;

import com.chinaex123.elemental_conflux.ElementalConflux;
import com.chinaex123.elemental_conflux.common.attachment.LunarBloomDew;
import com.chinaex123.elemental_conflux.common.attachment.StellarRadiance;
import com.chinaex123.elemental_conflux.common.init.ModAttachments;
import com.chinaex123.elemental_conflux.common.item.ElementStaffItem;
import net.minecraft.ChatFormatting;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public record StaffResourcePayload(boolean offhand, int slot) implements CustomPacketPayload {
    public static final Type<StaffResourcePayload> TYPE = new Type<>(ElementalConflux.id("staff_resource"));
    public static final StreamCodec<RegistryFriendlyByteBuf, StaffResourcePayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, StaffResourcePayload::offhand,
            ByteBufCodecs.VAR_INT, StaffResourcePayload::slot,
            StaffResourcePayload::new);

    @Override
    public Type<StaffResourcePayload> type() {
        return TYPE;
    }

    public void apply(Player player) {
        if (player.level().isClientSide() || player.isSpectator() || !player.isAlive()) return;
        if (!offhand && player.getInventory().selected != slot) return;
        ItemStack stack = player.getItemInHand(offhand ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND);
        if (!(stack.getItem() instanceof ElementStaffItem)) return;

        switch (ElementStaffItem.read(stack).mode()) {
            case LUNAR -> {
                LunarBloomDew dew = player.getExistingDataOrNull(ModAttachments.LUNAR_BLOOM_DEW);
                if (dew != null && dew.isBloomPrepared()) {
                    showUnavailable(player, "staff.elemental_conflux.bloom_already_prepared");
                } else if (LunarBloomDew.prepareBloom(player)) {
                    int remaining = player.getData(ModAttachments.LUNAR_BLOOM_DEW).getDew();
                    player.displayClientMessage(Component.translatable("staff.elemental_conflux.bloom_prepared",
                            remaining, LunarBloomDew.MAX_DEW).withStyle(ChatFormatting.GREEN), true);
                } else {
                    showUnavailable(player, "staff.elemental_conflux.dew_empty");
                }
            }
            case STELLAR -> {
                if (StellarRadiance.consume(player)) {
                    player.displayClientMessage(Component.translatable("staff.elemental_conflux.radiance_consumed")
                            .withStyle(style -> style.withColor(0xC4AEFF)), true);
                } else {
                    showUnavailable(player, "staff.elemental_conflux.radiance_empty");
                }
            }
            case NORMAL -> showUnavailable(player, "staff.elemental_conflux.resource_unavailable");
        }
    }

    private static void showUnavailable(Player player, String key) {
        player.displayClientMessage(Component.translatable(key).withStyle(ChatFormatting.GRAY), true);
    }
}
