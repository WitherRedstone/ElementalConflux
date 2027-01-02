package com.chinaex123.elemental_conflux.common.init;

import com.chinaex123.elemental_conflux.ElementalConflux;
import com.chinaex123.elemental_conflux.api.ElementAttachment;
import com.chinaex123.elemental_conflux.client.element.Element;
import com.chinaex123.elemental_conflux.common.attachment.*;
import com.chinaex123.elemental_conflux.common.reaction.ReactionState;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentSyncHandler;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.attachment.IAttachmentHolder;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import javax.annotation.Nullable;

public final class ModAttachments {
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES =
            DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, ElementalConflux.MODID);

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<ElementAura>> ELEMENT_AURA =
            ATTACHMENT_TYPES.register("element_aura", () -> AttachmentType.serializable(ElementAura::new)
                    .sync(new ElementAuraSyncHandler())
                    .build());

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<ElementShield>> ELEMENT_SHIELD =
            ATTACHMENT_TYPES.register("element_shield", () -> AttachmentType.serializable(ElementShield::new)
                    .sync(new ElementShieldSyncHandler())
                    .build());

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<DendroDamageTracker>> DENDRO_DAMAGE_TRACKER =
            ATTACHMENT_TYPES.register("dendro_damage_tracker", () -> AttachmentType.builder(DendroDamageTracker::new).build());

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<DendroDamageTracker>> OVERLOADED_DAMAGE_TRACKER =
            ATTACHMENT_TYPES.register("overloaded_damage_tracker", () -> AttachmentType.builder(DendroDamageTracker::new).build());

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<SuperconductDebuff>> SUPERCONDUCT_DEBUFF =
            ATTACHMENT_TYPES.register("superconduct_debuff", () -> AttachmentType.builder(SuperconductDebuff::new).build());

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<LunarBloomDew>> LUNAR_BLOOM_DEW =
            ATTACHMENT_TYPES.register("lunar_bloom_dew", () -> AttachmentType.serializable(LunarBloomDew::new)
                    .sync(new LunarBloomDewSyncHandler())
                    .build());

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<LunarCrystallizeTracker>> LUNAR_CRYSTALLIZE_TRACKER =
            ATTACHMENT_TYPES.register("lunar_crystallize_tracker", () -> AttachmentType.builder(LunarCrystallizeTracker::new).build());

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<StellarRadiance>> STELLAR_RADIANCE =
            ATTACHMENT_TYPES.register("stellar_radiance", () -> AttachmentType.serializable(StellarRadiance::new)
                    .sync(new StellarRadianceSyncHandler())
                    .build());

    public static void register(IEventBus modEventBus) {
        ATTACHMENT_TYPES.register(modEventBus);
    }

    private static final class StellarRadianceSyncHandler implements AttachmentSyncHandler<StellarRadiance> {
        @Override
        public void write(RegistryFriendlyByteBuf buf, StellarRadiance radiance, boolean initialSync) {
            buf.writeVarInt(radiance.getMode());
            buf.writeVarInt(radiance.getRemainingTicks());
        }

        @Override
        public StellarRadiance read(IAttachmentHolder holder, RegistryFriendlyByteBuf buf,
                @Nullable StellarRadiance previousValue) {
            StellarRadiance radiance = previousValue != null ? previousValue : new StellarRadiance();
            radiance.applySync(buf.readVarInt(), buf.readVarInt());
            return radiance;
        }

        @Override
        public boolean sendToPlayer(IAttachmentHolder holder, ServerPlayer to) {
            return holder == to;
        }
    }

    private static final class LunarBloomDewSyncHandler implements AttachmentSyncHandler<LunarBloomDew> {
        @Override
        public void write(RegistryFriendlyByteBuf buf, LunarBloomDew dew, boolean initialSync) {
            buf.writeVarInt(dew.getDew());
            buf.writeVarInt(dew.getRemainingTicks());
            buf.writeBoolean(dew.isActive());
            buf.writeBoolean(dew.isBloomPrepared());
        }

        @Override
        @Nullable
        public LunarBloomDew read(IAttachmentHolder holder, RegistryFriendlyByteBuf buf,
                @Nullable LunarBloomDew previousValue) {
            LunarBloomDew dew = previousValue != null ? previousValue : new LunarBloomDew();
            dew.applySync(buf.readVarInt(), buf.readVarInt(), buf.readBoolean(), buf.readBoolean());
            return dew;
        }

        @Override
        public boolean sendToPlayer(IAttachmentHolder holder, ServerPlayer to) {
            return holder == to;
        }
    }

    private static final class ElementAuraSyncHandler implements AttachmentSyncHandler<ElementAura> {
        @Override
        public void write(RegistryFriendlyByteBuf buf, ElementAura aura, boolean initialSync) {
            ResourceLocation key = aura.getElement() == null
                    ? null
                    : ElementRegistry.REGISTRY.getKey(aura.getElement());
            buf.writeBoolean(key != null);
            if (key != null) {
                buf.writeResourceLocation(key);
            }
            buf.writeBoolean(aura.getState() == ReactionState.ELECTRO_CHARGED || aura.getState() == ReactionState.LUNAR_CHARGED);
        }

        @Override
        @Nullable
        public ElementAura read(IAttachmentHolder holder, RegistryFriendlyByteBuf buf, @Nullable ElementAura previousValue) {
            boolean hasElement = buf.readBoolean();
            ResourceLocation key = hasElement ? buf.readResourceLocation() : null;
            boolean electroCharged = buf.readBoolean();
            Element element = key == null ? null : ElementRegistry.REGISTRY.get(key);
            if (element == null && !electroCharged) {
                return null;
            }

            ElementAura aura = new ElementAura();
            if (element != null) {
                aura.applyElement(element, ElementAttachment.WEAK);
            }
            if (electroCharged) {
                aura.startElectroCharged(0.8D, 0.8D, 1.0F);
            }
            return aura;
        }

        @Override
        public boolean sendToPlayer(IAttachmentHolder holder, ServerPlayer to) {
            return true;
        }
    }

    private static final class ElementShieldSyncHandler implements AttachmentSyncHandler<ElementShield> {
        @Override
        public void write(RegistryFriendlyByteBuf buf, ElementShield shield, boolean initialSync) {
            boolean active = shield.isActive();
            buf.writeBoolean(active);
            if (!active) {
                return;
            }
            ResourceLocation key = shield.getElement() == null ? null : ElementRegistry.REGISTRY.getKey(shield.getElement());
            buf.writeBoolean(key != null);
            if (key != null) {
                buf.writeResourceLocation(key);
                buf.writeFloat(shield.getAmount());
                buf.writeVarInt(shield.getRemainingTicks());
            }
        }

        @Override
        @Nullable
        public ElementShield read(IAttachmentHolder holder, RegistryFriendlyByteBuf buf, @Nullable ElementShield previousValue) {
            if (!buf.readBoolean() || !buf.readBoolean()) {
                return null;
            }
            Element element = ElementRegistry.REGISTRY.get(buf.readResourceLocation());
            float amount = buf.readFloat();
            int remainingTicks = buf.readVarInt();
            if (element == null) {
                return null;
            }
            return new ElementShield(element, amount, remainingTicks);
        }

        @Override
        public boolean sendToPlayer(IAttachmentHolder holder, ServerPlayer to) {
            return true;
        }
    }
}
