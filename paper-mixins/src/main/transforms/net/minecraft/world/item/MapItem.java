package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MapItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("MapItem/update(Level, Entity, MapItemSavedData)/call getHoldingPlayer", """
                    MapItemSavedData.HoldingPlayer holdingPlayer = data.carriedByPlayers.get(player2); // Paper - Rework map holder tracking - do not create a holder without a reason
                    if (holdingPlayer == null) return; // Paper - Rework map holder tracking
        """);
        source.replace("MapItem/update(Level, Entity, MapItemSavedData)/use LevelChunk", """
                                    LevelChunk chunk = level.getChunkIfLoaded( // Paper - Maps shouldn't load chunks
        """);
        source.replace("MapItem/update(Level, Entity, MapItemSavedData)/call isEmpty [1/3]", """
                                    if (chunk != null && !chunk.isEmpty()) { // Paper - Maps shouldn't load chunks
        """);
        if (source.version().equals("26.3")) {
            source.replace("MapItem/renderBiomePreviewMap(ServerLevel, ItemStack)/call set", """
                                    Holder<Biome> biome = level.getUncachedNoiseBiome(net.minecraft.core.QuartPos.fromBlock((unscaledStartX + column) * scale), net.minecraft.core.QuartPos.fromBlock(biomeSampleY), net.minecraft.core.QuartPos.fromBlock((unscaledStartZ + row) * scale)); // Paper - Perf: Use seed based lookup for treasure maps
            """);
        } else {
            source.replace("MapItem/renderBiomePreviewMap(ServerLevel, ItemStack)/call set", """
                                    Holder<Biome> biome = level.getUncachedBiome((unscaledStartX + column) * scale, biomeSampleY, (unscaledStartZ + row) * scale); // Paper - Perf: Use seed based lookup for treasure maps
            """);
        }
        source.replace("MapItem/inventoryTick(ItemStack, ServerLevel, Entity, EquipmentSlot)/call tickCarriedBy", """
                        data.tickCarriedBy(player, itemStack); // Paper - Rework map holder tracking
        """);
    }
}
