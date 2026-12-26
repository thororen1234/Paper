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
        source.replace("ItemWorldMap/createFilledMapView(World, int, int, byte, boolean, boolean)/call a", """
                a(itemstack, world, i, j, b0, flag, flag1, ((WorldServer) world).dimension); // CraftBukkit - fixes Bukkit multiworld maps
        """);
        source.replace("ItemWorldMap/getSavedMap(ItemStack, World)/call b", """
                    worldmap = a(itemstack, world, world.getWorldData().b(), world.getWorldData().d(), 3, false, false, ((WorldServer) world).dimension); // CraftBukkit - fixes Bukkit multiworld maps
        """);
        source.replace("before ItemWorldMap/e(ItemStack)/return", "tail ItemWorldMap/e(ItemStack)", """
                return nbttagcompound != null && nbttagcompound.hasKeyOfType("map", 99) ? nbttagcompound.getInt("map") : -1; // CraftBukkit - make new maps for no tag
        """);
        source.replace("head ItemWorldMap/a(ItemStack, World, int, int, int, boolean, boolean, DimensionManager)", "after ItemWorldMap/a(ItemStack, World, int, int, int, boolean, boolean, DimensionManager)/l", """
                World worldMain = world.getServer().getServer().getWorldServer(DimensionManager.OVERWORLD); // CraftBukkit - store reference to primary world
                int l = worldMain.a(DimensionManager.OVERWORLD, "map"); // CraftBukkit - use primary world for maps
        """);
        source.replace("ItemWorldMap/a(ItemStack, World, int, int, int, boolean, boolean, DimensionManager)/type_cast", """
                worldMain.a(DimensionManager.OVERWORLD, worldmap.getId(), (PersistentBase) worldmap); // CraftBukkit - use primary world for maps
        """);
        source.insert("before ItemWorldMap/a(ItemStack, World, int, int, int, boolean, boolean, DimensionManager)/return", """

                // CraftBukkit start
                MapInitializeEvent event = new MapInitializeEvent(worldmap.mapView);
                Bukkit.getServer().getPluginManager().callEvent(event);
                // CraftBukkit end
        """);
        source.replace("after ItemWorldMap/a(GeneratorAccess, String)/s", "tail ItemWorldMap/a(GeneratorAccess, String)", """
                // CraftBukkit start - use primary world for maps and call event
                WorldMap worldmap = (WorldMap) MinecraftServer.getServer().getWorldServer(DimensionManager.OVERWORLD).a(DimensionManager.OVERWORLD, (id) -> {
                    // We only get here when the data file exists, but is not a valid map
                    WorldMap newMap = new WorldMap(id);
                    MapInitializeEvent event = new MapInitializeEvent(newMap.mapView);
                    Bukkit.getServer().getPluginManager().callEvent(event);
                    return newMap;
                }, s);
                return worldmap;
                // CraftBukkit end
        """);
        source.replace("head ItemWorldMap/a(World, Entity, WorldMap)", "before ItemWorldMap/a(World, Entity, WorldMap)/i", """
                // CraftBukkit - world.worldProvider -> ((WorldServer) world)
                if (((WorldServer) world).dimension == worldmap.map && entity instanceof EntityHuman) {
        """);
        source.replace("after ItemWorldMap/applySepiaFilter(World, ItemStack)/null_literal", "before ItemWorldMap/applySepiaFilter(World, ItemStack)/i", """
                    // CraftBukkit - world.worldProvider -> ((WorldServer) world)
                    if (((WorldServer) world).dimension == worldmap.map) {
        """);
    }
}
