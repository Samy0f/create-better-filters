package com.samy0f.createbetterfilters.client;

import com.samy0f.createbetterfilters.util.SlotTargeting;
import com.samy0f.createbetterfilters.util.SlotTargeting.FilterSlot;
import com.samy0f.createbetterfilters.util.SlotTargeting.LinkSlot;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllDataComponents;
import com.simibubi.create.content.equipment.clipboard.ClipboardContent;
import com.simibubi.create.content.equipment.clipboard.ClipboardEditPacket;
import net.createmod.catnip.platform.CatnipServices;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.world.item.ItemStack;

/**
 * Changes a filter or a link frequency on a server that does not have this mod. The client writes the new
 * settings into the held clipboard with Create's {@link ClipboardEditPacket}, left-clicks the block so
 * that Create pastes them on the server, and then restores the old clipboard content.
 * <p>
 * The server runs only Create's code, so Create's checks apply. For example, in survival a list filter
 * must be in the player's inventory.
 */
public final class ClipboardPaster {

    // These keys must match the tags that FilteringBehaviour and LinkBehaviour read in readFromClipboard().
    private static final String FILTER = "Filter";
    private static final String FIRST_FREQUENCY = "First";
    private static final String LAST_FREQUENCY = "Last";

    private ClipboardPaster() {}

    public static void pasteFilter(FilterSlot slot, ItemStack filter) {
        CompoundTag values = new CompoundTag();
        // Leave out "Value" and "Row" so that Create changes the filter item and keeps the amount.
        values.put(FILTER, filter.saveOptional(registries()));
        paste(slot, slot.behaviour().getClipboardKey(), values);
    }

    public static void pasteFrequencies(LinkSlot slot, ItemStack first, ItemStack last) {
        // LinkBehaviour.readFromClipboard() pastes nothing unless both "First" and "Last" are present.
        CompoundTag values = new CompoundTag();
        values.put(FIRST_FREQUENCY, first.saveOptional(registries()));
        values.put(LAST_FREQUENCY, last.saveOptional(registries()));
        paste(slot, slot.behaviour().getClipboardKey(), values);
    }

    private static void paste(SlotTargeting.Target target, String clipboardKey, CompoundTag values) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        ClientPacketListener connection = mc.getConnection();
        if (player == null || connection == null)
            return;

        // Create pastes from the main hand only.
        ItemStack clipboard = player.getMainHandItem();
        if (!AllBlocks.CLIPBOARD.isIn(clipboard)) {
            fail(player, "message.createbetterfilters.clipboard.missing");
            return;
        }

        // A new clipboard has no content component. Restore null for it, so that the item stays the same
        // as an unused clipboard.
        ClipboardContent original = clipboard.get(AllDataComponents.CLIPBOARD_CONTENT);
        ClipboardContent base = original != null ? original : ClipboardContent.EMPTY;

        // The server's ClipboardEditPacket handler clears the whole clipboard if any entry has a click
        // event. Stop here so that the player's notes are not deleted.
        if (ClipboardEditPacket.clipboardProcessor(base) == null) {
            fail(player, "message.createbetterfilters.clipboard.unsafe");
            return;
        }

        CompoundTag copiedValues = new CompoundTag();
        copiedValues.put(clipboardKey, values);

        int hotbarSlot = player.getInventory().selected;
        boolean sneaking = player.isShiftKeyDown();

        // The server handles these packets in the order that they are sent, so the paste reads the new
        // settings and the restore happens after the paste.

        // Create ignores a clipboard click from a sneaking player. With toggle-sneak the player can still
        // be sneaking here, so tell the server that the player stopped.
        connection.send(new ServerboundPlayerCommandPacket(player, ServerboundPlayerCommandPacket.Action.RELEASE_SHIFT_KEY));

        CatnipServices.NETWORK.sendToServer(new ClipboardEditPacket(hotbarSlot, base.setCopiedValues(copiedValues), null));

        // Use ABORT_DESTROY_BLOCK, not START_DESTROY_BLOCK. Both fire LeftClickBlock on the server, which
        // makes Create's ClipboardValueSettingsHandler paste. If Create skips the paste, START makes the
        // server start to mine the block, and in creative the block breaks at once. ABORT never breaks a block.
        connection.send(new ServerboundPlayerActionPacket(ServerboundPlayerActionPacket.Action.ABORT_DESTROY_BLOCK,
                target.pos(), target.side()));

        CatnipServices.NETWORK.sendToServer(new ClipboardEditPacket(hotbarSlot, original, null));

        if (sneaking)
            connection.send(new ServerboundPlayerCommandPacket(player, ServerboundPlayerCommandPacket.Action.PRESS_SHIFT_KEY));
    }

    private static HolderLookup.Provider registries() {
        return Minecraft.getInstance().player.registryAccess();
    }

    private static void fail(LocalPlayer player, String translationKey) {
        player.displayClientMessage(Component.translatable(translationKey).withStyle(ChatFormatting.RED), true);
    }
}
