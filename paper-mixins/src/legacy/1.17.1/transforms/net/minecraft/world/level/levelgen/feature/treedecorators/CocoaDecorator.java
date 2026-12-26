package io.papermc.paper.transforms.net.minecraft.world.level.levelgen.feature.treedecorators;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CocoaDecorator implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after CocoaDecorator/place(LevelSimulatedReader, BiConsumer<BlockPos, BlockState>, Random, List<BlockPos>, List<BlockPos>)/world", """
                if (logPositions.isEmpty()) return; // Paper
        """);
    }
}
