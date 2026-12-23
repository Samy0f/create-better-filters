package com.samy0f.createbetterfilters.network;

import com.samy0f.createbetterfilters.Createbetterfilters;
import com.samy0f.createbetterfilters.screen.custom.AbstractGhostMenu;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record SetGhostItemPayload(int slot, ItemStack stack) implements CustomPacketPayload {
    public static final Type<SetGhostItemPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(
            Createbetterfilters.MOD_ID,
            "set_ghost_item"
    ));

    public static final StreamCodec<RegistryFriendlyByteBuf, SetGhostItemPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT, SetGhostItemPayload::slot,
                    ItemStack.OPTIONAL_STREAM_CODEC, SetGhostItemPayload::stack,
                    SetGhostItemPayload::new
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SetGhostItemPayload payload, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player
                && player.containerMenu instanceof AbstractGhostMenu menu) {
            menu.setGhostFromJei(payload.slot(), payload.stack(), player);
        }
    }
}
