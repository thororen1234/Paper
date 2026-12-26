package io.papermc.paper.transforms.net.minecraft.world.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChunkPos implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ChunkPos/x", """
        // Paper start
        public record ChunkPos(int x, int z, long longKey) {
            public ChunkPos(int x, int z) {
                this(x, z, pack(x, z));
            }

            public ChunkPos {
                longKey = pack(x, z); // override if people mess around with longKey
            }
            // Paper end
        """);
        source.replace("ChunkPos/pack()/call pack", "        return this.longKey; // Paper\n");
    }
}
