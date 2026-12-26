package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class HugeMushroomBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after HugeMushroomBlock/getStateForPlacement(BlockPlaceContext)/ctx", """
                if (io.papermc.paper.configuration.GlobalConfiguration.get().blockUpdates.disableMushroomBlockUpdates) return this.defaultBlockState(); // Paper - add option to disable block updates
        """);
        source.insert("after HugeMushroomBlock/updateShape(BlockState, Direction, BlockState, LevelAccessor, BlockPos, BlockPos)/pos", """
                if (io.papermc.paper.configuration.GlobalConfiguration.get().blockUpdates.disableMushroomBlockUpdates) return state; // Paper - add option to disable block updates
        """);
        source.insert("head HugeMushroomBlock/rotate(BlockState, Rotation)/block", """
                if (io.papermc.paper.configuration.GlobalConfiguration.get().blockUpdates.disableMushroomBlockUpdates) return state; // Paper - add option to disable block updates
        """);
        source.insert("head HugeMushroomBlock/mirror(BlockState, Mirror)/block", """
                if (io.papermc.paper.configuration.GlobalConfiguration.get().blockUpdates.disableMushroomBlockUpdates) return state; // Paper - add option to disable block updates
        """);
    }
}
