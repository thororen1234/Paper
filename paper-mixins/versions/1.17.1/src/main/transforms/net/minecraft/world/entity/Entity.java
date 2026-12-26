package io.papermc.paper.transforms.net.minecraft.world.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Entity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access ResourceLocation", """
        import net.minecraft.server.MCUtil;
        """);
        source.insert("before access ServerLevel", """
        import net.minecraft.server.level.ServerChunkCache;
        """);
        source.insert("before access ItemEntity", """
        import net.minecraft.world.entity.animal.AbstractFish;
        import net.minecraft.world.entity.animal.Animal;
        """);
        source.replace("after access Vehicle", "after access spigotmc", "");
        source.replace("before Entity", "head Entity", """
        public abstract class Entity implements Nameable, EntityAccess, CommandSource, net.minecraft.server.KeyedObject { // Paper
        """);
        source.insert("after Entity/CURRENT_LEVEL", """
            public boolean preserveMotion = true; // Paper - keep initial motion on first setPositionRotation
        """);
        source.insert("before Entity/bukkitEntity", """
            // Paper start
            public static Random SHARED_RANDOM = new Random() {
                private boolean locked = false;
                @Override
                public synchronized void setSeed(long seed) {
                    if (locked) {
                        LogManager.getLogger().error("Ignoring setSeed on Entity.SHARED_RANDOM", new Throwable());
                    } else {
                        super.setSeed(seed);
                        locked = true;
                    }
                }
            };
            public org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason spawnReason;
            // Paper end

            public com.destroystokyo.paper.loottable.PaperLootableInventoryData lootableData; // Paper
            public boolean collisionLoadChunks = false; // Paper
        """);
        source.insert("before Entity/getBukkitEntity()", """
            public net.minecraft.server.level.ChunkMap.TrackedEntity tracker; // Paper
            public Throwable addedToWorldStack; // Paper - entity debug
        """);
        source.replace("Entity/yRot", """
            public float yRot; // Paper - private->public
        """);
        source.replace("Entity/tickTimer", """
            // Paper start
            @javax.annotation.Nullable
            private org.bukkit.util.Vector origin;
            @javax.annotation.Nullable
            private UUID originWorld;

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
            // Paper end
        """);
        source.insert("after Entity/activatedTick", """
            public long activatedImmunityTick = Integer.MIN_VALUE; // Paper
            public boolean isTemporarilyActive = false; // Paper
            public boolean spawnedViaMobSpawner; // Paper - Yes this name is similar to above, upstream took the better one
            public boolean fromNetherPortal; // Paper
            protected int numCollisions = 0; // Paper
        """);
        source.replace("after Entity/isChunkLoaded()", "before Entity/<init>(EntityType<?>, Level)", """
            // CraftBukkit end
            // Paper start
            public final AABB getBoundingBoxAt(double x, double y, double z) {
                return this.dimensions.makeBoundingBox(x, y, z);
            }
            // Paper end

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

                ResourceKey<Level> resourcekey = world.getTypeKey() == DimensionType.END_LOCATION ? Level.OVERWORLD : Level.END; // CraftBukkit - SPIGOT-6152: send back to main overworld in custom ends
                ServerLevel worldserver = world.getServer().getLevel(resourcekey);

                org.bukkit.event.entity.EntityPortalEnterEvent event = new org.bukkit.event.entity.EntityPortalEnterEvent(this.getBukkitEntity(), new org.bukkit.Location(world.getWorld(), pos.getX(), pos.getY(), pos.getZ()));
                event.callEvent();

                if (this instanceof ServerPlayer) {
                    ((ServerPlayer)this).changeDimension(worldserver, PlayerTeleportEvent.TeleportCause.END_PORTAL);
                    return;
                }
                this.teleportTo(worldserver, null);
            }
            // Paper end - make end portalling safe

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

            public net.minecraft.server.level.ChunkHolder.FullChunkStatus chunkStatus;

            public int sectionX = Integer.MIN_VALUE;
            public int sectionY = Integer.MIN_VALUE;
            public int sectionZ = Integer.MIN_VALUE;
            // Paper end

        """);
        source.replace("Entity/<init>(EntityType<?>, Level)/new Random", """
                this.random = SHARED_RANDOM; // Paper
        """);
        source.replace("head Entity/setPos(double, double, double)", "tail Entity/setPos(double, double, double)", """
                this.setPosRaw(x, y, z, true); // Paper - force bounding box update
                // this.setBoundingBox(this.makeBoundingBox()); // Paper - move into setPositionRaw
        """);
        source.replace("before Entity/postTick()/if", "after Entity/postTick()/instance_of", """
                if (!(this instanceof ServerPlayer) && this.isAlive()) { // Paper - don't attempt to teleport dead entities
        """);
        source.replace("head Entity/checkOutOfWorld()", "after Entity/checkOutOfWorld()/minus", """
                // Paper start - Configurable nether ceiling damage
                if (this.getY() < (double) (this.level.getMinBuildHeight() - 64) || (this.level.getWorld().getEnvironment() == org.bukkit.World.Environment.NETHER
                    && level.paperConfig.doNetherTopVoidDamage()
                    && this.getY() >= this.level.paperConfig.netherVoidTopDamageHeight)) {
                    // Paper end
        """);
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
        source.replace("head Entity/move(MoverType, Vec3)", "after Entity/move(MoverType, Vec3)/call startTiming", """
                // Paper start - detailed watchdog information
                io.papermc.paper.util.TickThread.ensureTickThread("Cannot move an entity off-main");
                synchronized (this.posLock) {
                    this.moveStartX = this.getX();
                    this.moveStartY = this.getY();
                    this.moveStartZ = this.getZ();
                    this.moveVector = movement;
                }
                try {
                // Paper end - detailed watchdog information
        """);
        source.insert("before Entity/move(MoverType, Vec3)/call limitPistonMovement", """
                        this.activatedTick = Math.max(this.activatedTick, MinecraftServer.currentTick + 20); // Paper
                        this.activatedImmunityTick = Math.max(this.activatedImmunityTick, MinecraftServer.currentTick + 20);   // Paper
        """);
        source.insert("after Entity/move(MoverType, Vec3)/if [4/26]", """
                    // Paper start - ignore movement changes while inactive.
                    if (isTemporarilyActive && !(this instanceof ItemEntity || this instanceof net.minecraft.world.entity.vehicle.AbstractMinecart) && movement == getDeltaMovement() && movementType == MoverType.SELF) {
                        setDeltaMovement(Vec3.ZERO);
                        this.level.getProfiler().pop();
                        return;
                    }
                    // Paper end
        """);
        source.replace("before Entity/move(MoverType, Vec3)/iblockdata1", "before Entity/move(MoverType, Vec3)/int_literal", """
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

                                        BlockState type = chunk.getType(fx, fy, fz);
                                        if (type.is((Tag) BlockTags.FIRE) || type.is(Blocks.LAVA)) {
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
        source.replace("before Entity/move(MoverType, Vec3)/call stopTiming", "tail Entity/move(MoverType, Vec3)", """
                // Paper start - detailed watchdog information
                } finally {
                    synchronized (this.posLock) { // Paper
                        this.moveVector = null;
                    } // Paper
                }
                // Paper end - detailed watchdog information
        """);
        source.replace("before Entity/collide(Vec3)", "after Entity/collide(Vec3)/flag3", """
            private Vec3 collide(Vec3 moveVector) {
                // Paper start - optimise collisions
                // This is a copy of vanilla's except that it uses strictly AABB math
                if (moveVector.x == 0.0 && moveVector.y == 0.0 && moveVector.z == 0.0) {
                    return moveVector;
                }
        """);
        source.replace("before Entity/collide(Vec3)/float_literal", "after Entity/collide(Vec3)/vec3d3", """
                final Level world = this.level;
                final AABB currBoundingBox = this.getBoundingBox();
        """);
        source.replace("before Entity/collide(Vec3)/if [2/4]", "after Entity/collide(Vec3)/vec3d4", """
                if (io.papermc.paper.util.CollisionUtil.isEmpty(currBoundingBox)) {
                    return moveVector;
                }
        """);
        source.replace("before Entity/collide(Vec3)/if [3/4]", "after Entity/collide(Vec3)/assignment", """
                final List<AABB> potentialCollisions = io.papermc.paper.util.CachedLists.getTempCollisionList();
                try {
                    final double stepHeight = (double)this.maxUpStep;
                    final AABB collisionBox;

                    if (moveVector.x == 0.0 && moveVector.z == 0.0 && moveVector.y != 0.0) {
                        if (moveVector.y > 0.0) {
                            collisionBox = io.papermc.paper.util.CollisionUtil.cutUpwards(currBoundingBox, moveVector.y);
                        } else {
                            collisionBox = io.papermc.paper.util.CollisionUtil.cutDownwards(currBoundingBox, moveVector.y);
                        }
                    } else {
                        if (stepHeight > 0.0 && (this.onGround || (moveVector.y < 0.0)) && (moveVector.x != 0.0 || moveVector.z != 0.0)) {
                            // don't bother getting the collisions if we don't need them.
                            if (moveVector.y <= 0.0) {
                                collisionBox = io.papermc.paper.util.CollisionUtil.expandUpwards(currBoundingBox.expandTowards(moveVector.x, moveVector.y, moveVector.z), stepHeight);
                            } else {
                                collisionBox = currBoundingBox.expandTowards(moveVector.x, Math.max(stepHeight, moveVector.y), moveVector.z);
                            }
                        } else {
                            collisionBox = currBoundingBox.expandTowards(moveVector.x, moveVector.y, moveVector.z);
        """);
        source.replace("before Entity/collide(Vec3)/if [4/4]", "after Entity/collide(Vec3)/plus", """
                    io.papermc.paper.util.CollisionUtil.getCollisions(world, this, collisionBox, potentialCollisions, false, true,
                        false, false, null, null);

                    if (io.papermc.paper.util.CollisionUtil.isCollidingWithBorderEdge(world.getWorldBorder(), collisionBox)) {
                        io.papermc.paper.util.CollisionUtil.addBoxesToIfIntersects(world.getWorldBorder().getCollisionShape(), collisionBox, potentialCollisions);
        """);
        source.insert("after Entity/collide(Vec3)/if [4/4]", """

                    final Vec3 limitedMoveVector = io.papermc.paper.util.CollisionUtil.performCollisions(moveVector, currBoundingBox, potentialCollisions);

                    if (stepHeight > 0.0
                        && (this.onGround || (limitedMoveVector.y != moveVector.y && moveVector.y < 0.0))
                        && (limitedMoveVector.x != moveVector.x || limitedMoveVector.z != moveVector.z)) {
                        Vec3 vec3d2 = io.papermc.paper.util.CollisionUtil.performCollisions(new Vec3(moveVector.x, stepHeight, moveVector.z), currBoundingBox, potentialCollisions);
                        final Vec3 vec3d3 = io.papermc.paper.util.CollisionUtil.performCollisions(new Vec3(0.0, stepHeight, 0.0), currBoundingBox.expandTowards(moveVector.x, 0.0, moveVector.z), potentialCollisions);

                        if (vec3d3.y < stepHeight) {
                            final Vec3 vec3d4 = io.papermc.paper.util.CollisionUtil.performCollisions(new Vec3(moveVector.x, 0.0D, moveVector.z), currBoundingBox.move(vec3d3), potentialCollisions).add(vec3d3);

                            if (vec3d4.horizontalDistanceSqr() > vec3d2.horizontalDistanceSqr()) {
                                vec3d2 = vec3d4;
                            }
                        }

                        if (vec3d2.horizontalDistanceSqr() > limitedMoveVector.horizontalDistanceSqr()) {
                            return vec3d2.add(io.papermc.paper.util.CollisionUtil.performCollisions(new Vec3(0.0D, -vec3d2.y + moveVector.y, 0.0D), currBoundingBox.move(vec3d2), potentialCollisions));
                        }

                        return limitedMoveVector;
                    } else {
                        return limitedMoveVector;
                    }
                } finally {
                    io.papermc.paper.util.CachedLists.returnTempCollisionList(potentialCollisions);
        """);
        source.replace("after Entity/collide(Vec3)/if [1/4]", "tail Entity/collide(Vec3)", """
                // Paper end - optimise collisions
        """);
        source.insert("tail Entity/absMoveTo(double, double, double, float, float)", """
                this.setYHeadRot(yaw); // Paper - Update head rotation
        """);
        source.insert("head Entity/moveTo(double, double, double, float, float)", """
                // Paper - cancel entity velocity if teleported
                if (!preserveMotion) {
                    this.deltaMovement = Vec3.ZERO;
                } else {
                    this.preserveMotion = false;
                }
                // Paper end
        """);
        source.insert("tail Entity/moveTo(double, double, double, float, float)", """
                this.setYHeadRot(yaw); // Paper - Update head rotation
        """);
        source.insert("before Entity/push(Entity)/d0", """
                        if (this.level.paperConfig.onlyPlayersCollide && !(entity instanceof ServerPlayer || this instanceof ServerPlayer)) return; // Paper
        """);
        source.insert("head Entity/isPushable()", """
                // Paper start
                return isCollidable(false);
            }

            public boolean isCollidable(boolean ignoreClimbing) {
                // Paper end
        """);
        source.insert("before Entity/save(CompoundTag)", """
            // Paper start - Entity serialization api
            public boolean serializeEntity(CompoundTag compound) {
                List<Entity> pass = new java.util.ArrayList<>(this.getPassengers());
                this.passengers = ImmutableList.of();
                boolean result = save(compound);
                this.passengers = ImmutableList.copyOf(pass);
                return result;
            }
            // Paper end
        """);
        source.insert("before Entity/saveWithoutId(CompoundTag)/return", """
                    // Paper start - Save the entity's origin location
                    if (this.origin != null) {
                        UUID originWorld = this.originWorld != null ? this.originWorld : this.level != null ? this.level.getWorld().getUID() : null;
                        if (originWorld != null) {
                            nbt.putUUID("Paper.OriginWorld", originWorld);
                        }
                        nbt.put("Paper.Origin", this.newDoubleList(origin.getX(), origin.getY(), origin.getZ()));
                    }
                    if (spawnReason != null) {
                        nbt.putString("Paper.SpawnReason", spawnReason.name());
                    }
                    // Save entity's from mob spawner status
                    if (spawnedViaMobSpawner) {
                        nbt.putBoolean("Paper.FromMobSpawner", true);
                    }
                    if (fromNetherPortal) {
                        nbt.putBoolean("Paper.FromNetherPortal", true);
                    }
                    // Paper end
        """);
        source.replace("Entity/load(CompoundTag)/if [12/13]", """
                        // Paper start - Move player to spawn point if spawn in unloaded world
        //                if (bworld == null) {
        //                    bworld = ((org.bukkit.craftbukkit.CraftServer) server).getServer().getWorldServer(World.OVERWORLD).getWorld();
        //                }
                        // Paper end - Move player to spawn point if spawn in unloaded world
        """);
        source.replace("after Entity/load(CompoundTag)/if [13/13]", "before Entity/load(CompoundTag)/throwable", """
                    // CraftBukkit end

                    // Paper start - Restore the entity's origin location
                    ListTag originTag = nbt.getList("Paper.Origin", 6);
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
                            LogManager.getLogger().error("Unknown SpawnReason " + spawnReasonName + " for " + this);
                        }
                    }
                    if (spawnReason == null) {
                        if (spawnedViaMobSpawner) {
                            spawnReason = org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.SPAWNER;
                        } else if (this instanceof Mob && (this instanceof Animal || this instanceof AbstractFish) && !((Mob) this).removeWhenFarAway(0.0)) {
                            if (!nbt.getBoolean("PersistenceRequired")) {
                                spawnReason = org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.NATURAL;
                            }
                        }
                    }
                    if (spawnReason == null) {
                        spawnReason = org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.DEFAULT;
                    }
                    // Paper end

        """);
        source.insert("before Entity/getEncodeId()", """
            // Paper start
            private ResourceLocation entityKey;
            private String entityKeyString;

            @Override
            public ResourceLocation getMinecraftKey() {
                if (entityKey == null) {
                    this.entityKey = EntityType.getKey(this.getType());
                    this.entityKeyString = this.entityKey != null ? this.entityKey.toString() : null;
                }
                return entityKey;
            }

            @Override
            public String getMinecraftKeyString() {
                getMinecraftKey(); // Try to load if it doesn't exists. see: https://github.com/PaperMC/Paper/issues/1280
                return entityKeyString;
            }
        """);
        source.replace("before Entity/getEncodeId()/return", "tail Entity/getEncodeId()", """
                return entitytypes != null && entitytypes.canSerialize() ? getMinecraftKeyString() : null;
                // Paper end
        """);
        source.replace("Entity/spawnAtLocation(ItemStack, float)/call add", """
                        ((net.minecraft.world.entity.LivingEntity) this).drops.add(org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(stack)); // Paper - mirror so we can destroy it later
        """);
        source.replace("Entity/spawnAtLocation(ItemStack, float)/plus", """
                    ItemEntity entityitem = new ItemEntity(this.level, this.getX(), this.getY() + (double) yOffset, this.getZ(), stack.copy()); // Paper - clone so we can destroy original
                    stack.setCount(0); // Paper - destroy this item - if this ever leaks due to game bugs, ensure it doesn't dupe
        """);
        source.replace("before Entity/isInWall()/iblockdata", "after Entity/isInWall()/call findAny", """
                    // Paper start
                    return io.papermc.paper.util.CollisionUtil.getCollisionsForBlocksOrWorldBorder(this.level, this, axisalignedbb, null,
                        false, false, false, true, (iblockdata, blockposition) -> {
                            return iblockdata.isSuffocating(this.level, blockposition);
                    });
                    // Paper end
        """);
        source.replace("before Entity/canCollideWith(Entity)", "head Entity/canCollideWith(Entity)", """
            public boolean canCollideWith(Entity other) { // Paper - diff on change, hard colliding entities override this - TODO CHECK ON UPDATE - AbstractMinecart/Boat override
        """);
        source.replace("before Entity/canBeCollidedWith()", "head Entity/canBeCollidedWith()", """
            public boolean canBeCollidedWith() { // Paper - diff on change, hard colliding entities override this TODO CHECK ON UPDATE - Boat/Shulker override
        """);
        source.replace("before Entity/removeVehicle()", "head Entity/removeVehicle()", """
            // Paper start
            public void removeVehicle() { stopRiding(false); }
            public void stopRiding(boolean suppressCancellation) {
            // Paper end
        """);
        source.replace("Entity/removeVehicle()/logical_complement", """
                    if (!entity.removePassenger(this, suppressCancellation)) this.vehicle = entity; // CraftBukkit // Paper
        """);
        source.insert("head Entity/addPassenger(Entity)", """
                if (entity == this) throw new IllegalArgumentException("Entities cannot become a passenger of themselves"); // Paper - issue 572
        """);
        source.replace("before Entity/removePassenger(Entity)", "head Entity/removePassenger(Entity)", """
            // Paper start
            protected boolean removePassenger(Entity entity) { return removePassenger(entity, false);}
            protected boolean removePassenger(Entity entity, boolean suppressCancellation) { // CraftBukkit
                // Paper end
        """);
        source.replace("after Entity/removePassenger(Entity)/type_cast [2/5]", "after Entity/removePassenger(Entity)/type_cast [3/5]", """
                                (LivingEntity) entity.getBukkitEntity(), !suppressCancellation // Paper
        """);
        source.replace("Entity/removePassenger(Entity)/new org.spigotmc.event.entity.EntityDismountEvent", """
                    org.spigotmc.event.entity.EntityDismountEvent event = new org.spigotmc.event.entity.EntityDismountEvent(entity.getBukkitEntity(), this.getBukkitEntity(), !suppressCancellation); // Paper
        """);
        source.insert("after Entity/handleNetherPortal()/call processPortalCooldown", """
                    this.tickEndPortal(); // Paper - make end portalling safe
        """);
        source.insert("head Entity/getTeam()/block", """
                if (!this.level.paperConfig.nonPlayerEntitiesOnScoreboards && !(this instanceof Player)) { return null; } // Paper
        """);
        source.replace("head Entity/toString()", "tail Entity/toString()", """
                return String.format(Locale.ROOT, "%s['%s'/%d, uuid='%s', l='%s', x=%.2f, y=%.2f, z=%.2f, cpos=%s, tl=%d, v=%b, rR=%s]", new Object[] { this.getClass().getSimpleName(), this.getName().getString(), Integer.valueOf(this.id), this.uuid.toString(), this.level == null ? "~NULL~" : this.level.toString(), Double.valueOf(this.getX()), Double.valueOf(this.getY()), Double.valueOf(this.getZ()), this.chunkPosition(), this.tickCount, this.valid, this.removalReason}); // Paper - add more information
        """);
        source.insert("before Entity/teleportTo(ServerLevel, BlockPos)/call isRemoved", """
                // Paper start - fix bad state entities causing dupes
                if (!isAlive() || !valid) {
                    LOGGER.warn("Illegal Entity Teleport " + this + " to " + worldserver + ":" + location, new Throwable());
                    return null;
                }
                // Paper end
        """);
        source.insert("before Entity/teleportTo(ServerLevel, BlockPos)/call unRide", """

                        // Paper start - Call EntityPortalExitEvent
                        CraftEntity bukkitEntity = this.getBukkitEntity();
                        Vec3 position = shapedetectorshape.pos;
                        float yaw = shapedetectorshape.yRot;
                        float pitch = bukkitEntity.getLocation().getPitch(); // Keep entity pitch as per moveTo line below
                        Vec3 velocity = shapedetectorshape.speed;
                        org.bukkit.event.entity.EntityPortalExitEvent event = new org.bukkit.event.entity.EntityPortalExitEvent(bukkitEntity,
                            bukkitEntity.getLocation(), new Location(worldserver.getWorld(), position.x, position.y, position.z, yaw, pitch),
                            bukkitEntity.getVelocity(), org.bukkit.craftbukkit.util.CraftVector.toBukkit(shapedetectorshape.speed));
                        if (event.callEvent() && event.getTo() != null && this.isAlive()) {
                            worldserver = ((CraftWorld) event.getTo().getWorld()).getHandle();
                            position = new Vec3(event.getTo().getX(), event.getTo().getY(), event.getTo().getZ());
                            yaw = event.getTo().getYaw();
                            pitch = event.getTo().getPitch();
                            velocity = org.bukkit.craftbukkit.util.CraftVector.toNMS(event.getAfter());
                        }
                        // Paper end

        """);
        source.insert("before Entity/teleportTo(ServerLevel, BlockPos)/entity", """
                        // Paper start - Change lead drop timing to prevent dupe
                        if (this instanceof Mob) {
                            ((Mob) this).dropLeash(true, true); // Paper drop lead
                        }
                        // Paper end
        """);
        source.replace("before Entity/teleportTo(ServerLevel, BlockPos)/call moveTo", "after Entity/teleportTo(ServerLevel, BlockPos)/call setDeltaMovement", """
                            entity.moveTo(position.x, position.y, position.z, yaw, pitch); // Paper - use EntityPortalExitEvent values
                            entity.setDeltaMovement(velocity); // Paper - use EntityPortalExitEvent values
        """);
        source.replace("after Entity/teleportTo(ServerLevel, BlockPos)/access bukkitEntity", "after Entity/teleportTo(ServerLevel, BlockPos)/if [6/6]", "");
        source.replace("Entity/findDimensionEntryPoint(ServerLevel)/conditional_expression", """
                        // Paper start
                        int portalSearchRadius = destination.paperConfig.portalSearchRadius;
                        if (level.paperConfig.portalSearchVanillaDimensionScaling && flag2) { // == THE_NETHER
                            portalSearchRadius = (int) (portalSearchRadius / destination.dimensionType().coordinateScale());
                        }
                        // Paper end
                        CraftPortalEvent event = this.callPortalEvent(this, destination, blockposition, PlayerTeleportEvent.TeleportCause.NETHER_PORTAL, portalSearchRadius, destination.paperConfig.portalCreateRadius); // Paper start - configurable portal radius
        """);
        source.insert("before Entity/findDimensionEntryPoint(ServerLevel)/access END_SPAWN_POINT", """
                        // Paper start - Ensure spawn chunk is always loaded before calculating Y coordinate
                        this.level.getChunkAt(((ServerLevel) this.level).getSharedSpawnPos());
                        // Paper end
        """);
        source.replace("head Entity/canChangeDimensions()", "tail Entity/canChangeDimensions()", """
                return isAlive() && valid; // Paper
        """);
        source.insert("head Entity/getIndirectPassengersStream()", """
                if (this.passengers.isEmpty()) { return Stream.of(); } // Paper
        """);
        source.insert("head Entity/getSelfAndPassengers()/block", """
                if (this.passengers.isEmpty()) { return Stream.of(this); } // Paper
        """);
        source.insert("head Entity/getPassengersAndSelf()/block", """
                if (this.passengers.isEmpty()) { return Stream.of(this); } // Paper
        """);
        source.insert("head Entity/getIndirectPassengers()", """
                // Paper start - rewrite this method
                if (this.passengers.isEmpty()) { return ImmutableList.of(); }
                ImmutableList.Builder<Entity> indirectPassengers = ImmutableList.builder();
                for (Entity passenger : this.passengers) {
                    indirectPassengers.add(passenger);
                    indirectPassengers.addAll(passenger.getIndirectPassengers());
                }
                return indirectPassengers.build();
            }
            private Iterable<Entity> getIndirectPassengers_old() {
                // Paper end
        """);
        source.insert("head Entity/hasExactlyOnePlayerPassenger()", """
                if (this.passengers.isEmpty()) { return false; } // Paper
        """);
        source.insert("head Entity/setDeltaMovement(Vec3)", """
                synchronized (this.posLock) { // Paper
        """);
        source.insert("tail Entity/setDeltaMovement(Vec3)", """
                } // Paper
        """);
        source.insert("head Entity/setPosRaw(double, double, double)", """
                // Paper start
                this.setPosRaw(x, y, z, false);
            }
            public final void setPosRaw(double x, double y, double z, boolean forceBoundingBoxUpdate) {
                // Paper end
                // Paper start - fix MC-4
                if (this instanceof ItemEntity) {
                    if (com.destroystokyo.paper.PaperConfig.fixEntityPositionDesync) {
                        // encode/decode from PacketPlayOutEntity
                        x = Mth.lfloor(x * 4096.0D) * (1 / 4096.0D);
                        y = Mth.lfloor(y * 4096.0D) * (1 / 4096.0D);
                        z = Mth.lfloor(z * 4096.0D) * (1 / 4096.0D);
                    }
                }
                // Paper end - fix MC-4
        """);
        source.insert("before Entity/setPosRaw(double, double, double)/new Vec3", """
                    synchronized (this.posLock) { // Paper
        """);
        source.insert("before Entity/setPosRaw(double, double, double)/i", """
                    } // Paper
        """);
        source.insert("tail Entity/setPosRaw(double, double, double)", """
                // Paper start - never allow AABB to become desynced from position
                // hanging has its own special logic
                if (!(this instanceof net.minecraft.world.entity.decoration.HangingEntity) && (forceBoundingBoxUpdate || this.position.x != x || this.position.y != y || this.position.z != z)) {
                    this.setBoundingBox(this.makeBoundingBox());
                }
                // Paper end
        """);
        source.insert("tail Entity", """

            // Paper start
            public static int nextEntityId() {
                return ENTITY_COUNTER.incrementAndGet();
            }

            public boolean isTicking() {
                return ((ServerChunkCache) level.getChunkSource()).isPositionTicking(this);
            }
            // Paper end
        """);
    }
}
