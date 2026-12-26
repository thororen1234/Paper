package io.papermc.paper.structural.shared;

import io.papermc.paper.structural.Source;

public final class EntityEdits {

    private EntityEdits() {
    }

    public static void addBoundingBoxAccess(final Source source) {
        source.replace("after Entity/isChunkLoaded()", "before Entity/<init>(EntityType<?>, Level)", """
            // CraftBukkit end
            // Paper start
            public final AABB getBoundingBoxAt(double x, double y, double z) {
                return this.dimensions.makeBoundingBox(x, y, z);
            }
            // Paper end

            // Paper start
            /**
             * Overriding this field will cause memory leaks.
             */
            private final boolean hardCollides;

            private static final java.util.Map<Class<? extends Entity>, Boolean> cachedOverrides = java.util.Collections.synchronizedMap(new java.util.WeakHashMap<>());
            {
                /* // Goodbye, broken on reobf...
                Boolean hardCollides = cachedOverrides.get(this.getClass());
                if (hardCollides == null) {
                    try {
                        java.lang.reflect.Method getHardCollisionBoxEntityMethod = Entity.class.getMethod("canCollideWith", Entity.class);
                        java.lang.reflect.Method hasHardCollisionBoxMethod = Entity.class.getMethod("canBeCollidedWith");
                        if (!this.getClass().getMethod(hasHardCollisionBoxMethod.getName(), hasHardCollisionBoxMethod.getParameterTypes()).equals(hasHardCollisionBoxMethod)
                                || !this.getClass().getMethod(getHardCollisionBoxEntityMethod.getName(), getHardCollisionBoxEntityMethod.getParameterTypes()).equals(getHardCollisionBoxEntityMethod)) {
                            hardCollides = Boolean.TRUE;
                        } else {
                            hardCollides = Boolean.FALSE;
                        }
                        cachedOverrides.put(this.getClass(), hardCollides);
                    }
                    catch (ThreadDeath thr) { throw thr; }
                    catch (Throwable thr) {
                        // shouldn't happen, just explode
                        throw new RuntimeException(thr);
                    }
                } */
                this.hardCollides = this instanceof Boat
                    || this instanceof net.minecraft.world.entity.monster.Shulker
                    || this instanceof net.minecraft.world.entity.vehicle.AbstractMinecart
                    || this.shouldHardCollide();
            }

            // plugins can override
            protected boolean shouldHardCollide() {
                return false;
            }

            public final boolean hardCollides() {
                return this.hardCollides;
            }

            public net.minecraft.server.level.FullChunkStatus chunkStatus;

            public int sectionX = Integer.MIN_VALUE;
            public int sectionY = Integer.MIN_VALUE;
            public int sectionZ = Integer.MIN_VALUE;

            public boolean updatingSectionStatus = false;
            // Paper end

        """);
    }

