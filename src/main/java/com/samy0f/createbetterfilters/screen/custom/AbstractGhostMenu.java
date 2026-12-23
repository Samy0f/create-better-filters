package com.samy0f.createbetterfilters.screen.custom;

import com.samy0f.createbetterfilters.util.SlotTargeting;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * This menu runs in one of two modes.
 * <ul>
 *     <li><b>Server mode</b>: the server opens the menu and owns it. The client menu only shows it.</li>
 *     <li><b>Clipboard mode</b>: the server does not have this mod, so only the client has the menu. The menu
 *     must not move real items, because the server never gets those changes. When the screen closes, it
 *     pastes the ghost slots with Create's clipboard. Without a clipboard target, the menu only edits the
 *     clipboard's copied values and is not tied to a block.</li>
 * </ul>
 */
public abstract class AbstractGhostMenu extends AbstractContainerMenu {
    public static final int PLAYER_SLOTS = 36;

    /** The server never sees this id. Real container ids are 0 or more, so -1 cannot match one. */
    public static final int CLIPBOARD_CONTAINER_ID = -1;

    public final BlockPos pos;
    protected final SimpleContainer ghosts;

    @Nullable
    private final SlotTargeting.Target clipboardTarget;

    protected AbstractGhostMenu(MenuType<?> type, int containerId, Inventory inv, BlockPos pos, int ghostCount,
                                @Nullable SlotTargeting.Target clipboardTarget) {
        super(type, containerId);
        this.pos = pos;
        this.ghosts = new SimpleContainer(ghostCount);
        this.clipboardTarget = clipboardTarget;

        for (int row = 0; row < 3; row++)
            for (int col = 0; col < 9; col++)
                addSlot(new Slot(inv, 9 + row * 9 + col, 13 + col * 18, 112 + row * 18));
        for (int col = 0; col < 9; col++)
            addSlot(new Slot(inv, col, 13 + col * 18, 170));
    }

    protected void addGhostSlot(int index, int x, int y) {
        addSlot(new Slot(ghosts, index, x, y) {
            @Override public boolean mayPlace(ItemStack stack) { return false; }
            @Override public boolean mayPickup(Player player) { return false; }
        });
    }

    public int getGhostCount() {
        return ghosts.getContainerSize();
    }

    public ItemStack getGhost(int ghostIndex) {
        return ghosts.getItem(ghostIndex);
    }

    public boolean isClipboardMode() {
        return containerId == CLIPBOARD_CONTAINER_ID;
    }

    @Nullable
    public SlotTargeting.Target getClipboardTarget() {
        return clipboardTarget;
    }

    protected abstract void setGhost(int ghostIndex, ItemStack source, Player player);
    public abstract void setGhostFromJei(int ghostIndex, ItemStack stack, ServerPlayer player);

    public void setGhostLocally(int ghostIndex, ItemStack stack, Player player) {
        if (ghostIndex >= 0 && ghostIndex < getGhostCount())
            setGhost(ghostIndex, stack, player);
    }

    @Override
    public void clicked(int slotId, int button, ClickType clickType, Player player) {
        int ghostIndex = slotId - PLAYER_SLOTS;
        if (ghostIndex >= 0 && ghostIndex < getGhostCount()) {
            setGhost(ghostIndex, getCarried(), player);
            return;
        }
        if (isClipboardMode()) {
            clickedInClipboardMode(slotId, clickType, player);
            return;
        }
        super.clicked(slotId, button, clickType, player);
    }

    /**
     * The cursor gets a copy of the clicked item and the real item stays in its slot, because the server
     * does not see changes in this menu.
     */
    private void clickedInClipboardMode(int slotId, ClickType clickType, Player player) {
        boolean playerSlot = slotId >= 0 && slotId < PLAYER_SLOTS;
        if (!playerSlot) {
            // clicked() handles the ghost slots first, so any other slot id here is a click outside the
            // window (-999).
            if (clickType == ClickType.PICKUP)
                setCarried(ItemStack.EMPTY);
            return;
        }

        ItemStack stack = slots.get(slotId).getItem();
        switch (clickType) {
            case PICKUP -> setCarried(stack.isEmpty() ? ItemStack.EMPTY : stack.copyWithCount(1));
            case QUICK_MOVE -> quickMoveStack(player, slotId);
            default -> {} // The other click types move or copy real items, which the server never sees.
        }
    }

    // shift-click
    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        if (index < PLAYER_SLOTS) {
            ItemStack stack = slots.get(index).getItem();
            if (!stack.isEmpty()) setGhost(firstEmptyGhost(), stack, player);
        }
        return ItemStack.EMPTY;
    }

    private int firstEmptyGhost() {
        for (int i = 0; i < getGhostCount(); i++)
            if (ghosts.getItem(i).isEmpty()) return i;
        return 0;
    }

    @Override
    public boolean stillValid(Player player) {
        return player.distanceToSqr(Vec3.atCenterOf(pos)) <= 64;
    }

    /** In clipboard mode no server calls {@link #stillValid}, so the screen calls this every tick instead. */
    public boolean isClipboardStillValid(Player player) {
        if (clipboardTarget == null)
            return true;
        BlockEntityBehaviour behaviour = clipboardTarget.behaviour();
        return stillValid(player)
                && BlockEntityBehaviour.get(player.level(), pos, behaviour.getType()) == behaviour
                && AllBlocks.CLIPBOARD.isIn(player.getMainHandItem());
    }
}
