package io.papermc.paper.transforms.net.minecraft.world.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Level implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access Lists", """
        import co.aikar.timings.Timing;
        import co.aikar.timings.Timings;
        import com.destroystokyo.paper.event.server.ServerExceptionEvent;
        import com.destroystokyo.paper.exception.ServerInternalException;
        import com.google.common.base.MoreObjects;
        """);
        source.insert("after access ResourceLocation", """
        import net.minecraft.server.MCUtil;
        """);
        source.insert("after access AABB", """
        import net.minecraft.world.phys.shapes.BooleanOp;
        import net.minecraft.world.phys.shapes.CollisionContext;
        import net.minecraft.world.phys.shapes.Shapes;
        import net.minecraft.world.phys.shapes.VoxelShape;
        """);
        source.replace("after access CraftWorld", "after access SpigotTimings", "");
        source.insert("before access data", """
        import org.bukkit.craftbukkit.block.CraftBlockState;
        """);
        source.replace("after Level/MIN_ENTITY_SPAWN_Y", "after Level/blockEntityTickers", """
            protected final List<TickingBlockEntity> blockEntityTickers = Lists.newArrayList(); public final int getTotalTileEntityTickers() { return this.blockEntityTickers.size(); } // Paper
        """);
        source.insert("after Level/generator", """
            public static final boolean DEBUG_ENTITIES = Boolean.getBoolean("debug.entities"); // Paper
        """);
        source.replace("before Level/capturedBlockStates", "after Level/new HashMap<>", """
            public Map<BlockPos, org.bukkit.craftbukkit.block.CraftBlockState> capturedBlockStates = new java.util.LinkedHashMap<>(); // Paper
            public Map<BlockPos, BlockEntity> capturedTileEntities = new java.util.LinkedHashMap<>(); // Paper
        """);
        source.insert("before Level/populating", """
            // Paper start
            public int wakeupInactiveRemainingAnimals;
            public int wakeupInactiveRemainingFlying;
            public int wakeupInactiveRemainingMonsters;
            public int wakeupInactiveRemainingVillagers;
            // Paper end
        """);
        source.replace("Level/timings", """
            public final com.destroystokyo.paper.PaperWorldConfig paperConfig; // Paper
            public final com.destroystokyo.paper.antixray.ChunkPacketBlockController chunkPacketBlockController; // Paper - Anti-Xray

            public final co.aikar.timings.WorldTimingsHandler timings; // Paper
        """);
        source.insert("after Level/tileTickPosition", """
            public final Map<Explosion.CacheKey, Float> explosionDensityCache = new HashMap<>(); // Paper - Optimize explosions
            public java.util.ArrayDeque<net.minecraft.world.level.block.RedstoneTorchBlock.Toggle> redstoneUpdateInfos; // Paper - Move from Map in BlockRedstoneTorch to here

            // Paper start - fix and optimise world upgrading
            // copied from below
            public static ResourceKey<DimensionType> getDimensionKey(DimensionType manager) {
                return ((org.bukkit.craftbukkit.CraftServer)org.bukkit.Bukkit.getServer()).getHandle().getServer().registryHolder.ownedRegistryOrThrow(net.minecraft.core.Registry.DIMENSION_TYPE_REGISTRY).getResourceKey(manager).orElseThrow(() -> {
                    return new IllegalStateException("Unregistered dimension type: " + manager);
                });
            }
            // Paper end - fix and optimise world upgrading
        """);
        source.insert("before Level/getTypeKey()", """
            // Paper start
            @Override
            public boolean hasChunk(int chunkX, int chunkZ) {
                return ((ServerLevel) this).getChunkIfLoaded(chunkX, chunkZ) != null;
            }
            // Paper end

        """);
        source.replace("before Level/<init>(WritableLevelData, ResourceKey<Level>, DimensionType, Supplier<ProfilerFiller>, boolean, boolean, long, org.bukkit.generator.ChunkGenerator, org.bukkit.generator.BiomeProvider, org.bukkit.World.Environment)", "head Level/<init>(WritableLevelData, ResourceKey<Level>, DimensionType, Supplier<ProfilerFiller>, boolean, boolean, long, org.bukkit.generator.ChunkGenerator, org.bukkit.generator.BiomeProvider, org.bukkit.World.Environment)", """
            // Paper start
            protected final io.papermc.paper.world.EntitySliceManager entitySliceManager;

            // Paper start - optimise CraftChunk#getEntities
            public org.bukkit.entity.Entity[] getChunkEntities(int chunkX, int chunkZ) {
                io.papermc.paper.world.ChunkEntitySlices slices = this.entitySliceManager.getChunk(chunkX, chunkZ);
                if (slices == null) {
                    return new org.bukkit.entity.Entity[0];
                }
                return slices.getChunkEntities();
            }
            // Paper end - optimise CraftChunk#getEntities

            @Override
            public List<Entity> getHardCollidingEntities(Entity except, AABB box, Predicate<? super Entity> predicate) {
                List<Entity> ret = new java.util.ArrayList<>();
                this.entitySliceManager.getEntities(except, box, ret, predicate);
                return ret;
            }

            @Override
            public void getEntities(Entity except, AABB box, Predicate<? super Entity> predicate, List<Entity> into) {
                this.entitySliceManager.getEntities(except, box, into, predicate);
            }

            @Override
            public void getHardCollidingEntities(Entity except, AABB box, Predicate<? super Entity> predicate, List<Entity> into) {
                this.entitySliceManager.getHardCollidingEntities(except, box, into, predicate);
            }

            @Override
            public <T> void getEntitiesByClass(Class<? extends T> clazz, Entity except, final AABB box, List<? super T> into,
                                               Predicate<? super T> predicate) {
                this.entitySliceManager.getEntities((Class)clazz, except, box, (List)into, (Predicate)predicate);
            }

            @Override
            public <T extends Entity> List<T> getEntitiesOfClass(Class<T> entityClass, AABB box, Predicate<? super T> predicate) {
                List<T> ret = new java.util.ArrayList<>();
                this.entitySliceManager.getEntities(entityClass, null, box, ret, predicate);
                return ret;
            }
            // Paper end
            // Paper start - optimise checkDespawn
            public final List<net.minecraft.server.level.ServerPlayer> getNearbyPlayers(@Nullable Entity source, double sourceX, double sourceY,
                                                                                        double sourceZ, double maxRange, @Nullable Predicate<Entity> predicate) {
                LevelChunk chunk;
                if (maxRange < 0.0 || maxRange >= net.minecraft.server.level.ChunkMap.GENERAL_AREA_MAP_ACCEPTABLE_SEARCH_RANGE ||
                    (chunk = (LevelChunk)this.getChunkIfLoadedImmediately(Mth.floor(sourceX) >> 4, Mth.floor(sourceZ) >> 4)) == null) {
                    return this.getNearbyPlayersSlow(source, sourceX, sourceY, sourceZ, maxRange, predicate);
                }

                List<net.minecraft.server.level.ServerPlayer> ret = new java.util.ArrayList<>();
                chunk.getNearestPlayers(sourceX, sourceY, sourceZ, predicate, maxRange, ret);
                return ret;
            }

            private List<net.minecraft.server.level.ServerPlayer> getNearbyPlayersSlow(@Nullable Entity source, double sourceX, double sourceY,
                                                                                       double sourceZ, double maxRange, @Nullable Predicate<Entity> predicate) {
                List<net.minecraft.server.level.ServerPlayer> ret = new java.util.ArrayList<>();
                double maxRangeSquared = maxRange * maxRange;

                for (net.minecraft.server.level.ServerPlayer player : (List<net.minecraft.server.level.ServerPlayer>)this.players()) {
                    if ((maxRange < 0.0 || player.distanceToSqr(sourceX, sourceY, sourceZ) < maxRangeSquared)) {
                        if (predicate == null || predicate.test(player)) {
                            ret.add(player);
                        }
                    }
                }

                return ret;
            }

            private net.minecraft.server.level.ServerPlayer getNearestPlayerSlow(@Nullable Entity source, double sourceX, double sourceY,
                                                                                 double sourceZ, double maxRange, @Nullable Predicate<Entity> predicate) {
                net.minecraft.server.level.ServerPlayer closest = null;
                double closestRangeSquared = maxRange < 0.0 ? Double.MAX_VALUE : maxRange * maxRange;

                for (net.minecraft.server.level.ServerPlayer player : (List<net.minecraft.server.level.ServerPlayer>)this.players()) {
                    double distanceSquared = player.distanceToSqr(sourceX, sourceY, sourceZ);
                    if (distanceSquared < closestRangeSquared && (predicate == null || predicate.test(player))) {
                        closest = player;
                        closestRangeSquared = distanceSquared;
                    }
                }

                return closest;
            }


            public final net.minecraft.server.level.ServerPlayer getNearestPlayer(@Nullable Entity source, double sourceX, double sourceY,
                                                                                  double sourceZ, double maxRange, @Nullable Predicate<Entity> predicate) {
                LevelChunk chunk;
                if (maxRange < 0.0 || maxRange >= net.minecraft.server.level.ChunkMap.GENERAL_AREA_MAP_ACCEPTABLE_SEARCH_RANGE ||
                    (chunk = (LevelChunk)this.getChunkIfLoadedImmediately(Mth.floor(sourceX) >> 4, Mth.floor(sourceZ) >> 4)) == null) {
                    return this.getNearestPlayerSlow(source, sourceX, sourceY, sourceZ, maxRange, predicate);
                }

                return chunk.findNearestPlayer(sourceX, sourceY, sourceZ, maxRange, predicate);
            }

            @Override
            public @Nullable Player getNearestPlayer(double d0, double d1, double d2, double d3, @Nullable Predicate<Entity> predicate) {
                return this.getNearestPlayer(null, d0, d1, d2, d3, predicate);
            }
            // Paper end - optimise checkDespawn

            protected Level(WritableLevelData worlddatamutable, ResourceKey<Level> resourcekey, final DimensionType dimensionmanager, Supplier<ProfilerFiller> supplier, boolean flag, boolean flag1, long i, org.bukkit.generator.ChunkGenerator gen, org.bukkit.generator.BiomeProvider biomeProvider, org.bukkit.World.Environment env, java.util.concurrent.Executor executor) { // Paper - Anti-Xray - Pass executor
        """);
        source.insert("after Level/<init>(WritableLevelData, ResourceKey<Level>, DimensionType, Supplier<ProfilerFiller>, boolean, boolean, long, org.bukkit.generator.ChunkGenerator, org.bukkit.generator.BiomeProvider, org.bukkit.World.Environment)/call getLevelName", """
                this.paperConfig = new com.destroystokyo.paper.PaperWorldConfig(((net.minecraft.world.level.storage.PrimaryLevelData) worlddatamutable).getLevelName(), this.spigotConfig); // Paper
        """);
        source.replace("tail Level/<init>(WritableLevelData, ResourceKey<Level>, DimensionType, Supplier<ProfilerFiller>, boolean, boolean, long, org.bukkit.generator.ChunkGenerator, org.bukkit.generator.BiomeProvider, org.bukkit.World.Environment)/anonymous/onBorderSetDamagePerBlock(WorldBorder, double)", "head Level/<init>(WritableLevelData, ResourceKey<Level>, DimensionType, Supplier<ProfilerFiller>, boolean, boolean, long, org.bukkit.generator.ChunkGenerator, org.bukkit.generator.BiomeProvider, org.bukkit.World.Environment)/anonymous/onBorderSetDamagePerBlock(WorldBorder, double)", """
                    public void onBorderSetDamagePerBlock(WorldBorder border, double damagePerBlock) {
                    }
        """);
        source.replace("tail Level/<init>(WritableLevelData, ResourceKey<Level>, DimensionType, Supplier<ProfilerFiller>, boolean, boolean, long, org.bukkit.generator.ChunkGenerator, org.bukkit.generator.BiomeProvider, org.bukkit.World.Environment)/anonymous/onBorderSetDamageSafeZOne(WorldBorder, double)", "head Level/<init>(WritableLevelData, ResourceKey<Level>, DimensionType, Supplier<ProfilerFiller>, boolean, boolean, long, org.bukkit.generator.ChunkGenerator, org.bukkit.generator.BiomeProvider, org.bukkit.World.Environment)/anonymous/onBorderSetDamageSafeZOne(WorldBorder, double)", """
                    public void onBorderSetDamageSafeZOne(WorldBorder border, double safeZoneRadius) {
                    }
        """);
        source.replace("Level/<init>(WritableLevelData, ResourceKey<Level>, DimensionType, Supplier<ProfilerFiller>, boolean, boolean, long, org.bukkit.generator.ChunkGenerator, org.bukkit.generator.BiomeProvider, org.bukkit.World.Environment)/new SpigotTimings.WorldTimingsHandler", """
                timings = new co.aikar.timings.WorldTimingsHandler(this); // Paper - code below can generate new world and access timings
                this.keepSpawnInMemory = this.paperConfig.keepSpawnInMemory; // Paper
        """);
        source.insert("tail Level/<init>(WritableLevelData, ResourceKey<Level>, DimensionType, Supplier<ProfilerFiller>, boolean, boolean, long, org.bukkit.generator.ChunkGenerator, org.bukkit.generator.BiomeProvider, org.bukkit.World.Environment)", """
                this.chunkPacketBlockController = this.paperConfig.antiXray ?
                    new com.destroystokyo.paper.antixray.ChunkPacketBlockControllerAntiXray(this, executor)
                    : com.destroystokyo.paper.antixray.ChunkPacketBlockController.NO_OPERATION_INSTANCE; // Paper - Anti-Xray
                this.entitySliceManager = new io.papermc.paper.world.EntitySliceManager((ServerLevel)this); // Paper
        """);
        source.insert("before Level/isClientSide()", """
            // Paper start
            // ret true if no collision
            public final boolean checkEntityCollision(BlockState data, Entity source, CollisionContext voxelshapedcollision,
                                                      BlockPos position, boolean checkCanSee) {
                // Copied from IWorldReader#a(IBlockData, BlockPosition, VoxelShapeCollision) & EntityAccess#a(Entity, VoxelShape)
                VoxelShape voxelshape = data.getCollisionShape(this, position, voxelshapedcollision);
                if (voxelshape.isEmpty()) {
                    return true;
                }

                voxelshape = voxelshape.move((double) position.getX(), (double) position.getY(), (double) position.getZ());
                if (voxelshape.isEmpty()) {
                    return true;
                }

                List<Entity> entities = this.getEntities(null, voxelshape.bounds());
                for (int i = 0, len = entities.size(); i < len; ++i) {
                    Entity entity = entities.get(i);

                    if (checkCanSee && source instanceof net.minecraft.server.level.ServerPlayer && entity instanceof net.minecraft.server.level.ServerPlayer
                        && !((net.minecraft.server.level.ServerPlayer) source).getBukkitEntity().canSee(((net.minecraft.server.level.ServerPlayer) entity).getBukkitEntity())) {
                        continue;
                    }

                    // !entity1.dead && entity1.i && (entity == null || !entity1.x(entity));
                    // elide the last check since vanilla calls with entity = null
                    // only we care about the source for the canSee check
                    if (entity.isRemoved() || !entity.blocksBuilding) {
                        continue;
                    }

                    if (Shapes.joinIsNotEmpty(voxelshape, Shapes.create(entity.getBoundingBox()), BooleanOp.AND)) {
                        return false;
                    }
                }

                return true;
            }
            // Paper end
        """);
        source.replace("head Level/isInWorldBounds(BlockPos)", "tail Level/isInWorldBounds(BlockPos)", """
                return pos.isValidLocation(this); // Paper - use better/optimized check
        """);
        source.replace("before Level/getChunkAt(BlockPos)", "head Level/getChunkAt(BlockPos)", """
            public final LevelChunk getChunkAt(BlockPos pos) { // Paper - help inline
        """);
        source.replace("head Level/getChunk(int, int)", "tail Level/getChunk(int, int)", """
            public final LevelChunk getChunk(int chunkX, int chunkZ) { // Paper - final to help inline
                // Paper start - make sure loaded chunks get the inlined variant of this function
                net.minecraft.server.level.ServerChunkCache cps = ((ServerLevel)this).getChunkSource();
                if (cps.mainThread == Thread.currentThread()) {
                    LevelChunk ifLoaded = cps.getChunkAtIfLoadedMainThread(chunkX, chunkZ);
                    if (ifLoaded != null) {
                        return ifLoaded;
                    }
                }
                // Paper end - make sure loaded chunks get the inlined variant of this function
                return (LevelChunk) this.getChunk(chunkX, chunkZ, ChunkStatus.FULL, true); // Paper - avoid a method jump
        """);
        source.insert("before Level/getChunk(int, int, ChunkStatus, boolean)", """
            // Paper start - if loaded
        """);
        source.replace("Level/getChunk(int, int, ChunkStatus, boolean)/chunkX", """
            public final ChunkAccess getChunkIfLoadedImmediately(int x, int z) {
                return ((ServerLevel)this).chunkSource.getChunkAtIfLoadedImmediately(x, z);
            }

            @Override
            public final BlockState getTypeIfLoaded(BlockPos blockposition) {
                // CraftBukkit start - tree generation
                if (captureTreeGeneration) {
                    CraftBlockState previous = capturedBlockStates.get(blockposition);
                    if (previous != null) {
                        return previous.getHandle();
                    }
                }
                // CraftBukkit end
                if (!isInWorldBounds(blockposition)) {
                    return Blocks.AIR.defaultBlockState();
                }
                ChunkAccess chunk = this.getChunkIfLoadedImmediately(blockposition.getX() >> 4, blockposition.getZ() >> 4);

                return chunk == null ? null : chunk.getBlockState(blockposition);
            }

            @Override
            public final FluidState getFluidIfLoaded(BlockPos blockposition) {
                ChunkAccess chunk = this.getChunkIfLoadedImmediately(blockposition.getX() >> 4, blockposition.getZ() >> 4);

                return chunk == null ? null : chunk.getFluidState(blockposition);
            }

            @Override
            public final boolean hasChunkAt(BlockPos pos) {
                return getChunkIfLoaded(pos.getX() >> 4, pos.getZ() >> 4) != null; // Paper
            }

            public final boolean isLoadedAndInBounds(BlockPos blockposition) { // Paper - final for inline
                return getWorldBorder().isWithinBounds(blockposition) && getChunkIfLoadedImmediately(blockposition.getX() >> 4, blockposition.getZ() >> 4) != null;
            }

            public LevelChunk getChunkIfLoaded(int x, int z) { // Overridden in WorldServer for ABI compat which has final
                return ((ServerLevel) this).getChunkSource().getChunkAtIfLoadedImmediately(x, z);
            }
            public final LevelChunk getChunkIfLoaded(BlockPos blockposition) {
                return ((ServerLevel) this).getChunkSource().getChunkAtIfLoadedImmediately(blockposition.getX() >> 4, blockposition.getZ() >> 4);
            }

            //  reduces need to do isLoaded before getType
            public final BlockState getTypeIfLoadedAndInBounds(BlockPos blockposition) {
                return getWorldBorder().isWithinBounds(blockposition) ? getTypeIfLoaded(blockposition) : null;
            }
            // Paper end

            @Override
            public final ChunkAccess getChunk(int chunkX, int chunkZ, ChunkStatus leastStatus, boolean create) { // Paper - final for inline
        """);
        source.replace("head Level/setBlock(BlockPos, BlockState, int)", "after Level/setBlock(BlockPos, BlockState, int)/pos", """
            public final boolean setBlock(BlockPos pos, BlockState state, int flags) { // Paper - final for inline
        """);
        source.replace("Level/setBlock(BlockPos, BlockState, int, int)/call get", """
                    // Paper start
                    BlockState type = getBlockState(pos);
                    if (!type.isDestroyable()) return false;
                    // Paper end
                    CraftBlockState blockstate = this.capturedBlockStates.get(pos);
        """);
        source.replace("after Level/setBlock(BlockPos, BlockState, int, int)/call containsKey", "before Level/setBlock(BlockPos, BlockState, int, int)/call put [2/2]", """
                        CraftBlockState blockstate = (CraftBlockState) world.getBlockAt(pos.getX(), pos.getY(), pos.getZ()).getState(); // Paper - use CB getState to get a suitable snapshot
                        blockstate.setFlag(flags); // Paper - set flag
        """);
        source.insert("after Level/setBlock(BlockPos, BlockState, int, int)/iblockdata1", """
                    this.chunkPacketBlockController.onBlockChange(this, pos, state, iblockdata1, flags, maxUpdateDepth); // Paper - Anti-Xray
        """);
        source.replace("Level/notifyAndUpdatePhysics(BlockPos, LevelChunk, BlockState, BlockState, BlockState, int, int)/conditional_or", """
                    if ((i & 2) != 0 && (!this.isClientSide || (i & 4) == 0) && (this.isClientSide || chunk == null || (chunk.getFullStatus() != null && chunk.getFullStatus().isOrAfter(ChunkHolder.FullChunkStatus.TICKING)))) { // allow chunk to be null here as chunk.isReady() is false when we send our notification during block placement // Paper - diff on change, see below
        """);
        source.insert("after Level/notifyAndUpdatePhysics(BlockPos, LevelChunk, BlockState, BlockState, BlockState, int, int)/call sendBlockUpdated", """
                        // Paper start - per player view distance - allow block updates for non-ticking chunks in player view distance
                        // if copied from above
                    } else if ((i & 2) != 0 && (!this.isClientSide || (i & 4) == 0) && (this.isClientSide || chunk == null || ((ServerLevel)this).getChunkSource().chunkMap.playerChunkManager.broadcastMap.getObjectsInRange(MCUtil.getCoordinateKey(blockposition)) != null)) { // Paper - replace old player chunk management
                        ((ServerLevel)this).getChunkSource().blockChanged(blockposition);
                        // Paper end - per player view distance
        """);
        source.replace("after Level/notifyAndUpdatePhysics(BlockPos, LevelChunk, BlockState, BlockState, BlockState, int, int)/world", "before Level/notifyAndUpdatePhysics(BlockPos, LevelChunk, BlockState, BlockState, BlockState, int, int)/event", """
                        if (world != null && ((ServerLevel)this).hasPhysicsEvent) { // Paper
        """);
        source.insert("after Level/destroyBlock(BlockPos, boolean, Entity, int)/fluid", """
                    // Paper start - while the above setAir method is named same and looks very similar
                    // they are NOT used with same intent and the above should not fire this event. The above method is more of a BlockSetToAirEvent,
                    // it doesn't imply destruction of a block that plays a sound effect / drops an item.
                    boolean playEffect = true;
                    if (com.destroystokyo.paper.event.block.BlockDestroyEvent.getHandlerList().getRegisteredListeners().length > 0) {
                        com.destroystokyo.paper.event.block.BlockDestroyEvent event = new com.destroystokyo.paper.event.block.BlockDestroyEvent(MCUtil.toBukkitBlock(this, pos), fluid.createLegacyBlock().createCraftBlockData(), drop);
                        if (!event.callEvent()) {
                            return false;
                        }
                        playEffect = event.playEffect();
                    }
                    // Paper end
        """);
        source.replace("Level/destroyBlock(BlockPos, boolean, Entity, int)/instance_of", """
                    if (playEffect && !(iblockdata.getBlock() instanceof BaseFireBlock)) { // Paper
        """);
        source.insert("head Level/updateNeighborsAt(BlockPos, Block)", """
                if (captureBlockStates) { return; } // Paper - Cancel all physics during placement
        """);
        source.replace("after Level/neighborChanged(BlockPos, Block, BlockPos)/world", "before Level/neighborChanged(BlockPos, Block, BlockPos)/event", """
                        if (world != null && ((ServerLevel)this).hasPhysicsEvent) { // Paper
        """);
        source.replace("Level/getBlockState(BlockPos)/previous", """
                    CraftBlockState previous = this.capturedBlockStates.get(pos); // Paper
        """);
        source.replace("Level/getBlockState(BlockPos)/chunk", """
                    ChunkAccess chunk = this.getChunk(pos.getX() >> 4, pos.getZ() >> 4, ChunkStatus.FULL, true); // Paper - manually inline to reduce hops and avoid unnecessary null check to reduce total byte code size, this should never return null and if it does we will see it the next line but the real stack trace will matter in the chunk engine
        """);
        source.replace("before Level/tickBlockEntities()/for_loop", "after Level/tickBlockEntities()/postfix_increment", """
                var toRemove = new it.unimi.dsi.fastutil.objects.ObjectOpenCustomHashSet<TickingBlockEntity>(net.minecraft.Util.identityStrategy()); // Paper - use removeAll
                toRemove.add(null);
                for (tileTickPosition = 0; tileTickPosition < this.blockEntityTickers.size(); tileTickPosition++) { // Paper - Disable tick limiters
        """);
        source.replace("before Level/tickBlockEntities()/call remove [1/2]", "before Level/tickBlockEntities()/continue", "");
        source.replace("Level/tickBlockEntities()/call remove [2/2]", """
                        toRemove.add(tickingblockentity); // Paper - use removeAll
        """);
        source.insert("after Level/tickBlockEntities()/for_loop", """
                this.blockEntityTickers.removeAll(toRemove);
        """);
        source.insert("before Level/tickBlockEntities()/call pop", """
                co.aikar.timings.TimingHistory.tileEntityTicks += this.blockEntityTickers.size(); // Paper
        """);
        source.replace("before Level/guardEntityTick(Consumer<T>, T)/call startTiming", "before Level/guardEntityTick(Consumer<T>, T)/call accept", "");
        source.replace("after Level/guardEntityTick(Consumer<T>, T)/call accept", "before Level/guardEntityTick(Consumer<T>, T)/catch", """
                    MinecraftServer.getServer().executeMidTickTasks(); // Paper - execute chunk tasks mid tick
        """);
        source.replace("after Level/guardEntityTick(Consumer<T>, T)/throwable", "after Level/guardEntityTick(Consumer<T>, T)/throw", """
                    if (throwable instanceof ThreadDeath) throw throwable; // Paper
                    // Paper start - Prevent tile entity and entity crashes
                    final String msg = String.format("Entity threw exception at %s:%s,%s,%s", entity.level.getWorld().getName(), entity.getX(), entity.getY(), entity.getZ());
                    MinecraftServer.LOGGER.error(msg, throwable);
                    getCraftServer().getPluginManager().callEvent(new ServerExceptionEvent(new ServerInternalException(msg, throwable)));
                    entity.discard();
                    // Paper end
        """);
        source.insert("after Level/guardEntityTick(Consumer<T>, T)", """
            // Paper start - Prevent armor stands from doing entity lookups
            @Override
            public boolean noCollision(@Nullable Entity entity, AABB box) {
                if (entity instanceof net.minecraft.world.entity.decoration.ArmorStand && !entity.level.paperConfig.armorStandEntityLookups) return false;
                return LevelAccessor.super.noCollision(entity, box);
            }
            // Paper end
        """);
        source.replace("before Level/getTileEntity(BlockPos, boolean)/if", "after Level/getTileEntity(BlockPos, boolean)/call get", """
                // Paper start - Optimize capturedTileEntities lookup
                net.minecraft.world.level.block.entity.BlockEntity blockEntity;
                if (!this.capturedTileEntities.isEmpty() && (blockEntity = this.capturedTileEntities.get(blockposition)) != null) {
                    return blockEntity;
        """);
        source.insert("after Level/getTileEntity(BlockPos, boolean)/if", """
                // Paper end
        """);
        source.replace("after Level/getEntities(Entity, AABB, Predicate<? super Entity>)/list", "before Level/getEntities(Entity, AABB, Predicate<? super Entity>)/return", """
                this.entitySliceManager.getEntities(except, box, list, predicate); // Paper - optimise this call
        """);
        source.replace("before Level/getEntities(EntityTypeTest<Entity, T>, AABB, Predicate<? super T>)/entity", "tail Level/getEntities(EntityTypeTest<Entity, T>, AABB, Predicate<? super T>)/block [3/6]", """
                // Paper start - optimise this call
                if (filter instanceof net.minecraft.world.entity.EntityType) {
                    this.entitySliceManager.getEntities((net.minecraft.world.entity.EntityType)filter, box, list, predicate);
                } else {
                    Predicate<? super T> test = (obj) -> {
                        return filter.tryCast(obj) != null;
                    };
                    predicate = predicate == null ? test : test.and((Predicate)predicate);
                    Class base;
                    if (filter == null || (base = filter.getBaseClass()) == null || base == Entity.class) {
                        this.entitySliceManager.getEntities((Entity) null, box, (List)list, (Predicate)predicate);
                    } else {
                        this.entitySliceManager.getEntities(base, null, box, (List)list, (Predicate)predicate); // Paper - optimise this call
        """);
        source.replace("after Level/getEntities(EntityTypeTest<Entity, T>, AABB, Predicate<? super T>)/if [1/3]", "before Level/getEntities(EntityTypeTest<Entity, T>, AABB, Predicate<? super T>)/return", """
                }
                // Paper end - optimise this call
        """);
        source.insert("head Level/getBlockRandomPos(int, int, int, int)", """
                // Paper start - allow use of mutable pos
                BlockPos.MutableBlockPos ret = new BlockPos.MutableBlockPos();
                this.getRandomBlockPosition(x, y, z, l, ret);
                return ret.immutable();
            }
            public final BlockPos.MutableBlockPos getRandomBlockPosition(int x, int y, int z, int l, BlockPos.MutableBlockPos out) {
                // Paper end
        """);
        source.replace("before Level/getBlockRandomPos(int, int, int, int)/and", "tail Level/getBlockRandomPos(int, int, int, int)", """
                out.set(x + (i1 & 15), y + (i1 >> 16 & l), z + (i1 >> 8 & 15)); // Paper - change to setValues call
                return out; // Paper
        """);
        source.replace("after Level/postGameEventInRadius(Entity, GameEvent, BlockPos, int)/i2", "after Level/postGameEventInRadius(Entity, GameEvent, BlockPos, int)/chunk", """
                        LevelChunk chunk = (LevelChunk) this.getChunkIfLoadedImmediately(l1, i2); // Paper
        """);
    }
}
