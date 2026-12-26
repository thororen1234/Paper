package io.papermc.paper.transforms.net.minecraft.world.level.chunk;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LevelChunk implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before LevelChunk", "head LevelChunk", """
        public class LevelChunk extends ChunkAccess implements ca.spottedleaf.moonrise.patches.chunk_system.level.chunk.ChunkSystemLevelChunk, ca.spottedleaf.moonrise.patches.starlight.chunk.StarlightChunk, ca.spottedleaf.moonrise.patches.chunk_getblock.GetBlockChunk { // Paper - rewrite chunk system // Paper - get block chunk optimisation
        """);
        source.replace("head LevelChunk/<init>(Level, ChunkPos, UpgradeData, LevelChunkTicks<Block>, LevelChunkTicks<Fluid>, long, LevelChunkSection[], LevelChunk.PostLoadProcessor, BlendingData)", "after LevelChunk/<init>(Level, ChunkPos, UpgradeData, LevelChunkTicks<Block>, LevelChunkTicks<Fluid>, long, LevelChunkSection[], LevelChunk.PostLoadProcessor, BlendingData)/call super", """
                super(pos, upgradeData, world, net.minecraft.server.MinecraftServer.getServer().registryAccess().registryOrThrow(Registries.BIOME), inhabitedTime, sectionArrayInitializer, blendingData); // Paper - Anti-Xray - The world isn't ready yet, use server singleton for registry
        """);
        source.insert("tail LevelChunk/<init>(Level, ChunkPos, UpgradeData, LevelChunkTicks<Block>, LevelChunkTicks<Fluid>, long, LevelChunkSection[], LevelChunk.PostLoadProcessor, BlendingData)", """
                // Paper start - get block chunk optimisation
                this.minSection = ca.spottedleaf.moonrise.common.util.WorldUtil.getMinSection(level);
                this.maxSection = ca.spottedleaf.moonrise.common.util.WorldUtil.getMaxSection(level);

                final boolean empty = ((Object)this instanceof EmptyLevelChunk);
                this.debug = !empty && this.level.isDebug();
                this.defaultBlockState = empty ? VOID_AIR_BLOCKSTATE : AIR_BLOCKSTATE;
                // Paper end - get block chunk optimisation
        """);
        source.replace("after LevelChunk/needsDecoration", "before LevelChunk/<init>(ServerLevel, ProtoChunk, LevelChunk.PostLoadProcessor)", """
            // CraftBukkit end

            // Paper start
            boolean loadedTicketLevel;
            // Paper end
            // Paper start - rewrite chunk system
            private boolean postProcessingDone;
            private net.minecraft.server.level.ServerChunkCache.ChunkAndHolder chunkAndHolder;

            @Override
            public final boolean moonrise$isPostProcessingDone() {
                return this.postProcessingDone;
            }

            @Override
            public final net.minecraft.server.level.ServerChunkCache.ChunkAndHolder moonrise$getChunkAndHolder() {
                return this.chunkAndHolder;
            }

            @Override
            public final void moonrise$setChunkAndHolder(final net.minecraft.server.level.ServerChunkCache.ChunkAndHolder holder) {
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
            // Paper end - get block chunk optimisation

        """);
        source.replace("before LevelChunk/<init>(ServerLevel, ProtoChunk, LevelChunk.PostLoadProcessor)/access skyLightSources", "before LevelChunk/<init>(ServerLevel, ProtoChunk, LevelChunk.PostLoadProcessor)/call isLightCorrect", """
                // Paper - rewrite chunk system
        """);
        source.insert("tail LevelChunk/<init>(ServerLevel, ProtoChunk, LevelChunk.PostLoadProcessor)", """
                // Paper start - rewrite chunk system
                this.starlight$setBlockNibbles(((ca.spottedleaf.moonrise.patches.starlight.chunk.StarlightChunk)protoChunk).starlight$getBlockNibbles());
                this.starlight$setSkyNibbles(((ca.spottedleaf.moonrise.patches.starlight.chunk.StarlightChunk)protoChunk).starlight$getSkyNibbles());
                this.starlight$setSkyEmptinessMap(((ca.spottedleaf.moonrise.patches.starlight.chunk.StarlightChunk)protoChunk).starlight$getSkyEmptinessMap());
                this.starlight$setBlockEmptinessMap(((ca.spottedleaf.moonrise.patches.starlight.chunk.StarlightChunk)protoChunk).starlight$getBlockEmptinessMap());
                // Paper end - rewrite chunk system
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
                            // Paper - rewrite chunk system
        """);
        source.replace("before LevelChunk/setBlockState(BlockPos, BlockState, boolean, boolean)/if [5/12]", "before LevelChunk/setBlockState(BlockPos, BlockState, boolean, boolean)/call onRemove", """
                        if (!this.level.isClientSide && !this.level.isBlockPlaceCancelled) { // Paper - prevent calling cleanup logic when undoing a block place upon a cancelled BlockPlaceEvent
        """);
        source.replace("after LevelChunk/setBlockEntity(BlockEntity)/call hasBlockEntity", "after LevelChunk/setBlockEntity(BlockEntity)/new Exception", """
                    // Paper start - ServerExceptionEvent
                    com.destroystokyo.paper.exception.ServerInternalException e = new com.destroystokyo.paper.exception.ServerInternalException(
                        "Trying to set block entity %s at position %s, but state %s does not allow it".formatted(blockEntity, blockposition, iblockdata)
                    );
                    e.printStackTrace();
                    com.destroystokyo.paper.exception.ServerInternalException.reportInternalException(e);
                    // Paper end - ServerExceptionEvent
        """);
        source.insert("head LevelChunk/loadCallback()", """
                if (this.loadedTicketLevel) { LOGGER.error("Double calling chunk load!", new Throwable()); } // Paper
                // Paper start
                this.loadedTicketLevel = true;
                // Paper end
        """);
        source.insert("after LevelChunk/loadCallback()/server", """
                // Paper - rewrite chunk system
        """);
        source.insert("after LevelChunk/loadCallback()/new org.bukkit.event.world.ChunkLoadEvent", """
                    ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.level).moonrise$getChunkTaskScheduler().chunkHolderManager.getChunkHolder(this.locX, this.locZ).getEntityChunk().callEntitiesLoadEvent(); // Paper - rewrite chunk system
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
                ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.level).moonrise$getChunkTaskScheduler().chunkHolderManager.getChunkHolder(this.locX, this.locZ).getEntityChunk().callEntitiesUnloadEvent(); // Paper - rewrite chunk system
        """);
        source.replace("after LevelChunk/unloadCallback()/bukkitChunk", "after LevelChunk/unloadCallback()/unloadEvent", """
                org.bukkit.event.world.ChunkUnloadEvent unloadEvent = new org.bukkit.event.world.ChunkUnloadEvent(bukkitChunk, true); // Paper - rewrite chunk system - force save to true so that mustNotSave is correctly set below
        """);
        source.insert("tail LevelChunk/unloadCallback()", """
                // Paper - rewrite chunk system
                // Paper start
                this.loadedTicketLevel = false;
                // Paper end
        """);
        source.replace("head LevelChunk/isUnsaved()/block", "tail LevelChunk/isUnsaved()", """
                // Paper start - rewrite chunk system
                final long gameTime = this.level.getGameTime();
                if (((ca.spottedleaf.moonrise.patches.chunk_system.ticks.ChunkSystemLevelChunkTicks)this.blockTicks).moonrise$isDirty(gameTime)
                    || ((ca.spottedleaf.moonrise.patches.chunk_system.ticks.ChunkSystemLevelChunkTicks)this.fluidTicks).moonrise$isDirty(gameTime)) {
                    return true;
                }

                return super.isUnsaved();
                // Paper end - rewrite chunk system
        """);
        source.insert("after LevelChunk/isUnsaved()", """

            // Paper start - rewrite chunk system
            @Override
            public void setUnsaved(final boolean needsSaving) {
                if (!needsSaving) {
                    ((ca.spottedleaf.moonrise.patches.chunk_system.ticks.ChunkSystemLevelChunkTicks)this.blockTicks).moonrise$clearDirty();
                    ((ca.spottedleaf.moonrise.patches.chunk_system.ticks.ChunkSystemLevelChunkTicks)this.fluidTicks).moonrise$clearDirty();
                }
                super.setUnsaved(needsSaving);
            }
            // Paper end - rewrite chunk system
        """);
        source.insert("tail LevelChunk/postProcessGeneration()", """
                this.postProcessingDone = true; // Paper - rewrite chunk system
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
                                net.minecraft.world.level.chunk.LevelChunk.this.level.getCraftServer().getPluginManager().callEvent(new com.destroystokyo.paper.event.server.ServerExceptionEvent(new com.destroystokyo.paper.exception.ServerInternalException(msg, throwable))); // Paper - ServerExceptionEvent
                                LevelChunk.this.removeBlockEntity(this.getPos());
                                // Paper end - Prevent block entity and entity crashes
        """);
    }
}
