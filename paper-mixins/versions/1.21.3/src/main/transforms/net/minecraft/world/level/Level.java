package io.papermc.paper.transforms.net.minecraft.world.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Level implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access MinecraftServer", """
        import io.papermc.paper.util.MCUtil;
        """);
        source.insert("before access scores", """
        import net.minecraft.world.phys.shapes.VoxelShape;
        """);
        source.replace("access SpigotTimings", "");
        source.insert("before access data", """
        import org.bukkit.craftbukkit.block.CraftBlockState;
        """);
        source.replace("before Level", "after Level/use AutoCloseable", """
        public abstract class Level implements LevelAccessor, AutoCloseable, ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemLevel, ca.spottedleaf.moonrise.patches.chunk_system.world.ChunkSystemEntityGetter { // Paper - rewrite chunk system // Paper - optimise collisions
        """);
        source.replace("Level/blockEntityTickers", """
            public final List<TickingBlockEntity> blockEntityTickers = Lists.newArrayList(); // Paper - public
        """);
        source.replace("Level/random", """
            public final RandomSource random = new ca.spottedleaf.moonrise.common.util.ThreadUnsafeRandom(net.minecraft.world.level.levelgen.RandomSupport.generateUniqueSeed()); // Paper - replace random
        """);
        source.replace("before Level/use java", "after Level/use HashMap", """
            public boolean isBlockPlaceCancelled = false; // Paper - prevent calling cleanup logic when undoing a block place upon a cancelled BlockPlaceEvent
            public Map<BlockPos, org.bukkit.craftbukkit.block.CraftBlockState> capturedBlockStates = new java.util.LinkedHashMap<>(); // Paper
            public Map<BlockPos, BlockEntity> capturedTileEntities = new java.util.LinkedHashMap<>(); // Paper - Retain block place order when capturing blockstates
        """);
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
        """);
        source.insert("after Level/tileTickPosition", """
            public final Map<ServerExplosion.CacheKey, Float> explosionDensityCache = new HashMap<>(); // Paper - Optimize explosions
            public java.util.ArrayDeque<net.minecraft.world.level.block.RedstoneTorchBlock.Toggle> redstoneUpdateInfos; // Paper - Faster redstone torch rapid clock removal; Move from Map in BlockRedstoneTorch to here
        """);
        source.insert("after Level/getCraftServer()", """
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
        source.replace("before Level/<init>(WritableLevelData, ResourceKey<Level>, RegistryAccess, Holder<DimensionType>, boolean, boolean, long, int, org.bukkit.generator.ChunkGenerator, org.bukkit.generator.BiomeProvider, org.bukkit.World.Environment)", "after Level/<init>(WritableLevelData, ResourceKey<Level>, RegistryAccess, Holder<DimensionType>, boolean, boolean, long, int, org.bukkit.generator.ChunkGenerator, org.bukkit.generator.BiomeProvider, org.bukkit.World.Environment)/i", """
            // Paper start - rewrite chunk system
            private ca.spottedleaf.moonrise.patches.chunk_system.level.entity.EntityLookup entityLookup;
            private final ca.spottedleaf.concurrentutil.map.ConcurrentLong2ReferenceChainedHashTable<ca.spottedleaf.moonrise.patches.chunk_system.level.chunk.ChunkData> chunkData = new ca.spottedleaf.concurrentutil.map.ConcurrentLong2ReferenceChainedHashTable<>();

            @Override
            public final ca.spottedleaf.moonrise.patches.chunk_system.level.entity.EntityLookup moonrise$getEntityLookup() {
                return this.entityLookup;
            }

            @Override
            public final void moonrise$setEntityLookup(final ca.spottedleaf.moonrise.patches.chunk_system.level.entity.EntityLookup entityLookup) {
                if (this.entityLookup != null && !(this.entityLookup instanceof ca.spottedleaf.moonrise.patches.chunk_system.level.entity.dfl.DefaultEntityLookup)) {
                    throw new IllegalStateException("Entity lookup already initialised");
                }
                this.entityLookup = entityLookup;
            }

            @Override
            public final <T extends Entity> List<T> getEntitiesOfClass(final Class<T> entityClass, final AABB boundingBox, final Predicate<? super T> predicate) {
                Profiler.get().incrementCounter("getEntities");
                final List<T> ret = new java.util.ArrayList<>();

                ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemLevel)this).moonrise$getEntityLookup().getEntities(entityClass, null, boundingBox, ret, predicate);

                return ret;
            }

            @Override
            public final List<Entity> moonrise$getHardCollidingEntities(final Entity entity, final AABB box, final Predicate<? super Entity> predicate) {
                Profiler.get().incrementCounter("getEntities");
                final List<Entity> ret = new java.util.ArrayList<>();

                ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemLevel)this).moonrise$getEntityLookup().getHardCollidingEntities(entity, box, ret, predicate);

                return ret;
            }

            @Override
            public LevelChunk moonrise$getFullChunkIfLoaded(final int chunkX, final int chunkZ) {
                return (LevelChunk)this.getChunkSource().getChunk(chunkX, chunkZ, ChunkStatus.FULL, false);
            }

            @Override
            public ChunkAccess moonrise$getAnyChunkIfLoaded(final int chunkX, final int chunkZ) {
                return this.getChunkSource().getChunk(chunkX, chunkZ, ChunkStatus.EMPTY, false);
            }

            @Override
            public ChunkAccess moonrise$getSpecificChunkIfLoaded(final int chunkX, final int chunkZ, final ChunkStatus leastStatus) {
                return this.getChunkSource().getChunk(chunkX, chunkZ, leastStatus, false);
            }

            @Override
            public void moonrise$midTickTasks() {
                // no-op on ClientLevel
            }

            @Override
            public final ca.spottedleaf.moonrise.patches.chunk_system.level.chunk.ChunkData moonrise$getChunkData(final long chunkKey) {
                return this.chunkData.get(chunkKey);
            }

            @Override
            public final ca.spottedleaf.moonrise.patches.chunk_system.level.chunk.ChunkData moonrise$getChunkData(final int chunkX, final int chunkZ) {
                return this.chunkData.get(ca.spottedleaf.moonrise.common.util.CoordinateUtils.getChunkKey(chunkX, chunkZ));
            }

            @Override
            public final ca.spottedleaf.moonrise.patches.chunk_system.level.chunk.ChunkData moonrise$requestChunkData(final long chunkKey) {
                return this.chunkData.compute(chunkKey, (final long keyInMap, final ca.spottedleaf.moonrise.patches.chunk_system.level.chunk.ChunkData valueInMap) -> {
                    if (valueInMap == null) {
                        final ca.spottedleaf.moonrise.patches.chunk_system.level.chunk.ChunkData ret = new ca.spottedleaf.moonrise.patches.chunk_system.level.chunk.ChunkData();
                        ret.increaseRef();
                        return ret;
                    }

                    valueInMap.increaseRef();
                    return valueInMap;
                });
            }

            @Override
            public final ca.spottedleaf.moonrise.patches.chunk_system.level.chunk.ChunkData moonrise$releaseChunkData(final long chunkKey) {
                return this.chunkData.compute(chunkKey, (final long keyInMap, final ca.spottedleaf.moonrise.patches.chunk_system.level.chunk.ChunkData chunkData) -> {
                    return chunkData.decreaseRef() == 0 ? null : chunkData;
                });
            }

            @Override
            public boolean moonrise$areChunksLoaded(final int fromX, final int fromZ, final int toX, final int toZ) {
                final ChunkSource chunkSource = this.getChunkSource();

                for (int currZ = fromZ; currZ <= toZ; ++currZ) {
                    for (int currX = fromX; currX <= toX; ++currX) {
                        if (!chunkSource.hasChunk(currX, currZ)) {
                            return false;
                        }
                    }
                }

                return true;
            }

            @Override
            public boolean hasChunksAt(final int minBlockX, final int minBlockZ, final int maxBlockX, final int maxBlockZ) {
                return this.moonrise$areChunksLoaded(
                    minBlockX >> 4, minBlockZ >> 4, maxBlockX >> 4, maxBlockZ >> 4
                );
            }

            /**
             * @reason Turn all getChunk(x, z, status) calls into virtual invokes, instead of interface invokes:
             *         1. The interface invoke is expensive
             *         2. The method makes other interface invokes (again, expensive)
             *         Instead, we just directly call getChunk(x, z, status, true) which avoids the interface invokes entirely.
             * @author Spottedleaf
             */
            @Override
            public ChunkAccess getChunk(final int x, final int z, final ChunkStatus status) {
                return ((Level)(Object)this).getChunk(x, z, status, true);
            }

            @Override
            public BlockPos getHeightmapPos(Heightmap.Types types, BlockPos blockPos) {
                return new BlockPos(blockPos.getX(), this.getHeight(types, blockPos.getX(), blockPos.getZ()), blockPos.getZ());
            }
            // Paper end - rewrite chunk system
            // Paper start - optimise collisions
            /**
             * Route to faster lookup.
             * See {@link EntityGetter#isUnobstructed(Entity, VoxelShape)} for expected behavior
             * @author Spottedleaf
             */
            @Override
            public boolean isUnobstructed(final Entity entity) {
                final AABB boundingBox = entity.getBoundingBox();
                if (ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.isEmpty(boundingBox)) {
                    return false;
                }

                final List<Entity> entities = this.getEntities(
                    entity,
                    boundingBox.inflate(-ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.COLLISION_EPSILON, -ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.COLLISION_EPSILON, -ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.COLLISION_EPSILON),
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

                return net.minecraft.world.phys.BlockHitResult.miss(to, Direction.getApproximateNearest(from.x - to.x, from.y - to.y, from.z - to.z), BlockPos.containing(to.x, to.y, to.z));
            }

            private static final FluidState AIR_FLUIDSTATE = Fluids.EMPTY.defaultFluidState();

            private static net.minecraft.world.phys.BlockHitResult fastClip(final Vec3 from, final Vec3 to, final Level level,
                                                                            final ClipContext clipContext) {
                final double adjX = ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.COLLISION_EPSILON * (from.x - to.x);
                final double adjY = ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.COLLISION_EPSILON * (from.y - to.y);
                final double adjZ = ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.COLLISION_EPSILON * (from.z - to.z);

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
                net.minecraft.world.level.chunk.PalettedContainer<net.minecraft.world.level.block.state.BlockState> lastSection = null;
                int lastChunkX = Integer.MIN_VALUE;
                int lastChunkY = Integer.MIN_VALUE;
                int lastChunkZ = Integer.MIN_VALUE;

                final int minSection = ca.spottedleaf.moonrise.common.util.WorldUtil.getMinSection(level);

                for (;;) {
                    currPos.set(currX, currY, currZ);

                    final int newChunkX = currX >> 4;
                    final int newChunkY = currY >> 4;
                    final int newChunkZ = currZ >> 4;

                    final int chunkDiff = ((newChunkX ^ lastChunkX) | (newChunkZ ^ lastChunkZ));
                    final int chunkYDiff = newChunkY ^ lastChunkY;

                    if ((chunkDiff | chunkYDiff) != 0) {
                        if (chunkDiff != 0) {
                            lastChunk = level.getChunk(newChunkX, newChunkZ).getSections();
                        }
                        final int sectionY = newChunkY - minSection;
                        lastSection = sectionY >= 0 && sectionY < lastChunk.length ? lastChunk[sectionY].states : null;

                        lastChunkX = newChunkX;
                        lastChunkY = newChunkY;
                        lastChunkZ = newChunkZ;
                    }

                    final BlockState blockState;
                    if (lastSection != null && !(blockState = lastSection.get((currX & 15) | ((currZ & 15) << 4) | ((currY & 15) << (4+4)))).isAir()) {
                        final VoxelShape blockCollision = clipContext.getBlockShape(blockState, level, currPos);

                        final net.minecraft.world.phys.BlockHitResult blockHit = blockCollision.isEmpty() ? null : level.clipWithInteractionOverride(from, to, currPos, blockCollision, blockState);

                        final VoxelShape fluidCollision;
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

            /**
             * @reason Route to optimized call
             * @author Spottedleaf
             */
            @Override
            public net.minecraft.world.phys.BlockHitResult clip(final ClipContext clipContext) {
                // can only do this in this class, as not everything that implements BlockGetter can retrieve chunks
                return fastClip(clipContext.getFrom(), clipContext.getTo(), (Level)(Object)this, clipContext);
            }

            /**
             * @reason Route to faster logic
             * @author Spottedleaf
             */
            @Override
            public boolean collidesWithSuffocatingBlock(final Entity entity, final AABB box) {
                return ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.getCollisionsForBlocksOrWorldBorder((Level)(Object)this, entity, box, null, null,
                    ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.COLLISION_FLAG_CHECK_ONLY,
                    (final BlockState state, final BlockPos pos) -> {
                        return state.isSuffocating((Level)(Object)Level.this, pos);
                    }
                );
            }

            private static VoxelShape inflateAABBToVoxel(final AABB aabb, final double x, final double y, final double z) {
                return net.minecraft.world.phys.shapes.Shapes.create(
                    aabb.minX - x,
                    aabb.minY - y,
                    aabb.minZ - z,

                    aabb.maxX + x,
                    aabb.maxY + y,
                    aabb.maxZ + z
                );
            }

            /**
             * @reason Use optimised OR operator join strategy, avoid streams
             * @author Spottedleaf
             */
            @Override
            public java.util.Optional<net.minecraft.world.phys.Vec3> findFreePosition(final Entity entity, final VoxelShape boundsShape, final Vec3 fromPosition,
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
                final List<VoxelShape> voxels = new java.util.ArrayList<>();

                ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.getCollisionsForBlocksOrWorldBorder(
                    (Level)(Object)this, entity, collectionVolume, voxels, aabbs,
                    ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.COLLISION_FLAG_CHECK_BORDER,
                    null
                );

                final WorldBorder worldBorder = this.getWorldBorder();
                if (worldBorder != null) {
                    aabbs.removeIf((final AABB aabb) -> {
                        return !worldBorder.isWithinBounds(aabb);
                    });
                    voxels.removeIf((final VoxelShape shape) -> {
                        return !worldBorder.isWithinBounds(shape.bounds());
                    });
                }

                // push voxels into aabbs
                for (int i = 0, len = voxels.size(); i < len; ++i) {
                    aabbs.addAll(voxels.get(i).toAabbs());
                }

                // expand AABBs
                final VoxelShape first = aabbs.isEmpty() ? net.minecraft.world.phys.shapes.Shapes.empty() : inflateAABBToVoxel(aabbs.get(0), expandByX, expandByY, expandByZ);
                final VoxelShape[] rest = new VoxelShape[Math.max(0, aabbs.size() - 1)];

                for (int i = 1, len = aabbs.size(); i < len; ++i) {
                    rest[i - 1] = inflateAABBToVoxel(aabbs.get(i), expandByX, expandByY, expandByZ);
                }

                // use optimized implementation of ORing the shapes together
                final VoxelShape joined = net.minecraft.world.phys.shapes.Shapes.or(first, rest);

                // find free space
                // can use unoptimized join here (instead of join()), as closestPointTo uses toAabbs()
                final VoxelShape freeSpace = net.minecraft.world.phys.shapes.Shapes.joinUnoptimized(boundsShape, joined, net.minecraft.world.phys.shapes.BooleanOp.ONLY_FIRST);

                return freeSpace.closestPointTo(fromPosition);
            }

            /**
             * @reason Route to faster logic
             * @author Spottedleaf
             */
            @Override
            public java.util.Optional<net.minecraft.core.BlockPos> findSupportingBlock(final Entity entity, final AABB aabb) {
                final int minSection = ca.spottedleaf.moonrise.common.util.WorldUtil.getMinSection((Level)(Object)this);

                final int minBlockX = Mth.floor(aabb.minX - ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.COLLISION_EPSILON) - 1;
                final int maxBlockX = Mth.floor(aabb.maxX + ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.COLLISION_EPSILON) + 1;

                final int minBlockY = Math.max((minSection << 4) - 1, Mth.floor(aabb.minY - ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.COLLISION_EPSILON) - 1);
                final int maxBlockY = Math.min((ca.spottedleaf.moonrise.common.util.WorldUtil.getMaxSection((Level)(Object)this) << 4) + 16, Mth.floor(aabb.maxY + ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.COLLISION_EPSILON) + 1);

                final int minBlockZ = Mth.floor(aabb.minZ - ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.COLLISION_EPSILON) - 1;
                final int maxBlockZ = Mth.floor(aabb.maxZ + ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.COLLISION_EPSILON) + 1;

                final BlockPos.MutableBlockPos mutablePos = new BlockPos.MutableBlockPos();
                final ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.LazyEntityCollisionContext collisionShape = new ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.LazyEntityCollisionContext(entity);
                BlockPos selected = null;
                double selectedDistance = Double.MAX_VALUE;
                final Vec3 entityPos = entity.position();

                // special cases:
                if (minBlockY > maxBlockY) {
                    // no point in checking
                    return java.util.Optional.empty();
                }

                final int minChunkX = minBlockX >> 4;
                final int maxChunkX = maxBlockX >> 4;

                final int minChunkY = minBlockY >> 4;
                final int maxChunkY = maxBlockY >> 4;

                final int minChunkZ = minBlockZ >> 4;
                final int maxChunkZ = maxBlockZ >> 4;

                final ChunkSource chunkSource = this.getChunkSource();

                for (int currChunkZ = minChunkZ; currChunkZ <= maxChunkZ; ++currChunkZ) {
                    for (int currChunkX = minChunkX; currChunkX <= maxChunkX; ++currChunkX) {
                        final ChunkAccess chunk = chunkSource.getChunk(currChunkX, currChunkZ, ChunkStatus.FULL, false);

                        if (chunk == null) {
                            continue;
                        }

                        final net.minecraft.world.level.chunk.LevelChunkSection[] sections = chunk.getSections();

                        // bound y
                        for (int currChunkY = minChunkY; currChunkY <= maxChunkY; ++currChunkY) {
                            final int sectionIdx = currChunkY - minSection;
                            if (sectionIdx < 0 || sectionIdx >= sections.length) {
                                continue;
                            }
                            final net.minecraft.world.level.chunk.LevelChunkSection section = sections[sectionIdx];
                            if (section.hasOnlyAir()) {
                                // empty
                                continue;
                            }

                            final boolean hasSpecial = ((ca.spottedleaf.moonrise.patches.block_counting.BlockCountingChunkSection)section).moonrise$hasSpecialCollidingBlocks();
                            final int sectionAdjust = !hasSpecial ? 1 : 0;

                            final net.minecraft.world.level.chunk.PalettedContainer<net.minecraft.world.level.block.state.BlockState> blocks = section.states;

                            final int minXIterate = currChunkX == minChunkX ? (minBlockX & 15) + sectionAdjust : 0;
                            final int maxXIterate = currChunkX == maxChunkX ? (maxBlockX & 15) - sectionAdjust : 15;
                            final int minZIterate = currChunkZ == minChunkZ ? (minBlockZ & 15) + sectionAdjust : 0;
                            final int maxZIterate = currChunkZ == maxChunkZ ? (maxBlockZ & 15) - sectionAdjust : 15;
                            final int minYIterate = currChunkY == minChunkY ? (minBlockY & 15) + sectionAdjust : 0;
                            final int maxYIterate = currChunkY == maxChunkY ? (maxBlockY & 15) - sectionAdjust : 15;

                            for (int currY = minYIterate; currY <= maxYIterate; ++currY) {
                                final int blockY = currY | (currChunkY << 4);
                                mutablePos.setY(blockY);
                                for (int currZ = minZIterate; currZ <= maxZIterate; ++currZ) {
                                    final int blockZ = currZ | (currChunkZ << 4);
                                    mutablePos.setZ(blockZ);
                                    for (int currX = minXIterate; currX <= maxXIterate; ++currX) {
                                        final int localBlockIndex = (currX) | (currZ << 4) | ((currY) << 8);
                                        final int blockX = currX | (currChunkX << 4);
                                        mutablePos.setX(blockX);

                                        final int edgeCount = hasSpecial ? ((blockX == minBlockX || blockX == maxBlockX) ? 1 : 0) +
                                            ((blockY == minBlockY || blockY == maxBlockY) ? 1 : 0) +
                                            ((blockZ == minBlockZ || blockZ == maxBlockZ) ? 1 : 0) : 0;
                                        if (edgeCount == 3) {
                                            continue;
                                        }

                                        final double distance = mutablePos.distToCenterSqr(entityPos);
                                        if (distance > selectedDistance || (distance == selectedDistance && selected.compareTo(mutablePos) >= 0)) {
                                            continue;
                                        }

                                        final BlockState blockData = blocks.get(localBlockIndex);

                                        if (((ca.spottedleaf.moonrise.patches.collisions.block.CollisionBlockState)blockData).moonrise$emptyContextCollisionShape()) {
                                            continue;
                                        }

                                        VoxelShape blockCollision = ((ca.spottedleaf.moonrise.patches.collisions.block.CollisionBlockState)blockData).moonrise$getConstantContextCollisionShape();

                                        if (edgeCount == 0 || ((edgeCount != 1 || blockData.hasLargeCollisionShape()) && (edgeCount != 2 || blockData.getBlock() == Blocks.MOVING_PISTON))) {
                                            if (blockCollision == null) {
                                                blockCollision = blockData.getCollisionShape((Level)(Object)this, mutablePos, collisionShape);

                                                if (blockCollision.isEmpty()) {
                                                    continue;
                                                }
                                            }

                                            // avoid VoxelShape#move by shifting the entity collision shape instead
                                            final AABB shiftedAABB = aabb.move(-(double)blockX, -(double)blockY, -(double)blockZ);

                                            final AABB singleAABB = ((ca.spottedleaf.moonrise.patches.collisions.shape.CollisionVoxelShape)blockCollision).moonrise$getSingleAABBRepresentation();
                                            if (singleAABB != null) {
                                                if (!ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.voxelShapeIntersect(singleAABB, shiftedAABB)) {
                                                    continue;
                                                }

                                                selected = mutablePos.immutable();
                                                selectedDistance = distance;
                                                continue;
                                            }

                                            if (!ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.voxelShapeIntersectNoEmpty(blockCollision, shiftedAABB)) {
                                                continue;
                                            }

                                            selected = mutablePos.immutable();
                                            selectedDistance = distance;
                                            continue;
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                return java.util.Optional.ofNullable(selected);
            }
            // Paper end - optimise collisions
            // Paper start - getblock optimisations - cache world height/sections
            private final int minY;
            private final int height;
            private final int maxY;
            private final int minSectionY;
            private final int maxSectionY;
            private final int sectionsCount;

            @Override
            public int getMinY() {
                return this.minY;
            }

            @Override
            public int getHeight() {
                return this.height;
            }

            @Override
            public int getMaxY() {
                return this.maxY;
            }

            @Override
            public int getSectionsCount() {
                return this.sectionsCount;
            }

            @Override
            public int getMinSectionY() {
                return this.minSectionY;
            }

            @Override
            public int getMaxSectionY() {
                return this.maxSectionY;
            }

            @Override
            public boolean isInsideBuildHeight(final int blockY) {
                return blockY >= this.minY && blockY <= this.maxY;
            }

            @Override
            public boolean isOutsideBuildHeight(final BlockPos pos) {
                return this.isOutsideBuildHeight(pos.getY());
            }

            @Override
            public boolean isOutsideBuildHeight(final int blockY) {
                return blockY < this.minY || blockY > this.maxY;
            }

            @Override
            public int getSectionIndex(final int blockY) {
                return (blockY >> 4) - this.minSectionY;
            }

            @Override
            public int getSectionIndexFromSectionY(final int sectionY) {
                return sectionY - this.minSectionY;
            }

            @Override
            public int getSectionYFromSectionIndex(final int sectionIdx) {
                return sectionIdx + this.minSectionY;
            }
            // Paper end - getblock optimisations - cache world height/sections
            // Paper start - optimise random ticking
            @Override
            public abstract Holder<Biome> getUncachedNoiseBiome(final int x, final int y, final int z);

            /**
             * @reason Make getChunk and getUncachedNoiseBiome virtual calls instead of interface calls
             *         by implementing the superclass method in this class.
             * @author Spottedleaf
             */
            @Override
            public Holder<Biome> getNoiseBiome(final int x, final int y, final int z) {
                final ChunkAccess chunk = this.getChunk(x >> 2, z >> 2, ChunkStatus.BIOMES, false);

                return chunk != null ? chunk.getNoiseBiome(x, y, z) : this.getUncachedNoiseBiome(x, y, z);
            }
            // Paper end - optimise random ticking

            protected Level(WritableLevelData worlddatamutable, ResourceKey<Level> resourcekey, RegistryAccess iregistrycustom, Holder<DimensionType> holder, boolean flag, boolean flag1, long i, int j, org.bukkit.generator.ChunkGenerator gen, org.bukkit.generator.BiomeProvider biomeProvider, org.bukkit.World.Environment env, java.util.function.Function<org.spigotmc.SpigotWorldConfig, io.papermc.paper.configuration.WorldConfiguration> paperWorldConfigCreator, java.util.concurrent.Executor executor) { // Paper - create paper world config & Anti-Xray
                // Paper start - getblock optimisations - cache world height/sections
                final DimensionType dimType = holder.value();
                this.minY = dimType.minY();
                this.height = dimType.height();
                this.maxY = this.minY + this.height - 1;
                this.minSectionY = this.minY >> 4;
                this.maxSectionY = this.maxY >> 4;
                this.sectionsCount = this.maxSectionY - this.minSectionY + 1;
                // Paper end - getblock optimisations - cache world height/sections
        """);
        source.insert("after Level/<init>(WritableLevelData, ResourceKey<Level>, RegistryAccess, Holder<DimensionType>, boolean, boolean, long, int, org.bukkit.generator.ChunkGenerator, org.bukkit.generator.BiomeProvider, org.bukkit.World.Environment)/use net", """
                this.paperConfig = paperWorldConfigCreator.apply(this.spigotConfig); // Paper - create paper world config
        """);
        source.replace("Level/<init>(WritableLevelData, ResourceKey<Level>, RegistryAccess, Holder<DimensionType>, boolean, boolean, long, int, org.bukkit.generator.ChunkGenerator, org.bukkit.generator.BiomeProvider, org.bukkit.World.Environment)/call put", """
                        this.ticksPerSpawnCategory.put(spawnCategory, this.getTicksPerSpawn(spawnCategory)); // Paper
        """);
        source.replace("Level/<init>(WritableLevelData, ResourceKey<Level>, RegistryAccess, Holder<DimensionType>, boolean, boolean, long, int, org.bukkit.generator.ChunkGenerator, org.bukkit.generator.BiomeProvider, org.bukkit.World.Environment)/access timings", "");
        source.insert("tail Level/<init>(WritableLevelData, ResourceKey<Level>, RegistryAccess, Holder<DimensionType>, boolean, boolean, long, int, org.bukkit.generator.ChunkGenerator, org.bukkit.generator.BiomeProvider, org.bukkit.World.Environment)", """
                this.chunkPacketBlockController = this.paperConfig().anticheat.antiXray.enabled ? new com.destroystokyo.paper.antixray.ChunkPacketBlockControllerAntiXray(this, executor) : com.destroystokyo.paper.antixray.ChunkPacketBlockController.NO_OPERATION_INSTANCE; // Paper - Anti-Xray
                this.entityLookup = new ca.spottedleaf.moonrise.patches.chunk_system.level.entity.dfl.DefaultEntityLookup(this); // Paper - rewrite chunk system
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
        """);
        source.insert("before Level/isInWorldBounds(BlockPos)", """
            // Paper start
            public net.minecraft.world.phys.BlockHitResult.Type clipDirect(Vec3 start, Vec3 end, net.minecraft.world.phys.shapes.CollisionContext context) {
                // To be patched over
                return this.clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, context)).getType();
            }
            // Paper end

        """);
        source.replace("head Level/isInWorldBounds(BlockPos)", "tail Level/isInWorldBounds(BlockPos)", """
                return pos.isInsideBuildHeightAndWorldBoundsHorizontal(this); // Paper - use better/optimized check
        """);
        source.replace("head Level/isInWorldBoundsHorizontal(BlockPos)", "tail Level/isInWorldBoundsHorizontal(BlockPos)", """
                return pos.getX() >= -30000000 && pos.getZ() >= -30000000 && pos.getX() < 30000000 && pos.getZ() < 30000000; // Diff on change warnUnsafeChunk()
        """);
        source.replace("before Level/getChunkAt(BlockPos)", "after Level/getChunkAt(BlockPos)/pos", """
            public final LevelChunk getChunkAt(BlockPos pos) { // Paper - help inline
        """);
        source.replace("head Level/getChunk(int, int)", "tail Level/getChunk(int, int)", """
            public final LevelChunk getChunk(int chunkX, int chunkZ) { // Paper - final to help inline
                // Paper start - Perf: make sure loaded chunks get the inlined variant of this function
                net.minecraft.server.level.ServerChunkCache cps = ((ServerLevel)this).getChunkSource();
                LevelChunk ifLoaded = cps.getChunkAtIfLoadedImmediately(chunkX, chunkZ);
                if (ifLoaded != null) {
                    return ifLoaded;
                }
                return (LevelChunk) cps.getChunk(chunkX, chunkZ, ChunkStatus.FULL, true); // Paper - avoid a method jump
                // Paper end - Perf: make sure loaded chunks get the inlined variant of this function
            }

            // Paper start - if loaded
            @Nullable
            @Override
            public final ChunkAccess getChunkIfLoadedImmediately(int x, int z) {
                return ((ServerLevel)this).chunkSource.getChunkAtIfLoadedImmediately(x, z);
        """);
        source.insert("before Level/getChunk(int, int, ChunkStatus, boolean)", """
            @Override
        """);
        source.insert("head Level/getChunk(int, int, ChunkStatus, boolean)", """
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

        """);
        source.insert("before Level/getChunk(int, int, ChunkStatus, boolean)/use this", """
                // Paper end
        """);
        source.replace("Level/setBlock(BlockPos, BlockState, int, int)/call get", """
                    // Paper start - Protect Bedrock and End Portal/Frames from being destroyed
                    BlockState type = getBlockState(pos);
                    if (!type.isDestroyable()) return false;
                    // Paper end - Protect Bedrock and End Portal/Frames from being destroyed
                    CraftBlockState blockstate = this.capturedBlockStates.get(pos);
        """);
        source.replace("after Level/setBlock(BlockPos, BlockState, int, int)/call containsKey", "after Level/setBlock(BlockPos, BlockState, int, int)/use pos [7/13]", """
                        CraftBlockState blockstate = (CraftBlockState) world.getBlockAt(pos.getX(), pos.getY(), pos.getZ()).getState(); // Paper - use CB getState to get a suitable snapshot
                        blockstate.setFlag(flags); // Paper - set flag
        """);
        source.insert("after Level/setBlock(BlockPos, BlockState, int, int)/and", """
                    this.chunkPacketBlockController.onBlockChange(this, pos, state, iblockdata1, flags, maxUpdateDepth); // Paper - Anti-Xray
        """);
        source.replace("Level/notifyAndUpdatePhysics(BlockPos, LevelChunk, BlockState, BlockState, BlockState, int, int)/use chunk", """
                    if ((i & 2) != 0 && (!this.isClientSide || (i & 4) == 0) && (this.isClientSide || chunk == null || (chunk.getFullStatus() != null && chunk.getFullStatus().isOrAfter(FullChunkStatus.FULL)))) { // allow chunk to be null here as chunk.isReady() is false when we send our notification during block placement // Paper - rewrite chunk system - change from ticking to full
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
        source.replace("Level/destroyBlock(BlockPos, boolean, Entity, int)/access EMPTY", """
                        Block.dropResources(iblockdata, this, pos, tileentity, breakingEntity, ItemStack.EMPTY, false); // Paper - Properly handle xp dropping
                        iblockdata.getBlock().popExperience((ServerLevel) this, pos, xp, breakingEntity); // Paper - Properly handle xp dropping; custom amount
        """);
        source.replace("Level/getBlockState(BlockPos)/call get", """
                    CraftBlockState previous = this.capturedBlockStates.get(pos); // Paper
        """);
        source.replace("Level/getBlockState(BlockPos)/chunk", """
                    ChunkAccess chunk = this.getChunk(pos.getX() >> 4, pos.getZ() >> 4, ChunkStatus.FULL, true); // Paper - manually inline to reduce hops and avoid unnecessary null check to reduce total byte code size, this should never return null and if it does we will see it the next line but the real stack trace will matter in the chunk engine
        """);
        source.replace("after Level/tickBlockEntities()/call push", "after Level/tickBlockEntities()/use this [1/18]", "");
        source.replace("Level/tickBlockEntities()/use this [6/18]", "");
        source.replace("Level/tickBlockEntities()/use this [7/18]", "");
        source.insert("before Level/tickBlockEntities()/tilesThisCycle", """
                int tickedEntities = 0; // Paper - rewrite chunk system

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
                        // Paper start - rewrite chunk system
                        if ((++tickedEntities & 7) == 0) {
                            ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemLevel)(Level)(Object)this).moonrise$midTickTasks();
                        }
                        // Paper end - rewrite chunk system
        """);
        source.insert("after Level/tickBlockEntities()/for_loop", """
                this.blockEntityTickers.removeAll(toRemove); // Paper - Fix MC-117075
        """);
        source.replace("Level/tickBlockEntities()/use this [16/18]", "");
        source.replace("Level/guardEntityTick(Consumer<T>, T)/call startTiming", "");
        source.replace("Level/guardEntityTick(Consumer<T>, T)/call stopTiming", "");
        source.replace("before Level/guardEntityTick(Consumer<T>, T)/crashreport", "after Level/guardEntityTick(Consumer<T>, T)/throw", """
                    if (throwable instanceof ThreadDeath) throw throwable; // Paper
                    // Paper start - Prevent block entity and entity crashes
                    final String msg = String.format("Entity threw exception at %s:%s,%s,%s", entity.level().getWorld().getName(), entity.getX(), entity.getY(), entity.getZ());
                    MinecraftServer.LOGGER.error(msg, throwable);
                    getCraftServer().getPluginManager().callEvent(new com.destroystokyo.paper.event.server.ServerExceptionEvent(new com.destroystokyo.paper.exception.ServerInternalException(msg, throwable))); // Paper - ServerExceptionEvent
                    entity.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.DISCARD);
                    // Paper end - Prevent block entity and entity crashes
        """);
        source.insert("tail Level/guardEntityTick(Consumer<T>, T)", """
                this.moonrise$midTickTasks(); // Paper - rewrite chunk system
        """);
        source.insert("after Level/guardEntityTick(Consumer<T>, T)", """
            // Paper start - Option to prevent armor stands from doing entity lookups
            @Override
            public boolean noCollision(@Nullable Entity entity, AABB box) {
                if (entity instanceof net.minecraft.world.entity.decoration.ArmorStand && !entity.level().paperConfig().entities.armorStands.doCollisionEntityLookups) return false;
                // Paper start - optimise collisions
                final int flags = entity == null ? (ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.COLLISION_FLAG_CHECK_BORDER | ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.COLLISION_FLAG_CHECK_ONLY) : ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.COLLISION_FLAG_CHECK_ONLY;
                if (ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.getCollisionsForBlocksOrWorldBorder((Level)(Object)this, entity, box, null, null, flags, null)) {
                    return false;
                }

                return !ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.getEntityHardCollisions((Level)(Object)this, entity, box, null, flags, null);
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
        source.replace("before Level/getBlockEntity(BlockPos, boolean)/use Thread", "tail Level/getBlockEntity(BlockPos, boolean)", """
                return this.isOutsideBuildHeight(blockposition) ? null : (!this.isClientSide && !ca.spottedleaf.moonrise.common.util.TickThread.isTickThread() ? null : this.getChunkAt(blockposition).getBlockEntity(blockposition, LevelChunk.EntityCreationType.IMMEDIATE)); // Paper - rewrite chunk system
        """);
        source.replace("before Level/getEntities(Entity, AABB, Predicate<? super Entity>)/entity1", "after Level/getEntities(Entity, AABB, Predicate<? super Entity>)/i", """
                // Paper start - rewrite chunk system
                final List<Entity> ret = new java.util.ArrayList<>();
        """);
        source.replace("before Level/getEntities(Entity, AABB, Predicate<? super Entity>)/j", "after Level/getEntities(Entity, AABB, Predicate<? super Entity>)/array_access", """
                ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemLevel)this).moonrise$getEntityLookup().getEntities(except, box, ret, predicate);
        """);
        source.replace("before Level/getEntities(Entity, AABB, Predicate<? super Entity>)/if [3/3]", "after Level/getEntities(Entity, AABB, Predicate<? super Entity>)/if [2/3]", """
                ca.spottedleaf.moonrise.common.PlatformHooks.get().addToGetEntities((Level)(Object)this, except, box, predicate, ret);
        """);
        source.replace("tail Level/getEntities(Entity, AABB, Predicate<? super Entity>)/block [2/6]", "tail Level/getEntities(Entity, AABB, Predicate<? super Entity>)", """
                return ret;
                // Paper end - rewrite chunk system
        """);
        source.replace("before Level/getEntities(EntityTypeTest<Entity, T>, AABB, Predicate<? super T>, List<? super T>, int)", "after Level/getEntities(EntityTypeTest<Entity, T>, AABB, Predicate<? super T>, List<? super T>, int)/box", """
            // Paper start - rewrite chunk system
            public <T extends Entity> void getEntities(final EntityTypeTest<Entity, T> entityTypeTest,
                                                       final AABB boundingBox, final Predicate<? super T> predicate,
                                                       final List<? super T> into, final int maxCount) {
        """);
        source.replace("before Level/getEntities(EntityTypeTest<Entity, T>, AABB, Predicate<? super T>, List<? super T>, int)/entity", "after Level/getEntities(EntityTypeTest<Entity, T>, AABB, Predicate<? super T>, List<? super T>, int)/if [2/5]", """

                if (entityTypeTest instanceof net.minecraft.world.entity.EntityType<T> byType) {
                    if (maxCount != Integer.MAX_VALUE) {
                        ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemLevel)this).moonrise$getEntityLookup().getEntities(byType, boundingBox, into, predicate, maxCount);
                        ca.spottedleaf.moonrise.common.PlatformHooks.get().addToGetEntities((Level)(Object)this, entityTypeTest, boundingBox, predicate, into, maxCount);
                        return;
                    } else {
                        ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemLevel)this).moonrise$getEntityLookup().getEntities(byType, boundingBox, into, predicate);
                        ca.spottedleaf.moonrise.common.PlatformHooks.get().addToGetEntities((Level)(Object)this, entityTypeTest, boundingBox, predicate, into, maxCount);
                        return;
        """);
        source.insert("after Level/getEntities(EntityTypeTest<Entity, T>, AABB, Predicate<? super T>, List<? super T>, int)/if [1/5]", """
                }
        """);
        source.replace("before Level/getEntities(EntityTypeTest<Entity, T>, AABB, Predicate<? super T>, List<? super T>, int)/instance_of", "after Level/getEntities(EntityTypeTest<Entity, T>, AABB, Predicate<? super T>, List<? super T>, int)/j", """
                if (entityTypeTest == null) {
                    if (maxCount != Integer.MAX_VALUE) {
                        ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemLevel)this).moonrise$getEntityLookup().getEntities((Entity)null, boundingBox, (List)into, (Predicate)predicate, maxCount);
                        ca.spottedleaf.moonrise.common.PlatformHooks.get().addToGetEntities((Level)(Object)this, entityTypeTest, boundingBox, predicate, into, maxCount);
                        return;
                    } else {
                        ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemLevel)this).moonrise$getEntityLookup().getEntities((Entity)null, boundingBox, (List)into, (Predicate)predicate);
                        ca.spottedleaf.moonrise.common.PlatformHooks.get().addToGetEntities((Level)(Object)this, entityTypeTest, boundingBox, predicate, into, maxCount);
                        return;
                    }
                }
        """);
        source.replace("before Level/getEntities(EntityTypeTest<Entity, T>, AABB, Predicate<? super T>, List<? super T>, int)/k", "after Level/getEntities(EntityTypeTest<Entity, T>, AABB, Predicate<? super T>, List<? super T>, int)/t0", """
                final Class<? extends Entity> base = entityTypeTest.getBaseClass();
        """);
        source.replace("before Level/getEntities(EntityTypeTest<Entity, T>, AABB, Predicate<? super T>, List<? super T>, int)/not_equal_to", "after Level/getEntities(EntityTypeTest<Entity, T>, AABB, Predicate<? super T>, List<? super T>, int)/if [4/5]", """
                final Predicate<? super T> modifiedPredicate;
                if (predicate == null) {
                    modifiedPredicate = (final T obj) -> {
                        return entityTypeTest.tryCast(obj) != null;
                    };
                } else {
                    modifiedPredicate = (final Entity obj) -> {
                        final T casted = entityTypeTest.tryCast(obj);
                        if (casted == null) {
                            return false;
        """);
        source.insert("after Level/getEntities(EntityTypeTest<Entity, T>, AABB, Predicate<? super T>, List<? super T>, int)/for_loop", """

                        return predicate.test(casted);
                    };
                }

                if (base == null || base == Entity.class) {
                    if (maxCount != Integer.MAX_VALUE) {
                        ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemLevel)this).moonrise$getEntityLookup().getEntities((Entity)null, boundingBox, (List)into, (Predicate)modifiedPredicate, maxCount);
                        ca.spottedleaf.moonrise.common.PlatformHooks.get().addToGetEntities((Level)(Object)this, entityTypeTest, boundingBox, predicate, into, maxCount);
                        return;
                    } else {
                        ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemLevel)this).moonrise$getEntityLookup().getEntities((Entity)null, boundingBox, (List)into, (Predicate)modifiedPredicate);
                        ca.spottedleaf.moonrise.common.PlatformHooks.get().addToGetEntities((Level)(Object)this, entityTypeTest, boundingBox, predicate, into, maxCount);
                        return;
                    }
                } else {
                    if (maxCount != Integer.MAX_VALUE) {
                        ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemLevel)this).moonrise$getEntityLookup().getEntities(base, null, boundingBox, (List)into, (Predicate)modifiedPredicate, maxCount);
                        ca.spottedleaf.moonrise.common.PlatformHooks.get().addToGetEntities((Level)(Object)this, entityTypeTest, boundingBox, predicate, into, maxCount);
                        return;
                    } else {
                        ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemLevel)this).moonrise$getEntityLookup().getEntities(base, null, boundingBox, (List)into, (Predicate)modifiedPredicate);
                        ca.spottedleaf.moonrise.common.PlatformHooks.get().addToGetEntities((Level)(Object)this, entityTypeTest, boundingBox, predicate, into, maxCount);
                        return;
                    }
                }
            }

            public org.bukkit.entity.Entity[] getChunkEntities(int chunkX, int chunkZ) {
                ca.spottedleaf.moonrise.patches.chunk_system.level.entity.ChunkEntitySlices slices = ((ServerLevel)this).moonrise$getEntityLookup().getChunk(chunkX, chunkZ);
                if (slices == null) {
                    return new org.bukkit.entity.Entity[0];
                }

                List<org.bukkit.entity.Entity> ret = new java.util.ArrayList<>();
                for (Entity entity : slices.getAllEntities()) {
                    org.bukkit.entity.Entity bukkit = entity.getBukkitEntity();
                    if (bukkit != null && bukkit.isValid()) {
                        ret.add(bukkit);
        """);
        source.insert("after Level/getEntities(EntityTypeTest<Entity, T>, AABB, Predicate<? super T>, List<? super T>, int)/if [3/5]", """
                }
        """);
        source.replace("before Level/getEntities(EntityTypeTest<Entity, T>, AABB, Predicate<? super T>, List<? super T>, int)/access CONTINUE", "tail Level/getEntities(EntityTypeTest<Entity, T>, AABB, Predicate<? super T>, List<? super T>, int)", """
                return ret.toArray(new org.bukkit.entity.Entity[0]);
        """);
        source.insert("after Level/getEntities(EntityTypeTest<Entity, T>, AABB, Predicate<? super T>, List<? super T>, int)", """
            // Paper end - rewrite chunk system
        """);
        source.insert("before Level/ExplosionInteraction", """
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
