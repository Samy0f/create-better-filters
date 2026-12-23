package com.samy0f.createbetterfilters.compat.jei;

import com.samy0f.createbetterfilters.Createbetterfilters;
import com.samy0f.createbetterfilters.screen.custom.FilterPickerScreen;
import com.samy0f.createbetterfilters.screen.custom.LinkFrequencyScreen;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import net.minecraft.resources.ResourceLocation;

@JeiPlugin
public class CreateBetterFiltersJeiPlugin implements IModPlugin {

    @Override
    public ResourceLocation getPluginUid() {
        return ResourceLocation.fromNamespaceAndPath(Createbetterfilters.MOD_ID, "jei_plugin");
    }

    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        registration.addGhostIngredientHandler(FilterPickerScreen.class, new GhostSlotHandler<>(false));
        registration.addGhostIngredientHandler(LinkFrequencyScreen.class, new GhostSlotHandler<>(true));
    }
}
