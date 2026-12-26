package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TripWireBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after TripWireBlock/onRemove(BlockState, Level, BlockPos, BlockState, boolean)/call is", "after TripWireBlock/onRemove(BlockState, Level, BlockPos, BlockState, boolean)/type_cast", """
                    this.updateSource(world, pos, (BlockState) state.setValue(TripWireBlock.POWERED, true), true); // Paper - fix state inconsistency
        """);
        source.insert("head TripWireBlock/updateSource(Level, BlockPos, BlockState)", """
                // Paper start - fix state inconsistency
                this.updateSource(world, pos, state, false);
            }

            private void updateSource(Level world, BlockPos pos, BlockState state, boolean beingRemoved) {
                // Paper end
        """);
        source.replace("after TripWireBlock/updateSource(Level, BlockPos, BlockState)/equal_to", "after TripWireBlock/updateSource(Level, BlockPos, BlockState)/call calculateState", """
                                    this.hook.calculateState(world, blockposition1, iblockdata1, false, true, k, state, beingRemoved); // Paper - fix state inconsistency
        """);
        source.insert("after TripWireBlock/entityInside(BlockState, Level, BlockPos, Entity)/pos", """
                if (!new io.papermc.paper.event.entity.EntityInsideBlockEvent(entity.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(world, pos)).callEvent()) { return; } // Paper
        """);
    }
}
