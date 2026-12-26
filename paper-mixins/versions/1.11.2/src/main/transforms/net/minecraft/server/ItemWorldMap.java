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
        source.replace("head ItemWorldMap/a(World, double, double, byte, boolean, boolean)", "before ItemWorldMap/a(World, double, double, byte, boolean, boolean)/s", """
                World worldMain = world.getServer().getServer().worlds.get(0); // CraftBukkit - store reference to primary world
                ItemStack itemstack = new ItemStack(Items.FILLED_MAP, 1, worldMain.b("map")); // CraftBukkit - use primary world for maps
        """);
        source.replace("before ItemWorldMap/a(World, double, double, byte, boolean, boolean)/use PersistentBase", "before ItemWorldMap/a(World, double, double, byte, boolean, boolean)/use b0", """
                worldMain.a(s, (PersistentBase) worldmap); // CraftBukkit
        """);
        source.replace("ItemWorldMap/a(World, double, double, byte, boolean, boolean)/call getDimensionID", """
                worldmap.map = (byte) ((WorldServer) world).dimension; // CraftBukkit - use bukkit dimension
        """);
        source.insert("after ItemWorldMap/a(World, double, double, byte, boolean, boolean)/call c", """
                org.bukkit.craftbukkit.event.CraftEventFactory.callEvent(new org.bukkit.event.server.MapInitializeEvent(worldmap.mapView)); // CraftBukkit
        """);
        source.insert("before ItemWorldMap/getSavedMap(ItemStack, World)/s", """
                World worldMain = world.getServer().getServer().worlds.get(0); // CraftBukkit - store reference to primary world
        """);
        source.replace("after ItemWorldMap/getSavedMap(ItemStack, World)/s", "after ItemWorldMap/getSavedMap(ItemStack, World)/worldmap", """
                WorldMap worldmap = (WorldMap) worldMain.a(WorldMap.class, s); // CraftBukkit - use primary world for maps
        """);
        source.replace("after ItemWorldMap/getSavedMap(ItemStack, World)/equal_to", "after ItemWorldMap/getSavedMap(ItemStack, World)/call setData", """
                    itemstack.setData(worldMain.b("map")); // CraftBukkit - use primary world for maps
        """);
        source.replace("after ItemWorldMap/getSavedMap(ItemStack, World)/call d", "before ItemWorldMap/getSavedMap(ItemStack, World)/call c", """
                    worldmap.map = (byte) ((WorldServer) world).dimension; // CraftBukkit - fixes Bukkit multiworld maps
        """);
        source.replace("after ItemWorldMap/getSavedMap(ItemStack, World)/call c", "after ItemWorldMap/getSavedMap(ItemStack, World)/use PersistentBase", """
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
        source.insert("before ItemWorldMap/a(ItemStack, World, int)/call b", """
                world = world.getServer().getServer().worlds.get(0); // CraftBukkit - use primary world for maps
        """);
        source.insert("after ItemWorldMap/a(ItemStack, World, int)/use PersistentBase", """
                    // CraftBukkit start
                    MapInitializeEvent event = new MapInitializeEvent(worldmap1.mapView);
                    Bukkit.getServer().getPluginManager().callEvent(event);
                    // CraftBukkit end
        """);
        source.insert("before ItemWorldMap/b(ItemStack, World)/call b", """
                world = world.getServer().getServer().worlds.get(0); // CraftBukkit - use primary world for maps
        """);
        source.insert("after ItemWorldMap/b(ItemStack, World)/call a", """
                    // CraftBukkit start
                    MapInitializeEvent event = new MapInitializeEvent(worldmap1.mapView);
                    Bukkit.getServer().getPluginManager().callEvent(event);
                    // CraftBukkit end
        """);
    }
}
