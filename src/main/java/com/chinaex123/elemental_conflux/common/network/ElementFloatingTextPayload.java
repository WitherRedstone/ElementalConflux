package com.chinaex123.elemental_conflux.common.network;

import com.chinaex123.elemental_conflux.ElementalConflux;
import com.chinaex123.elemental_conflux.api.Elements;
import com.chinaex123.elemental_conflux.client.element.Element;
import com.chinaex123.elemental_conflux.common.init.ElementRegistry;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.network.PacketDistributor;

public record ElementFloatingTextPayload(int entityId, Element element, float amount, boolean wet)
        implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<ElementFloatingTextPayload> TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath(ElementalConflux.MODID, "element_floating_text"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ElementFloatingTextPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, ElementFloatingTextPayload::entityId,
            ByteBufCodecs.registry(ElementRegistry.REGISTRY_KEY), ElementFloatingTextPayload::element,
            ByteBufCodecs.FLOAT, ElementFloatingTextPayload::amount,
            ByteBufCodecs.BOOL, ElementFloatingTextPayload::wet,
            ElementFloatingTextPayload::new);

    public static void send(LivingEntity target, Element element, float amount) {
        send(target, element, amount, false);
    }

    public static void send(LivingEntity target, Element element, float amount, boolean wet) {
        if (target.level().isClientSide()) {
            return;
        }
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(
                target, new ElementFloatingTextPayload(target.getId(), element, amount, wet));
    }

    public static void sendWet(LivingEntity target) {
        send(target, Elements.hydro(), 1.0F, true);
    }

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
