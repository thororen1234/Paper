package io.papermc.paper.transforms.net.minecraft.world.level.chunk;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChunkStatus implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ChunkStatus/byName(String)", """
            // Paper start
            public static ChunkStatus getStatus(String name) {
                try {
                    // We need this otherwise we return EMPTY for invalid names
                    ResourceLocation key = new ResourceLocation(name);
                    return Registry.CHUNK_STATUS.getOptional(key).orElse(null);
                } catch (Exception ex) {
                    return null; // invalid name
                }
            }
            // Paper end
        """);
    }
}
