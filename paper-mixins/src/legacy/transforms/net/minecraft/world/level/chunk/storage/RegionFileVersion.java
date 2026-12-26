package io.papermc.paper.transforms.net.minecraft.world.level.chunk.storage;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RegionFileVersion implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace(
            //? if >= 1.21.3 {
            "RegionFileVersion/VERSIONS",
            //?} else {
            /*"after RegionFileVersion/LOGGER", "after RegionFileVersion/VERSIONS",
            *///?}
            """
            public static final Int2ObjectMap<RegionFileVersion> VERSIONS = new Int2ObjectOpenHashMap<>(); // Paper - private -> public
        """);
        source.insert("before RegionFileVersion/<init>(int, String, RegionFileVersion.StreamWrapper<InputStream>, RegionFileVersion.StreamWrapper<OutputStream>)", """
            // Paper start - Configurable region compression format
            public static RegionFileVersion getCompressionFormat() {
                return switch (io.papermc.paper.configuration.GlobalConfiguration.get().unsupportedSettings.compressionFormat) {
                    case GZIP -> VERSION_GZIP;
                    case ZLIB -> VERSION_DEFLATE;
                    case NONE -> VERSION_NONE;
                };
            }
            // Paper end - Configurable region compression format
        """);
    }
}
