package com.samy0f.createbetterfilters;

import com.mojang.logging.LogUtils;
import com.samy0f.createbetterfilters.network.SetGhostItemPayload;
import com.samy0f.createbetterfilters.screen.ModMenuTypes;
import com.samy0f.createbetterfilters.util.ServerModPresence;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import com.samy0f.createbetterfilters.screen.custom.FilterPickerScreen;
import com.samy0f.createbetterfilters.screen.custom.LinkFrequencyScreen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import org.slf4j.Logger;

@Mod(Createbetterfilters.MOD_ID)
public class Createbetterfilters {
    public static final String MOD_ID = "createbetterfilters";
    private static final Logger LOGGER = LogUtils.getLogger();

    public Createbetterfilters(IEventBus modEventBus, ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);

        ModMenuTypes.register(modEventBus);
    }

    @EventBusSubscriber(modid = MOD_ID, value = Dist.CLIENT)
    public static class ClientModEvents {
        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event) {
            // The client and the server agree on their channels when they connect, so hasChannel() is
            // true only if the server also has this mod.
            ServerModPresence.setClientCheck(() -> {
                ClientPacketListener connection = Minecraft.getInstance().getConnection();
                return connection == null || connection.hasChannel(SetGhostItemPayload.TYPE);
            });
        }

        @SubscribeEvent
        public static void registerScreens(RegisterMenuScreensEvent event) {
            event.register(ModMenuTypes.FILTER_PICKER.get(), FilterPickerScreen::new);
            event.register(ModMenuTypes.FREQUENCY_PICKER.get(), LinkFrequencyScreen::new);
        }
    }
}
