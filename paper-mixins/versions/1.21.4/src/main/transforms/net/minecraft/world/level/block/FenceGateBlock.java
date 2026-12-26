package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class FenceGateBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after FenceGateBlock/neighborChanged(BlockState, Level, BlockPos, Block, Orientation, boolean)/hasNeighborSignal", """
                    // CraftBukkit start
                    boolean oldPowered = state.getValue(FenceGateBlock.POWERED);
                    if (oldPowered != hasNeighborSignal) {
                        int newPower = hasNeighborSignal ? 15 : 0;
                        int oldPower = oldPowered ? 15 : 0;
                        org.bukkit.block.Block bukkitBlock = org.bukkit.craftbukkit.block.CraftBlock.at(level, pos);
                        org.bukkit.event.block.BlockRedstoneEvent eventRedstone = new org.bukkit.event.block.BlockRedstoneEvent(bukkitBlock, oldPower, newPower);
                        level.getCraftServer().getPluginManager().callEvent(eventRedstone);
                        hasNeighborSignal = eventRedstone.getNewCurrent() > 0;
                    }
                    // CraftBukkit end
        """);
    }
}
