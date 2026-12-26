package io.papermc.paper.transforms.net.minecraft.world.level.redstone;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NeighborUpdater implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head NeighborUpdater/executeUpdate(Level, BlockState, BlockPos, Block, Orientation, boolean)", """
                // Paper start - Add source block to BlockPhysicsEvent
                executeUpdate(world, state, pos, sourceBlock, orientation, notify, pos);
            }

            static void executeUpdate(Level world, BlockState state, BlockPos pos, Block sourceBlock, @Nullable Orientation orientation, boolean notify, BlockPos sourcePos) {
                // Paper end - Add source block to BlockPhysicsEvent
        """);
        source.replace("NeighborUpdater/executeUpdate(Level, BlockState, BlockPos, Block, Orientation, boolean)/event", """
                        BlockPhysicsEvent event = new BlockPhysicsEvent(CraftBlock.at(world, pos), CraftBlockData.fromData(state), CraftBlock.at(world, sourcePos)); // Paper - Add source block to BlockPhysicsEvent
        """);
    }
}
