package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MapItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after MapItem/update(Level, Entity, MapItemSavedData)/multiset", "before MapItem/update(Level, Entity, MapItemSavedData)/t", """
                                    LevelChunk levelChunk = world.getChunkIfLoaded(SectionPos.blockToSectionCoord(r), SectionPos.blockToSectionCoord(s)); // Paper - Maps shouldn't load chunks
                                    if (levelChunk != null && !levelChunk.isEmpty()) { // Paper - Maps shouldn't load chunks
        """);
        source.replace("after MapItem/renderBiomePreviewMap(ServerLevel, ItemStack)/o", "after MapItem/renderBiomePreviewMap(ServerLevel, ItemStack)/holder", """
                                Holder<Biome> holder = world.getUncachedNoiseBiome((l + o) * i, 0, (m + n) * i); // Paper - Perf: Use seed based lookup for treasure maps
        """);
    }
}
