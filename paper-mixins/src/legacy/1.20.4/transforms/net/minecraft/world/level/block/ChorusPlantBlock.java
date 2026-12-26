package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChorusPlantBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ChorusPlantBlock/getStateForPlacement(BlockPlaceContext)/ctx", """
                if (io.papermc.paper.configuration.GlobalConfiguration.get().blockUpdates.disableChorusPlantUpdates) return this.defaultBlockState(); // Paper - add option to disable block updates
        """);
        source.insert("after ChorusPlantBlock/updateShape(BlockState, Direction, BlockState, LevelAccessor, BlockPos, BlockPos)/pos", """
                if (io.papermc.paper.configuration.GlobalConfiguration.get().blockUpdates.disableChorusPlantUpdates) return state; // Paper - add option to disable block updates
        """);
        source.insert("after ChorusPlantBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/pos", """
                if (io.papermc.paper.configuration.GlobalConfiguration.get().blockUpdates.disableChorusPlantUpdates) return; // Paper - add option to disable block updates
        """);
        source.insert("after ChorusPlantBlock/canSurvive(BlockState, LevelReader, BlockPos)/pos", """
                if (io.papermc.paper.configuration.GlobalConfiguration.get().blockUpdates.disableChorusPlantUpdates) return true; // Paper - add option to disable block updates
        """);
    }
}
