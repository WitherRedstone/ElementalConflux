package com.chinaex123.elemental_conflux;

import com.chinaex123.elemental_conflux.common.init.*;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;

@Mod(ElementalConflux.MODID)
public class ElementalConflux {
    public static final String MODID = "elemental_conflux";
    public static final Logger LOGGER = LogUtils.getLogger();

    public ElementalConflux(IEventBus modEventBus, ModContainer modContainer) {
        ElementRegistry.register(modEventBus);
        ModAttachments.register(modEventBus);
        ModAttributes.register(modEventBus);
        ModEntities.register(modEventBus);
        ModItems.register(modEventBus);
        modEventBus.addListener(ModNetwork::register);
    }

    public static ResourceLocation id(String name) {
        return ResourceLocation.fromNamespaceAndPath(MODID, name);
    }
}
