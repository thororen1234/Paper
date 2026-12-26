package io.papermc.paper.structural.shared;

import io.papermc.paper.structural.Source;

public final class ChunkMapEdits {

    private ChunkMapEdits() {
    }

    public static void addTrackingRanges(final Source source) {
        source.replace("ChunkMap/CallbackExecutor/queue", """
            // inlined EnumMap, TrackingRange.TrackingRangeType
            static final org.spigotmc.TrackingRange.TrackingRangeType[] TRACKING_RANGE_TYPES = org.spigotmc.TrackingRange.TrackingRangeType.values();
            public final com.destroystokyo.paper.util.misc.PlayerAreaMap[] playerEntityTrackerTrackMaps;
            final int[] entityTrackerTrackRanges;
            public final int getEntityTrackerRange(final int ordinal) {
                return this.entityTrackerTrackRanges[ordinal];
            }

            private int convertSpigotRangeToVanilla(final int vanilla) {
                return net.minecraft.server.MinecraftServer.getServer().getScaledTrackingDistance(vanilla);
            }
            // Paper end - use distance map to optimise tracker

            void addPlayerToDistanceMaps(ServerPlayer player) {
                int chunkX = io.papermc.paper.util.MCUtil.getChunkCoordinate(player.getX());
                int chunkZ = io.papermc.paper.util.MCUtil.getChunkCoordinate(player.getZ());
                // Note: players need to be explicitly added to distance maps before they can be updated
                this.nearbyPlayers.addPlayer(player);
                this.level.playerChunkLoader.addPlayer(player); // Paper - replace chunk loader
                // Paper start - use distance map to optimise entity tracker
                for (int i = 0, len = TRACKING_RANGE_TYPES.length; i < len; ++i) {
                    com.destroystokyo.paper.util.misc.PlayerAreaMap trackMap = this.playerEntityTrackerTrackMaps[i];
                    int trackRange = this.entityTrackerTrackRanges[i];

                    trackMap.add(player, chunkX, chunkZ, Math.min(trackRange, io.papermc.paper.chunk.system.ChunkSystem.getSendViewDistance(player)));
                }
                // Paper end - use distance map to optimise entity tracker
            }

            void removePlayerFromDistanceMaps(ServerPlayer player) {
                int chunkX = io.papermc.paper.util.MCUtil.getChunkCoordinate(player.getX());
                int chunkZ = io.papermc.paper.util.MCUtil.getChunkCoordinate(player.getZ());
                // Note: players need to be explicitly added to distance maps before they can be updated
                this.nearbyPlayers.removePlayer(player);
                this.level.playerChunkLoader.removePlayer(player); // Paper - replace chunk loader
                // Paper start - use distance map to optimise tracker
                for (int i = 0, len = TRACKING_RANGE_TYPES.length; i < len; ++i) {
                    this.playerEntityTrackerTrackMaps[i].remove(player);
                }
                // Paper end - use distance map to optimise tracker
                this.playerMobSpawnMap.remove(player); // Paper - optimise chunk tick iteration
            }

            void updateMaps(ServerPlayer player) {
                int chunkX = io.papermc.paper.util.MCUtil.getChunkCoordinate(player.getX());
                int chunkZ = io.papermc.paper.util.MCUtil.getChunkCoordinate(player.getZ());
                // Note: players need to be explicitly added to distance maps before they can be updated
                this.nearbyPlayers.tickPlayer(player);
                this.level.playerChunkLoader.updatePlayer(player); // Paper - replace chunk loader
                // Paper start - use distance map to optimise entity tracker
                for (int i = 0, len = TRACKING_RANGE_TYPES.length; i < len; ++i) {
                    com.destroystokyo.paper.util.misc.PlayerAreaMap trackMap = this.playerEntityTrackerTrackMaps[i];
                    int trackRange = this.entityTrackerTrackRanges[i];

                    trackMap.update(player, chunkX, chunkZ, Math.min(trackRange, io.papermc.paper.chunk.system.ChunkSystem.getSendViewDistance(player)));
                }
                // Paper end - use distance map to optimise entity tracker
            }
            // Paper end
            // Paper start
            public final List<io.papermc.paper.chunk.SingleThreadChunkRegionManager> regionManagers = new java.util.ArrayList<>();
            public final io.papermc.paper.chunk.SingleThreadChunkRegionManager dataRegionManager;

            public static final class DataRegionData implements io.papermc.paper.chunk.SingleThreadChunkRegionManager.RegionData {
            }

            public static final class DataRegionSectionData implements io.papermc.paper.chunk.SingleThreadChunkRegionManager.RegionSectionData {
        """);
    }

