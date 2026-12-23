package com.samy0f.createbetterfilters.screen;

import com.samy0f.createbetterfilters.Createbetterfilters;
import com.samy0f.createbetterfilters.screen.custom.FilterPickerMenu;
import com.samy0f.createbetterfilters.screen.custom.LinkFrequencyMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.network.IContainerFactory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModMenuTypes {
    public static final DeferredRegister<MenuType<?>> MENU = DeferredRegister.create(Registries.MENU, Createbetterfilters.MOD_ID);


    public static final DeferredHolder<MenuType<?>, MenuType<FilterPickerMenu>> FILTER_PICKER  =
            registerMenuType("filter_picker", FilterPickerMenu::new);

    public static final DeferredHolder<MenuType<?>, MenuType<LinkFrequencyMenu>> FREQUENCY_PICKER  =
            registerMenuType("frequency_picker", LinkFrequencyMenu::new);

    private static <T extends AbstractContainerMenu> DeferredHolder<MenuType<?>, MenuType<T>> registerMenuType(String name, IContainerFactory<T> factory) {
        return MENU.register(name, () -> IMenuTypeExtension.create(factory));
    }

    public static void register(IEventBus eventBus) {
        MENU.register(eventBus);
    }
}
