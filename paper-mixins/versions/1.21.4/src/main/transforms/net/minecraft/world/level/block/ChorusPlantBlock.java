package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChorusPlantBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head ChorusPlantBlock/getStateForPlacement(BlockPlaceContext)/block", """
                if (io.papermc.paper.configuration.GlobalConfiguration.get().blockUpdates.disableChorusPlantUpdates) return this.defaultBlockState(); // Paper - add option to disable block updates
        """);
        source.insert("before ChorusPlantBlock/updateShape(BlockState, LevelReader, ScheduledTickAccess, BlockPos, Direction, BlockPos, BlockState, RandomSource)/if", """
                if (io.papermc.paper.configuration.GlobalConfiguration.get().blockUpdates.disableChorusPlantUpdates) return state; // Paper - add option to disable block updates
        """);
        source.insert("before ChorusPlantBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/if", """
                if (io.papermc.paper.configuration.GlobalConfiguration.get().blockUpdates.disableChorusPlantUpdates) return; // Paper - add option to disable block updates
        """);
        source.insert("before ChorusPlantBlock/canSurvive(BlockState, LevelReader, BlockPos)/blockState", """
                if (io.papermc.paper.configuration.GlobalConfiguration.get().blockUpdates.disableChorusPlantUpdates) return true; // Paper - add option to disable block updates
        """);
    }
}
