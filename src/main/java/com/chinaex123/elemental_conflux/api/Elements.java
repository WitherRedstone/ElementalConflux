package com.chinaex123.elemental_conflux.api;

import com.chinaex123.elemental_conflux.client.element.Element;
import com.chinaex123.elemental_conflux.common.init.ElementRegistry;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.registries.DeferredHolder;

import javax.annotation.Nullable;
import java.util.List;

public final class Elements {
    public static final ResourceKey<Registry<Element>> REGISTRY_KEY = ElementRegistry.REGISTRY_KEY;

    private static final List<DeferredHolder<Element, Element>> ORDER = List.of(
            ElementRegistry.PYRO,
            ElementRegistry.HYDRO,
            ElementRegistry.ANEMO,
            ElementRegistry.ELECTRO,
            ElementRegistry.DENDRO,
            ElementRegistry.CRYO,
            ElementRegistry.GEO);

    public static Element pyro() {
        return ElementRegistry.PYRO.get();
    }

    public static Element hydro() {
        return ElementRegistry.HYDRO.get();
    }

    public static Element anemo() {
        return ElementRegistry.ANEMO.get();
    }

    public static Element electro() {
        return ElementRegistry.ELECTRO.get();
    }

    public static Element dendro() {
        return ElementRegistry.DENDRO.get();
    }

    public static Element cryo() {
        return ElementRegistry.CRYO.get();
    }

    public static Element geo() {
        return ElementRegistry.GEO.get();
    }

    /**
     * @return 循环顺序中的全部七种元素：火、水、风、雷、草、冰、岩
     */
    public static List<Element> all() {
        return ORDER.stream().map(DeferredHolder::get).toList();
    }

    /**
     * @return 指定 id 下注册的元素
     */
    @Nullable
    public static Element get(ResourceLocation id) {
        return ElementRegistry.REGISTRY.get(id);
    }

    /**
     * @return 元素的注册表 id
     */
    @Nullable
    public static ResourceLocation getId(Element element) {
        return ElementRegistry.REGISTRY.getKey(element);
    }
}
