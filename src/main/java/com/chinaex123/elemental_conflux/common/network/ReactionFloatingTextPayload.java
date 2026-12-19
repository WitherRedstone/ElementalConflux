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

public record ReactionFloatingTextPayload(int entityId, ElementReaction reaction) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<ReactionFloatingTextPayload> TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath(ElementalConflux.MODID, "reaction_floating_text"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ReactionFloatingTextPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, ReactionFloatingTextPayload::entityId,
            ElementReaction.STREAM_CODEC, ReactionFloatingTextPayload::reaction,
            ReactionFloatingTextPayload::new);

    public static void send(LivingEntity target, ElementReaction reaction) {
        if (target.level().isClientSide()) {
            return;
        }
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(
                target, new ReactionFloatingTextPayload(target.getId(), reaction));
    }

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
