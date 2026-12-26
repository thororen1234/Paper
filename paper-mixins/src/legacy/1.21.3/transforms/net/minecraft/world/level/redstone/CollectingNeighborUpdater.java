package io.papermc.paper.transforms.net.minecraft.world.level.redstone;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CollectingNeighborUpdater implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("CollectingNeighborUpdater/MultiNeighborUpdate/runNext(Level)/use blockState",
        //? if >= 1.21.4 {
            """
                    NeighborUpdater.executeUpdate(level, blockState, blockPos, this.sourceBlock, orientation, false, this.sourcePos); // Paper - Add source block to BlockPhysicsEvent
        """);
        //?} else {
        /*    """
                    NeighborUpdater.executeUpdate(world, blockState, blockPos, this.sourceBlock, orientation, false, this.sourcePos); // Paper - Add source block to BlockPhysicsEvent
        """);
        *///?}
    }
}
