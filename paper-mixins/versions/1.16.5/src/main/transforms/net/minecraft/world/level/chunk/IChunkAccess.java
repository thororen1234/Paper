package io.papermc.paper.transforms.net.minecraft.world.level.chunk;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class IChunkAccess implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before IChunkAccess/setType(BlockPosition, IBlockData, boolean)", """
            // Paper start
            default boolean generateFlatBedrock() {
                if (this instanceof ProtoChunk) {
                    return ((ProtoChunk)this).world.paperConfig.generateFlatBedrock;
                } else if (this instanceof Chunk) {
                    return ((Chunk)this).world.paperConfig.generateFlatBedrock;
                } else {
                    return false;
                }
            }
            // Paper end

            IBlockData getType(final int x, final int y, final int z); // Paper
        """);
    }
}
