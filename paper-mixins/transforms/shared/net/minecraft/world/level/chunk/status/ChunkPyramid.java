package io.papermc.paper.transforms.net.minecraft.world.level.chunk.status;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChunkPyramid implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.3")) {
            source.replace("ChunkPyramid/call setTask [12/13]", """
                    .step(ChunkStatus.LIGHT, s -> s.setTask(ChunkStatusTasks::light)) // Paper - rewrite chunk system - starlight does not need neighbours
            """);
        } else {
            source.replace("ChunkPyramid/call setTask [14/15]", """
                    .step(ChunkStatus.LIGHT, s -> s.setTask(ChunkStatusTasks::light)) // Paper - rewrite chunk system - starlight does not need neighbours
            """);
        }
    }
}
