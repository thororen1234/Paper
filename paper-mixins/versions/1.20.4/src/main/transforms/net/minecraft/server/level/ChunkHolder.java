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
        source.replace("after ChunkHolder/playerProvider", "after ChunkHolder/sendSync", """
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
                // Paper start - optimise chunk tick iteration
                if (this.needsBroadcastChanges()) {
                    this.chunkMap.needsChangeBroadcasting.add(this);
                }
                // Paper end - optimise chunk tick iteration
            }

            public void onChunkRemove() {
                // Paper start - optimise chunk tick iteration
                if (this.needsBroadcastChanges()) {
                    this.chunkMap.needsChangeBroadcasting.remove(this);
                }
                // Paper end - optimise chunk tick iteration
            }
            // Paper end

            public final io.papermc.paper.chunk.system.scheduling.NewChunkHolder newChunkHolder; // Paper - rewrite chunk system

            // Paper start - replace player chunk loader
            private final com.destroystokyo.paper.util.maplist.ReferenceList<ServerPlayer> playersSentChunkTo = new com.destroystokyo.paper.util.maplist.ReferenceList<>();

            public void addPlayer(ServerPlayer player) {
                if (!this.playersSentChunkTo.add(player)) {
                    throw new IllegalStateException("Already sent chunk " + this.pos + " in world '" + this.chunkMap.level.getWorld().getName() + "' to player " + player);
                }
            }

            public void removePlayer(ServerPlayer player) {
                if (!this.playersSentChunkTo.remove(player)) {
                    throw new IllegalStateException("Have not sent chunk " + this.pos + " in world '" + this.chunkMap.level.getWorld().getName() + "' to player " + player);
                }
            }

            public boolean hasChunkBeenSent() {
                return this.playersSentChunkTo.size() != 0;
            }

            public boolean hasBeenSent(ServerPlayer to) {
                return this.playersSentChunkTo.contains(to);
            }
            // Paper end - replace player chunk loader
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
        source.replace("head ChunkHolder/getChunkSendSyncFuture()", "tail ChunkHolder/getChunkSendSyncFuture()", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkHolder/getChunkToSend()/block", "tail ChunkHolder/getChunkToSend()", """
                return this.getSendingChunk(); // Paper - rewrite chunk system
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
                // Paper start - replace player chunk loader
                if (this.playersSentChunkTo.size() == 0) {
                    return;
                }
                // Paper end - replace player chunk loader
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
        source.replace("before ChunkHolder/sectionLightChanged(LightLayer, int)/use chunk", "before ChunkHolder/sectionLightChanged(LightLayer, int)/j", """
                        if (this.playersSentChunkTo.size() != 0 && chunk != null) { // Paper - replace player chunk loader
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
                io.papermc.paper.util.TickThread.ensureTickThread(this.chunkMap.level, this.pos, "Asynchronous ChunkHolder update is not allowed");
                this.chunkMap.needsChangeBroadcasting.add(this);
            }
            // Paper end - optimise chunk tick iteration

        """);
        source.replace("head ChunkHolder/broadcastChanges(LevelChunk)", "before ChunkHolder/broadcastChanges(LevelChunk)/world", """
                if (this.needsBroadcastChanges()) { // Paper - optimise chunk tick iteration; moved into above, other logic needs to call
        """);
        source.replace("head ChunkHolder/broadcastChanges(LevelChunk)/block [3/11]", "before ChunkHolder/broadcastChanges(LevelChunk)/if [3/7]", """
                        list = this.getPlayers(true); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkHolder/broadcastChanges(LevelChunk)/block [5/11]", "after ChunkHolder/broadcastChanges(LevelChunk)/assignment [2/4]", """
                        list = this.getPlayers(false); // Paper - rewrite chunk system
        """);
        source.insert("before ChunkHolder/broadcast(List<ServerPlayer>, Packet<?>)", """
            // Paper start - rewrite chunk system
            public List<ServerPlayer> getPlayers(boolean onlyOnWatchDistanceEdge){
                List<ServerPlayer> ret = new java.util.ArrayList<>();
                for (int i = 0, len = this.playersSentChunkTo.size(); i < len; ++i) {
                    ServerPlayer player = this.playersSentChunkTo.getUnchecked(i);
                    if (onlyOnWatchDistanceEdge && !this.chunkMap.level.playerChunkLoader.isChunkSent(player, this.pos.x, this.pos.z, onlyOnWatchDistanceEdge)) {
                        continue;
                    }
                    ret.add(player);
                }

                return ret;
            }

            public void broadcast(Packet<?> packet, boolean onlyOnWatchDistanceEdge) {
                this.broadcast(this.getPlayers(onlyOnWatchDistanceEdge), packet);
            }
            // Paper end - rewrite chunk system

        """);
        source.replace("before ChunkHolder/getOrScheduleFuture(ChunkStatus, ChunkMap)", "after ChunkHolder/getOrScheduleFuture(ChunkStatus, ChunkMap)/call get", """
            // Paper - rewrite chunk system
        """);
        source.replace("before ChunkHolder/getOrScheduleFuture(ChunkStatus, ChunkMap)/not_equal_to", "tail ChunkHolder/getOrScheduleFuture(ChunkStatus, ChunkMap)", """
            public FullChunkStatus getFullStatus() {
                return this.newChunkHolder.getChunkStatus(); // Paper - rewrite chunk system) {
        """);
        source.replace("before ChunkHolder/addSaveDependency(String, CompletableFuture<?>)", "head ChunkHolder/getPos()", """
            public final ChunkPos getPos() { // Paper - final for inline
        """);
        source.replace("before ChunkHolder/getTicketLevel()", "tail ChunkHolder/getTicketLevel()", """
            public final int getTicketLevel() { // Paper - final for inline
                return this.newChunkHolder.getTicketLevel(); // Paper - rewrite chunk system
        """);
        source.replace("before ChunkHolder/getQueueLevel()", "after ChunkHolder/refreshAccessibility()", """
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
