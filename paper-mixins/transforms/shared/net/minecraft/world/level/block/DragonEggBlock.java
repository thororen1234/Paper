package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DragonEggBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before DragonEggBlock/teleport(BlockState, Level, BlockPos)/call packDifferenceInPosition", """
                            // CraftBukkit start
                            org.bukkit.block.Block from = org.bukkit.craftbukkit.block.CraftBlock.at(level, pos);
                            org.bukkit.block.Block to = org.bukkit.craftbukkit.block.CraftBlock.at(level, testPos);
                            org.bukkit.event.block.BlockFromToEvent event = new org.bukkit.event.block.BlockFromToEvent(from, to);
                            if (!event.callEvent()) {
                                return;
                            }

                            testPos = new BlockPos(event.getToBlock().getX(), event.getToBlock().getY(), event.getToBlock().getZ());
                            // CraftBukkit end
        """);
    }
}
