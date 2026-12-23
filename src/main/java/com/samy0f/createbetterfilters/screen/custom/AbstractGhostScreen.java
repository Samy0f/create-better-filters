package com.samy0f.createbetterfilters.screen.custom;

import com.samy0f.createbetterfilters.screen.ModGuiTextures;
import com.simibubi.create.foundation.gui.AllGuiTextures;
import com.simibubi.create.foundation.gui.AllIcons;
import com.simibubi.create.foundation.gui.menu.AbstractSimiContainerScreen;
import com.simibubi.create.foundation.gui.widget.IconButton;
import net.createmod.catnip.gui.element.GuiGameElement;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;

/**
 * Both modes use a container screen because JEI and EMI show their item lists next to container screens
 * automatically.
 * <p>
 * In clipboard mode the server does not know this menu, so the screen must not send container packets.
 * {@link #slotClicked} runs clicks on the client menu only, and {@link #onClose} pastes with Create's
 * clipboard instead of closing a container on the server.
 */
public abstract class AbstractGhostScreen<M extends AbstractGhostMenu> extends AbstractSimiContainerScreen<M> {
    private static final Component TITLE = Component.translatable("screen.createbetterfilters.filterpicker.title");

    private List<Rect2i> extraAreas = Collections.emptyList();
    private final ItemStack[] ghostsWhenOpened;
    @Nullable private Consumer<ItemStack[]> onDone;

    protected AbstractGhostScreen(M menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        ghostsWhenOpened = new ItemStack[menu.getGhostCount()];
        for (int i = 0; i < ghostsWhenOpened.length; i++)
            ghostsWhenOpened[i] = menu.getGhost(i).copy();
    }

    /** Replaces the paste: the screen gives the ghost slots to this callback when it closes and opens no other screen. */
    public AbstractGhostScreen<M> onDone(Consumer<ItemStack[]> onDone) {
        this.onDone = onDone;
        return this;
    }

    protected abstract ModGuiTextures background();

    protected abstract ItemStack blockIcon();

    /** Called once in clipboard mode, when the screen closes and at least one ghost slot changed. */
    protected abstract void pasteWithClipboard(ItemStack[] ghosts);

    @Override
    protected void init() {
        ModGuiTextures background = background();
        int bgWidth = background.getWidth();
        int bgHeight = background.getHeight();
        setWindowSize(bgWidth, bgHeight + AllGuiTextures.PLAYER_INVENTORY.getHeight());

        super.init();
        clearWidgets();
        int x = getGuiLeft();
        int y = getGuiTop();

        IconButton confirmButton = new IconButton(x + bgWidth - 40, y + bgHeight - 25, AllIcons.I_CONFIRM);
        confirmButton.withCallback(this::onClose);
        addRenderableWidget(confirmButton);

        extraAreas = List.of(new Rect2i(x + bgWidth, y + bgHeight - 30, 40, 20));
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int x = getGuiLeft();
        int y = getGuiTop();

        background().render(graphics, x - 5, y);
        renderPlayerInventory(graphics, x + 5, y + 94);
        graphics.drawString(font, TITLE, x + imageWidth / 2 - font.width(TITLE) / 2 - 5, y + 4, menu.isClipboardMode() ? 0xfff4d9 : 0x3D3C48, false);

        GuiGameElement.of(blockIcon())
                .scale(3)
                .render(graphics, x + 180, y + 48);
    }

    @Override
    public List<Rect2i> getExtraAreas() {
        return extraAreas;
    }

    @Override
    protected void slotClicked(@Nullable Slot slot, int slotId, int mouseButton, ClickType type) {
        if (!menu.isClipboardMode()) {
            super.slotClicked(slot, slotId, mouseButton, type);
            return;
        }
        if (slot != null)
            slotId = slot.index;
        menu.clicked(slotId, mouseButton, type, minecraft.player);
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        // In server mode the server closes the menu when stillValid() fails. In clipboard mode nothing else
        // does, so the screen checks every tick and closes without a paste.
        if (menu.isClipboardMode() && !menu.isClipboardStillValid(minecraft.player))
            minecraft.setScreen(null);
    }

    /** The confirm button, Escape and the inventory key all close the screen here, so all three paste. */
    @Override
    public void onClose() {
        if (!menu.isClipboardMode()) {
            super.onClose();
            return;
        }
        if (onDone != null) {
            onDone.accept(currentGhosts());
            return;
        }
        if (hasChanges())
            pasteWithClipboard(currentGhosts());
        minecraft.setScreen(null);
    }

    private ItemStack[] currentGhosts() {
        ItemStack[] ghosts = new ItemStack[menu.getGhostCount()];
        for (int i = 0; i < ghosts.length; i++)
            ghosts[i] = menu.getGhost(i).copy();
        return ghosts;
    }

    private boolean hasChanges() {
        for (int i = 0; i < ghostsWhenOpened.length; i++)
            if (!ItemStack.isSameItemSameComponents(menu.getGhost(i), ghostsWhenOpened[i]))
                return true;
        return false;
    }
}
