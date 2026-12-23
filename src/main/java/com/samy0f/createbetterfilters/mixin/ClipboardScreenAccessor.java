package com.samy0f.createbetterfilters.mixin;

import com.simibubi.create.content.equipment.clipboard.ClipboardScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ClipboardScreen.class)
public interface ClipboardScreenAccessor {
    @Accessor("targetSlot")
    int createbetterfilters$getTargetSlot();
}
