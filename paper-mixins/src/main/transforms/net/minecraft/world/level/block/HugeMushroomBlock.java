package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class HugeMushroomBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before HugeMushroomBlock/getStateForPlacement(BlockPlaceContext)/call getLevel", """
                if (io.papermc.paper.configuration.GlobalConfiguration.get().blockUpdates.disableMushroomBlockUpdates) return this.defaultBlockState(); // Paper - add option to disable block updates
        """);
        source.insert("before HugeMushroomBlock/updateShape(BlockState, LevelReader, ScheduledTickAccess, BlockPos, Direction, BlockPos, BlockState, RandomSource)/call is", """
                if (io.papermc.paper.configuration.GlobalConfiguration.get().blockUpdates.disableMushroomBlockUpdates) return state; // Paper - add option to disable block updates
        """);
        source.insert("before HugeMushroomBlock/rotate(BlockState, Rotation)/call setValue", """
                if (io.papermc.paper.configuration.GlobalConfiguration.get().blockUpdates.disableMushroomBlockUpdates) return state; // Paper - add option to disable block updates
        """);
        source.insert("before HugeMushroomBlock/mirror(BlockState, Mirror)/call setValue", """
                if (io.papermc.paper.configuration.GlobalConfiguration.get().blockUpdates.disableMushroomBlockUpdates) return state; // Paper - add option to disable block updates
        """);
    }
}
