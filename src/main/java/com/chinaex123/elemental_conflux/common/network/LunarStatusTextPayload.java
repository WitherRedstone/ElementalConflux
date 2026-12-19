package com.chinaex123.elemental_conflux.common.network;

import com.chinaex123.elemental_conflux.ElementalConflux;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.network.PacketDistributor;

public record LunarStatusTextPayload(int entityId, LunarStatusTextType status) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<LunarStatusTextPayload> TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath(ElementalConflux.MODID, "lunar_status_text"));

    public static final StreamCodec<RegistryFriendlyByteBuf, LunarStatusTextPayload> STREAM_CODEC = StreamCodec.of(
            (buf, payload) -> {
                buf.writeVarInt(payload.entityId());
                buf.writeVarInt(payload.status().ordinal());
            },
            buf -> new LunarStatusTextPayload(buf.readVarInt(), LunarStatusTextType.fromOrdinal(buf.readVarInt())));

    public static void send(LivingEntity target, LunarStatusTextType type) {
        if (target.level().isClientSide()) {
            return;
        }
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(target,
                new LunarStatusTextPayload(target.getId(), type));
    }

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public enum LunarStatusTextType {
        DEW_START,
        DEW_GAIN,
        RESONANCE;

        public static LunarStatusTextType fromOrdinal(int ordinal) {
            LunarStatusTextType[] values = values();
            return ordinal >= 0 && ordinal < values.length ? values[ordinal] : DEW_START;
        }
    }
}
