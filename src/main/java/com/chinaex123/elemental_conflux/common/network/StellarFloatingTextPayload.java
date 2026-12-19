package com.chinaex123.elemental_conflux.common.network;

import com.chinaex123.elemental_conflux.ElementalConflux;
import com.chinaex123.elemental_conflux.common.reaction.ElementReaction;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.network.PacketDistributor;

public record StellarFloatingTextPayload(int entityId, ElementReaction reaction, float amount, boolean reactionName,
        int topColor, int bottomColor) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<StellarFloatingTextPayload> TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath(ElementalConflux.MODID, "stellar_floating_text"));

    public static final StreamCodec<RegistryFriendlyByteBuf, StellarFloatingTextPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, StellarFloatingTextPayload::entityId,
            ElementReaction.STREAM_CODEC, StellarFloatingTextPayload::reaction,
            ByteBufCodecs.FLOAT, StellarFloatingTextPayload::amount,
            ByteBufCodecs.BOOL, StellarFloatingTextPayload::reactionName,
            ByteBufCodecs.INT, StellarFloatingTextPayload::topColor,
            ByteBufCodecs.INT, StellarFloatingTextPayload::bottomColor,
            StellarFloatingTextPayload::new);

    public static void sendReaction(LivingEntity target, ElementReaction reaction, int topColor, int bottomColor) {
        if (target.level().isClientSide()) {
            return;
        }
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(target,
                new StellarFloatingTextPayload(target.getId(), reaction, 0.0F, true, topColor, bottomColor));
    }

    public static void sendDamage(LivingEntity target, ElementReaction reaction, float amount, int topColor, int bottomColor) {
        if (target.level().isClientSide()) {
            return;
        }
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(target,
                new StellarFloatingTextPayload(target.getId(), reaction, amount, false, topColor, bottomColor));
    }

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
