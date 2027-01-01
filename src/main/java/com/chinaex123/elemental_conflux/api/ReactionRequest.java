package com.chinaex123.elemental_conflux.api;

import com.chinaex123.elemental_conflux.client.element.Element;
import com.chinaex123.elemental_conflux.common.reaction.ElementReaction;
import net.minecraft.world.entity.Entity;

import javax.annotation.Nullable;
import java.util.Objects;

public record ReactionRequest(ElementReaction reaction, @Nullable Element incomingElement,
        @Nullable Element auraElement, ElementAttachment attachment, ElementAttachment auraAttachment,
        float baseDamage, @Nullable Entity source, @Nullable Entity auraSource) {

    public ReactionRequest {
        Objects.requireNonNull(reaction, "reaction");
        Objects.requireNonNull(attachment, "attachment");
        Objects.requireNonNull(auraAttachment, "auraAttachment");
        if (!Float.isFinite(baseDamage) || baseDamage < 0.0F) {
            throw new IllegalArgumentException("baseDamage must be finite and non-negative");
        }
    }

    public static Builder builder(ElementReaction reaction) {
        return new Builder(reaction);
    }

    public static ReactionRequest of(ElementReaction reaction, @Nullable Entity source) {
        return builder(reaction).source(source).build();
    }

    public static final class Builder {
        private final ElementReaction reaction;
        @Nullable private Element incomingElement;
        @Nullable private Element auraElement;
        private ElementAttachment attachment = ElementAttachment.WEAK;
        private ElementAttachment auraAttachment = ElementAttachment.WEAK;
        private float baseDamage = 1.0F;
        @Nullable private Entity source;
        @Nullable private Entity auraSource;
        private boolean separateAuraSource;

        private Builder(ElementReaction reaction) {
            this.reaction = Objects.requireNonNull(reaction, "reaction");
        }

        public Builder incoming(Element element) {
            incomingElement = Objects.requireNonNull(element, "element");
            return this;
        }

        public Builder aura(Element element) {
            auraElement = Objects.requireNonNull(element, "element");
            return this;
        }

        public Builder attachment(ElementAttachment value) {
            attachment = Objects.requireNonNull(value, "attachment");
            return this;
        }

        public Builder auraAttachment(ElementAttachment value) {
            auraAttachment = Objects.requireNonNull(value, "auraAttachment");
            return this;
        }

        public Builder baseDamage(float value) {
            baseDamage = value;
            return this;
        }

        public Builder source(@Nullable Entity value) {
            source = value;
            return this;
        }

        public Builder auraSource(@Nullable Entity value) {
            auraSource = value;
            separateAuraSource = true;
            return this;
        }

        public ReactionRequest build() {
            return new ReactionRequest(reaction, incomingElement, auraElement, attachment, auraAttachment,
                    baseDamage, source, separateAuraSource ? auraSource : source);
        }
    }
}
