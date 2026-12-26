package io.papermc.paper.transforms.net.minecraft.world.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Explosion implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("Explosion/<init>(Level, Entity, DamageSource, ExplosionDamageCalculator, double, double, double, float, boolean, Explosion.BlockInteraction, ParticleOptions, ParticleOptions, SoundEvent)/call explosion", """
                this.damageSource = damageSource == null ? world.damageSources().explosion(this) : damageSource; // CraftBukkit - handle source entity // Paper - revert to fix DamageSource API
        """);
        source.insert("after Explosion/<init>(Level, Entity, DamageSource, ExplosionDamageCalculator, double, double, double, float, boolean, Explosion.BlockInteraction, ParticleOptions, ParticleOptions, SoundEvent)", """

            // Paper start - optimise collisions
            private static final double[] CACHED_RAYS;
            static {
                final it.unimi.dsi.fastutil.doubles.DoubleArrayList rayCoords = new it.unimi.dsi.fastutil.doubles.DoubleArrayList();

                for (int x = 0; x <= 15; ++x) {
                    for (int y = 0; y <= 15; ++y) {
                        for (int z = 0; z <= 15; ++z) {
                            if ((x == 0 || x == 15) || (y == 0 || y == 15) || (z == 0 || z == 15)) {
                                double xDir = (double)((float)x / 15.0F * 2.0F - 1.0F);
                                double yDir = (double)((float)y / 15.0F * 2.0F - 1.0F);
                                double zDir = (double)((float)z / 15.0F * 2.0F - 1.0F);

                                double mag = Math.sqrt(
                                    xDir * xDir + yDir * yDir + zDir * zDir
                                );

                                rayCoords.add((xDir / mag) * (double)0.3F);
                                rayCoords.add((yDir / mag) * (double)0.3F);
                                rayCoords.add((zDir / mag) * (double)0.3F);
                            }
                        }
                    }
                }

                CACHED_RAYS = rayCoords.toDoubleArray();
            }

            private static final int CHUNK_CACHE_SHIFT = 2;
            private static final int CHUNK_CACHE_MASK = (1 << CHUNK_CACHE_SHIFT) - 1;
            private static final int CHUNK_CACHE_WIDTH = 1 << CHUNK_CACHE_SHIFT;

            private static final int BLOCK_EXPLOSION_CACHE_SHIFT = 3;
            private static final int BLOCK_EXPLOSION_CACHE_MASK = (1 << BLOCK_EXPLOSION_CACHE_SHIFT) - 1;
            private static final int BLOCK_EXPLOSION_CACHE_WIDTH = 1 << BLOCK_EXPLOSION_CACHE_SHIFT;

            // resistance = (res + 0.3F) * 0.3F;
            // so for resistance = 0, we need res = -0.3F
            private static final Float ZERO_RESISTANCE = Float.valueOf(-0.3f);
            private it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap<ExplosionBlockCache> blockCache = null;

            public static final class ExplosionBlockCache {

                public final long key;
                public final BlockPos immutablePos;
                public final BlockState blockState;
                public final FluidState fluidState;
                public final float resistance;
                public final boolean outOfWorld;
                public Boolean shouldExplode; // null -> not called yet
                public net.minecraft.world.phys.shapes.VoxelShape cachedCollisionShape;

                public ExplosionBlockCache(long key, BlockPos immutablePos, BlockState blockState, FluidState fluidState, float resistance,
                                           boolean outOfWorld) {
                    this.key = key;
                    this.immutablePos = immutablePos;
                    this.blockState = blockState;
                    this.fluidState = fluidState;
                    this.resistance = resistance;
                    this.outOfWorld = outOfWorld;
                }
            }

            private long[] chunkPosCache = null;
            private net.minecraft.world.level.chunk.LevelChunk[] chunkCache = null;

            private ExplosionBlockCache getOrCacheExplosionBlock(final int x, final int y, final int z,
                                                                 final long key, final boolean calculateResistance) {
                ExplosionBlockCache ret = this.blockCache.get(key);
                if (ret != null) {
                    return ret;
                }

                BlockPos pos = new BlockPos(x, y, z);

                if (!this.level.isInWorldBounds(pos)) {
                    ret = new ExplosionBlockCache(key, pos, null, null, 0.0f, true);
                } else {
                    net.minecraft.world.level.chunk.LevelChunk chunk;
                    long chunkKey = io.papermc.paper.util.CoordinateUtils.getChunkKey(x >> 4, z >> 4);
                    int chunkCacheKey = ((x >> 4) & CHUNK_CACHE_MASK) | (((z >> 4) << CHUNK_CACHE_SHIFT) & (CHUNK_CACHE_MASK << CHUNK_CACHE_SHIFT));
                    if (this.chunkPosCache[chunkCacheKey] == chunkKey) {
                        chunk = this.chunkCache[chunkCacheKey];
                    } else {
                        this.chunkPosCache[chunkCacheKey] = chunkKey;
                        this.chunkCache[chunkCacheKey] = chunk = this.level.getChunk(x >> 4, z >> 4);
                    }

                    BlockState blockState = chunk.getBlockStateFinal(x, y, z);
                    FluidState fluidState = blockState.getFluidState();

                    Optional<Float> resistance = !calculateResistance ? Optional.empty() : this.damageCalculator.getBlockExplosionResistance((Explosion)(Object)this, this.level, pos, blockState, fluidState);

                    ret = new ExplosionBlockCache(
                        key, pos, blockState, fluidState,
                        (resistance.orElse(ZERO_RESISTANCE).floatValue() + 0.3f) * 0.3f,
                        false
                    );
                }

                this.blockCache.put(key, ret);

                return ret;
            }

            private boolean clipsAnything(final Vec3 from, final Vec3 to,
                                          final io.papermc.paper.util.CollisionUtil.LazyEntityCollisionContext context,
                                          final ExplosionBlockCache[] blockCache,
                                          final BlockPos.MutableBlockPos currPos) {
                // assume that context.delegated = false
                final double adjX = io.papermc.paper.util.CollisionUtil.COLLISION_EPSILON * (from.x - to.x);
                final double adjY = io.papermc.paper.util.CollisionUtil.COLLISION_EPSILON * (from.y - to.y);
                final double adjZ = io.papermc.paper.util.CollisionUtil.COLLISION_EPSILON * (from.z - to.z);

                if (adjX == 0.0 && adjY == 0.0 && adjZ == 0.0) {
                    return false;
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

                for (;;) {
                    currPos.set(currX, currY, currZ);

                    // ClipContext.Block.COLLIDER -> BlockBehaviour.BlockStateBase::getCollisionShape
                    // ClipContext.Fluid.NONE -> ignore fluids

                    // read block from cache
                    final long key = BlockPos.asLong(currX, currY, currZ);

                    final int cacheKey =
                        (currX & BLOCK_EXPLOSION_CACHE_MASK) |
                            (currY & BLOCK_EXPLOSION_CACHE_MASK) << (BLOCK_EXPLOSION_CACHE_SHIFT) |
                            (currZ & BLOCK_EXPLOSION_CACHE_MASK) << (BLOCK_EXPLOSION_CACHE_SHIFT + BLOCK_EXPLOSION_CACHE_SHIFT);
                    ExplosionBlockCache cachedBlock = blockCache[cacheKey];
                    if (cachedBlock == null || cachedBlock.key != key) {
                        blockCache[cacheKey] = cachedBlock = this.getOrCacheExplosionBlock(currX, currY, currZ, key, false);
                    }

                    final BlockState blockState = cachedBlock.blockState;
                    if (blockState != null && !blockState.emptyCollisionShape()) {
                        net.minecraft.world.phys.shapes.VoxelShape collision = cachedBlock.cachedCollisionShape;
                        if (collision == null) {
                            collision = blockState.getConstantCollisionShape();
                            if (collision == null) {
                                collision = blockState.getCollisionShape(this.level, currPos, context);
                                if (!context.isDelegated()) {
                                    // if it was not delegated during this call, assume that for any future ones it will not be delegated
                                    // again, and cache the result
                                    cachedBlock.cachedCollisionShape = collision;
                                }
                            } else {
                                cachedBlock.cachedCollisionShape = collision;
                            }
                        }

                        if (!collision.isEmpty() && collision.clip(from, to, currPos) != null) {
                            return true;
                        }
                    }

                    if (normalizedCurrX > 1.0 && normalizedCurrY > 1.0 && normalizedCurrZ > 1.0) {
                        return false;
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

            private float getSeenFraction(final Vec3 source, final Entity target,
                                          final ExplosionBlockCache[] blockCache,
                                          final BlockPos.MutableBlockPos blockPos) {
                final AABB boundingBox = target.getBoundingBox();
                final double diffX = boundingBox.maxX - boundingBox.minX;
                final double diffY = boundingBox.maxY - boundingBox.minY;
                final double diffZ = boundingBox.maxZ - boundingBox.minZ;

                final double incX = 1.0 / (diffX * 2.0 + 1.0);
                final double incY = 1.0 / (diffY * 2.0 + 1.0);
                final double incZ = 1.0 / (diffZ * 2.0 + 1.0);

                if (incX < 0.0 || incY < 0.0 || incZ < 0.0) {
                    return 0.0f;
                }

                final double offX = (1.0 - Math.floor(1.0 / incX) * incX) * 0.5 + boundingBox.minX;
                final double offY = boundingBox.minY;
                final double offZ = (1.0 - Math.floor(1.0 / incZ) * incZ) * 0.5 + boundingBox.minZ;

                final io.papermc.paper.util.CollisionUtil.LazyEntityCollisionContext context = new io.papermc.paper.util.CollisionUtil.LazyEntityCollisionContext(target);

                int totalRays = 0;
                int missedRays = 0;

                for (double dx = 0.0; dx <= 1.0; dx += incX) {
                    final double fromX = Math.fma(dx, diffX, offX);
                    for (double dy = 0.0; dy <= 1.0; dy += incY) {
                        final double fromY = Math.fma(dy, diffY, offY);
                        for (double dz = 0.0; dz <= 1.0; dz += incZ) {
                            ++totalRays;

                            final Vec3 from = new Vec3(
                                fromX,
                                fromY,
                                Math.fma(dz, diffZ, offZ)
                            );

                            if (!this.clipsAnything(from, source, context, blockCache, blockPos)) {
                                ++missedRays;
                            }
                        }
                    }
                }

                return (float)missedRays / (float)totalRays;
            }
            // Paper end - optimise collisions
        """);
        source.replace("before Explosion/explode()/k", "after Explosion/explode()/d3", """
                // Paper start - optimise explosions
                this.blockCache = new it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap<>();
        """);
        source.replace("before Explosion/explode()/divide_assignment [1/6]", "before Explosion/explode()/f", """
                this.chunkPosCache = new long[CHUNK_CACHE_WIDTH * CHUNK_CACHE_WIDTH];
                java.util.Arrays.fill(this.chunkPosCache, ChunkPos.INVALID_CHUNK_POS);

                this.chunkCache = new net.minecraft.world.level.chunk.LevelChunk[CHUNK_CACHE_WIDTH * CHUNK_CACHE_WIDTH];

                final ExplosionBlockCache[] blockCache = new ExplosionBlockCache[BLOCK_EXPLOSION_CACHE_WIDTH * BLOCK_EXPLOSION_CACHE_WIDTH * BLOCK_EXPLOSION_CACHE_WIDTH];
                // use initial cache value that is most likely to be used: the source position
                final ExplosionBlockCache initialCache;
                {
                    final int blockX = Mth.floor(this.x);
                    final int blockY = Mth.floor(this.y);
                    final int blockZ = Mth.floor(this.z);

                    final long key = BlockPos.asLong(blockX, blockY, blockZ);

                    initialCache = this.getOrCacheExplosionBlock(blockX, blockY, blockZ, key, true);
                }
                // only ~1/3rd of the loop iterations in vanilla will result in a ray, as it is iterating the perimeter of
                // a 16x16x16 cube
                // we can cache the rays and their normals as well, so that we eliminate the excess iterations / checks and
                // calculations in one go
                // additional aggressive caching of block retrieval is very significant, as at low power (i.e tnt) most
                // block retrievals are not unique
                for (int ray = 0, len = CACHED_RAYS.length; ray < len;) {
                    {
                        {
                            {
                                ExplosionBlockCache cachedBlock = initialCache;

                                double d0 = CACHED_RAYS[ray];
                                double d1 = CACHED_RAYS[ray + 1];
                                double d2 = CACHED_RAYS[ray + 2];
                                ray += 3;
                                // Paper end - optimise explosions
        """);
        source.replace("after Explosion/explode()/f1", "after Explosion/explode()/fluid", """
                                    // Paper start - optimise explosions
                                    final int blockX = Mth.floor(d4);
                                    final int blockY = Mth.floor(d5);
                                    final int blockZ = Mth.floor(d6);
        """);
        source.replace("before Explosion/explode()/call isInWorldBounds", "before Explosion/explode()/break", """
                                    final long key = BlockPos.asLong(blockX, blockY, blockZ);

                                    if (cachedBlock.key != key) {
                                        final int cacheKey =
                                            (blockX & BLOCK_EXPLOSION_CACHE_MASK) |
                                                (blockY & BLOCK_EXPLOSION_CACHE_MASK) << (BLOCK_EXPLOSION_CACHE_SHIFT) |
                                                (blockZ & BLOCK_EXPLOSION_CACHE_MASK) << (BLOCK_EXPLOSION_CACHE_SHIFT + BLOCK_EXPLOSION_CACHE_SHIFT);
                                        cachedBlock = blockCache[cacheKey];
                                        if (cachedBlock == null || cachedBlock.key != key) {
                                            blockCache[cacheKey] = cachedBlock = this.getOrCacheExplosionBlock(blockX, blockY, blockZ, key, true);
                                        }
                                    }

                                    if (cachedBlock.outOfWorld) {
        """);
        source.replace("Explosion/explode()/optional", """
                                    BlockPos blockposition = cachedBlock.immutablePos;
                                    BlockState iblockdata = cachedBlock.blockState;
                                    // Paper end - optimise explosions
        """);
        source.replace("before Explosion/explode()/call isPresent", "after Explosion/explode()/call get", """
                                    if (!iblockdata.isDestroyable()) continue; // Paper
                                    // Paper - optimise explosions

                                    f -= cachedBlock.resistance; // Paper - optimise explosions

                                    if (f > 0.0F && cachedBlock.shouldExplode == null) { // Paper - optimise explosions
                                        // Paper start - optimise explosions
                                        // note: we expect shouldBlockExplode to be pure with respect to power, as Vanilla currently is.
                                        // basically, it is unused, which allows us to cache the result
                                        final boolean shouldExplode = this.damageCalculator.shouldBlockExplode(this, this.level, cachedBlock.immutablePos, cachedBlock.blockState, f);
                                        cachedBlock.shouldExplode = shouldExplode ? Boolean.TRUE : Boolean.FALSE;
                                        if (shouldExplode && (this.fire || !cachedBlock.blockState.isAir())) {
                                        // Paper end - optimise explosions
                                        set.add(blockposition);
                                        // Paper start - prevent headless pistons from forming
                                        if (!io.papermc.paper.configuration.GlobalConfiguration.get().unsupportedSettings.allowHeadlessPistons && iblockdata.getBlock() == Blocks.MOVING_PISTON) {
                                            net.minecraft.world.level.block.entity.BlockEntity extension = this.level.getBlockEntity(blockposition);
                                            if (extension instanceof net.minecraft.world.level.block.piston.PistonMovingBlockEntity blockEntity && blockEntity.isSourcePiston()) {
                                               net.minecraft.core.Direction direction = iblockdata.getValue(net.minecraft.world.level.block.piston.PistonHeadBlock.FACING);
                                               set.add(blockposition.relative(direction.getOpposite()));
                                            }
                                        }
                                        // Paper end - prevent headless pistons from forming
                                        } // Paper - optimise explosions
        """);
        source.replace("before Explosion/explode()/call shouldBlockExplode", "tail Explosion/explode()/block [7/26]", """
                                    d4 += d0; // Paper - optimise explosions
                                    d5 += d1; // Paper - optimise explosions
                                    d6 += d2; // Paper - optimise explosions
        """);
        source.replace("after Explosion/explode()/k1", "after Explosion/explode()/list", """
                List<Entity> list = this.level.getEntities(this.source, new AABB((double) i, (double) l, (double) j1, (double) j, (double) i1, (double) k1), (com.google.common.base.Predicate<Entity>) entity -> entity.isAlive() && !entity.isSpectator()); // Paper - Fix lag from explosions processing dead entities
        """);
        source.insert("after Explosion/explode()/iterator", """

                final BlockPos.MutableBlockPos blockPos = new BlockPos.MutableBlockPos(); // Paper - optimise explosions
        """);
        source.replace("after Explosion/explode()/call contains", "tail Explosion/explode()/block [19/26]", """
                                                entityComplexPart.hurt(this.damageSource, this.damageCalculator.getEntityDamageAmount(this, entityComplexPart, getSeenFraction(vec3d, entityComplexPart, blockCache, blockPos))); // Paper - actually optimise explosions and use the right entity to calculate the damage
        """);
        source.replace("head Explosion/explode()/block [20/26]", "tail Explosion/explode()/block [20/26]", """
                                        entity.hurt(this.damageSource, this.damageCalculator.getEntityDamageAmount(this, entity, getSeenFraction(vec3d, entity, blockCache, blockPos))); // Paper - actually optimise explosions
        """);
        source.replace("Explosion/explode()/d12", """
                                double d12 = (1.0D - d7) * this.getBlockDensity(vec3d, entity, blockCache, blockPos); // Paper - Optimize explosions
        """);
        source.replace("Explosion/explode()/call getExplosionKnockbackAfterDampener", """
                                    d13 = entity instanceof Player && level.paperConfig().environment.disableExplosionKnockback ? 0 : ProtectionEnchantment.getExplosionKnockbackAfterDampener(entityliving, d12); // Paper - Option to disable explosion knockback
        """);
        source.replace("Explosion/explode()/call isCancelled", """
                                    // Paper start - call EntityKnockbackByEntityEvent for explosions
                                    vec3d1 = (event.isCancelled()) ? Vec3.ZERO : new Vec3(event.getFinalKnockback().getX(), event.getFinalKnockback().getY(), event.getFinalKnockback().getZ()).subtract(entity.getDeltaMovement()); // changes on this line fix a bug where vec3d1 wasn't reassigned with the "change", but instead the final deltaMovement
                                    if (this.damageSource.getEntity() != null || this.source != null) {
                                        final org.bukkit.entity.Entity hitBy = this.damageSource.getEntity() != null ? this.damageSource.getEntity().getBukkitEntity() : this.source.getBukkitEntity();
                                        com.destroystokyo.paper.event.entity.EntityKnockbackByEntityEvent paperEvent = new com.destroystokyo.paper.event.entity.EntityKnockbackByEntityEvent(((LivingEntity) entity).getBukkitLivingEntity(), hitBy, (float) event.getForce(), org.bukkit.craftbukkit.util.CraftVector.toBukkit(vec3d1));
                                        if (!paperEvent.callEvent()) {
                                            continue;
                                        }
                                        vec3d1 = org.bukkit.craftbukkit.util.CraftVector.toNMS(paperEvent.getAcceleration());
                                    }
                                    // Paper end - call EntityKnockbackByEntityEvent for explosions
        """);
        source.replace("before Explosion/explode()/call isCreative", "before Explosion/explode()/call put", """
                                    if (!entityhuman.isSpectator() && (!entityhuman.isCreative() || !entityhuman.getAbilities().flying) && !level.paperConfig().environment.disableExplosionKnockback) { // Paper - Option to disable explosion knockback
        """);
        source.insert("tail Explosion/explode()", """
                this.blockCache = null; // Paper - optimise explosions
                this.chunkPosCache = null; // Paper - optimise explosions
                this.chunkCache = null; // Paper - optimise explosions
        """);
        source.replace("Explosion/finalizeExplosion(boolean)/new BlockExplodeEvent", """
                        BlockExplodeEvent event = new BlockExplodeEvent(location.getBlock(), blockList, this.yield, this.damageSource.explodedBlockState); // Paper - add exploded state
        """);
        source.insert("tail Explosion", """
            // Paper start - Optimize explosions
            private float getBlockDensity(Vec3 vec3d, Entity entity, ExplosionBlockCache[] blockCache, BlockPos.MutableBlockPos blockPos) { // Paper - optimise explosions
                if (!this.level.paperConfig().environment.optimizeExplosions) {
                    return this.getSeenFraction(vec3d, entity, blockCache, blockPos); // Paper - optimise explosions
                }
                CacheKey key = new CacheKey(this, entity.getBoundingBox());
                Float blockDensity = this.level.explosionDensityCache.get(key);
                if (blockDensity == null) {
                    blockDensity = this.getSeenFraction(vec3d, entity, blockCache, blockPos); // Paper - optimise explosions;
                    this.level.explosionDensityCache.put(key, blockDensity);
                }

                return blockDensity;
            }

            static class CacheKey {
                private final Level world;
                private final double posX, posY, posZ;
                private final double minX, minY, minZ;
                private final double maxX, maxY, maxZ;

                public CacheKey(Explosion explosion, AABB aabb) {
                    this.world = explosion.level;
                    this.posX = explosion.x;
                    this.posY = explosion.y;
                    this.posZ = explosion.z;
                    this.minX = aabb.minX;
                    this.minY = aabb.minY;
                    this.minZ = aabb.minZ;
                    this.maxX = aabb.maxX;
                    this.maxY = aabb.maxY;
                    this.maxZ = aabb.maxZ;
                }

                @Override
                public boolean equals(Object o) {
                    if (this == o) return true;
                    if (o == null || getClass() != o.getClass()) return false;

                    CacheKey cacheKey = (CacheKey) o;

                    if (Double.compare(cacheKey.posX, posX) != 0) return false;
                    if (Double.compare(cacheKey.posY, posY) != 0) return false;
                    if (Double.compare(cacheKey.posZ, posZ) != 0) return false;
                    if (Double.compare(cacheKey.minX, minX) != 0) return false;
                    if (Double.compare(cacheKey.minY, minY) != 0) return false;
                    if (Double.compare(cacheKey.minZ, minZ) != 0) return false;
                    if (Double.compare(cacheKey.maxX, maxX) != 0) return false;
                    if (Double.compare(cacheKey.maxY, maxY) != 0) return false;
                    if (Double.compare(cacheKey.maxZ, maxZ) != 0) return false;
                    return world.equals(cacheKey.world);
                }

                @Override
                public int hashCode() {
                    int result;
                    long temp;
                    result = world.hashCode();
                    temp = Double.doubleToLongBits(posX);
                    result = 31 * result + (int) (temp ^ (temp >>> 32));
                    temp = Double.doubleToLongBits(posY);
                    result = 31 * result + (int) (temp ^ (temp >>> 32));
                    temp = Double.doubleToLongBits(posZ);
                    result = 31 * result + (int) (temp ^ (temp >>> 32));
                    temp = Double.doubleToLongBits(minX);
                    result = 31 * result + (int) (temp ^ (temp >>> 32));
                    temp = Double.doubleToLongBits(minY);
                    result = 31 * result + (int) (temp ^ (temp >>> 32));
                    temp = Double.doubleToLongBits(minZ);
                    result = 31 * result + (int) (temp ^ (temp >>> 32));
                    temp = Double.doubleToLongBits(maxX);
                    result = 31 * result + (int) (temp ^ (temp >>> 32));
                    temp = Double.doubleToLongBits(maxY);
                    result = 31 * result + (int) (temp ^ (temp >>> 32));
                    temp = Double.doubleToLongBits(maxZ);
                    result = 31 * result + (int) (temp ^ (temp >>> 32));
                    return result;
                }
            }
            // Paper end
        """);
    }
}
