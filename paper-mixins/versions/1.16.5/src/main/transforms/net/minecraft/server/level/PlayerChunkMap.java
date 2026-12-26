package io.papermc.paper.transforms.net.minecraft.server.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PlayerChunkMap implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access ImmutableList", """
        import co.aikar.timings.Timing; // Paper
        import com.destroystokyo.paper.PaperWorldConfig; // Paper
        """);
        source.insert("before access Lists", """
        import com.google.common.collect.ComparisonChain; // Paper
        """);
        source.insert("after access Long2ByteOpenHashMap", """
        import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap; // Paper
        """);
        source.insert("after access Writer", """
        import java.util.HashMap; // Paper
        """);
        source.insert("after access List", """
        import java.util.Map; // Paper
        """);
        source.insert("before access CompletableFuture", """
        import java.util.UUID; // Paper
        """);
        source.insert("before access core", """
        import net.minecraft.core.BlockPosition;
        """);
        source.insert("before access progress", """
        import net.minecraft.network.protocol.game.PacketPlayOutViewDistance;
        import net.minecraft.server.MCUtil;
        import net.minecraft.server.MinecraftServer;
        """);
        source.insert("after access progress", """
        import net.minecraft.server.network.PlayerConnection;
        """);
        source.insert("before access ai", """
        import net.minecraft.world.entity.EnumCreatureType;
        """);
        source.insert("before access Chunk", """
        import net.minecraft.world.level.World;
        """);
        source.insert("before access ChunkStatus", """
        import net.minecraft.world.level.chunk.ChunkSection;
        """);
        source.insert("after access IChunkLoader", """
        import net.minecraft.world.level.chunk.storage.RegionFile;
        """);
        source.insert("after access Convertable", """
        import net.minecraft.world.level.storage.WorldDataServer;
        """);
        source.insert("after access phys", """
        import it.unimi.dsi.fastutil.objects.ObjectRBTreeSet; // Paper
        """);
        source.insert("after access Logger", """

        import org.bukkit.entity.Player; // CraftBukkit
        import org.spigotmc.AsyncCatcher;
        """);
        source.replace("after PlayerChunkMap/plus", "after PlayerChunkMap/visibleChunks", """
            // Paper start - faster copying
            public final Long2ObjectLinkedOpenHashMap<PlayerChunk> updatingChunks = new com.destroystokyo.paper.util.map.Long2ObjectLinkedOpenHashMapFastCopy<>(); // Paper - faster copying
            public final Long2ObjectLinkedOpenHashMap<PlayerChunk> visibleChunks = new ProtectedVisibleChunksMap(); // Paper - faster copying

            private class ProtectedVisibleChunksMap extends com.destroystokyo.paper.util.map.Long2ObjectLinkedOpenHashMapFastCopy<PlayerChunk> {
                @Override
                public PlayerChunk put(long k, PlayerChunk playerChunk) {
                    throw new UnsupportedOperationException("Updating visible Chunks");
                }

                @Override
                public PlayerChunk remove(long k) {
                    throw new UnsupportedOperationException("Removing visible Chunks");
                }

                @Override
                public PlayerChunk get(long k) {
                    return PlayerChunkMap.this.getVisibleChunk(k);
                }

                public PlayerChunk safeGet(long k) {
                    return super.get(k);
                }
            }
            // Paper end
            public final com.destroystokyo.paper.util.map.Long2ObjectLinkedOpenHashMapFastCopy<PlayerChunk> pendingVisibleChunks = new com.destroystokyo.paper.util.map.Long2ObjectLinkedOpenHashMapFastCopy<PlayerChunk>(); // Paper - this is used if the visible chunks is updated while iterating only
            public transient com.destroystokyo.paper.util.map.Long2ObjectLinkedOpenHashMapFastCopy<PlayerChunk> visibleChunksClone; // Paper - used for async access of visible chunks, clone and cache only when needed
        """);
        source.replace("after PlayerChunkMap/pendingUnload", "before PlayerChunkMap/world", """
            public final LongSet loadedChunks; // Paper - private -> public
        """);
        source.insert("after PlayerChunkMap/executor", """
            final java.util.concurrent.Executor mainInvokingExecutor; // Paper
        """);
        source.replace("PlayerChunkMap/l", """
            private final Supplier<WorldPersistentData> l; public final Supplier<WorldPersistentData> getWorldPersistentDataSupplier() { return this.l; } // Paper - OBFHELPER
        """);
        source.replace("PlayerChunkMap/mailboxMain", """
            public final Mailbox<ChunkTaskQueueSorter.a<Runnable>> mailboxMain; // Paper - private -> public
            // Paper start
            final Mailbox<ChunkTaskQueueSorter.a<Runnable>> mailboxLight;
            public void addLightTask(PlayerChunk playerchunk, Runnable run) {
                this.mailboxLight.a(ChunkTaskQueueSorter.a(playerchunk, run));
            }
            // Paper end
        """);
        source.replace("after PlayerChunkMap/worldLoadListener", "before PlayerChunkMap/u", """
            public final PlayerChunkMap.a chunkDistanceManager; public final ChunkMapDistance getChunkDistanceManager() { return this.chunkDistanceManager; } // Paper - OBFHELPER
        """);
        source.replace("after PlayerChunkMap/u", "before PlayerChunkMap/w", """
            public final DefinedStructureManager definedStructureManager; // Paper - private -> public
        """);
        source.replace("after PlayerChunkMap/z", "after PlayerChunkMap/viewDistance", """
            private final Queue<Runnable> A; private final Queue<Runnable> getUnloadQueueTasks() { return this.A; } // Paper - OBFHELPER
            int viewDistance; // Paper - private -> package private
            public final com.destroystokyo.paper.util.PlayerMobDistanceMap playerMobDistanceMap; // Paper
        """);
        source.insert("before PlayerChunkMap/<init>(WorldServer, Convertable.ConversionSession, DataFixer, DefinedStructureManager, Executor, IAsyncTaskHandler<Runnable>, ILightAccess, ChunkGenerator, WorldLoadListener, Supplier<WorldPersistentData>, int, boolean)", """
            // CraftBukkit start - recursion-safe executor for Chunk loadCallback() and unloadCallback()
            public final CallbackExecutor callbackExecutor = new CallbackExecutor();
            public static final class CallbackExecutor implements java.util.concurrent.Executor, Runnable {

                // Paper start - replace impl with recursive safe multi entry queue
                // it's possible to schedule multiple tasks currently, so it's vital we change this impl
                // If we recurse into the executor again, we will append to another queue, ensuring task order consistency
                private java.util.ArrayDeque<Runnable> queued = new java.util.ArrayDeque<>();

                @Override
                public void execute(Runnable runnable) {
                    AsyncCatcher.catchOp("Callback Executor execute");
                    if (queued == null) {
                        queued = new java.util.ArrayDeque<>();
                    }
                    queued.add(runnable);
                }

                @Override
                public void run() {
                    AsyncCatcher.catchOp("Callback Executor run");
                    if (queued == null) {
                        return;
                    }
                    java.util.ArrayDeque<Runnable> queue = queued;
                    queued = null;
                    Runnable task;
                    while ((task = queue.pollFirst()) != null) {
                        task.run();
                    }
                }
                // Paper end
            };
            // CraftBukkit end

            final CallbackExecutor chunkLoadConversionCallbackExecutor = new CallbackExecutor(); // Paper

            // Paper start - distance maps
            private final com.destroystokyo.paper.util.misc.PooledLinkedHashSets<EntityPlayer> pooledLinkedPlayerHashSets = new com.destroystokyo.paper.util.misc.PooledLinkedHashSets<>();
            // Paper start - use distance map to optimise tracker
            public static boolean isLegacyTrackingEntity(Entity entity) {
                return entity.isLegacyTrackingEntity;
            }

            // inlined EnumMap, TrackingRange.TrackingRangeType
            static final org.spigotmc.TrackingRange.TrackingRangeType[] TRACKING_RANGE_TYPES = org.spigotmc.TrackingRange.TrackingRangeType.values();
            public final com.destroystokyo.paper.util.misc.PlayerAreaMap[] playerEntityTrackerTrackMaps;
            final int[] entityTrackerTrackRanges;

            private int convertSpigotRangeToVanilla(final int vanilla) {
                return MinecraftServer.getServer().applyTrackingRangeScale(vanilla);
            }
            // Paper end - use distance map to optimise tracker
            // Paper start - optimise PlayerChunkMap#isOutsideRange
            // A note about the naming used here:
            // Previously, mojang used a "spawn range" of 8 for controlling both ticking and
            // mob spawn range. However, spigot makes the spawn range configurable by
            // checking if the chunk is in the tick range (8) and the spawn range
            // obviously this means a spawn range > 8 cannot be implemented

            // these maps are named after spigot's uses
            public final com.destroystokyo.paper.util.misc.PlayerAreaMap playerMobSpawnMap; // this map is absent from updateMaps since it's controlled at the start of the chunkproviderserver tick
            public final com.destroystokyo.paper.util.misc.PlayerAreaMap playerChunkTickRangeMap;
            // Paper end - optimise PlayerChunkMap#isOutsideRange
            // Paper start - no-tick view distance
            int noTickViewDistance;
            public final int getRawNoTickViewDistance() {
                return this.noTickViewDistance;
            }
            public final int getEffectiveNoTickViewDistance() {
                return this.noTickViewDistance == -1 ? this.getEffectiveViewDistance() : this.noTickViewDistance;
            }
            public final int getLoadViewDistance() {
                return Math.max(this.getEffectiveViewDistance(), this.getEffectiveNoTickViewDistance());
            }

            public final com.destroystokyo.paper.util.misc.PlayerAreaMap playerViewDistanceBroadcastMap;
            public final com.destroystokyo.paper.util.misc.PlayerAreaMap playerViewDistanceTickMap;
            public final com.destroystokyo.paper.util.misc.PlayerAreaMap playerViewDistanceNoTickMap;
            // Paper end - no-tick view distance

            void addPlayerToDistanceMaps(EntityPlayer player) {
                int chunkX = MCUtil.getChunkCoordinate(player.locX());
                int chunkZ = MCUtil.getChunkCoordinate(player.locZ());
                // Note: players need to be explicitly added to distance maps before they can be updated
                // Paper start - use distance map to optimise entity tracker
                for (int i = 0, len = TRACKING_RANGE_TYPES.length; i < len; ++i) {
                    com.destroystokyo.paper.util.misc.PlayerAreaMap trackMap = this.playerEntityTrackerTrackMaps[i];
                    int trackRange = this.entityTrackerTrackRanges[i];

                    trackMap.add(player, chunkX, chunkZ, Math.min(trackRange, this.getEffectiveViewDistance()));
                }
                // Paper end - use distance map to optimise entity tracker
                // Paper start - optimise PlayerChunkMap#isOutsideRange
                this.playerChunkTickRangeMap.add(player, chunkX, chunkZ, ChunkMapDistance.MOB_SPAWN_RANGE);
                // Paper end - optimise PlayerChunkMap#isOutsideRange
                // Paper start - no-tick view distance
                int effectiveTickViewDistance = this.getEffectiveViewDistance();
                int effectiveNoTickViewDistance = Math.max(this.getEffectiveNoTickViewDistance(), effectiveTickViewDistance);

                if (!this.cannotLoadChunks(player)) {
                    this.playerViewDistanceTickMap.add(player, chunkX, chunkZ, effectiveTickViewDistance);
                    this.playerViewDistanceNoTickMap.add(player, chunkX, chunkZ, effectiveNoTickViewDistance + 2); // clients need chunk 1 neighbour, and we need another 1 for sending those extra neighbours (as we require neighbours to send)
                }

                player.needsChunkCenterUpdate = true;
                this.playerViewDistanceBroadcastMap.add(player, chunkX, chunkZ, effectiveNoTickViewDistance + 1); // clients need an extra neighbour to render the full view distance configured
                player.needsChunkCenterUpdate = false;
                // Paper end - no-tick view distance
            }

            void removePlayerFromDistanceMaps(EntityPlayer player) {
                // Paper start - use distance map to optimise tracker
                for (int i = 0, len = TRACKING_RANGE_TYPES.length; i < len; ++i) {
                    this.playerEntityTrackerTrackMaps[i].remove(player);
                }
                // Paper end - use distance map to optimise tracker
                // Paper start - optimise PlayerChunkMap#isOutsideRange
                this.playerMobSpawnMap.remove(player);
                this.playerChunkTickRangeMap.remove(player);
                // Paper end - optimise PlayerChunkMap#isOutsideRange
                // Paper start - no-tick view distance
                this.playerViewDistanceBroadcastMap.remove(player);
                this.playerViewDistanceTickMap.remove(player);
                this.playerViewDistanceNoTickMap.remove(player);
                // Paper end - no-tick view distance
            }

            void updateMaps(EntityPlayer player) {
                int chunkX = MCUtil.getChunkCoordinate(player.locX());
                int chunkZ = MCUtil.getChunkCoordinate(player.locZ());
                // Note: players need to be explicitly added to distance maps before they can be updated
                // Paper start - use distance map to optimise entity tracker
                for (int i = 0, len = TRACKING_RANGE_TYPES.length; i < len; ++i) {
                    com.destroystokyo.paper.util.misc.PlayerAreaMap trackMap = this.playerEntityTrackerTrackMaps[i];
                    int trackRange = this.entityTrackerTrackRanges[i];

                    trackMap.update(player, chunkX, chunkZ, Math.min(trackRange, this.getEffectiveViewDistance()));
                }
                // Paper end - use distance map to optimise entity tracker
                // Paper start - optimise PlayerChunkMap#isOutsideRange
                this.playerChunkTickRangeMap.update(player, chunkX, chunkZ, ChunkMapDistance.MOB_SPAWN_RANGE);
                // Paper end - optimise PlayerChunkMap#isOutsideRange
                // Paper start - no-tick view distance
                int effectiveTickViewDistance = this.getEffectiveViewDistance();
                int effectiveNoTickViewDistance = Math.max(this.getEffectiveNoTickViewDistance(), effectiveTickViewDistance);

                if (!this.cannotLoadChunks(player)) {
                    this.playerViewDistanceTickMap.update(player, chunkX, chunkZ, effectiveTickViewDistance);
                    this.playerViewDistanceNoTickMap.update(player, chunkX, chunkZ, effectiveNoTickViewDistance + 2); // clients need chunk 1 neighbour, and we need another 1 for sending those extra neighbours (as we require neighbours to send)
                }

                player.needsChunkCenterUpdate = true;
                this.playerViewDistanceBroadcastMap.update(player, chunkX, chunkZ, effectiveNoTickViewDistance + 1); // clients need an extra neighbour to render the full view distance configured
                player.needsChunkCenterUpdate = false;
                // Paper end - no-tick view distance
            }
            // Paper end

            private final java.util.concurrent.ExecutorService lightThread;
        """);
        source.replace("after PlayerChunkMap/<init>(WorldServer, Convertable.ConversionSession, DataFixer, DefinedStructureManager, Executor, IAsyncTaskHandler<Runnable>, ILightAccess, ChunkGenerator, WorldLoadListener, Supplier<WorldPersistentData>, int, boolean)/call super", "after PlayerChunkMap/<init>(WorldServer, Convertable.ConversionSession, DataFixer, DefinedStructureManager, Executor, IAsyncTaskHandler<Runnable>, ILightAccess, ChunkGenerator, WorldLoadListener, Supplier<WorldPersistentData>, int, boolean)/call clone", """
                //this.visibleChunks = this.updatingChunks.clone(); // Paper - no more cloning
        """);
        source.replace("after PlayerChunkMap/<init>(WorldServer, Convertable.ConversionSession, DataFixer, DefinedStructureManager, Executor, IAsyncTaskHandler<Runnable>, ILightAccess, ChunkGenerator, WorldLoadListener, Supplier<WorldPersistentData>, int, boolean)/new Long2ByteOpenHashMap", "after PlayerChunkMap/<init>(WorldServer, Convertable.ConversionSession, DataFixer, DefinedStructureManager, Executor, IAsyncTaskHandler<Runnable>, ILightAccess, ChunkGenerator, WorldLoadListener, Supplier<WorldPersistentData>, int, boolean)/call newConcurrentLinkedQueue", """
                this.A = new com.destroystokyo.paper.utils.CachedSizeConcurrentLinkedQueue<>(); // Paper - need constant-time size()
        """);
        source.insert("before PlayerChunkMap/<init>(WorldServer, Convertable.ConversionSession, DataFixer, DefinedStructureManager, Executor, IAsyncTaskHandler<Runnable>, ILightAccess, ChunkGenerator, WorldLoadListener, Supplier<WorldPersistentData>, int, boolean)/threadedmailbox", """
                // Paper start
                this.mainInvokingExecutor = (run) -> {
                    if (MCUtil.isMainThread()) {
                        run.run();
                    } else {
                        iasynctaskhandler.execute(run);
                    }
                };
                // Paper end
        """);
        source.replace("PlayerChunkMap/<init>(WorldServer, Convertable.ConversionSession, DataFixer, DefinedStructureManager, Executor, IAsyncTaskHandler<Runnable>, ILightAccess, ChunkGenerator, WorldLoadListener, Supplier<WorldPersistentData>, int, boolean)/threadedmailbox1", """
                // Paper start - use light thread
                ThreadedMailbox<Runnable> lightthreaded; ThreadedMailbox<Runnable> threadedmailbox1 = lightthreaded = ThreadedMailbox.a(lightThread = java.util.concurrent.Executors.newSingleThreadExecutor(r -> {
                    Thread thread = new Thread(r);
                    thread.setName(((WorldDataServer)world.getWorldData()).getName() + " - Light");
                    thread.setDaemon(true);
                    thread.setPriority(Thread.NORM_PRIORITY+1);
                    return thread;
                }), "light");
                // Paper end
        """);
        source.insert("before PlayerChunkMap/<init>(WorldServer, Convertable.ConversionSession, DataFixer, DefinedStructureManager, Executor, IAsyncTaskHandler<Runnable>, ILightAccess, ChunkGenerator, WorldLoadListener, Supplier<WorldPersistentData>, int, boolean)/call hasSkyLight", """
                this.mailboxLight = this.p.a(lightthreaded, false);// Paper
        """);
        source.replace("after PlayerChunkMap/<init>(WorldServer, Convertable.ConversionSession, DataFixer, DefinedStructureManager, Executor, IAsyncTaskHandler<Runnable>, ILightAccess, ChunkGenerator, WorldLoadListener, Supplier<WorldPersistentData>, int, boolean)/call hasSkyLight", "after PlayerChunkMap/<init>(WorldServer, Convertable.ConversionSession, DataFixer, DefinedStructureManager, Executor, IAsyncTaskHandler<Runnable>, ILightAccess, ChunkGenerator, WorldLoadListener, Supplier<WorldPersistentData>, int, boolean)/new PlayerChunkMap.a", """
                this.chunkDistanceManager = new PlayerChunkMap.a(executor, iasynctaskhandler); this.chunkDistanceManager.chunkMap = this; // Paper
        """);
        source.replace("PlayerChunkMap/<init>(WorldServer, Convertable.ConversionSession, DataFixer, DefinedStructureManager, Executor, IAsyncTaskHandler<Runnable>, ILightAccess, ChunkGenerator, WorldLoadListener, Supplier<WorldPersistentData>, int, boolean)/new VillagePlace", """
                this.m = new VillagePlace(new File(this.w, "poi"), datafixer, flag, this.world); // Paper
        """);
        source.insert("tail PlayerChunkMap/<init>(WorldServer, Convertable.ConversionSession, DataFixer, DefinedStructureManager, Executor, IAsyncTaskHandler<Runnable>, ILightAccess, ChunkGenerator, WorldLoadListener, Supplier<WorldPersistentData>, int, boolean)", """
                this.playerMobDistanceMap = this.world.paperConfig.perPlayerMobSpawns ? new com.destroystokyo.paper.util.PlayerMobDistanceMap() : null; // Paper
                // Paper start - use distance map to optimise entity tracker
                this.playerEntityTrackerTrackMaps = new com.destroystokyo.paper.util.misc.PlayerAreaMap[TRACKING_RANGE_TYPES.length];
                this.entityTrackerTrackRanges = new int[TRACKING_RANGE_TYPES.length];

                org.spigotmc.SpigotWorldConfig spigotWorldConfig = this.world.spigotConfig;

                for (int ordinal = 0, len = TRACKING_RANGE_TYPES.length; ordinal < len; ++ordinal) {
                    org.spigotmc.TrackingRange.TrackingRangeType trackingRangeType = TRACKING_RANGE_TYPES[ordinal];
                    int configuredSpigotValue;
                    switch (trackingRangeType) {
                        case PLAYER:
                            configuredSpigotValue = spigotWorldConfig.playerTrackingRange;
                            break;
                        case ANIMAL:
                            configuredSpigotValue = spigotWorldConfig.animalTrackingRange;
                            break;
                        case MONSTER:
                            configuredSpigotValue = spigotWorldConfig.monsterTrackingRange;
                            break;
                        case MISC:
                            configuredSpigotValue = spigotWorldConfig.miscTrackingRange;
                            break;
                        case OTHER:
                            configuredSpigotValue = spigotWorldConfig.otherTrackingRange;
                            break;
                        case ENDERDRAGON:
                            configuredSpigotValue = EntityTypes.ENDER_DRAGON.getChunkRange() * 16;
                            break;
                        default:
                            throw new IllegalStateException("Missing case for enum " + trackingRangeType);
                    }
                    configuredSpigotValue = convertSpigotRangeToVanilla(configuredSpigotValue);

                    int trackRange = (configuredSpigotValue >>> 4) + ((configuredSpigotValue & 15) != 0 ? 1 : 0);
                    this.entityTrackerTrackRanges[ordinal] = trackRange;

                    this.playerEntityTrackerTrackMaps[ordinal] = new com.destroystokyo.paper.util.misc.PlayerAreaMap(this.pooledLinkedPlayerHashSets);
                }
                // Paper end - use distance map to optimise entity tracker
                // Paper start - optimise PlayerChunkMap#isOutsideRange
                this.playerChunkTickRangeMap = new com.destroystokyo.paper.util.misc.PlayerAreaMap(this.pooledLinkedPlayerHashSets,
                    (EntityPlayer player, int rangeX, int rangeZ, int currPosX, int currPosZ, int prevPosX, int prevPosZ,
                     com.destroystokyo.paper.util.misc.PooledLinkedHashSets.PooledObjectLinkedOpenHashSet<EntityPlayer> newState) -> {
                        PlayerChunk playerChunk = PlayerChunkMap.this.getUpdatingChunk(MCUtil.getCoordinateKey(rangeX, rangeZ));
                        if (playerChunk != null) {
                            playerChunk.playersInChunkTickRange = newState;
                        }
                    },
                    (EntityPlayer player, int rangeX, int rangeZ, int currPosX, int currPosZ, int prevPosX, int prevPosZ,
                     com.destroystokyo.paper.util.misc.PooledLinkedHashSets.PooledObjectLinkedOpenHashSet<EntityPlayer> newState) -> {
                        PlayerChunk playerChunk = PlayerChunkMap.this.getUpdatingChunk(MCUtil.getCoordinateKey(rangeX, rangeZ));
                        if (playerChunk != null) {
                            playerChunk.playersInChunkTickRange = newState;
                        }
                    });
                this.playerMobSpawnMap = new com.destroystokyo.paper.util.misc.PlayerAreaMap(this.pooledLinkedPlayerHashSets,
                    (EntityPlayer player, int rangeX, int rangeZ, int currPosX, int currPosZ, int prevPosX, int prevPosZ,
                     com.destroystokyo.paper.util.misc.PooledLinkedHashSets.PooledObjectLinkedOpenHashSet<EntityPlayer> newState) -> {
                        PlayerChunk playerChunk = PlayerChunkMap.this.getUpdatingChunk(MCUtil.getCoordinateKey(rangeX, rangeZ));
                        if (playerChunk != null) {
                            playerChunk.playersInMobSpawnRange = newState;
                        }
                    },
                    (EntityPlayer player, int rangeX, int rangeZ, int currPosX, int currPosZ, int prevPosX, int prevPosZ,
                     com.destroystokyo.paper.util.misc.PooledLinkedHashSets.PooledObjectLinkedOpenHashSet<EntityPlayer> newState) -> {
                        PlayerChunk playerChunk = PlayerChunkMap.this.getUpdatingChunk(MCUtil.getCoordinateKey(rangeX, rangeZ));
                        if (playerChunk != null) {
                            playerChunk.playersInMobSpawnRange = newState;
                        }
                    });
                // Paper end - optimise PlayerChunkMap#isOutsideRange
                // Paper start - no-tick view distance
                this.setNoTickViewDistance(this.world.paperConfig.noTickViewDistance);
                this.playerViewDistanceTickMap = new com.destroystokyo.paper.util.misc.PlayerAreaMap(this.pooledLinkedPlayerHashSets,
                    (EntityPlayer player, int rangeX, int rangeZ, int currPosX, int currPosZ, int prevPosX, int prevPosZ,
                     com.destroystokyo.paper.util.misc.PooledLinkedHashSets.PooledObjectLinkedOpenHashSet<EntityPlayer> newState) -> {
                        checkHighPriorityChunks(player);
                        if (newState.size() != 1) {
                            return;
                        }
                        Chunk chunk = PlayerChunkMap.this.world.getChunkProvider().getChunkAtIfLoadedMainThreadNoCache(rangeX, rangeZ);
                        if (chunk == null || !chunk.areNeighboursLoaded(2)) {
                            return;
                        }

                        ChunkCoordIntPair chunkPos = new ChunkCoordIntPair(rangeX, rangeZ);
                        PlayerChunkMap.this.world.getChunkProvider().addTicketAtLevel(TicketType.PLAYER, chunkPos, 31, chunkPos); // entity ticking level, TODO check on update
                    },
                    (EntityPlayer player, int rangeX, int rangeZ, int currPosX, int currPosZ, int prevPosX, int prevPosZ,
                     com.destroystokyo.paper.util.misc.PooledLinkedHashSets.PooledObjectLinkedOpenHashSet<EntityPlayer> newState) -> {
                        if (newState != null) {
                            return;
                        }
                        ChunkCoordIntPair chunkPos = new ChunkCoordIntPair(rangeX, rangeZ);
                        PlayerChunkMap.this.world.getChunkProvider().removeTicketAtLevel(TicketType.PLAYER, chunkPos, 31, chunkPos); // entity ticking level, TODO check on update
                        PlayerChunkMap.this.world.getChunkProvider().clearPriorityTickets(chunkPos);
                    }, (player, prevPos, newPos) -> {
                    player.lastHighPriorityChecked = -1; // reset and recheck
                    checkHighPriorityChunks(player);
                });
                this.playerViewDistanceNoTickMap = new com.destroystokyo.paper.util.misc.PlayerAreaMap(this.pooledLinkedPlayerHashSets);
                this.playerViewDistanceBroadcastMap = new com.destroystokyo.paper.util.misc.PlayerAreaMap(this.pooledLinkedPlayerHashSets,
                    (EntityPlayer player, int rangeX, int rangeZ, int currPosX, int currPosZ, int prevPosX, int prevPosZ,
                     com.destroystokyo.paper.util.misc.PooledLinkedHashSets.PooledObjectLinkedOpenHashSet<EntityPlayer> newState) -> {
                        if (player.needsChunkCenterUpdate) {
                            player.needsChunkCenterUpdate = false;
                            player.playerConnection.sendPacket(new PacketPlayOutViewCentre(currPosX, currPosZ));
                        }
                        PlayerChunkMap.this.sendChunk(player, new ChunkCoordIntPair(rangeX, rangeZ), new Packet[2], false, true); // unloaded, loaded
                    },
                    (EntityPlayer player, int rangeX, int rangeZ, int currPosX, int currPosZ, int prevPosX, int prevPosZ,
                     com.destroystokyo.paper.util.misc.PooledLinkedHashSets.PooledObjectLinkedOpenHashSet<EntityPlayer> newState) -> {
                        PlayerChunkMap.this.sendChunk(player, new ChunkCoordIntPair(rangeX, rangeZ), null, true, false); // unloaded, loaded
                    });
                // Paper end - no-tick view distance
            }
            // Paper start - Chunk Prioritization
            public void queueHolderUpdate(PlayerChunk playerchunk) {
                Runnable runnable = () -> {
                    if (isUnloading(playerchunk)) {
                        return; // unloaded
                    }
                    chunkDistanceManager.pendingChunkUpdates.add(playerchunk);
                    if (!chunkDistanceManager.pollingPendingChunkUpdates) {
                        world.getChunkProvider().tickDistanceManager();
                    }
                };
                if (MCUtil.isMainThread()) {
                    // We can't use executor here because it will not execute tasks if its currently in the middle of executing tasks...
                    runnable.run();
                } else {
                    executor.execute(runnable);
                }
        """);
        source.insert("before PlayerChunkMap/a(ChunkCoordIntPair, Entity)", """
            private boolean isUnloading(PlayerChunk playerchunk) {
                return playerchunk == null || unloadQueue.contains(playerchunk.location.pair());
            }

            private void updateChunkPriorityMap(Long2IntOpenHashMap map, long chunk, int level) {
                int prev = map.getOrDefault(chunk, -1);
                if (level > prev) {
                    map.put(chunk, level);
                }
            }

            public void checkHighPriorityChunks(EntityPlayer player) {
                int currentTick = MinecraftServer.currentTick;
                if (currentTick - player.lastHighPriorityChecked < 20 || !player.isRealPlayer) { // weed out fake players
                    return;
                }
                player.lastHighPriorityChecked = currentTick;
                Long2IntOpenHashMap priorities = new Long2IntOpenHashMap();

                int viewDistance = getEffectiveNoTickViewDistance();
                BlockPosition.MutableBlockPosition pos = new BlockPosition.MutableBlockPosition();

                // Prioritize circular near
                double playerChunkX = MathHelper.floor(player.locX()) >> 4;
                double playerChunkZ = MathHelper.floor(player.locZ()) >> 4;
                pos.setValues(player.locX(), 0, player.locZ());
                double twoThirdModifier = 2D / 3D;
                MCUtil.getSpiralOutChunks(pos, Math.min(6, viewDistance)).forEach(coord -> {
                    if (shouldSkipPrioritization(coord)) return;

                    double dist = MCUtil.distance(playerChunkX, 0, playerChunkZ, coord.x, 0, coord.z);
                    // Prioritize immediate
                    if (dist <= 4) {
                        updateChunkPriorityMap(priorities, coord.pair(), (int) (27 - dist));
                        return;
                    }

                    // Prioritize nearby chunks
                    updateChunkPriorityMap(priorities, coord.pair(), (int) (20 - dist * twoThirdModifier));
                });

                // Prioritize Frustum near 3
                ChunkCoordIntPair front3 = player.getChunkInFront(3);
                pos.setValues(front3.x << 4, 0, front3.z << 4);
                MCUtil.getSpiralOutChunks(pos, Math.min(5, viewDistance)).forEach(coord -> {
                    if (shouldSkipPrioritization(coord)) return;

                    double dist = MCUtil.distance(playerChunkX, 0, playerChunkZ, coord.x, 0, coord.z);
                    updateChunkPriorityMap(priorities, coord.pair(), (int) (25 - dist * twoThirdModifier));
                });

                // Prioritize Frustum near 5
                if (viewDistance > 4) {
                    ChunkCoordIntPair front5 = player.getChunkInFront(5);
                    pos.setValues(front5.x << 4, 0, front5.z << 4);
                    MCUtil.getSpiralOutChunks(pos, 4).forEach(coord -> {
                        if (shouldSkipPrioritization(coord)) return;

                        double dist = MCUtil.distance(playerChunkX, 0, playerChunkZ, coord.x, 0, coord.z);
                        updateChunkPriorityMap(priorities, coord.pair(), (int) (25 - dist * twoThirdModifier));
                    });
                }

                // Prioritize Frustum far 7
                if (viewDistance > 6) {
                    ChunkCoordIntPair front7 = player.getChunkInFront(7);
                    pos.setValues(front7.x << 4, 0, front7.z << 4);
                    MCUtil.getSpiralOutChunks(pos, 3).forEach(coord -> {
                        if (shouldSkipPrioritization(coord)) {
                            return;
                        }
                        double dist = MCUtil.distance(playerChunkX, 0, playerChunkZ, coord.x, 0, coord.z);
                        updateChunkPriorityMap(priorities, coord.pair(), (int) (25 - dist * twoThirdModifier));
                    });
                }

                if (priorities.isEmpty()) return;
                chunkDistanceManager.delayDistanceManagerTick = true;
                priorities.long2IntEntrySet().fastForEach(entry -> chunkDistanceManager.markHighPriority(new ChunkCoordIntPair(entry.getLongKey()), entry.getIntValue()));
                chunkDistanceManager.delayDistanceManagerTick = false;
                world.getChunkProvider().tickDistanceManager();

            }

            private boolean shouldSkipPrioritization(ChunkCoordIntPair coord) {
                if (playerViewDistanceNoTickMap.getObjectsInRange(coord.pair()) == null) return true;
                PlayerChunk chunk = getUpdatingChunk(coord.pair());
                return chunk != null && (chunk.isFullChunkReady());
            }
            // Paper end

            public void updatePlayerMobTypeMap(Entity entity) {
                if (!this.world.paperConfig.perPlayerMobSpawns) {
                    return;
                }
                int chunkX = (int)Math.floor(entity.locX()) >> 4;
                int chunkZ = (int)Math.floor(entity.locZ()) >> 4;
                int index = entity.getEntityType().getEnumCreatureType().ordinal();

                for (EntityPlayer player : this.playerMobDistanceMap.getPlayersInRange(chunkX, chunkZ)) {
                    ++player.mobCounts[index];
                }
            }

            public int getMobCountNear(EntityPlayer entityPlayer, EnumCreatureType enumCreatureType) {
                return entityPlayer.mobCounts[enumCreatureType.ordinal()];
            }

            private static double getDistanceSquaredFromChunk(ChunkCoordIntPair chunkPos, Entity entity) { return a(chunkPos, entity); } // Paper - OBFHELPER
        """);
        source.replace("head PlayerChunkMap/getUpdatingChunk(long)", "after PlayerChunkMap/getUpdatingChunk(long)/i", """
            public PlayerChunk getUpdatingChunk(long i) { // Paper
        """);
        source.insert("before PlayerChunkMap/getVisibleChunk(long)", """
            // Paper start - remove cloning of visible chunks unless accessed as a collection async
            private static final boolean DEBUG_ASYNC_VISIBLE_CHUNKS = Boolean.getBoolean("paper.debug-async-visible-chunks");
            private boolean isIterating = false;
            private boolean hasPendingVisibleUpdate = false;
            public void forEachVisibleChunk(java.util.function.Consumer<PlayerChunk> consumer) {
                org.spigotmc.AsyncCatcher.catchOp("forEachVisibleChunk");
                boolean prev = isIterating;
                isIterating = true;
                try {
                    for (PlayerChunk value : this.visibleChunks.values()) {
                        consumer.accept(value);
                    }
                } finally {
                    this.isIterating = prev;
                    if (!this.isIterating && this.hasPendingVisibleUpdate) {
                        ((ProtectedVisibleChunksMap)this.visibleChunks).copyFrom(this.pendingVisibleChunks);
                        this.pendingVisibleChunks.clear();
                        this.hasPendingVisibleUpdate = false;
                    }
                }
            }
            public Long2ObjectLinkedOpenHashMap<PlayerChunk> getVisibleChunks() {
                if (Thread.currentThread() == this.world.serverThread) {
                    return this.visibleChunks;
                } else {
                    synchronized (this.visibleChunks) {
                        if (DEBUG_ASYNC_VISIBLE_CHUNKS) new Throwable("Async getVisibleChunks").printStackTrace();
                        if (this.visibleChunksClone == null) {
                            this.visibleChunksClone = this.hasPendingVisibleUpdate ? this.pendingVisibleChunks.clone() : ((ProtectedVisibleChunksMap)this.visibleChunks).clone();
                        }
                        return this.visibleChunksClone;
                    }
                }
            }
            // Paper end

        """);
        source.replace("head PlayerChunkMap/getVisibleChunk(long)", "tail PlayerChunkMap/getVisibleChunk(long)", """
            public PlayerChunk getVisibleChunk(long i) { // Paper - protected -> public
                // Paper start - mt safe get
                if (Thread.currentThread() != this.world.serverThread) {
                    synchronized (this.visibleChunks) {
                        return (PlayerChunk) (this.hasPendingVisibleUpdate ? this.pendingVisibleChunks.get(i) : ((ProtectedVisibleChunksMap)this.visibleChunks).safeGet(i));
                    }
                }
                return (PlayerChunk) (this.hasPendingVisibleUpdate ? this.pendingVisibleChunks.get(i) : ((ProtectedVisibleChunksMap)this.visibleChunks).safeGet(i));
                // Paper end
        """);
        source.insert("before PlayerChunkMap/c(long)", """
            protected final IntSupplier getPrioritySupplier(long i) { return c(i); } // Paper - OBFHELPER
        """);
        source.insert("before PlayerChunkMap/a(ChunkCoordIntPair, int, IntFunction<ChunkStatus>)", """
            // Paper start
            public final int getEffectiveViewDistance() {
                // TODO this needs to be checked on update
                // Mojang currently sets it to +1 of the configured view distance. So subtract one to get the one we really want.
                return this.viewDistance - 1;
            }
            // Paper end

        """);
        source.insert("after PlayerChunkMap/a(ChunkCoordIntPair, int, IntFunction<ChunkStatus>)/k", """
                PlayerChunk requestingNeighbor = getUpdatingChunk(chunkcoordintpair.pair()); // Paper
        """);
        source.insert("after PlayerChunkMap/a(ChunkCoordIntPair, int, IntFunction<ChunkStatus>)/call a", """
                        // Paper start
                        if (requestingNeighbor != null && requestingNeighbor != playerchunk && !completablefuture.isDone()) {
                            requestingNeighbor.onNeighborRequest(playerchunk, chunkstatus);
                            completablefuture.thenAccept(either -> {
                                requestingNeighbor.onNeighborDone(playerchunk, chunkstatus, either.left().orElse(null));
                            });
                        }
                        // Paper end
        """);
        source.replace("PlayerChunkMap/a(ChunkCoordIntPair, int, IntFunction<ChunkStatus>)/l1", """
                    // CraftBukkit start - decompile error
                    int cnt = 0;
        """);
        source.replace("before PlayerChunkMap/a(ChunkCoordIntPair, int, IntFunction<ChunkStatus>)/iterator", "before PlayerChunkMap/a(ChunkCoordIntPair, int, IntFunction<ChunkStatus>)/either", """
                    for (Iterator iterator = list1.iterator(); iterator.hasNext(); ++cnt) {
                        final int l1 = cnt;
                        // CraftBukkit end
        """);
        source.replace("after PlayerChunkMap/b(ChunkCoordIntPair)/call mapLeft", "tail PlayerChunkMap/b(ChunkCoordIntPair)", """
                }, this.mainInvokingExecutor); // Paper
        """);
        source.insert("tail PlayerChunkMap/a(long, int, PlayerChunk, int)/block [4/10]", """
                        playerchunk.updateRanges(); // Paper - optimise isOutsideOfRange
        """);
        source.insert("before PlayerChunkMap/close()/access p", """
                    this.lightThread.shutdown(); // Paper
        """);
        source.insert("after PlayerChunkMap/close()/access p", """
                    this.world.asyncChunkTaskManager.close(true); // Paper - Required since we're closing regionfiles in the next line
        """);
        source.insert("before PlayerChunkMap/save(boolean)", """
            // Paper start - incremental autosave
            final ObjectRBTreeSet<PlayerChunk> autoSaveQueue = new ObjectRBTreeSet<>((playerchunk1, playerchunk2) -> {
                int timeCompare =  Long.compare(playerchunk1.lastAutoSaveTime, playerchunk2.lastAutoSaveTime);
                if (timeCompare != 0) {
                    return timeCompare;
                }

                return Long.compare(MCUtil.getCoordinateKey(playerchunk1.location), MCUtil.getCoordinateKey(playerchunk2.location));
            });

            protected void saveIncrementally() {
                int savedThisTick = 0;
                // optimized since we search far less chunks to hit ones that need to be saved
                List<PlayerChunk> reschedule = new java.util.ArrayList<>(this.world.paperConfig.maxAutoSaveChunksPerTick);
                long currentTick = this.world.getTime();
                long maxSaveTime = currentTick - this.world.paperConfig.autoSavePeriod;

                for (Iterator<PlayerChunk> iterator = this.autoSaveQueue.iterator(); iterator.hasNext();) {
                    PlayerChunk playerchunk = iterator.next();
                    if (playerchunk.lastAutoSaveTime > maxSaveTime) {
                        break;
                    }

                    iterator.remove();

                    IChunkAccess ichunkaccess = playerchunk.getChunkSave().getNow(null);
                    if (ichunkaccess instanceof Chunk) {
                        boolean shouldSave = ((Chunk)ichunkaccess).lastSaved <= maxSaveTime;

                        if (shouldSave && this.saveChunk(ichunkaccess)) {
                            ++savedThisTick;

                            if (!playerchunk.setHasBeenLoaded()) {
                                // do not fall through to reschedule logic
                                playerchunk.inactiveTimeStart = currentTick;
                                if (savedThisTick >= this.world.paperConfig.maxAutoSaveChunksPerTick) {
                                    break;
                                }
                                continue;
                            }
                        }
                    }

                    reschedule.add(playerchunk);

                    if (savedThisTick >= this.world.paperConfig.maxAutoSaveChunksPerTick) {
                        break;
                    }
                }

                for (int i = 0, len = reschedule.size(); i < len; ++i) {
                    PlayerChunk playerchunk = reschedule.get(i);
                    playerchunk.lastAutoSaveTime = this.world.getTime();
                    this.autoSaveQueue.add(playerchunk);
                }
            }
            // Paper end

        """);
        source.insert("head PlayerChunkMap/save(boolean)", """
                Long2ObjectLinkedOpenHashMap<PlayerChunk> visibleChunks = this.getVisibleChunks(); // Paper remove clone of visible Chunks unless saving off main thread (watchdog kill)
        """);
        source.replace("PlayerChunkMap/save(boolean)/list", """
                    List<PlayerChunk> list = (List) visibleChunks.values().stream().filter(PlayerChunk::hasBeenLoaded).peek(PlayerChunk::m).collect(Collectors.toList()); // Paper - remove cloning of visible chunks
        """);
        source.insert("before PlayerChunkMap/save(boolean)/call setFalse", """
                        boolean isShuttingDown = world.getMinecraftServer().hasStopped(); // Paper
        """);
        source.replace("after PlayerChunkMap/save(boolean)/call b", "after PlayerChunkMap/save(boolean)/call i", """
                    this.world.asyncChunkTaskManager.flush(); // Paper - flush to preserve behavior compat with pre-async behaviour
        //            this.i(); // Paper - nuke IOWorker
        """);
        source.replace("head PlayerChunkMap/save(boolean)/block [9/11]", "after PlayerChunkMap/save(boolean)/call getNow", """
                    visibleChunks.values().stream().filter(PlayerChunk::hasBeenLoaded).forEach((playerchunk) -> {
                        IChunkAccess ichunkaccess = (IChunkAccess) playerchunk.getChunkSave().getNow(null); // CraftBukkit - decompile error
        """);
        source.insert("before PlayerChunkMap/unloadChunks(BooleanSupplier)", """
            private static final double UNLOAD_QUEUE_RESIZE_FACTOR = 0.90; // Spigot // Paper - unload more

        """);
        source.insert("before PlayerChunkMap/unloadChunks(BooleanSupplier)/call enter", """
                try (Timing ignored = this.world.timings.poiUnload.startTiming()) { // Paper
        """);
        source.insert("after PlayerChunkMap/unloadChunks(BooleanSupplier)/call a", """
                } // Paper
        """);
        source.insert("before PlayerChunkMap/unloadChunks(BooleanSupplier)/call b", """
                    try (Timing ignored = this.world.timings.chunkUnload.startTiming()) { // Paper
        """);
        source.insert("after PlayerChunkMap/unloadChunks(BooleanSupplier)/call b", """
                    }// Paper
        """);
        source.replace("after PlayerChunkMap/b(BooleanSupplier)/longiterator", "after PlayerChunkMap/b(BooleanSupplier)/i", """
                // Spigot start
                org.spigotmc.SlackActivityAccountant activityAccountant = this.world.getMinecraftServer().slackActivityAccountant;
                activityAccountant.startActivity(0.5);
                int targetSize = Math.min(this.unloadQueue.size() - 100,  (int) (this.unloadQueue.size() * UNLOAD_QUEUE_RESIZE_FACTOR)); // Paper - Make more aggressive
                // Spigot end
                while (longiterator.hasNext()) { // Spigot
        """);
        source.insert("after PlayerChunkMap/b(BooleanSupplier)/j", """
                    longiterator.remove(); // Spigot
        """);
        source.replace("after PlayerChunkMap/b(BooleanSupplier)/boolean_literal", "after PlayerChunkMap/b(BooleanSupplier)/call a", """
                        this.a(j, playerchunk); // Paper - Move up - don't leak chunks
                        // Spigot start
                        if (!booleansupplier.getAsBoolean() && this.unloadQueue.size() <= targetSize && activityAccountant.activityTimeIsExhausted()) {
                            break;
                        }
                        // Spigot end
                        //this.a(j, playerchunk); // Paper - move up because spigot did a dumb
        """);
        source.insert("after PlayerChunkMap/b(BooleanSupplier)/for_loop", """
                activityAccountant.endActivity(); // Spigot
        """);
        source.replace("PlayerChunkMap/b(BooleanSupplier)/call poll", """
                int queueTarget = Math.min(this.getUnloadQueueTasks().size() - 100, (int) (this.getUnloadQueueTasks().size() * UNLOAD_QUEUE_RESIZE_FACTOR)); // Paper - Target this queue as well
                while ((booleansupplier.getAsBoolean() || this.getUnloadQueueTasks().size() > queueTarget) && (runnable = (Runnable)this.getUnloadQueueTasks().poll()) != null) { // Paper - Target this queue as well
        """);
        source.insert("before PlayerChunkMap/a(long, PlayerChunk)", """
            // Paper start - async chunk save for unload
            // Note: This is very unsafe to call if the chunk is still in use.
            // This is also modeled after PlayerChunkMap#saveChunk(IChunkAccess, boolean), with the intentional difference being
            // serializing the chunk is left to a worker thread.
            private void asyncSave(IChunkAccess chunk) {
                ChunkCoordIntPair chunkPos = chunk.getPos();
                NBTTagCompound poiData;
                try (Timing ignored = this.world.timings.chunkUnloadPOISerialization.startTiming()) {
                    poiData = this.getVillagePlace().getData(chunk.getPos());
                }

                com.destroystokyo.paper.io.PaperFileIOThread.Holder.INSTANCE.scheduleSave(this.world, chunkPos.x, chunkPos.z,
                    poiData, null, com.destroystokyo.paper.io.PrioritizedTaskQueue.LOW_PRIORITY);

                if (!chunk.isNeedsSaving()) {
                    return;
                }

                ChunkStatus chunkstatus = chunk.getChunkStatus();

                // Copied from PlayerChunkMap#saveChunk(IChunkAccess, boolean)
                if (chunkstatus.getType() != ChunkStatus.Type.LEVELCHUNK) {
                    try (co.aikar.timings.Timing ignored1 = this.world.timings.chunkSaveOverwriteCheck.startTiming()) { // Paper
                        // Paper start - Optimize save by using status cache
                        try {
                            ChunkStatus statusOnDisk = this.getChunkStatusOnDisk(chunkPos);
                            if (statusOnDisk != null && statusOnDisk.getType() == ChunkStatus.Type.LEVELCHUNK) {
                                // Paper end
                                return;
                            }

                            if (chunkstatus == ChunkStatus.EMPTY && chunk.h().values().stream().noneMatch(StructureStart::e)) {
                                return;
                            }
                        } catch (IOException ex) {
                            ex.printStackTrace();
                            return;
                        }
                    }
                }

                ChunkRegionLoader.AsyncSaveData asyncSaveData;
                try (Timing ignored = this.world.timings.chunkUnloadPrepareSave.startTiming()) {
                    asyncSaveData = ChunkRegionLoader.getAsyncSaveData(this.world, chunk);
                }

                this.world.asyncChunkTaskManager.scheduleChunkSave(chunkPos.x, chunkPos.z, com.destroystokyo.paper.io.PrioritizedTaskQueue.LOW_PRIORITY,
                    asyncSaveData, chunk);

                chunk.setLastSaved(this.world.getTime());
                chunk.setNeedsSaving(false);
            }
            // Paper end

        """);
        source.replace("before PlayerChunkMap/a(long, PlayerChunk)/consumer", "after PlayerChunkMap/a(long, PlayerChunk)/ichunkaccess", """
                Consumer<IChunkAccess> consumer = (ichunkaccess) -> { // CraftBukkit - decompile error
        """);
        source.replace("PlayerChunkMap/a(long, PlayerChunk)/call saveChunk", """
                            //this.saveChunk(ichunkaccess);// Paper - delay
        """);
        source.insert("after PlayerChunkMap/a(long, PlayerChunk)/call unloadChunk", """
                            }
                            this.autoSaveQueue.remove(playerchunk); // Paper

                            try {
                                this.asyncSave(ichunkaccess); // Paper - async chunk saving
                            } catch (Throwable ex) {
                                LOGGER.fatal("Failed to prepare async save, attempting synchronous save", ex);
                                this.saveChunk(ichunkaccess);
        """);
        source.replace("PlayerChunkMap/b()/call clone", """
                    // Paper start - stop cloning visibleChunks
                    synchronized (this.visibleChunks) {
                        if (isIterating) {
                            hasPendingVisibleUpdate = true;
                            this.pendingVisibleChunks.copyFrom((com.destroystokyo.paper.util.map.Long2ObjectLinkedOpenHashMapFastCopy<PlayerChunk>)this.updatingChunks);
                        } else {
                            hasPendingVisibleUpdate = false;
                            this.pendingVisibleChunks.clear();
                            ((ProtectedVisibleChunksMap)this.visibleChunks).copyFrom((com.destroystokyo.paper.util.map.Long2ObjectLinkedOpenHashMapFastCopy<PlayerChunk>)this.updatingChunks);
                            this.visibleChunksClone = null;
                        }
                    }
                    // Paper end

        """);
        source.replace("after PlayerChunkMap/a(PlayerChunk, ChunkStatus)/call getChunkStatus", "after PlayerChunkMap/a(PlayerChunk, ChunkStatus)/completablefuture1", """
                                CompletableFuture<Either<IChunkAccess, PlayerChunk.Failure>> completablefuture1; // Paper
        """);
        source.replace("before PlayerChunkMap/a(PlayerChunk, ChunkStatus)/access executor", "after PlayerChunkMap/a(PlayerChunk, ChunkStatus)/call thenComposeAsync", """
                    }, this.mainInvokingExecutor).thenComposeAsync(CompletableFuture::completedFuture, this.mainInvokingExecutor); // Paper - optimize chunk status progression without jumping through thread pool - ensure main
        """);
        source.replace("head PlayerChunkMap/f(ChunkCoordIntPair)", "before PlayerChunkMap/f(ChunkCoordIntPair)/call c", """
                // Paper start - Async chunk io
                final java.util.function.BiFunction<ChunkRegionLoader.InProgressChunkHolder, Throwable, Either<IChunkAccess, PlayerChunk.Failure>> syncLoadComplete = (chunkHolder, ioThrowable) -> {
                    try (Timing ignored = this.world.timings.chunkLoad.startTimingIfSync()) { // Paper
        """);
        source.replace("after PlayerChunkMap/f(ChunkCoordIntPair)/call c", "after PlayerChunkMap/f(ChunkCoordIntPair)/nbttagcompound", """
                        // Paper start
                        if (ioThrowable != null) {
                            com.destroystokyo.paper.util.SneakyThrow.sneaky(ioThrowable);
                        }
        """);
        source.replace("before PlayerChunkMap/f(ChunkCoordIntPair)/not_equal_to", "after PlayerChunkMap/f(ChunkCoordIntPair)/flag", """
                        this.getVillagePlace().loadInData(chunkcoordintpair, chunkHolder.poiData);
                        chunkHolder.tasks.forEach(Runnable::run);
                        // Paper end
        """);
        source.replace("before PlayerChunkMap/f(ChunkCoordIntPair)/use flag", "after PlayerChunkMap/f(ChunkCoordIntPair)/protochunk", """
                        if (chunkHolder.protoChunk != null) {try (Timing ignored2 = this.world.timings.chunkLoadLevelTimer.startTimingIfSync()) { // Paper start - timings // Paper - chunk is created async

                            if (true) {
                                ProtoChunk protochunk = chunkHolder.protoChunk;
        """);
        source.replace("tail PlayerChunkMap/f(ChunkCoordIntPair)/block [4/8]", "before PlayerChunkMap/f(ChunkCoordIntPair)/reportedexception", """
                        }} // Paper
        """);
        source.replace("before PlayerChunkMap/f(ChunkCoordIntPair)/new ProtoChunk", "tail PlayerChunkMap/f(ChunkCoordIntPair)", """
                    return Either.left(new ProtoChunk(chunkcoordintpair, ChunkConverter.a, this.world)); // Paper - Anti-Xray - Add parameter
                    // Paper start - Async chunk io
                };
                CompletableFuture<Either<IChunkAccess, PlayerChunk.Failure>> ret = new CompletableFuture<>();

                Consumer<ChunkRegionLoader.InProgressChunkHolder> chunkHolderConsumer = (ChunkRegionLoader.InProgressChunkHolder holder) -> {
                    // Go into the chunk load queue and not server task queue so we can be popped out even faster.
                    com.destroystokyo.paper.io.chunk.ChunkTaskManager.queueChunkWaitTask(() -> {
                        try {
                            ret.complete(syncLoadComplete.apply(holder, null));
                        } catch (Exception e) {
                            ret.completeExceptionally(e);
                        }
                    });
                };

                CompletableFuture<NBTTagCompound> chunkSaveFuture = this.world.asyncChunkTaskManager.getChunkSaveFuture(chunkcoordintpair.x, chunkcoordintpair.z);
                PlayerChunk playerChunk = getUpdatingChunk(chunkcoordintpair.pair());
                int chunkPriority = playerChunk != null ? playerChunk.getCurrentPriority() : 33;
                int priority = com.destroystokyo.paper.io.PrioritizedTaskQueue.NORMAL_PRIORITY;

                if (chunkPriority <= 10) {
                    priority = com.destroystokyo.paper.io.PrioritizedTaskQueue.HIGHEST_PRIORITY;
                } else if (chunkPriority <= 20) {
                    priority = com.destroystokyo.paper.io.PrioritizedTaskQueue.HIGH_PRIORITY;
                }
                boolean isHighestPriority = priority == com.destroystokyo.paper.io.PrioritizedTaskQueue.HIGHEST_PRIORITY;
                if (chunkSaveFuture != null) {
                    this.world.asyncChunkTaskManager.scheduleChunkLoad(chunkcoordintpair.x, chunkcoordintpair.z, priority, chunkHolderConsumer, isHighestPriority, chunkSaveFuture);
                } else {
                    this.world.asyncChunkTaskManager.scheduleChunkLoad(chunkcoordintpair.x, chunkcoordintpair.z, priority, chunkHolderConsumer, isHighestPriority);
                }
                this.world.asyncChunkTaskManager.raisePriority(chunkcoordintpair.x, chunkcoordintpair.z, priority);
                return ret;
                // Paper end
        """);
        source.replace("PlayerChunkMap/b(PlayerChunk, ChunkStatus)/list", """
                    return either.map((list) -> { // Paper - Shut up.
        """);
        source.insert("after PlayerChunkMap/b(PlayerChunk, ChunkStatus)/runnable", """
                    // Paper start - optimize chunk status progression without jumping through thread pool
                    if (playerchunk.canAdvanceStatus()) {
                        this.mainInvokingExecutor.execute(runnable);
                        return;
                    }
                    // Paper end
        """);
        source.insert("after PlayerChunkMap/c(PlayerChunk)/call b", """
                    try (Timing ignored = world.timings.chunkPostLoad.startTimingIfSync()) { // Paper
        """);
        source.insert("before PlayerChunkMap/c(PlayerChunk)/block [6/14]", """
                        chunk.setLastSaved(this.world.getTime() - 1); // Paper - avoid autosaving newly generated/loaded chunks

        """);
        source.replace("after PlayerChunkMap/c(PlayerChunk)/list", "after PlayerChunkMap/c(PlayerChunk)/array_type", """
                            List<Entity>[] aentityslice = chunk.getEntitySlices(); // Spigot
        """);
        source.replace("after PlayerChunkMap/c(PlayerChunk)/j", "before PlayerChunkMap/c(PlayerChunk)/iterator", """
                                List<Entity> entityslice = aentityslice[j]; // Spigot
        """);
        source.insert("after PlayerChunkMap/c(PlayerChunk)/entity", """
                                    // CraftBukkit start - these are spawned serialized (DefinedStructure) and we don't call an add event below at the moment due to ordering complexities
                                    boolean needsRemoval = false;
                                    if (chunk.needsDecoration) {
                                        net.minecraft.server.dedicated.DedicatedServer server = this.world.getServer().getServer();
                                        if (!server.getSpawnNPCs() && entity instanceof net.minecraft.world.entity.npc.NPC) {
                                            entity.dead = true; // Paper
                                            needsRemoval = true;
                                        }
        """);
        source.replace("before PlayerChunkMap/c(PlayerChunk)/conditional_and", "before PlayerChunkMap/c(PlayerChunk)/equal_to", """
                                        if (!server.getSpawnAnimals() && (entity instanceof net.minecraft.world.entity.animal.EntityAnimal || entity instanceof net.minecraft.world.entity.animal.EntityWaterAnimal)) {
                                            entity.dead = true; // Paper
                                            needsRemoval = true;
                                        }
                                    }
                                    // CraftBukkit end
                                    checkDupeUUID(entity); // Paper
                                    if (!(entity instanceof EntityHuman) && (entity.dead || !this.world.addEntityChunk(entity))) { // Paper
        """);
        source.insert("tail PlayerChunkMap/c(PlayerChunk)/block [3/14]", """
                        } // Paper
        """);
        source.replace("after PlayerChunkMap/c(PlayerChunk)/call getClass", "after PlayerChunkMap/c(PlayerChunk)/use mailbox", """
                    mailbox.a(ChunkTaskQueueSorter.a(runnable, i, () -> 1)); // Paper - final loads are always urgent!
        """);
        source.insert("after PlayerChunkMap/c(PlayerChunk)", """

            // Paper start
            private void checkDupeUUID(Entity entity) {
                PaperWorldConfig.DuplicateUUIDMode mode = world.paperConfig.duplicateUUIDMode;
                if (mode != PaperWorldConfig.DuplicateUUIDMode.WARN
                    && mode != PaperWorldConfig.DuplicateUUIDMode.DELETE
                    && mode != PaperWorldConfig.DuplicateUUIDMode.SAFE_REGEN) {
                    return;
                }
                Entity other = world.getEntity(entity.getUniqueID());

                if (mode == PaperWorldConfig.DuplicateUUIDMode.SAFE_REGEN && other != null && !other.dead
                        && Objects.equals(other.getSaveID(), entity.getSaveID())
                        && entity.getBukkitEntity().getLocation().distance(other.getBukkitEntity().getLocation()) < world.paperConfig.duplicateUUIDDeleteRange
                ) {
                    if (World.DEBUG_ENTITIES) LOGGER.warn("[DUPE-UUID] Duplicate UUID found used by " + other + ", deleted entity " + entity + " because it was near the duplicate and likely an actual duplicate. See https://github.com/PaperMC/Paper/issues/1223 for discussion on what this is about.");
                    entity.dead = true;
                    return;
                }
                if (other != null && !other.dead) {
                    switch (mode) {
                        case SAFE_REGEN: {
                            entity.setUUID(UUID.randomUUID());
                            if (World.DEBUG_ENTITIES) LOGGER.warn("[DUPE-UUID] Duplicate UUID found used by " + other + ", regenerated UUID for " + entity + ". See https://github.com/PaperMC/Paper/issues/1223 for discussion on what this is about.");
                            break;
                        }
                        case DELETE: {
                            if (World.DEBUG_ENTITIES) LOGGER.warn("[DUPE-UUID] Duplicate UUID found used by " + other + ", deleted entity " + entity + ". See https://github.com/PaperMC/Paper/issues/1223 for discussion on what this is about.");
                            entity.dead = true;
                            break;
                        }
                        default:
                            if (World.DEBUG_ENTITIES) LOGGER.warn("[DUPE-UUID] Duplicate UUID found used by " + other + ", doing nothing to " + entity + ". See https://github.com/PaperMC/Paper/issues/1223 for discussion on what this is about.");
                            break;
                    }
                }
            }
            // Paper end
        """);
        source.replace("head PlayerChunkMap/a(PlayerChunk)/block [5/9]", "tail PlayerChunkMap/a(PlayerChunk)/block [5/9]", """
                    this.mailboxMain.a(ChunkTaskQueueSorter.a(playerchunk, () -> PlayerChunkMap.this.chunkLoadConversionCallbackExecutor.execute(runnable))); // Paper - delay running Chunk post processing until outside of the sorter to prevent a deadlock scenario when post processing causes another chunk request.
        """);
        source.replace("before PlayerChunkMap/a(PlayerChunk)/apacket", "after PlayerChunkMap/a(PlayerChunk)/call forEach", """
                        // Paper - no-tick view distance - moved to Chunk neighbour update
        """);
        source.replace("head PlayerChunkMap/a(PlayerChunk)/block [9/9]", "tail PlayerChunkMap/a(PlayerChunk)/block [9/9]", """
                    this.mailboxMain.a(ChunkTaskQueueSorter.a(playerchunk, runnable)); // Paper - diff on change, this is the scheduling method copied in Chunk used to schedule chunk broadcasts (on change it needs to be copied again)
        """);
        source.insert("head PlayerChunkMap/saveChunk(IChunkAccess)", """
                try (co.aikar.timings.Timing ignored = this.world.timings.chunkSave.startTiming()) { // Paper
        """);
        source.insert("after PlayerChunkMap/saveChunk(IChunkAccess)/not_equal_to", """
                            try (co.aikar.timings.Timing ignored1 = this.world.timings.chunkSaveOverwriteCheck.startTiming()) { // Paper
        """);
        source.insert("after PlayerChunkMap/saveChunk(IChunkAccess)/if [4/4]", """
                            } // Paper
        """);
        source.replace("after PlayerChunkMap/saveChunk(IChunkAccess)/call c", "after PlayerChunkMap/saveChunk(IChunkAccess)/nbttagcompound", """
                        NBTTagCompound nbttagcompound;
                        try (co.aikar.timings.Timing ignored1 = this.world.timings.chunkSaveDataSerialization.startTiming()) { // Paper
                            nbttagcompound = ChunkRegionLoader.saveChunk(this.world, ichunkaccess);
                        } // Paper
        """);
        source.replace("PlayerChunkMap/saveChunk(IChunkAccess)/use nbttagcompound", """

                        // Paper start - async chunk io
                        com.destroystokyo.paper.io.PaperFileIOThread.Holder.INSTANCE.scheduleSave(this.world, chunkcoordintpair.x, chunkcoordintpair.z,
                            null, nbttagcompound, com.destroystokyo.paper.io.PrioritizedTaskQueue.NORMAL_PRIORITY);
                        // Paper end - async chunk io
        """);
        source.insert("after PlayerChunkMap/saveChunk(IChunkAccess)/call error", """
                        com.destroystokyo.paper.exception.ServerInternalException.reportInternalException(exception); // Paper
        """);
        source.insert("tail PlayerChunkMap/saveChunk(IChunkAccess)", """
                } // Paper
        """);
        source.replace("before PlayerChunkMap/setViewDistance(int)", "after PlayerChunkMap/setViewDistance(int)/j", """
            public void setViewDistance(int i) { // Paper - public
                int j = MathHelper.clamp(i + 1, 3, 33); // Paper - diff on change, these make the lower view distance limit 2 and the upper 32
        """);
        source.replace("after PlayerChunkMap/setViewDistance(int)/assignment", "after PlayerChunkMap/setViewDistance(int)/while_loop", """
                    this.setNoTickViewDistance(this.getRawNoTickViewDistance()); //Paper - no-tick view distance - propagate changes to no-tick, which does the actual chunk loading/sending
        """);
        source.insert("after PlayerChunkMap/setViewDistance(int)", """

            // Paper start - no-tick view distance
            public final void setNoTickViewDistance(int viewDistance) {
                viewDistance = viewDistance == -1 ? -1 : MathHelper.clamp(viewDistance, 2, 32);

                this.noTickViewDistance = viewDistance;
                int loadViewDistance = this.getLoadViewDistance();
                this.chunkDistanceManager.setNoTickViewDistance(loadViewDistance + 2 + 2); // add 2 to account for the change to 31 -> 33 tickets // see notes in the distance map updating for the other + 2

                if (this.world != null && this.world.players != null) { // this can be called from constructor, where these aren't set
                    for (EntityPlayer player : this.world.players) {
                        PlayerConnection connection = player.playerConnection;
                        if (connection != null) {
                            // moved in from PlayerList
                            connection.sendPacket(new PacketPlayOutViewDistance(loadViewDistance));
                        }
                        this.updateMaps(player);
                    }
                }
            }
            // Paper end - no-tick view distance
        """);
        source.replace("PlayerChunkMap/sendChunk(EntityPlayer, ChunkCoordIntPair, Packet<?>[], boolean, boolean)/chunk", """
                            Chunk chunk = playerchunk.getSendingChunk(); // Paper - no-tick view distance
        """);
        source.replace("head PlayerChunkMap/f()", "tail PlayerChunkMap/f()", """
                return Iterables.unmodifiableIterable(this.getVisibleChunks().values()); // Paper
        """);
        source.replace("after PlayerChunkMap/a(Writer)/csvwriter", "after PlayerChunkMap/a(Writer)/call iterator", """
                ObjectBidirectionalIterator objectbidirectionaliterator = this.getVisibleChunks().long2ObjectEntrySet().iterator(); // Paper
        """);
        source.replace("before PlayerChunkMap/a(Writer)/call c", "after PlayerChunkMap/a(Writer)/call sum", """
                    // CraftBukkit - decompile error
                    csvwriter.a(chunkcoordintpair.x, chunkcoordintpair.z, playerchunk.getTicketLevel(), optional.isPresent(), optional.map(IChunkAccess::getChunkStatus).orElse(null), optional1.map(Chunk::getState).orElse(null), a(playerchunk.c()), a(playerchunk.a()), a(playerchunk.b()), this.chunkDistanceManager.c(entry.getLongKey()), !this.isOutsideOfRange(chunkcoordintpair), optional1.map((chunk) -> {
                        return Stream.of(chunk.getEntitySlices()).mapToInt(List::size).sum(); // Spigot
        """);
        source.replace("PlayerChunkMap/a(CompletableFuture<Either<Chunk, PlayerChunk.Failure>>)/either", """
                    Either<Chunk, PlayerChunk.Failure> either = (Either) completablefuture.getNow(null); // CraftBukkit - decompile error
        """);
        source.insert("before PlayerChunkMap/readChunkData(ChunkCoordIntPair)", """
            // Paper start - Asynchronous chunk io
        """);
        source.replace("head PlayerChunkMap/readChunkData(ChunkCoordIntPair)", "head PlayerChunkMap/readChunkData(ChunkCoordIntPair)/block", """
            @Override
            public NBTTagCompound read(ChunkCoordIntPair chunkcoordintpair) throws IOException {
                if (Thread.currentThread() != com.destroystokyo.paper.io.PaperFileIOThread.Holder.INSTANCE) {
                    NBTTagCompound ret = com.destroystokyo.paper.io.PaperFileIOThread.Holder.INSTANCE
                        .loadChunkDataAsyncFuture(this.world, chunkcoordintpair.x, chunkcoordintpair.z, com.destroystokyo.paper.io.IOUtil.getPriorityForCurrentThread(),
                            false, true, true).join().chunkData;

                    if (ret == com.destroystokyo.paper.io.PaperFileIOThread.FAILURE_VALUE) {
                        throw new IOException("See logs for further detail");
                    }
                    return ret;
                }
                return super.read(chunkcoordintpair);
            }

            @Override
            public void write(ChunkCoordIntPair chunkcoordintpair, NBTTagCompound nbttagcompound) throws IOException {
                if (Thread.currentThread() != com.destroystokyo.paper.io.PaperFileIOThread.Holder.INSTANCE) {
                    com.destroystokyo.paper.io.PaperFileIOThread.Holder.INSTANCE.scheduleSave(
                        this.world, chunkcoordintpair.x, chunkcoordintpair.z, null, nbttagcompound,
                        com.destroystokyo.paper.io.IOUtil.getPriorityForCurrentThread());
                    return;
                }
                super.write(chunkcoordintpair, nbttagcompound);
            }
            // Paper end

            @Nullable
            public NBTTagCompound readChunkData(ChunkCoordIntPair chunkcoordintpair) throws IOException { // Paper - private -> public
        """);
        source.insert("after PlayerChunkMap/readChunkData(ChunkCoordIntPair)/call read", """
                // Paper start - Cache chunk status on disk
                if (nbttagcompound == null) {
                    return null;
                }
        """);
        source.replace("before PlayerChunkMap/readChunkData(ChunkCoordIntPair)/return", "tail PlayerChunkMap/readChunkData(ChunkCoordIntPair)", """
                nbttagcompound = this.getChunkData(this.world.getTypeKey(), this.l, nbttagcompound, chunkcoordintpair, world); // CraftBukkit
                if (nbttagcompound == null) {
                    return null;
                }

                this.updateChunkStatusOnDisk(chunkcoordintpair, nbttagcompound);

                return nbttagcompound;
                // Paper end
            }

            // Paper start - chunk status cache "api"
            public ChunkStatus getChunkStatusOnDiskIfCached(ChunkCoordIntPair chunkPos) {
                synchronized (this) { // Paper
                RegionFile regionFile = this.regionFileCache.getRegionFileIfLoaded(chunkPos);

                return regionFile == null ? null : regionFile.getStatusIfCached(chunkPos.x, chunkPos.z);
                } // Paper
            }

            public ChunkStatus getChunkStatusOnDisk(ChunkCoordIntPair chunkPos) throws IOException {
                // Paper start - async chunk save for unload
                IChunkAccess unloadingChunk = this.world.asyncChunkTaskManager.getChunkInSaveProgress(chunkPos.x, chunkPos.z);
                if (unloadingChunk != null) {
                    return unloadingChunk.getChunkStatus();
                }
                // Paper end
                // Paper start - async io
                NBTTagCompound inProgressWrite = com.destroystokyo.paper.io.PaperFileIOThread.Holder.INSTANCE
                                                     .getPendingWrite(this.world, chunkPos.x, chunkPos.z, false);

                if (inProgressWrite != null) {
                    return ChunkRegionLoader.getStatus(inProgressWrite);
                }
                // Paper end
                synchronized (this) { // Paper - async io
                    RegionFile regionFile = this.regionFileCache.getFile(chunkPos, true);

                    if (regionFile == null || !regionFile.chunkExists(chunkPos)) {
                        return null;
                    }

                    ChunkStatus status = regionFile.getStatusIfCached(chunkPos.x, chunkPos.z);

                    if (status != null) {
                        return status;
                    }
                    // Paper start - async io
                }

                NBTTagCompound compound = this.readChunkData(chunkPos);

                return ChunkRegionLoader.getStatus(compound);
                // Paper end
            }

            public void updateChunkStatusOnDisk(ChunkCoordIntPair chunkPos, @Nullable NBTTagCompound compound) throws IOException {
                synchronized (this) {
                    RegionFile regionFile = this.regionFileCache.getFile(chunkPos, false);

                    regionFile.setStatus(chunkPos.x, chunkPos.z, ChunkRegionLoader.getStatus(compound));
                }
            }

            public IChunkAccess getUnloadingChunk(int chunkX, int chunkZ) {
                PlayerChunk chunkHolder = this.pendingUnload.get(ChunkCoordIntPair.pair(chunkX, chunkZ));
                return chunkHolder == null ? null : chunkHolder.getAvailableChunkNow();
            }
            // Paper end


            // Paper start - async io
            // this function will not load chunk data off disk to check for status
            // ret null for unknown, empty for empty status on disk or absent from disk
            public ChunkStatus getStatusOnDiskNoLoad(int x, int z) {
                // Paper start - async chunk save for unload
                IChunkAccess unloadingChunk = this.world.asyncChunkTaskManager.getChunkInSaveProgress(x, z);
                if (unloadingChunk != null) {
                    return unloadingChunk.getChunkStatus();
                }
                // Paper end
                // Paper start - async io
                NBTTagCompound inProgressWrite = com.destroystokyo.paper.io.PaperFileIOThread.Holder.INSTANCE
                    .getPendingWrite(this.world, x, z, false);

                if (inProgressWrite != null) {
                    return ChunkRegionLoader.getStatus(inProgressWrite);
                }
                // Paper end
                // variant of PlayerChunkMap#getChunkStatusOnDisk that does not load data off disk, but loads the region file
                ChunkCoordIntPair chunkPos = new ChunkCoordIntPair(x, z);
                synchronized (world.getChunkProvider().playerChunkMap) {
                    RegionFile file;
                    try {
                        file = world.getChunkProvider().playerChunkMap.regionFileCache.getFile(chunkPos, false);
                    } catch (IOException ex) {
                        throw new RuntimeException(ex);
                    }

                    return !file.chunkExists(chunkPos) ? ChunkStatus.EMPTY : file.getStatusIfCached(x, z);
                }
        """);
        source.replace("head PlayerChunkMap/isOutsideOfRange(ChunkCoordIntPair)", "tail PlayerChunkMap/isOutsideOfRange(ChunkCoordIntPair)", """
                // Spigot start
                return isOutsideOfRange(chunkcoordintpair, false);
        """);
        source.insert("before PlayerChunkMap/b(EntityPlayer)", """
            // Paper start - optimise isOutsideOfRange
            final boolean isOutsideOfRange(ChunkCoordIntPair chunkcoordintpair, boolean reducedRange) {
                return this.isOutsideOfRange(this.getUpdatingChunk(chunkcoordintpair.pair()), chunkcoordintpair, reducedRange);
            }

            final boolean isOutsideOfRange(PlayerChunk playerchunk, ChunkCoordIntPair chunkcoordintpair, boolean reducedRange) {
                // this function is so hot that removing the map lookup call can have an order of magnitude impact on its performance
                // tested and confirmed via System.nanoTime()
                com.destroystokyo.paper.util.misc.PooledLinkedHashSets.PooledObjectLinkedOpenHashSet<EntityPlayer> playersInRange = reducedRange ? playerchunk.playersInMobSpawnRange : playerchunk.playersInChunkTickRange;

                if (playersInRange == null) {
                    return true;
                }

                Object[] backingSet = playersInRange.getBackingSet();

                if (reducedRange) {
                    for (int i = 0, len = backingSet.length; i < len; ++i) {
                        Object raw = backingSet[i];
                        if (!(raw instanceof EntityPlayer)) {
                            continue;
                        }
                        EntityPlayer player = (EntityPlayer) raw;
                        // don't check spectator and whatnot, already handled by mob spawn map update
                        if (player.lastEntitySpawnRadiusSquared > getDistanceSquaredFromChunk(chunkcoordintpair, player)) {
                            return false; // in range
                        }
                    }
                } else {
                    final double range = (ChunkMapDistance.MOB_SPAWN_RANGE * 16) * (ChunkMapDistance.MOB_SPAWN_RANGE * 16);
                    // before spigot, mob spawn range was actually mob spawn range + tick range, but it was split
                    for (int i = 0, len = backingSet.length; i < len; ++i) {
                        Object raw = backingSet[i];
                        if (!(raw instanceof EntityPlayer)) {
                            continue;
                        }
                        EntityPlayer player = (EntityPlayer) raw;
                        // don't check spectator and whatnot, already handled by mob spawn map update
                        if (range > getDistanceSquaredFromChunk(chunkcoordintpair, player)) {
                            return false; // in range
                        }
                    }
                }
                // no players in range
                return true;
            }
            // Paper end - optimise isOutsideOfRange

            private boolean cannotLoadChunks(EntityPlayer entityplayer) { return this.b(entityplayer); } // Paper - OBFHELPER
        """);
        source.insert("after PlayerChunkMap/a(EntityPlayer, boolean)/if [2/3]", """
                    this.addPlayerToDistanceMaps(entityplayer); // Paper - distance maps
        """);
        source.insert("after PlayerChunkMap/a(EntityPlayer, boolean)/if [3/3]", """
                    this.removePlayerFromDistanceMaps(entityplayer); // Paper - distance maps
        """);
        source.replace("before PlayerChunkMap/a(EntityPlayer, boolean)/k", "after PlayerChunkMap/a(EntityPlayer, boolean)/block [6/7]", """
                // Paper - broadcast view distance map handles this (see remove/add calls above)
        """);
        source.replace("PlayerChunkMap/c(EntityPlayer)/call c", """
                // Paper - distance map handles this now
        """);
        source.replace("head PlayerChunkMap/movePlayer(EntityPlayer)", "after PlayerChunkMap/movePlayer(EntityPlayer)/while_loop", """
                // Paper - delay this logic for the entity tracker tick, no need to duplicate it
        """);
        source.insert("before PlayerChunkMap/movePlayer(EntityPlayer)/call abs", """
                /* // Paper start - replaced by distance map
        """);
        source.replace("tail PlayerChunkMap/movePlayer(EntityPlayer)/block [14/18]", "after PlayerChunkMap/movePlayer(EntityPlayer)/if [8/8]", """
                }*/ // Paper end - replaced by distance map

                this.updateMaps(entityplayer); // Paper - distance maps
        """);
        source.replace("after PlayerChunkMap/a(ChunkCoordIntPair, boolean)/flag", "after PlayerChunkMap/a(ChunkCoordIntPair, boolean)/i", """
                // Paper start - per player view distance
                // there can be potential desync with player's last mapped section and the view distance map, so use the
                // view distance map here.
                com.destroystokyo.paper.util.misc.PooledLinkedHashSets.PooledObjectLinkedOpenHashSet<EntityPlayer> inRange = this.playerViewDistanceBroadcastMap.getObjectsInRange(chunkcoordintpair);
        """);
        source.replace("before PlayerChunkMap/a(ChunkCoordIntPair, boolean)/equal_to", "tail PlayerChunkMap/a(ChunkCoordIntPair, boolean)", """
                if (inRange == null) {
                    return Stream.empty();
                }
                // all current cases are inlined so we wont hit this code, it's just in case plugins or future updates use it
                List<EntityPlayer> players = new java.util.ArrayList<>();
                Object[] backingSet = inRange.getBackingSet();

                if (flag) { // flag -> border only
                    for (int i = 0, len = backingSet.length; i < len; ++i) {
                        Object temp = backingSet[i];
                        if (!(temp instanceof EntityPlayer)) {
                            continue;
                        }
                        EntityPlayer player = (EntityPlayer)temp;
                        int viewDistance = this.playerViewDistanceBroadcastMap.getLastViewDistance(player);
                        long lastPosition = this.playerViewDistanceBroadcastMap.getLastCoordinate(player);

                        int distX = Math.abs(MCUtil.getCoordinateX(lastPosition) - chunkcoordintpair.x);
                        int distZ = Math.abs(MCUtil.getCoordinateZ(lastPosition) - chunkcoordintpair.z);
                        if (Math.max(distX, distZ) == viewDistance) {
                            players.add(player);
                        }
                    }
                } else {
                    for (int i = 0, len = backingSet.length; i < len; ++i) {
                        Object temp = backingSet[i];
                        if (!(temp instanceof EntityPlayer)) {
                            continue;
                        }
                        EntityPlayer player = (EntityPlayer)temp;
                        players.add(player);
                    }
                }
                return players.stream();
                // Paper end - per player view distance
        """);
        source.replace("before PlayerChunkMap/addEntity(Entity)", "head PlayerChunkMap/addEntity(Entity)", """
            public void addEntity(Entity entity) { // Paper - protected -> public
                org.spigotmc.AsyncCatcher.catchOp("entity track"); // Spigot
                // Paper start - ignore and warn about illegal addEntity calls instead of crashing server
                if (!entity.valid || entity.world != this.world || this.trackedEntities.containsKey(entity.getId())) {
                    new Throwable("[ERROR] Illegal PlayerChunkMap::addEntity for world " + this.world.getWorld().getName()
                        + ": " + entity  + (this.trackedEntities.containsKey(entity.getId()) ? " ALREADY CONTAINED (This would have crashed your server)" : ""))
                        .printStackTrace();
                    return;
                }
                if (entity instanceof EntityPlayer && ((EntityPlayer) entity).supressTrackerForLogin) return; // Delay adding to tracker until after list packets
                // Paper end
        """);
        source.insert("after PlayerChunkMap/addEntity(Entity)/i", """
                    i = org.spigotmc.TrackingRange.getEntityTrackingRange(entity, i); // Spigot
        """);
        source.insert("before PlayerChunkMap/addEntity(Entity)/call put", """
                        entity.tracker = playerchunkmap_entitytracker; // Paper - Fast access to tracker
        """);
        source.replace("after PlayerChunkMap/addEntity(Entity)/call put", "after PlayerChunkMap/addEntity(Entity)/call track", """
                        playerchunkmap_entitytracker.updatePlayers(entity.getPlayersInTrackRange()); // Paper - don't search all players
        """);
        source.insert("head PlayerChunkMap/removeEntity(Entity)", """
                org.spigotmc.AsyncCatcher.catchOp("entity untrack"); // Spigot
        """);
        source.replace("after PlayerChunkMap/removeEntity(Entity)/if [2/2]", "tail PlayerChunkMap/removeEntity(Entity)", """
                entity.tracker = null; // Paper - We're no longer tracked
        """);
        source.insert("before PlayerChunkMap/g()", """
            // Paper start - optimised tracker
            private final void processTrackQueue() {
                this.world.timings.tracker1.startTiming();
                try {
                    for (EntityTracker tracker : this.trackedEntities.values()) {
                        // update tracker entry
                        tracker.updatePlayers(tracker.tracker.getPlayersInTrackRange());
                    }
                } finally {
                    this.world.timings.tracker1.stopTiming();
                }


                this.world.timings.tracker2.startTiming();
                try {
                    for (EntityTracker tracker : this.trackedEntities.values()) {
                        tracker.trackerEntry.tick();
                    }
                } finally {
                    this.world.timings.tracker2.stopTiming();
                }
            }
            // Paper end - optimised tracker

        """);
        source.insert("head PlayerChunkMap/g()", """
                // Paper start - optimized tracker
                if (true) {
                    this.processTrackQueue();
                    return;
                }
                // Paper end - optimized tracker
        """);
        source.insert("after PlayerChunkMap/g()/objectiterator", """
                world.timings.tracker1.startTiming(); // Paper
        """);
        source.insert("after PlayerChunkMap/g()/for_loop", """
                world.timings.tracker1.stopTiming(); // Paper
        """);
        source.insert("before PlayerChunkMap/g()/while_loop", """
                    world.timings.tracker2.startTiming(); // Paper
        """);
        source.insert("after PlayerChunkMap/g()/while_loop", """
                    world.timings.tracker2.stopTiming(); // Paper
        """);
        source.insert("after PlayerChunkMap/g()/if [3/3]", """

        """);
        source.insert("before PlayerChunkMap/a(EntityPlayer, Packet<?>[], Chunk)", """
            // Paper start
            private static int getLightMask(final Chunk chunk) {
                final ChunkSection[] chunkSections = chunk.getSections();
                int mask = 0;

                for (int i = 0; i < chunkSections.length; ++i) {
                    /*


        Lightmasks have 18 bits, from the -1 (void) section until the 17th (air) section.
        Sections go from 0..16. Now whenever a section is not empty, it can potentially change lighting for the section itself, the section below and the section above, hence the bitmask 111b, which is 7d.

                     */
                    mask |= (ChunkSection.isEmpty(chunkSections[i]) ? 0 : 7) << i;
                }

                return mask;
            }

            private static int getCeilingLightMask(final Chunk chunk) {
                int mask = getLightMask(chunk);

                /*
                 It is similar to get highest bit, it would turn an 001010 into an 001111 so basically the highest bit and all below.
                 We then invert this, so we'd have 110000 and compare that to the "main" chunk.
                 This is because the bug only appears when the current chunks lightmaps are higher than those of the neighbors, thus we can omit sending neighbors which are lower than the current chunks lights.

                 so TLDR is that getCeilingLightMask returns a light mask with all bits set below the highest affected section. We could also count the number of leading zeros and invert them, somehow.
                 @TODO: Implement Leafs suggestion
                 either use Integer#numberOfLeadingZeros or document what this bithack is supposed to be doing then
                 */
                mask |= mask >> 1;
                mask |= mask >> 2;
                mask |= mask >> 4;
                mask |= mask >> 8;
                mask |= mask >> 16;

                return mask;
            }
            // Paper end

            public final void sendChunk(EntityPlayer entityplayer, Packet<?>[] apacket, Chunk chunk) { this.a(entityplayer, apacket, chunk); } // Paper - OBFHELPER
        """);
        source.replace("before PlayerChunkMap/a(EntityPlayer, Packet<?>[], Chunk)/new PacketPlayOutMapChunk", "before PlayerChunkMap/a(EntityPlayer, Packet<?>[], Chunk)/boolean_literal", """
                    // Paper start - add 8 for light fix workaround
                    if (apacket.length != 10) { // in case Plugins call sendChunk, resize
                        apacket = new Packet[10];
                    }
                    // Paper end
                    apacket[0] = new PacketPlayOutMapChunk(chunk, 65535, chunk.world.chunkPacketBlockController.shouldModify(entityplayer, chunk, 65535)); // Paper - Anti-Xray - Bypass
        """);
        source.insert("after PlayerChunkMap/a(EntityPlayer, Packet<?>[], Chunk)/boolean_literal", """

                    // Paper start - Fix MC-162253
                    final int lightMask = getLightMask(chunk);
                    int i = 1;
                    for (int x = -1; x <= 1; x++) {
                        for (int z = -1; z <= 1; z++) {
                            if (x == 0 && z == 0) {
                                continue;
                            }

                            ++i;

                            if (!chunk.isNeighbourLoaded(x, z)) {
                                continue;
                            }

                            final Chunk neighbor = chunk.getRelativeNeighbourIfLoaded(x, z);
                            final int updateLightMask = lightMask & ~getCeilingLightMask(neighbor);

                            if (updateLightMask == 0) {
                                continue;
                            }

                            apacket[i] = new PacketPlayOutLightUpdate(new ChunkCoordIntPair(chunk.getPos().x + x, chunk.getPos().z + z), lightEngine, updateLightMask, 0, true);
                        }
                    }
        """);
        source.insert("after PlayerChunkMap/a(EntityPlayer, Packet<?>[], Chunk)/if [1/6]", """

                final int viewDistance = playerViewDistanceBroadcastMap.getLastViewDistance(entityplayer);
                final long lastPosition = playerViewDistanceBroadcastMap.getLastCoordinate(entityplayer);

                int j = 1;
                for (int x = -1; x <= 1; x++) {
                    for (int z = -1; z <= 1; z++) {
                        if (x == 0 && z == 0) {
                            continue;
                        }

                        ++j;

                        Packet<?> packet = apacket[j];
                        if (packet == null) {
                            continue;
                        }

                        final int distX = Math.abs(MCUtil.getCoordinateX(lastPosition) - (chunk.getPos().x + x));
                        final int distZ = Math.abs(MCUtil.getCoordinateZ(lastPosition) - (chunk.getPos().z + z));

                        if (Math.max(distX, distZ) > viewDistance) {
                            continue;
                        }
                        entityplayer.playerConnection.sendPacket(packet);
                    }
                }
                // Paper end - Fix MC-162253
        """);
        source.replace("after PlayerChunkMap/a(EntityPlayer, Packet<?>[], Chunk)/list1", "after PlayerChunkMap/a(EntityPlayer, Packet<?>[], Chunk)/call values", """
                // Paper start - optimise entity tracker
                // use the chunk entity list, not the whole trackedEntities map...
                Entity[] entities = chunk.entities.getRawData();
                for (int i = 0, size = chunk.entities.size(); i < size; ++i) {
                    Entity entity = entities[i];
                    if (entity == entityplayer) {
                        continue;
                    }
                    PlayerChunkMap.EntityTracker tracker = this.trackedEntities.get(entity.getId());
                    if (tracker != null) { // dumb plugins... move on...
                        tracker.updatePlayer(entityplayer);
                    }
        """);
        source.replace("before PlayerChunkMap/a(EntityPlayer, Packet<?>[], Chunk)/block [3/10]", "after PlayerChunkMap/a(EntityPlayer, Packet<?>[], Chunk)/entity", """
                    // keep the vanilla logic here - this is REQUIRED or else passengers and their vehicles disappear!
                    // (and god knows what the leash thing is)
        """);
        source.replace("before PlayerChunkMap/a(EntityPlayer, Packet<?>[], Chunk)/access x", "after PlayerChunkMap/a(EntityPlayer, Packet<?>[], Chunk)/if [3/6]", """
                    if (entity instanceof EntityInsentient && ((EntityInsentient)entity).getLeashHolder() != null) {
                        list.add(entity);
                    }
        """);
        source.replace("before PlayerChunkMap/a(EntityPlayer, Packet<?>[], Chunk)/call getPassengers", "after PlayerChunkMap/a(EntityPlayer, Packet<?>[], Chunk)/if [4/6]", """
                    if (!entity.passengers.isEmpty()) { // Paper - do not copy list
                        list1.add(entity);
        """);
        source.insert("after PlayerChunkMap/a(EntityPlayer, Packet<?>[], Chunk)/block [3/10]", """
                // Paper end - optimise entity tracker
        """);
        source.insert("before PlayerChunkMap/h()", """
            public VillagePlace getVillagePlace() { return this.h(); } // Paper - OBFHELPER
        """);
        source.replace("before PlayerChunkMap/EntityTracker/trackerEntry", "before PlayerChunkMap/EntityTracker/tracker", """
                final EntityTrackerEntry trackerEntry; // Paper - private -> package private
        """);
        source.replace("after PlayerChunkMap/EntityTracker/e", "after PlayerChunkMap/EntityTracker/trackedPlayers", """
                // Paper start
                // Replace trackedPlayers Set with a Map. The value is true until the player receives
                // their first update (which is forced to have absolute coordinates), false afterward.
                public java.util.Map<EntityPlayer, Boolean> trackedPlayerMap = new java.util.HashMap<>();
                public Set<EntityPlayer> trackedPlayers = trackedPlayerMap.keySet();
        """);
        source.replace("head PlayerChunkMap/EntityTracker/<init>(Entity, int, int, boolean)", "after PlayerChunkMap/EntityTracker/<init>(Entity, int, int, boolean)/member_reference", """
                    this.trackerEntry = new EntityTrackerEntry(PlayerChunkMap.this.world, entity, j, flag, this::broadcast, trackedPlayerMap); // CraftBukkit // Paper
        """);
        source.insert("after PlayerChunkMap/EntityTracker/<init>(Entity, int, int, boolean)", """

                // Paper start - use distance map to optimise tracker
                com.destroystokyo.paper.util.misc.PooledLinkedHashSets.PooledObjectLinkedOpenHashSet<EntityPlayer> lastTrackerCandidates;

                final void updatePlayers(com.destroystokyo.paper.util.misc.PooledLinkedHashSets.PooledObjectLinkedOpenHashSet<EntityPlayer> newTrackerCandidates) {
                    com.destroystokyo.paper.util.misc.PooledLinkedHashSets.PooledObjectLinkedOpenHashSet<EntityPlayer> oldTrackerCandidates = this.lastTrackerCandidates;
                    this.lastTrackerCandidates = newTrackerCandidates;

                    if (newTrackerCandidates != null) {
                        Object[] rawData = newTrackerCandidates.getBackingSet();
                        for (int i = 0, len = rawData.length; i < len; ++i) {
                            Object raw = rawData[i];
                            if (!(raw instanceof EntityPlayer)) {
                                continue;
                            }
                            EntityPlayer player = (EntityPlayer)raw;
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

                    for (EntityPlayer player : this.trackedPlayers.toArray(new EntityPlayer[0])) { // avoid CME
                        if (newTrackerCandidates == null || !newTrackerCandidates.contains(player)) {
                            this.updatePlayer(player);
                        }
                    }
                }
                // Paper end - use distance map to optimise tracker
        """);
        source.insert("head PlayerChunkMap/EntityTracker/clear(EntityPlayer)", """
                    org.spigotmc.AsyncCatcher.catchOp("player tracker clear"); // Spigot
        """);
        source.insert("head PlayerChunkMap/EntityTracker/updatePlayer(EntityPlayer)", """
                    org.spigotmc.AsyncCatcher.catchOp("player tracker update"); // Spigot
        """);
        source.replace("before PlayerChunkMap/EntityTracker/updatePlayer(EntityPlayer)/vec3d", "before PlayerChunkMap/EntityTracker/updatePlayer(EntityPlayer)/i", """
                        // Paper start - remove allocation of Vec3D here
                        //Vec3D vec3d = entityplayer.getPositionVector().d(this.tracker.getPositionVector()); // MC-155077, SPIGOT-5113
                        double vec3d_dx = entityplayer.locX() - this.tracker.locX();
                        double vec3d_dy = entityplayer.locY() - this.tracker.locY();
                        double vec3d_dz = entityplayer.locZ() - this.tracker.locZ();
                        // Paper end - remove allocation of Vec3D here
        """);
        source.replace("after PlayerChunkMap/EntityTracker/updatePlayer(EntityPlayer)/i", "after PlayerChunkMap/EntityTracker/updatePlayer(EntityPlayer)/flag", """
                        boolean flag = vec3d_dx >= (double) (-i) && vec3d_dx <= (double) i && vec3d_dz >= (double) (-i) && vec3d_dz <= (double) i && this.tracker.a(entityplayer); // Paper - remove allocation of Vec3D here
        """);
        source.replace("before PlayerChunkMap/EntityTracker/updatePlayer(EntityPlayer)/null_literal", "before PlayerChunkMap/EntityTracker/updatePlayer(EntityPlayer)/assignment", """
                                if (playerchunk != null && playerchunk.getSendingChunk() != null) { // Paper - no-tick view distance
        """);
        source.replace("PlayerChunkMap/EntityTracker/updatePlayer(EntityPlayer)/call add", """
                            // CraftBukkit start - respect vanish API
                            if (this.tracker instanceof EntityPlayer) {
                                Player player = ((EntityPlayer) this.tracker).getBukkitEntity();
                                if (!entityplayer.getBukkitEntity().canSee(player)) {
                                    flag1 = false;
                                }
                            }

                            entityplayer.removeQueue.remove(Integer.valueOf(this.tracker.getId()));
                            // CraftBukkit end

                            if (flag1 && this.trackedPlayerMap.putIfAbsent(entityplayer, true) == null) { // Paper
        """);
        source.insert("after PlayerChunkMap/EntityTracker/b()/j", """
                        j = org.spigotmc.TrackingRange.getEntityTrackingRange(entity, j); // Paper
        """);
        source.replace("before PlayerChunkMap/EntityTracker/b()/if", "before PlayerChunkMap/EntityTracker/b()/assignment", """
                        if (j < i) { // Paper - we need the lowest range thanks to the fact that our tracker doesn't account for passenger logic
        """);
    }
}
