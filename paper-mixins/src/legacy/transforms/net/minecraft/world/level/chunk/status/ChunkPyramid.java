package io.papermc.paper.transforms.net.minecraft.world.level.chunk.status;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChunkPyramid implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace(
            //? if >= 1.21.3 {
            "ChunkPyramid/builder [22/24]",
            //?} else {
            /*"after ChunkPyramid/builder [21/24]", "after ChunkPyramid/builder [22/24]",
            *///?}
            """
                .step(ChunkStatus.LIGHT, builder -> builder.setTask(ChunkStatusTasks::light)) // Paper - rewrite chunk system - starlight does not need neighbours
        """);
    }
}
