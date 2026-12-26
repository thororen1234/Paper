package io.papermc.paper.transforms.net.minecraft.server.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChunkHolder implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ChunkHolder/futures", """
            // Paper - rewrite chunk system
        """);
        source.replace("before ChunkHolder/fullChunkFuture", "after ChunkHolder/chunkToSave", """
            // Paper - rewrite chunk system
        """);
        source.replace("before ChunkHolder/oldTicketLevel", "before ChunkHolder/pos", """
            // Paper - rewrite chunk system
        """);
        source.replace("after ChunkHolder/playerProvider", "before ChunkHolder/resendLight", """
            // Paper - rewrite chunk system
        """);
        source.replace("after ChunkHolder/resendLight", "after ChunkHolder/pendingFullStateConfirmation", """
            // Paper - rewrite chunk system
        """);
        source.replace("before ChunkHolder/<init>(ChunkPos, int, LevelHeightAccessor, LevelLightEngine, ChunkHolder.LevelChangeListener, ChunkHolder.PlayerProvider)", "after ChunkHolder/<init>(ChunkPos, int, LevelHeightAccessor, LevelLightEngine, ChunkHolder.LevelChangeListener, ChunkHolder.PlayerProvider)/access chunkToSave", """
            private final ChunkMap chunkMap; // Paper
            // Paper start - no-tick view distance
            public final LevelChunk getSendingChunk() {
                // it's important that we use getChunkAtIfLoadedImmediately to mirror the chunk sending logic used
                // in Chunk's neighbour callback
                LevelChunk ret = this.chunkMap.level.getChunkSource().getChunkAtIfLoadedImmediately(this.pos.x, this.pos.z);
                if (ret != null && ret.areNeighboursLoaded(1)) {
                    return ret;
                }
                return null;
            }
            // Paper end - no-tick view distance

            // Paper start
            public void onChunkAdd() {
                // Paper start - optimise anyPlayerCloseEnoughForSpawning
                long key = io.papermc.paper.util.MCUtil.getCoordinateKey(this.pos);
                this.playersInMobSpawnRange = this.chunkMap.playerMobSpawnMap.getObjectsInRange(key);
                this.playersInChunkTickRange = this.chunkMap.playerChunkTickRangeMap.getObjectsInRange(key);
                // Paper end - optimise anyPlayerCloseEnoughForSpawning
                // Paper start - optimise chunk tick iteration
                if (this.needsBroadcastChanges()) {
                    this.chunkMap.needsChangeBroadcasting.add(this);
                }
                // Paper end - optimise chunk tick iteration
                // Paper start - optimise checkDespawn
                LevelChunk chunk = this.getFullChunkNowUnchecked();
                if (chunk != null) {
                    chunk.updateGeneralAreaCache();
                }
                // Paper end - optimise checkDespawn
            }

            public void onChunkRemove() {
                // Paper start - optimise anyPlayerCloseEnoughForSpawning
                this.playersInMobSpawnRange = null;
                this.playersInChunkTickRange = null;
                // Paper end - optimise anyPlayerCloseEnoughForSpawning
                // Paper start - optimise chunk tick iteration
                if (this.needsBroadcastChanges()) {
                    this.chunkMap.needsChangeBroadcasting.remove(this);
                }
                // Paper end - optimise chunk tick iteration
                // Paper start - optimise checkDespawn
                LevelChunk chunk = this.getFullChunkNowUnchecked();
                if (chunk != null) {
                    chunk.removeGeneralAreaCache();
                }
                // Paper end - optimise checkDespawn
            }
            // Paper end

            public final io.papermc.paper.chunk.system.scheduling.NewChunkHolder newChunkHolder; // Paper - rewrite chunk system

            // Paper start - optimise anyPlayerCloseEnoughForSpawning
            // cached here to avoid a map lookup
            com.destroystokyo.paper.util.misc.PooledLinkedHashSets.PooledObjectLinkedOpenHashSet<ServerPlayer> playersInMobSpawnRange;
            com.destroystokyo.paper.util.misc.PooledLinkedHashSets.PooledObjectLinkedOpenHashSet<ServerPlayer> playersInChunkTickRange;
            // Paper end - optimise anyPlayerCloseEnoughForSpawning

            public ChunkHolder(ChunkPos pos, LevelHeightAccessor world, LevelLightEngine lightingProvider, ChunkHolder.PlayerProvider playersWatchingChunkProvider, io.papermc.paper.chunk.system.scheduling.NewChunkHolder newChunkHolder) { // Paper - rewrite chunk system
                this.newChunkHolder = newChunkHolder; // Paper - rewrite chunk system
        """);
        source.replace("after ChunkHolder/<init>(ChunkPos, int, LevelHeightAccessor, LevelLightEngine, ChunkHolder.LevelChangeListener, ChunkHolder.PlayerProvider)/access skyChangedLightSectionFilter", "before ChunkHolder/<init>(ChunkPos, int, LevelHeightAccessor, LevelLightEngine, ChunkHolder.LevelChangeListener, ChunkHolder.PlayerProvider)/use pos", """
                // Paper - rewrite chunk system
        """);
        source.replace("after ChunkHolder/<init>(ChunkPos, int, LevelHeightAccessor, LevelLightEngine, ChunkHolder.LevelChangeListener, ChunkHolder.PlayerProvider)/access lightEngine", "after ChunkHolder/<init>(ChunkPos, int, LevelHeightAccessor, LevelLightEngine, ChunkHolder.LevelChangeListener, ChunkHolder.PlayerProvider)/access onLevelChange", """
                this.onLevelChange = null; // Paper - rewrite chunk system
        """);
        source.replace("before ChunkHolder/<init>(ChunkPos, int, LevelHeightAccessor, LevelLightEngine, ChunkHolder.LevelChangeListener, ChunkHolder.PlayerProvider)/plus", "before ChunkHolder/<init>(ChunkPos, int, LevelHeightAccessor, LevelLightEngine, ChunkHolder.LevelChangeListener, ChunkHolder.PlayerProvider)/new_array", """
                // Paper - rewrite chunk system
        """);
        source.insert("tail ChunkHolder/<init>(ChunkPos, int, LevelHeightAccessor, LevelLightEngine, ChunkHolder.LevelChangeListener, ChunkHolder.PlayerProvider)", """
                this.chunkMap = (ChunkMap)playersWatchingChunkProvider; // Paper
        """);
        source.replace("after ChunkHolder/<init>(ChunkPos, int, LevelHeightAccessor, LevelLightEngine, ChunkHolder.LevelChangeListener, ChunkHolder.PlayerProvider)", "before ChunkHolder/getFullChunkNow()", """

            // Paper start
            public @Nullable ChunkAccess getAvailableChunkNow() {
                return this.newChunkHolder.getCurrentChunk(); // Paper - rewrite chunk system
            }
            // Paper end
            // CraftBukkit start
        """);
        source.replace("head ChunkHolder/getFullChunkNow()", "tail ChunkHolder/getFullChunkNow()", """
                // Paper start - rewrite chunk system
                ChunkAccess chunk = this.getAvailableChunkNow();
                if (!this.isFullChunkReady() || !(chunk instanceof LevelChunk)) return null; // instanceof to avoid a race condition on off-main threads
                return (LevelChunk)chunk;
                // Paper end - rewrite chunk system
        """);
        source.replace("head ChunkHolder/getFullChunkNowUnchecked()", "tail ChunkHolder/getFullChunkNowUnchecked()", """
                // Paper start - rewrite chunk system
                ChunkAccess chunk = this.getAvailableChunkNow();
                return chunk instanceof LevelChunk ? (LevelChunk)chunk : null;
                // Paper end - rewrite chunk system
        """);
        source.replace("head ChunkHolder/getFutureIfPresentUnchecked(ChunkStatus)", "tail ChunkHolder/getFutureIfPresentUnchecked(ChunkStatus)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkHolder/getFutureIfPresent(ChunkStatus)", "tail ChunkHolder/getFutureIfPresent(ChunkStatus)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("before ChunkHolder/getTickingChunkFuture()", "tail ChunkHolder/getTickingChunkFuture()", """
            public final CompletableFuture<Either<LevelChunk, ChunkHolder.ChunkLoadingFailure>> getTickingChunkFuture() { // Paper - final for inline
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("before ChunkHolder/getEntityTickingChunkFuture()", "tail ChunkHolder/getEntityTickingChunkFuture()", """
            public final CompletableFuture<Either<LevelChunk, ChunkHolder.ChunkLoadingFailure>> getEntityTickingChunkFuture() { // Paper - final for inline
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("before ChunkHolder/getFullChunkFuture()", "tail ChunkHolder/getFullChunkFuture()", """
            public final CompletableFuture<Either<LevelChunk, ChunkHolder.ChunkLoadingFailure>> getFullChunkFuture() { // Paper - final for inline
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkHolder/getTickingChunk()", "tail ChunkHolder/getTickingChunk()", """
            public final LevelChunk getTickingChunk() { // Paper - final for inline
                // Paper start - rewrite chunk system
                if (!this.isTickingReady()) {
                    return null;
                }
                return (LevelChunk)this.getAvailableChunkNow();
                // Paper end - rewrite chunk system
        """);
        source.replace("head ChunkHolder/getFullChunk()", "tail ChunkHolder/getFullChunk()", """
            public final LevelChunk getFullChunk() { // Paper - final for inline
                // Paper start - rewrite chunk system
                if (!this.isFullChunkReady()) {
                    return null;
                }
                return (LevelChunk)this.getAvailableChunkNow();
                // Paper end - rewrite chunk system
        """);
        source.replace("before ChunkHolder/getLastAvailableStatus()/i", "after ChunkHolder/getLastAvailableStatus()/completablefuture", """
                return this.newChunkHolder.getCurrentGenStatus(); // Paper - rewrite chunk system
            }
        """);
        source.replace("before ChunkHolder/getLastAvailableStatus()/if", "tail ChunkHolder/getLastAvailableStatus()", """
            // Paper start
            public ChunkStatus getChunkHolderStatus() {
                return this.newChunkHolder.getCurrentGenStatus(); // Paper - rewrite chunk system
        """);
        source.insert("after ChunkHolder/getLastAvailableStatus()", """
            // Paper end
        """);
        source.replace("before ChunkHolder/getLastAvailable()/i", "tail ChunkHolder/getLastAvailable()", """
                return this.newChunkHolder.getCurrentChunk(); // Paper - rewrite chunk system
        """);
        source.replace("ChunkHolder/getChunkToSave()", """
            // Paper - rewrite chunk system
        """);
        source.replace("head ChunkHolder/blockChanged(BlockPos)", "after ChunkHolder/blockChanged(BlockPos)/chunk", """
                LevelChunk chunk = this.getSendingChunk(); // Paper - no-tick view distance
        """);
        source.replace("after ChunkHolder/blockChanged(BlockPos)/equal_to", "after ChunkHolder/blockChanged(BlockPos)/boolean_literal", """
                        this.hasChangedSections = true; this.addToBroadcastMap(); // Paper - optimise chunk tick iteration
        """);
        source.replace("head ChunkHolder/sectionLightChanged(LightLayer, int)", "after ChunkHolder/sectionLightChanged(LightLayer, int)/either", """
                // Paper start - no-tick view distance
        """);
        source.replace("before ChunkHolder/sectionLightChanged(LightLayer, int)/if [1/5]", "after ChunkHolder/sectionLightChanged(LightLayer, int)/call left", """
                if (true) {
                    ChunkAccess ichunkaccess = this.getAvailableChunkNow();
        """);
        source.replace("ChunkHolder/sectionLightChanged(LightLayer, int)/chunk", """
                        LevelChunk chunk = this.getSendingChunk();
                        // Paper end - no-tick view distance
        """);
        source.insert("before ChunkHolder/sectionLightChanged(LightLayer, int)/l", """
                            this.addToBroadcastMap(); // Paper - optimise chunk tick iteration
        """);
        source.insert("before ChunkHolder/broadcastChanges(LevelChunk)", """
            // Paper start - optimise chunk tick iteration
            public final boolean needsBroadcastChanges() {
                return this.hasChangedSections || !this.skyChangedLightSectionFilter.isEmpty() || !this.blockChangedLightSectionFilter.isEmpty();
            }

            private void addToBroadcastMap() {
                org.spigotmc.AsyncCatcher.catchOp("ChunkHolder update");
                this.chunkMap.needsChangeBroadcasting.add(this);
            }
            // Paper end - optimise chunk tick iteration

        """);
        source.replace("head ChunkHolder/broadcastChanges(LevelChunk)", "before ChunkHolder/broadcastChanges(LevelChunk)/world", """
                if (this.needsBroadcastChanges()) { // Paper - moved into above, other logic needs to call
        """);
        source.replace("head ChunkHolder/broadcast(Packet<?>, boolean)", "tail ChunkHolder/broadcast(Packet<?>, boolean)", """
                // Paper start - per player view distance
                // there can be potential desync with player's last mapped section and the view distance map, so use the
                // view distance map here.
                com.destroystokyo.paper.util.misc.PlayerAreaMap viewDistanceMap = this.chunkMap.playerChunkManager.broadcastMap; // Paper - replace old player chunk manager
                com.destroystokyo.paper.util.misc.PooledLinkedHashSets.PooledObjectLinkedOpenHashSet<ServerPlayer> players = viewDistanceMap.getObjectsInRange(this.pos);
                if (players == null) {
                    return;
                }

                Object[] backingSet = players.getBackingSet();
                for (int i = 0, len = backingSet.length; i < len; ++i) {
                    if (!(backingSet[i] instanceof ServerPlayer player)) {
                        continue;
                    }
                    if (!this.chunkMap.playerChunkManager.isChunkSent(player, this.pos.x, this.pos.z, onlyOnWatchDistanceEdge)) {
                        continue;
                    }
                    player.connection.send(packet);
                }
                // Paper end - per player view distance
        """);
        source.replace("before ChunkHolder/getOrScheduleFuture(ChunkStatus, ChunkMap)", "after ChunkHolder/getOrScheduleFuture(ChunkStatus, ChunkMap)/call get", """
            // Paper - rewrite chunk system
        """);
        source.replace("before ChunkHolder/getOrScheduleFuture(ChunkStatus, ChunkMap)/not_equal_to", "tail ChunkHolder/getOrScheduleFuture(ChunkStatus, ChunkMap)", """
            public ChunkHolder.FullChunkStatus getFullStatus() {
                return this.newChunkHolder.getChunkStatus(); // Paper - rewrite chunk system
        """);
        source.replace("before ChunkHolder/addSaveDependency(String, CompletableFuture<?>)", "head ChunkHolder/getPos()", """
            public final ChunkPos getPos() { // Paper - final for inline
        """);
        source.replace("before ChunkHolder/getTicketLevel()", "tail ChunkHolder/getTicketLevel()", """
            public final int getTicketLevel() { // Paper - final for inline
                return this.newChunkHolder.getTicketLevel(); // Paper - rewrite chunk system
        """);
        source.replace("before ChunkHolder/getQueueLevel()", "after ChunkHolder/updateFutures(ChunkMap, Executor)", """
            // Paper - rewrite chunk system
        """);
        source.replace("before ChunkHolder/wasAccessibleSinceLastSave()", "after ChunkHolder/refreshAccessibility()", """
            // Paper - rewrite chunk system
        """);
        source.replace("head ChunkHolder/replaceProtoChunk(ImposterProtoChunk)", "tail ChunkHolder/replaceProtoChunk(ImposterProtoChunk)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkHolder/getAllFutures()", "tail ChunkHolder/getAllFutures()", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.insert("tail ChunkHolder", """

            // Paper start
            public final boolean isEntityTickingReady() {
                return this.newChunkHolder.isEntityTickingReady(); // Paper - rewrite chunk system
            }

            public final boolean isTickingReady() {
                return this.newChunkHolder.isTickingReady(); // Paper - rewrite chunk system
            }

            public final boolean isFullChunkReady() {
                return this.newChunkHolder.isFullChunkReady(); // Paper - rewrite chunk system
            }
            // Paper end
        """);
    }
}
