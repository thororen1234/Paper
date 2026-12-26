package io.papermc.paper.transforms.net.minecraft.world.level.chunk.storage;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RegionFileVersion implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head RegionFileVersion", "after RegionFileVersion/VERSIONS", """
            public static final Int2ObjectMap<RegionFileVersion> VERSIONS = new Int2ObjectOpenHashMap<>(); // Paper - private -> public
        """);
    }
}
