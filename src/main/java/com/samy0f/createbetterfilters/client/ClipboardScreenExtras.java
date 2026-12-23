package com.samy0f.createbetterfilters.client;

import com.samy0f.createbetterfilters.Createbetterfilters;
import com.simibubi.create.content.equipment.clipboard.ClipboardScreen;
import com.simibubi.create.foundation.gui.AllIcons;
import com.simibubi.create.foundation.gui.widget.IconButton;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent;

@EventBusSubscriber(modid = Createbetterfilters.MOD_ID, value = Dist.CLIENT)
public class ClipboardScreenExtras {
    private static final int WINDOW_SIZE = 256;

    @SubscribeEvent
    public static void onScreenInit(ScreenEvent.Init.Post event) {
        if (!(event.getScreen() instanceof ClipboardScreen screen)) return;

        int x = (screen.width - WINDOW_SIZE) / 2;
        int y = (screen.height - WINDOW_SIZE) / 2 - 8;

        CopiedValuesPanel panel = new CopiedValuesPanel(x + WINDOW_SIZE - 24, y + 24, screen);

        IconButton button = new IconButton(x + 234, y + 131, AllIcons.I_VIEW_SCHEDULE);
        button.setToolTip(Component.literal("Hide copied settings"));
        button.withCallback(() -> {
            panel.visible = !panel.visible;
            if (panel.visible) button.setToolTip(Component.literal("Hide copied settings")); else button.setToolTip(Component.literal("Show copied settings"));
        });

        event.addListener(button);
        event.addListener(panel);
    }
}
