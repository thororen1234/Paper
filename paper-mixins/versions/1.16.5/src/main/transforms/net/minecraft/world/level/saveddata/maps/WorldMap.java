package io.papermc.paper.transforms.net.minecraft.world.level.saveddata.maps;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldMap implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access NBTBase", """
        import net.minecraft.nbt.NBTNumber;
        """);
        source.insert("before access chat", """
        import net.minecraft.nbt.NBTTagString;
        """);
        source.insert("before WorldMap", """
        // CraftBukkit start
        import io.papermc.paper.adventure.PaperAdventure; // Paper
        import java.util.UUID;

        import org.bukkit.craftbukkit.CraftServer;
        import org.bukkit.craftbukkit.CraftWorld;
        import org.bukkit.craftbukkit.map.CraftMapView;
        import org.bukkit.craftbukkit.util.CraftChatMessage;
        // CraftBukkit end

        """);
        source.insert("after WorldMap/n", """
            private org.bukkit.craftbukkit.map.RenderData vanillaRender = new org.bukkit.craftbukkit.map.RenderData(); // Paper

            // CraftBukkit start
            public final CraftMapView mapView;
            private CraftServer server;
            private UUID uniqueId = null;
            // CraftBukkit end
        """);
        source.insert("tail WorldMap/<init>(String)", """
                // CraftBukkit start
                mapView = new CraftMapView(this);
                server = (CraftServer) org.bukkit.Bukkit.getServer();
                vanillaRender.buffer = colors; // Paper
                // CraftBukkit end
        """);
        source.replace("after WorldMap/a(NBTTagCompound)/modifiers", "before WorldMap/a(NBTTagCompound)/logger", """
                // Paper start - fix "Not a string" spam
                NBTBase dimension = nbttagcompound.get("dimension");
                if (dimension instanceof NBTNumber && ((NBTNumber) dimension).asInt() >= CraftWorld.CUSTOM_DIMENSION_OFFSET) {
                    long least = nbttagcompound.getLong("UUIDLeast");
                    long most = nbttagcompound.getLong("UUIDMost");

                    if (least != 0L && most != 0L) {
                        this.uniqueId = new UUID(most, least);
                        CraftWorld world = (CraftWorld) server.getWorld(this.uniqueId);
                        if (world != null) {
                            dimension = NBTTagString.create("minecraft:" + world.getName().toLowerCase(java.util.Locale.ENGLISH));
                        } else {
                            dimension = NBTTagString.create("bukkit:_invalidworld_");
                        }
                    } else {
                        dimension = NBTTagString.create("bukkit:_invalidworld_");
                    }
                }
                DataResult<ResourceKey<World>> dataresult = DimensionManager.a(new Dynamic(DynamicOpsNBT.a, dimension)); // CraftBukkit - decompile error
                // Paper end - fix "Not a string" spam
        """);
        source.replace("after WorldMap/a(NBTTagCompound)/call getClass", "after WorldMap/a(NBTTagCompound)/return", """
                // CraftBukkit start
                this.map = (ResourceKey) dataresult.resultOrPartial(logger::error).orElseGet(() -> {
                    long least = nbttagcompound.getLong("UUIDLeast");
                    long most = nbttagcompound.getLong("UUIDMost");

                    if (least != 0L && most != 0L) {
                        this.uniqueId = new UUID(most, least);

                        CraftWorld world = (CraftWorld) server.getWorld(this.uniqueId);
                        // Check if the stored world details are correct.
                        if (world == null) {
                            /* All Maps which do not have their valid world loaded are set to a dimension which hopefully won't be reached.
                               This is to prevent them being corrupted with the wrong map data. */
                            // PAIL: Use Vanilla exception handling for now
                        } else {
                            return world.getHandle().getDimensionKey();
                        }
                    }
                    throw new IllegalArgumentException("Invalid map dimension: " + nbttagcompound.get("dimension"));
                    // CraftBukkit end
        """);
        source.insert("after WorldMap/a(NBTTagCompound)/block [4/5]", """
                this.vanillaRender.buffer = colors; // Paper
        """);
        source.replace("after WorldMap/b(NBTTagCompound)/modifiers", "before WorldMap/b(NBTTagCompound)/logger", """
                DataResult<NBTBase> dataresult = MinecraftKey.a.encodeStart(DynamicOpsNBT.a, this.map.a()); // CraftBukkit - decompile error
        """);
        source.insert("after WorldMap/b(NBTTagCompound)/call ifPresent", """
                // CraftBukkit start
                if (true) {
                    if (this.uniqueId == null) {
                        for (org.bukkit.World world : server.getWorlds()) {
                            CraftWorld cWorld = (CraftWorld) world;
                            if (cWorld.getHandle().getDimensionKey() == this.map) {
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
        source.insert("before WorldMap/a(EntityHuman, ItemStack)", """
            public void updateSeenPlayers(EntityHuman entityhuman, ItemStack itemstack) { this.a(entityhuman, itemstack); } // Paper - OBFHELPER
        """);
        source.insert("before WorldMap/a(EntityHuman, ItemStack)/call getX", """
                    // Paper start
                    if (this.decorations.size() < entityhuman.world.paperConfig.mapItemFrameCursorLimit) {
        """);
        source.insert("after WorldMap/a(EntityHuman, ItemStack)/use worldmapframe1", """
                    }
                    // Paper end
        """);
        source.insert("before WorldMap/WorldMapHumanTracker/trackee", """
                // Paper start
                private void addSeenPlayers(java.util.Collection<MapIcon> icons) {
                    org.bukkit.entity.Player player = (org.bukkit.entity.Player) trackee.getBukkitEntity();
                    WorldMap.this.decorations.forEach((name, mapIcon) -> {
                        // If this cursor is for a player check visibility with vanish system
                        org.bukkit.entity.Player other = org.bukkit.Bukkit.getPlayerExact(name); // Spigot
                        if (other == null || player.canSee(other)) {
                            icons.add(mapIcon);
                        }
                    });
                }
                private boolean shouldUseVanillaMap() {
                    return mapView.getRenderers().size() == 1 && mapView.getRenderers().get(0).getClass() == org.bukkit.craftbukkit.map.CraftMapRenderer.class;
                }
                // Paper end
        """);
        source.insert("before WorldMap/WorldMapHumanTracker/a(ItemStack)/if", """
                    // CraftBukkit start
                    if (!this.d && this.i % 5 != 0) { this.i++; return null; } // Paper - this won't end up sending, so don't render it!
                    boolean vanillaMaps = shouldUseVanillaMap(); // Paper
                    org.bukkit.craftbukkit.map.RenderData render = !vanillaMaps ? WorldMap.this.mapView.render((org.bukkit.craftbukkit.entity.CraftPlayer) this.trackee.getBukkitEntity()) : WorldMap.this.vanillaRender; // CraftBukkit // Paper

                    java.util.Collection<MapIcon> icons = new java.util.ArrayList<MapIcon>();
                    if (vanillaMaps) addSeenPlayers(icons); // Paper

                    for ( org.bukkit.map.MapCursor cursor : render.cursors) {

                        if (cursor.isVisible()) {
                            icons.add(new MapIcon(MapIcon.Type.a(cursor.getRawType()), cursor.getX(), cursor.getY(), cursor.getDirection(), PaperAdventure.asVanilla(cursor.caption()))); // Paper - Adventure
                        }
                    }

        """);
        source.replace("WorldMap/WorldMapHumanTracker/a(ItemStack)/plus", """
                        return new PacketPlayOutMap(ItemWorldMap.d(itemstack), WorldMap.this.scale, WorldMap.this.track, WorldMap.this.locked, icons, render.buffer, this.e, this.f, this.g + 1 - this.e, this.h + 1 - this.f);
        """);
        source.replace("WorldMap/WorldMapHumanTracker/a(ItemStack)/equal_to", """
                        return this.i++ % 5 == 0 ? new PacketPlayOutMap(ItemWorldMap.d(itemstack), WorldMap.this.scale, WorldMap.this.track, WorldMap.this.locked, icons, render.buffer, 0, 0, 0, 0) : null;
        """);
        source.insert("tail WorldMap/WorldMapHumanTracker/a(ItemStack)", """
                    // CraftBukkit end
        """);
    }
}
