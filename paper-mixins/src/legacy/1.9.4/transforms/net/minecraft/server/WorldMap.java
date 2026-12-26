package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldMap implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access Lists", """
        import com.google.common.base.Charsets;
        """);
        source.insert("after use javax", """

        // CraftBukkit start
        import java.util.UUID;

        import org.bukkit.craftbukkit.CraftServer;
        import org.bukkit.craftbukkit.CraftWorld;
        import org.bukkit.craftbukkit.map.CraftMapView;
        // CraftBukkit end
        """);
        source.replace("after WorldMap/h", "after WorldMap/decorations",
        //? if >= 1.10.2 {
            """
            public final Map<EntityHuman, WorldMap.WorldMapHumanTracker> j = Maps.newHashMap(); // Spigot
            public Map<UUID, MapIcon> decorations = Maps.newLinkedHashMap(); // Spigot
            private org.bukkit.craftbukkit.map.RenderData vanillaRender = new org.bukkit.craftbukkit.map.RenderData(); // Paper

            // CraftBukkit start
            public final CraftMapView mapView;
            private CraftServer server;
            private UUID uniqueId = null;
            // CraftBukkit end
        """);
        //?} else {
        /*    """
            public Map<EntityHuman, WorldMap.WorldMapHumanTracker> j = Maps.newHashMap(); // Spigot
            public Map<UUID, MapIcon> decorations = Maps.newLinkedHashMap(); // Spigot
            private org.bukkit.craftbukkit.map.RenderData vanillaRender = new org.bukkit.craftbukkit.map.RenderData(); // Paper

            // CraftBukkit start
            public final CraftMapView mapView;
            private CraftServer server;
            private UUID uniqueId = null;
            // CraftBukkit end
        """);
        *///?}
        source.insert("tail WorldMap/<init>(String)", """
                // CraftBukkit start
                mapView = new CraftMapView(this);
                server = (CraftServer) org.bukkit.Bukkit.getServer();
                vanillaRender.buffer = colors; // Paper
                // CraftBukkit end
        """);
        source.replace("head WorldMap/a(NBTTagCompound)", "after WorldMap/a(NBTTagCompound)/access map", """
                // CraftBukkit start
                byte dimension = nbttagcompound.getByte("dimension");

                if (dimension >= 10) {
                    long least = nbttagcompound.getLong("UUIDLeast");
                    long most = nbttagcompound.getLong("UUIDMost");

                    if (least != 0L && most != 0L) {
                        this.uniqueId = new UUID(most, least);

                        CraftWorld world = (CraftWorld) server.getWorld(this.uniqueId);
                        // Check if the stored world details are correct.
                        if (world == null) {
                            /* All Maps which do not have their valid world loaded are set to a dimension which hopefully won't be reached.
                               This is to prevent them being corrupted with the wrong map data. */
                            dimension = 127;
                        } else {
                            dimension = (byte) world.getHandle().dimension;
                        }
                    }
                }

                this.map = dimension;
                // CraftBukkit end
        """);
        source.insert("after WorldMap/a(NBTTagCompound)/if [2/4]", """
                vanillaRender.buffer = colors; // Paper
        """);
        source.insert("head WorldMap/b(NBTTagCompound)", """
                // CraftBukkit start
                if (this.map >= 10) {
                    if (this.uniqueId == null) {
                        for (org.bukkit.World world : server.getWorlds()) {
                            CraftWorld cWorld = (CraftWorld) world;
                            if (cWorld.getHandle().dimension == this.map) {
                                this.uniqueId = cWorld.getUID();
                                break;
                            }
                        }
                    }
                    /* Perform a second check to see if a matching world was found, this is a necessary
                       change incase Maps are forcefully unlinked from a World and lack a UID.*/
                    if (this.uniqueId != null) {
                        nbttagcompound.setLong("UUIDLeast", this.uniqueId.getLeastSignificantBits());
                        nbttagcompound.setLong("UUIDMost", this.uniqueId.getMostSignificantBits());
                    }
                }
                // CraftBukkit end
        """);
        source.insert("before WorldMap/a(EntityHuman, ItemStack)",
        //? if >= 1.10.2 {
            """
            public void updateSeenPlayers(EntityHuman entityhuman, ItemStack itemstack) { a(entityhuman, itemstack); } // Paper - OBFHELPER
        """);
        //?} else {
        /*    """
            public void updateSeenPlayers(EntityHuman entityhuman, ItemStack itemstack) { a(entityhuman, itemstack); } // Paper // OBFHELPER
        """);
        *///?}
        source.replace("head WorldMap/a(EntityHuman, ItemStack)/block [3/11]", "tail WorldMap/a(EntityHuman, ItemStack)/block [3/11]", """
                    this.decorations.remove(entityhuman.getUniqueID()); // Spigot
        """);
        source.replace("after WorldMap/a(EntityHuman, ItemStack)/equal_to", "after WorldMap/a(EntityHuman, ItemStack)/access yaw", """
                            this.a(0, worldmap_worldmaphumantracker1.trackee.world, worldmap_worldmaphumantracker1.trackee.getUniqueID(), worldmap_worldmaphumantracker1.trackee.locX, worldmap_worldmaphumantracker1.trackee.locZ, (double) worldmap_worldmaphumantracker1.trackee.yaw); // Spigot
        """);
        source.replace("WorldMap/a(EntityHuman, ItemStack)/plus", """
                    this.a(1, entityhuman.world, UUID.nameUUIDFromBytes(("frame-" + entityitemframe.getId()).getBytes(Charsets.US_ASCII)), (double) blockposition.getX(), (double) blockposition.getZ(), (double) (entityitemframe.direction.get2DRotationValue() * 90)); // Spigot
        """);
        source.replace("before WorldMap/a(EntityHuman, ItemStack)/if [7/7]", "after WorldMap/a(EntityHuman, ItemStack)/call getByte", """
                        // Spigot - start
                        UUID uuid = UUID.nameUUIDFromBytes(nbttagcompound.getString("id").getBytes(Charsets.US_ASCII));
                        if (!this.decorations.containsKey(uuid)) {
                            this.a(nbttagcompound.getByte("type"), entityhuman.world, uuid, nbttagcompound.getDouble("x"), nbttagcompound.getDouble("z"), nbttagcompound.getDouble("rot"));
                        // Spigot - end
        """);
        source.replace("before WorldMap/a(int, World, String, double, double, double)", "head WorldMap/a(int, World, String, double, double, double)", """
            private void a(int i, World world, UUID s, double d0, double d1, double d2) {
        """);
        source.insert("before WorldMap/WorldMapHumanTracker/trackee", """
                // Paper start
                private void addSeenPlayers(java.util.Collection<MapIcon> icons) {
                    org.bukkit.entity.Player player = (org.bukkit.entity.Player) trackee.getBukkitEntity();
                    WorldMap.this.decorations.forEach((uuid, mapIcon) -> {
                        // If this cursor is for a player check visibility with vanish system
                        org.bukkit.entity.Player other = org.bukkit.Bukkit.getPlayer(uuid); // Spigot
                        if (other == null || player.canSee(other)) {
                            icons.add(mapIcon);
                        }
                    });
                }
                private boolean shouldUseVanillaMap() {
                    return mapView.getRenderers().size() == 1 && mapView.getRenderers().get(0).getClass() == org.bukkit.craftbukkit.map.CraftMapRenderer.class;
                }
                // Paper stop
        """);
        source.insert("head WorldMap/WorldMapHumanTracker/a(ItemStack)", """
                    // CraftBukkit start
                    if (!this.d && this.i % 5 != 0) { this.i++; return null; } // Paper - this won't end up sending, so don't render it!
                    boolean vanillaMaps = shouldUseVanillaMap(); // Paper
                    org.bukkit.craftbukkit.map.RenderData render = !vanillaMaps ? WorldMap.this.mapView.render((org.bukkit.craftbukkit.entity.CraftPlayer) this.trackee.getBukkitEntity()) : WorldMap.this.vanillaRender; // CraftBukkit // Paper

                    java.util.Collection<MapIcon> icons = new java.util.ArrayList<MapIcon>();
                    if (vanillaMaps) addSeenPlayers(icons); // Paper

                    for ( org.bukkit.map.MapCursor cursor : render.cursors) {

                        if (cursor.isVisible()) {
                            icons.add(new MapIcon(cursor.getRawType(), cursor.getX(), cursor.getY(), cursor.getDirection()));
                        }
                    }

        """);
        source.replace("WorldMap/WorldMapHumanTracker/a(ItemStack)/plus", """
                        // PAIL: this.e
                        return new PacketPlayOutMap(itemstack.getData(), WorldMap.this.scale, WorldMap.this.track, icons, render.buffer, this.e, this.f, this.g + 1 - this.e, this.h + 1 - this.f);
        """);
        source.replace("WorldMap/WorldMapHumanTracker/a(ItemStack)/equal_to", """
                        return this.i++ % 5 == 0 ? new PacketPlayOutMap(itemstack.getData(), WorldMap.this.scale, WorldMap.this.track, icons, render.buffer, 0, 0, 0, 0) : null;
        """);
        source.insert("tail WorldMap/WorldMapHumanTracker/a(ItemStack)", """
                    // CraftBukkit end
        """);
    }
}
