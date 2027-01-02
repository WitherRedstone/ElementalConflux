package com.chinaex123.elemental_conflux.common.init;

import com.chinaex123.elemental_conflux.client.ElementDamageNumbers;
import com.chinaex123.elemental_conflux.common.network.*;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class ModNetwork {

    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToServer(StaffChoicePayload.TYPE, StaffChoicePayload.CODEC,
                (payload, context) -> context.enqueueWork(() -> payload.apply(context.player())));
        registrar.playToServer(StaffAreaPayload.TYPE, StaffAreaPayload.CODEC,
                (payload, context) -> context.enqueueWork(() -> payload.apply(context.player())));
        registrar.playToServer(StaffModePayload.TYPE, StaffModePayload.CODEC,
                (payload, context) -> context.enqueueWork(() -> payload.apply(context.player())));
        registrar.playToServer(StaffResourcePayload.TYPE, StaffResourcePayload.CODEC,
                (payload, context) -> context.enqueueWork(() -> payload.apply(context.player())));
        registrar.playToClient(
                ElementFloatingTextPayload.TYPE,
                ElementFloatingTextPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> ElementDamageNumbers.addIndicator(payload)));
        registrar.playToClient(
                ReactionFloatingTextPayload.TYPE,
                ReactionFloatingTextPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> ElementDamageNumbers.addReactionIndicator(payload)));
        registrar.playToClient(
                LunarFloatingTextPayload.TYPE,
                LunarFloatingTextPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> ElementDamageNumbers.addLunarIndicator(payload)));
        registrar.playToClient(
                StellarFloatingTextPayload.TYPE,
                StellarFloatingTextPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> ElementDamageNumbers.addStellarIndicator(payload)));
        registrar.playToClient(
                LunarStatusTextPayload.TYPE,
                LunarStatusTextPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> ElementDamageNumbers.addLunarStatusIndicator(payload)));
    }
}
