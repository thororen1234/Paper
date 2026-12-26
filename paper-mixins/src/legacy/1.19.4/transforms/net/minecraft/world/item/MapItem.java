package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MapItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before MapItem/getMapId(ItemStack)/return", "tail MapItem/getMapId(ItemStack)", """
                return nbttagcompound != null && nbttagcompound.contains("map", 99) ? nbttagcompound.getInt("map") : null; // CraftBukkit - make new maps for no tag // Paper - don't return invalid ID
        """);
        source.replace("MapItem/update(Level, Entity, MapItemSavedData)/chunk", """
                                    LevelChunk chunk = world.getChunkIfLoaded(SectionPos.blockToSectionCoord(j2), SectionPos.blockToSectionCoord(k2)); // Paper - Maps shouldn't load chunks
        """);
        source.replace("before MapItem/update(Level, Entity, MapItemSavedData)/if [5/15]", "before MapItem/update(Level, Entity, MapItemSavedData)/l2", """
                                    if (chunk != null && !chunk.isEmpty()) { // Paper - Maps shouldn't load chunks
        """);
        source.replace("after MapItem/renderBiomePreviewMap(ServerLevel, ItemStack)/i1", "after MapItem/renderBiomePreviewMap(ServerLevel, ItemStack)/new BlockPos.MutableBlockPos", "");
        source.replace("MapItem/renderBiomePreviewMap(ServerLevel, ItemStack)/holder",
        //? if >= 1.20.4 {
            """
                                Holder<Biome> holder = world.getUncachedNoiseBiome((l + k1) * i, 0, (i1 + j1) * i); // Paper - Perf: Use seed based lookup for treasure maps
        """);
        //?} else {
        /*    """
                                Holder<Biome> holder = world.getUncachedNoiseBiome((l + k1) * i, 0, (i1 + j1) * i); // Paper
        """);
        *///?}
    }
}