    public static void addOriginAccessors(final Source source) {
        source.insert("before Entity/getBukkitYaw()", """
            public void setOrigin(@javax.annotation.Nonnull Location location) {
                this.origin = location.toVector();
                this.originWorld = location.getWorld().getUID();
            }

            @javax.annotation.Nullable
            public org.bukkit.util.Vector getOriginVector() {
                return this.origin != null ? this.origin.clone() : null;
            }

            @javax.annotation.Nullable
            public UUID getOriginWorld() {
                return this.originWorld;
            }
            // Paper end - Entity origin API
            // Paper start - make end portalling safe
            public BlockPos portalBlock;
            public ServerLevel portalWorld;
            public void tickEndPortal() {
                BlockPos pos = this.portalBlock;
                ServerLevel world = this.portalWorld;
                this.portalBlock = null;
                this.portalWorld = null;

                if (pos == null || world == null || world != this.level) {
                    return;
                }

                if (this.isPassenger() || this.isVehicle() || !this.canChangeDimensions() || this.isRemoved() || !this.valid || !this.isAlive()) {
                    return;
                }

                ResourceKey<Level> resourcekey = world.getTypeKey() == LevelStem.END ? Level.OVERWORLD : Level.END; // CraftBukkit - SPIGOT-6152: send back to main overworld in custom ends
                ServerLevel worldserver = world.getServer().getLevel(resourcekey);

                org.bukkit.event.entity.EntityPortalEnterEvent event = new org.bukkit.event.entity.EntityPortalEnterEvent(this.getBukkitEntity(), new org.bukkit.Location(world.getWorld(), pos.getX(), pos.getY(), pos.getZ()));
                event.callEvent();

                if (this instanceof ServerPlayer) {
                    ((ServerPlayer) this).changeDimension(worldserver, PlayerTeleportEvent.TeleportCause.END_PORTAL);
                    return;
                }
                this.teleportTo(worldserver, null);
            }
            // Paper end - make end portalling safe
            // Paper start - optimise entity tracking
            final org.spigotmc.TrackingRange.TrackingRangeType trackingRangeType = org.spigotmc.TrackingRange.getTrackingRangeType(this);

            public boolean isLegacyTrackingEntity = false;

            public final void setLegacyTrackingEntity(final boolean isLegacyTrackingEntity) {
                this.isLegacyTrackingEntity = isLegacyTrackingEntity;
            }

            public final com.destroystokyo.paper.util.misc.PooledLinkedHashSets.PooledObjectLinkedOpenHashSet<ServerPlayer> getPlayersInTrackRange() {
                // determine highest range of passengers
                if (this.passengers.isEmpty()) {
                    return ((ServerLevel)this.level).getChunkSource().chunkMap.playerEntityTrackerTrackMaps[this.trackingRangeType.ordinal()]
                        .getObjectsInRange(MCUtil.getCoordinateKey(this));
                }
                Iterable<Entity> passengers = this.getIndirectPassengers();
                net.minecraft.server.level.ChunkMap chunkMap = ((ServerLevel)this.level).getChunkSource().chunkMap;
                org.spigotmc.TrackingRange.TrackingRangeType type = this.trackingRangeType;
                int range = chunkMap.getEntityTrackerRange(type.ordinal());

                for (Entity passenger : passengers) {
                    org.spigotmc.TrackingRange.TrackingRangeType passengerType = passenger.trackingRangeType;
                    int passengerRange = chunkMap.getEntityTrackerRange(passengerType.ordinal());
                    if (passengerRange > range) {
                        type = passengerType;
                        range = passengerRange;
                    }
                }

                return chunkMap.playerEntityTrackerTrackMaps[type.ordinal()].getObjectsInRange(MCUtil.getCoordinateKey(this));
            }
            // Paper end - optimise entity tracking
        """);
    }

    public static void addWatchdogDetails(final Source source) {
        source.insert("before Entity/move(MoverType, Vec3)", """
            // Paper start - detailed watchdog information
            public final Object posLock = new Object(); // Paper - log detailed entity tick information

            private Vec3 moveVector;
            private double moveStartX;
            private double moveStartY;
            private double moveStartZ;

            public final Vec3 getMoveVector() {
                return this.moveVector;
            }

            public final double getMoveStartX() {
                return this.moveStartX;
            }

            public final double getMoveStartY() {
                return this.moveStartY;
            }

            public final double getMoveStartZ() {
                return this.moveStartZ;
            }
            // Paper end - detailed watchdog information

        """);
    }

