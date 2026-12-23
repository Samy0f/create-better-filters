package com.samy0f.createbetterfilters.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.samy0f.createbetterfilters.client.ClipboardInputHandler;
import com.samy0f.createbetterfilters.util.ServerModPresence;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueSettingsClient;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringRenderer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

@Mixin(FilteringRenderer.class)
public class FilteringRendererMixin {

    // Create hides the filter slot box while the player sneaks. Keep it visible while the player holds
    // the item that opens the picker, so that the player can see the target slot.
    @WrapOperation(
            method = "tick",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/player/LocalPlayer;isShiftKeyDown()Z")
    )
    private static boolean createbetterfilters$showWhileSneakingWithPickerItem(LocalPlayer player,
                                                                               Operation<Boolean> original) {
        boolean sneaking = original.call(player);
        if (sneaking && createbetterfilters$holdsPickerItem(player))
            return false;
        return sneaking;
    }

    @WrapOperation(
            method = "tick",
            at = @At(value = "INVOKE",
                    target = "Lcom/simibubi/create/foundation/blockEntity/behaviour/ValueSettingsClient;showHoverTip(Ljava/util/List;)V")
    )
    private static void createbetterfilters$addPickerHint(ValueSettingsClient instance,
                                                          List<MutableComponent> tip,
                                                          Operation<Void> original) {
        tip.add(Component.translatable(ServerModPresence.serverHasMod()
                ? "screen.createbetterfilters.filterpicker.tip"
                : "screen.createbetterfilters.filterpicker.tip_clipboard"));
        original.call(instance, tip);
    }

    @Unique
    private static boolean createbetterfilters$holdsPickerItem(LocalPlayer player) {
        if (ServerModPresence.serverHasMod())
            return player.getMainHandItem().isEmpty() || AllBlocks.CLIPBOARD.isIn(player.getMainHandItem());
        return ClipboardInputHandler.canUseClipboardMode(player);
    }
}
