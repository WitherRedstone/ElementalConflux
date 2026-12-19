package com.chinaex123.elemental_conflux.common.init;

import com.chinaex123.elemental_conflux.ElementalConflux;
import com.chinaex123.elemental_conflux.client.element.Element;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public interface ElementRegistry {
    ResourceKey<Registry<Element>> REGISTRY_KEY = ResourceKey.createRegistryKey(ElementalConflux.id("element"));

    DeferredRegister<Element> ELEMENTS = DeferredRegister.create(REGISTRY_KEY, ElementalConflux.MODID);

    Registry<Element> REGISTRY = ELEMENTS.makeRegistry(builder -> builder.sync(true));

    /** 火元素 */
    DeferredHolder<Element, Element> PYRO = register("pyro");
    /** 水元素 */
    DeferredHolder<Element, Element> HYDRO = register("hydro");
    /** 风元素 */
    DeferredHolder<Element, Element> ANEMO = register("anemo");
    /** 雷元素 */
    DeferredHolder<Element, Element> ELECTRO = register("electro");
    /** 草元素 */
    DeferredHolder<Element, Element> DENDRO = register("dendro");
    /** 冰元素 */
    DeferredHolder<Element, Element> CRYO = register("cryo");
    /** 岩元素 */
    DeferredHolder<Element, Element> GEO = register("geo");

    private static DeferredHolder<Element, Element> register(String name) {
        return ELEMENTS.register(name, () -> new Element(ElementalConflux.id("textures/gui/" + name + ".png")));
    }

    static void register(IEventBus modEventBus) {
        ELEMENTS.register(modEventBus);
    }
}