    public static void checkWallCollision(final Source source) {
        source.replace("before Entity/isInWall()/call move", "after Entity/isInWall()/call anyMatch", """
                    final BlockPos.MutableBlockPos tempPos = new BlockPos.MutableBlockPos();

                    final int minX = Mth.floor(axisalignedbb.minX);
                    final int minY = Mth.floor(axisalignedbb.minY);
                    final int minZ = Mth.floor(axisalignedbb.minZ);
                    final int maxX = Mth.floor(axisalignedbb.maxX);
                    final int maxY = Mth.floor(axisalignedbb.maxY);
                    final int maxZ = Mth.floor(axisalignedbb.maxZ);

                    final net.minecraft.server.level.ServerChunkCache chunkProvider = (net.minecraft.server.level.ServerChunkCache)this.level.getChunkSource();

                    long lastChunkKey = ChunkPos.INVALID_CHUNK_POS;
                    net.minecraft.world.level.chunk.LevelChunk lastChunk = null;
                    for (int fz = minZ; fz <= maxZ; ++fz) {
                        tempPos.setZ(fz);
                        for (int fx = minX; fx <= maxX; ++fx) {
                            final int newChunkX = fx >> 4;
                            final int newChunkZ = fz >> 4;
                            final net.minecraft.world.level.chunk.LevelChunk chunk = lastChunkKey == (lastChunkKey = io.papermc.paper.util.CoordinateUtils.getChunkKey(newChunkX, newChunkZ)) ?
                                lastChunk : (lastChunk = chunkProvider.getChunkAtIfLoadedImmediately(newChunkX, newChunkZ));
                            tempPos.setX(fx);
                            if (chunk == null) {
                                continue;
                            }
                            for (int fy = minY; fy <= maxY; ++fy) {
                                tempPos.setY(fy);

                                final BlockState state = chunk.getBlockState(tempPos);

                                if (state.emptyCollisionShape() || !state.isSuffocating(this.level, tempPos)) {
                                    continue;
                                }

                                // Yes, it does not use the Entity context stuff.
                                final VoxelShape collisionShape = state.getCollisionShape(this.level, tempPos);

                                if (collisionShape.isEmpty()) {
                                    continue;
                                }

                                final AABB toCollide = axisalignedbb.move(-(double)fx, -(double)fy, -(double)fz);

                                final AABB singleAABB = collisionShape.getSingleAABBRepresentation();
                                if (singleAABB != null) {
                                    if (io.papermc.paper.util.CollisionUtil.voxelShapeIntersect(singleAABB, toCollide)) {
                                        return true;
                                    }
                                    continue;
                                }

                                if (io.papermc.paper.util.CollisionUtil.voxelShapeIntersectNoEmpty(collisionShape, toCollide)) {
                                    return true;
                                }
                                continue;
                            }
                        }
                    }
                    // Paper end - optimise collisions
                    return false;
        """);
    }

    public static void fixPositionPrecision(final Source source) {
        source.insert("head Entity/setPosRaw(double, double, double)", """
                this.setPosRaw(x, y, z, false);
            }
            public final void setPosRaw(double x, double y, double z, boolean forceBoundingBoxUpdate) {
                // Paper start - rewrite chunk system
                if (this.updatingSectionStatus) {
                    LOGGER.error(
                        "Refusing to update position for entity " + this + " to position " + new Vec3(x, y, z)
                            + " since it is processing a section status update", new Throwable()
                    );
                    return;
                }
                // Paper end - rewrite chunk system
                if (!checkPosition(this, x, y, z)) {
                    return;
                }
                // Paper end - Block invalid positions and bounding box
                // Paper start - Fix MC-4
                if (this instanceof ItemEntity) {
                    if (io.papermc.paper.configuration.GlobalConfiguration.get().misc.fixEntityPositionDesync) {
                        // encode/decode from ClientboundMoveEntityPacket
                        x = Mth.lfloor(x * 4096.0) * (1 / 4096.0);
                        y = Mth.lfloor(y * 4096.0) * (1 / 4096.0);
                        z = Mth.lfloor(z * 4096.0) * (1 / 4096.0);
                    }
                }
                // Paper end - Fix MC-4
        """);
    }

