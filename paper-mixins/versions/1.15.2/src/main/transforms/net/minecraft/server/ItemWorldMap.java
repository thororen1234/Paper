package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemWorldMap implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """

        // CraftBukkit start
        import org.bukkit.Bukkit;
        import org.bukkit.event.server.MapInitializeEvent;
        // CraftBukkit end
        """);
        source.replace("before ItemWorldMap/e(ItemStack)/return", "tail ItemWorldMap/e(ItemStack)", """
                return nbttagcompound != null && nbttagcompound.hasKeyOfType("map", 99) ? nbttagcompound.getInt("map") : -1; // CraftBukkit - make new maps for no tag
        """);
        source.insert("before ItemWorldMap/a(ItemStack, World, int, int, int, boolean, boolean, DimensionManager)/return", """

                // CraftBukkit start
                MapInitializeEvent event = new MapInitializeEvent(worldmap.mapView);
                Bukkit.getServer().getPluginManager().callEvent(event);
                // CraftBukkit end
        """);
        source.replace("ItemWorldMap/a(World, Entity, WorldMap)/chunk", """
                                    Chunk chunk = world.getChunkIfLoaded(new BlockPosition(k2, 0, l2)); // Paper - Maps shouldn't load chunks
        """);
        source.replace("before ItemWorldMap/a(World, Entity, WorldMap)/if [5/16]", "before ItemWorldMap/a(World, Entity, WorldMap)/call getPos", """
                                    if (chunk != null && !chunk.isEmpty()) { // Paper - Maps shouldn't load chunks
        """);
        source.replace("ItemWorldMap/applySepiaFilter(WorldServer, ItemStack)/call getBiome", """
                                abiomebase[l * 128 * i + i1] = worldserver.getBiomeBySeed((j / i - 64) * i + i1, 0, (k / i - 64) * i + l); // Paper
        """);
    }
}
