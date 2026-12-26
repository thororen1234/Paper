package io.papermc.paper.transforms.net.minecraft.world.level.chunk;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LevelChunk implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access ImmutableList", """
        import ca.spottedleaf.starlight.light.SWMRNibbleArray;
        import ca.spottedleaf.starlight.light.StarLightEngine;
        """);
        source.insert("before access Maps", """
        import com.destroystokyo.paper.exception.ServerInternalException;
        """);
        source.replace("after access Entry", "before access Set", "");
        source.replace("after access BlockPos", "before access Registry", "");
        source.insert("after access network", """
        import net.minecraft.network.protocol.Packet;
        """);
        source.insert("after access ChunkHolder", """
        import net.minecraft.server.level.ChunkMap;
        import net.minecraft.server.level.ChunkTaskPriorityQueueSorter;
        import net.minecraft.server.level.ServerChunkCache;
        """);
        source.insert("after access EntityBlock", """
        import net.minecraft.world.level.block.SpawnerBlock;
        """);
        source.insert("before access state", """
        import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
        """);
        source.insert("before LevelChunk/unsaved", """
            // Paper start - track last save time
            public long lastSaveTime;
            @Override
            public void setLastSaved(long ticks) {
                this.lastSaveTime = ticks;
            }
            // Paper end
        """);
        source.replace("after LevelChunk/postLoad", "after LevelChunk/chunkPos", """
            private final ChunkPos chunkPos; public final long coordinateKey; public final int locX; public final int locZ; // Paper - cache coordinate key
        """);
        source.insert("after LevelChunk/gameEventDispatcherSections", """

            // Paper start - rewrite light engine
            protected volatile SWMRNibbleArray[] blockNibbles;
            protected volatile SWMRNibbleArray[] skyNibbles;
            protected volatile boolean[] skyEmptinessMap;
            protected volatile boolean[] blockEmptinessMap;

            @Override
            public SWMRNibbleArray[] getBlockNibbles() {
                return this.blockNibbles;
            }

            @Override
            public void setBlockNibbles(SWMRNibbleArray[] nibbles) {
                this.blockNibbles = nibbles;
            }

            @Override
            public SWMRNibbleArray[] getSkyNibbles() {
                return this.skyNibbles;
            }

            @Override
            public void setSkyNibbles(SWMRNibbleArray[] nibbles) {
                this.skyNibbles = nibbles;
            }

            @Override
            public boolean[] getSkyEmptinessMap() {
                return this.skyEmptinessMap;
            }

            @Override
            public void setSkyEmptinessMap(boolean[] emptinessMap) {
                this.skyEmptinessMap = emptinessMap;
            }

            @Override
            public boolean[] getBlockEmptinessMap() {
                return this.blockEmptinessMap;
            }

            @Override
            public void setBlockEmptinessMap(boolean[] emptinessMap) {
                this.blockEmptinessMap = emptinessMap;
            }
            // Paper end - rewrite light engine
        """);
        source.insert("head LevelChunk/<init>(Level, ChunkPos, ChunkBiomeContainer, UpgradeData, TickList<Block>, TickList<Fluid>, long, LevelChunkSection[], Consumer<LevelChunk>)", """
                // Paper start
                this.blockNibbles = StarLightEngine.getFilledEmptyLight(world);
                this.skyNibbles = StarLightEngine.getFilledEmptyLight(world);
                // Paper end
        """);
        source.replace("after LevelChunk/<init>(Level, ChunkPos, ChunkBiomeContainer, UpgradeData, TickList<Block>, TickList<Fluid>, long, LevelChunkSection[], Consumer<LevelChunk>)/type_cast", "after LevelChunk/<init>(Level, ChunkPos, ChunkBiomeContainer, UpgradeData, TickList<Block>, TickList<Fluid>, long, LevelChunkSection[], Consumer<LevelChunk>)/use pos", """
                this.locX = pos.x; this.locZ = pos.z; // Paper - reduce need for field look ups
                this.chunkPos = pos; this.coordinateKey = ChunkPos.asLong(locX, locZ); // Paper - cache long key
        """);
        source.insert("before LevelChunk/<init>(ServerLevel, ProtoChunk, Consumer<LevelChunk>)", """
            // Paper start
            public final com.destroystokyo.paper.util.maplist.EntityList entities = new com.destroystokyo.paper.util.maplist.EntityList();
            public ChunkHolder playerChunk;

            static final int NEIGHBOUR_CACHE_RADIUS = 3;
            public static int getNeighbourCacheRadius() {
                return NEIGHBOUR_CACHE_RADIUS;
            }

            boolean loadedTicketLevel; public final boolean wasLoadCallbackInvoked() { return this.loadedTicketLevel; } // Paper - public accessor
            private long neighbourChunksLoadedBitset;
            private final LevelChunk[] loadedNeighbourChunks = new LevelChunk[(NEIGHBOUR_CACHE_RADIUS * 2 + 1) * (NEIGHBOUR_CACHE_RADIUS * 2 + 1)];

            private static int getNeighbourIndex(final int relativeX, final int relativeZ) {
                // index = (relativeX + NEIGHBOUR_CACHE_RADIUS) + (relativeZ + NEIGHBOUR_CACHE_RADIUS) * (NEIGHBOUR_CACHE_RADIUS * 2 + 1)
                // optimised variant of the above by moving some of the ops to compile time
                return relativeX + (relativeZ * (NEIGHBOUR_CACHE_RADIUS * 2 + 1)) + (NEIGHBOUR_CACHE_RADIUS + NEIGHBOUR_CACHE_RADIUS * ((NEIGHBOUR_CACHE_RADIUS * 2 + 1)));
            }

            public final LevelChunk getRelativeNeighbourIfLoaded(final int relativeX, final int relativeZ) {
                return this.loadedNeighbourChunks[getNeighbourIndex(relativeX, relativeZ)];
            }

            public final boolean isNeighbourLoaded(final int relativeX, final int relativeZ) {
                return (this.neighbourChunksLoadedBitset & (1L << getNeighbourIndex(relativeX, relativeZ))) != 0;
            }

            public final void setNeighbourLoaded(final int relativeX, final int relativeZ, final LevelChunk chunk) {
                if (chunk == null) {
                    throw new IllegalArgumentException("Chunk must be non-null, neighbour: (" + relativeX + "," + relativeZ + "), chunk: " + this.chunkPos);
                }
                final long before = this.neighbourChunksLoadedBitset;
                final int index = getNeighbourIndex(relativeX, relativeZ);
                this.loadedNeighbourChunks[index] = chunk;
                this.neighbourChunksLoadedBitset |= (1L << index);
                this.onNeighbourChange(before, this.neighbourChunksLoadedBitset);
            }

            public final void setNeighbourUnloaded(final int relativeX, final int relativeZ) {
                final long before = this.neighbourChunksLoadedBitset;
                final int index = getNeighbourIndex(relativeX, relativeZ);
                this.loadedNeighbourChunks[index] = null;
                this.neighbourChunksLoadedBitset &= ~(1L << index);
                this.onNeighbourChange(before, this.neighbourChunksLoadedBitset);
            }

            public final void resetNeighbours() {
                final long before = this.neighbourChunksLoadedBitset;
                this.neighbourChunksLoadedBitset = 0L;
                java.util.Arrays.fill(this.loadedNeighbourChunks, null);
                this.onNeighbourChange(before, 0L);
            }

            protected void onNeighbourChange(final long bitsetBefore, final long bitsetAfter) {
                // Paper start - no-tick view distance
                ServerChunkCache chunkProviderServer = ((ServerLevel)this.level).getChunkSource();
                ChunkMap chunkMap = chunkProviderServer.chunkMap;
                // this code handles the addition of ticking tickets - the distance map handles the removal
                if (!areNeighboursLoaded(bitsetBefore, 2) && areNeighboursLoaded(bitsetAfter, 2)) {
                    if (chunkMap.playerChunkManager.tickMap.getObjectsInRange(this.coordinateKey) != null) { // Paper - replace old player chunk loading system
                        // now we're ready for entity ticking
                        chunkProviderServer.mainThreadProcessor.execute(() -> {
                            // double check that this condition still holds.
                            if (LevelChunk.this.areNeighboursLoaded(2) && chunkMap.playerChunkManager.tickMap.getObjectsInRange(LevelChunk.this.coordinateKey) != null) { // Paper - replace old player chunk loading system
                                chunkMap.playerChunkManager.onChunkPlayerTickReady(this.chunkPos.x, this.chunkPos.z); // Paper - replace old player chunk
                                chunkProviderServer.addTicketAtLevel(net.minecraft.server.level.TicketType.PLAYER, LevelChunk.this.chunkPos, 31, LevelChunk.this.chunkPos); // 31 -> entity ticking, TODO check on update
                            }
                        });
                    }
                }

                // this code handles the chunk sending
                if (!areNeighboursLoaded(bitsetBefore, 1) && areNeighboursLoaded(bitsetAfter, 1)) {
                    // Paper start - replace old player chunk loading system
                    chunkProviderServer.mainThreadProcessor.execute(() -> {
                        if (!LevelChunk.this.areNeighboursLoaded(1)) {
                            return;
                        }
                        LevelChunk.this.postProcessGeneration();
                        if (!LevelChunk.this.areNeighboursLoaded(1)) {
                            return;
                        }
                        chunkMap.playerChunkManager.onChunkSendReady(this.chunkPos.x, this.chunkPos.z);
                    });
                    // Paper end - replace old player chunk loading system
                }
                // Paper end - no-tick view distance
            }

            public final boolean isAnyNeighborsLoaded() {
                return neighbourChunksLoadedBitset != 0;
            }
            public final boolean areNeighboursLoaded(final int radius) {
                return LevelChunk.areNeighboursLoaded(this.neighbourChunksLoadedBitset, radius);
            }

            public static boolean areNeighboursLoaded(final long bitset, final int radius) {
                // index = relativeX + (relativeZ * (NEIGHBOUR_CACHE_RADIUS * 2 + 1)) + (NEIGHBOUR_CACHE_RADIUS + NEIGHBOUR_CACHE_RADIUS * ((NEIGHBOUR_CACHE_RADIUS * 2 + 1)))
                switch (radius) {
                    case 0: {
                        return (bitset & (1L << getNeighbourIndex(0, 0))) != 0;
                    }
                    case 1: {
                        long mask = 0L;
                        for (int dx = -1; dx <= 1; ++dx) {
                            for (int dz = -1; dz <= 1; ++dz) {
                                mask |= (1L << getNeighbourIndex(dx, dz));
                            }
                        }
                        return (bitset & mask) == mask;
                    }
                    case 2: {
                        long mask = 0L;
                        for (int dx = -2; dx <= 2; ++dx) {
                            for (int dz = -2; dz <= 2; ++dz) {
                                mask |= (1L << getNeighbourIndex(dx, dz));
                            }
                        }
                        return (bitset & mask) == mask;
                    }
                    case 3: {
                        long mask = 0L;
                        for (int dx = -3; dx <= 3; ++dx) {
                            for (int dz = -3; dz <= 3; ++dz) {
                                mask |= (1L << getNeighbourIndex(dx, dz));
                            }
                        }
                        return (bitset & mask) == mask;
                    }

                    default:
                        throw new IllegalArgumentException("Radius not recognized: " + radius);
                }
            }
            // Paper end
            // Paper start - optimise checkDespawn
            private boolean playerGeneralAreaCacheSet;
            private com.destroystokyo.paper.util.misc.PooledLinkedHashSets.PooledObjectLinkedOpenHashSet<net.minecraft.server.level.ServerPlayer> playerGeneralAreaCache;

            public com.destroystokyo.paper.util.misc.PooledLinkedHashSets.PooledObjectLinkedOpenHashSet<net.minecraft.server.level.ServerPlayer> getPlayerGeneralAreaCache() {
                if (!this.playerGeneralAreaCacheSet) {
                    this.updateGeneralAreaCache();
                }
                return this.playerGeneralAreaCache;
            }

            public void updateGeneralAreaCache() {
                this.updateGeneralAreaCache(((ServerLevel)this.level).getChunkSource().chunkMap.playerGeneralAreaMap.getObjectsInRange(this.coordinateKey));
            }

            public void updateGeneralAreaCache(com.destroystokyo.paper.util.misc.PooledLinkedHashSets.PooledObjectLinkedOpenHashSet<net.minecraft.server.level.ServerPlayer> value) {
                this.playerGeneralAreaCacheSet = true;
                this.playerGeneralAreaCache = value;
            }

            public net.minecraft.server.level.ServerPlayer findNearestPlayer(double sourceX, double sourceY, double sourceZ,
                                                                             double maxRange, java.util.function.Predicate<Entity> predicate) {
                if (!this.playerGeneralAreaCacheSet) {
                    this.updateGeneralAreaCache();
                }

                com.destroystokyo.paper.util.misc.PooledLinkedHashSets.PooledObjectLinkedOpenHashSet<net.minecraft.server.level.ServerPlayer> nearby = this.playerGeneralAreaCache;

                if (nearby == null) {
                    return null;
                }

                Object[] backingSet = nearby.getBackingSet();
                double closestDistance = maxRange < 0.0 ? Double.MAX_VALUE : maxRange * maxRange;
                net.minecraft.server.level.ServerPlayer closest = null;
                for (int i = 0, len = backingSet.length; i < len; ++i) {
                    Object _player = backingSet[i];
                    if (!(_player instanceof net.minecraft.server.level.ServerPlayer)) {
                        continue;
                    }
                    net.minecraft.server.level.ServerPlayer player = (net.minecraft.server.level.ServerPlayer)_player;

                    double distance = player.distanceToSqr(sourceX, sourceY, sourceZ);
                    if (distance < closestDistance && predicate.test(player)) {
                        closest = player;
                        closestDistance = distance;
                    }
                }

                return closest;
            }

            public void getNearestPlayers(double sourceX, double sourceY, double sourceZ, java.util.function.Predicate<Entity> predicate,
                                          double range, java.util.List<net.minecraft.server.level.ServerPlayer> ret) {
                if (!this.playerGeneralAreaCacheSet) {
                    this.updateGeneralAreaCache();
                }

                com.destroystokyo.paper.util.misc.PooledLinkedHashSets.PooledObjectLinkedOpenHashSet<net.minecraft.server.level.ServerPlayer> nearby = this.playerGeneralAreaCache;

                if (nearby == null) {
                    return;
                }

                double rangeSquared = range * range;

                Object[] backingSet = nearby.getBackingSet();
                for (int i = 0, len = backingSet.length; i < len; ++i) {
                    Object _player = backingSet[i];
                    if (!(_player instanceof net.minecraft.server.level.ServerPlayer)) {
                        continue;
                    }
                    net.minecraft.server.level.ServerPlayer player = (net.minecraft.server.level.ServerPlayer)_player;

                    if (range >= 0.0) {
                        double distanceSquared = player.distanceToSqr(sourceX, sourceY, sourceZ);
                        if (distanceSquared > rangeSquared) {
                            continue;
                        }
                    }

                    if (predicate == null || predicate.test(player)) {
                        ret.add(player);
                    }
                }
            }
            // Paper end - optimise checkDespawn

        """);
        source.insert("after LevelChunk/<init>(ServerLevel, ProtoChunk, Consumer<LevelChunk>)/call this", """
                // Paper start - copy over protochunk light
                this.setBlockNibbles(protoChunk.getBlockNibbles());
                this.setSkyNibbles(protoChunk.getSkyNibbles());
                this.setSkyEmptinessMap(protoChunk.getSkyEmptinessMap());
                this.setBlockEmptinessMap(protoChunk.getBlockEmptinessMap());
                // Paper end - copy over protochunk light
        """);
        source.insert("before LevelChunk/getBlockState(BlockPos)", """
            // Paper start - Optimize getBlockData to reduce instructions
        """);
        source.replace("before LevelChunk/getBlockState(BlockPos)/i", "after LevelChunk/getBlockState(BlockPos)/k", """
                return this.getBlockData(pos.getX(), pos.getY(), pos.getZ());
            }
        """);
        source.insert("before LevelChunk/getBlockState(BlockPos)/call isDebug", """
            public BlockState getType(final int x, final int y, final int z) {
                return this.getBlockData(x, y, z);
            }
            public final BlockState getBlockData(final int x, final int y, final int z) {
                // Method body / logic copied from below
                final int i = this.getSectionIndex(y);
                if (i < 0 || i >= this.sections.length || this.sections[i] == null || this.sections[i].nonEmptyBlockCount == 0) {
                    return Blocks.AIR.defaultBlockState();
                }
                // Inlined ChunkSection.getType() and DataPaletteBlock.a(int,int,int)
                return this.sections[i].states.get((y & 15) << 8 | (z & 15) << 4 | x & 15);

            }

            public BlockState getBlockData_unused(int i, int j, int k) {
                // Paper end
        """);
        source.insert("before LevelChunk/getFluidState(BlockPos)", """
            // Paper start - If loaded util
            @Override
            public FluidState getFluidIfLoaded(BlockPos blockposition) {
                return this.getFluidState(blockposition);
            }

            @Override
            public BlockState getTypeIfLoaded(BlockPos blockposition) {
                return this.getBlockState(blockposition);
            }
            // Paper end

        """);
        source.replace("head LevelChunk/getFluidState(int, int, int)", "after LevelChunk/getFluidState(int, int, int)/l", """
                // try {  // Paper - remove try catch
                // Paper start - reduce the number of ops in this call
                int index = this.getSectionIndex(y);
                    if (index >= 0 && index < this.sections.length) {
                        LevelChunkSection chunksection = this.sections[index];
        """);
        source.replace("before LevelChunk/getFluidState(int, int, int)/less_than", "after LevelChunk/getFluidState(int, int, int)/and", """
                        if (chunksection != null) {
                            return chunksection.states.get((y & 15) << 8 | (z & 15) << 4 | x & 15).getFluidState();
        """);
        source.insert("after LevelChunk/getFluidState(int, int, int)/if [2/2]", """
                        // Paper end
        """);
        source.insert("before LevelChunk/getFluidState(int, int, int)/catch", """
                /* // Paper - remove try catch
        """);
        source.insert("tail LevelChunk/getFluidState(int, int, int)", """
                 */  // Paper - remove try catch
        """);
        source.replace("LevelChunk/setType(BlockPos, BlockState, boolean, boolean)/new LevelChunkSection", """
                    chunksection = new LevelChunkSection(SectionPos.blockToSectionCoord(i), this, this.level, true); // Paper - Anti-Xray - Add parameters
        """);
        source.insert("before LevelChunk/getBlockEntity(BlockPos, LevelChunk.EntityCreationType)", """
            @Deprecated @Nullable public final BlockEntity getTileEntityImmediately(BlockPos pos) { return this.getBlockEntity(pos, EntityCreationType.IMMEDIATE); } // Paper - OBFHELPER
        """);
        source.insert("tail LevelChunk/setBlockEntity(BlockEntity)/block [2/4]", """
                    // Paper start - Remove invalid mob spawner tile entities
                } else if (blockEntity instanceof SpawnerBlockEntity && !(getBlockState(blockposition).getBlock() instanceof SpawnerBlock)) {
                    this.removeBlockEntity(blockEntity.getBlockPos());
                    // Paper end
        """);
        source.replace("before LevelChunk/setBlockEntity(BlockEntity)/call getX", "after LevelChunk/setBlockEntity(BlockEntity)/new Exception", """
                    // Paper start
                    ServerInternalException e = new ServerInternalException(
                        "Attempted to place a tile entity (" + blockEntity + ") at " + blockEntity.getBlockPos().getX() + ","
                            + blockEntity.getBlockPos().getY() + "," + blockEntity.getBlockPos().getZ()
                            + " (" + getBlockState(blockposition) + ") where there was no entity tile!\\n" +
                            "Chunk coordinates: " + (this.chunkPos.x * 16) + "," + (this.chunkPos.z * 16));
                    e.printStackTrace();
                    ServerInternalException.reportInternalException(e);

                    if (this.level.paperConfig.removeCorruptTEs) {
                        this.removeBlockEntity(blockEntity.getBlockPos());
                        this.markUnsaved();
                        org.bukkit.Bukkit.getLogger().info("Removing corrupt tile entity");
                    }
                    // Paper end
        """);
        source.insert("head LevelChunk/loadCallback()", """
                if (this.loadedTicketLevel) { LOGGER.error("Double calling chunk load!", new Throwable()); } // Paper
                // Paper start - neighbour cache
                int chunkX = this.chunkPos.x;
                int chunkZ = this.chunkPos.z;
                ServerChunkCache chunkProvider = this.level.getChunkSource();
                for (int dx = -NEIGHBOUR_CACHE_RADIUS; dx <= NEIGHBOUR_CACHE_RADIUS; ++dx) {
                    for (int dz = -NEIGHBOUR_CACHE_RADIUS; dz <= NEIGHBOUR_CACHE_RADIUS; ++dz) {
                        LevelChunk neighbour = chunkProvider.getChunkAtIfLoadedMainThreadNoCache(chunkX + dx, chunkZ + dz);
                        if (neighbour != null) {
                            neighbour.setNeighbourLoaded(-dx, -dz, this);
                            // should be in cached already
                            this.setNeighbourLoaded(dx, dz, neighbour);
                        }
                    }
                }
                this.setNeighbourLoaded(0, 0, this);
                this.loadedTicketLevel = true;
                // Paper end - neighbour cache
        """);
        source.insert("after LevelChunk/loadCallback()/server", """
                this.level.getChunkSource().addLoadedChunk(this); // Paper
                ((ServerLevel)this.level).getChunkSource().chunkMap.playerChunkManager.onChunkLoad(this.chunkPos.x, this.chunkPos.z); // Paper - rewrite player chunk management
        """);
        source.insert("head LevelChunk/loadCallback()/block [3/7]", """
                        try (co.aikar.timings.Timing ignored = this.level.timings.chunkLoadPopulate.startTiming()) { // Paper
        """);
        source.insert("after LevelChunk/loadCallback()/new org.bukkit.event.world.ChunkPopulateEvent", """
                        } // Paper
        """);
        source.insert("head LevelChunk/unloadCallback()", """
                if (!this.loadedTicketLevel) { LOGGER.error("Double calling chunk unload!", new Throwable()); } // Paper
        """);
        source.insert("tail LevelChunk/unloadCallback()", """
                this.level.getChunkSource().removeLoadedChunk(this); // Paper
                // Paper start - neighbour cache
                int chunkX = this.chunkPos.x;
                int chunkZ = this.chunkPos.z;
                ServerChunkCache chunkProvider = this.level.getChunkSource();
                for (int dx = -NEIGHBOUR_CACHE_RADIUS; dx <= NEIGHBOUR_CACHE_RADIUS; ++dx) {
                    for (int dz = -NEIGHBOUR_CACHE_RADIUS; dz <= NEIGHBOUR_CACHE_RADIUS; ++dz) {
                        LevelChunk neighbour = chunkProvider.getChunkAtIfLoadedMainThreadNoCache(chunkX + dx, chunkZ + dz);
                        if (neighbour != null) {
                            neighbour.setNeighbourUnloaded(-dx, -dz);
                        }
                    }
                }
                this.loadedTicketLevel = false;
                this.resetNeighbours();
                // Paper end
        """);
        source.replace("head LevelChunk/getInhabitedTime()/block", "tail LevelChunk/getInhabitedTime()", """
                return this.level.paperConfig.fixedInhabitedTime < 0 ? this.inhabitedTime : this.level.paperConfig.fixedInhabitedTime; // Paper
        """);
        source.replace("LevelChunk/postProcessGeneration()/call setBlock", """
                            this.level.setBlock(blockposition, iblockdata1, 20 | 2); // Paper - We send chunks before they're ticking ready, so we need to notify here
        """);
        source.replace("head LevelChunk/packTicks(ServerLevel)", "before LevelChunk/packTicks(ServerLevel)/use Block", "");
        source.replace("after LevelChunk/packTicks(ServerLevel)/use Block", "after LevelChunk/packTicks(ServerLevel)/call getBlockTicks", """
                    this.blockTicks = new ChunkTickList<>(Registry.BLOCK::getKey, world.getBlockTicks().fetchTicksInChunk(this.chunkPos, true, false), world.getGameTime()); // Paper - decompile fix: inline Registry.BLOCK
        """);
        source.replace("after LevelChunk/packTicks(ServerLevel)/use Fluid", "after LevelChunk/packTicks(ServerLevel)/call getLiquidTicks", """
                    this.liquidTicks = new ChunkTickList<>(Registry.FLUID::getKey, world.getLiquidTicks().fetchTicksInChunk(this.chunkPos, true, false), world.getGameTime()); // Paper - decompile fix: inline Registry.FLUID
        """);
        source.replace("after LevelChunk/BoundTickingBlockEntity/tick()/throwable", "after LevelChunk/BoundTickingBlockEntity/tick()/throw", """
                                if (throwable instanceof ThreadDeath) throw throwable; // Paper
                                // Paper start - Prevent tile entity and entity crashes
                                final String msg = String.format("BlockEntity threw exception at %s:%s,%s,%s", LevelChunk.this.getLevel().getWorld().getName(), this.getPos().getX(), this.getPos().getY(), this.getPos().getZ());
                                net.minecraft.server.MinecraftServer.LOGGER.error(msg, throwable);
                                net.minecraft.world.level.chunk.LevelChunk.this.level.getCraftServer().getPluginManager().callEvent(new com.destroystokyo.paper.event.server.ServerExceptionEvent(new ServerInternalException(msg, throwable)));
                                LevelChunk.this.removeBlockEntity(this.getPos());
                                // Paper end
        """);
    }
}
