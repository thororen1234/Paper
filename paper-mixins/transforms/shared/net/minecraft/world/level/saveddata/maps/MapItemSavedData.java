package io.papermc.paper.transforms.net.minecraft.world.level.saveddata.maps;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MapItemSavedData implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("MapItemSavedData/access dimension", """
                        createUUIDBackedDimensionKeyCodec().forGetter(MapItemSavedData::packUUIDBackedDimension), // Paper - store target world by uuid in addition to dimension
        """);
        if (source.version().equals("26.3")) {
            source.insert("before MapItemSavedData/call newArrayList", """
                private final org.bukkit.craftbukkit.map.RenderData vanillaRender = new org.bukkit.craftbukkit.map.RenderData(); // Paper - Use Vanilla map renderer when possible
            """);
            source.insert("after MapItemSavedData/trackedDecorationCount", """
                private final java.util.Set<String> hiddenPlayerMarkers = new java.util.HashSet<>(); // Paper - Rework map holder tracking

                // CraftBukkit start
                public final org.bukkit.craftbukkit.map.CraftMapView mapView;
                public java.util.UUID uniqueId;
                public MapId id;
                // CraftBukkit end
            """);
            source.insert("after MapItemSavedData/<init>(int, int, byte, boolean, boolean, boolean, ResourceKey<Level>)/use locked", """
                    // CraftBukkit start
                    this.mapView = new org.bukkit.craftbukkit.map.CraftMapView(this);
                    this.vanillaRender.buffer = colors; // Paper - Use Vanilla map renderer when possible
                    // CraftBukkit end
                }

                // Paper start - store target world by uuid in addition to dimension
                private MapItemSavedData(
                    UUIDBackedDimension dimension,
                    int x,
                    int z,
                    byte scale,
                    ByteBuffer colors,
                    boolean trackingPosition,
                    boolean unlimitedTracking,
                    boolean locked,
                    List<MapBanner> banners,
                    List<MapFrame> frames
                ) {
                    this(dimension.resolveOrThrow(), x, z, scale, colors, trackingPosition, unlimitedTracking, locked, banners, frames);
            """);
            source.insert("after MapItemSavedData/<init>(int, int, byte, boolean, boolean, boolean, ResourceKey<Level>)", """
                // Paper end - store target world by uuid in addition to dimension
            """);
        } else {
            source.insert("before MapItemSavedData/carriedBy", """
                private final org.bukkit.craftbukkit.map.RenderData vanillaRender = new org.bukkit.craftbukkit.map.RenderData(); // Paper - Use Vanilla map renderer when possible
            """);
            source.insert("after MapItemSavedData/trackedDecorationCount", """
                // Paper start - Rework map holder tracking
                private final java.util.Set<String> hiddenPlayerMarkers = new java.util.HashSet<>();
                // Vanilla rates for players carrying the map, players only viewing it in item frames use the item frame map settings
                private static final int CARRIED_PIXEL_UPDATE_INTERVAL = 1;
                private static final int CARRIED_DECORATION_UPDATE_INTERVAL = 5;
                // Paper end - Rework map holder tracking

                // CraftBukkit start
                public final org.bukkit.craftbukkit.map.CraftMapView mapView;
                public java.util.UUID uniqueId;
                public MapId id;
                // CraftBukkit end
            """);
            source.insert("after MapItemSavedData/<init>(int, int, byte, boolean, boolean, boolean, ResourceKey<Level>)/use locked", """
                    // CraftBukkit start
                    this.mapView = new org.bukkit.craftbukkit.map.CraftMapView(this);
                    this.vanillaRender.buffer = colors; // Paper - Use Vanilla map renderer when possible
                    // CraftBukkit end
            """);
            source.insert("before MapItemSavedData/<init>(ResourceKey<Level>, int, int, byte, ByteBuffer, boolean, boolean, boolean, List<MapBanner>, List<MapFrame>)", """
                // Paper start - store target world by uuid in addition to dimension
                private MapItemSavedData(
                    UUIDBackedDimension dimension,
                    int x,
                    int z,
                    byte scale,
                    ByteBuffer colors,
                    boolean trackingPosition,
                    boolean unlimitedTracking,
                    boolean locked,
                    List<MapBanner> banners,
                    List<MapFrame> frames
                ) {
                    this(dimension.resolveOrThrow(), x, z, scale, colors, trackingPosition, unlimitedTracking, locked, banners, frames);
                }
                // Paper end - store target world by uuid in addition to dimension

            """);
        }
        source.insert("tail MapItemSavedData/<init>(ResourceKey<Level>, int, int, byte, ByteBuffer, boolean, boolean, boolean, List<MapBanner>, List<MapFrame>)", """

                this.vanillaRender.buffer = colors.array(); // Paper - Use Vanilla map renderer when possible
        """);
        if (source.version().equals("26.3")) {
            source.insert("before MapItemSavedData/locked()/call arraycopy", """
                    // Paper start - Don't copy player markers to locked maps
                    // Player markers are live state maintained by each holder's tick, not part of the map's content, so they are not copied
                    for (final java.util.Iterator<MapDecoration> iterator = result.decorations.values().iterator(); iterator.hasNext();) {
                        final MapDecoration decoration = iterator.next();
                        if (decoration.type().is(MapDecorationTypes.PLAYER) || decoration.type().is(MapDecorationTypes.PLAYER_OFF_MAP) || decoration.type().is(MapDecorationTypes.PLAYER_OFF_LIMITS)) {
                            iterator.remove();
                            if (decoration.type().value().trackCount()) {
                                result.trackedDecorationCount--;
                            }
                        }
                    }
                    // Paper end - Don't copy player markers to locked maps
            """);
            source.replace("before MapItemSavedData/tickCarriedBy(Player, ItemStack, ItemFrame)", "after MapItemSavedData/tickCarriedBy(Player, ItemStack, ItemFrame)/call add", """
                // Paper start - Rework map holder tracking - frames use tickFrame; only update the ticking player, the map is in their inventory since it is ticked from there
                public void tickCarriedBy(final Player tickingPlayer, final ItemStack itemStack) {
                    final MapItemSavedData.HoldingPlayer holdingPlayer = this.getOrCreateHolder(tickingPlayer);
                    if (!holdingPlayer.inInventory) {
                        holdingPlayer.inInventory = true;
                        tickingPlayer.inventoryMaps.add(this);
            """);
            source.insert("after MapItemSavedData/tickCarriedBy(Player, ItemStack, ItemFrame)/if [1/10]", "        holdingPlayer.inventoryTicked = true;\n");
            source.replace("before MapItemSavedData/tickCarriedBy(Player, ItemStack, ItemFrame)/call mapMatcher", "after MapItemSavedData/tickCarriedBy(Player, ItemStack, ItemFrame)/call removeDecoration [1/4]", """
                    final String name = tickingPlayer.getPlainTextName();
                    if (tickingPlayer.level().dimension() == this.dimension && this.trackingPosition) {
                        this.addDecoration(
                            MapDecorationTypes.PLAYER, tickingPlayer.level(), name, tickingPlayer.getX(), tickingPlayer.getZ(), tickingPlayer.getYRot(), null
                        );
                    } else {
                        this.removeDecoration(name);
            """);
            source.replace("before MapItemSavedData/tickCarriedBy(Player, ItemStack, ItemFrame)/call size", "after MapItemSavedData/tickCarriedBy(Player, ItemStack, ItemFrame)/if [5/10]", """
                    final boolean hiddenChanged = hasMapInvisibilityItemEquipped(tickingPlayer) ? this.hiddenPlayerMarkers.add(name) : this.hiddenPlayerMarkers.remove(name);
                    if (hiddenChanged) {
                        this.setDecorationsDirty();
            """);
            source.replace("MapItemSavedData/tickCarriedBy(Player, ItemStack, ItemFrame)/not_equal_to [2/3]", """
                    this.addStaticDecorations(tickingPlayer.level(), itemStack);
                }

                // Frame logic split from tickCarriedBy, runs once per frame instead of once per viewer
                public void tickFrame(final ItemFrame placedInFrame, final ItemStack itemStack) {
                    final Level level = placedInFrame.level();
                    if (this.trackingPosition) {
                    // Paper end - Rework map holder tracking
            """);
        } else {
            source.insert("before MapItemSavedData/locked()/call arraycopy", """
                    // Paper start - Don't copy player markers to locked maps
                    // Player markers are live state maintained by each holder's tick, not part of the map's content, so they are not copied
                    for (final java.util.Iterator<MapDecoration> iterator = result.decorations.values().iterator(); iterator.hasNext();) {
                        final MapDecoration decoration = iterator.next();
                        if (org.bukkit.craftbukkit.map.CraftMapRenderer.isPlayerMarker(decoration.type())) {
                            iterator.remove();
                            if (decoration.type().value().trackCount()) {
                                result.trackedDecorationCount--;
                            }
                        }
                    }
                    // Paper end - Don't copy player markers to locked maps
            """);
            source.replace("before MapItemSavedData/tickCarriedBy(Player, ItemStack, ItemFrame)", "after MapItemSavedData/tickCarriedBy(Player, ItemStack, ItemFrame)/call removeDecoration [1/4]", """
                // Paper start - Rework map holder tracking - frames use tickFrame; only update the ticking player, the map is in their inventory since it is ticked from there
                public void tickCarriedBy(final Player tickingPlayer, final ItemStack itemStack) {
                    final MapItemSavedData.HoldingPlayer holdingPlayer = this.getOrCreateHolder(tickingPlayer);
                    if (!holdingPlayer.inInventory) {
                        holdingPlayer.inInventory = true;
                        tickingPlayer.inventoryMaps.add(this);
            """);
            source.replace("after MapItemSavedData/tickCarriedBy(Player, ItemStack, ItemFrame)/if [2/10]", "after MapItemSavedData/tickCarriedBy(Player, ItemStack, ItemFrame)/if [4/10]", """
                    // The player's marker only depends on the player, update it once even if several stacks of this map are ticked
                    if (!holdingPlayer.inventoryTicked) {
                        holdingPlayer.inventoryTicked = true;

                        final String name = tickingPlayer.getPlainTextName();
                        if (tickingPlayer.level().dimension() == this.dimension && this.trackingPosition) {
                            this.addDecoration(
                                MapDecorationTypes.PLAYER, tickingPlayer.level(), name, tickingPlayer.getX(), tickingPlayer.getZ(), tickingPlayer.getYRot(), null
                            );
            """);
            source.replace("before MapItemSavedData/tickCarriedBy(Player, ItemStack, ItemFrame)/call remove [1/2]", "after MapItemSavedData/tickCarriedBy(Player, ItemStack, ItemFrame)/call removeDecoration [2/4]", """
                            this.removeDecoration(name);
            """);
            source.replace("before MapItemSavedData/tickCarriedBy(Player, ItemStack, ItemFrame)/call hasMapInvisibilityItemEquipped", "after MapItemSavedData/tickCarriedBy(Player, ItemStack, ItemFrame)/call removeDecoration [3/4]", """
                        final boolean hiddenChanged = hasMapInvisibilityItemEquipped(tickingPlayer) ? this.hiddenPlayerMarkers.add(name) : this.hiddenPlayerMarkers.remove(name);
                        if (hiddenChanged) {
                            this.setDecorationsDirty();
            """);
            source.replace("MapItemSavedData/tickCarriedBy(Player, ItemStack, ItemFrame)/not_equal_to [2/3]", """
                    this.addStaticDecorations(tickingPlayer.level(), itemStack);
                }

                // Called for a map on the player's cursor, which is not ticked, after their inventory and equipment were ticked.
                // Like vanilla, the player's marker is not shown while the map is only on the cursor, but a carrier stays
                // subscribed so that moving the map with the cursor does not resend it.
                public void tickOnCursor(final Player player) {
                    final MapItemSavedData.HoldingPlayer holdingPlayer = this.carriedByPlayers.get(player);
                    if (holdingPlayer == null || !holdingPlayer.inInventory || holdingPlayer.inventoryTicked) {
                        // not carried, or a copy in the inventory was ticked and updated the marker
                        return;
                    }
                    holdingPlayer.inventoryTicked = true;
                    final String name = player.getPlainTextName();
                    this.removeDecoration(name);
                    this.hiddenPlayerMarkers.remove(name);
                }

                // Frame logic split from tickCarriedBy, runs once per frame instead of once per viewer
                public void tickFrame(final ItemFrame placedInFrame, final ItemStack itemStack) {
                    final Level level = placedInFrame.level();
                    if (this.trackingPosition) {
                    // Paper end - Rework map holder tracking
            """);
        }
        source.insert("after MapItemSavedData/tickCarriedBy(Player, ItemStack, ItemFrame)/mapFrame", """
                    if (this.decorations.size() < level.paperConfig().maps.itemFrameCursorLimit) { // Paper - Limit item frame cursors on maps // Paper - Rework map holder tracking
        """);
        source.replace("MapItemSavedData/tickCarriedBy(Player, ItemStack, ItemFrame)/call level [3/4]", """
                        level, // Paper - Rework map holder tracking
        """);
        source.insert("after MapItemSavedData/tickCarriedBy(Player, ItemStack, ItemFrame)/if [8/10]", "            } // Paper - Limit item frame cursors on maps\n");
        if (source.version().equals("26.3")) {
            source.insert("before MapItemSavedData/tickCarriedBy(Player, ItemStack, ItemFrame)/call getOrDefault", """
                    // Paper start - Rework map holder tracking
                    this.addStaticDecorations(level, itemStack);
                }

                private void addStaticDecorations(final Level level, final ItemStack itemStack) {
                    // Paper end - Rework map holder tracking
            """);
        } else {
            source.insert("before MapItemSavedData/tickCarriedBy(Player, ItemStack, ItemFrame)/call getOrDefault", """
                    // Paper start - Rework map holder tracking
                    this.addStaticDecorations(level, itemStack);
                }

                // Static decorations come from the stack, which may differ between stacks of this map, so this runs for every stack
                private void addStaticDecorations(final Level level, final ItemStack itemStack) {
                    // Paper end - Rework map holder tracking
            """);
        }
        source.replace("MapItemSavedData/tickCarriedBy(Player, ItemStack, ItemFrame)/call x", """
                            this.addDecoration(entry.type(), level, id, entry.x(), entry.z(), entry.rotation(), null); // Paper - Rework map holder tracking
        """);
        source.insert("before MapItemSavedData/hasMapInvisibilityItemEquipped(Player)", """
            // Paper start - Rework map holder tracking
            // A player is a holder of (subscribed to) this map while it is in their inventory or equipment, or while a framed copy of it is tracking them.
            // carriedBy/carriedByPlayers therefore also contain frame viewers that do not carry the map.
            // A holder is only updated from its own player's inventory tick or from tracking of frames that player views, so no update reads another player's state.
            private MapItemSavedData.HoldingPlayer getOrCreateHolder(final Player player) {
                MapItemSavedData.HoldingPlayer holdingPlayer = this.carriedByPlayers.get(player);
                if (holdingPlayer == null) {
                    holdingPlayer = new MapItemSavedData.HoldingPlayer(player);
                    this.carriedByPlayers.put(player, holdingPlayer);
                    this.carriedBy.add(holdingPlayer);
                    player.subscribedMaps.add(this);
                }
                return holdingPlayer;
            }

            private void removeHolderIfUnused(final MapItemSavedData.HoldingPlayer holdingPlayer) {
                if (!holdingPlayer.inInventory && holdingPlayer.viewedFrames.isEmpty()) {
                    this.carriedByPlayers.remove(holdingPlayer.player);
                    this.carriedBy.remove(holdingPlayer);
                    holdingPlayer.player.subscribedMaps.remove(this);
                }
            }

            // Does not update the player's inventoryMaps, the caller must
            private void removeFromInventory(final MapItemSavedData.HoldingPlayer holdingPlayer) {
                final String name = holdingPlayer.player.getPlainTextName();
                holdingPlayer.inInventory = false;
                this.removeDecoration(name);
                this.hiddenPlayerMarkers.remove(name);
                this.removeHolderIfUnused(holdingPlayer);
            }

            // Called for each of the player's inventoryMaps after their inventory and equipment were ticked:
            // the map has left their inventory if it was not ticked since the last check. Returns whether it is still in their inventory.
            public boolean checkStillInInventory(final Player player) {
                final MapItemSavedData.HoldingPlayer holdingPlayer = this.carriedByPlayers.get(player);
                if (holdingPlayer == null || !holdingPlayer.inInventory) {
                    return false;
                }
                if (holdingPlayer.inventoryTicked) {
                    holdingPlayer.inventoryTicked = false;
                    return true;
                }
                this.removeFromInventory(holdingPlayer);
                return false;
            }

            public void addFrameViewer(final Player player, final int frameId) {
                this.getOrCreateHolder(player).viewedFrames.add(frameId);
            }

            public void removeFrameViewer(final Player player, final int frameId) {
                final MapItemSavedData.HoldingPlayer holdingPlayer = this.carriedByPlayers.get(player);
                if (holdingPlayer != null && holdingPlayer.viewedFrames.remove(frameId)) {
                    this.removeHolderIfUnused(holdingPlayer);
                }
            }

            // Called when the player is removed from the world
            public void removeHolder(final Player player) {
                final MapItemSavedData.HoldingPlayer holdingPlayer = this.carriedByPlayers.remove(player);
                player.subscribedMaps.remove(this);
                player.inventoryMaps.remove(this);
                if (holdingPlayer != null) {
                    this.carriedBy.remove(holdingPlayer);
                    final String name = player.getPlainTextName();
                    this.removeDecoration(name);
                    this.hiddenPlayerMarkers.remove(name);
                }
            }

            // Players wearing map invisibility equipment are hidden from every viewer but themselves
            public boolean isMarkerHiddenFrom(final String decorationKey, final String viewerName) {
                return !decorationKey.equals(viewerName) && this.hiddenPlayerMarkers.contains(decorationKey);
            }
            // Paper end - Rework map holder tracking

        """);
        source.replace("MapItemSavedData/removeDecoration(String)/call setDecorationsDirty", """
                if (decoration != null) this.setDecorationsDirty(); // Paper - only mark dirty if a change occurs
        """);
        source.replace("MapItemSavedData/setColorsDirty(int, int)/call setDirty", """
            // Paper start - Fix unnecessary map data saves
                this.setColorsDirty(x, y, true);
            }
            public void setColorsDirty(final int x, final int y, final boolean markFileDirty) {
                if (markFileDirty) this.setDirty();
            // Paper end - Fix unnecessary map data saves
        """);
        source.insert("before MapItemSavedData/getHoldingPlayer(Player)", """
            @Deprecated @io.papermc.paper.annotation.DoNotUse // Paper - Rework map holder tracking
        """);
        source.replace("before MapItemSavedData/getHoldingPlayer(Player)/call get", "after MapItemSavedData/getHoldingPlayer(Player)/return", """
                throw new UnsupportedOperationException("Holders are managed by inventory ticking and item frame tracking"); // Paper - Rework map holder tracking
        """);
        source.replace("MapItemSavedData/toggleBanner(LevelAccessor, BlockPos)/call isTrackedCountOverLimit", """
                    if (!this.isTrackedCountOverLimit(((Level) level).paperConfig().maps.itemFrameCursorLimit)) { // Paper - Limit item frame cursors on maps
        """);
        if (source.version().equals("26.3")) {
            source.insert("after MapItemSavedData/HoldingPlayer/step", """
                    // Paper start - Rework map holder tracking
                    private boolean inInventory;
                    private boolean inventoryTicked;
                    private final it.unimi.dsi.fastutil.ints.IntSet viewedFrames = new it.unimi.dsi.fastutil.ints.IntOpenHashSet();
                    // Paper end - Rework map holder tracking
            """);
        } else {
            source.replace("MapItemSavedData/HoldingPlayer/tick", """
                    // private int tick; // Paper - Rework map holder tracking - update intervals are measured in the player's mapUpdateTick instead
            """);
            source.insert("after MapItemSavedData/HoldingPlayer/step", """
                    // Paper start - Rework map holder tracking
                    private boolean inInventory;
                    private boolean inventoryTicked;
                    private final it.unimi.dsi.fastutil.ints.IntSet viewedFrames = new it.unimi.dsi.fastutil.ints.IntOpenHashSet();
                    private boolean sentFirstUpdate;
                    // in the player's mapUpdateTick
                    private int lastPixelUpdate;
                    private int lastDecorationUpdate;
                    // Paper end - Rework map holder tracking
            """);
        }
        source.replace("MapItemSavedData/HoldingPlayer/createPatch()/modifiers", """
                private MapItemSavedData.MapPatch createPatch(final byte[] buffer) { // CraftBukkit
        """);
        source.replace("MapItemSavedData/HoldingPlayer/createPatch()/array_access", """
                            patch[x + y * width] = buffer[startX + x + (startY + y) * 128]; // CraftBukkit
        """);
        if (source.version().equals("26.3")) {
            source.insert("after MapItemSavedData/HoldingPlayer/nextUpdatePacket(MapId)/patch", """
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
        } else {
            source.replace("MapItemSavedData/HoldingPlayer/nextUpdatePacket(MapId)/use this [1/5]", """
                        // Paper start
                        final boolean vanillaMaps = this.shouldUseVanillaMap();
                        // Paper - Rework map holder tracking - pixels and decorations are each sent at most once per interval, instead of on every fifth call, which depended on how many copies of the map the player has or sees
                        final boolean decorationsDue = (!vanillaMaps || this.dirtyDecorations) && this.isDecorationUpdateDue(); // Paper - bypass dirtyDecorations for custom maps // Paper - Rework map holder tracking
                        if (!(this.dirtyData && this.isPixelUpdateDue()) && !decorationsDue) { // Paper - Rework map holder tracking
                            // this won't end up sending, so don't render it!
                            return null;
                        }

                        // Use Vanilla map renderer when possible - much simpler/faster than the CB rendering
                        org.bukkit.craftbukkit.map.RenderData render = !vanillaMaps ? MapItemSavedData.this.mapView.render((org.bukkit.craftbukkit.entity.CraftPlayer) this.player.getBukkitEntity()) : MapItemSavedData.this.vanillaRender;
                        // Paper end
                        if (this.dirtyData && this.isPixelUpdateDue()) { // Paper - Rework map holder tracking - rendering may have marked the pixels dirty
                            this.lastPixelUpdate = this.player.mapUpdateTick; // Paper - Rework map holder tracking
            """);
        }
        source.replace("MapItemSavedData/HoldingPlayer/nextUpdatePacket(MapId)/call createPatch", """
                        patch = this.createPatch(render.buffer); // CraftBukkit
        """);
        if (source.version().equals("26.3")) {
            source.replace("MapItemSavedData/HoldingPlayer/nextUpdatePacket(MapId)/remainder", """
                        if ((!vanillaMaps || this.dirtyDecorations) && this.tick++ % 5 == 0) { // Paper - bypass dirtyDecorations for custom maps
            """);
        } else {
            source.replace("MapItemSavedData/HoldingPlayer/nextUpdatePacket(MapId)/remainder", """
                        if (decorationsDue) { // Paper - Rework map holder tracking
                            this.lastDecorationUpdate = this.player.mapUpdateTick; // Paper - Rework map holder tracking
            """);
        }
        source.replace("MapItemSavedData/HoldingPlayer/nextUpdatePacket(MapId)/call values", """
                        // CraftBukkit start
                        Collection<MapDecoration> icons = new java.util.ArrayList<>();
                        if (vanillaMaps) this.addSeenPlayers(icons); // Paper

                        for (org.bukkit.map.MapCursor cursor : render.cursors) {
                            if (cursor.isVisible()) {
                                icons.add(new MapDecoration(org.bukkit.craftbukkit.map.CraftMapCursor.CraftType.bukkitToMinecraftHolder(cursor.getType()), cursor.getX(), cursor.getY(), cursor.getDirection(), Optional.ofNullable(io.papermc.paper.adventure.PaperAdventure.asVanilla(cursor.caption()))));
                            }
                        }
                        decorations = icons;
                        // CraftBukkit end
        """);
        if (source.version().equals("26.3")) {
            source.insert("after MapItemSavedData/HoldingPlayer/markDecorationsDirty()", """

                    // Paper start
                    private void addSeenPlayers(java.util.Collection<MapDecoration> icons) {
                        org.bukkit.entity.Player player = (org.bukkit.entity.Player) this.player.getBukkitEntity();
                        final String viewerName = this.player.getPlainTextName(); // Paper - Rework map holder tracking
                        MapItemSavedData.this.decorations.forEach((name, mapIcon) -> {
                            // If this cursor is for a player check visibility with vanish system
                            if (MapItemSavedData.this.isMarkerHiddenFrom(name, viewerName)) return; // Paper - Rework map holder tracking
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
        } else {
            source.insert("before MapItemSavedData/HoldingPlayer/nextUpdatePacket(MapId)/conditional_expression", """
                        this.sentFirstUpdate = true; // Paper - Rework map holder tracking
            """);
            source.insert("before MapItemSavedData/HoldingPlayer/markColorsDirty(int, int)", """
                    // Paper start - Rework map holder tracking
                    private boolean isPixelUpdateDue() {
                        return this.isUpdateDue(this.lastPixelUpdate, this.inInventory ? CARRIED_PIXEL_UPDATE_INTERVAL : this.player.level().paperConfig().maps.itemFrameMapUpdateInterval.or(-1));
                    }

                    private boolean isDecorationUpdateDue() {
                        return this.isUpdateDue(this.lastDecorationUpdate, this.inInventory ? CARRIED_DECORATION_UPDATE_INTERVAL : this.player.level().paperConfig().maps.itemFrameMapCursorUpdateInterval.or(-1));
                    }

                    // A disabled (-1) interval is only due for the first update
                    private boolean isUpdateDue(final int lastUpdate, final int interval) {
                        return !this.sentFirstUpdate || interval > 0 && this.player.mapUpdateTick - lastUpdate >= interval;
                    }
                    // Paper end - Rework map holder tracking

            """);
            source.insert("after MapItemSavedData/HoldingPlayer/markDecorationsDirty()", """

                    // Paper start
                    private void addSeenPlayers(java.util.Collection<MapDecoration> icons) {
                        org.bukkit.entity.Player player = (org.bukkit.entity.Player) this.player.getBukkitEntity();
                        MapItemSavedData.this.decorations.forEach((name, mapIcon) -> {
                            if (org.bukkit.craftbukkit.map.CraftMapRenderer.isPlayerMarker(mapIcon.type())) {
                                if (io.papermc.paper.FeatureHooks.isMapMarkerHiddenFrom(MapItemSavedData.this, name, player.getName())) return;
                                // If this cursor is for a player check visibility with vanish system
                                org.bukkit.entity.Player other = org.bukkit.Bukkit.getPlayerExact(name); // Spigot
                                if (other != null && !player.canSee(other)) {
                                    return;
                                }
                            }
                            icons.add(mapIcon);
                        });
                    }

                    private boolean shouldUseVanillaMap() {
                        return mapView.getRenderers().size() == 1 && mapView.getRenderers().getFirst().getClass() == org.bukkit.craftbukkit.map.CraftMapRenderer.class;
                    }
                    // Paper end
            """);
        }
        source.insert("after MapItemSavedData/MapPatch", """

            // Paper start - store target world by uuid in addition to dimension
            record UUIDAndError(java.util.UUID uuid, String faultyDimension) {

            }
            record UUIDBackedDimension(@Nullable ResourceKey<Level> resourceKey, @Nullable UUIDAndError uuid) {
                public UUIDBackedDimension(final ResourceKey<Level> resourceKey) {
                    this(resourceKey, null);
                }
                public UUIDBackedDimension {
                    com.google.common.base.Preconditions.checkArgument(resourceKey != null || uuid != null, "Created uuid backed dimension with null level and uuid. This is a bug");
                }

                public ResourceKey<Level> resolveOrThrow() {
                    if (resourceKey != null) return resourceKey;

                    final org.bukkit.World worldByUUID = org.bukkit.Bukkit.getWorld(uuid.uuid());
                    if (worldByUUID != null) return ((org.bukkit.craftbukkit.CraftWorld) worldByUUID).getHandle().dimension();

                    throw new IllegalArgumentException("Invalid dimension " + uuid.faultyDimension() + " and unknown world uuid " + uuid.uuid);
                }
            }

            private UUIDBackedDimension packUUIDBackedDimension() {
                final net.minecraft.server.level.ServerLevel mappedLevel = net.minecraft.server.MinecraftServer.getServer().getLevel(this.dimension);
                return new UUIDBackedDimension(this.dimension, mappedLevel == null ? null : new UUIDAndError(mappedLevel.uuid, ""));
            }

            private static com.mojang.serialization.MapCodec<UUIDBackedDimension> createUUIDBackedDimensionKeyCodec() {
                return new com.mojang.serialization.MapCodec<>() {
                    @Override
                    public <T> java.util.stream.Stream<T> keys(final com.mojang.serialization.DynamicOps<T> ops) {
                        return java.util.stream.Stream.of("dimension", "UUIDLeast", "UUIDMost").map(ops::createString);
                    }

                    @Override
                    public <T> com.mojang.serialization.DataResult<UUIDBackedDimension> decode(final com.mojang.serialization.DynamicOps<T> ops,
                                                                                               final com.mojang.serialization.MapLike<T> input) {
                        final com.mojang.serialization.DataResult<UUIDBackedDimension> foundDimension = Level.RESOURCE_KEY_CODEC.decode(ops, input.get("dimension"))
                            .map(Pair::getFirst)
                            .map(UUIDBackedDimension::new); // Do not pack uuid when reading as the level itself might reference an unloaded world. UUID lookup would be faulty + should be re-generated when written.
                        if (foundDimension.isSuccess()) return foundDimension;

                        // Fallback attempt at parsing the uuid
                        final com.mojang.serialization.DataResult<UUIDBackedDimension> fromUUID = Codec.LONG.decode(ops, input.get("UUIDMost")).map(Pair::getFirst).apply2(
                            java.util.UUID::new,
                            Codec.LONG.decode(ops, input.get("UUIDLeast")).map(Pair::getFirst)
                        ).map(uuid -> new UUIDBackedDimension(null, new UUIDAndError(uuid, String.valueOf(input.get("dimension")))));
                        if (fromUUID.isSuccess()) return fromUUID;

                        return foundDimension; // Return the found dimension instead, it's error is more "accurate" over the bukkit added uuids.
                    }

                    @Override
                    public <T> com.mojang.serialization.RecordBuilder<T> encode(final UUIDBackedDimension input,
                                                                                final com.mojang.serialization.DynamicOps<T> ops,
                                                                                final com.mojang.serialization.RecordBuilder<T> prefix) {
                        prefix.add("dimension", input.resourceKey(), Level.RESOURCE_KEY_CODEC);
                        if (input.uuid != null) {
                            prefix.add("UUIDMost", input.uuid.uuid().getMostSignificantBits(), Codec.LONG);
                            prefix.add("UUIDLeast", input.uuid.uuid().getLeastSignificantBits(), Codec.LONG);
                        }
                        return prefix;
                    }
                };
            }
            // Paper end - store target world by uuid in addition to dimension
        """);
    }
}
