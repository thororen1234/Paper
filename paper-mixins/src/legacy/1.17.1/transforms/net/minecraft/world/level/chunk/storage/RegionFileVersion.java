package io.papermc.paper.transforms.net.minecraft.world.level.chunk.storage;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RegionFileVersion implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head RegionFileVersion", "after RegionFileVersion/VERSIONS",
        //? if >= 1.19.4 {
            """
            public static final Int2ObjectMap<RegionFileVersion> VERSIONS = new Int2ObjectOpenHashMap<>(); // Paper - private -> public
        """);
        //?} else {
        /*    """
            public static final Int2ObjectMap<RegionFileVersion> VERSIONS = new Int2ObjectOpenHashMap<>(); // Paper - public
        """);
        *///?}
    }
}
