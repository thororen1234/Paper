package io.papermc.paper.transforms.net.minecraft.world.level.gameevent;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DynamicGameEventListener implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("DynamicGameEventListener/ifChunkExists(LevelReader, SectionPos, Consumer<GameEventListenerRegistry>)/call x",
        //? if >= 1.20.4 {
            """
                    ChunkAccess chunkAccess = world.getChunkIfLoadedImmediately(sectionPos.getX(), sectionPos.getZ()); // Paper - Perf: can cause sync loads while completing a chunk, resulting in deadlock
        """);
        //?} else {
        /*    """
                    ChunkAccess chunkAccess = world.getChunkIfLoadedImmediately(sectionPos.getX(), sectionPos.getZ()); // Paper - can cause sync loads while completing a chunk, resulting in deadlock
        """);
        *///?}
    }
}
