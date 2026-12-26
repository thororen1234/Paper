package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MapItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before MapItem/update(Level, Entity, MapItemSavedData)/chunk", "before MapItem/update(Level, Entity, MapItemSavedData)/i11", """
                                    LevelChunk chunk = level.getChunkIfLoaded(SectionPos.blockToSectionCoord(i9), SectionPos.blockToSectionCoord(i10)); // Paper - Maps shouldn't load chunks
                                    if (chunk != null && !chunk.isEmpty()) { // Paper - Maps shouldn't load chunks
        """);
        source.replace("MapItem/renderBiomePreviewMap(ServerLevel, ItemStack)/biome", """
                                Holder<Biome> biome = serverLevel.getUncachedNoiseBiome((i3 + i6) * i, 0, (i4 + i5) * i); // Paper - Perf: Use seed based lookup for treasure maps
        """);
    }
}
