package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemWorldMap implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access Multisets", """

        // CraftBukkit start
        import org.bukkit.Bukkit;
        import org.bukkit.event.server.MapInitializeEvent;
        // CraftBukkit end
        """);
        source.insert("head ItemWorldMap/getSavedMap(ItemStack, World)", """
                World worldMain = world.getServer().getServer().worlds.get(0); // CraftBukkit - store reference to primary world
        """);
        source.replace("after ItemWorldMap/getSavedMap(ItemStack, World)/s", "after ItemWorldMap/getSavedMap(ItemStack, World)/worldmap", """
                WorldMap worldmap = (WorldMap) worldMain.a(WorldMap.class, s); // CraftBukkit - use primary world for maps
        """);
        source.replace("ItemWorldMap/getSavedMap(ItemStack, World)/call b", """
                    itemstack.setData(worldMain.b("map")); // CraftBukkit - use primary world for maps
        """);
        source.replace("after ItemWorldMap/getSavedMap(ItemStack, World)/call e", "after ItemWorldMap/getSavedMap(ItemStack, World)/call getDimension", """
                    worldmap.map = (byte) ((WorldServer) world).dimension; // CraftBukkit - fixes Bukkit multiworld maps
        """);
        source.replace("ItemWorldMap/getSavedMap(ItemStack, World)/use PersistentBase", """
                    worldMain.a(s, (PersistentBase) worldmap); // CraftBukkit - use primary world for maps

                    // CraftBukkit start
                    MapInitializeEvent event = new MapInitializeEvent(worldmap.mapView);
                    Bukkit.getServer().getPluginManager().callEvent(event);
                    // CraftBukkit end
        """);
        source.replace("head ItemWorldMap/a(World, Entity, WorldMap)", "before ItemWorldMap/a(World, Entity, WorldMap)/i", """
                // CraftBukkit - world.worldProvider -> ((WorldServer) world)
                if (((WorldServer) world).dimension == worldmap.map && entity instanceof EntityHuman) {
        """);
        source.insert("before ItemWorldMap/d(ItemStack, World, EntityHuman)/call b", """
                    world = world.getServer().getServer().worlds.get(0); // CraftBukkit - use primary world for maps

        """);
        source.insert("after ItemWorldMap/d(ItemStack, World, EntityHuman)/use PersistentBase", """

                    // CraftBukkit start
                    MapInitializeEvent event = new MapInitializeEvent(worldmap1.mapView);
                    Bukkit.getServer().getPluginManager().callEvent(event);
                    // CraftBukkit end
        """);
    }
}
