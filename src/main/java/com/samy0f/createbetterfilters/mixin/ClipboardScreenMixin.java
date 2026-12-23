package com.samy0f.createbetterfilters.mixin;

import com.simibubi.create.content.equipment.clipboard.ClipboardContent;
import com.simibubi.create.content.equipment.clipboard.ClipboardEditPacket;
import com.simibubi.create.content.equipment.clipboard.ClipboardEntry;
import com.simibubi.create.content.equipment.clipboard.ClipboardOverrides.ClipboardType;
import com.simibubi.create.content.equipment.clipboard.ClipboardScreen;
import net.createmod.catnip.platform.CatnipServices;
import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(ClipboardScreen.class)
public class ClipboardScreenMixin {
    @Shadow public ClipboardContent content;
    @Shadow public BlockPos targetedBlock;
    @Shadow List<List<ClipboardEntry>> pages;
    @Shadow @Final private int targetSlot;

    // Create sends null when no pages are left, and the server then removes the copied values too.
    @Inject(method = "send", at = @At("HEAD"), cancellable = true)
    private void createbetterfilters$keepCopiedValues(CallbackInfo ci) {
        if (!pages.isEmpty() || content == null || content.copiedValues().isEmpty())
            return;
        content = content.setPages(pages).setType(ClipboardType.WRITTEN);
        CatnipServices.NETWORK.sendToServer(new ClipboardEditPacket(targetSlot, content, targetedBlock));
        ci.cancel();
    }
}
