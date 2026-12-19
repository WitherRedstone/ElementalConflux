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

public record LunarFloatingTextPayload(int entityId, ElementReaction reaction, float amount, boolean reactionName)
        implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<LunarFloatingTextPayload> TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath(ElementalConflux.MODID, "lunar_floating_text"));

    public static final StreamCodec<RegistryFriendlyByteBuf, LunarFloatingTextPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, LunarFloatingTextPayload::entityId,
            ElementReaction.STREAM_CODEC, LunarFloatingTextPayload::reaction,
            ByteBufCodecs.FLOAT, LunarFloatingTextPayload::amount,
            ByteBufCodecs.BOOL, LunarFloatingTextPayload::reactionName,
            LunarFloatingTextPayload::new);

    public static void sendReaction(LivingEntity target, ElementReaction reaction) {
        if (target.level().isClientSide()) {
            return;
        }
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(target,
                new LunarFloatingTextPayload(target.getId(), reaction, 0.0F, true));
    }

    public static void sendDamage(LivingEntity target, ElementReaction reaction, float amount) {
        if (target.level().isClientSide()) {
            return;
        }
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(target,
                new LunarFloatingTextPayload(target.getId(), reaction, amount, false));
    }

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
