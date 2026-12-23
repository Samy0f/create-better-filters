package com.samy0f.createbetterfilters.screen.custom;

import com.samy0f.createbetterfilters.screen.ModMenuTypes;
import com.samy0f.createbetterfilters.util.SlotTargeting.LinkSlot;
import com.simibubi.create.content.logistics.filter.FilterItem;
import com.simibubi.create.content.redstone.link.LinkBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public class LinkFrequencyMenu extends AbstractGhostMenu {
    public LinkFrequencyMenu(int containerId, Inventory inv, RegistryFriendlyByteBuf buf) {
        this(containerId, inv, buf.readBlockPos());
    }

    public LinkFrequencyMenu(int containerId, Inventory inv, BlockPos pos) {
        this(containerId, inv, pos, null);
        if (!inv.player.level().isClientSide()) {
            LinkBehaviour link = getLink(inv.player);
            if (link != null)
                copyFrequenciesFrom(link);
        }
    }

    private LinkFrequencyMenu(int containerId, Inventory inv, BlockPos pos, @Nullable LinkSlot clipboardTarget) {
        super(ModMenuTypes.FREQUENCY_PICKER.get(), containerId, inv, pos, 2, clipboardTarget);
        addGhostSlot(0, 52, 28);
        addGhostSlot(1, 96, 28);
    }

    public static LinkFrequencyMenu forClipboard(Inventory inv, LinkSlot target) {
        LinkFrequencyMenu menu = new LinkFrequencyMenu(CLIPBOARD_CONTAINER_ID, inv, target.pos(), target);
        menu.copyFrequenciesFrom(target.behaviour());
        return menu;
    }

    public static LinkFrequencyMenu forCopiedValues(Inventory inv, ItemStack first, ItemStack last) {
        LinkFrequencyMenu menu = new LinkFrequencyMenu(CLIPBOARD_CONTAINER_ID, inv, inv.player.blockPosition(), null);
        menu.ghosts.setItem(0, first.copy());
        menu.ghosts.setItem(1, last.copy());
        return menu;
    }

    private void copyFrequenciesFrom(LinkBehaviour link) {
        ghosts.setItem(0, link.getNetworkKey().get(true).getStack().copy());
        ghosts.setItem(1, link.getNetworkKey().get(false).getStack().copy());
    }

    @Override
    protected void setGhost(int ghostIndex, ItemStack source, Player player) {
        ItemStack stack = source.isEmpty() ? ItemStack.EMPTY : source.copyWithCount(1);
        ghosts.setItem(ghostIndex, stack);

        if (!player.level().isClientSide()) {
            LinkBehaviour link = getLink(player);
            if (link != null) {
                link.setFrequency(ghostIndex == 0, stack);
                player.level().playSound(null, pos, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, .25f, .1f);
            }
        }
    }

    @Override
    public void setGhostFromJei(int ghostIndex, ItemStack stack, ServerPlayer player) {
        if (ghostIndex < 0 || ghostIndex >= getGhostCount()) return;
        setGhost(ghostIndex, stack, player);
    }

    private LinkBehaviour getLink(Player player) {
        return BlockEntityBehaviour.get(player.level(), pos, LinkBehaviour.TYPE);
    }

    @Override
    public boolean stillValid(Player player) {
        return super.stillValid(player) && getLink(player) != null;
    }
}
