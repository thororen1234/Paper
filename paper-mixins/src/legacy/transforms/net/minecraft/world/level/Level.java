package io.papermc.paper.transforms.net.minecraft.world.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Level implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access ResourceLocation", """
        import io.papermc.paper.util.MCUtil;
        """);
        source.replace("after access CraftWorld", "after access SpigotTimings", "");
        source.insert("before access data", """
        import org.bukkit.craftbukkit.block.CraftBlockState;
        """);
        source.replace("after Level/MIN_ENTITY_SPAWN_Y", "before Level/neighborUpdater", """
            public final List<TickingBlockEntity> blockEntityTickers = Lists.newArrayList(); // Paper - public
        """);
        source.replace("before Level/capturedBlockStates", "after Level/new HashMap<>",
        //? if >= 1.20.6 {
            """
            public boolean isBlockPlaceCancelled = false; // Paper - prevent calling cleanup logic when undoing a block place upon a cancelled BlockPlaceEvent
            public Map<BlockPos, org.bukkit.craftbukkit.block.CraftBlockState> capturedBlockStates = new java.util.LinkedHashMap<>(); // Paper
            public Map<BlockPos, BlockEntity> capturedTileEntities = new java.util.LinkedHashMap<>(); // Paper - Retain block place order when capturing blockstates
        """);
        //?} else {
        /*    """
            public Map<BlockPos, org.bukkit.craftbukkit.block.CraftBlockState> capturedBlockStates = new java.util.LinkedHashMap<>(); // Paper
            public Map<BlockPos, BlockEntity> capturedTileEntities = new java.util.LinkedHashMap<>(); // Paper - Retain block place order when capturing blockstates
        """);
        *///?}
        source.insert("before Level/populating", """
            // Paper start
            public int wakeupInactiveRemainingAnimals;
            public int wakeupInactiveRemainingFlying;
            public int wakeupInactiveRemainingMonsters;
            public int wakeupInactiveRemainingVillagers;
            // Paper end
        """);
        source.insert("after Level/spigotConfig", """
            // Paper start - add paper world config
            private final io.papermc.paper.configuration.WorldConfiguration paperConfig;
            public io.papermc.paper.configuration.WorldConfiguration paperConfig() {
                return this.paperConfig;
            }
            // Paper end - add paper world config
        """);
        source.replace("Level/timings", """
            public final com.destroystokyo.paper.antixray.ChunkPacketBlockController chunkPacketBlockController; // Paper - Anti-Xray
            public final co.aikar.timings.WorldTimingsHandler timings; // Paper
        """);
        source.insert("after Level/tileTickPosition",
        //? if >= 1.20.6 {
            """
            public final Map<Explosion.CacheKey, Float> explosionDensityCache = new HashMap<>(); // Paper - Optimize explosions
            public java.util.ArrayDeque<net.minecraft.world.level.block.RedstoneTorchBlock.Toggle> redstoneUpdateInfos; // Paper - Faster redstone torch rapid clock removal; Move from Map in BlockRedstoneTorch to here
        """);
        //?} else {
        /*    """
            public final Map<Explosion.CacheKey, Float> explosionDensityCache = new HashMap<>(); // Paper - Optimize explosions
            public java.util.ArrayDeque<net.minecraft.world.level.block.RedstoneTorchBlock.Toggle> redstoneUpdateInfos; // Paper - Faster redstone torch rapid clock removal; Move from Map in BlockRedstoneTorch to here

            // Paper start - fix and optimise world upgrading
            // copied from below
            public static ResourceKey<DimensionType> getDimensionKey(DimensionType manager) {
                return ((org.bukkit.craftbukkit.CraftServer)org.bukkit.Bukkit.getServer()).getHandle().getServer().registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.DIMENSION_TYPE).getResourceKey(manager).orElseThrow(() -> {
                    return new IllegalStateException("Unregistered dimension type: " + manager);
                });
            }
            // Paper end - fix and optimise world upgrading
        """);
        *///?}
        source.insert("tail Level/getTypeKey()", """
            // Paper start - Use getChunkIfLoadedImmediately
            @Override
            public boolean hasChunk(int chunkX, int chunkZ) {
                return this.getChunkIfLoaded(chunkX, chunkZ) != null;
            }
            // Paper end - Use getChunkIfLoadedImmediately
            // Paper start - per world ticks per spawn
            private int getTicksPerSpawn(SpawnCategory spawnCategory) {
                final int perWorld = this.paperConfig().entities.spawning.ticksPerSpawn.getInt(CraftSpawnCategory.toNMS(spawnCategory));
                if (perWorld >= 0) {
                    return perWorld;
                }
                return this.getCraftServer().getTicksPerSpawns(spawnCategory);
            }
            // Paper end

        """);
        source.replace("before Level/<init>(WritableLevelData, ResourceKey<Level>, RegistryAccess, Holder<DimensionType>, Supplier<ProfilerFiller>, boolean, boolean, long, int, org.bukkit.generator.ChunkGenerator, org.bukkit.generator.BiomeProvider, org.bukkit.World.Environment)", "head Level/<init>(WritableLevelData, ResourceKey<Level>, RegistryAccess, Holder<DimensionType>, Supplier<ProfilerFiller>, boolean, boolean, long, int, org.bukkit.generator.ChunkGenerator, org.bukkit.generator.BiomeProvider, org.bukkit.World.Environment)", """
            protected Level(WritableLevelData worlddatamutable, ResourceKey<Level> resourcekey, RegistryAccess iregistrycustom, Holder<DimensionType> holder, Supplier<ProfilerFiller> supplier, boolean flag, boolean flag1, long i, int j, org.bukkit.generator.ChunkGenerator gen, org.bukkit.generator.BiomeProvider biomeProvider, org.bukkit.World.Environment env, java.util.function.Function<org.spigotmc.SpigotWorldConfig, io.papermc.paper.configuration.WorldConfiguration> paperWorldConfigCreator, java.util.concurrent.Executor executor) { // Paper - create paper world config; Async-Anti-Xray: Pass executor
        """);
        source.insert("after Level/<init>(WritableLevelData, ResourceKey<Level>, RegistryAccess, Holder<DimensionType>, Supplier<ProfilerFiller>, boolean, boolean, long, int, org.bukkit.generator.ChunkGenerator, org.bukkit.generator.BiomeProvider, org.bukkit.World.Environment)/call getLevelName", """
                this.paperConfig = paperWorldConfigCreator.apply(this.spigotConfig); // Paper - create paper world config
        """);
        source.replace("Level/<init>(WritableLevelData, ResourceKey<Level>, RegistryAccess, Holder<DimensionType>, Supplier<ProfilerFiller>, boolean, boolean, long, int, org.bukkit.generator.ChunkGenerator, org.bukkit.generator.BiomeProvider, org.bukkit.World.Environment)/call put", """
                        this.ticksPerSpawnCategory.put(spawnCategory, this.getTicksPerSpawn(spawnCategory)); // Paper
        """);
        source.replace("Level/<init>(WritableLevelData, ResourceKey<Level>, RegistryAccess, Holder<DimensionType>, Supplier<ProfilerFiller>, boolean, boolean, long, int, org.bukkit.generator.ChunkGenerator, org.bukkit.generator.BiomeProvider, org.bukkit.World.Environment)/new SpigotTimings.WorldTimingsHandler",
        //? if >= 1.20.6 {
            """
                this.timings = new co.aikar.timings.WorldTimingsHandler(this); // Paper - code below can generate new world and access timings
        """);
        //?} else {
        /*    """
                this.timings = new co.aikar.timings.WorldTimingsHandler(this); // Paper - code below can generate new world and access timings
                this.keepSpawnInMemory = this.paperConfig().spawn.keepSpawnLoaded; // Paper - Option to keep spawn chunks loaded
        """);
        *///?}
        source.insert("tail Level/<init>(WritableLevelData, ResourceKey<Level>, RegistryAccess, Holder<DimensionType>, Supplier<ProfilerFiller>, boolean, boolean, long, int, org.bukkit.generator.ChunkGenerator, org.bukkit.generator.BiomeProvider, org.bukkit.World.Environment)", """
                this.chunkPacketBlockController = this.paperConfig().anticheat.antiXray.enabled ? new com.destroystokyo.paper.antixray.ChunkPacketBlockControllerAntiXray(this, executor) : com.destroystokyo.paper.antixray.ChunkPacketBlockController.NO_OPERATION_INSTANCE; // Paper - Anti-Xray
                // Paper start - optimise collisions
                this.minSection = io.papermc.paper.util.WorldUtil.getMinSection(this);
                this.maxSection = io.papermc.paper.util.WorldUtil.getMaxSection(this);
                // Paper end - optimise collisions
        """);
        source.insert("before Level/isClientSide()", """
            // Paper start - Cancel hit for vanished players
            // ret true if no collision
            public final boolean checkEntityCollision(BlockState data, Entity source, net.minecraft.world.phys.shapes.CollisionContext voxelshapedcollision,
                                                      BlockPos position, boolean checkCanSee) {
                // Copied from IWorldReader#a(IBlockData, BlockPosition, VoxelShapeCollision) & EntityAccess#a(Entity, VoxelShape)
                net.minecraft.world.phys.shapes.VoxelShape voxelshape = data.getCollisionShape(this, position, voxelshapedcollision);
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

                    if (net.minecraft.world.phys.shapes.Shapes.joinIsNotEmpty(voxelshape, net.minecraft.world.phys.shapes.Shapes.create(entity.getBoundingBox()), net.minecraft.world.phys.shapes.BooleanOp.AND)) {
                        return false;
                    }
                }

                return true;
            }
            // Paper end - Cancel hit for vanished players
            // Paper start - optimise collisions
            public final int minSection;
            public final int maxSection;

            @Override
            public final boolean isUnobstructed(final Entity entity) {
                final AABB boundingBox = entity.getBoundingBox();
                if (io.papermc.paper.util.CollisionUtil.isEmpty(boundingBox)) {
                    return false;
                }

                final List<Entity> entities = this.getEntities(
                        entity,
                        boundingBox.inflate(-io.papermc.paper.util.CollisionUtil.COLLISION_EPSILON, -io.papermc.paper.util.CollisionUtil.COLLISION_EPSILON, -io.papermc.paper.util.CollisionUtil.COLLISION_EPSILON),
                        null
                );

                for (int i = 0, len = entities.size(); i < len; ++i) {
                    final Entity otherEntity = entities.get(i);

                    if (otherEntity.isSpectator() || otherEntity.isRemoved() || !otherEntity.blocksBuilding || otherEntity.isPassengerOfSameVehicle(entity)) {
                        continue;
                    }

                    return false;
                }

                return true;
            }

            private static net.minecraft.world.phys.BlockHitResult miss(final ClipContext clipContext) {
                final Vec3 to = clipContext.getTo();
                final Vec3 from = clipContext.getFrom();

                return net.minecraft.world.phys.BlockHitResult.miss(to, Direction.getNearest(from.x - to.x, from.y - to.y, from.z - to.z), BlockPos.containing(to.x, to.y, to.z));
            }

            private static final FluidState AIR_FLUIDSTATE = Fluids.EMPTY.defaultFluidState();

            private static net.minecraft.world.phys.BlockHitResult fastClip(final Vec3 from, final Vec3 to, final Level level,
                                                                            final ClipContext clipContext) {
                final double adjX = io.papermc.paper.util.CollisionUtil.COLLISION_EPSILON * (from.x - to.x);
                final double adjY = io.papermc.paper.util.CollisionUtil.COLLISION_EPSILON * (from.y - to.y);
                final double adjZ = io.papermc.paper.util.CollisionUtil.COLLISION_EPSILON * (from.z - to.z);

                if (adjX == 0.0 && adjY == 0.0 && adjZ == 0.0) {
                    return miss(clipContext);
                }

                final double toXAdj = to.x - adjX;
                final double toYAdj = to.y - adjY;
                final double toZAdj = to.z - adjZ;
                final double fromXAdj = from.x + adjX;
                final double fromYAdj = from.y + adjY;
                final double fromZAdj = from.z + adjZ;

                int currX = Mth.floor(fromXAdj);
                int currY = Mth.floor(fromYAdj);
                int currZ = Mth.floor(fromZAdj);

                final BlockPos.MutableBlockPos currPos = new BlockPos.MutableBlockPos();

                final double diffX = toXAdj - fromXAdj;
                final double diffY = toYAdj - fromYAdj;
                final double diffZ = toZAdj - fromZAdj;

                final double dxDouble = Math.signum(diffX);
                final double dyDouble = Math.signum(diffY);
                final double dzDouble = Math.signum(diffZ);

                final int dx = (int)dxDouble;
                final int dy = (int)dyDouble;
                final int dz = (int)dzDouble;

                final double normalizedDiffX = diffX == 0.0 ? Double.MAX_VALUE : dxDouble / diffX;
                final double normalizedDiffY = diffY == 0.0 ? Double.MAX_VALUE : dyDouble / diffY;
                final double normalizedDiffZ = diffZ == 0.0 ? Double.MAX_VALUE : dzDouble / diffZ;

                double normalizedCurrX = normalizedDiffX * (diffX > 0.0 ? (1.0 - Mth.frac(fromXAdj)) : Mth.frac(fromXAdj));
                double normalizedCurrY = normalizedDiffY * (diffY > 0.0 ? (1.0 - Mth.frac(fromYAdj)) : Mth.frac(fromYAdj));
                double normalizedCurrZ = normalizedDiffZ * (diffZ > 0.0 ? (1.0 - Mth.frac(fromZAdj)) : Mth.frac(fromZAdj));

                net.minecraft.world.level.chunk.LevelChunkSection[] lastChunk = null;
                net.minecraft.world.level.chunk.PalettedContainer<BlockState> lastSection = null;
                int lastChunkX = Integer.MIN_VALUE;
                int lastChunkY = Integer.MIN_VALUE;
                int lastChunkZ = Integer.MIN_VALUE;

                final int minSection = level.minSection;
                final net.minecraft.server.level.ServerChunkCache chunkProvider = (net.minecraft.server.level.ServerChunkCache)level.getChunkSource();

                for (;;) {
                    currPos.set(currX, currY, currZ);

                    final int newChunkX = currX >> 4;
                    final int newChunkY = currY >> 4;
                    final int newChunkZ = currZ >> 4;

                    final int chunkDiff = ((newChunkX ^ lastChunkX) | (newChunkZ ^ lastChunkZ));
                    final int chunkYDiff = newChunkY ^ lastChunkY;

                    if ((chunkDiff | chunkYDiff) != 0) {
                        if (chunkDiff != 0) {
                            LevelChunk chunk = chunkProvider.getChunkAtIfLoadedImmediately(newChunkX, newChunkZ);
                            lastChunk = chunk == null ? null : chunk.getSections(); // diff: don't load chunks for this
                        }
                        final int sectionY = newChunkY - minSection;
                        lastSection = lastChunk != null && sectionY >= 0 && sectionY < lastChunk.length ? lastChunk[sectionY].states : null;

                        lastChunkX = newChunkX;
                        lastChunkY = newChunkY;
                        lastChunkZ = newChunkZ;
                    }

                    final BlockState blockState;
                    if (lastSection != null && !(blockState = lastSection.get((currX & 15) | ((currZ & 15) << 4) | ((currY & 15) << (4+4)))).isAir()) {
                        final net.minecraft.world.phys.shapes.VoxelShape blockCollision = clipContext.getBlockShape(blockState, level, currPos);

                        final net.minecraft.world.phys.BlockHitResult blockHit = blockCollision.isEmpty() ? null : level.clipWithInteractionOverride(from, to, currPos, blockCollision, blockState);

                        final net.minecraft.world.phys.shapes.VoxelShape fluidCollision;
                        final FluidState fluidState;
                        if (clipContext.fluid != ClipContext.Fluid.NONE && (fluidState = blockState.getFluidState()) != AIR_FLUIDSTATE) {
                            fluidCollision = clipContext.getFluidShape(fluidState, level, currPos);

                            final net.minecraft.world.phys.BlockHitResult fluidHit = fluidCollision.clip(from, to, currPos);

                            if (fluidHit != null) {
                                if (blockHit == null) {
                                    return fluidHit;
                                }

                                return from.distanceToSqr(blockHit.getLocation()) <= from.distanceToSqr(fluidHit.getLocation()) ? blockHit : fluidHit;
                            }
                        }

                        if (blockHit != null) {
                            return blockHit;
                        }
                    } // else: usually fall here

                    if (normalizedCurrX > 1.0 && normalizedCurrY > 1.0 && normalizedCurrZ > 1.0) {
                        return miss(clipContext);
                    }

                    // inc the smallest normalized coordinate

                    if (normalizedCurrX < normalizedCurrY) {
                        if (normalizedCurrX < normalizedCurrZ) {
                            currX += dx;
                            normalizedCurrX += normalizedDiffX;
                        } else {
                            // x < y && x >= z <--> z < y && z <= x
                            currZ += dz;
                            normalizedCurrZ += normalizedDiffZ;
                        }
                    } else if (normalizedCurrY < normalizedCurrZ) {
                        // y <= x && y < z
                        currY += dy;
                        normalizedCurrY += normalizedDiffY;
                    } else {
                        // y <= x && z <= y <--> z <= y && z <= x
                        currZ += dz;
                        normalizedCurrZ += normalizedDiffZ;
                    }
                }
            }

            @Override
            public final net.minecraft.world.phys.BlockHitResult clip(final ClipContext clipContext) {
                // can only do this in this class, as not everything that implements BlockGetter can retrieve chunks
                return fastClip(clipContext.getFrom(), clipContext.getTo(), this, clipContext);
            }

            @Override
            public final boolean noCollision(final Entity entity, final AABB box, final boolean loadChunks) {
                int flags = io.papermc.paper.util.CollisionUtil.COLLISION_FLAG_CHECK_ONLY;
                if (entity != null) {
                    flags |= io.papermc.paper.util.CollisionUtil.COLLISION_FLAG_CHECK_BORDER;
                }
                if (loadChunks) {
                    flags |= io.papermc.paper.util.CollisionUtil.COLLISION_FLAG_LOAD_CHUNKS;
                }
                if (io.papermc.paper.util.CollisionUtil.getCollisionsForBlocksOrWorldBorder(this, entity, box, null, null, flags, null)) {
                    return false;
                }

                return !io.papermc.paper.util.CollisionUtil.getEntityHardCollisions(this, entity, box, null, flags, null);
            }

            @Override
            public final boolean collidesWithSuffocatingBlock(final Entity entity, final AABB box) {
                return io.papermc.paper.util.CollisionUtil.getCollisionsForBlocksOrWorldBorder(this, entity, box, null, null,
                    io.papermc.paper.util.CollisionUtil.COLLISION_FLAG_CHECK_ONLY,
                    (final BlockState state, final BlockPos pos) -> {
                        return state.isSuffocating(Level.this, pos);
                    }
                );
            }

            private static net.minecraft.world.phys.shapes.VoxelShape inflateAABBToVoxel(final AABB aabb, final double x, final double y, final double z) {
                return net.minecraft.world.phys.shapes.Shapes.create(
                        aabb.minX - x,
                        aabb.minY - y,
                        aabb.minZ - z,

                        aabb.maxX + x,
                        aabb.maxY + y,
                        aabb.maxZ + z
                );
            }

            @Override
            public final java.util.Optional<Vec3> findFreePosition(final Entity entity, final net.minecraft.world.phys.shapes.VoxelShape boundsShape, final Vec3 fromPosition,
                                                                   final double rangeX, final double rangeY, final double rangeZ) {
                if (boundsShape.isEmpty()) {
                    return java.util.Optional.empty();
                }

                final double expandByX = rangeX * 0.5;
                final double expandByY = rangeY * 0.5;
                final double expandByZ = rangeZ * 0.5;

                // note: it is useless to look at shapes outside of range / 2.0
                final AABB collectionVolume = boundsShape.bounds().inflate(expandByX, expandByY, expandByZ);

                final List<AABB> aabbs = new java.util.ArrayList<>();
                final List<net.minecraft.world.phys.shapes.VoxelShape> voxels = new java.util.ArrayList<>();

                io.papermc.paper.util.CollisionUtil.getCollisionsForBlocksOrWorldBorder(
                        this, entity, collectionVolume, voxels, aabbs,
                        io.papermc.paper.util.CollisionUtil.COLLISION_FLAG_CHECK_BORDER,
                        null
                );

                // push voxels into aabbs
                for (int i = 0, len = voxels.size(); i < len; ++i) {
                    aabbs.addAll(voxels.get(i).toAabbs());
                }

                // expand AABBs
                final net.minecraft.world.phys.shapes.VoxelShape first = aabbs.isEmpty() ? net.minecraft.world.phys.shapes.Shapes.empty() : inflateAABBToVoxel(aabbs.get(0), expandByX, expandByY, expandByZ);
                final net.minecraft.world.phys.shapes.VoxelShape[] rest = new net.minecraft.world.phys.shapes.VoxelShape[Math.max(0, aabbs.size() - 1)];

                for (int i = 1, len = aabbs.size(); i < len; ++i) {
                    rest[i - 1] = inflateAABBToVoxel(aabbs.get(i), expandByX, expandByY, expandByZ);
                }

                // use optimized implementation of ORing the shapes together
                final net.minecraft.world.phys.shapes.VoxelShape joined = net.minecraft.world.phys.shapes.Shapes.or(first, rest);

                // find free space
                // can use unoptimized join here (instead of join()), as closestPointTo uses toAabbs()
                final net.minecraft.world.phys.shapes.VoxelShape freeSpace = net.minecraft.world.phys.shapes.Shapes.joinUnoptimized(
                    boundsShape, joined, net.minecraft.world.phys.shapes.BooleanOp.ONLY_FIRST
                );

                return freeSpace.closestPointTo(fromPosition);
            }

            @Override
            public final java.util.Optional<BlockPos> findSupportingBlock(final Entity entity, final AABB aabb) {
                final int minBlockX = Mth.floor(aabb.minX - io.papermc.paper.util.CollisionUtil.COLLISION_EPSILON) - 1;
                final int maxBlockX = Mth.floor(aabb.maxX + io.papermc.paper.util.CollisionUtil.COLLISION_EPSILON) + 1;

                final int minBlockY = Mth.floor(aabb.minY - io.papermc.paper.util.CollisionUtil.COLLISION_EPSILON) - 1;
                final int maxBlockY = Mth.floor(aabb.maxY + io.papermc.paper.util.CollisionUtil.COLLISION_EPSILON) + 1;

                final int minBlockZ = Mth.floor(aabb.minZ - io.papermc.paper.util.CollisionUtil.COLLISION_EPSILON) - 1;
                final int maxBlockZ = Mth.floor(aabb.maxZ + io.papermc.paper.util.CollisionUtil.COLLISION_EPSILON) + 1;

                io.papermc.paper.util.CollisionUtil.LazyEntityCollisionContext collisionContext = null;

                final BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
                BlockPos selected = null;
                double selectedDistance = Double.MAX_VALUE;

                final Vec3 entityPos = entity.position();

                LevelChunk lastChunk = null;
                int lastChunkX = Integer.MIN_VALUE;
                int lastChunkZ = Integer.MIN_VALUE;

                final net.minecraft.server.level.ServerChunkCache chunkProvider = (net.minecraft.server.level.ServerChunkCache)this.getChunkSource();

                for (int currZ = minBlockZ; currZ <= maxBlockZ; ++currZ) {
                    pos.setZ(currZ);
                    for (int currX = minBlockX; currX <= maxBlockX; ++currX) {
                        pos.setX(currX);

                        final int newChunkX = currX >> 4;
                        final int newChunkZ = currZ >> 4;

                        final int chunkDiff = ((newChunkX ^ lastChunkX) | (newChunkZ ^ lastChunkZ));

                        if (chunkDiff != 0) {
                            lastChunk = chunkProvider.getChunkAtIfLoadedImmediately(newChunkX, newChunkZ);
                        }

                        if (lastChunk == null) {
                            continue;
                        }
                        for (int currY = minBlockY; currY <= maxBlockY; ++currY) {
                            int edgeCount = ((currX == minBlockX || currX == maxBlockX) ? 1 : 0) +
                                    ((currY == minBlockY || currY == maxBlockY) ? 1 : 0) +
                                    ((currZ == minBlockZ || currZ == maxBlockZ) ? 1 : 0);
                            if (edgeCount == 3) {
                                continue;
                            }

                            pos.setY(currY);

                            final double distance = pos.distToCenterSqr(entityPos);
                            if (distance > selectedDistance || (distance == selectedDistance && selected.compareTo(pos) >= 0)) {
                                continue;
                            }

                            final BlockState state = lastChunk.getBlockState(currX, currY, currZ);
                            if (state.emptyCollisionShape()) {
                                continue;
                            }

                            if ((edgeCount != 1 || state.hasLargeCollisionShape()) && (edgeCount != 2 || state.getBlock() == Blocks.MOVING_PISTON)) {
                                if (collisionContext == null) {
                                    collisionContext = new io.papermc.paper.util.CollisionUtil.LazyEntityCollisionContext(entity);
                                }
                                final net.minecraft.world.phys.shapes.VoxelShape blockCollision = state.getCollisionShape(lastChunk, pos, collisionContext);
                                if (blockCollision.isEmpty()) {
                                    continue;
                                }

                                // avoid VoxelShape#move by shifting the entity collision shape instead
                                final AABB shiftedAABB = aabb.move(-(double)currX, -(double)currY, -(double)currZ);

                                final AABB singleAABB = blockCollision.getSingleAABBRepresentation();
                                if (singleAABB != null) {
                                    if (!io.papermc.paper.util.CollisionUtil.voxelShapeIntersect(singleAABB, shiftedAABB)) {
                                        continue;
                                    }

                                    selected = pos.immutable();
                                    selectedDistance = distance;
                                    continue;
                                }

                                if (!io.papermc.paper.util.CollisionUtil.voxelShapeIntersectNoEmpty(blockCollision, shiftedAABB)) {
                                    continue;
                                }

                                selected = pos.immutable();
                                selectedDistance = distance;
                                continue;
                            }
                        }
                    }
                }

                return java.util.Optional.ofNullable(selected);
            }
            // Paper end - optimise collisions
        """);
        source.insert("before Level/isInWorldBounds(BlockPos)", """
            // Paper start - Broken down method of raytracing for EntityLiving#hasLineOfSight, replaces BlockGetter#clip(CollisionContext)
            public net.minecraft.world.phys.BlockHitResult.Type clipDirect(Vec3 start, Vec3 end, net.minecraft.world.phys.shapes.CollisionContext context) {
                // most of this code comes from BlockGetter#clip(CollisionContext, BiFunction, Function), but removes the needless functions
                if (start.equals(end)) {
                    return net.minecraft.world.phys.BlockHitResult.Type.MISS;
                }

                final double endX = Mth.lerp(-1.0E-7D, end.x, start.x);
                final double endY = Mth.lerp(-1.0E-7D, end.y, start.y);
                final double endZ = Mth.lerp(-1.0E-7D, end.z, start.z);

                final double startX = Mth.lerp(-1.0E-7D, start.x, end.x);
                final double startY = Mth.lerp(-1.0E-7D, start.y, end.y);
                final double startZ = Mth.lerp(-1.0E-7D, start.z, end.z);

                int currentX = Mth.floor(startX);
                int currentY = Mth.floor(startY);
                int currentZ = Mth.floor(startZ);

                final BlockPos.MutableBlockPos currentBlock = new BlockPos.MutableBlockPos(currentX, currentY, currentZ);

                LevelChunk chunk = this.getChunkIfLoaded(currentBlock);
                if (chunk == null) {
                    return net.minecraft.world.phys.BlockHitResult.Type.MISS;
                }

                final net.minecraft.world.phys.BlockHitResult.Type initialCheck = this.clipDirect(start, end, currentBlock, chunk.getBlockState(currentBlock), context);
                if (initialCheck != null) {
                    return initialCheck;
                }

                final double diffX = endX - startX;
                final double diffY = endY - startY;
                final double diffZ = endZ - startZ;

                final int xDirection = Mth.sign(diffX);
                final int yDirection = Mth.sign(diffY);
                final int zDirection = Mth.sign(diffZ);

                final double normalizedX = xDirection == 0 ? Double.MAX_VALUE : (double) xDirection / diffX;
                final double normalizedY = yDirection == 0 ? Double.MAX_VALUE : (double) yDirection / diffY;
                final double normalizedZ = zDirection == 0 ? Double.MAX_VALUE : (double) zDirection / diffZ;

                double normalizedXDirection = normalizedX * (xDirection > 0 ? 1.0D - Mth.frac(startX) : Mth.frac(startX));
                double normalizedYDirection = normalizedY * (yDirection > 0 ? 1.0D - Mth.frac(startY) : Mth.frac(startY));
                double normalizedZDirection = normalizedZ * (zDirection > 0 ? 1.0D - Mth.frac(startZ) : Mth.frac(startZ));

                net.minecraft.world.phys.BlockHitResult.Type result;

                do {
                    if (normalizedXDirection > 1.0D && normalizedYDirection > 1.0D && normalizedZDirection > 1.0D) {
                        return net.minecraft.world.phys.BlockHitResult.Type.MISS;
                    }

                    if (normalizedXDirection < normalizedYDirection) {
                        if (normalizedXDirection < normalizedZDirection) {
                            currentX += xDirection;
                            normalizedXDirection += normalizedX;
                        } else {
                            currentZ += zDirection;
                            normalizedZDirection += normalizedZ;
                        }
                    } else if (normalizedYDirection < normalizedZDirection) {
                        currentY += yDirection;
                        normalizedYDirection += normalizedY;
                    } else {
                        currentZ += zDirection;
                        normalizedZDirection += normalizedZ;
                    }

                    currentBlock.set(currentX, currentY, currentZ);
                    if (chunk.getPos().x != currentBlock.getX() >> 4 || chunk.getPos().z != currentBlock.getZ() >> 4) {
                        chunk = this.getChunkIfLoaded(currentBlock);
                        if (chunk == null) {
                            return net.minecraft.world.phys.BlockHitResult.Type.MISS;
                        }
                    }
                    result = this.clipDirect(start, end, currentBlock, chunk.getBlockState(currentBlock), context);
                } while (result == null);

                return result;
            }
            // Paper end

        """);
        source.replace("head Level/isInWorldBounds(BlockPos)", "tail Level/isInWorldBounds(BlockPos)", """
                return pos.isInsideBuildHeightAndWorldBoundsHorizontal(this); // Paper - use better/optimized check
        """);
        source.replace("head Level/isInWorldBoundsHorizontal(BlockPos)", "tail Level/isInWorldBoundsHorizontal(BlockPos)", """
                return pos.getX() >= -30000000 && pos.getZ() >= -30000000 && pos.getX() < 30000000 && pos.getZ() < 30000000; // Diff on change warnUnsafeChunk()
        """);
        source.replace("before Level/getChunkAt(BlockPos)", "head Level/getChunkAt(BlockPos)", """
            public final LevelChunk getChunkAt(BlockPos pos) { // Paper - help inline
        """);
        source.replace("head Level/getChunk(int, int)", "tail Level/getChunk(int, int)", """
            public final LevelChunk getChunk(int chunkX, int chunkZ) { // Paper - final to help inline
                // Paper start - Perf: make sure loaded chunks get the inlined variant of this function
                net.minecraft.server.level.ServerChunkCache cps = ((ServerLevel)this).getChunkSource();
                if (cps.mainThread == Thread.currentThread()) {
                    LevelChunk ifLoaded = cps.getChunkAtIfLoadedMainThread(chunkX, chunkZ);
                    if (ifLoaded != null) {
                        return ifLoaded;
                    }
                }
                // Paper end - Perf: make sure loaded chunks get the inlined variant of this function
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
            @Nullable
            public final BlockState getBlockStateIfLoaded(BlockPos pos) {
                // CraftBukkit start - tree generation
                if (this.captureTreeGeneration) {
                    CraftBlockState previous = this.capturedBlockStates.get(pos);
                    if (previous != null) {
                        return previous.getHandle();
                    }
                }
                // CraftBukkit end
                if (this.isOutsideBuildHeight(pos)) {
                    return Blocks.VOID_AIR.defaultBlockState();
                } else {
                    ChunkAccess chunk = this.getChunkIfLoadedImmediately(pos.getX() >> 4, pos.getZ() >> 4);

                    return chunk == null ? null : chunk.getBlockState(pos);
                }
            }

            @Override
            public final FluidState getFluidIfLoaded(BlockPos blockposition) {
                ChunkAccess chunk = this.getChunkIfLoadedImmediately(blockposition.getX() >> 4, blockposition.getZ() >> 4);

                return chunk == null ? null : chunk.getFluidState(blockposition);
            }

            @Override
            public final boolean hasChunkAt(BlockPos pos) {
                return getChunkIfLoaded(pos.getX() >> 4, pos.getZ() >> 4) != null; // Paper - Perf: Optimize Level.hasChunkAt(BlockPosition)Z
            }

            public final boolean isLoadedAndInBounds(BlockPos blockposition) { // Paper - final for inline
                return getWorldBorder().isWithinBounds(blockposition) && getChunkIfLoadedImmediately(blockposition.getX() >> 4, blockposition.getZ() >> 4) != null;
            }

            public @Nullable LevelChunk getChunkIfLoaded(int x, int z) { // Overridden in WorldServer for ABI compat which has final
                return ((ServerLevel) this).getChunkSource().getChunkAtIfLoadedImmediately(x, z);
            }
            public final @Nullable LevelChunk getChunkIfLoaded(BlockPos blockposition) {
                return ((ServerLevel) this).getChunkSource().getChunkAtIfLoadedImmediately(blockposition.getX() >> 4, blockposition.getZ() >> 4);
            }

            //  reduces need to do isLoaded before getType
            public final @Nullable BlockState getBlockStateIfLoadedAndInBounds(BlockPos blockposition) {
                return getWorldBorder().isWithinBounds(blockposition) ? getBlockStateIfLoaded(blockposition) : null;
            }

            @Override
            public final ChunkAccess getChunk(int chunkX, int chunkZ, ChunkStatus leastStatus, boolean create) { // Paper - final for inline
                // Paper end
        """);
        source.replace("head Level/setBlock(BlockPos, BlockState, int)", "after Level/setBlock(BlockPos, BlockState, int)/pos", """
            public final boolean setBlock(BlockPos pos, BlockState state, int flags) { // Paper - final for inline
        """);
        source.replace("Level/setBlock(BlockPos, BlockState, int, int)/call get", """
                    // Paper start - Protect Bedrock and End Portal/Frames from being destroyed
                    BlockState type = getBlockState(pos);
                    if (!type.isDestroyable()) return false;
                    // Paper end - Protect Bedrock and End Portal/Frames from being destroyed
                    CraftBlockState blockstate = this.capturedBlockStates.get(pos);
        """);
        source.replace("after Level/setBlock(BlockPos, BlockState, int, int)/call containsKey", "before Level/setBlock(BlockPos, BlockState, int, int)/call put [2/2]", """
                        CraftBlockState blockstate = (CraftBlockState) world.getBlockAt(pos.getX(), pos.getY(), pos.getZ()).getState(); // Paper - use CB getState to get a suitable snapshot
                        blockstate.setFlag(flags); // Paper - set flag
        """);
        source.insert("after Level/setBlock(BlockPos, BlockState, int, int)/and", """
                    this.chunkPacketBlockController.onBlockChange(this, pos, state, iblockdata1, flags, maxUpdateDepth); // Paper - Anti-Xray
        """);
        source.insert("after Level/notifyAndUpdatePhysics(BlockPos, LevelChunk, BlockState, BlockState, BlockState, int, int)/call sendBlockUpdated", """
                        // Paper start - per player view distance - allow block updates for non-ticking chunks in player view distance
                        // if copied from above
                    } else if ((i & 2) != 0 && (!this.isClientSide || (i & 4) == 0)) { // Paper - replace old player chunk management
                        ((ServerLevel)this).getChunkSource().blockChanged(blockposition);
                        // Paper end - per player view distance
        """);
        source.replace("after Level/notifyAndUpdatePhysics(BlockPos, LevelChunk, BlockState, BlockState, BlockState, int, int)/world", "before Level/notifyAndUpdatePhysics(BlockPos, LevelChunk, BlockState, BlockState, BlockState, int, int)/event", """
                        boolean cancelledUpdates = false; // Paper - Fix block place logic
                        if (world != null && ((ServerLevel)this).hasPhysicsEvent) { // Paper - BlockPhysicsEvent
        """);
        source.replace("before Level/notifyAndUpdatePhysics(BlockPos, LevelChunk, BlockState, BlockState, BlockState, int, int)/call isCancelled", "after Level/notifyAndUpdatePhysics(BlockPos, LevelChunk, BlockState, BlockState, BlockState, int, int)/if [8/9]", """
                            cancelledUpdates = event.isCancelled(); // Paper - Fix block place logic
        """);
        source.insert("before Level/notifyAndUpdatePhysics(BlockPos, LevelChunk, BlockState, BlockState, BlockState, int, int)/call updateNeighbourShapes", """
                        if (!cancelledUpdates) { // Paper - Fix block place logic
        """);
        source.insert("tail Level/notifyAndUpdatePhysics(BlockPos, LevelChunk, BlockState, BlockState, BlockState, int, int)/block [7/10]", """
                        } // Paper - Fix block place logic
        """);
        source.insert("after Level/destroyBlock(BlockPos, boolean, Entity, int)/fluid", """
                    // Paper start - BlockDestroyEvent; while the above setAir method is named same and looks very similar
                    // they are NOT used with same intent and the above should not fire this event. The above method is more of a BlockSetToAirEvent,
                    // it doesn't imply destruction of a block that plays a sound effect / drops an item.
                    boolean playEffect = true;
                    BlockState effectType = iblockdata;
                    int xp = iblockdata.getBlock().getExpDrop(iblockdata, (ServerLevel) this, pos, ItemStack.EMPTY, true);
                    if (com.destroystokyo.paper.event.block.BlockDestroyEvent.getHandlerList().getRegisteredListeners().length > 0) {
                        com.destroystokyo.paper.event.block.BlockDestroyEvent event = new com.destroystokyo.paper.event.block.BlockDestroyEvent(org.bukkit.craftbukkit.block.CraftBlock.at(this, pos), fluid.createLegacyBlock().createCraftBlockData(), effectType.createCraftBlockData(), xp, drop);
                        if (!event.callEvent()) {
                            return false;
                        }
                        effectType = ((CraftBlockData) event.getEffectBlock()).getState();
                        playEffect = event.playEffect();
                        drop = event.willDrop();
                        xp = event.getExpToDrop();
                    }
                    // Paper end - BlockDestroyEvent
        """);
        source.replace("before Level/destroyBlock(BlockPos, boolean, Entity, int)/instance_of", "after Level/destroyBlock(BlockPos, boolean, Entity, int)/call getId", """
                    if (playEffect && !(effectType.getBlock() instanceof BaseFireBlock)) { // Paper - BlockDestroyEvent
                        this.levelEvent(2001, pos, Block.getId(effectType)); // Paper - BlockDestroyEvent
        """);
        source.replace("Level/destroyBlock(BlockPos, boolean, Entity, int)/call dropResources", """
                        Block.dropResources(iblockdata, this, pos, tileentity, breakingEntity, ItemStack.EMPTY, false); // Paper - Properly handle xp dropping
                        iblockdata.getBlock().popExperience((ServerLevel) this, pos, xp, breakingEntity); // Paper - Properly handle xp dropping; custom amount
        """);
        source.replace("Level/getBlockState(BlockPos)/previous", """
                    CraftBlockState previous = this.capturedBlockStates.get(pos); // Paper
        """);
        source.replace("Level/getBlockState(BlockPos)/chunk", """
                    ChunkAccess chunk = this.getChunk(pos.getX() >> 4, pos.getZ() >> 4, ChunkStatus.FULL, true); // Paper - manually inline to reduce hops and avoid unnecessary null check to reduce total byte code size, this should never return null and if it does we will see it the next line but the real stack trace will matter in the chunk engine
        """);
        source.replace("before Level/tickBlockEntities()/for_loop", "after Level/tickBlockEntities()/postfix_increment", """
                var toRemove = new it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet<TickingBlockEntity>(); // Paper - Fix MC-117075; use removeAll
                toRemove.add(null); // Paper - Fix MC-117075
                for (tileTickPosition = 0; tileTickPosition < this.blockEntityTickers.size(); tileTickPosition++) { // Paper - Disable tick limiters
        """);
        source.replace("Level/tickBlockEntities()/call remove", """
                        toRemove.add(tickingblockentity); // Paper - Fix MC-117075; use removeAll
        """);
        source.insert("after Level/tickBlockEntities()/call tick", """
                        // Paper start - execute chunk tasks during tick
                        if ((this.tileTickPosition & 7) == 0) {
                            MinecraftServer.getServer().executeMidTickTasks();
                        }
                        // Paper end - execute chunk tasks during tick
        """);
        source.insert("after Level/tickBlockEntities()/for_loop", """
                this.blockEntityTickers.removeAll(toRemove); // Paper - Fix MC-117075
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
                    // Paper start - Prevent block entity and entity crashes
                    final String msg = String.format("Entity threw exception at %s:%s,%s,%s", entity.level().getWorld().getName(), entity.getX(), entity.getY(), entity.getZ());
                    MinecraftServer.LOGGER.error(msg, throwable);
                    getCraftServer().getPluginManager().callEvent(new com.destroystokyo.paper.event.server.ServerExceptionEvent(new com.destroystokyo.paper.exception.ServerInternalException(msg, throwable))); // Paper - ServerExceptionEvent
                    entity.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.DISCARD);
                    // Paper end - Prevent block entity and entity crashes
        """);
        source.insert("after Level/guardEntityTick(Consumer<T>, T)", """
            // Paper start - Option to prevent armor stands from doing entity lookups
            @Override
            public boolean noCollision(@Nullable Entity entity, AABB box) {
                if (entity instanceof net.minecraft.world.entity.decoration.ArmorStand && !entity.level().paperConfig().entities.armorStands.doCollisionEntityLookups) return false;
                // Paper start - optimise collisions
                int flags = io.papermc.paper.util.CollisionUtil.COLLISION_FLAG_CHECK_ONLY;
                if (entity != null) {
                    flags |= io.papermc.paper.util.CollisionUtil.COLLISION_FLAG_CHECK_BORDER;
                }
                if (io.papermc.paper.util.CollisionUtil.getCollisionsForBlocksOrWorldBorder(this, entity, box, null, null, flags, null)) {
                    return false;
                }

                return !io.papermc.paper.util.CollisionUtil.getEntityHardCollisions(this, entity, box, null, flags, null);
                // Paper end - optimise collisions
            }
            // Paper end - Option to prevent armor stands from doing entity lookups
        """);
        source.replace("before Level/getBlockEntity(BlockPos, boolean)/if", "after Level/getBlockEntity(BlockPos, boolean)/call get", """
                // Paper start - Perf: Optimize capturedTileEntities lookup
                net.minecraft.world.level.block.entity.BlockEntity blockEntity;
                if (!this.capturedTileEntities.isEmpty() && (blockEntity = this.capturedTileEntities.get(blockposition)) != null) {
                    return blockEntity;
        """);
        source.insert("after Level/getBlockEntity(BlockPos, boolean)/if", """
                // Paper end - Perf: Optimize capturedTileEntities lookup
        """);
        source.replace("before Level/getBlockEntity(BlockPos, boolean)/null_literal", "tail Level/getBlockEntity(BlockPos, boolean)", """
                return this.isOutsideBuildHeight(blockposition) ? null : (!this.isClientSide && !io.papermc.paper.util.TickThread.isTickThread() ? null : this.getChunkAt(blockposition).getBlockEntity(blockposition, LevelChunk.EntityCreationType.IMMEDIATE)); // Paper - rewrite chunk system
        """);
        source.replace("after Level/getEntities(Entity, AABB, Predicate<? super Entity>)/list", "before Level/getEntities(Entity, AABB, Predicate<? super Entity>)/return", """
                ((ServerLevel)this).getEntityLookup().getEntities(except, box, list, predicate); // Paper - optimise this call
        """);
        source.replace("before Level/getEntities(EntityTypeTest<Entity, T>, AABB, Predicate<? super T>, List<? super T>, int)/entity", "after Level/getEntities(EntityTypeTest<Entity, T>, AABB, Predicate<? super T>, List<? super T>, int)/if [2/5]", """
                // Paper start - optimise this call
                //TODO use limit
                if (filter instanceof net.minecraft.world.entity.EntityType entityTypeTest) {
                    ((ServerLevel) this).getEntityLookup().getEntities(entityTypeTest, box, result, predicate);
                } else {
                    Predicate<? super T> test = (obj) -> {
                        return filter.tryCast(obj) != null;
                    };
                    predicate = predicate == null ? test : test.and((Predicate) predicate);
                    Class base;
                    if (filter == null || (base = filter.getBaseClass()) == null || base == Entity.class) {
                        ((ServerLevel) this).getEntityLookup().getEntities((Entity) null, box, (List) result, (Predicate)predicate);
                    } else {
                        ((ServerLevel) this).getEntityLookup().getEntities(base, null, box, (List) result, (Predicate)predicate); // Paper - optimise this call
        """);
        source.replace("after Level/getEntities(EntityTypeTest<Entity, T>, AABB, Predicate<? super T>, List<? super T>, int)/if [1/5]", "tail Level/getEntities(EntityTypeTest<Entity, T>, AABB, Predicate<? super T>, List<? super T>, int)", """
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
        source.insert("tail Level", """
            // Paper start - respect global sound events gamerule
            public List<net.minecraft.server.level.ServerPlayer> getPlayersForGlobalSoundGamerule() {
                return this.getGameRules().getBoolean(GameRules.RULE_GLOBAL_SOUND_EVENTS) ? ((ServerLevel) this).getServer().getPlayerList().players : ((ServerLevel) this).players();
            }

            public double getGlobalSoundRangeSquared(java.util.function.Function<org.spigotmc.SpigotWorldConfig, Integer> rangeFunction) {
                final double range = rangeFunction.apply(this.spigotConfig);
                return range <= 0 ? 64.0 * 64.0 : range * range; // 64 is taken from default in ServerLevel#levelEvent
            }
            // Paper end - respect global sound events gamerule
            // Paper start - notify observers even if grow failed
            public void checkCapturedTreeStateForObserverNotify(final BlockPos pos, final CraftBlockState craftBlockState) {
                // notify observers if the block state is the same and the Y level equals the original y level (for mega trees)
                // blocks at the same Y level with the same state can be assumed to be saplings which trigger observers regardless of if the
                // tree grew or not
                if (craftBlockState.getPosition().getY() == pos.getY() && this.getBlockState(craftBlockState.getPosition()) == craftBlockState.getHandle()) {
                    this.notifyAndUpdatePhysics(craftBlockState.getPosition(), null, craftBlockState.getHandle(), craftBlockState.getHandle(), craftBlockState.getHandle(), craftBlockState.getFlag(), 512);
                }
            }
            // Paper end - notify observers even if grow failed
            // Paper start
            //protected final io.papermc.paper.world.EntitySliceManager entitySliceManager; // Paper - rewrite chunk system

            public org.bukkit.entity.Entity[] getChunkEntities(int chunkX, int chunkZ) {
                io.papermc.paper.world.ChunkEntitySlices slices = ((ServerLevel)this).getEntityLookup().getChunk(chunkX, chunkZ);
                if (slices == null) {
                    return new org.bukkit.entity.Entity[0];
                }
                return slices.getChunkEntities();
            }

            @Override
            public List<Entity> getHardCollidingEntities(Entity except, AABB box, Predicate<? super Entity> predicate) {
                List<Entity> ret = new java.util.ArrayList<>();
                ((ServerLevel)this).getEntityLookup().getHardCollidingEntities(except, box, ret, predicate);
                return ret;
            }

            @Override
            public void getEntities(Entity except, AABB box, Predicate<? super Entity> predicate, List<Entity> into) {
                ((ServerLevel)this).getEntityLookup().getEntities(except, box, into, predicate);
            }

            @Override
            public void getHardCollidingEntities(Entity except, AABB box, Predicate<? super Entity> predicate, List<Entity> into) {
                ((ServerLevel)this).getEntityLookup().getHardCollidingEntities(except, box, into, predicate);
            }

            @Override
            public <T> void getEntitiesByClass(Class<? extends T> clazz, Entity except, final AABB box, List<? super T> into,
                                               Predicate<? super T> predicate) {
                ((ServerLevel)this).getEntityLookup().getEntities((Class)clazz, except, box, (List)into, (Predicate)predicate);
            }

            @Override
            public <T extends Entity> List<T> getEntitiesOfClass(Class<T> entityClass, AABB box, Predicate<? super T> predicate) {
                List<T> ret = new java.util.ArrayList<>();
                ((ServerLevel)this).getEntityLookup().getEntities(entityClass, null, box, ret, predicate);
                return ret;
            }
            // Paper end
            // Paper start - optimize redstone (Alternate Current)
            public alternate.current.wire.WireHandler getWireHandler() {
                // This method is overridden in ServerLevel.
                // Since Paper is a server platform there is no risk
                // of this implementation being called. It is here
                // only so this method can be called without casting
                // an instance of Level to ServerLevel.
                return null;
            }
            // Paper end - optimize redstone (Alternate Current)
        """);
    }
}
