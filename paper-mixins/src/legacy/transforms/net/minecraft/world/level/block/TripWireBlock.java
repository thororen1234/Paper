package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TripWireBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after TripWireBlock/getStateForPlacement(BlockPlaceContext)/ctx", """
                if (io.papermc.paper.configuration.GlobalConfiguration.get().blockUpdates.disableTripwireUpdates) return this.defaultBlockState(); // Paper - place tripwire without updating
        """);
        source.insert("after TripWireBlock/updateShape(BlockState, Direction, BlockState, LevelAccessor, BlockPos, BlockPos)/pos", """
                if (io.papermc.paper.configuration.GlobalConfiguration.get().blockUpdates.disableTripwireUpdates) return state; // Paper - prevent tripwire from updating
        """);
        source.insert("after TripWireBlock/onPlace(BlockState, Level, BlockPos, BlockState, boolean)/pos", """
                if (io.papermc.paper.configuration.GlobalConfiguration.get().blockUpdates.disableTripwireUpdates) return; // Paper - prevent adjacent tripwires from updating
        """);
        source.insert("after TripWireBlock/onRemove(BlockState, Level, BlockPos, BlockState, boolean)/pos", """
                if (io.papermc.paper.configuration.GlobalConfiguration.get().blockUpdates.disableTripwireUpdates) return; // Paper - prevent adjacent tripwires from updating
        """);
        source.insert("after TripWireBlock/playerWillDestroy(Level, BlockPos, BlockState, Player)/pos", """
                if (io.papermc.paper.configuration.GlobalConfiguration.get().blockUpdates.disableTripwireUpdates) return state; // Paper - prevent disarming tripwires
        """);
        source.insert("head TripWireBlock/updateSource(Level, BlockPos, BlockState)", """
                if (io.papermc.paper.configuration.GlobalConfiguration.get().blockUpdates.disableTripwireUpdates) return; // Paper - prevent adjacent tripwires from updating
        """);
        source.insert("after TripWireBlock/entityInside(BlockState, Level, BlockPos, Entity)/pos", """
                if (io.papermc.paper.configuration.GlobalConfiguration.get().blockUpdates.disableTripwireUpdates) return; // Paper - prevent tripwires from detecting collision
                if (!new io.papermc.paper.event.entity.EntityInsideBlockEvent(entity.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(world, pos)).callEvent()) { return; } // Paper - Add EntityInsideBlockEvent
        """);
        source.insert("after TripWireBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/pos", """
                if (io.papermc.paper.configuration.GlobalConfiguration.get().blockUpdates.disableTripwireUpdates) return; // Paper - prevent tripwire pressed check
        """);
    }
}
