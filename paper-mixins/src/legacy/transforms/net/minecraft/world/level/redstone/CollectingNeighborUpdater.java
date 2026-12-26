package io.papermc.paper.transforms.net.minecraft.world.level.redstone;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CollectingNeighborUpdater implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after CollectingNeighborUpdater/MultiNeighborUpdate/runNext(Level)/blockState", "before CollectingNeighborUpdater/MultiNeighborUpdate/runNext(Level)/if", """
                    // Paper start - Call BlockPhysicsEvent
                    try {
                        org.bukkit.event.block.BlockPhysicsEvent event = new org.bukkit.event.block.BlockPhysicsEvent(
                            org.bukkit.craftbukkit.block.CraftBlock.at(world, blockPos),
                            org.bukkit.craftbukkit.block.data.CraftBlockData.fromData(blockState),
                            org.bukkit.craftbukkit.block.CraftBlock.at(world, this.sourcePos));

                        if (event.callEvent()) { // continue to check for adjacent block (increase idx)
                            NeighborUpdater.executeUpdate(world, blockState, blockPos, this.sourceBlock, this.sourcePos, false);
                        }
                    } catch (StackOverflowError ex) {
                        world.lastPhysicsProblem = blockPos;
                    }
                    // Paper end - Call BlockPhysicsEvent
        """);
    }
}
