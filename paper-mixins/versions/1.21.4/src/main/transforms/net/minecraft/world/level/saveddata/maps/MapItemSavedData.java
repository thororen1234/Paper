package io.papermc.paper.transforms.net.minecraft.world.level.saveddata.maps;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MapItemSavedData implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before MapItemSavedData/use List", """
            private final org.bukkit.craftbukkit.map.RenderData vanillaRender = new org.bukkit.craftbukkit.map.RenderData(); // Paper - Use Vanilla map renderer when possible
        """);
        source.insert("before MapItemSavedData/factory()", """
            // CraftBukkit start
            public final org.bukkit.craftbukkit.map.CraftMapView mapView;
            private final org.bukkit.craftbukkit.CraftServer server;
            public java.util.UUID uniqueId;
            public MapId id;
            // CraftBukkit end

        """);
        source.insert("tail MapItemSavedData/<init>(int, int, byte, boolean, boolean, boolean, ResourceKey<Level>)", """
                // CraftBukkit start
                this.mapView = new org.bukkit.craftbukkit.map.CraftMapView(this);
                this.server = (org.bukkit.craftbukkit.CraftServer) org.bukkit.Bukkit.getServer();
                this.vanillaRender.buffer = colors; // Paper - Use Vanilla map renderer when possible
                // CraftBukkit end
        """);
        source.replace("head MapItemSavedData/load(CompoundTag, HolderLookup.Provider)", "after MapItemSavedData/load(CompoundTag, HolderLookup.Provider)/plus", """
                // Paper start - fix "Not a string" spam
                Tag dimension = tag.get("dimension");
                if (dimension instanceof final net.minecraft.nbt.NumericTag numericTag && numericTag.getAsInt() >= org.bukkit.craftbukkit.CraftWorld.CUSTOM_DIMENSION_OFFSET) {
                    long least = tag.getLong("UUIDLeast");
                    long most = tag.getLong("UUIDMost");

                    if (least != 0L && most != 0L) {
                        java.util.UUID uuid = new java.util.UUID(most, least);
                        org.bukkit.craftbukkit.CraftWorld world = (org.bukkit.craftbukkit.CraftWorld) org.bukkit.Bukkit.getWorld(uuid);
                        if (world != null) {
                            dimension = net.minecraft.nbt.StringTag.valueOf("minecraft:" + world.getName().toLowerCase(java.util.Locale.ENGLISH));
                        } else {
                            dimension = net.minecraft.nbt.StringTag.valueOf("bukkit:_invalidworld_");
                        }
                    } else {
                        dimension = net.minecraft.nbt.StringTag.valueOf("bukkit:_invalidworld_");
                    }
                }
                com.mojang.serialization.DataResult<ResourceKey<Level>> dataresult = DimensionType.parseLegacy(new Dynamic(NbtOps.INSTANCE, dimension)); // CraftBukkit - decompile error
                // Paper end - fix "Not a string" spam
                // CraftBukkit start
                ResourceKey<Level> resourceKey = dataresult.resultOrPartial(LOGGER::error).orElseGet(() -> {
                    long least = tag.getLong("UUIDLeast");
                    long most = tag.getLong("UUIDMost");

                    if (least != 0L && most != 0L) {
                        java.util.UUID uniqueId = new java.util.UUID(most, least);

                        org.bukkit.craftbukkit.CraftWorld world = (org.bukkit.craftbukkit.CraftWorld) org.bukkit.Bukkit.getWorld(uniqueId);
                        // Check if the stored world details are correct.
                        if (world == null) {
                            /* All Maps which do not have their valid world loaded are set to a dimension which hopefully won't be reached.
                               This is to prevent them being corrupted with the wrong map data. */
                            // PAIL: Use Vanilla exception handling for now
                        } else {
                            return world.getHandle().dimension();
                        }
                    }
                    throw new IllegalArgumentException("Invalid map dimension: " + String.valueOf(tag.get("dimension")));
                    // CraftBukkit end
                });
        """);
        source.insert("after MapItemSavedData/load(CompoundTag, HolderLookup.Provider)/if [1/2]", """
                mapItemSavedData.vanillaRender.buffer = byteArray; // Paper - Use Vanilla map renderer when possible
        """);
        source.insert("before MapItemSavedData/save(CompoundTag, HolderLookup.Provider)/access centerX", """
                // CraftBukkit start
                if (true) {
                    if (this.uniqueId == null) {
                        for (org.bukkit.World world : this.server.getWorlds()) {
                            org.bukkit.craftbukkit.CraftWorld cWorld = (org.bukkit.craftbukkit.CraftWorld) world;
                            if (cWorld.getHandle().dimension() == this.dimension) {
                                this.uniqueId = cWorld.getUID();
                                break;
                            }
                        }
                    }
                    /* Perform a second check to see if a matching world was found, this is a necessary
                       change incase Maps are forcefully unlinked from a World and lack a UID.*/
                    if (this.uniqueId != null) {
                        tag.putLong("UUIDLeast", this.uniqueId.getLeastSignificantBits());
                        tag.putLong("UUIDMost", this.uniqueId.getMostSignificantBits());
                    }
                }
                // CraftBukkit end
        """);
        source.insert("after MapItemSavedData/tickCarriedBy(Player, ItemStack)/mapFrame1", """
                    if (this.decorations.size() < player.level().paperConfig().maps.itemFrameCursorLimit) { // Paper - Limit item frame cursors on maps
        """);
        source.insert("after MapItemSavedData/tickCarriedBy(Player, ItemStack)/use mapFrame1", """
                    } // Paper - Limit item frame cursors on maps
        """);
        source.replace("before MapItemSavedData/removeDecoration(String)/call setDecorationsDirty", "tail MapItemSavedData/removeDecoration(String)", """
                if (mapDecoration != null) this.setDecorationsDirty(); // Paper - only mark dirty if a change occurs
        """);
        source.replace("MapItemSavedData/toggleBanner(LevelAccessor, BlockPos)/logical_complement", """
                    if (!this.isTrackedCountOverLimit(((Level) accessor).paperConfig().maps.itemFrameCursorLimit)) { // Paper - Limit item frame cursors on maps
        """);
        source.replace("before MapItemSavedData/HoldingPlayer/createPatch()", "after MapItemSavedData/HoldingPlayer/createPatch()/modifiers", """
                private MapItemSavedData.MapPatch createPatch(byte[] buffer) { // CraftBukkit
        """);
        source.replace("MapItemSavedData/HoldingPlayer/createPatch()/assignment", """
                            bytes[i4 + i5 * i2] = buffer[i + i4 + (i1 + i5) * 128]; // CraftBukkit
        """);
        source.insert("after MapItemSavedData/HoldingPlayer/nextUpdatePacket(MapId)/mapPatch", """
                    // Paper start
                    if (!this.dirtyData && this.tick % 5 != 0) {
                        // this won't end up sending, so don't render it!
                        this.tick++;
                        return null;
                    }

                    final boolean vanillaMaps = this.shouldUseVanillaMap();
                    // Use Vanilla map renderer when possible - much simpler/faster than the CB rendering
                    org.bukkit.craftbukkit.map.RenderData render = !vanillaMaps ? MapItemSavedData.this.mapView.render((org.bukkit.craftbukkit.entity.CraftPlayer) this.player.getBukkitEntity()) : MapItemSavedData.this.vanillaRender;
                    // Paper end
        """);
        source.replace("MapItemSavedData/HoldingPlayer/nextUpdatePacket(MapId)/call createPatch", """
                        mapPatch = this.createPatch(render.buffer); // CraftBukkit
        """);
        source.replace("MapItemSavedData/HoldingPlayer/nextUpdatePacket(MapId)/remainder", """
                    if ((true || this.dirtyDecorations) && this.tick++ % 5 == 0) { // CraftBukkit - custom maps don't update this yet // TODO fix this
        """);
        source.replace("MapItemSavedData/HoldingPlayer/nextUpdatePacket(MapId)/call values", """
                        // CraftBukkit start
                        java.util.Collection<MapDecoration> icons = new java.util.ArrayList<MapDecoration>();
                        if (vanillaMaps) this.addSeenPlayers(icons); // Paper

                        for (org.bukkit.map.MapCursor cursor : render.cursors) {
                            if (cursor.isVisible()) {
                                icons.add(new MapDecoration(org.bukkit.craftbukkit.map.CraftMapCursor.CraftType.bukkitToMinecraftHolder(cursor.getType()), cursor.getX(), cursor.getY(), cursor.getDirection(), Optional.ofNullable(io.papermc.paper.adventure.PaperAdventure.asVanilla(cursor.caption()))));
                            }
                        }
                        collection = icons;
                        // CraftBukkit end
        """);
        source.insert("tail MapItemSavedData/HoldingPlayer", """

                // Paper start
                private void addSeenPlayers(java.util.Collection<MapDecoration> icons) {
                    org.bukkit.entity.Player player = (org.bukkit.entity.Player) this.player.getBukkitEntity();
                    MapItemSavedData.this.decorations.forEach((name, mapIcon) -> {
                        // If this cursor is for a player check visibility with vanish system
                        org.bukkit.entity.Player other = org.bukkit.Bukkit.getPlayerExact(name); // Spigot
                        if (other == null || player.canSee(other)) {
                            icons.add(mapIcon);
                        }
                    });
                }

                private boolean shouldUseVanillaMap() {
                    return mapView.getRenderers().size() == 1 && mapView.getRenderers().getFirst().getClass() == org.bukkit.craftbukkit.map.CraftMapRenderer.class;
                }
                // Paper end
        """);
    }
}
