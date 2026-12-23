package com.samy0f.createbetterfilters.screen.custom;

import com.samy0f.createbetterfilters.client.ClipboardPaster;
import com.samy0f.createbetterfilters.screen.ModGuiTextures;
import com.samy0f.createbetterfilters.util.SlotTargeting.LinkSlot;
import com.simibubi.create.AllBlocks;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

public class LinkFrequencyScreen extends AbstractGhostScreen<LinkFrequencyMenu> {

    public LinkFrequencyScreen(LinkFrequencyMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
    }

    @Override
    protected ModGuiTextures background() {
        return ModGuiTextures.FREQUENCY_FILTER;
    }

    @Override
    protected ItemStack blockIcon() {
        return AllBlocks.REDSTONE_LINK.asStack();
    }

    @Override
    protected void pasteWithClipboard(ItemStack[] ghosts) {
        if (menu.getClipboardTarget() instanceof LinkSlot target)
            ClipboardPaster.pasteFrequencies(target, ghosts[0], ghosts[1]);
    }
}
