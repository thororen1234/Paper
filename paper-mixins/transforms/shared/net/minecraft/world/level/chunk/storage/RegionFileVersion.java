package io.papermc.paper.transforms.net.minecraft.world.level.chunk.storage;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RegionFileVersion implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("RegionFileVersion/VERSIONS", """
            public static final Int2ObjectMap<RegionFileVersion> VERSIONS = new Int2ObjectOpenHashMap<>(); // Paper - rewrite chunk system; private -> public
        """);
        source.replace("RegionFileVersion/new GZIPInputStream", """
                new RegionFileVersion(1, "gzip", in -> new FastBufferedInputStream(new GZIPInputStream(in)), out -> new BufferedOutputStream(new GZIPOutputStream(out))) // Paper - Enable for Configurable region compression format
        """);
    }
}