    public static void cacheChunkStatus(final Source source) {
        source.replace("before ChunkMap/anyPlayerCloseEnoughForSpawning(ChunkPos)", "head ChunkMap/anyPlayerCloseEnoughForSpawning(ChunkPos)", """
            // Paper start - Cache chunk status on disk
            @Nullable
            public CompoundTag readConvertChunkSync(ChunkPos pos) throws IOException {
                CompoundTag nbttagcompound = this.readSync(pos);
                if (nbttagcompound == null) {
                    return null;
                }

                nbttagcompound = this.upgradeChunkTag(nbttagcompound, pos); // CraftBukkit
                if (nbttagcompound == null) {
                    return null;
                }

                this.updateChunkStatusOnDisk(pos, nbttagcompound);

                return nbttagcompound;
            }

            public ChunkStatus getChunkStatusOnDiskIfCached(ChunkPos chunkPos) {
                net.minecraft.world.level.chunk.storage.RegionFile regionFile = regionFileCache.getRegionFileIfLoaded(chunkPos);

                return regionFile == null ? null : regionFile.getStatusIfCached(chunkPos.x, chunkPos.z);
            }

            public ChunkStatus getChunkStatusOnDisk(ChunkPos chunkPos) throws IOException {
                net.minecraft.world.level.chunk.storage.RegionFile regionFile = regionFileCache.getRegionFile(chunkPos, true);

                if (regionFile == null || !regionFileCache.chunkExists(chunkPos)) {
                    return null;
                }

                ChunkStatus status = regionFile.getStatusIfCached(chunkPos.x, chunkPos.z);

                if (status != null) {
                    return status;
                }

                this.readChunk(chunkPos);

                return regionFile.getStatusIfCached(chunkPos.x, chunkPos.z);
            }

            public void updateChunkStatusOnDisk(ChunkPos chunkPos, @Nullable CompoundTag compound) throws IOException {
                net.minecraft.world.level.chunk.storage.RegionFile regionFile = regionFileCache.getRegionFile(chunkPos, false);

                regionFile.setStatus(chunkPos.x, chunkPos.z, ChunkSerializer.getStatus(compound));
            }

            public ChunkAccess getUnloadingChunk(int chunkX, int chunkZ) {
                ChunkHolder chunkHolder = io.papermc.paper.chunk.system.ChunkSystem.getUnloadingChunkHolder(this.level, chunkX, chunkZ);
                return chunkHolder == null ? null : chunkHolder.getAvailableChunkNow();
            }
            // Paper end - Cache chunk status on disk

            public boolean anyPlayerCloseEnoughForSpawning(ChunkPos pos) { // Paper - public
        """);
    }

    public static void saveChunksIncrementally(final Source source) {
        source.insert("before ChunkMap/saveAllChunks(boolean)", """
            // Paper start - incremental autosave
            final ObjectRBTreeSet<ChunkHolder> autoSaveQueue = new ObjectRBTreeSet<>((playerchunk1, playerchunk2) -> {
                int timeCompare =  Long.compare(playerchunk1.lastAutoSaveTime, playerchunk2.lastAutoSaveTime);
                if (timeCompare != 0) {
                    return timeCompare;
                }

                return Long.compare(MCUtil.getCoordinateKey(playerchunk1.pos), MCUtil.getCoordinateKey(playerchunk2.pos));
            });

            protected void saveIncrementally() {
                int savedThisTick = 0;
                // optimized since we search far less chunks to hit ones that need to be saved
                List<ChunkHolder> reschedule = new java.util.ArrayList<>(this.level.paperConfig.maxAutoSaveChunksPerTick);
                long currentTick = this.level.getGameTime();
                long maxSaveTime = currentTick - this.level.paperConfig.autoSavePeriod;

                for (Iterator<ChunkHolder> iterator = this.autoSaveQueue.iterator(); iterator.hasNext();) {
                    ChunkHolder playerchunk = iterator.next();
                    if (playerchunk.lastAutoSaveTime > maxSaveTime) {
                        break;
                    }

                    iterator.remove();

                    ChunkAccess ichunkaccess = playerchunk.getChunkToSave().getNow(null);
                    if (ichunkaccess instanceof LevelChunk) {
                        boolean shouldSave = ((LevelChunk)ichunkaccess).lastSaveTime <= maxSaveTime;

                        if (shouldSave && this.save(ichunkaccess) && this.level.entityManager.storeChunkSections(playerchunk.pos.toLong(), entity -> {})) {
                            ++savedThisTick;

                            if (!playerchunk.setHasBeenLoaded()) {
                                // do not fall through to reschedule logic
                                playerchunk.inactiveTimeStart = currentTick;
                                if (savedThisTick >= this.level.paperConfig.maxAutoSaveChunksPerTick) {
                                    break;
                                }
                                continue;
                            }
                        }
                    }

                    reschedule.add(playerchunk);

                    if (savedThisTick >= this.level.paperConfig.maxAutoSaveChunksPerTick) {
                        break;
                    }
                }

                for (int i = 0, len = reschedule.size(); i < len; ++i) {
                    ChunkHolder playerchunk = reschedule.get(i);
                    playerchunk.lastAutoSaveTime = this.level.getGameTime();
                    this.autoSaveQueue.add(playerchunk);
                }
            }
            // Paper end

        """);
    }

