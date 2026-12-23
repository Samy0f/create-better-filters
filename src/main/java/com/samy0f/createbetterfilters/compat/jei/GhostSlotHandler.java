package com.samy0f.createbetterfilters.compat.jei;

import com.samy0f.createbetterfilters.network.SetGhostItemPayload;
import com.samy0f.createbetterfilters.screen.custom.AbstractGhostMenu;
import com.samy0f.createbetterfilters.screen.custom.FilterPickerMenu;
import com.samy0f.createbetterfilters.screen.custom.FilterPickerScreen;
import com.simibubi.create.content.logistics.filter.FilterItem;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.handlers.IGhostIngredientHandler;
import mezz.jei.api.ingredients.ITypedIngredient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;

public class GhostSlotHandler<T extends AbstractContainerScreen<? extends AbstractGhostMenu>>
        implements IGhostIngredientHandler<T> {

    private final boolean allowFilterItems;

    public GhostSlotHandler(boolean allowFilterItems) {
        this.allowFilterItems = allowFilterItems;
    }

    @Override
    public <I> List<Target<I>> getTargetsTyped(T screen, ITypedIngredient<I> ingredient, boolean doStart) {
        if (ingredient.getType() != VanillaTypes.ITEM_STACK) return List.of();
        ItemStack dragged = ingredient.getIngredient(VanillaTypes.ITEM_STACK).orElse(ItemStack.EMPTY);
        if (!allowFilterItems && dragged.getItem() instanceof FilterItem) return List.of();

        AbstractGhostMenu menu = screen.getMenu();
        List<Target<I>> targets = new ArrayList<>();

        for (int i = 0; i < menu.getGhostCount(); i++) {
            int ghostIndex = i;   // copy for the anonymous class below
            Slot slot = menu.getSlot(AbstractGhostMenu.PLAYER_SLOTS + i);
            Rect2i area = new Rect2i(screen.getGuiLeft() + slot.x, screen.getGuiTop() + slot.y, 16, 16);

            targets.add(new Target<I>() {
                @Override public Rect2i getArea() { return area; }
                @Override public void accept(I ingredient) {
                    ItemStack stack = ((ItemStack) ingredient).copyWithCount(1);
                    if (menu.isClipboardMode())
                        // The server does not have this mod and cannot receive SetGhostItemPayload.
                        // The screen pastes the change with the clipboard when it closes.
                        menu.setGhostLocally(ghostIndex, stack, Minecraft.getInstance().player);
                    else
                        PacketDistributor.sendToServer(new SetGhostItemPayload(ghostIndex, stack));
                }
            });
        }
        return targets;
    }

    @Override
    public void onComplete() {}
}