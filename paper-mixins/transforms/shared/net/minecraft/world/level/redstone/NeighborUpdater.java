package io.papermc.paper.transforms.net.minecraft.world.level.redstone;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NeighborUpdater implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before NeighborUpdater/executeUpdate(Level, BlockState, BlockPos, Block, Orientation, boolean)/try [1/2]", """
                // Paper start - Add source block to BlockPhysicsEvent
                executeUpdate(level, state, pos, changedBlock, orientation, movedByPiston, pos);
            }

            static void executeUpdate(Level level, BlockState state, BlockPos pos, Block changedBlock, @Nullable Orientation orientation, boolean movedByPiston, BlockPos sourcePos) {
                // Paper end - Add source block to BlockPhysicsEvent
        """);
        source.insert("before NeighborUpdater/executeUpdate(Level, BlockState, BlockPos, Block, Orientation, boolean)/call handleNeighborChanged", """
                    // CraftBukkit start
                    org.bukkit.event.block.BlockPhysicsEvent event = new org.bukkit.event.block.BlockPhysicsEvent(org.bukkit.craftbukkit.block.CraftBlock.at(level, pos), state.asBlockData(), org.bukkit.craftbukkit.block.CraftBlock.at(level, sourcePos)); // Paper - Add source block to BlockPhysicsEvent
                    level.getCraftServer().getPluginManager().callEvent(event);

                    if (event.isCancelled()) {
                        return;
                    }
                    // CraftBukkit end
        """);
        source.insert("before NeighborUpdater/executeUpdate(Level, BlockState, BlockPos, Block, Orientation, boolean)/t", """
                    // Spigot start
                } catch (StackOverflowError ex) {
                    level.lastPhysicsProblem = pos.immutable();
                    // Spigot end
        """);
    }
}