    public static void trackByDistance(final Source source) {
        source.insert("after ChunkMap/TrackedEntity/<init>(Entity, int, int, boolean)", """

                // Paper start - use distance map to optimise tracker
                com.destroystokyo.paper.util.misc.PooledLinkedHashSets.PooledObjectLinkedOpenHashSet<ServerPlayer> lastTrackerCandidates;

                final void updatePlayers(com.destroystokyo.paper.util.misc.PooledLinkedHashSets.PooledObjectLinkedOpenHashSet<ServerPlayer> newTrackerCandidates) {
                    com.destroystokyo.paper.util.misc.PooledLinkedHashSets.PooledObjectLinkedOpenHashSet<ServerPlayer> oldTrackerCandidates = this.lastTrackerCandidates;
                    this.lastTrackerCandidates = newTrackerCandidates;

                    if (newTrackerCandidates != null) {
                        Object[] rawData = newTrackerCandidates.getBackingSet();
                        for (int i = 0, len = rawData.length; i < len; ++i) {
                            Object raw = rawData[i];
                            if (!(raw instanceof ServerPlayer)) {
                                continue;
                            }
                            ServerPlayer player = (ServerPlayer)raw;
                            this.updatePlayer(player);
                        }
                    }

                    if (oldTrackerCandidates == newTrackerCandidates) {
                        // this is likely the case.
                        // means there has been no range changes, so we can just use the above for tracking.
                        return;
                    }

                    // stuff could have been removed, so we need to check the trackedPlayers set
                    // for players that were removed

                    for (ServerPlayerConnection conn : this.seenBy.toArray(new ServerPlayerConnection[0])) { // avoid CME
                        if (newTrackerCandidates == null || !newTrackerCandidates.contains(conn.getPlayer())) {
                            this.updatePlayer(conn.getPlayer());
                        }
                    }
                }
                // Paper end - use distance map to optimise tracker
        """);
    }

    public static void trackViewers(final Source source) {
        source.replace("ChunkMap/TrackedEntity/seenBy", """
                public final Set<ServerPlayerConnection> seenBy = new it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet<>(); // Paper - Perf: optimise map impl

                // Paper start - optimise entity tracker
                private long lastChunkUpdate = -1L;
                private ca.spottedleaf.moonrise.common.misc.NearbyPlayers.TrackedChunk lastTrackedChunk;

                @Override
                public final void moonrise$tick(final ca.spottedleaf.moonrise.common.misc.NearbyPlayers.TrackedChunk chunk) {
                    if (chunk == null) {
                        this.moonrise$clearPlayers();
                        return;
                    }

                    final ca.spottedleaf.moonrise.common.list.ReferenceList<ServerPlayer> players = chunk.getPlayers(ca.spottedleaf.moonrise.common.misc.NearbyPlayers.NearbyMapType.VIEW_DISTANCE);

                    if (players == null) {
                        this.moonrise$clearPlayers();
                        return;
                    }

                    final long lastChunkUpdate = this.lastChunkUpdate;
                    final long currChunkUpdate = chunk.getUpdateCount();
                    final ca.spottedleaf.moonrise.common.misc.NearbyPlayers.TrackedChunk lastTrackedChunk = this.lastTrackedChunk;
                    this.lastChunkUpdate = currChunkUpdate;
                    this.lastTrackedChunk = chunk;

                    final ServerPlayer[] playersRaw = players.getRawDataUnchecked();

                    for (int i = 0, len = players.size(); i < len; ++i) {
                        final ServerPlayer player = playersRaw[i];
                        this.updatePlayer(player);
                    }

                    if (lastChunkUpdate != currChunkUpdate || lastTrackedChunk != chunk) {
                        // need to purge any players possible not in the chunk list
                        for (final ServerPlayerConnection conn : new java.util.ArrayList<>(this.seenBy)) {
                            final ServerPlayer player = conn.getPlayer();
                            if (!players.contains(player)) {
                                this.removePlayer(player);
                            }
                        }
                    }
                }

                @Override
                public final void moonrise$removeNonTickThreadPlayers() {
                    boolean foundToRemove = false;
                    for (final ServerPlayerConnection conn : this.seenBy) {
                        if (!ca.spottedleaf.moonrise.common.util.TickThread.isTickThreadFor(conn.getPlayer())) {
                            foundToRemove = true;
                            break;
                        }
                    }

                    if (!foundToRemove) {
                        return;
                    }

                    for (final ServerPlayerConnection conn : new java.util.ArrayList<>(this.seenBy)) {
                        ServerPlayer player = conn.getPlayer();
                        if (!ca.spottedleaf.moonrise.common.util.TickThread.isTickThreadFor(player)) {
                            this.removePlayer(player);
                        }
                    }
                }

                @Override
                public final void moonrise$clearPlayers() {
                    this.lastChunkUpdate = -1;
                    this.lastTrackedChunk = null;
                    if (this.seenBy.isEmpty()) {
                        return;
                    }
                    for (final ServerPlayerConnection conn : new java.util.ArrayList<>(this.seenBy)) {
                        ServerPlayer player = conn.getPlayer();
                        this.removePlayer(player);
                    }
                }

                @Override
                public final boolean moonrise$hasPlayers() {
                    return !this.seenBy.isEmpty();
                }
                // Paper end - optimise entity tracker
        """);
    }
}
