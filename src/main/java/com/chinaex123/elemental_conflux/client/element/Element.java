package com.chinaex123.elemental_conflux.client.element;

import net.minecraft.resources.ResourceLocation;

import java.util.Objects;

public record Element(ResourceLocation icon) {
    public Element {
        Objects.requireNonNull(icon, "icon");
    }
}
