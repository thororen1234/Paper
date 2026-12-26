package io.papermc.paper.transforms.net.minecraft.world.level.redstone;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CollectingNeighborUpdater implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after CollectingNeighborUpdater/MultiNeighborUpdate/runNext(Level)/blockState", "before CollectingNeighborUpdater/MultiNeighborUpdate/runNext(Level)/if", """
                    // Paper start
                    try {
                        boolean cancelled = false;
                        org.bukkit.craftbukkit.CraftWorld cworld = world.getWorld();
                        if (cworld != null) {
                            org.bukkit.event.block.BlockPhysicsEvent event = new org.bukkit.event.block.BlockPhysicsEvent(
                                org.bukkit.craftbukkit.block.CraftBlock.at(world, blockPos),
                                org.bukkit.craftbukkit.block.data.CraftBlockData.fromData(blockState),
                                org.bukkit.craftbukkit.block.CraftBlock.at(world, sourcePos));

                            if (!event.callEvent()) {
                                cancelled = true;
                            }
                        }
                        if (!cancelled) { // continue to check for adjacent block (increase idx)
                            blockState.neighborChanged(world, blockPos, this.sourceBlock, this.sourcePos, false);
                        }
                    } catch (StackOverflowError ex) {
                        world.lastPhysicsProblem = new BlockPos(blockPos);
                    }
                    // Paper end
        """);
    }
}