    public static void loadOrigin(final Source source) {
        source.replace("after Entity/load(CompoundTag)/if [13/13]", "before Entity/load(CompoundTag)/throwable", """
                    // CraftBukkit end

                    // Paper start
                    ListTag originTag = nbt.getList("Paper.Origin", net.minecraft.nbt.Tag.TAG_DOUBLE);
                    if (!originTag.isEmpty()) {
                        UUID originWorld = null;
                        if (nbt.contains("Paper.OriginWorld")) {
                            originWorld = nbt.getUUID("Paper.OriginWorld");
                        } else if (this.level != null) {
                            originWorld = this.level.getWorld().getUID();
                        }
                        this.originWorld = originWorld;
                        origin = new org.bukkit.util.Vector(originTag.getDouble(0), originTag.getDouble(1), originTag.getDouble(2));
                    }

                    spawnedViaMobSpawner = nbt.getBoolean("Paper.FromMobSpawner"); // Restore entity's from mob spawner status
                    fromNetherPortal = nbt.getBoolean("Paper.FromNetherPortal");
                    if (nbt.contains("Paper.SpawnReason")) {
                        String spawnReasonName = nbt.getString("Paper.SpawnReason");
                        try {
                            spawnReason = org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.valueOf(spawnReasonName);
                        } catch (Exception ignored) {
                            LOGGER.error("Unknown SpawnReason " + spawnReasonName + " for " + this);
                        }
                    }
                    if (spawnReason == null) {
                        if (spawnedViaMobSpawner) {
                            spawnReason = org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.SPAWNER;
                        } else if (this instanceof Mob && (this instanceof net.minecraft.world.entity.animal.Animal || this instanceof net.minecraft.world.entity.animal.AbstractFish) && !((Mob) this).removeWhenFarAway(0.0)) {
                            if (!nbt.getBoolean("PersistenceRequired")) {
                                spawnReason = org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.NATURAL;
                            }
                        }
                    }
                    if (spawnReason == null) {
                        spawnReason = org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.DEFAULT;
                    }
                    if (nbt.contains("Paper.FreezeLock")) {
                        freezeLocked = nbt.getBoolean("Paper.FreezeLock");
                    }
                    // Paper end

        """);
    }

    public static void resolveBlockCollisions(final Source source) {
        source.replace("before Entity/collide(Vec3)/if [2/4]", "after Entity/collide(Vec3)/vec3d4", """
                if (io.papermc.paper.util.CollisionUtil.isEmpty(currBoundingBox)) {
                    return movement;
                }

                final List<AABB> potentialCollisionsBB = new java.util.ArrayList<>();
                final List<VoxelShape> potentialCollisionsVoxel = new java.util.ArrayList<>();
                final double stepHeight = (double)this.maxUpStep();
                final AABB collisionBox;
                final boolean onGround = this.onGround;

                if (xZero & zZero) {
                    if (movement.y > 0.0) {
                        collisionBox = io.papermc.paper.util.CollisionUtil.cutUpwards(currBoundingBox, movement.y);
                    } else {
                        collisionBox = io.papermc.paper.util.CollisionUtil.cutDownwards(currBoundingBox, movement.y);
                    }
                } else {
                    // note: xZero == false or zZero == false
                    if (stepHeight > 0.0 && (onGround || (movement.y < 0.0))) {
                        // don't bother getting the collisions if we don't need them.
                        if (movement.y <= 0.0) {
                            collisionBox = io.papermc.paper.util.CollisionUtil.expandUpwards(currBoundingBox.expandTowards(movement.x, movement.y, movement.z), stepHeight);
                        } else {
                            collisionBox = currBoundingBox.expandTowards(movement.x, Math.max(stepHeight, movement.y), movement.z);
                        }
                    } else {
                        collisionBox = currBoundingBox.expandTowards(movement.x, movement.y, movement.z);
                    }
                }

                io.papermc.paper.util.CollisionUtil.getCollisions(
                        world, this, collisionBox, potentialCollisionsVoxel, potentialCollisionsBB,
                        io.papermc.paper.util.CollisionUtil.COLLISION_FLAG_CHECK_BORDER,
                        null, null
                );

                if (potentialCollisionsVoxel.isEmpty() && potentialCollisionsBB.isEmpty()) {
                    return movement;
                }

                final Vec3 limitedMoveVector = io.papermc.paper.util.CollisionUtil.performCollisions(movement, currBoundingBox, potentialCollisionsVoxel, potentialCollisionsBB);

                if (stepHeight > 0.0
                        && (onGround || (limitedMoveVector.y != movement.y && movement.y < 0.0))
                        && (limitedMoveVector.x != movement.x || limitedMoveVector.z != movement.z)) {
                    Vec3 vec3d2 = io.papermc.paper.util.CollisionUtil.performCollisions(new Vec3(movement.x, stepHeight, movement.z), currBoundingBox, potentialCollisionsVoxel, potentialCollisionsBB);
                    final Vec3 vec3d3 = io.papermc.paper.util.CollisionUtil.performCollisions(new Vec3(0.0, stepHeight, 0.0), currBoundingBox.expandTowards(movement.x, 0.0, movement.z), potentialCollisionsVoxel, potentialCollisionsBB);

                    if (vec3d3.y < stepHeight) {
                        final Vec3 vec3d4 = io.papermc.paper.util.CollisionUtil.performCollisions(new Vec3(movement.x, 0.0D, movement.z), currBoundingBox.move(vec3d3), potentialCollisionsVoxel, potentialCollisionsBB).add(vec3d3);
        """);
    }

