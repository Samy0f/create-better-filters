package com.samy0f.createbetterfilters.event;

import com.samy0f.createbetterfilters.Createbetterfilters;
import com.samy0f.createbetterfilters.screen.custom.FilterPickerMenu;
import com.samy0f.createbetterfilters.screen.custom.LinkFrequencyMenu;
import com.samy0f.createbetterfilters.util.ServerModPresence;
import com.samy0f.createbetterfilters.util.SlotTargeting;
import com.samy0f.createbetterfilters.util.SlotTargeting.FilterSlot;
import com.samy0f.createbetterfilters.util.SlotTargeting.LinkSlot;
import com.simibubi.create.foundation.utility.AdventureUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/**
 * Clipboard mode, for servers without this mod, is in {@code ClipboardInputHandler}.
 */
@EventBusSubscriber(modid = Createbetterfilters.MOD_ID)
public class FilterClickHandler {

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        Player player = event.getEntity();
        Level level = event.getLevel();

        if (!canInteract(player))
            return;
        // A server without this mod cannot open the menu, so do not cancel the click.
        if (level.isClientSide() && !ServerModPresence.serverHasMod())
            return;

        SlotTargeting.Target target = SlotTargeting.find(level, event.getPos(), event.getHitVec(), player);
        if (target == null)
            return;

        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);

        if (player instanceof ServerPlayer serverPlayer)
            openMenu(serverPlayer, level, target);
    }

    private static void openMenu(ServerPlayer player, Level level, SlotTargeting.Target target) {
        BlockPos pos = target.pos();
        switch (target) {
            case LinkSlot link -> player.openMenu(
                    new SimpleMenuProvider((id, inv, p) -> new LinkFrequencyMenu(id, inv, pos),
                            level.getBlockState(pos).getBlock().getName()),
                    buf -> buf.writeBlockPos(pos));
            case FilterSlot filter -> player.openMenu(
                    new SimpleMenuProvider((id, inv, p) -> new FilterPickerMenu(id, inv, pos, filter.side()),
                            Component.literal("Filter")),
                    buf -> {
                        buf.writeBlockPos(pos);
                        buf.writeEnum(filter.side());
                    });
        }
    }

    public static boolean canInteract(Player player) {
        return player != null && !player.isSpectator() && player.isShiftKeyDown() && player.getMainHandItem().isEmpty() && !AdventureUtil.isAdventure(player);
    }
}
