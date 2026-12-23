package com.samy0f.createbetterfilters.client;

import com.samy0f.createbetterfilters.Createbetterfilters;
import com.samy0f.createbetterfilters.screen.custom.FilterPickerMenu;
import com.samy0f.createbetterfilters.screen.custom.FilterPickerScreen;
import com.samy0f.createbetterfilters.screen.custom.LinkFrequencyMenu;
import com.samy0f.createbetterfilters.screen.custom.LinkFrequencyScreen;
import com.samy0f.createbetterfilters.util.ServerModPresence;
import com.samy0f.createbetterfilters.util.SlotTargeting;
import com.samy0f.createbetterfilters.util.SlotTargeting.FilterSlot;
import com.samy0f.createbetterfilters.util.SlotTargeting.LinkSlot;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.foundation.utility.AdventureUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.InputEvent;

/**
 * Opens the picker screens in clipboard mode, which is used when the server does not have this mod.
 * {@link com.samy0f.createbetterfilters.screen.custom.AbstractGhostMenu} explains the two modes.
 */
@EventBusSubscriber(modid = Createbetterfilters.MOD_ID, value = Dist.CLIENT)
public class ClipboardInputHandler {

    /**
     * This uses InteractionKeyMappingTriggered, not {@code PlayerInteractEvent.RightClickBlock}. When the
     * client cancels RightClickBlock, it still sends the click to the server, and the server then places
     * the clipboard on the block because the player is sneaking. This event fires before the client sends
     * anything, so a cancelled click stays on the client.
     */
    @SubscribeEvent
    public static void onInteractionKey(InputEvent.InteractionKeyMappingTriggered event) {
        if (!event.isUseItem() || event.getHand() != InteractionHand.MAIN_HAND)
            return;

        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.level == null || !canUseClipboardMode(player))
            return;
        if (!(mc.hitResult instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK)
            return;

        SlotTargeting.Target target = SlotTargeting.find(mc.level, hit.getBlockPos(), hit, player);
        if (target == null || !SlotTargeting.supportsClipboard(target, mc.level))
            return;

        event.setCanceled(true);
        event.setSwingHand(true);

        // Leave player.containerMenu as the inventory menu, because the server still has the inventory menu
        // open. The client applies the server's inventory slot updates only when the open menu's container
        // id matches, so this menu (id -1) would make the client drop them.
        Inventory inv = player.getInventory();
        Component title = Component.translatable("screen.createbetterfilters.filterpicker.title");
        mc.setScreen(switch (target) {
            case FilterSlot filter -> new FilterPickerScreen(FilterPickerMenu.forClipboard(inv, filter), inv, title);
            case LinkSlot link -> new LinkFrequencyScreen(LinkFrequencyMenu.forClipboard(inv, link), inv, title);
        });
    }

    public static boolean canUseClipboardMode(Player player) {
        return  player.isShiftKeyDown()
                && !player.isSpectator()
                && !AdventureUtil.isAdventure(player)
                && AllBlocks.CLIPBOARD.isIn(player.getMainHandItem());
    }
}
