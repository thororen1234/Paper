package io.papermc.paper.transforms.net.minecraft.world.level.chunk;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LevelChunk implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("LevelChunk/use ChunkAccess", """
        public class LevelChunk extends ChunkAccess implements DebugValueSource, ca.spottedleaf.moonrise.patches.chunk_system.level.chunk.ChunkSystemLevelChunk, ca.spottedleaf.moonrise.patches.starlight.chunk.StarlightChunk, ca.spottedleaf.moonrise.patches.getblock.GetBlockChunk { // Paper - rewrite chunk system // Paper - get block chunk optimisation
        """);
        source.replace("LevelChunk/level", "    private final ServerLevel level; // CraftBukkit - type\n");
        if (source.version().equals("26.3")) {
            source.insert("after LevelChunk/chunkPos", """
                // CraftBukkit start
                public boolean mustNotSave;
                public boolean needsDecoration;
                // CraftBukkit end

                // Paper start
                boolean loadedTicketLevel;
                // Paper end
                // Paper start - rewrite chunk system
                private boolean postProcessingDone;
                private ca.spottedleaf.moonrise.patches.chunk_system.scheduling.NewChunkHolder chunkAndHolder;

                @Override
                public final boolean moonrise$isPostProcessingDone() {
                    return this.postProcessingDone;
                }

                @Override
                public final ca.spottedleaf.moonrise.patches.chunk_system.scheduling.NewChunkHolder moonrise$getChunkHolder() {
                    return this.chunkAndHolder;
                }

                @Override
                public final void moonrise$setChunkHolder(final ca.spottedleaf.moonrise.patches.chunk_system.scheduling.NewChunkHolder holder) {
                    this.chunkAndHolder = holder;
                }
                // Paper end - rewrite chunk system
                // Paper start - get block chunk optimisation
                private static final BlockState AIR_BLOCKSTATE = Blocks.AIR.defaultBlockState();
                private static final FluidState AIR_FLUIDSTATE = Fluids.EMPTY.defaultFluidState();
                private static final BlockState VOID_AIR_BLOCKSTATE = Blocks.VOID_AIR.defaultBlockState();
                private final int minSection;
                private final int maxSection;
                private final boolean debug;
                private final BlockState defaultBlockState;

                @Override
                public final BlockState moonrise$getBlock(final int x, final int y, final int z) {
                    return this.getBlockStateFinal(x, y, z);
                }

                @Override
                public FluidState moonrise$getFluid(final int x, final int y, final int z) {
                    return this.getFluidState(x, y, z);
                }
                // Paper end - get block chunk optimisation
            """);
        } else {
            source.insert("after LevelChunk/chunkPos", """
                // CraftBukkit start
                public boolean mustNotSave;
                public boolean needsDecoration;
                // CraftBukkit end

                // Paper start
                boolean loadedTicketLevel;
                // Paper end
                // Paper start - rewrite chunk system
                private boolean postProcessingDone;
                private ca.spottedleaf.moonrise.patches.chunk_system.scheduling.NewChunkHolder chunkAndHolder;

                @Override
                public final boolean moonrise$isPostProcessingDone() {
                    return this.postProcessingDone;
                }

                @Override
                public final ca.spottedleaf.moonrise.patches.chunk_system.scheduling.NewChunkHolder moonrise$getChunkHolder() {
                    return this.chunkAndHolder;
                }

                @Override
                public final void moonrise$setChunkHolder(final ca.spottedleaf.moonrise.patches.chunk_system.scheduling.NewChunkHolder holder) {
                    this.chunkAndHolder = holder;
                }
                // Paper end - rewrite chunk system
                // Paper start - get block chunk optimisation
                private static final BlockState AIR_BLOCKSTATE = Blocks.AIR.defaultBlockState();
                private static final FluidState AIR_FLUIDSTATE = Fluids.EMPTY.defaultFluidState();
                private static final BlockState VOID_AIR_BLOCKSTATE = Blocks.VOID_AIR.defaultBlockState();
                private final int minSection;
                private final int maxSection;
                private final BlockState defaultBlockState;

                @Override
                public final BlockState moonrise$getBlock(final int x, final int y, final int z) {
                    return this.getBlockStateFinal(x, y, z);
                }

                @Override
                public FluidState moonrise$getFluid(final int x, final int y, final int z) {
                    return this.getFluidState(x, y, z);
                }
                // Paper end - get block chunk optimisation
            """);
        }
        source.replace("before LevelChunk/<init>(Level, ChunkPos, UpgradeData, LevelChunkTicks<Block>, LevelChunkTicks<Fluid>, long, LevelChunkSection @Nullable [], LevelChunk.@Nullable PostLoadProcessor, BlendingData)/call super", "after LevelChunk/<init>(Level, ChunkPos, UpgradeData, LevelChunkTicks<Block>, LevelChunkTicks<Fluid>, long, LevelChunkSection @Nullable [], LevelChunk.@Nullable PostLoadProcessor, BlendingData)/access level", """
                super(pos, upgradeData, level, PalettedContainerFactory.create(net.minecraft.server.MinecraftServer.getServer().registryAccess()), inhabitedTime, sections, blendingData); // Paper - Anti-Xray - The world isn't ready yet, use server singleton for registry
                this.level = (ServerLevel) level; // CraftBukkit - type
        """);
        if (source.version().equals("26.3")) {
            source.insert("after LevelChunk/<init>(Level, ChunkPos, UpgradeData, LevelChunkTicks<Block>, LevelChunkTicks<Fluid>, long, LevelChunkSection @Nullable [], LevelChunk.@Nullable PostLoadProcessor, BlendingData)/use this [6/6]", """
                    // Paper start - get block chunk optimisation
                    this.minSection = ca.spottedleaf.moonrise.common.util.WorldUtil.getMinSection(level);
                    this.maxSection = ca.spottedleaf.moonrise.common.util.WorldUtil.getMaxSection(level);

                    final boolean empty = ((Object)this instanceof EmptyLevelChunk);
                    this.debug = !empty && this.level.isDebug();
                    this.defaultBlockState = empty ? VOID_AIR_BLOCKSTATE : AIR_BLOCKSTATE;
                    // Paper end - get block chunk optimisation
            """);
        } else {
            source.insert("after LevelChunk/<init>(Level, ChunkPos, UpgradeData, LevelChunkTicks<Block>, LevelChunkTicks<Fluid>, long, LevelChunkSection @Nullable [], LevelChunk.@Nullable PostLoadProcessor, BlendingData)/use this [6/6]", """
                    // Paper start - get block chunk optimisation
                    this.minSection = ca.spottedleaf.moonrise.common.util.WorldUtil.getMinSection(level);
                    this.maxSection = ca.spottedleaf.moonrise.common.util.WorldUtil.getMaxSection(level);

                    final boolean empty = ((Object)this instanceof EmptyLevelChunk);
                    this.defaultBlockState = empty ? VOID_AIR_BLOCKSTATE : AIR_BLOCKSTATE;
                    // Paper end - get block chunk optimisation
            """);
        }
        source.replace("LevelChunk/<init>(ServerLevel, ProtoChunk, LevelChunk.@Nullable PostLoadProcessor)/access skyLightSources", """
                // Paper - rewrite chunk system
        """);
        if (source.version().equals("26.3")) {
            source.insert("after LevelChunk/<init>(ServerLevel, ProtoChunk, LevelChunk.@Nullable PostLoadProcessor)/call markUnsaved", """
                    this.needsDecoration = true; // CraftBukkit
                    // CraftBukkit start
                    this.persistentDataContainer = protoChunk.persistentDataContainer; // SPIGOT-6814: copy PDC to account for 1.17 to 1.18 chunk upgrading.
                    // CraftBukkit end
                    // Paper start - rewrite chunk system
                    this.starlight$setBlockNibbles(((ca.spottedleaf.moonrise.patches.starlight.chunk.StarlightChunk)protoChunk).starlight$getBlockNibbles());
                    this.starlight$setSkyNibbles(((ca.spottedleaf.moonrise.patches.starlight.chunk.StarlightChunk)protoChunk).starlight$getSkyNibbles());
                    this.starlight$setSkyEmptinessMap(((ca.spottedleaf.moonrise.patches.starlight.chunk.StarlightChunk)protoChunk).starlight$getSkyEmptinessMap());
                    this.starlight$setBlockEmptinessMap(((ca.spottedleaf.moonrise.patches.starlight.chunk.StarlightChunk)protoChunk).starlight$getBlockEmptinessMap());
                    // Paper end - rewrite chunk system
            """);
        } else {
            source.insert("after LevelChunk/<init>(ServerLevel, ProtoChunk, LevelChunk.@Nullable PostLoadProcessor)/call markUnsaved", """
                    this.needsDecoration = !protoChunk.upgradedFullChunk; // Paper
                    // CraftBukkit start
                    this.persistentDataContainer = protoChunk.persistentDataContainer; // SPIGOT-6814: copy PDC to account for 1.17 to 1.18 chunk upgrading.
                    // CraftBukkit end
                    // Paper start - rewrite chunk system
                    this.starlight$setBlockNibbles(((ca.spottedleaf.moonrise.patches.starlight.chunk.StarlightChunk)protoChunk).starlight$getBlockNibbles());
                    this.starlight$setSkyNibbles(((ca.spottedleaf.moonrise.patches.starlight.chunk.StarlightChunk)protoChunk).starlight$getSkyNibbles());
                    this.starlight$setSkyEmptinessMap(((ca.spottedleaf.moonrise.patches.starlight.chunk.StarlightChunk)protoChunk).starlight$getSkyEmptinessMap());
                    this.starlight$setBlockEmptinessMap(((ca.spottedleaf.moonrise.patches.starlight.chunk.StarlightChunk)protoChunk).starlight$getBlockEmptinessMap());
                    // Paper end - rewrite chunk system
            """);
        }
        source.insert("after LevelChunk/setUnsavedListener(LevelChunk.UnsavedListener)", """
            // Paper start
            @Override
            public long getInhabitedTime() {
                return this.level.paperConfig().chunks.fixedChunkInhabitedTime < 0 ? super.getInhabitedTime() : this.level.paperConfig().chunks.fixedChunkInhabitedTime;
            }
            // Paper end
        """);
        source.insert("before LevelChunk/getBlockState(BlockPos)", """
            // Paper start - Perf: Reduce instructions and provide final method
            @Override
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
                return this.sections[sectionIndex].getStates().get((y & 15) << 8 | (z & 15) << 4 | x & 15);
            }

        """);
        source.insert("before LevelChunk/getBlockState(BlockPos)/call getX", """
                if (true) {
                    return this.getBlockStateFinal(pos.getX(), pos.getY(), pos.getZ());
                }
                // Paper end - Perf: Reduce instructions and provide final method
        """);
        source.insert("before LevelChunk/getFluidState(BlockPos)", """
            // Paper start - If loaded util
            @Override
            public final FluidState getFluidIfLoaded(BlockPos pos) {
                return this.getFluidState(pos);
            }

            @Override
            public final BlockState getBlockStateIfLoaded(BlockPos pos) {
                return this.getBlockState(pos);
            }
            // Paper end

        """);
        source.replace("before LevelChunk/getFluidState(int, int, int)/try", "before LevelChunk/getFluidState(int, int, int)/call getSectionIndex", """
                // try { // Paper start - Perf: Optimise Chunk#getFluid
        """);
        source.replace("LevelChunk/getFluidState(int, int, int)/call getFluidState", """
                            return currentSection.getStates().get((y & 15) << 8 | (z & 15) << 4 | x & 15).getFluidState(); // Paper - Perf: Optimise Chunk#getFluid
        """);
        source.insert("before LevelChunk/getFluidState(int, int, int)/t", "        /* // Paper - Perf: Optimise Chunk#getFluid\n");
        source.insert("after LevelChunk/getFluidState(int, int, int)/try", "        */ // Paper - Perf: Optimise Chunk#getFluid\n");
        source.replace("LevelChunk/setBlockState(BlockPos, BlockState, int)/access skyLightSources", "            // Paper - rewrite chunk system\n");
        source.replace("LevelChunk/setBlockState(BlockPos, BlockState, int)/access UPDATE_SKIP_ON_PLACE", """
                if (!this.level.isClientSide() && (flags & Block.UPDATE_SKIP_ON_PLACE) == 0 && (!this.level.captureBlockStates || newBlock instanceof net.minecraft.world.level.block.BaseEntityBlock)) { // CraftBukkit - Don't place while processing the BlockPlaceEvent, unless it's a BlockContainer. Prevents blocks such as TNT from activating when cancelled.
        """);
        source.replace("LevelChunk/getBlockEntity(BlockPos, LevelChunk.EntityCreationType)/call get", """
                // CraftBukkit start
                BlockEntity blockEntity = this.level.capturedBlockEntities.get(pos);
                if (blockEntity == null) {
                    blockEntity = this.blockEntities.get(pos);
                }
                // CraftBukkit end
        """);
        source.replace("LevelChunk/setBlockEntity(BlockEntity)/call warn [1/3]", """
                    // Paper start - ServerExceptionEvent
                    com.destroystokyo.paper.exception.ServerInternalException e = new com.destroystokyo.paper.exception.ServerInternalException(
                        "Trying to set block entity %s at position %s, but state %s does not allow it".formatted(blockEntity, pos, blockState)
                    );
                    e.printStackTrace();
                    com.destroystokyo.paper.exception.ServerInternalException.reportInternalException(e);
                    // Paper end - ServerExceptionEvent
        """);
        source.insert("before LevelChunk/removeBlockEntity(BlockPos)/not_equal_to", """
                    // CraftBukkit start - SPIGOT-5561: Also remove from pending map
                    if (!this.pendingBlockEntities.isEmpty()) {
                        this.pendingBlockEntities.remove(pos);
                    }
                    // CraftBukkit end
        """);
        source.insert("before LevelChunk/isEmpty()", """
            // CraftBukkit start
            public void loadCallback() {
                if (this.loadedTicketLevel) { LOGGER.error("Double calling chunk load!", new Throwable()); } // Paper
                // Paper start
                this.loadedTicketLevel = true;
                // Paper end
                org.bukkit.Server server = this.level.getCraftServer();
                // Paper - rewrite chunk system
                if (server != null) {
                    /*
                     * If it's a new world, the first few chunks are generated inside
                     * the World constructor. We can't reliably alter that, so we have
                     * no way of creating a CraftWorld/CraftServer at that point.
                     */
                    org.bukkit.Chunk bukkitChunk = new org.bukkit.craftbukkit.CraftChunk(this);
                    server.getPluginManager().callEvent(new org.bukkit.event.world.ChunkLoadEvent(bukkitChunk, this.needsDecoration));
                    org.bukkit.craftbukkit.event.CraftEventFactory.callEntitiesLoadEvent(this.level, this.chunkPos, ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.level).moonrise$getChunkTaskScheduler().chunkHolderManager.getChunkHolder(this.locX, this.locZ).getEntityChunk().getAllEntities()); // Paper - rewrite chunk system

                    if (this.needsDecoration) {
                        this.needsDecoration = false;
                        java.util.Random random = new java.util.Random();
                        random.setSeed(this.level.getSeed());
                        long xRand = random.nextLong() / 2L * 2L + 1L;
                        long zRand = random.nextLong() / 2L * 2L + 1L;
                        random.setSeed((long)this.chunkPos.x() * xRand + (long)this.chunkPos.z() * zRand ^ this.level.getSeed());

                        org.bukkit.World world = this.level.getWorld();
                        if (world != null) {
                            this.level.populating = true;
                            try {
                                for (org.bukkit.generator.BlockPopulator populator : world.getPopulators()) {
                                    populator.populate(world, random, bukkitChunk);
                                }
                            } finally {
                                this.level.populating = false;
                            }
                        }
                        server.getPluginManager().callEvent(new org.bukkit.event.world.ChunkPopulateEvent(bukkitChunk));
                    }
                }
            }

            public void unloadCallback() {
                if (!this.loadedTicketLevel) { LOGGER.error("Double calling chunk unload!", new Throwable()); } // Paper
                org.bukkit.Server server = this.level.getCraftServer();
                org.bukkit.craftbukkit.event.CraftEventFactory.callEntitiesUnloadEvent(this.level, this.chunkPos, ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.level).moonrise$getChunkTaskScheduler().chunkHolderManager.getChunkHolder(this.locX, this.locZ).getEntityChunk().getAllEntities()); // Paper - rewrite chunk system
                org.bukkit.Chunk bukkitChunk = new org.bukkit.craftbukkit.CraftChunk(this);
                org.bukkit.event.world.ChunkUnloadEvent unloadEvent = new org.bukkit.event.world.ChunkUnloadEvent(bukkitChunk, true); // Paper - rewrite chunk system - force save to true so that mustNotSave is correctly set below
                server.getPluginManager().callEvent(unloadEvent);
                // note: saving can be prevented, but not forced if no saving is actually required
                this.mustNotSave = !unloadEvent.isSaveChunk();
                // Paper - rewrite chunk system
                // Paper start
                this.loadedTicketLevel = false;
                // Paper end
            }

            @Override
            public boolean isUnsaved() {
                // Paper start - rewrite chunk system
                final long gameTime = this.level.getGameTime();
                if (((ca.spottedleaf.moonrise.patches.chunk_system.ticks.ChunkSystemLevelChunkTicks)this.blockTicks).moonrise$isDirty(gameTime)
                    || ((ca.spottedleaf.moonrise.patches.chunk_system.ticks.ChunkSystemLevelChunkTicks)this.fluidTicks).moonrise$isDirty(gameTime)) {
                    return true;
                }

                return super.isUnsaved();
                // Paper end - rewrite chunk system
            }

            // Paper start - rewrite chunk system
            @Override
            public boolean tryMarkSaved() {
                if (!this.isUnsaved()) {
                    return false;
                }
                ((ca.spottedleaf.moonrise.patches.chunk_system.ticks.ChunkSystemLevelChunkTicks)this.blockTicks).moonrise$clearDirty();
                ((ca.spottedleaf.moonrise.patches.chunk_system.ticks.ChunkSystemLevelChunkTicks)this.fluidTicks).moonrise$clearDirty();

                super.tryMarkSaved();

                return true;
            }
            // Paper end - rewrite chunk system
            // CraftBukkit end

        """);
        source.insert("after LevelChunk/postProcessGeneration(ServerLevel)/call upgrade", "        this.postProcessingDone = true; // Paper - rewrite chunk system\n");
        source.insert("before LevelChunk/updateBlockEntityTicker(T)/call getBlockState", """
                if (!this.level.paperConfig().unsupportedSettings.ticking.blockEntities) return; // Paper - option to disable ticking
        """);
        source.replace("LevelChunk/BoundTickingBlockEntity/tick()/logical_complement [2/2]", """
                                    // Paper start - Remove the Block Entity if it's invalid
                                } else {
                                    LevelChunk.this.removeBlockEntity(this.getPos());
                                    if (!this.loggedInvalidBlockState) {
                                    // Paper end - Remove the Block Entity if it's invalid
        """);
        source.insert("after LevelChunk/BoundTickingBlockEntity/tick()/call warn", "                            } // Paper - Remove the Block Entity if it's invalid\n");
        source.replace("before LevelChunk/BoundTickingBlockEntity/tick()/call forThrowable", "after LevelChunk/BoundTickingBlockEntity/tick()/throw", """
                                // Paper start - Prevent block entity and entity crashes
                                final String msg = String.format("BlockEntity threw exception at %s:%s,%s,%s", io.papermc.paper.util.MCUtil.getLevelName(LevelChunk.this.getLevel()), this.getPos().getX(), this.getPos().getY(), this.getPos().getZ());
                                LevelChunk.LOGGER.error(msg, t);
                                LevelChunk.this.level.getCraftServer().getPluginManager().callEvent(new com.destroystokyo.paper.event.server.ServerExceptionEvent(new com.destroystokyo.paper.exception.ServerInternalException(msg, t))); // Paper - ServerExceptionEvent
                                LevelChunk.this.removeBlockEntity(this.getPos());
                                // Paper end - Prevent block entity and entity crashes
        """);
    }
}
