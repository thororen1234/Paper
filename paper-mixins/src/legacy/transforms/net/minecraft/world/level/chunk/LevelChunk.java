package io.papermc.paper.transforms.net.minecraft.world.level.chunk;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LevelChunk implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access Maps", """
        import com.destroystokyo.paper.exception.ServerInternalException;
        """);
        source.insert("after LevelChunk/fluidTicks", """
            public volatile FullChunkStatus chunkStatus = FullChunkStatus.INACCESSIBLE; // Paper - rewrite chunk system
        """);
        source.replace("head LevelChunk/<init>(Level, ChunkPos, UpgradeData, LevelChunkTicks<Block>, LevelChunkTicks<Fluid>, long, LevelChunkSection[], LevelChunk.PostLoadProcessor, BlendingData)", "after LevelChunk/<init>(Level, ChunkPos, UpgradeData, LevelChunkTicks<Block>, LevelChunkTicks<Fluid>, long, LevelChunkSection[], LevelChunk.PostLoadProcessor, BlendingData)/call super", """
                super(pos, upgradeData, world, net.minecraft.server.MinecraftServer.getServer().registryAccess().registryOrThrow(Registries.BIOME), inhabitedTime, sectionArrayInitializer, blendingData); // Paper - Anti-Xray - The world isn't ready yet, use server singleton for registry
        """);
        source.insert("before LevelChunk/<init>(ServerLevel, ProtoChunk, LevelChunk.PostLoadProcessor)", """
            // Paper start
            public @Nullable net.minecraft.server.level.ChunkHolder playerChunk;

            static final int NEIGHBOUR_CACHE_RADIUS = 3;
            public static int getNeighbourCacheRadius() {
                return NEIGHBOUR_CACHE_RADIUS;
            }

            boolean loadedTicketLevel;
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

        """);
        source.insert("after LevelChunk/<init>(ServerLevel, ProtoChunk, LevelChunk.PostLoadProcessor)/call this", """
                // Paper start - rewrite light engine
                this.setBlockNibbles(protoChunk.getBlockNibbles());
                this.setSkyNibbles(protoChunk.getSkyNibbles());
                this.setSkyEmptinessMap(protoChunk.getSkyEmptinessMap());
                this.setBlockEmptinessMap(protoChunk.getBlockEmptinessMap());
                // Paper end - rewrite light engine
        """);
        source.replace("before LevelChunk/<init>(ServerLevel, ProtoChunk, LevelChunk.PostLoadProcessor)/access skyLightSources", "before LevelChunk/<init>(ServerLevel, ProtoChunk, LevelChunk.PostLoadProcessor)/call isLightCorrect", """
                // Paper - starlight - remove skyLightSources
        """);
        source.insert("before LevelChunk/getListenerRegistry(int)", """
            // Paper start
            @Override
            public long getInhabitedTime() {
                return this.level.paperConfig().chunks.fixedChunkInhabitedTime < 0 ? super.getInhabitedTime() : this.level.paperConfig().chunks.fixedChunkInhabitedTime;
            }
            // Paper end

        """);
        source.insert("before LevelChunk/getBlockState(BlockPos)", """
            // Paper start - Perf: Reduce instructions and provide final method
            public BlockState getBlockState(final int x, final int y, final int z) {
                return this.getBlockStateFinal(x, y, z);
            }
            public BlockState getBlockStateFinal(final int x, final int y, final int z) {
                // Copied and modified from below
                final int sectionIndex = this.getSectionIndex(y);
                if (sectionIndex < 0 || sectionIndex >= this.sections.length
                    || this.sections[sectionIndex].nonEmptyBlockCount == 0) {
                    return Blocks.AIR.defaultBlockState();
                }
                return this.sections[sectionIndex].states.get((y & 15) << 8 | (z & 15) << 4 | x & 15);
            }
        """);
        source.insert("before LevelChunk/getBlockState(BlockPos)/i", """
                if (true) {
                    return this.getBlockStateFinal(pos.getX(), pos.getY(), pos.getZ());
                }
                // Paper end - Perf: Reduce instructions and provide final method
        """);
        source.insert("before LevelChunk/getFluidState(BlockPos)", """
            // Paper start - If loaded util
            @Override
            public final FluidState getFluidIfLoaded(BlockPos blockposition) {
                return this.getFluidState(blockposition);
            }

            @Override
            public final BlockState getBlockStateIfLoaded(BlockPos blockposition) {
                return this.getBlockState(blockposition);
            }
            // Paper end

        """);
        source.replace("head LevelChunk/getFluidState(int, int, int)", "after LevelChunk/getFluidState(int, int, int)/chunksection", """
                // Paper start - Perf: Optimise Chunk#getFluid
                // try {  // Remove try catch
                int index = this.getSectionIndex(y);
                    if (index >= 0 && index < this.sections.length) {
                        LevelChunkSection chunksection = this.sections[index];
        """);
        source.replace("LevelChunk/getFluidState(int, int, int)/and", """
                            return chunksection.states.get((y & 15) << 8 | (z & 15) << 4 | x & 15).getFluidState();
                            // Paper end - Perf: Optimise Chunk#getFluid
        """);
        source.insert("before LevelChunk/getFluidState(int, int, int)/catch", """
                /* // Paper - Perf: Optimise Chunk#getFluid
        """);
        source.insert("tail LevelChunk/getFluidState(int, int, int)", """
                 */  // Paper - Perf: Optimise Chunk#getFluid
        """);
        source.replace("after LevelChunk/setBlockState(BlockPos, BlockState, boolean, boolean)/call push", "before LevelChunk/setBlockState(BlockPos, BlockState, boolean, boolean)/call popPush", """
                            // Paper - starlight - remove skyLightSources
        """);
        //? if >= 1.20.6 {
        source.replace("before LevelChunk/setBlockState(BlockPos, BlockState, boolean, boolean)/if [5/11]", "before LevelChunk/setBlockState(BlockPos, BlockState, boolean, boolean)/call onRemove", """
                        if (!this.level.isClientSide && !this.level.isBlockPlaceCancelled) { // Paper - prevent calling cleanup logic when undoing a block place upon a cancelled BlockPlaceEvent
        """);
        //?}
        source.replace("before LevelChunk/setBlockEntity(BlockEntity)/call getX", "after LevelChunk/setBlockEntity(BlockEntity)/new Exception",
        //? if >= 1.20.6 {
            """
                    // Paper start - ServerExceptionEvent
                    ServerInternalException e = new ServerInternalException(
                        "Attempted to place a tile entity (" + blockEntity + ") at " + blockEntity.getBlockPos().getX() + ","
                            + blockEntity.getBlockPos().getY() + "," + blockEntity.getBlockPos().getZ()
                            + " (" + getBlockState(blockposition) + ") where there was no entity tile!\\n" +
                            "Chunk coordinates: " + (this.chunkPos.x * 16) + "," + (this.chunkPos.z * 16) +
                            "\\nWorld: " + level.getLevel().dimension().location());
                    e.printStackTrace();
                    ServerInternalException.reportInternalException(e);
                    // Paper end - ServerExceptionEvent
        """);
        //?} else {
        /*    """
                    // Paper start - ServerExceptionEvent
                    ServerInternalException e = new ServerInternalException(
                        "Attempted to place a tile entity (" + blockEntity + ") at " + blockEntity.getBlockPos().getX() + ","
                            + blockEntity.getBlockPos().getY() + "," + blockEntity.getBlockPos().getZ()
                            + " (" + getBlockState(blockposition) + ") where there was no entity tile!\\n" +
                            "Chunk coordinates: " + (this.chunkPos.x * 16) + "," + (this.chunkPos.z * 16) +
                            "\\nWorld: " + level.getLevel().dimension().location());
                    io.papermc.paper.util.TraceUtil.printStackTrace(e);
                    ServerInternalException.reportInternalException(e);
                    // Paper end - ServerExceptionEvent
        """);
        *///?}
        source.replace("after LevelChunk/runPostLoad()", "before LevelChunk/loadCallback()", """

            // Paper start - new load callbacks
            private io.papermc.paper.chunk.system.scheduling.NewChunkHolder chunkHolder;
            public io.papermc.paper.chunk.system.scheduling.NewChunkHolder getChunkHolder() {
                return this.chunkHolder;
            }

            public void setChunkHolder(io.papermc.paper.chunk.system.scheduling.NewChunkHolder chunkHolder) {
                if (chunkHolder == null) {
                    throw new NullPointerException("Chunkholder cannot be null");
                }
                if (this.chunkHolder != null) {
                    throw new IllegalStateException("Already have chunkholder: " + this.chunkHolder + ", cannot replace with " + chunkHolder);
                }
                this.chunkHolder = chunkHolder;
                this.playerChunk = chunkHolder.vanillaChunkHolder;
            }

            /* Note: We skip the light neighbour chunk loading done for the vanilla full chunk */
            /* Starlight does not need these chunks for lighting purposes because of edge checks */
            public void pushChunkIntoLoadedMap() {
                int chunkX = this.chunkPos.x;
                int chunkZ = this.chunkPos.z;
                net.minecraft.server.level.ServerChunkCache chunkProvider = this.level.getChunkSource();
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
                this.level.getChunkSource().addLoadedChunk(this);
            }

            public void onChunkLoad(io.papermc.paper.chunk.system.scheduling.NewChunkHolder chunkHolder) {
                // figure out how this should interface with:
                // the entity chunk load event // -> moved to the FULL status
                // the chunk load event // -> stays here
                // any entity add to world events // -> in FULL status
                this.loadCallback();
                io.papermc.paper.chunk.system.ChunkSystem.onChunkBorder(this, chunkHolder.vanillaChunkHolder);
            }

            public void onChunkUnload(io.papermc.paper.chunk.system.scheduling.NewChunkHolder chunkHolder) {
                // figure out how this should interface with:
                // the entity chunk load event // -> moved to chunk unload to disk (not written yet)
                // the chunk load event // -> stays here
                // any entity add to world events // -> goes into the unload logic, it will completely explode
                // etc later
                this.unloadCallback();
                io.papermc.paper.chunk.system.ChunkSystem.onChunkNotBorder(this, chunkHolder.vanillaChunkHolder);
            }

            public void onChunkTicking(io.papermc.paper.chunk.system.scheduling.NewChunkHolder chunkHolder) {
                this.postProcessGeneration();
                this.level.startTickingChunk(this);
                io.papermc.paper.chunk.system.ChunkSystem.onChunkTicking(this, chunkHolder.vanillaChunkHolder);
            }

            public void onChunkNotTicking(io.papermc.paper.chunk.system.scheduling.NewChunkHolder chunkHolder) {
                io.papermc.paper.chunk.system.ChunkSystem.onChunkNotTicking(this, chunkHolder.vanillaChunkHolder);
            }

            public void onChunkEntityTicking(io.papermc.paper.chunk.system.scheduling.NewChunkHolder chunkHolder) {
                io.papermc.paper.chunk.system.ChunkSystem.onChunkEntityTicking(this, chunkHolder.vanillaChunkHolder);
            }

            public void onChunkNotEntityTicking(io.papermc.paper.chunk.system.scheduling.NewChunkHolder chunkHolder) {
                io.papermc.paper.chunk.system.ChunkSystem.onChunkNotEntityTicking(this, chunkHolder.vanillaChunkHolder);
            }
            // Paper end - new load callbacks

            // CraftBukkit start
        """);
        source.insert("head LevelChunk/loadCallback()", """
                if (this.loadedTicketLevel) { LOGGER.error("Double calling chunk load!", new Throwable()); } // Paper
                // Paper - rewrite chunk system - move into separate callback
                this.loadedTicketLevel = true;
                // Paper - rewrite chunk system - move into separate callback
        """);
        source.insert("after LevelChunk/loadCallback()/server", """
                // Paper - rewrite chunk system - move into separate callback
        """);
        source.insert("after LevelChunk/loadCallback()/new org.bukkit.event.world.ChunkLoadEvent", """
                    this.chunkHolder.getEntityChunk().callEntitiesLoadEvent(); // Paper - rewrite chunk system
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
        source.insert("after LevelChunk/unloadCallback()/server", """
                this.chunkHolder.getEntityChunk().callEntitiesUnloadEvent(); // Paper - rewrite chunk system
        """);
        source.replace("after LevelChunk/unloadCallback()/bukkitChunk", "after LevelChunk/unloadCallback()/unloadEvent", """
                org.bukkit.event.world.ChunkUnloadEvent unloadEvent = new org.bukkit.event.world.ChunkUnloadEvent(bukkitChunk, true); // Paper - rewrite chunk system - force save to true so that mustNotSave is correctly set below
        """);
        source.insert("tail LevelChunk/unloadCallback()", """
                this.level.getChunkSource().removeLoadedChunk(this); // Paper
                // Paper start - neighbour cache
                int chunkX = this.chunkPos.x;
                int chunkZ = this.chunkPos.z;
                net.minecraft.server.level.ServerChunkCache chunkProvider = this.level.getChunkSource();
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
        source.insert("after LevelChunk/unloadCallback()", """

            // Paper start - add dirty system to tick lists
            @Override
            public void setUnsaved(boolean needsSaving) {
                if (!needsSaving) {
                    this.blockTicks.clearDirty();
                    this.fluidTicks.clearDirty();
                }
                super.setUnsaved(needsSaving);
            }
            // Paper end - add dirty system to tick lists
        """);
        source.replace("head LevelChunk/isUnsaved()/block", "tail LevelChunk/isUnsaved()", """
                // Paper start - add dirty system to tick lists
                long gameTime = this.level.getLevelData().getGameTime();
                if (this.blockTicks.isDirty(gameTime) || this.fluidTicks.isDirty(gameTime)) {
                    return true;
                }
                // Paper end - add dirty system to tick lists
                return super.isUnsaved(); // Paper - rewrite chunk system - do NOT clobber the dirty flag
        """);
        source.insert("before LevelChunk/postProcessGeneration()", """
            public boolean isPostProcessingDone; // Paper - replace chunk loader system
        """);
        source.insert("head LevelChunk/postProcessGeneration()", """
                try { // Paper - replace chunk loader system
        """);
        source.insert("after LevelChunk/postProcessGeneration()/call setBlock", """
                                if (iblockdata1 != iblockdata) this.level.chunkSource.blockChanged(blockposition); // Paper - replace player chunk loader - notify since we send before processing full updates
        """);
        source.insert("tail LevelChunk/postProcessGeneration()", """
                } finally { // Paper start - replace chunk loader system
                    this.isPostProcessingDone = true;
                }
                // Paper end - replace chunk loader system
        """);
        source.replace("head LevelChunk/getFullStatus()", "tail LevelChunk/getFullStatus()", """
                return this.chunkHolder == null ? FullChunkStatus.INACCESSIBLE : this.chunkHolder.getChunkStatus(); // Paper - rewrite chunk system
        """);
        source.replace("before LevelChunk/BoundTickingBlockEntity/tick()/if [4/4]", "after LevelChunk/BoundTickingBlockEntity/tick()/call warn", """
                                // Paper start - Remove the Block Entity if it's invalid
                                } else {
                                    LevelChunk.this.removeBlockEntity(this.getPos());
                                    if (!this.loggedInvalidBlockState) {
                                        this.loggedInvalidBlockState = true;
                                        LevelChunk.LOGGER.warn("Block entity {} @ {} state {} invalid for ticking:", new Object[]{LogUtils.defer(this::getType), LogUtils.defer(this::getPos), iblockdata});
                                    }
                                    // Paper end - Remove the Block Entity if it's invalid
        """);
        source.replace("after LevelChunk/BoundTickingBlockEntity/tick()/throwable", "after LevelChunk/BoundTickingBlockEntity/tick()/throw", """
                                if (throwable instanceof ThreadDeath) throw throwable; // Paper
                                // Paper start - Prevent block entity and entity crashes
                                final String msg = String.format("BlockEntity threw exception at %s:%s,%s,%s", LevelChunk.this.getLevel().getWorld().getName(), this.getPos().getX(), this.getPos().getY(), this.getPos().getZ());
                                net.minecraft.server.MinecraftServer.LOGGER.error(msg, throwable);
                                net.minecraft.world.level.chunk.LevelChunk.this.level.getCraftServer().getPluginManager().callEvent(new com.destroystokyo.paper.event.server.ServerExceptionEvent(new ServerInternalException(msg, throwable))); // Paper - ServerExceptionEvent
                                LevelChunk.this.removeBlockEntity(this.getPos());
                                // Paper end - Prevent block entity and entity crashes
        """);
    }
}
