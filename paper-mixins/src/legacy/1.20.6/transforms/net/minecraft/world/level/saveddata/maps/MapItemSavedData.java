package io.papermc.paper.transforms.net.minecraft.world.level.saveddata.maps;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MapItemSavedData implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access Tag", """
        import net.minecraft.nbt.NumericTag;
        import net.minecraft.nbt.StringTag;
        """);
        source.insert("before access UUID", """
        import io.papermc.paper.adventure.PaperAdventure; // Paper
        """);
        source.insert("after MapItemSavedData/trackedDecorationCount", """
            private org.bukkit.craftbukkit.map.RenderData vanillaRender = new org.bukkit.craftbukkit.map.RenderData(); // Paper
        """);
        source.insert("after MapItemSavedData/<init>(int, int, byte, boolean, boolean, boolean, ResourceKey<Level>)/type_cast", """
                this.vanillaRender.buffer = colors; // Paper
        """);
        source.replace("head MapItemSavedData/load(CompoundTag, HolderLookup.Provider)", "before MapItemSavedData/load(CompoundTag, HolderLookup.Provider)/logger", """
                // Paper start - fix "Not a string" spam
                Tag dimension = nbt.get("dimension");
                if (dimension instanceof NumericTag && ((NumericTag) dimension).getAsInt() >= CraftWorld.CUSTOM_DIMENSION_OFFSET) {
                    long least = nbt.getLong("UUIDLeast");
                    long most = nbt.getLong("UUIDMost");

                    if (least != 0L && most != 0L) {
                        UUID uuid = new UUID(most, least);
                        CraftWorld world = (CraftWorld) Bukkit.getWorld(uuid);
                        if (world != null) {
                            dimension = StringTag.valueOf("minecraft:" + world.getName().toLowerCase(java.util.Locale.ENGLISH));
                        } else {
                            dimension = StringTag.valueOf("bukkit:_invalidworld_");
                        }
                    } else {
                        dimension = StringTag.valueOf("bukkit:_invalidworld_");
                    }
                }
                DataResult<ResourceKey<Level>> dataresult = DimensionType.parseLegacy(new Dynamic(NbtOps.INSTANCE, dimension)); // CraftBukkit - decompile error
                // Paper end - fix "Not a string" spam
        """);
        source.insert("after MapItemSavedData/load(CompoundTag, HolderLookup.Provider)/if [3/4]", """
                worldmap.vanillaRender.buffer = abyte; // Paper
        """);
        source.insert("before MapItemSavedData/tickCarriedBy(Player, ItemStack)/access FRAME", """
                    if (this.decorations.size() < player.level().paperConfig().maps.itemFrameCursorLimit) { // Paper - Limit item frame cursors on maps
        """);
        source.insert("after MapItemSavedData/tickCarriedBy(Player, ItemStack)/use worldmapframe1", """
                    } // Paper - Limit item frame cursors on maps
        """);
        //? if >= 1.21.1 {
        source.replace("before MapItemSavedData/removeDecoration(String)/call setDecorationsDirty", "tail MapItemSavedData/removeDecoration(String)", """
                if (mapicon != null) this.setDecorationsDirty(); // Paper - only mark dirty if a change occurs
        """);
        //?}
        source.replace("before MapItemSavedData/toggleBanner(LevelAccessor, BlockPos)/logical_complement", "before MapItemSavedData/toggleBanner(LevelAccessor, BlockPos)/call put", """
                    if (!this.isTrackedCountOverLimit(((Level) world).paperConfig().maps.itemFrameCursorLimit)) { // Paper - Limit item frame cursors on maps
        """);
        source.insert("before MapItemSavedData/HoldingPlayer/player", """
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
                    return mapView.getRenderers().size() == 1 && mapView.getRenderers().get(0).getClass() == org.bukkit.craftbukkit.map.CraftMapRenderer.class;
                }
                // Paper end
        """);
        source.replace("MapItemSavedData/HoldingPlayer/nextUpdatePacket(MapId)/render", """
                    if (!this.dirtyData && this.tick % 5 != 0) { this.tick++; return null; } // Paper - this won't end up sending, so don't render it!
                    boolean vanillaMaps = shouldUseVanillaMap(); // Paper
                    org.bukkit.craftbukkit.map.RenderData render = !vanillaMaps ? MapItemSavedData.this.mapView.render((org.bukkit.craftbukkit.entity.CraftPlayer) this.player.getBukkitEntity()) : MapItemSavedData.this.vanillaRender; // CraftBukkit // Paper
        """);
        source.insert("before MapItemSavedData/HoldingPlayer/nextUpdatePacket(MapId)/cursor", """
                        if (vanillaMaps) addSeenPlayers(icons); // Paper

        """);
        source.replace("MapItemSavedData/HoldingPlayer/nextUpdatePacket(MapId)/call add", """
                                icons.add(new MapDecoration(CraftMapCursor.CraftType.bukkitToMinecraftHolder(cursor.getType()), cursor.getX(), cursor.getY(), cursor.getDirection(), Optional.ofNullable(PaperAdventure.asVanilla(cursor.caption()))));
        """);
    }
}
