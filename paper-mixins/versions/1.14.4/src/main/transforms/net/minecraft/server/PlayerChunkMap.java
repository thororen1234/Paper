package io.papermc.paper.transforms.net.minecraft.server;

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
        source.insert("after access ArrayList", """
        import java.util.HashMap; // Paper
        """);
        source.insert("after access List", """
        import java.util.Map; // Paper
        """);
        source.insert("before access CompletableFuture", """
        import java.util.UUID; // Paper
        """);
        source.insert("after access Logger", """
        import org.bukkit.entity.Player; // CraftBukkit
        """);
        source.replace("after PlayerChunkMap/pendingUnload", "before PlayerChunkMap/world", """
            final LongSet loadedChunks; // Paper - private -> package
        """);
        source.replace("PlayerChunkMap/m", """
            private final Supplier<WorldPersistentData> m; public final Supplier<WorldPersistentData> getWorldPersistentDataSupplier() { return this.m; } // Paper - OBFHELPER
        """);
        source.replace("after PlayerChunkMap/worldLoadListener", "before PlayerChunkMap/v", """
            public final PlayerChunkMap.a chunkDistanceManager; public final PlayerChunkMap.a getChunkMapDistanceManager() { return this.chunkDistanceManager; } // Paper - OBFHELPER
        """);
        source.replace("after PlayerChunkMap/v", "before PlayerChunkMap/x", """
            public final DefinedStructureManager definedStructureManager; // Paper - private -> public
        """);
        source.replace("after PlayerChunkMap/A", "after PlayerChunkMap/viewDistance", """
            int viewDistance; // Paper - private -> package private
            public final com.destroystokyo.paper.util.PlayerMobDistanceMap playerMobDistanceMap; // Paper

            // CraftBukkit start - recursion-safe executor for Chunk loadCallback() and unloadCallback()
            public final CallbackExecutor callbackExecutor = new CallbackExecutor();
            public static final class CallbackExecutor implements java.util.concurrent.Executor, Runnable {

                private Runnable queued;

                @Override
                public void execute(Runnable runnable) {
                    if (queued != null) {
                        throw new IllegalStateException("Already queued");
                    }
                    queued = runnable;
                }

                @Override
                public void run() {
                    Runnable task = queued;
                    queued = null;
                    if (task != null) {
                        task.run();
                    }
                }
            };
            // CraftBukkit end
        """);
        source.replace("after PlayerChunkMap/<init>(WorldServer, File, DataFixer, DefinedStructureManager, Executor, IAsyncTaskHandler<Runnable>, ILightAccess, ChunkGenerator<?>, WorldLoadListener, Supplier<WorldPersistentData>, int)/new Int2ObjectOpenHashMap", "after PlayerChunkMap/<init>(WorldServer, File, DataFixer, DefinedStructureManager, Executor, IAsyncTaskHandler<Runnable>, ILightAccess, ChunkGenerator<?>, WorldLoadListener, Supplier<WorldPersistentData>, int)/call newConcurrentLinkedQueue", """
                this.A = new com.destroystokyo.paper.utils.CachedSizeConcurrentLinkedQueue<>(); // Paper
        """);
        source.replace("PlayerChunkMap/<init>(WorldServer, File, DataFixer, DefinedStructureManager, Executor, IAsyncTaskHandler<Runnable>, ILightAccess, ChunkGenerator<?>, WorldLoadListener, Supplier<WorldPersistentData>, int)/new VillagePlace", """
                this.n = new VillagePlace(new File(this.x, "poi"), datafixer, this.world); // Paper
        """);
        source.insert("tail PlayerChunkMap/<init>(WorldServer, File, DataFixer, DefinedStructureManager, Executor, IAsyncTaskHandler<Runnable>, ILightAccess, ChunkGenerator<?>, WorldLoadListener, Supplier<WorldPersistentData>, int)", """
                this.playerMobDistanceMap = this.world.paperConfig.perPlayerMobSpawns ? new com.destroystokyo.paper.util.PlayerMobDistanceMap() : null; // Paper
            }

            public void updatePlayerMobTypeMap(Entity entity) {
                if (!this.world.paperConfig.perPlayerMobSpawns) {
                    return;
                }
                int chunkX = (int)Math.floor(entity.locX) >> 4;
                int chunkZ = (int)Math.floor(entity.locZ) >> 4;
                int index = entity.getEntityType().getEnumCreatureType().ordinal();

                for (EntityPlayer player : this.playerMobDistanceMap.getPlayersInRange(chunkX, chunkZ)) {
                    ++player.mobCounts[index];
                }
            }

            public int getMobCountNear(EntityPlayer entityPlayer, EnumCreatureType enumCreatureType) {
                return entityPlayer.mobCounts[enumCreatureType.ordinal()];
        """);
        source.replace("head PlayerChunkMap/getVisibleChunk(long)", "after PlayerChunkMap/getVisibleChunk(long)/i", """
            public PlayerChunk getVisibleChunk(long i) { // Paper - protected -> public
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
        source.insert("after PlayerChunkMap/close()/access q", """
                this.world.asyncChunkTaskManager.close(true); // Paper - Required since we're closing regionfiles in the next line
        """);
        source.insert("after PlayerChunkMap/close()", """

            // Paper start - derived from below
            protected void saveIncrementally() {
                int savedThisTick = 0;
                for (PlayerChunk playerchunk : visibleChunks.values()) {
                    if (playerchunk.hasBeenLoaded()) {

                        IChunkAccess ichunkaccess = (IChunkAccess) playerchunk.getChunkSave().getNow(null); // CraftBukkit - decompile error


                        if (ichunkaccess instanceof ProtoChunkExtension || ichunkaccess instanceof Chunk) {
                            boolean shouldSave = true;

                            if (ichunkaccess instanceof Chunk) {
                                shouldSave = ((Chunk) ichunkaccess).lastSaved + world.paperConfig.autoSavePeriod <= world.getTime();
                            }

                            if (shouldSave && this.saveChunk(ichunkaccess, true)) { // Paper - async chunk io
                                ++savedThisTick;
                                playerchunk.m();
                            }
                        }

                        if (savedThisTick >= world.paperConfig.maxAutoSaveChunksPerTick) {
                            return;
                        }
                    }
                }
            }
            // paper end
        """);
        source.replace("tail PlayerChunkMap/save(boolean)/block [6/11]", "before PlayerChunkMap/save(boolean)/call setTrue", """
                        }).filter((chunk) -> this.saveChunk(chunk, true)).forEach((ichunkaccess) -> { // Paper - async io for chunk save
        """);
        source.insert("after PlayerChunkMap/save(boolean)/call b", """
                    this.world.asyncChunkTaskManager.flush(); // Paper - flush to preserve behavior compat with pre-async behaviour
        """);
        source.replace("PlayerChunkMap/save(boolean)/call getNow", """
                        IChunkAccess ichunkaccess = (IChunkAccess) playerchunk.getChunkSave().getNow(null); // CraftBukkit - decompile error
        """);
        source.replace("before PlayerChunkMap/save(boolean)/call saveChunk", "before PlayerChunkMap/save(boolean)/call m", """
                            this.saveChunk(ichunkaccess, true); // Paper
        """);
        source.insert("tail PlayerChunkMap/save(boolean)/block [9/11]", """
                    com.destroystokyo.paper.io.PaperFileIOThread.Holder.INSTANCE.flush(); // Paper - flush to preserve behavior compat with pre-async behaviour
        """);
        source.insert("before PlayerChunkMap/unloadChunks(BooleanSupplier)", """
            private static final double UNLOAD_QUEUE_RESIZE_FACTOR = 0.96; // Spigot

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
        source.replace("after PlayerChunkMap/b(BooleanSupplier)/boolean_literal", "before PlayerChunkMap/b(BooleanSupplier)/call a", """
                        // Spigot start
                        if (!booleansupplier.getAsBoolean() && this.unloadQueue.size() <= targetSize && activityAccountant.activityTimeIsExhausted()) {
                            break;
                        }
                        // Spigot end
        """);
        source.insert("after PlayerChunkMap/b(BooleanSupplier)/for_loop", """
                activityAccountant.endActivity(); // Spigot
        """);
        source.replace("PlayerChunkMap/b(BooleanSupplier)/call poll", """
                int queueTarget = Math.min(this.A.size() - 100, (int) (this.A.size() * UNLOAD_QUEUE_RESIZE_FACTOR)); // Paper - Target this queue as well

                while ((booleansupplier.getAsBoolean() || this.A.size() > queueTarget) && (runnable = (Runnable) this.A.poll()) != null) { // Paper - Target this queue as well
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

                            try {
                                this.asyncSave(ichunkaccess); // Paper - async chunk saving
                            } catch (Throwable ex) {
                                LOGGER.fatal("Failed to prepare async save, attempting synchronous save", ex);
                                this.saveChunk(ichunkaccess, true);
        """);
        source.insert("before PlayerChunkMap/f(ChunkCoordIntPair)", """
            // Paper start - Async chunk io
            public NBTTagCompound completeChunkData(NBTTagCompound compound, ChunkCoordIntPair chunkcoordintpair) throws IOException {
                return compound == null ? null : this.getChunkData(this.world.getWorldProvider().getDimensionManager(), this.getWorldPersistentDataSupplier(), compound, chunkcoordintpair, this.world);
            }
            // Paper end

        """);
        source.replace("head PlayerChunkMap/f(ChunkCoordIntPair)", "after PlayerChunkMap/f(ChunkCoordIntPair)/nbttagcompound", """
                // Paper start - Async chunk io
                final java.util.function.BiFunction<ChunkRegionLoader.InProgressChunkHolder, Throwable, Either<IChunkAccess, PlayerChunk.Failure>> syncLoadComplete = (chunkHolder, ioThrowable) -> {
                    try (Timing ignored = this.world.timings.syncChunkLoadTimer.startTimingIfSync()) { // Paper
                        if (ioThrowable != null) {
                            com.destroystokyo.paper.io.IOUtil.rethrow(ioThrowable);
                        }
                        this.getVillagePlace().loadInData(chunkcoordintpair, chunkHolder.poiData);
                        chunkHolder.tasks.forEach(Runnable::run);
                        // Paper - async load completes this
                        // Paper end
        """);
        source.replace("before PlayerChunkMap/f(ChunkCoordIntPair)/not_equal_to", "tail PlayerChunkMap/f(ChunkCoordIntPair)/block [4/8]", """
                        // Paper start - This is done async
                        if (chunkHolder.protoChunk != null) {
                            chunkHolder.protoChunk.setLastSaved(this.world.getTime());
                            return Either.left(chunkHolder.protoChunk);
        """);
        source.insert("before PlayerChunkMap/f(ChunkCoordIntPair)/reportedexception", """
                        // Paper end
        """);
        source.replace("before PlayerChunkMap/f(ChunkCoordIntPair)/new ProtoChunk", "tail PlayerChunkMap/f(ChunkCoordIntPair)", """
                    return Either.left(new ProtoChunk(chunkcoordintpair, ChunkConverter.a, this.world)); // Paper - Anti-Xray
                    // Paper start - Async chunk io
                };
                CompletableFuture<Either<IChunkAccess, PlayerChunk.Failure>> ret = new CompletableFuture<>();

                Consumer<ChunkRegionLoader.InProgressChunkHolder> chunkHolderConsumer = (ChunkRegionLoader.InProgressChunkHolder holder) -> {
                    PlayerChunkMap.this.executor.addTask(() -> {
                        ret.complete(syncLoadComplete.apply(holder, null));
                    });
                };

                CompletableFuture<NBTTagCompound> chunkSaveFuture = this.world.asyncChunkTaskManager.getChunkSaveFuture(chunkcoordintpair.x, chunkcoordintpair.z);
                if (chunkSaveFuture != null) {
                    this.world.asyncChunkTaskManager.scheduleChunkLoad(chunkcoordintpair.x, chunkcoordintpair.z,
                        com.destroystokyo.paper.io.PrioritizedTaskQueue.HIGH_PRIORITY, chunkHolderConsumer, false, chunkSaveFuture);
                    this.world.asyncChunkTaskManager.raisePriority(chunkcoordintpair.x, chunkcoordintpair.z, com.destroystokyo.paper.io.PrioritizedTaskQueue.HIGH_PRIORITY);
                } else {
                    this.world.asyncChunkTaskManager.scheduleChunkLoad(chunkcoordintpair.x, chunkcoordintpair.z,
                        com.destroystokyo.paper.io.PrioritizedTaskQueue.NORMAL_PRIORITY, chunkHolderConsumer, false);
                }
                return ret;
                // Paper end
        """);
        source.replace("PlayerChunkMap/b(PlayerChunk, ChunkStatus)/list", """
                    return either.map((list) -> { // Paper - Shut up.
        """);
        source.replace("after PlayerChunkMap/b(PlayerChunk, ChunkStatus)/runnable", "after PlayerChunkMap/b(PlayerChunk, ChunkStatus)/use runnable", """
                    this.mailboxWorldGen.a(ChunkTaskQueueSorter.a(playerchunk, runnable)); // CraftBukkit - decompile error
        """);
        source.insert("after PlayerChunkMap/c(PlayerChunk)/call b", """
                    try (Timing ignored = world.timings.chunkIOStage2.startTimingIfSync()) { // Paper
        """);
        source.replace("after PlayerChunkMap/c(PlayerChunk)/list", "after PlayerChunkMap/c(PlayerChunk)/array_type", """
                            List<Entity>[] aentityslice = chunk.getEntitySlices(); // Spigot
        """);
        source.replace("after PlayerChunkMap/c(PlayerChunk)/j", "after PlayerChunkMap/c(PlayerChunk)/iterator", """
                                List<Entity> entityslice = aentityslice[j]; // Spigot
        """);
        source.replace("before PlayerChunkMap/c(PlayerChunk)/while_loop", "after PlayerChunkMap/c(PlayerChunk)/entity", """
                                // Paper start
                                PaperWorldConfig.DuplicateUUIDMode mode = world.paperConfig.duplicateUUIDMode;
                                if (mode == PaperWorldConfig.DuplicateUUIDMode.WARN || mode == PaperWorldConfig.DuplicateUUIDMode.DELETE || mode == PaperWorldConfig.DuplicateUUIDMode.SAFE_REGEN) {
                                    Map<UUID, Entity> thisChunk = new HashMap<>();
                                    for (Iterator<Entity> iterator = ((List<Entity>) entityslice).iterator(); iterator.hasNext(); ) {
                                        Entity entity = iterator.next();
        """);
        source.replace("before PlayerChunkMap/c(PlayerChunk)/conditional_and", "before PlayerChunkMap/c(PlayerChunk)/equal_to", """
                                        // CraftBukkit start - these are spawned serialized (DefinedStructure) and we don't call an add event below at the moment due to ordering complexities
                                        if (chunk.needsDecoration && !this.world.getServer().getServer().getSpawnNPCs() && entity instanceof NPC) {
                                            entity.die();
                                        }
                                        // CraftBukkit end

                                        if (entity.dead || entity.valid) continue;
                                        Entity other = ((WorldServer) world).getEntity(entity.uniqueID);
                                        if (other == null || other.dead) {
                                            other = thisChunk.get(entity.uniqueID);
                                        }

                                        if (mode == PaperWorldConfig.DuplicateUUIDMode.SAFE_REGEN && other != null && !other.dead
                                                && java.util.Objects.equals(other.getSaveID(), entity.getSaveID())
                                                && entity.getBukkitEntity().getLocation().distance(other.getBukkitEntity().getLocation()) < world.paperConfig.duplicateUUIDDeleteRange
                                        ) {
                                            if (World.DEBUG_ENTITIES) LOGGER.warn("[DUPE-UUID] Duplicate UUID found used by " + other + ", deleted entity " + entity + " because it was near the duplicate and likely an actual duplicate. See https://github.com/PaperMC/Paper/issues/1223 for discussion on what this is about.");
                                            entity.dead = true;
                                            iterator.remove();
                                            continue;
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
                                                    iterator.remove();
                                                    break;
                                                }
                                                default:
                                                    if (World.DEBUG_ENTITIES) LOGGER.warn("[DUPE-UUID] Duplicate UUID found used by " + other + ", doing nothing to " + entity + ". See https://github.com/PaperMC/Paper/issues/1223 for discussion on what this is about.");
                                                    break;
                                            }
                                        }
                                        // Paper end
                                    if (!(entity instanceof EntityHuman) && (entity.dead || !this.world.addEntityChunk(entity))) { // Paper
        """);
        source.insert("after PlayerChunkMap/c(PlayerChunk)/while_loop", """
                                } // Paper
        """);
        source.insert("tail PlayerChunkMap/c(PlayerChunk)/block [3/14]", """
                        } // Paper
        """);
        source.replace("after PlayerChunkMap/c(PlayerChunk)/call getClass", "after PlayerChunkMap/c(PlayerChunk)/use Object", """
                    mailbox.a(ChunkTaskQueueSorter.a(runnable, i, playerchunk::getTicketLevel)); // CraftBukkit - decompile error
        """);
        source.replace("head PlayerChunkMap/a(PlayerChunk)/block [5/9]", "tail PlayerChunkMap/a(PlayerChunk)/block [5/9]", """
                    this.mailboxMain.a(ChunkTaskQueueSorter.a(playerchunk, runnable)); // CraftBukkit - decompile error
        """);
        source.replace("head PlayerChunkMap/a(PlayerChunk)/block [9/9]", "tail PlayerChunkMap/a(PlayerChunk)/block [9/9]", """
                    this.mailboxMain.a(ChunkTaskQueueSorter.a(playerchunk, runnable)); // CraftBukkit - decompile error
        """);
        source.replace("after PlayerChunkMap/b(PlayerChunk)/runnable", "after PlayerChunkMap/b(PlayerChunk)/use Object", """
                    this.mailboxMain.a(ChunkTaskQueueSorter.a(playerchunk, runnable)); // CraftBukkit - decompile error
        """);
        source.insert("before PlayerChunkMap/saveChunk(IChunkAccess)", """
            // Paper start - async chunk io
            private boolean writeDataAsync(ChunkCoordIntPair chunkPos, NBTTagCompound poiData, NBTTagCompound chunkData, boolean async) {
                com.destroystokyo.paper.io.PaperFileIOThread.Holder.INSTANCE.scheduleSave(this.world, chunkPos.x, chunkPos.z,
                    poiData, chunkData, !async ? com.destroystokyo.paper.io.PrioritizedTaskQueue.HIGHEST_PRIORITY : com.destroystokyo.paper.io.PrioritizedTaskQueue.LOW_PRIORITY);

                if (async) {
                    return true;
                }

                try (co.aikar.timings.Timing ignored = this.world.timings.chunkSaveIOWait.startTiming()) { // Paper
                Boolean successPoi = com.destroystokyo.paper.io.PaperFileIOThread.Holder.INSTANCE.waitForIOToComplete(this.world, chunkPos.x, chunkPos.z, true, true);
                Boolean successChunk = com.destroystokyo.paper.io.PaperFileIOThread.Holder.INSTANCE.waitForIOToComplete(this.world, chunkPos.x, chunkPos.z, true, false);

                if (successPoi == Boolean.FALSE || successChunk == Boolean.FALSE) {
                    return false;
                }

                // null indicates no task existed, which means our write completed before we waited on it

                return true;
                } // Paper
            }
            // Paper end

        """);
        source.replace("head PlayerChunkMap/saveChunk(IChunkAccess)", "before PlayerChunkMap/saveChunk(IChunkAccess)/logical_complement", """
                // Paper start - async param
                return this.saveChunk(ichunkaccess, false);
            }
            public boolean saveChunk(IChunkAccess ichunkaccess, boolean async) {
                try (co.aikar.timings.Timing ignored = this.world.timings.chunkSave.startTiming()) {
                NBTTagCompound poiData = this.getVillagePlace().getData(ichunkaccess.getPos()); // Paper
                //this.n.a(ichunkaccess.getPos()); // Delay
                // Paper end
        """);
        source.replace("PlayerChunkMap/saveChunk(IChunkAccess)/try [1/2]", """
                    // Paper - The save session check is performed on the IO thread
        """);
        source.replace("after PlayerChunkMap/saveChunk(IChunkAccess)/call getType", "after PlayerChunkMap/saveChunk(IChunkAccess)/null_literal", """
                            try (co.aikar.timings.Timing ignored1 = this.world.timings.chunkSaveOverwriteCheck.startTiming()) { // Paper
                            // Paper start - Optimize save by using status cache
                            ChunkStatus statusOnDisk = this.getChunkStatusOnDisk(chunkcoordintpair);
                            if (statusOnDisk != null && statusOnDisk.getType() == ChunkStatus.Type.LEVELCHUNK) {
                                // Paper end
                                this.writeDataAsync(ichunkaccess.getPos(), poiData, null, async); // Paper - Async chunk io
        """);
        source.insert("after PlayerChunkMap/saveChunk(IChunkAccess)/call h", """
                                this.writeDataAsync(ichunkaccess.getPos(), poiData, null, async); // Paper - Async chunk io
        """);
        source.replace("after PlayerChunkMap/saveChunk(IChunkAccess)/if [2/4]", "before PlayerChunkMap/saveChunk(IChunkAccess)/call saveChunk", """
                        } // Paper
                        try (co.aikar.timings.Timing ignored1 = this.world.timings.chunkSaveDataSerialization.startTiming()) { // Paper
        """);
        source.replace("before PlayerChunkMap/saveChunk(IChunkAccess)/call write", "before PlayerChunkMap/saveChunk(IChunkAccess)/exception", """
                        } // Paper
                        return this.writeDataAsync(ichunkaccess.getPos(), poiData, nbttagcompound, async); // Paper - Async chunk io
                        //return true; // Paper
        """);
        source.insert("after PlayerChunkMap/saveChunk(IChunkAccess)/access x", """
                        com.destroystokyo.paper.exception.ServerInternalException.reportInternalException(exception); // Paper
        """);
        source.insert("tail PlayerChunkMap/saveChunk(IChunkAccess)", """
                } // Paper
        """);
        source.replace("before PlayerChunkMap/a(Writer)/call c", "after PlayerChunkMap/a(Writer)/call sum", """
                    // Craftbukkit - decompile error
                    csvwriter.a(chunkcoordintpair.x, chunkcoordintpair.z, playerchunk.getTicketLevel(), optional.isPresent(), optional.map(IChunkAccess::getChunkStatus).orElse(null), optional1.map(Chunk::getState).orElse(null), a(playerchunk.c()), a(playerchunk.a()), a(playerchunk.b()), this.chunkDistanceManager.c(entry.getLongKey()), !this.isOutsideOfRange(chunkcoordintpair), optional1.map((chunk) -> {
                        return Stream.of(chunk.getEntitySlices()).mapToInt(List::size).sum(); // Spigot
        """);
        source.replace("PlayerChunkMap/a(CompletableFuture<Either<Chunk, PlayerChunk.Failure>>)/either", """
                    Either<Chunk, PlayerChunk.Failure> either = (Either) completablefuture.getNow(null); // Craftbukkit - decompile error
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

                    Boolean ret = com.destroystokyo.paper.io.PaperFileIOThread.Holder.INSTANCE.waitForIOToComplete(this.world,
                        chunkcoordintpair.x, chunkcoordintpair.z, true, false);

                    if (ret == Boolean.FALSE) {
                        throw new IOException("See logs for further detail");
                    }
                    return;
                }
                super.write(chunkcoordintpair, nbttagcompound);
            }
            // Paper end

            @Nullable
            public NBTTagCompound readChunkData(ChunkCoordIntPair chunkcoordintpair) throws IOException { // Paper - private -> public
        """);
        source.replace("before PlayerChunkMap/readChunkData(ChunkCoordIntPair)/return", "tail PlayerChunkMap/readChunkData(ChunkCoordIntPair)", """
                // Paper start - Cache chunk status on disk
                if (nbttagcompound == null) {
                    return null;
                }

                nbttagcompound = this.getChunkData(this.world.getWorldProvider().getDimensionManager(), this.m, nbttagcompound, chunkcoordintpair, world); // CraftBukkit
                if (nbttagcompound == null) {
                    return null;
                }

                this.updateChunkStatusOnDisk(chunkcoordintpair, nbttagcompound);

                return nbttagcompound;
                // Paper end
        """);
        source.insert("before PlayerChunkMap/isOutsideOfRange(ChunkCoordIntPair)", """
            // Paper start - chunk status cache "api"
            public ChunkStatus getChunkStatusOnDiskIfCached(ChunkCoordIntPair chunkPos) {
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

                RegionFile regionFile = this.getRegionFileIfLoaded(chunkPos);

                return regionFile == null ? null : regionFile.getStatusIfCached(chunkPos.x, chunkPos.z);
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
                RegionFile regionFile = this.getRegionFile(chunkPos, false);

                if (!regionFile.chunkExists(chunkPos)) {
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
                synchronized (this) { // Paper - async io
                RegionFile regionFile = this.getRegionFile(chunkPos, false);

                regionFile.setStatus(chunkPos.x, chunkPos.z, ChunkRegionLoader.getStatus(compound));
                } // Paper - async io
            }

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
                net.minecraft.server.NBTTagCompound inProgressWrite = com.destroystokyo.paper.io.PaperFileIOThread.Holder.INSTANCE
                    .getPendingWrite(this.world, x, z, false);

                if (inProgressWrite != null) {
                    return net.minecraft.server.ChunkRegionLoader.getStatus(inProgressWrite);
                }
                // Paper end
                // variant of PlayerChunkMap#getChunkStatusOnDisk that does not load data off disk, but loads the region file
                ChunkCoordIntPair chunkPos = new ChunkCoordIntPair(x, z);
                synchronized (world.getChunkProvider().playerChunkMap) {
                    net.minecraft.server.RegionFile file;
                    try {
                        file = world.getChunkProvider().playerChunkMap.getRegionFile(chunkPos, false);
                    } catch (IOException ex) {
                        throw new RuntimeException(ex);
                    }

                    return !file.chunkExists(chunkPos) ? ChunkStatus.EMPTY : file.getStatusIfCached(x, z);
                }
            }
            // Paper end

            public IChunkAccess getUnloadingChunk(int chunkX, int chunkZ) {
                PlayerChunk chunkHolder = this.pendingUnload.get(ChunkCoordIntPair.pair(chunkX, chunkZ));
                return chunkHolder == null ? null : chunkHolder.getAvailableChunkNow();
            }
            // Paper end

        """);
        source.insert("head PlayerChunkMap/isOutsideOfRange(ChunkCoordIntPair)", """
                // Spigot start
                return isOutsideOfRange(chunkcoordintpair, false);
            }

            boolean isOutsideOfRange(ChunkCoordIntPair chunkcoordintpair, boolean reducedRange) {
                int chunkRange = world.spigotConfig.mobSpawnRange;
                chunkRange = (chunkRange > world.spigotConfig.viewDistance) ? (byte) world.spigotConfig.viewDistance : chunkRange;
                chunkRange = (chunkRange > 8) ? 8 : chunkRange;

                final int finalChunkRange = chunkRange; // Paper for lambda below
                //double blockRange = (reducedRange) ? Math.pow(chunkRange << 4, 2) : 16384.0D; // Paper - use from event
                // Spigot end
        """);
        source.replace("after PlayerChunkMap/isOutsideOfRange(ChunkCoordIntPair)/call d", "after PlayerChunkMap/isOutsideOfRange(ChunkCoordIntPair)/less_than", """
                    // Paper start -
                    com.destroystokyo.paper.event.entity.PlayerNaturallySpawnCreaturesEvent event;
                    double blockRange = 16384.0D;
                    if (reducedRange) {
                        event = new com.destroystokyo.paper.event.entity.PlayerNaturallySpawnCreaturesEvent(entityplayer.getBukkitEntity(), (byte) finalChunkRange);
                        event.callEvent();
                        blockRange = (double) ((event.getSpawnRadius() << 4) * (event.getSpawnRadius() << 4));
                        if (event.isCancelled()) return true;
                    }

                    return (!entityplayer.isSpectator() && a(chunkcoordintpair, (Entity) entityplayer) < blockRange); // Spigot
                    // Paper end
        """);
        source.insert("head PlayerChunkMap/addEntity(Entity)", """
                org.spigotmc.AsyncCatcher.catchOp("entity track"); // Spigot
        """);
        source.insert("after PlayerChunkMap/addEntity(Entity)/i", """
                        i = org.spigotmc.TrackingRange.getEntityTrackingRange(entity, i); // Spigot
        """);
        source.insert("before PlayerChunkMap/addEntity(Entity)/call put", """
                            entity.tracker = playerchunkmap_entitytracker; // Paper - Fast access to tracker
        """);
        source.insert("head PlayerChunkMap/removeEntity(Entity)", """
                org.spigotmc.AsyncCatcher.catchOp("entity untrack"); // Spigot
        """);
        source.replace("after PlayerChunkMap/removeEntity(Entity)/if [2/2]", "tail PlayerChunkMap/removeEntity(Entity)", """
                entity.tracker = null; // Paper - We're no longer tracked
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
        source.replace("PlayerChunkMap/a(EntityPlayer, Packet<?>[], Chunk)/new PacketPlayOutMapChunk", """
                    apacket[0] = new PacketPlayOutMapChunk(chunk, 65535, true); // Paper - Anti-Xray
        """);
        source.insert("before PlayerChunkMap/h()", """
            public VillagePlace getVillagePlace() { return this.h(); } // Paper - OBFHELPER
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
        source.insert("head PlayerChunkMap/EntityTracker/clear(EntityPlayer)", """
                    org.spigotmc.AsyncCatcher.catchOp("player tracker clear"); // Spigot
        """);
        source.insert("head PlayerChunkMap/EntityTracker/updatePlayer(EntityPlayer)", """
                    org.spigotmc.AsyncCatcher.catchOp("player tracker update"); // Spigot
        """);
        source.replace("before PlayerChunkMap/EntityTracker/updatePlayer(EntityPlayer)/vec3d", "before PlayerChunkMap/EntityTracker/updatePlayer(EntityPlayer)/i", """
                        Vec3D vec3d = (new Vec3D(entityplayer.locX, entityplayer.locY, entityplayer.locZ)).d(this.tracker.getPositionVector()); // MC-155077, SPIGOT-5113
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
    }
}