    public static void saveOrigin(final Source source) {
        source.insert("before Entity/saveWithoutId(CompoundTag, boolean)/return", """
                    // Paper start
                    if (this.origin != null) {
                        UUID originWorld = this.originWorld != null ? this.originWorld : this.level != null ? this.level.getWorld().getUID() : null;
                        if (originWorld != null) {
                            nbttagcompound.putUUID("Paper.OriginWorld", originWorld);
                        }
                        nbttagcompound.put("Paper.Origin", this.newDoubleList(origin.getX(), origin.getY(), origin.getZ()));
                    }
                    if (spawnReason != null) {
                        nbttagcompound.putString("Paper.SpawnReason", spawnReason.name());
                    }
                    // Save entity's from mob spawner status
                    if (spawnedViaMobSpawner) {
                        nbttagcompound.putBoolean("Paper.FromMobSpawner", true);
                    }
                    if (fromNetherPortal) {
                        nbttagcompound.putBoolean("Paper.FromNetherPortal", true);
                    }
                    if (freezeLocked) {
                        nbttagcompound.putBoolean("Paper.FreezeLock", true);
                    }
                    // Paper end
        """);
    }

    public static void shareRandom(final Source source) {
        source.insert("before Entity/bukkitEntity", """
            // Paper start - Share random for entities to make them more random
            public static RandomSource SHARED_RANDOM = new RandomRandomSource();
            private static final class RandomRandomSource extends java.util.Random implements net.minecraft.world.level.levelgen.BitRandomSource {
                private boolean locked = false;

                @Override
                public synchronized void setSeed(long seed) {
                    if (locked) {
                        LOGGER.error("Ignoring setSeed on Entity.SHARED_RANDOM", new Throwable());
                    } else {
                        super.setSeed(seed);
                        locked = true;
                    }
                }

                @Override
                public RandomSource fork() {
                    return new net.minecraft.world.level.levelgen.LegacyRandomSource(this.nextLong());
                }

                @Override
                public net.minecraft.world.level.levelgen.PositionalRandomFactory forkPositional() {
                    return new net.minecraft.world.level.levelgen.LegacyRandomSource.LegacyPositionalRandomFactory(this.nextLong());
                }

                // these below are added to fix reobf issues that I don't wanna deal with right now
                @Override
                public int next(int bits) {
                    return super.next(bits);
                }

                @Override
                public int nextInt(int origin, int bound) {
                    return net.minecraft.world.level.levelgen.BitRandomSource.super.nextInt(origin, bound);
                }

                @Override
                public long nextLong() {
                    return net.minecraft.world.level.levelgen.BitRandomSource.super.nextLong();
                }

                @Override
                public int nextInt() {
                    return net.minecraft.world.level.levelgen.BitRandomSource.super.nextInt();
                }

                @Override
                public int nextInt(int bound) {
                    return net.minecraft.world.level.levelgen.BitRandomSource.super.nextInt(bound);
                }

                @Override
                public boolean nextBoolean() {
                    return net.minecraft.world.level.levelgen.BitRandomSource.super.nextBoolean();
                }

                @Override
                public float nextFloat() {
                    return net.minecraft.world.level.levelgen.BitRandomSource.super.nextFloat();
                }

                @Override
                public double nextDouble() {
                    return net.minecraft.world.level.levelgen.BitRandomSource.super.nextDouble();
                }

                @Override
                public double nextGaussian() {
                    return super.nextGaussian();
                }
            }
            // Paper end - Share random for entities to make them more random
            public org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason spawnReason; // Paper - Entity#getEntitySpawnReason

            public boolean collisionLoadChunks = false; // Paper
        """);
    }

