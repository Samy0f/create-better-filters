package com.samy0f.createbetterfilters.client;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.contraptions.IControlContraption;
import com.simibubi.create.content.contraptions.bearing.WindmillBearingBlockEntity;
import com.simibubi.create.content.contraptions.mounted.CartAssemblerBlockEntity;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.INamedIconOptions;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;
import java.util.Map;

public record CopiedData(
        @Nullable FilterData filter,
        @Nullable AmountFilterData amountFilter,
        @Nullable LinkData link,
        @Nullable SpeedData speed,
        @Nullable OptionData option,
        @Nullable SettingsData settings) {

    public record FilterData(ItemStack item) {}
    public record AmountFilterData(ItemStack item, int amount, int row) {}
    public record LinkData(ItemStack first, ItemStack last) {}
    public record SpeedData(int value, int row) {}
    public record OptionData(String key, INamedIconOptions[] options, int selected, @Nullable Component blockName) {}
    public record SettingsData(String key, int value, int row) {}

    private record OptionSource(INamedIconOptions[] options, @Nullable Component blockName) {}

    public static final CopiedData EMPTY = new CopiedData(null, null, null, null, null, null);

    // A null block name means several blocks share the key: RotationDirection is used by the windmill
    // bearing and the steam engine, MovementMode by pistons and pulleys.
    private static final Map<String, OptionSource> ICON_OPTIONS = Map.of(
            "RotationMode", new OptionSource(IControlContraption.RotationMode.values(), AllBlocks.MECHANICAL_BEARING.get().getName()),
            "RotationDirection", new OptionSource(WindmillBearingBlockEntity.RotationDirection.values(), AllBlocks.WINDMILL_BEARING.get().getName()),
            "ClockHands", new OptionSource(enumConstants("com.simibubi.create.content.contraptions.bearing.ClockworkBearingBlockEntity$ClockHands"), AllBlocks.CLOCKWORK_BEARING.get().getName()),
            "MovementMode", new OptionSource(IControlContraption.MovementMode.values(), null),
            "CartMovementMode", new OptionSource(CartAssemblerBlockEntity.CartMovementMode.values(), AllBlocks.CART_ASSEMBLER.get().getName()),
            "SelectionMode", new OptionSource(ArmBlockEntity.SelectionMode.values(), AllBlocks.MECHANICAL_ARM.get().getName()));

    public static CopiedData parse(@Nullable CompoundTag copied, HolderLookup.Provider registries) {
        if (copied == null) return EMPTY;
        FilterData filter = null;
        AmountFilterData amountFilter = null;
        LinkData link = null;
        SpeedData speed = null;
        OptionData option = null;
        SettingsData settings = null;

        for (String key : copied.getAllKeys()) {
            CompoundTag tag = copied.getCompound(key);
            switch (key) {
                case "Filtering" -> {
                    ItemStack item = ItemStack.parseOptional(registries, tag.getCompound("Filter"));
                    if (tag.contains("Value"))
                        amountFilter = new AmountFilterData(item, tag.getInt("Value"), tag.getInt("Row"));
                    else
                        filter = new FilterData(item);
                }
                case "Frequencies" -> link = new LinkData(
                        ItemStack.parseOptional(registries, tag.getCompound("First")),
                        ItemStack.parseOptional(registries, tag.getCompound("Last")));
                case "Speed" -> speed = new SpeedData(tag.getInt("Value"), tag.getInt("Row"));
                default -> {
                    OptionSource source = ICON_OPTIONS.get(key);
                    int value = tag.getInt("Value");
                    if (source != null && value >= 0 && value < source.options().length)
                        option = new OptionData(key, source.options(), value, source.blockName());
                    else
                        settings = new SettingsData(key, value, tag.getInt("Row"));
                }
            }
        }
        return new CopiedData(filter, amountFilter, link, speed, option, settings);
    }

    // ClockHands is package-private, so only reflection can read its values.
    private static INamedIconOptions[] enumConstants(String className) {
        try {
            return (INamedIconOptions[]) Class.forName(className).getEnumConstants();
        } catch (ClassNotFoundException e) {
            return new INamedIconOptions[0];
        }
    }
}
