package com.samy0f.createbetterfilters.util;

import com.simibubi.create.content.redstone.link.LinkBehaviour;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.SidedFilteringBehaviour;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * The server and the client (in clipboard mode) both use this class, so it must not use client-only
 * classes such as {@code Minecraft} or {@code Screen}.
 */
public final class SlotTargeting {
    private SlotTargeting() {}

    public sealed interface Target permits FilterSlot, LinkSlot {
        BlockPos pos();
        Direction side();
        BlockEntityBehaviour behaviour();
    }

    /**
     * On a brass tunnel, {@code behaviour} is the block's {@link SidedFilteringBehaviour}, not the filter of
     * one side, because Create's clipboard paste goes through the SidedFilteringBehaviour.
     */
    public record FilterSlot(BlockPos pos, Direction side, FilteringBehaviour behaviour) implements Target {}

    public record LinkSlot(BlockPos pos, Direction side, LinkBehaviour behaviour) implements Target {}

    @Nullable
    public static Target find(Level level, BlockPos pos, BlockHitResult hit, Player player) {
        Vec3 location = hit.getLocation();
        Direction side = hit.getDirection();

        LinkBehaviour link = BlockEntityBehaviour.get(level, pos, LinkBehaviour.TYPE);
        if (link != null) {
            boolean onSlot = link.testHit(true, location) || link.testHit(false, location);
            return onSlot ? new LinkSlot(pos, side, link) : null;
        }

        if (!(level.getBlockEntity(pos) instanceof SmartBlockEntity sbe))
            return null;

        for (BlockEntityBehaviour behaviour : sbe.getAllBehaviours()) {
            if (!(behaviour instanceof FilteringBehaviour filtering))
                continue;
            if (!filtering.mayInteract(player) || !filtering.isActive())
                continue;
            if (filtering instanceof SidedFilteringBehaviour sided && sided.get(side) == null)
                continue;

            // testHit() uses the face stored in the Sided transform, so set it to the clicked face first.
            if (filtering.getSlotPositioning() instanceof ValueBoxTransform.Sided sidedSlot)
                sidedSlot.fromSide(side);

            if (filtering.testHit(location))
                return new FilterSlot(pos, side, filtering);
        }
        return null;
    }

    /**
     * Create uses the same test: a behaviour that does not write to a clipboard (for example the factory
     * gauge) also does not read from one.
     */
    public static boolean supportsClipboard(Target target, Level level) {
        return switch (target) {
            case FilterSlot filter -> filter.behaviour().writeToClipboard(level.registryAccess(), new CompoundTag(), filter.side());
            case LinkSlot link -> true;
        };
    }
}
