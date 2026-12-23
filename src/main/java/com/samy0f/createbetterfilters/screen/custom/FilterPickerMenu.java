package com.samy0f.createbetterfilters.screen.custom;

import com.samy0f.createbetterfilters.screen.ModMenuTypes;
import com.samy0f.createbetterfilters.util.SlotTargeting.FilterSlot;
import com.simibubi.create.content.logistics.filter.FilterItem;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public class FilterPickerMenu extends AbstractGhostMenu {
    public final Direction side;

    // CLIENT constructor
    public FilterPickerMenu(int containerId, Inventory inv, RegistryFriendlyByteBuf buf) {
        this(containerId, inv, buf.readBlockPos(), buf.readEnum(Direction.class));
    }

    // SERVER constructor
    public FilterPickerMenu(int containerId, Inventory inv, BlockPos pos, Direction side) {
        this(containerId, inv, pos, side, null);
        if (!inv.player.level().isClientSide()) {
            FilteringBehaviour filtering = getFiltering(inv.player);
            if (filtering != null) ghosts.setItem(0, filtering.getFilter(side).copy());
        }
    }

    private FilterPickerMenu(int containerId, Inventory inv, BlockPos pos, Direction side, @Nullable FilterSlot clipboardTarget) {
        super(ModMenuTypes.FILTER_PICKER.get(), containerId, inv, pos, 1, clipboardTarget);
        this.side = side;
        addGhostSlot(0, 74, 28);
    }

    public static FilterPickerMenu forClipboard(Inventory inv, FilterSlot target) {
        FilterPickerMenu menu = new FilterPickerMenu(CLIPBOARD_CONTAINER_ID, inv, target.pos(), target.side(), target);
        menu.ghosts.setItem(0, target.behaviour().getFilter(target.side()).copy());
        return menu;
    }

    public static FilterPickerMenu forCopiedValues(Inventory inv, ItemStack filter) {
        FilterPickerMenu menu = new FilterPickerMenu(CLIPBOARD_CONTAINER_ID, inv, inv.player.blockPosition(), Direction.UP, null);
        menu.ghosts.setItem(0, filter.copy());
        return menu;
    }

    @Override
    protected void setGhost(int ghostIndex, ItemStack source, Player player) {
        ItemStack newFilter = source.isEmpty() ? ItemStack.EMPTY : source.copyWithCount(1);

        if (player.level().isClientSide()) {
            ghosts.setItem(0, newFilter);
            return;
        }

        FilteringBehaviour filtering = getFiltering(player);
        if (filtering == null) return;
//        if (!filtering.canShortInteract(newFilter)) return;

        ItemStack oldFilter = filtering.getFilter(side).copy();

        if (!filtering.setFilter(side, newFilter)) {
            player.displayClientMessage(Component.translatable("create.logistics.filter.invalid_item"), true);
            ghosts.setItem(0, oldFilter);
            return;
        }

        if (oldFilter.getItem() instanceof FilterItem && !player.isCreative()) {
            player.getInventory().placeItemBackInInventory(oldFilter);
        }

        if (newFilter.getItem() instanceof FilterItem && !player.isCreative()) {
            source.shrink(1);
        }

        ghosts.setItem(0, newFilter);
    }

    @Override
    public void setGhostFromJei(int ghostIndex, ItemStack stack, ServerPlayer player) {
        if (ghostIndex != 0 || stack.getItem() instanceof FilterItem) return;
        setGhost(0, stack.copyWithCount(1), player);
    }

    private FilteringBehaviour getFiltering(Player player) {
        return BlockEntityBehaviour.get(player.level(), pos, FilteringBehaviour.TYPE);
    }
}