    public static void simplifyMovement(final Source source, final String start, final String end) {
        source.replace(start, end, """
                        // Paper start - remove expensive streams from here
                        boolean noneMatch = true;
                        AABB fireSearchBox = this.getBoundingBox().deflate(1.0E-6D);
                        {
                            int minX = Mth.floor(fireSearchBox.minX);
                            int minY = Mth.floor(fireSearchBox.minY);
                            int minZ = Mth.floor(fireSearchBox.minZ);
                            int maxX = Mth.floor(fireSearchBox.maxX);
                            int maxY = Mth.floor(fireSearchBox.maxY);
                            int maxZ = Mth.floor(fireSearchBox.maxZ);
                            fire_search_loop:
                            for (int fz = minZ; fz <= maxZ; ++fz) {
                                for (int fx = minX; fx <= maxX; ++fx) {
                                    for (int fy = minY; fy <= maxY; ++fy) {
                                        net.minecraft.world.level.chunk.LevelChunk chunk = (net.minecraft.world.level.chunk.LevelChunk)this.level.getChunkIfLoadedImmediately(fx >> 4, fz >> 4);
                                        if (chunk == null) {
                                            // Vanilla rets an empty stream if all the chunks are not loaded, so noneMatch will be true
                                            // even if we're in lava/fire
                                            noneMatch = true;
                                            break fire_search_loop;
                                        }
                                        if (!noneMatch) {
                                            // don't do get type, we already know we're in fire - we just need to check the chunks
                                            // loaded state
                                            continue;
                                        }

                                        BlockState type = chunk.getBlockStateFinal(fx, fy, fz);
                                        if (type.is(BlockTags.FIRE) || type.is(Blocks.LAVA)) {
                                            noneMatch = false;
                                            // can't break, we need to retain vanilla behavior by ensuring ALL chunks are loaded
                                        }
                                    }
                                }
                            }
                        }
                        if (noneMatch) {
                            // Paper end - remove expensive streams from here
        """);
    }

    public static void validatePosition(final Source source) {
        source.insert("before Entity/setPosRaw(double, double, double)", """
            // Paper start - Block invalid positions and bounding box
            public static boolean checkPosition(Entity entity, double newX, double newY, double newZ) {
                if (Double.isFinite(newX) && Double.isFinite(newY) && Double.isFinite(newZ)) {
                    return true;
                }

                String entityInfo;
                try {
                    entityInfo = entity.toString();
                } catch (Exception ex) {
                    entityInfo = "[Entity info unavailable] ";
                }
                LOGGER.error("New entity position is invalid! Tried to set invalid position ({},{},{}) for entity {} located at {}, entity info: {}", newX, newY, newZ, entity.getClass().getName(), entity.position, entityInfo, new Throwable());
                return false;
            }
        """);
    }
}
