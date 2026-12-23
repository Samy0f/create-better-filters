package com.samy0f.createbetterfilters.screen.custom;

import com.samy0f.createbetterfilters.client.ClipboardPaster;
import com.samy0f.createbetterfilters.screen.ModGuiTextures;
import com.samy0f.createbetterfilters.util.SlotTargeting.FilterSlot;
import com.simibubi.create.AllBlocks;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public class FilterPickerScreen extends AbstractGhostScreen<FilterPickerMenu> {

    public FilterPickerScreen(FilterPickerMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
    }

    private BlockState blockState() {
        return minecraft.level.getBlockState(menu.pos);
    }

    @Override
    protected ModGuiTextures background() {
        if (menu.isClipboardMode() && menu.getClipboardTarget() == null)
            return ModGuiTextures.CLIPBOARD_FILTER;
        return ModGuiTextures.forFilterBlock(blockState());
    }

    @Override
    protected ItemStack blockIcon() {
        if (menu.isClipboardMode() && menu.getClipboardTarget() == null)
            return ItemStack.EMPTY;
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(menu.pos), menu.side, menu.pos, false);
        return blockState().getCloneItemStack(hit, minecraft.level, menu.pos, minecraft.player);
    }

    @Override
    protected void pasteWithClipboard(ItemStack[] ghosts) {
        if (menu.getClipboardTarget() instanceof FilterSlot target)
            ClipboardPaster.pasteFilter(target, ghosts[0]);
    }
}
