package com.chinaex123.elemental_conflux.common.init;

import com.chinaex123.elemental_conflux.ElementalConflux;
import com.chinaex123.elemental_conflux.client.element.Element;
import com.chinaex123.elemental_conflux.common.item.ElementTestItem;
import com.chinaex123.elemental_conflux.common.item.ElementStaffItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public interface ModItems {
    DeferredRegister.Items ITEMS = DeferredRegister.createItems(ElementalConflux.MODID);

    /** 元素法杖 */
    DeferredItem<ElementStaffItem> ELEMENT_STAFF = ITEMS.registerItem("element_staff",
            ElementStaffItem::new, new Item.Properties().stacksTo(1));

    DeferredItem<ElementTestItem> ELEMENT_TEST_PYRO = registerTestItem("element_test_pyro", ElementRegistry.PYRO);
    DeferredItem<ElementTestItem> ELEMENT_TEST_HYDRO = registerTestItem("element_test_hydro", ElementRegistry.HYDRO);
    DeferredItem<ElementTestItem> ELEMENT_TEST_ANEMO = registerTestItem("element_test_anemo", ElementRegistry.ANEMO);
    DeferredItem<ElementTestItem> ELEMENT_TEST_ELECTRO = registerTestItem("element_test_electro", ElementRegistry.ELECTRO);
    DeferredItem<ElementTestItem> ELEMENT_TEST_DENDRO = registerTestItem("element_test_dendro", ElementRegistry.DENDRO);
    DeferredItem<ElementTestItem> ELEMENT_TEST_CRYO = registerTestItem("element_test_cryo", ElementRegistry.CRYO);
    DeferredItem<ElementTestItem> ELEMENT_TEST_GEO = registerTestItem("element_test_geo", ElementRegistry.GEO);

    private static DeferredItem<ElementTestItem> registerTestItem(String name, Supplier<Element> element) {
        return ITEMS.registerItem(name, properties -> new ElementTestItem(properties, element), new Item.Properties().stacksTo(1));
    }

    static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
        modEventBus.addListener(ModItems::onBuildCreativeTab);
    }

    private static void onBuildCreativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(ELEMENT_STAFF.get(), CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
            event.accept(ELEMENT_TEST_PYRO.get(), CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
            event.accept(ELEMENT_TEST_HYDRO.get(), CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
            event.accept(ELEMENT_TEST_ANEMO.get(), CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
            event.accept(ELEMENT_TEST_ELECTRO.get(), CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
            event.accept(ELEMENT_TEST_DENDRO.get(), CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
            event.accept(ELEMENT_TEST_CRYO.get(), CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
            event.accept(ELEMENT_TEST_GEO.get(), CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
        }
    }
}
