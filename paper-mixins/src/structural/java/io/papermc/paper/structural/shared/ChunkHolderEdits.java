package io.papermc.paper.structural.shared;

import io.papermc.paper.structural.Source;

public final class ChunkHolderEdits {

    private ChunkHolderEdits() {
    }

    public static void addChunkMap(final Source source) {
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
    }

    public static void addChunkSystemState(final Source source, final String start, final String end) {
        source.replace(start, end, """
            // Paper - rewrite chunk system

            // Paper start - rewrite chunk system
            private ca.spottedleaf.moonrise.patches.chunk_system.scheduling.NewChunkHolder newChunkHolder;

            private static final ServerPlayer[] EMPTY_PLAYER_ARRAY = new ServerPlayer[0];
            private final ca.spottedleaf.moonrise.common.list.ReferenceList<ServerPlayer> playersSentChunkTo = new ca.spottedleaf.moonrise.common.list.ReferenceList<>(EMPTY_PLAYER_ARRAY);

            private ChunkMap getChunkMap() {
                return (ChunkMap)this.playerProvider;
            }

            @Override
            public final ca.spottedleaf.moonrise.patches.chunk_system.scheduling.NewChunkHolder moonrise$getRealChunkHolder() {
                return this.newChunkHolder;
            }

            @Override
            public final void moonrise$setRealChunkHolder(final ca.spottedleaf.moonrise.patches.chunk_system.scheduling.NewChunkHolder newChunkHolder) {
                this.newChunkHolder = newChunkHolder;
            }

            @Override
            public final void moonrise$addReceivedChunk(final ServerPlayer player) {
                if (!this.playersSentChunkTo.add(player)) {
                    throw new IllegalStateException("Already sent chunk " + this.pos + " in world '" + ca.spottedleaf.moonrise.common.util.WorldUtil.getWorldName(this.getChunkMap().level) + "' to player " + player);
                }
            }

            @Override
            public final void moonrise$removeReceivedChunk(final ServerPlayer player) {
                if (!this.playersSentChunkTo.remove(player)) {
                    throw new IllegalStateException("Already sent chunk " + this.pos + " in world '" + ca.spottedleaf.moonrise.common.util.WorldUtil.getWorldName(this.getChunkMap().level) + "' to player " + player);
                }
            }

            @Override
            public final boolean moonrise$hasChunkBeenSent() {
                return this.playersSentChunkTo.size() != 0;
            }

            @Override
            public final boolean moonrise$hasChunkBeenSent(final ServerPlayer to) {
                return this.playersSentChunkTo.contains(to);
            }

            @Override
            public final List<ServerPlayer> moonrise$getPlayers(final boolean onlyOnWatchDistanceEdge) {
                final List<ServerPlayer> ret = new java.util.ArrayList<>();
                final ServerPlayer[] raw = this.playersSentChunkTo.getRawDataUnchecked();
                for (int i = 0, len = this.playersSentChunkTo.size(); i < len; ++i) {
                    final ServerPlayer player = raw[i];
                    if (onlyOnWatchDistanceEdge && !((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.getChunkMap().level).moonrise$getPlayerChunkLoader().isChunkSent(player, this.pos.x, this.pos.z, onlyOnWatchDistanceEdge)) {
                        continue;
                    }
                    ret.add(player);
                }

                return ret;
            }

            @Override
            public final LevelChunk moonrise$getFullChunk() {
                if (this.newChunkHolder.isFullChunkReady()) {
                    if (this.newChunkHolder.getCurrentChunk() instanceof LevelChunk levelChunk) {
                        return levelChunk;
                    } // else: race condition: chunk unload
                }
                return null;
            }

            private boolean isRadiusLoaded(final int radius) {
                final ca.spottedleaf.moonrise.patches.chunk_system.scheduling.ChunkHolderManager manager = ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.getChunkMap().level).moonrise$getChunkTaskScheduler()
                    .chunkHolderManager;
                final ChunkPos pos = this.pos;
                final int chunkX = pos.x;
                final int chunkZ = pos.z;
                for (int dz = -radius; dz <= radius; ++dz) {
                    for (int dx = -radius; dx <= radius; ++dx) {
                        if ((dx | dz) == 0) {
                            continue;
                        }

                        final ca.spottedleaf.moonrise.patches.chunk_system.scheduling.NewChunkHolder holder = manager.getChunkHolder(dx + chunkX, dz + chunkZ);

                        if (holder == null || !holder.isFullChunkReady()) {
                            return false;
                        }
                    }
                }

                return true;
            }
            // Paper end - rewrite chunk system
        """);
    }
}
