package io.papermc.paper.transforms.net.minecraft.world.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Entity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before Entity", "after Entity/use Nameable", """
        public abstract class Entity implements SyncedDataHolder, Nameable, EntityAccess, ScoreHolder, ca.spottedleaf.moonrise.patches.chunk_system.entity.ChunkSystemEntity, ca.spottedleaf.moonrise.patches.entity_tracker.EntityTrackerEntity {  // Paper - rewrite chunk system // Paper - optimise entity tracker

            // CraftBukkit start
            private static final int CURRENT_LEVEL = 2;
            public boolean preserveMotion = true; // Paper - Fix Entity Teleportation and cancel velocity if teleported; keep initial motion on first setPositionRotation
            static boolean isLevelAtLeast(CompoundTag tag, int level) {
                return tag.contains("Bukkit.updateLevel") && tag.getInt("Bukkit.updateLevel") >= level;
            }

            // Paper start - Share random for entities to make them more random
            public static RandomSource SHARED_RANDOM = new RandomRandomSource();
            // Paper start - replace random
            private static final class RandomRandomSource extends ca.spottedleaf.moonrise.common.util.ThreadUnsafeRandom {
                public RandomRandomSource() {
                    this(net.minecraft.world.level.levelgen.RandomSupport.generateUniqueSeed());
                }

                public RandomRandomSource(long seed) {
                    super(seed);
                }

                // Paper end - replace random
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

                // Paper - replace random
            }
            // Paper end - Share random for entities to make them more random
            public org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason spawnReason; // Paper - Entity#getEntitySpawnReason

            public boolean collisionLoadChunks = false; // Paper
            private org.bukkit.craftbukkit.entity.CraftEntity bukkitEntity;

            public org.bukkit.craftbukkit.entity.CraftEntity getBukkitEntity() {
                if (this.bukkitEntity == null) {
                    // Paper start - Folia schedulers
                    synchronized (this) {
                        if (this.bukkitEntity == null) {
                            return this.bukkitEntity = org.bukkit.craftbukkit.entity.CraftEntity.getEntity(this.level.getCraftServer(), this);
                        }
                    }
                    // Paper end - Folia schedulers
                }
                return this.bukkitEntity;
            }
            // Paper start
            public org.bukkit.craftbukkit.entity.CraftEntity getBukkitEntityRaw() {
                return this.bukkitEntity;
            }
            // Paper end

        """);
        source.replace("Entity/random", """
            public final RandomSource random = SHARED_RANDOM; // Paper - Share random for entities to make them more random
        """);
        source.replace("Entity/tags", """
            private final Set<String> tags = new io.papermc.paper.util.SizeLimitedSet<>(new it.unimi.dsi.fastutil.objects.ObjectOpenHashSet<>(), MAX_ENTITY_TAG_COUNT); // Paper - fully limit tag size - replace set impl
        """);
        source.insert("after Entity/use LongSet", """
            // CraftBukkit start
            public boolean forceDrops;
            public boolean persist = true;
            public boolean visibleByDefault = true;
            public boolean valid;
            public boolean inWorld = false;
            public boolean generation;
            public int maxAirTicks = this.getDefaultMaxAirSupply(); // CraftBukkit - SPIGOT-6907: re-implement LivingEntity#setMaximumAir()
            @Nullable // Paper - Refresh ProjectileSource for projectiles
            public org.bukkit.projectiles.ProjectileSource projectileSource; // For projectiles only
            public boolean lastDamageCancelled; // SPIGOT-5339, SPIGOT-6252, SPIGOT-6777: Keep track if the event was canceled
            public boolean persistentInvisibility = false;
            public BlockPos lastLavaContact;
            // Marks an entity, that it was removed by a plugin via Entity#remove
            // Main use case currently is for SPIGOT-7487, preventing dropping of leash when leash is removed
            public boolean pluginRemoved = false;
            protected int numCollisions = 0; // Paper - Cap entity collisions
            public boolean fromNetherPortal; // Paper - Add option to nerf pigmen from nether portals
            public boolean spawnedViaMobSpawner; // Paper - Yes this name is similar to above, upstream took the better one
            // Paper start - Entity origin API
            @javax.annotation.Nullable
            private org.bukkit.util.Vector origin;
            @javax.annotation.Nullable
            private UUID originWorld;
            public boolean freezeLocked = false; // Paper - Freeze Tick Lock API
            public boolean fixedPose = false; // Paper - Expand Pose API
            private final int despawnTime; // Paper - entity despawn time limit
            public final io.papermc.paper.entity.activation.ActivationType activationType = io.papermc.paper.entity.activation.ActivationType.activationTypeFor(this); // Paper - EAR 2/tracking ranges
            // Paper start - EAR 2
            public final boolean defaultActivationState;
            public long activatedTick = Integer.MIN_VALUE;
            public boolean isTemporarilyActive;
            public long activatedImmunityTick = Integer.MIN_VALUE;

            public void inactiveTick() {
            }
            // Paper end - EAR 2

            public void setOrigin(@javax.annotation.Nonnull org.bukkit.Location location) {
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
            public float getBukkitYaw() {
                return this.yRot;
            }

            public boolean isChunkLoaded() {
                return this.level.hasChunk((int) Math.floor(this.getX()) >> 4, (int) Math.floor(this.getZ()) >> 4);
            }
            // CraftBukkit end
            // Paper start
            public final AABB getBoundingBoxAt(double x, double y, double z) {
                return this.dimensions.makeBoundingBox(x, y, z);
            }
            // Paper end
            // Paper start - rewrite chunk system
            private final boolean isHardColliding = this.moonrise$isHardCollidingUncached();
            private net.minecraft.server.level.FullChunkStatus chunkStatus;
            private ca.spottedleaf.moonrise.patches.chunk_system.level.chunk.ChunkData chunkData;
            private int sectionX = Integer.MIN_VALUE;
            private int sectionY = Integer.MIN_VALUE;
            private int sectionZ = Integer.MIN_VALUE;
            private boolean updatingSectionStatus;

            @Override
            public final boolean moonrise$isHardColliding() {
                return this.isHardColliding;
            }

            @Override
            public final net.minecraft.server.level.FullChunkStatus moonrise$getChunkStatus() {
                return this.chunkStatus;
            }

            @Override
            public final void moonrise$setChunkStatus(final net.minecraft.server.level.FullChunkStatus status) {
                this.chunkStatus = status;
            }

            @Override
            public final ca.spottedleaf.moonrise.patches.chunk_system.level.chunk.ChunkData moonrise$getChunkData() {
                return this.chunkData;
            }

            @Override
            public final void moonrise$setChunkData(final ca.spottedleaf.moonrise.patches.chunk_system.level.chunk.ChunkData chunkData) {
                this.chunkData = chunkData;
            }

            @Override
            public final int moonrise$getSectionX() {
                return this.sectionX;
            }

            @Override
            public final void moonrise$setSectionX(final int x) {
                this.sectionX = x;
            }

            @Override
            public final int moonrise$getSectionY() {
                return this.sectionY;
            }

            @Override
            public final void moonrise$setSectionY(final int y) {
                this.sectionY = y;
            }

            @Override
            public final int moonrise$getSectionZ() {
                return this.sectionZ;
            }

            @Override
            public final void moonrise$setSectionZ(final int z) {
                this.sectionZ = z;
            }

            @Override
            public final boolean moonrise$isUpdatingSectionStatus() {
                return this.updatingSectionStatus;
            }

            @Override
            public final void moonrise$setUpdatingSectionStatus(final boolean to) {
                this.updatingSectionStatus = to;
            }

            @Override
            public final boolean moonrise$hasAnyPlayerPassengers() {
                if (this.passengers.isEmpty()) {
                    return false;
                }
                return this.getIndirectPassengersStream().anyMatch((entity) -> entity instanceof Player);
            }
            // Paper end - rewrite chunk system
            // Paper start - optimise collisions
            private static float[] calculateStepHeights(final AABB box, final List<VoxelShape> voxels, final List<AABB> aabbs, final float stepHeight,
                                                        final float collidedY) {
                final FloatArraySet ret = new FloatArraySet();

                for (int i = 0, len = voxels.size(); i < len; ++i) {
                    final VoxelShape shape = voxels.get(i);

                    final double[] yCoords = ((ca.spottedleaf.moonrise.patches.collisions.shape.CollisionVoxelShape)shape).moonrise$rootCoordinatesY();
                    final double yOffset = ((ca.spottedleaf.moonrise.patches.collisions.shape.CollisionVoxelShape)shape).moonrise$offsetY();

                    for (final double yUnoffset : yCoords) {
                        final double y = yUnoffset + yOffset;

                        final float step = (float)(y - box.minY);

                        if (step > stepHeight) {
                            break;
                        }

                        if (step < 0.0f || !(step != collidedY)) {
                            continue;
                        }

                        ret.add(step);
                    }
                }

                for (int i = 0, len = aabbs.size(); i < len; ++i) {
                    final AABB shape = aabbs.get(i);

                    final float step1 = (float)(shape.minY - box.minY);
                    final float step2 = (float)(shape.maxY - box.minY);

                    if (!(step1 < 0.0f) && step1 != collidedY && !(step1 > stepHeight)) {
                        ret.add(step1);
                    }

                    if (!(step2 < 0.0f) && step2 != collidedY && !(step2 > stepHeight)) {
                        ret.add(step2);
                    }
                }

                final float[] steps = ret.toFloatArray();
                FloatArrays.unstableSort(steps);
                return steps;
            }
            // Paper end - optimise collisions
            // Paper start - optimise entity tracker
            private net.minecraft.server.level.ChunkMap.TrackedEntity trackedEntity;

            @Override
            public final net.minecraft.server.level.ChunkMap.TrackedEntity moonrise$getTrackedEntity() {
                return this.trackedEntity;
            }

            @Override
            public final void moonrise$setTrackedEntity(final net.minecraft.server.level.ChunkMap.TrackedEntity trackedEntity) {
                this.trackedEntity = trackedEntity;
            }

            private static void collectIndirectPassengers(final List<Entity> into, final List<Entity> from) {
                for (final Entity passenger : from) {
                    into.add(passenger);
                    collectIndirectPassengers(into, ((Entity)(Object)passenger).passengers);
                }
            }
            // Paper end - optimise entity tracker
        """);
        source.insert("before Entity/<init>(EntityType<?>, Level)/builder", """
                // Paper start - EAR 2
                if (level != null) {
                    this.defaultActivationState = io.papermc.paper.entity.activation.ActivationRange.initializeEntityActivationState(this, level.spigotConfig);
                } else {
                    this.defaultActivationState = false;
                }
                // Paper end - EAR 2
        """);
        source.insert("tail Entity/<init>(EntityType<?>, Level)", """
                this.despawnTime = type == EntityType.PLAYER ? -1 : level.paperConfig().entities.spawning.despawnTime.getOrDefault(type, io.papermc.paper.configuration.type.number.IntOr.Disabled.DISABLED).or(-1); // Paper - entity despawn time limit
        """);
        source.insert("before Entity/isSpectator()", """
            // CraftBukkit start - SPIGOT-6907: re-implement LivingEntity#setMaximumAir()
            public int getDefaultMaxAirSupply() {
                return Entity.TOTAL_AIR_SUPPLY;
            }
            // CraftBukkit end

        """);
        source.replace("head Entity/addTag(String)", "tail Entity/addTag(String)", """
                return this.tags.add(tag); // Paper - fully limit tag size - replace set impl
        """);
        source.replace("head Entity/kill(ServerLevel)", "after Entity/kill(ServerLevel)/use Entity", """
                this.remove(Entity.RemovalReason.KILLED, org.bukkit.event.entity.EntityRemoveEvent.Cause.DEATH); // CraftBukkit - add Bukkit remove cause
        """);
        source.replace("head Entity/discard()", "tail Entity/discard()", """
                // CraftBukkit start - add Bukkit remove cause
                this.discard(null);
            }

            public final void discard(org.bukkit.event.entity.EntityRemoveEvent.Cause cause) {
                this.remove(Entity.RemovalReason.DISCARDED, cause);
                // CraftBukkit end
        """);
        source.insert("before Entity/equals(Object)", """
            // CraftBukkit start
            public void refreshEntityData(ServerPlayer to) {
                List<SynchedEntityData.DataValue<?>> list = this.entityData.packAll(); // Paper - Update EVERYTHING not just not default

                if (list != null && to.getBukkitEntity().canSee(this.getBukkitEntity())) { // Paper
                    to.connection.send(new net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket(this.getId(), list));
                }
            }
            // CraftBukkit end
            // Paper start
            // This method should only be used if the data of an entity could have become desynced
            // due to interactions on the client.
            public void resendPossiblyDesyncedEntityData(net.minecraft.server.level.ServerPlayer player) {
                if (player.getBukkitEntity().canSee(this.getBukkitEntity())) {
                    ServerLevel world = (net.minecraft.server.level.ServerLevel)this.level();
                    net.minecraft.server.level.ChunkMap.TrackedEntity tracker = world == null ? null : world.getChunkSource().chunkMap.entityMap.get(this.getId());
                    if (tracker == null) {
                        return;
                    }
                    final net.minecraft.server.level.ServerEntity serverEntity = tracker.serverEntity;
                    final List<net.minecraft.network.protocol.Packet<? super net.minecraft.network.protocol.game.ClientGamePacketListener>> list = new java.util.ArrayList<>();
                    serverEntity.sendPairingData(player, list::add);
                    player.connection.send(new net.minecraft.network.protocol.game.ClientboundBundlePacket(list));
                }
            }

            // This method allows you to specifically resend certain data accessor keys to the client
            public void resendPossiblyDesyncedDataValues(List<EntityDataAccessor<?>> keys, ServerPlayer to) {
                if (!to.getBukkitEntity().canSee(this.getBukkitEntity())) {
                    return;
                }

                final List<SynchedEntityData.DataValue<?>> values = new java.util.ArrayList<>(keys.size());
                for (final EntityDataAccessor<?> key : keys) {
                    final SynchedEntityData.DataItem<?> synchedValue = this.entityData.getItem(key);
                    values.add(synchedValue.value());
                }

                to.connection.send(new net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket(this.id, values));
            }
            // Paper end

        """);
        source.replace("head Entity/remove(Entity.RemovalReason)", "tail Entity/remove(Entity.RemovalReason)", """
                // CraftBukkit start - add Bukkit remove cause
                this.setRemoved(reason, null);
            }

            public void remove(Entity.RemovalReason reason, org.bukkit.event.entity.EntityRemoveEvent.Cause eventCause) {
                this.setRemoved(reason, eventCause);
                // CraftBukkit end
        """);
        source.insert("head Entity/setPose(Pose)", """
                if (this.fixedPose) return; // Paper - Expand Pose API
                // CraftBukkit start
                if (pose == this.getPose()) {
                    return;
                }
                // Paper start - Don't fire sync event during generation
                if (!this.generation) {
                    this.level.getCraftServer().getPluginManager().callEvent(new org.bukkit.event.entity.EntityPoseChangeEvent(this.getBukkitEntity(), org.bukkit.entity.Pose.values()[pose.ordinal()]));
                }
                // Paper end - Don't fire sync event during generation
                // CraftBukkit end
        """);
        source.insert("head Entity/setRot(float, float)", """
                // CraftBukkit start - yaw was sometimes set to NaN, so we need to set it back to 0
                if (Float.isNaN(yRot)) {
                    yRot = 0;
                }

                if (yRot == Float.POSITIVE_INFINITY || yRot == Float.NEGATIVE_INFINITY) {
                    if (this instanceof ServerPlayer) {
                        this.level.getCraftServer().getLogger().warning(this.getScoreboardName() + " was caught trying to crash the server with an invalid yaw");
                        ((org.bukkit.craftbukkit.entity.CraftPlayer) this.getBukkitEntity()).kickPlayer("Infinite yaw (Hacking?)");
                    }
                    yRot = 0;
                }

                // pitch was sometimes set to NaN, so we need to set it back to 0
                if (Float.isNaN(xRot)) {
                    xRot = 0;
                }

                if (xRot == Float.POSITIVE_INFINITY || xRot == Float.NEGATIVE_INFINITY) {
                    if (this instanceof ServerPlayer) {
                        this.level.getCraftServer().getLogger().warning(this.getScoreboardName() + " was caught trying to crash the server with an invalid pitch");
                        ((org.bukkit.craftbukkit.entity.CraftPlayer) this.getBukkitEntity()).kickPlayer("Infinite pitch (Hacking?)");
                    }
                    xRot = 0;
                }
                // CraftBukkit end
        """);
        source.replace("head Entity/setPos(double, double, double)", "tail Entity/setPos(double, double, double)", """
                this.setPosRaw(x, y, z, true); // Paper - Block invalid positions and bounding box; force update
                // this.setBoundingBox(this.makeBoundingBox()); // Paper - Block invalid positions and bounding box; move into setPosRaw
        """);
        source.insert("head Entity/tick()", """
                // Paper start - entity despawn time limit
                if (this.despawnTime >= 0 && this.tickCount >= this.despawnTime) {
                    this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.DESPAWN);
                    return;
                }
                // Paper end - entity despawn time limit
        """);
        source.insert("before Entity/baseTick()", """
            // CraftBukkit start
            public void postTick() {
                // No clean way to break out of ticking once the entity has been copied to a new world, so instead we move the portalling later in the tick cycle
                if (!(this instanceof ServerPlayer) && this.isAlive()) { // Paper - don't attempt to teleport dead entities
                    this.handlePortal();
                }
            }
            // CraftBukkit end

        """);
        source.insert("before Entity/baseTick()/access inBlockState", """
                if (firstTick && this instanceof net.minecraft.world.entity.NeutralMob neutralMob) neutralMob.tickInitialPersistentAnger(level); // Paper - Prevent entity loading causing async lookups
        """);
        source.replace("Entity/baseTick()/call handlePortal", """
                if (this instanceof ServerPlayer) this.handlePortal(); // CraftBukkit - // Moved up to postTick
        """);
        source.replace("Entity/baseTick()/call getTicksFrozen", """
                        if (this.getTicksFrozen() > 0 && !this.freezeLocked) { // Paper - Freeze Tick Lock API
        """);
        source.insert("after Entity/baseTick()/access fallDistance", """
                    // CraftBukkit start
                } else {
                    this.lastLavaContact = null;
                    // CraftBukkit end
        """);
        source.replace("head Entity/checkBelowWorld()", "after Entity/checkBelowWorld()/minus", """
                if (!this.level.getWorld().isVoidDamageEnabled()) return; // Paper - check if void damage is enabled on the world
                // Paper start - Configurable nether ceiling damage
                if (this.getY() < (this.level.getMinY() + this.level.getWorld().getVoidDamageMinBuildHeightOffset()) || (this.level.getWorld().getEnvironment() == org.bukkit.World.Environment.NETHER // Paper - use configured min build height offset
                    && this.level.paperConfig().environment.netherCeilingVoidDamageHeight.test(v -> this.getY() >= v)
                    && (!(this instanceof Player player) || !player.getAbilities().invulnerable))) {
                    // Paper end - Configurable nether ceiling damage
        """);
        source.replace("Entity/lavaHurt()/call igniteForSeconds", """
                    // CraftBukkit start - Fallen in lava TODO: this event spams!
                    if (this instanceof net.minecraft.world.entity.LivingEntity && this.remainingFireTicks <= 0) {
                        // not on fire yet
                        org.bukkit.block.Block damager = (this.lastLavaContact == null) ? null : org.bukkit.craftbukkit.block.CraftBlock.at(this.level, this.lastLavaContact);
                        org.bukkit.entity.Entity damagee = this.getBukkitEntity();
                        org.bukkit.event.entity.EntityCombustEvent combustEvent = new org.bukkit.event.entity.EntityCombustByBlockEvent(damager, damagee, 15);
                        this.level.getCraftServer().getPluginManager().callEvent(combustEvent);

                        if (!combustEvent.isCancelled()) {
                            this.igniteForSeconds(combustEvent.getDuration(), false);
                        }
                    } else {
                        // This will be called every single tick the entity is in lava, so don't throw an event
                        this.igniteForSeconds(15.0F, false);
                    }
                    // CraftBukkit end
        """);
        source.replace("Entity/lavaHurt()/call lava", """
                        && this.hurtServer(serverLevel, this.damageSources().lava().directBlock(this.level, this.lastLavaContact), 4.0F) // CraftBukkit - we also don't throw an event unless the object in lava is living, to save on some event calls
        """);
        source.replace("head Entity/igniteForSeconds(float)", "tail Entity/igniteForSeconds(float)", """
                // CraftBukkit start
                this.igniteForSeconds(seconds, true);
            }

            public final void igniteForSeconds(float f, boolean callEvent) {
                if (callEvent) {
                    org.bukkit.event.entity.EntityCombustEvent event = new org.bukkit.event.entity.EntityCombustEvent(this.getBukkitEntity(), f);
                    this.level.getCraftServer().getPluginManager().callEvent(event);

                    if (event.isCancelled()) {
                        return;
                    }

                    f = event.getDuration();
                }
                // CraftBukkit end
                this.igniteForTicks(Mth.floor(f * 20.0F));
        """);
        source.replace("head Entity/onBelowWorld()", "tail Entity/onBelowWorld()", """
                this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.OUT_OF_WORLD); // CraftBukkit - add Bukkit remove cause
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
        source.insert("head Entity/move(MoverType, Vec3)", """
                final Vec3 originalMovement = movement; // Paper - Expose pre-collision velocity
                // Paper start - detailed watchdog information
                ca.spottedleaf.moonrise.common.util.TickThread.ensureTickThread("Cannot move an entity off-main");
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
                        this.activatedTick = Math.max(this.activatedTick, MinecraftServer.currentTick + 20); // Paper - EAR 2
                        this.activatedImmunityTick = Math.max(this.activatedImmunityTick, MinecraftServer.currentTick + 20);   // Paper - EAR 2
        """);
        source.insert("after Entity/move(MoverType, Vec3)/if [4/16]", """
                    // Paper start - ignore movement changes while inactive.
                    if (isTemporarilyActive && !(this instanceof ItemEntity) && movement == getDeltaMovement() && type == MoverType.SELF) {
                        setDeltaMovement(Vec3.ZERO);
                        profilerFiller.pop();
                        return;
                    }
                    // Paper end
        """);
        source.insert("before Entity/move(MoverType, Vec3)/if [15/16]", """
                        // CraftBukkit start
                        if (this.horizontalCollision && this.getBukkitEntity() instanceof org.bukkit.entity.Vehicle) {
                            org.bukkit.entity.Vehicle vehicle = (org.bukkit.entity.Vehicle) this.getBukkitEntity();
                            org.bukkit.block.Block bl = this.level.getWorld().getBlockAt(Mth.floor(this.getX()), Mth.floor(this.getY()), Mth.floor(this.getZ()));

                            if (movement.x > vec3.x) {
                                bl = bl.getRelative(org.bukkit.block.BlockFace.EAST);
                            } else if (movement.x < vec3.x) {
                                bl = bl.getRelative(org.bukkit.block.BlockFace.WEST);
                            } else if (movement.z > vec3.z) {
                                bl = bl.getRelative(org.bukkit.block.BlockFace.SOUTH);
                            } else if (movement.z < vec3.z) {
                                bl = bl.getRelative(org.bukkit.block.BlockFace.NORTH);
                            }

                            if (!bl.getType().isAir()) {
                                org.bukkit.event.vehicle.VehicleBlockCollisionEvent event = new org.bukkit.event.vehicle.VehicleBlockCollisionEvent(vehicle, bl, org.bukkit.craftbukkit.util.CraftVector.toBukkit(originalMovement)); // Paper - Expose pre-collision velocity
                                this.level.getCraftServer().getPluginManager().callEvent(event);
                            }
                        }
                        // CraftBukkit end

        """);
        source.insert("tail Entity/move(MoverType, Vec3)", """
                // Paper start - detailed watchdog information
                } finally {
                    synchronized (this.posLock) { // Paper
                        this.moveVector = null;
                    } // Paper
                }
                // Paper end - detailed watchdog information
        """);
        source.replace("head Entity/getOnPos(float)", "after Entity/getOnPos(float)/call isPresent", """
                if (this.mainSupportingBlockPos.isPresent() && this.level().getChunkIfLoadedImmediately(this.mainSupportingBlockPos.get()) != null) { // Paper - ensure no loads
        """);
        source.replace("before Entity/collide(Vec3)", "after Entity/collide(Vec3)/if [3/3]", """
            // Paper start - optimise collisions
            private Vec3 collide(Vec3 movement) {
                final boolean xZero = movement.x == 0.0;
                final boolean yZero = movement.y == 0.0;
                final boolean zZero = movement.z == 0.0;
                if (xZero & yZero & zZero) {
                    return movement;
                }

                final AABB currentBox = this.getBoundingBox();

                final List<VoxelShape> potentialCollisionsVoxel = new ArrayList<>();
                final List<AABB> potentialCollisionsBB = new ArrayList<>();

                final AABB initialCollisionBox;
                if (xZero & zZero) {
                    // note: xZero & zZero -> collision on x/z == 0 -> no step height calculation
                    // this specifically optimises entities standing still
                    initialCollisionBox = movement.y < 0.0 ?
                        ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.cutDownwards(currentBox, movement.y) : ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.cutUpwards(currentBox, movement.y);
                } else {
                    initialCollisionBox = currentBox.expandTowards(movement);
                }

                final List<AABB> entityAABBs = new ArrayList<>();
                ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.getEntityHardCollisions(
                    this.level, (Entity)(Object)this, initialCollisionBox, entityAABBs, 0, null
                );

                ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.getCollisionsForBlocksOrWorldBorder(
                    this.level, (Entity)(Object)this, initialCollisionBox, potentialCollisionsVoxel, potentialCollisionsBB,
                    ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.COLLISION_FLAG_CHECK_BORDER, null
                );
                potentialCollisionsBB.addAll(entityAABBs);
                final Vec3 collided = ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.performCollisions(movement, currentBox, potentialCollisionsVoxel, potentialCollisionsBB);

                final boolean collidedX = collided.x != movement.x;
                final boolean collidedY = collided.y != movement.y;
                final boolean collidedZ = collided.z != movement.z;

                final boolean collidedDownwards = collidedY && movement.y < 0.0;

                final double stepHeight;

                if ((!collidedDownwards && !this.onGround) || (!collidedX && !collidedZ) || (stepHeight = (double)this.maxUpStep()) <= 0.0) {
                    return collided;
                }

                final AABB collidedYBox = collidedDownwards ? currentBox.move(0.0, collided.y, 0.0) : currentBox;
                AABB stepRetrievalBox = collidedYBox.expandTowards(movement.x, stepHeight, movement.z);
                if (!collidedDownwards) {
                    stepRetrievalBox = stepRetrievalBox.expandTowards(0.0, (double)-1.0E-5F, 0.0);
                }

                final List<VoxelShape> stepVoxels = new ArrayList<>();
                final List<AABB> stepAABBs = entityAABBs;

                ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.getCollisionsForBlocksOrWorldBorder(
                    this.level, (Entity)(Object)this, stepRetrievalBox, stepVoxels, stepAABBs,
                    ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.COLLISION_FLAG_CHECK_BORDER, null
                );

                for (final float step : calculateStepHeights(collidedYBox, stepVoxels, stepAABBs, (float)stepHeight, (float)collided.y)) {
                    final Vec3 stepResult = ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.performCollisions(new Vec3(movement.x, (double)step, movement.z), collidedYBox, stepVoxels, stepAABBs);
                    if (stepResult.horizontalDistanceSqr() > collided.horizontalDistanceSqr()) {
                        return stepResult.add(0.0, collidedYBox.minY - currentBox.minY, 0.0);
        """);
        source.replace("before Entity/collide(Vec3)/return [2/2]", "tail Entity/collide(Vec3)", """
                return collided;
                // Paper end - optimise collisions
        """);
        source.insert("before Entity/recordMovementThroughBlocks(Vec3, Vec3)", """
            // CraftBukkit start - Add delegate methods
            public SoundEvent getSwimSound0() {
                return this.getSwimSound();
            }

            public SoundEvent getSwimSplashSound0() {
                return this.getSwimSplashSound();
            }

            public SoundEvent getSwimHighSpeedSplashSound0() {
                return this.getSwimHighSpeedSplashSound();
            }
            // CraftBukkit end

        """);
        source.insert("tail Entity/absRotateTo(float, float)", """
                this.setYHeadRot(yRot); // Paper - Update head rotation
        """);
        source.insert("tail Entity/absMoveTo(double, double, double)", """
                if (this.valid) this.level.getChunk((int) Math.floor(this.getX()) >> 4, (int) Math.floor(this.getZ()) >> 4); // CraftBukkit
        """);
        source.insert("head Entity/moveTo(double, double, double, float, float)", """
                // Paper start - Fix Entity Teleportation and cancel velocity if teleported
                if (!preserveMotion) {
                    this.deltaMovement = Vec3.ZERO;
                } else {
                    this.preserveMotion = false;
                }
                // Paper end - Fix Entity Teleportation and cancel velocity if teleported
        """);
        source.insert("tail Entity/moveTo(double, double, double, float, float)", """
                this.setYHeadRot(yRot); // Paper - Update head rotation
        """);
        source.insert("before Entity/push(Entity)/d", """
                        if (this.level.paperConfig().collisions.onlyPlayersCollide && !(entity instanceof ServerPlayer || this instanceof ServerPlayer)) return; // Paper - Collision option for requiring a player participant
        """);
        source.replace("head Entity/push(double, double, double)", "after Entity/push(double, double, double)/use x", """
                // Paper start - Add EntityKnockbackByEntityEvent and EntityPushedByEntityAttackEvent
                this.push(x, y, z, null);
            }

            public void push(double x, double y, double z, @Nullable Entity pushingEntity) {
                org.bukkit.util.Vector delta = new org.bukkit.util.Vector(x, y, z);
                if (pushingEntity != null) {
                    io.papermc.paper.event.entity.EntityPushedByEntityAttackEvent event = new io.papermc.paper.event.entity.EntityPushedByEntityAttackEvent(this.getBukkitEntity(), io.papermc.paper.event.entity.EntityKnockbackEvent.Cause.PUSH, pushingEntity.getBukkitEntity(), delta);
                    if (!event.callEvent()) {
                        return;
                    }
                    delta = event.getKnockback();
                }
                this.setDeltaMovement(this.getDeltaMovement().add(delta.getX(), delta.getY(), delta.getZ()));
                // Paper end - Add EntityKnockbackByEntityEvent and EntityPushedByEntityAttackEvent
        """);
        source.insert("head Entity/isPushable()", """
                // Paper start - Climbing should not bypass cramming gamerule
                return isCollidable(false);
            }

            public boolean isCollidable(boolean ignoreClimbing) {
                // Paper end - Climbing should not bypass cramming gamerule
        """);
        source.insert("before Entity/awardKillScore(Entity, DamageSource)", """
            // CraftBukkit start - collidable API
            public boolean canCollideWithBukkit(Entity entity) {
                return this.isPushable();
            }
            // CraftBukkit end

        """);
        source.insert("head Entity/saveAsPassenger(CompoundTag)", """
                // CraftBukkit start - allow excluding certain data when saving
                return this.saveAsPassenger(compound, true);
            }

            public boolean saveAsPassenger(CompoundTag compound, boolean includeAll) {
                // CraftBukkit end
        """);
        source.replace("Entity/saveAsPassenger(CompoundTag)/equal_to", """
                    if (!this.persist || encodeId == null) { // CraftBukkit - persist flag
        """);
        source.replace("Entity/saveAsPassenger(CompoundTag)/call saveWithoutId", """
                        this.saveWithoutId(compound, includeAll); // CraftBukkit - pass on includeAll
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
            // Paper end - Entity serialization api

        """);
        source.insert("head Entity/saveWithoutId(CompoundTag)", """
                // CraftBukkit start - allow excluding certain data when saving
                return this.saveWithoutId(compound, true);
            }

            public CompoundTag saveWithoutId(CompoundTag compound, boolean includeAll) {
                // CraftBukkit end
        """);
        source.replace("Entity/saveWithoutId(CompoundTag)/if [1/12]", """
                    // CraftBukkit start - selectively save position
                    if (includeAll) {
                        if (this.vehicle != null) {
                            compound.put("Pos", this.newDoubleList(this.vehicle.getX(), this.getY(), this.vehicle.getZ()));
                        } else {
                            compound.put("Pos", this.newDoubleList(this.getX(), this.getY(), this.getZ()));
                        }
                     }
                    // CraftBukkit end
        """);
        source.insert("before Entity/saveWithoutId(CompoundTag)/call getXRot", """
                    // CraftBukkit start - Checking for NaN pitch/yaw and resetting to zero
                    // TODO: make sure this is the best way to address this.
                    if (Float.isNaN(this.yRot)) {
                        this.yRot = 0;
                    }

                    if (Float.isNaN(this.xRot)) {
                        this.xRot = 0;
                    }
                    // CraftBukkit end
        """);
        source.replace("Entity/saveWithoutId(CompoundTag)/call getUUID", """
                    // CraftBukkit start - selectively save uuid and world
                    if (includeAll) {
                        compound.putUUID("UUID", this.getUUID());
                        // PAIL: Check above UUID reads 1.8 properly, ie: UUIDMost / UUIDLeast
                        compound.putLong("WorldUUIDLeast", this.level.getWorld().getUID().getLeastSignificantBits());
                        compound.putLong("WorldUUIDMost", this.level.getWorld().getUID().getMostSignificantBits());
                    }
                    compound.putInt("Bukkit.updateLevel", Entity.CURRENT_LEVEL);
                    if (!this.persist) {
                        compound.putBoolean("Bukkit.persist", this.persist);
                    }
                    if (!this.visibleByDefault) {
                        compound.putBoolean("Bukkit.visibleByDefault", this.visibleByDefault);
                    }
                    if (this.persistentInvisibility) {
                        compound.putBoolean("Bukkit.invisible", this.persistentInvisibility);
                    }
                    // SPIGOT-6907: re-implement LivingEntity#setMaximumAir()
                    if (this.maxAirTicks != this.getDefaultMaxAirSupply()) {
                        compound.putInt("Bukkit.MaxAirSupply", this.getMaxAirSupply());
                    }
                    compound.putInt("Spigot.ticksLived", this.tickCount);
                    // CraftBukkit end
        """);
        source.replace("Entity/saveWithoutId(CompoundTag)/call addAdditionalSaveData", """
                    this.addAdditionalSaveData(compound, includeAll); // CraftBukkit - pass on includeAll
        """);
        source.replace("Entity/saveWithoutId(CompoundTag)/use entity", """
                            if (entity.saveAsPassenger(compoundTag, includeAll)) { // CraftBukkit - pass on includeAll
        """);
        source.insert("before Entity/saveWithoutId(CompoundTag)/return", """
                    // CraftBukkit start - stores eventually existing bukkit values
                    if (this.bukkitEntity != null) {
                        this.bukkitEntity.storeBukkitValues(compound);
                    }
                    // CraftBukkit end
                    // Paper start
                    if (this.origin != null) {
                        UUID originWorld = this.originWorld != null ? this.originWorld : this.level != null ? this.level.getWorld().getUID() : null;
                        if (originWorld != null) {
                            compound.putUUID("Paper.OriginWorld", originWorld);
                        }
                        compound.put("Paper.Origin", this.newDoubleList(this.origin.getX(), this.origin.getY(), this.origin.getZ()));
                    }
                    if (this.spawnReason != null) {
                        compound.putString("Paper.SpawnReason", this.spawnReason.name());
                    }
                    // Save entity's from mob spawner status
                    if (this.spawnedViaMobSpawner) {
                        compound.putBoolean("Paper.FromMobSpawner", true);
                    }
                    if (this.fromNetherPortal) {
                        compound.putBoolean("Paper.FromNetherPortal", true);
                    }
                    if (this.freezeLocked) {
                        compound.putBoolean("Paper.FreezeLock", true);
                    }
                    // Paper end
        """);
        source.insert("before Entity/load(CompoundTag)/var17", """
                    // CraftBukkit start
                    // Spigot start
                    if (this instanceof net.minecraft.world.entity.LivingEntity) {
                        this.tickCount = compound.getInt("Spigot.ticksLived");
                    }
                    // Spigot end
                    this.persist = !compound.contains("Bukkit.persist") || compound.getBoolean("Bukkit.persist");
                    this.visibleByDefault = !compound.contains("Bukkit.visibleByDefault") || compound.getBoolean("Bukkit.visibleByDefault");
                    // SPIGOT-6907: re-implement LivingEntity#setMaximumAir()
                    if (compound.contains("Bukkit.MaxAirSupply")) {
                        this.maxAirTicks = compound.getInt("Bukkit.MaxAirSupply");
                    }
                    // CraftBukkit end

                    // CraftBukkit start
                    // Paper - move world parsing/loading to PlayerList#placeNewPlayer
                    this.getBukkitEntity().readBukkitValues(compound);
                    if (compound.contains("Bukkit.invisible")) {
                        boolean bukkitInvisible = compound.getBoolean("Bukkit.invisible");
                        this.setInvisible(bukkitInvisible);
                        this.persistentInvisibility = bukkitInvisible;
                    }
                    // CraftBukkit end

                    // Paper start
                    ListTag originTag = compound.getList("Paper.Origin", net.minecraft.nbt.Tag.TAG_DOUBLE);
                    if (!originTag.isEmpty()) {
                        UUID originWorld = null;
                        if (compound.contains("Paper.OriginWorld")) {
                            originWorld = compound.getUUID("Paper.OriginWorld");
                        } else if (this.level != null) {
                            originWorld = this.level.getWorld().getUID();
                        }
                        this.originWorld = originWorld;
                        origin = new org.bukkit.util.Vector(originTag.getDouble(0), originTag.getDouble(1), originTag.getDouble(2));
                    }

                    spawnedViaMobSpawner = compound.getBoolean("Paper.FromMobSpawner"); // Restore entity's from mob spawner status
                    fromNetherPortal = compound.getBoolean("Paper.FromNetherPortal");
                    if (compound.contains("Paper.SpawnReason")) {
                        String spawnReasonName = compound.getString("Paper.SpawnReason");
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
                            if (!compound.getBoolean("PersistenceRequired")) {
                                spawnReason = org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.NATURAL;
                            }
                        }
                    }
                    if (spawnReason == null) {
                        spawnReason = org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.DEFAULT;
                    }
                    if (compound.contains("Paper.FreezeLock")) {
                        freezeLocked = compound.getBoolean("Paper.FreezeLock");
                    }
                    // Paper end
        """);
        source.insert("tail Entity/readAdditionalSaveData(CompoundTag)", """
            // CraftBukkit start - allow excluding certain data when saving
            protected void addAdditionalSaveData(CompoundTag tag, boolean includeAll) {
                this.addAdditionalSaveData(tag);
            }
            // CraftBukkit end

        """);
        source.insert("before Entity/spawnAtLocation(ServerLevel, ItemStack, float)/if", """
                // Paper start - Restore vanilla drops behavior
                return this.spawnAtLocation(level, stack, yOffset, null);
            }
            public record DefaultDrop(Item item, org.bukkit.inventory.ItemStack stack, @Nullable java.util.function.Consumer<ItemStack> dropConsumer) {
                public DefaultDrop(final ItemStack stack, final java.util.function.Consumer<ItemStack> dropConsumer) {
                    this(stack.getItem(), org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(stack), dropConsumer);
                }

                public void runConsumer(final java.util.function.Consumer<org.bukkit.inventory.ItemStack> fallback) {
                    if (this.dropConsumer == null || org.bukkit.craftbukkit.inventory.CraftItemType.bukkitToMinecraft(this.stack.getType()) != this.item) {
                        fallback.accept(this.stack);
                    } else {
                        this.dropConsumer.accept(org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(this.stack));
                    }
                }
            }
            @Nullable
            public ItemEntity spawnAtLocation(ServerLevel level, ItemStack stack, float yOffset, @Nullable java.util.function.Consumer<? super ItemEntity> delayedAddConsumer) {
                // Paper end - Restore vanilla drops behavior
        """);
        source.replace("Entity/spawnAtLocation(ServerLevel, ItemStack, float)/plus", """
                    // CraftBukkit start - Capture drops for death event
                    if (this instanceof net.minecraft.world.entity.LivingEntity && !this.forceDrops) {
                        // Paper start - Restore vanilla drops behavior
                        ((net.minecraft.world.entity.LivingEntity) this).drops.add(new net.minecraft.world.entity.Entity.DefaultDrop(stack, itemStack -> {
                            ItemEntity itemEntity = new ItemEntity(this.level, this.getX(), this.getY() + (double) yOffset, this.getZ(), itemStack); // stack is copied before consumer
                            itemEntity.setDefaultPickUpDelay();
                            this.level.addFreshEntity(itemEntity);
                            if (delayedAddConsumer != null) delayedAddConsumer.accept(itemEntity);
                        }));
                        // Paper end - Restore vanilla drops behavior
                        return null;
                    }
                    // CraftBukkit end
                    ItemEntity itemEntity = new ItemEntity(level, this.getX(), this.getY() + yOffset, this.getZ(), stack.copy()); // Paper - copy so we can destroy original
                    stack.setCount(0); // Paper - destroy this item - if this ever leaks due to game bugs, ensure it doesn't dupe

        """);
        source.insert("before Entity/spawnAtLocation(ServerLevel, ItemStack, float)/call addFreshEntity", """
                    itemEntity.setDefaultPickUpDelay(); // Paper - diff on change (in dropConsumer)
                    // Paper start - Call EntityDropItemEvent
                    return this.spawnAtLocation(level, itemEntity);
                }
            }
            @Nullable
            public ItemEntity spawnAtLocation(ServerLevel level, ItemEntity itemEntity) {
                {
                    // Paper end - Call EntityDropItemEvent
                    // CraftBukkit start
                    org.bukkit.event.entity.EntityDropItemEvent event = new org.bukkit.event.entity.EntityDropItemEvent(this.getBukkitEntity(), (org.bukkit.entity.Item) itemEntity.getBukkitEntity());
                    org.bukkit.Bukkit.getPluginManager().callEvent(event);
                    if (event.isCancelled()) {
                        return null;
                    }
                    // CraftBukkit end
        """);
        source.insert("head Entity/isInWall()", """
                // Paper start - optimise collisions
        """);
        source.replace("after Entity/isInWall()/boolean_literal", "after Entity/isInWall()/call joinIsNotEmpty", """
                }

                final double reducedWith = (double)(this.dimensions.width() * 0.8F);
                final AABB boundingBox = AABB.ofSize(this.getEyePosition(), reducedWith, 1.0E-6D, reducedWith);
                final Level world = this.level;

                if (ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.isEmpty(boundingBox)) {
                    return false;
                }

                final int minBlockX = Mth.floor(boundingBox.minX);
                final int minBlockY = Mth.floor(boundingBox.minY);
                final int minBlockZ = Mth.floor(boundingBox.minZ);

                final int maxBlockX = Mth.floor(boundingBox.maxX);
                final int maxBlockY = Mth.floor(boundingBox.maxY);
                final int maxBlockZ = Mth.floor(boundingBox.maxZ);

                final int minChunkX = minBlockX >> 4;
                final int minChunkY = minBlockY >> 4;
                final int minChunkZ = minBlockZ >> 4;

                final int maxChunkX = maxBlockX >> 4;
                final int maxChunkY = maxBlockY >> 4;
                final int maxChunkZ = maxBlockZ >> 4;

                final int minSection = ca.spottedleaf.moonrise.common.util.WorldUtil.getMinSection(world);
                final net.minecraft.world.level.chunk.ChunkSource chunkSource = world.getChunkSource();
                final BlockPos.MutableBlockPos mutablePos = new BlockPos.MutableBlockPos();

                for (int currChunkZ = minChunkZ; currChunkZ <= maxChunkZ; ++currChunkZ) {
                    for (int currChunkX = minChunkX; currChunkX <= maxChunkX; ++currChunkX) {
                        final net.minecraft.world.level.chunk.LevelChunkSection[] sections = chunkSource.getChunk(currChunkX, currChunkZ, net.minecraft.world.level.chunk.status.ChunkStatus.FULL, true).getSections();

                        for (int currChunkY = minChunkY; currChunkY <= maxChunkY; ++currChunkY) {
                            final int sectionIdx = currChunkY - minSection;
                            if (sectionIdx < 0 || sectionIdx >= sections.length) {
                                continue;
        """);
        source.replace("after Entity/isInWall()/lambda_expression", "after Entity/isInWall()/call anyMatch", """
                            final net.minecraft.world.level.chunk.LevelChunkSection section = sections[sectionIdx];
                            if (section.hasOnlyAir()) {
                                // empty
                                continue;
                            }

                            final net.minecraft.world.level.chunk.PalettedContainer<net.minecraft.world.level.block.state.BlockState> blocks = section.states;

                            final int minXIterate = currChunkX == minChunkX ? (minBlockX & 15) : 0;
                            final int maxXIterate = currChunkX == maxChunkX ? (maxBlockX & 15) : 15;
                            final int minZIterate = currChunkZ == minChunkZ ? (minBlockZ & 15) : 0;
                            final int maxZIterate = currChunkZ == maxChunkZ ? (maxBlockZ & 15) : 15;
                            final int minYIterate = currChunkY == minChunkY ? (minBlockY & 15) : 0;
                            final int maxYIterate = currChunkY == maxChunkY ? (maxBlockY & 15) : 15;

                            for (int currY = minYIterate; currY <= maxYIterate; ++currY) {
                                final int blockY = currY | (currChunkY << 4);
                                mutablePos.setY(blockY);
                                for (int currZ = minZIterate; currZ <= maxZIterate; ++currZ) {
                                    final int blockZ = currZ | (currChunkZ << 4);
                                    mutablePos.setZ(blockZ);
                                    for (int currX = minXIterate; currX <= maxXIterate; ++currX) {
                                        final int blockX = currX | (currChunkX << 4);
                                        mutablePos.setX(blockX);

                                        final BlockState blockState = blocks.get((currX) | (currZ << 4) | ((currY) << 8));

                                        if (((ca.spottedleaf.moonrise.patches.collisions.block.CollisionBlockState)blockState).moonrise$emptyCollisionShape()
                                            || !blockState.isSuffocating(world, mutablePos)) {
                                            continue;
                                        }

                                        // Yes, it does not use the Entity context stuff.
                                        final VoxelShape collisionShape = blockState.getCollisionShape(world, mutablePos);

                                        if (collisionShape.isEmpty()) {
                                            continue;
                                        }

                                        final AABB toCollide = boundingBox.move(-(double)blockX, -(double)blockY, -(double)blockZ);

                                        final AABB singleAABB = ((ca.spottedleaf.moonrise.patches.collisions.shape.CollisionVoxelShape)collisionShape).moonrise$getSingleAABBRepresentation();
                                        if (singleAABB != null) {
                                            if (ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.voxelShapeIntersect(singleAABB, toCollide)) {
                                                return true;
                                            }
                                            continue;
                                        }

                                        if (ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.voxelShapeIntersectNoEmpty(collisionShape, toCollide)) {
                                            return true;
                                        }
                                        continue;
                                    }
                                }
                            }
                        }
                    }
        """);
        source.insert("tail Entity/isInWall()", """

                return false;
                // Paper end - optimise collisions
        """);
        source.replace("Entity/interact(Player, InteractionHand)/call hasInfiniteMaterials", """
                            // CraftBukkit start - fire PlayerUnleashEntityEvent
                            // Paper start - Expand EntityUnleashEvent
                            org.bukkit.event.player.PlayerUnleashEntityEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callPlayerUnleashEntityEvent(this, player, hand, !player.hasInfiniteMaterials());
                            if (event.isCancelled()) {
                                // Paper end - Expand EntityUnleashEvent
                                ((ServerPlayer) player).connection.send(new net.minecraft.network.protocol.game.ClientboundSetEntityLinkPacket(this, leashable.getLeashHolder()));
                                return InteractionResult.PASS;
                            }
                            // CraftBukkit end
                            if (!event.isDropLeash()) { // Paper - Expand EntityUnleashEvent
        """);
        source.insert("before Entity/interact(Player, InteractionHand)/boolean_literal", """
                            // CraftBukkit start - fire PlayerLeashEntityEvent
                            if (org.bukkit.craftbukkit.event.CraftEventFactory.callPlayerLeashEntityEvent(this, player, player, hand).isCancelled()) {
                                ((ServerPlayer) player).connection.send(new net.minecraft.network.protocol.game.ClientboundSetEntityLinkPacket(this, leashable.getLeashHolder()));
                                player.containerMenu.sendAllDataToRemote(); // Paper - Fix inventory desync
                                return InteractionResult.PASS;
                            }
                            // CraftBukkit end
        """);
        source.replace("head Entity/startRiding(Entity, boolean)", "after Entity/startRiding(Entity, boolean)/equal_to [1/2]", """
                if (vehicle == this.vehicle || vehicle.level != this.level) { // Paper - Ensure entity passenger world matches ridden entity (bad plugins)
        """);
        source.replace("Entity/startRiding(Entity, boolean)/call level", """
                } else if (!force && !this.level().isClientSide() && !vehicle.type.canSerialize()) { // SPIGOT-7947: Allow force riding all entities
        """);
        source.insert("before Entity/startRiding(Entity, boolean)/call isPassenger", """
                        // CraftBukkit start
                        if (vehicle.getBukkitEntity() instanceof org.bukkit.entity.Vehicle && this.getBukkitEntity() instanceof org.bukkit.entity.LivingEntity) {
                            org.bukkit.event.vehicle.VehicleEnterEvent event = new org.bukkit.event.vehicle.VehicleEnterEvent((org.bukkit.entity.Vehicle) vehicle.getBukkitEntity(), this.getBukkitEntity());
                            // Suppress during worldgen
                            if (this.valid) {
                                org.bukkit.Bukkit.getPluginManager().callEvent(event);
                            }
                            if (event.isCancelled()) {
                                return false;
                            }
                        }

                        org.bukkit.event.entity.EntityMountEvent event = new org.bukkit.event.entity.EntityMountEvent(this.getBukkitEntity(), vehicle.getBukkitEntity());
                        // Suppress during worldgen
                        if (this.valid) {
                            org.bukkit.Bukkit.getPluginManager().callEvent(event);
                        }
                        if (event.isCancelled()) {
                            return false;
                        }
                        // CraftBukkit end
        """);
        source.insert("head Entity/removeVehicle()", """
                // Paper start - Force entity dismount during teleportation
                this.removeVehicle(false);
            }
            public void removeVehicle(boolean suppressCancellation) {
                // Paper end - Force entity dismount during teleportation
        """);
        source.replace("Entity/removeVehicle()/use entity", """
                    if (!entity.removePassenger(this, suppressCancellation)) this.vehicle = entity; // CraftBukkit // Paper - Force entity dismount during teleportation
        """);
        source.replace("head Entity/stopRiding()", "tail Entity/stopRiding()", """
                // Paper start - Force entity dismount during teleportation
                this.stopRiding(false);
            }

            public void stopRiding(boolean suppressCancellation) {
                this.removeVehicle(suppressCancellation);
                // Paper end - Force entity dismount during teleportation
        """);
        source.replace("before Entity/removePassenger(Entity)", "after Entity/removePassenger(Entity)/modifiers", """
            // Paper start - Force entity dismount during teleportation
            protected boolean removePassenger(Entity passenger) {
                return removePassenger(passenger, false);
            }
            protected boolean removePassenger(Entity passenger, boolean suppressCancellation) { // CraftBukkit
                // Paper end - Force entity dismount during teleportation
        """);
        source.insert("before Entity/removePassenger(Entity)/call get", """
                    // CraftBukkit start
                    org.bukkit.craftbukkit.entity.CraftEntity craft = (org.bukkit.craftbukkit.entity.CraftEntity) passenger.getBukkitEntity().getVehicle();
                    Entity orig = craft == null ? null : craft.getHandle();
                    if (this.getBukkitEntity() instanceof org.bukkit.entity.Vehicle && passenger.getBukkitEntity() instanceof org.bukkit.entity.LivingEntity) {
                        org.bukkit.event.vehicle.VehicleExitEvent event = new org.bukkit.event.vehicle.VehicleExitEvent(
                                (org.bukkit.entity.Vehicle) this.getBukkitEntity(),
                                (org.bukkit.entity.LivingEntity) passenger.getBukkitEntity(), !suppressCancellation // Paper - Force entity dismount during teleportation
                        );
                        // Suppress during worldgen
                        if (this.valid) {
                            org.bukkit.Bukkit.getPluginManager().callEvent(event);
                        }
                        org.bukkit.craftbukkit.entity.CraftEntity craftn = (org.bukkit.craftbukkit.entity.CraftEntity) passenger.getBukkitEntity().getVehicle();
                        Entity n = craftn == null ? null : craftn.getHandle();
                        if (event.isCancelled() || n != orig) {
                            return false;
                        }
                    }

                    org.bukkit.event.entity.EntityDismountEvent event = new org.bukkit.event.entity.EntityDismountEvent(passenger.getBukkitEntity(), this.getBukkitEntity(), !suppressCancellation); // Paper - Force entity dismount during teleportation
                    // Suppress during worldgen
                    if (this.valid) {
                        org.bukkit.Bukkit.getPluginManager().callEvent(event);
                    }
                    if (event.isCancelled()) {
                        return false;
                    }
                    // CraftBukkit end
        """);
        source.insert("tail Entity/removePassenger(Entity)", """
                return true; // CraftBukkit
        """);
        source.replace("before Entity/handlePortal()/call getServer", "after Entity/handlePortal()/equal_to", """
                                if (this instanceof ServerPlayer // CraftBukkit - always call event for players
                                    || (level != null && (level.dimension() == serverLevel.dimension() || this.canTeleport(serverLevel, level)))) { // CraftBukkit
        """);
        source.replace("head Entity/isCrouching()", "tail Entity/isCrouching()", """
                return this.hasPose(net.minecraft.world.entity.Pose.CROUCHING);
        """);
        source.replace("head Entity/isVisuallySwimming()", "tail Entity/isVisuallySwimming()", """
                return this.hasPose(net.minecraft.world.entity.Pose.SWIMMING);
        """);
        source.insert("head Entity/setSwimming(boolean)", """
                // CraftBukkit start
                if (this.valid && this.isSwimming() != swimming && this instanceof net.minecraft.world.entity.LivingEntity) {
                    if (org.bukkit.craftbukkit.event.CraftEventFactory.callToggleSwimEvent((net.minecraft.world.entity.LivingEntity) this, swimming).isCancelled()) {
                        return;
                    }
                }
                // CraftBukkit end
        """);
        source.insert("head Entity/getTeam()/block", """
                if (!this.level().paperConfig().scoreboards.allowNonPlayerEntitiesOnScoreboards && !(this instanceof Player)) { return null; } // Paper - Perf: Disable Scoreboards for non players by default
        """);
        source.replace("head Entity/setInvisible(boolean)", "tail Entity/setInvisible(boolean)", """
                // CraftBukkit - start
                if (!this.persistentInvisibility) { // Prevent Minecraft from removing our invisibility flag
                    this.setSharedFlag(5, invisible);
                }
                // CraftBukkit - end
        """);
        source.replace("head Entity/getMaxAirSupply()", "tail Entity/getMaxAirSupply()", """
                return this.maxAirTicks; // CraftBukkit - SPIGOT-6907: re-implement LivingEntity#setMaximumAir()
        """);
        source.replace("head Entity/setAirSupply(int)", "tail Entity/setAirSupply(int)", """
                // CraftBukkit start
                org.bukkit.event.entity.EntityAirChangeEvent event = new org.bukkit.event.entity.EntityAirChangeEvent(this.getBukkitEntity(), air);
                // Suppress during worldgen
                if (this.valid) {
                    event.getEntity().getServer().getPluginManager().callEvent(event);
                }
                if (event.isCancelled() && this.getAirSupply() != air) {
                    this.entityData.markDirty(Entity.DATA_AIR_SUPPLY_ID);
                    return;
                }
                this.entityData.set(Entity.DATA_AIR_SUPPLY_ID, event.getAmount());
                // CraftBukkit end
        """);
        source.insert("before Entity/thunderHit(ServerLevel, LightningBolt)/if", """
                // CraftBukkit start
                final org.bukkit.entity.Entity thisBukkitEntity = this.getBukkitEntity();
                final org.bukkit.entity.Entity stormBukkitEntity = lightning.getBukkitEntity();
                final org.bukkit.plugin.PluginManager pluginManager = org.bukkit.Bukkit.getPluginManager();
                // CraftBukkit end
        """);
        source.replace("Entity/thunderHit(ServerLevel, LightningBolt)/call igniteForSeconds", """
                    // CraftBukkit start - Call a combust event when lightning strikes
                    org.bukkit.event.entity.EntityCombustByEntityEvent entityCombustEvent = new org.bukkit.event.entity.EntityCombustByEntityEvent(stormBukkitEntity, thisBukkitEntity, 8.0F);
                    pluginManager.callEvent(entityCombustEvent);
                    if (!entityCombustEvent.isCancelled()) {
                        this.igniteForSeconds(entityCombustEvent.getDuration(), false);
                    // Paper start - fix EntityCombustEvent cancellation
                    } else {
                        this.setRemainingFireTicks(this.remainingFireTicks - 1);
                    // Paper end - fix EntityCombustEvent cancellation
                    }
                    // CraftBukkit end
                }

                // CraftBukkit start
                if (thisBukkitEntity instanceof org.bukkit.entity.Hanging) {
                    org.bukkit.event.hanging.HangingBreakByEntityEvent hangingEvent = new org.bukkit.event.hanging.HangingBreakByEntityEvent((org.bukkit.entity.Hanging) thisBukkitEntity, stormBukkitEntity);
                    pluginManager.callEvent(hangingEvent);

                    if (hangingEvent.isCancelled()) {
                        return;
                    }
        """);
        source.replace("before Entity/thunderHit(ServerLevel, LightningBolt)/use level", "tail Entity/thunderHit(ServerLevel, LightningBolt)", """
                if (this.fireImmune()) {
                    return;
                }

                if (!this.hurtServer(level, this.damageSources().lightningBolt().customEventDamager(lightning), 5.0F)) { // Paper - fix DamageSource API
                    return;
                }
                // CraftBukkit end
        """);
        source.replace("Entity/toString()/string_literal [2/3]", """
                        "%s['%s'/%d, uuid='%s', l='%s', x=%.2f, y=%.2f, z=%.2f, cpos=%s, tl=%d, v=%b, removed=%s]", // Paper - add more info
        """);
        source.insert("before Entity/toString()/use string [1/2]", """
                        this.uuid, // Paper - add more info
        """);
        source.insert("before Entity/toString()/use this [9/15]", """
                        this.chunkPosition(), this.tickCount, this.valid, // Paper - add more info
        """);
        source.replace("Entity/toString()/string_literal [3/3]", """
                        "%s['%s'/%d, uuid='%s', l='%s', x=%.2f, y=%.2f, z=%.2f, cpos=%s, tl=%d, v=%b]", // Paper - add more info
        """);
        source.insert("before Entity/toString()/use string [2/2]", """
                        this.uuid, // Paper - add more info
        """);
        source.replace("Entity/toString()/call getZ [2/2]", """
                        this.getZ(),
                        this.chunkPosition(), this.tickCount, this.valid // Paper - add more info
        """);
        source.insert("head Entity/restoreFrom(Entity)", """
                // Paper start - Forward CraftEntity in teleport command
                org.bukkit.craftbukkit.entity.CraftEntity bukkitEntity = entity.bukkitEntity;
                if (bukkitEntity != null) {
                    bukkitEntity.setHandle(this);
                    this.bukkitEntity = bukkitEntity;
                }
                // Paper end - Forward CraftEntity in teleport command
        """);
        source.insert("before Entity/teleport(TeleportTransition)/call level", """
                // Paper start - Fix item duplication and teleport issues
                if ((!this.isAlive() || !this.valid) && (teleportTransition.newLevel() != this.level)) {
                    LOGGER.warn("Illegal Entity Teleport " + this + " to " + teleportTransition.newLevel() + ":" + teleportTransition.position(), new Throwable());
                    return null;
                }
                // Paper end - Fix item duplication and teleport issues
        """);
        source.insert("before Entity/teleport(TeleportTransition)/level", """
                    // CraftBukkit start
                    PositionMoveRotation absolutePosition = PositionMoveRotation.calculateAbsolute(PositionMoveRotation.of(this), PositionMoveRotation.of(teleportTransition), teleportTransition.relatives());
                    Vec3 velocity = absolutePosition.deltaMovement(); // Paper
                    org.bukkit.Location to = org.bukkit.craftbukkit.util.CraftLocation.toBukkit(absolutePosition.position(), teleportTransition.newLevel().getWorld(), absolutePosition.yRot(), absolutePosition.xRot());
                    // Paper start - gateway-specific teleport event
                    final org.bukkit.event.entity.EntityTeleportEvent teleEvent;
                    if (this.portalProcess != null && this.portalProcess.isSamePortal(((net.minecraft.world.level.block.EndGatewayBlock) net.minecraft.world.level.block.Blocks.END_GATEWAY)) && this.level.getBlockEntity(this.portalProcess.getEntryPosition()) instanceof net.minecraft.world.level.block.entity.TheEndGatewayBlockEntity theEndGatewayBlockEntity) {
                        teleEvent = new com.destroystokyo.paper.event.entity.EntityTeleportEndGatewayEvent(this.getBukkitEntity(), this.getBukkitEntity().getLocation(), to, new org.bukkit.craftbukkit.block.CraftEndGateway(to.getWorld(), theEndGatewayBlockEntity));
                        teleEvent.callEvent();
                    } else {
                        teleEvent = org.bukkit.craftbukkit.event.CraftEventFactory.callEntityTeleportEvent(this, to);
                    }
                    // Paper end - gateway-specific teleport event
                    if (teleEvent.isCancelled() || teleEvent.getTo() == null) {
                        return null;
                    }
                    if (!to.equals(teleEvent.getTo())) {
                        to = teleEvent.getTo();
                        teleportTransition = new TeleportTransition(((org.bukkit.craftbukkit.CraftWorld) to.getWorld()).getHandle(), org.bukkit.craftbukkit.util.CraftLocation.toVec3D(to), Vec3.ZERO, to.getYaw(), to.getPitch(), teleportTransition.missingRespawnBlock(), teleportTransition.asPassenger(), Set.of(), teleportTransition.postTeleportTransition(), teleportTransition.cause());
                        // Paper start - Call EntityPortalExitEvent
                        velocity = Vec3.ZERO;
                    }
                    if (this.portalProcess != null) { // if in a portal
                        org.bukkit.craftbukkit.entity.CraftEntity bukkitEntity = this.getBukkitEntity();
                        org.bukkit.event.entity.EntityPortalExitEvent event = new org.bukkit.event.entity.EntityPortalExitEvent(
                            bukkitEntity,
                            bukkitEntity.getLocation(), to.clone(),
                            bukkitEntity.getVelocity(), org.bukkit.craftbukkit.util.CraftVector.toBukkit(velocity)
                        );
                        event.callEvent();

                        // Only change the target if actually needed, since we reset relative flags
                        if (!event.isCancelled() && event.getTo() != null && (!event.getTo().equals(event.getFrom()) || !event.getAfter().equals(event.getBefore()))) {
                            to = event.getTo().clone();
                            velocity = org.bukkit.craftbukkit.util.CraftVector.toNMS(event.getAfter());
                            teleportTransition = new TeleportTransition(((org.bukkit.craftbukkit.CraftWorld) to.getWorld()).getHandle(), org.bukkit.craftbukkit.util.CraftLocation.toVec3D(to), velocity, to.getYaw(), to.getPitch(), teleportTransition.missingRespawnBlock(), teleportTransition.asPassenger(), Set.of(), teleportTransition.postTeleportTransition(), teleportTransition.cause());
                        }
                    }
                    if (this.isRemoved()) {
                        return null;
                    }
                    // Paper end - Call EntityPortalExitEvent
                    // CraftBukkit end
        """);
        source.insert("before Entity/teleportCrossDimension(ServerLevel, TeleportTransition)/call restoreFrom", """
                    // Paper start - Fix item duplication and teleport issues
                    if (this instanceof Leashable leashable) {
                        leashable.dropLeash(); // Paper drop lead
                    }
                    // Paper end - Fix item duplication and teleport issues
        """);
        source.insert("before Entity/teleportCrossDimension(ServerLevel, TeleportTransition)/call of", """
                    // CraftBukkit start - Forward the CraftEntity to the new entity
                    //this.getBukkitEntity().setHandle(entity);
                    //entity.bukkitEntity = this.getBukkitEntity(); // Paper - forward CraftEntity in teleport command; moved to Entity#restoreFrom
                    // CraftBukkit end
        """);
        source.replace("Entity/teleportCrossDimension(ServerLevel, TeleportTransition)/call addDuringTeleport", """
                    if (this.inWorld) level.addDuringTeleport(entityx); // CraftBukkit - Don't spawn the new entity if the current entity isn't spawned
        """);
        source.replace("head Entity/removeAfterChangingDimensions()", "after Entity/removeAfterChangingDimensions()/use leashable", """
                this.setRemoved(Entity.RemovalReason.CHANGED_DIMENSION, null); // CraftBukkit - add Bukkit remove cause
                if (this instanceof Leashable leashable && leashable.isLeashed()) { // Paper - only call if it is leashed
                    // Paper start - Expand EntityUnleashEvent
                    final org.bukkit.event.entity.EntityUnleashEvent event = new org.bukkit.event.entity.EntityUnleashEvent(this.getBukkitEntity(), org.bukkit.event.entity.EntityUnleashEvent.UnleashReason.UNKNOWN, false); // CraftBukkit
                    event.callEvent();
                    if (!event.isDropLeash()) {
                        leashable.removeLeash();
                    } else {
                        leashable.dropLeash();
                    }
                    // Paper end - Expand EntityUnleashEvent
        """);
        source.insert("before Entity/canUsePortal(boolean)", """
            // CraftBukkit start
            public org.bukkit.craftbukkit.event.CraftPortalEvent callPortalEvent(Entity entity, org.bukkit.Location exit, org.bukkit.event.player.PlayerTeleportEvent.TeleportCause cause, int searchRadius, int creationRadius) {
                org.bukkit.entity.Entity bukkitEntity = entity.getBukkitEntity();
                org.bukkit.Location enter = bukkitEntity.getLocation();

                // Paper start
                final org.bukkit.PortalType portalType = switch (cause) {
                    case END_PORTAL -> org.bukkit.PortalType.ENDER;
                    case NETHER_PORTAL -> org.bukkit.PortalType.NETHER;
                    case END_GATEWAY -> org.bukkit.PortalType.END_GATEWAY; // not actually used yet
                    default -> org.bukkit.PortalType.CUSTOM;
                };
                org.bukkit.event.entity.EntityPortalEvent event = new org.bukkit.event.entity.EntityPortalEvent(bukkitEntity, enter, exit, searchRadius, true, creationRadius, portalType);
                // Paper end
                event.getEntity().getServer().getPluginManager().callEvent(event);
                if (event.isCancelled() || event.getTo() == null || event.getTo().getWorld() == null || !entity.isAlive()) {
                    return null;
                }
                return new org.bukkit.craftbukkit.event.CraftPortalEvent(event);
            }
            // CraftBukkit end

        """);
        source.insert("head Entity/canTeleport(Level, Level)", """
                if (!this.isAlive() || !this.valid) return false; // Paper - Fix item duplication and teleport issues
        """);
        source.replace("before Entity/teleportTo(ServerLevel, double, double, double, Set<Relative>, float, float, boolean)", "after Entity/teleportTo(ServerLevel, double, double, double, Set<Relative>, float, float, boolean)/x", """
            // CraftBukkit start
            public final boolean teleportTo(ServerLevel level, double x, double y, double z, Set<Relative> relativeMovements, float yaw, float pitch, boolean setCamera) {
                return this.teleportTo(level, x, y, z, relativeMovements, yaw, pitch, setCamera, org.bukkit.event.player.PlayerTeleportEvent.TeleportCause.UNKNOWN);
            }
            public boolean teleportTo(ServerLevel level, double x, double y, double z, Set<Relative> relativeMovements, float yaw, float pitch, boolean setCamera, org.bukkit.event.player.PlayerTeleportEvent.TeleportCause cause) {
                // CraftBukkit end
        """);
        source.replace("Entity/teleportTo(ServerLevel, double, double, double, Set<Relative>, float, float, boolean)/use f", """
                Entity entity = this.teleport(new TeleportTransition(level, new Vec3(x, y, z), Vec3.ZERO, yaw, f, relativeMovements, TeleportTransition.DO_NOTHING, cause)); // CraftBukkit
        """);
        source.replace("head Entity/setBoundingBox(AABB)", "tail Entity/setBoundingBox(AABB)", """
                // CraftBukkit start - block invalid bounding boxes
                double minX = bb.minX,
                        minY = bb.minY,
                        minZ = bb.minZ,
                        maxX = bb.maxX,
                        maxY = bb.maxY,
                        maxZ = bb.maxZ;
                double len = bb.maxX - bb.minX;
                if (len < 0) maxX = minX;
                if (len > 64) maxX = minX + 64.0;

                len = bb.maxY - bb.minY;
                if (len < 0) maxY = minY;
                if (len > 64) maxY = minY + 64.0;

                len = bb.maxZ - bb.minZ;
                if (len < 0) maxZ = minZ;
                if (len > 64) maxZ = minZ + 64.0;
                this.bb = new AABB(minX, minY, minZ, maxX, maxY, maxZ);
                // CraftBukkit end
        """);
        source.insert("head Entity/stopSeenByPlayer(ServerPlayer)", """
                // Paper start - entity tracking events
                // Since this event cannot be cancelled, we should call it here to catch all "un-tracks"
                if (io.papermc.paper.event.player.PlayerUntrackEntityEvent.getHandlerList().getRegisteredListeners().length > 0) {
                    new io.papermc.paper.event.player.PlayerUntrackEntityEvent(serverPlayer.getBukkitEntity(), this.getBukkitEntity()).callEvent();
                }
                // Paper end - entity tracking events
        """);
        source.replace("head Entity/getControllingPassenger()", "after Entity/getControllingPassenger()/modifiers", """
            public net.minecraft.world.entity.LivingEntity getControllingPassenger() {
        """);
        source.insert("head Entity/getIndirectPassengersStream()", """
                if (this.passengers.isEmpty()) { return Stream.of(); } // Paper - Optimize indirect passenger iteration
        """);
        source.insert("head Entity/getSelfAndPassengers()/block", """
                if (this.passengers.isEmpty()) { return Stream.of(this); } // Paper - Optimize indirect passenger iteration
        """);
        source.insert("head Entity/getPassengersAndSelf()/block", """
                if (this.passengers.isEmpty()) { return Stream.of(this); } // Paper - Optimize indirect passenger iteration
        """);
        source.replace("head Entity/getIndirectPassengers()", "tail Entity/getIndirectPassengers()", """
                // Paper start - optimise entity tracker
                final List<Entity> ret = new ArrayList<>();

                if (this.passengers.isEmpty()) {
                    return ret;
                }

                collectIndirectPassengers(ret, this.passengers);

                return ret;
                // Paper end - optimise entity tracker
        """);
        source.insert("head Entity/hasExactlyOnePlayerPassenger()", """
                if (this.passengers.isEmpty()) { return false; } // Paper - Optimize indirect passenger iteration
        """);
        source.insert("before Entity/createCommandSourceStackForNameResolution(ServerLevel)", """
            // CraftBukkit start
            private final CommandSource commandSource = new CommandSource() {

                @Override
                public void sendSystemMessage(Component message) {
                }

                @Override
                public org.bukkit.command.CommandSender getBukkitSender(CommandSourceStack wrapper) {
                    return Entity.this.getBukkitEntity();
                }

                @Override
                public boolean acceptsSuccess() {
                    return ((ServerLevel) Entity.this.level()).getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_SENDCOMMANDFEEDBACK);
                }

                @Override
                public boolean acceptsFailure() {
                    return true;
                }

                @Override
                public boolean shouldInformAdmins() {
                    return true;
                }
            };
            // CraftBukkit end

        """);
        source.replace("Entity/createCommandSourceStackForNameResolution(ServerLevel)/use this", """
                    this.commandSource, this.position(), this.getRotationVector(), level, 0, this.getName().getString(), this.getDisplayName(), level.getServer(), this // CraftBukkit
        """);
        source.replace("before Entity/updateFluidHeightAndDoFluidPushing(TagKey<Fluid>, double)", "after Entity/updateFluidHeightAndDoFluidPushing(TagKey<Fluid>, double)/fluidTag", """
            // Paper start - optimise collisions
            public boolean updateFluidHeightAndDoFluidPushing(final TagKey<Fluid> fluid, final double flowScale) {
        """);
        source.replace("tail Entity/updateFluidHeightAndDoFluidPushing(TagKey<Fluid>, double)/block [2/14]", "after Entity/updateFluidHeightAndDoFluidPushing(TagKey<Fluid>, double)/if [5/9]", """
                }

                final AABB boundingBox = this.getBoundingBox().deflate(1.0E-3);

                final Level world = this.level;
                final int minSection = ca.spottedleaf.moonrise.common.util.WorldUtil.getMinSection(world);

                final int minBlockX = Mth.floor(boundingBox.minX);
                final int minBlockY = Math.max((minSection << 4), Mth.floor(boundingBox.minY));
                final int minBlockZ = Mth.floor(boundingBox.minZ);

                // note: bounds are exclusive in Vanilla, so we subtract 1 - our loop expects bounds to be inclusive
                final int maxBlockX = Mth.ceil(boundingBox.maxX) - 1;
                final int maxBlockY = Math.min((ca.spottedleaf.moonrise.common.util.WorldUtil.getMaxSection(world) << 4) | 15, Mth.ceil(boundingBox.maxY) - 1);
                final int maxBlockZ = Mth.ceil(boundingBox.maxZ) - 1;

                final boolean isPushable = this.isPushedByFluid();
                final BlockPos.MutableBlockPos mutablePos = new BlockPos.MutableBlockPos();

                Vec3 pushVector = Vec3.ZERO;
                double totalPushes = 0.0;
                double maxHeightDiff = 0.0;
                boolean inFluid = false;

                final int minChunkX = minBlockX >> 4;
                final int maxChunkX = maxBlockX >> 4;

                final int minChunkY = minBlockY >> 4;
                final int maxChunkY = maxBlockY >> 4;
        """);
        source.replace("before Entity/updateFluidHeightAndDoFluidPushing(TagKey<Fluid>, double)/call add [1/2]", "after Entity/updateFluidHeightAndDoFluidPushing(TagKey<Fluid>, double)/use i [1/3]", """
                final int minChunkZ = minBlockZ >> 4;
                final int maxChunkZ = maxBlockZ >> 4;

                final net.minecraft.world.level.chunk.ChunkSource chunkSource = world.getChunkSource();

                for (int currChunkZ = minChunkZ; currChunkZ <= maxChunkZ; ++currChunkZ) {
                    for (int currChunkX = minChunkX; currChunkX <= maxChunkX; ++currChunkX) {
                        final net.minecraft.world.level.chunk.LevelChunkSection[] sections = chunkSource.getChunk(currChunkX, currChunkZ, net.minecraft.world.level.chunk.status.ChunkStatus.FULL, false).getSections();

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

                            final net.minecraft.world.level.chunk.PalettedContainer<net.minecraft.world.level.block.state.BlockState> blocks = section.states;

                            final int minXIterate = currChunkX == minChunkX ? (minBlockX & 15) : 0;
                            final int maxXIterate = currChunkX == maxChunkX ? (maxBlockX & 15) : 15;
                            final int minZIterate = currChunkZ == minChunkZ ? (minBlockZ & 15) : 0;
                            final int maxZIterate = currChunkZ == maxChunkZ ? (maxBlockZ & 15) : 15;
                            final int minYIterate = currChunkY == minChunkY ? (minBlockY & 15) : 0;
                            final int maxYIterate = currChunkY == maxChunkY ? (maxBlockY & 15) : 15;

                            for (int currY = minYIterate; currY <= maxYIterate; ++currY) {
                                for (int currZ = minZIterate; currZ <= maxZIterate; ++currZ) {
                                    for (int currX = minXIterate; currX <= maxXIterate; ++currX) {
                                        final FluidState fluidState = blocks.get((currX) | (currZ << 4) | ((currY) << 8)).getFluidState();

                                        if (fluidState.isEmpty() || !fluidState.is(fluid)) {
                                            continue;
                                        }

                                        mutablePos.set(currX | (currChunkX << 4), currY | (currChunkY << 4), currZ | (currChunkZ << 4));

                                        final double height = (double)((float)mutablePos.getY() + fluidState.getHeight(world, mutablePos));
                                        final double diff = height - boundingBox.minY;

                                        if (diff < 0.0) {
                                            continue;
                                        }

                                        inFluid = true;
                                        maxHeightDiff = Math.max(maxHeightDiff, diff);

                                        if (!isPushable) {
                                            continue;
                                        }

                                        ++totalPushes;

                                        final Vec3 flow = fluidState.getFlow(world, mutablePos);

                                        if (diff < 0.4) {
                                            pushVector = pushVector.add(flow.scale(diff));
                                        } else {
                                            pushVector = pushVector.add(flow);
        """);
        source.insert("after Entity/updateFluidHeightAndDoFluidPushing(TagKey<Fluid>, double)/block [4/14]", """
                }
        """);
        source.replace("before Entity/updateFluidHeightAndDoFluidPushing(TagKey<Fluid>, double)/if [6/9]", "after Entity/updateFluidHeightAndDoFluidPushing(TagKey<Fluid>, double)/if [7/9]", """
                this.fluidHeight.put(fluid, maxHeightDiff);
        """);
        source.replace("before Entity/updateFluidHeightAndDoFluidPushing(TagKey<Fluid>, double)/use Player", "after Entity/updateFluidHeightAndDoFluidPushing(TagKey<Fluid>, double)/if [8/9]", """
                if (pushVector.lengthSqr() == 0.0) {
                    return inFluid;
                }
        """);
        source.replace("before Entity/updateFluidHeightAndDoFluidPushing(TagKey<Fluid>, double)/deltaMovement", "after Entity/updateFluidHeightAndDoFluidPushing(TagKey<Fluid>, double)/if [9/9]", """
                // note: totalPushes != 0 as pushVector != 0
                pushVector = pushVector.scale(1.0 / totalPushes);
                final Vec3 currMovement = this.getDeltaMovement();
        """);
        source.replace("before Entity/updateFluidHeightAndDoFluidPushing(TagKey<Fluid>, double)/call setDeltaMovement", "after Entity/updateFluidHeightAndDoFluidPushing(TagKey<Fluid>, double)/if [6/9]", """
                if (!((Entity)(Object)this instanceof Player)) {
                    pushVector = pushVector.normalize();
                }
        """);
        source.replace("before Entity/updateFluidHeightAndDoFluidPushing(TagKey<Fluid>, double)/call put", "tail Entity/updateFluidHeightAndDoFluidPushing(TagKey<Fluid>, double)/block [3/14]", """
                pushVector = pushVector.scale(flowScale);
                if (Math.abs(currMovement.x) < 0.003 && Math.abs(currMovement.z) < 0.003 && pushVector.length() < 0.0045000000000000005) {
                    pushVector = pushVector.normalize().scale(0.0045000000000000005);
        """);
        source.insert("tail Entity/updateFluidHeightAndDoFluidPushing(TagKey<Fluid>, double)", """

                this.setDeltaMovement(currMovement.add(pushVector));

                // note: inFluid = true here as pushVector != 0
                return true;
        """);
        source.insert("after Entity/updateFluidHeightAndDoFluidPushing(TagKey<Fluid>, double)", """
            // Paper end - optimise collisions
        """);
        source.insert("head Entity/setDeltaMovement(Vec3)", """
                synchronized (this.posLock) { // Paper - detailed watchdog information
        """);
        source.insert("tail Entity/setDeltaMovement(Vec3)", """
                } // Paper - detailed watchdog information
        """);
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
        source.insert("before Entity/setPosRaw(double, double, double)/new Vec3", """
                    synchronized (this.posLock) { // Paper - detailed watchdog information
        """);
        source.insert("before Entity/setPosRaw(double, double, double)/floor", """
                    } // Paper - detailed watchdog information
        """);
        source.insert("tail Entity/setPosRaw(double, double, double)", """
                // Paper start - Block invalid positions and bounding box; don't allow desync of pos and AABB
                // hanging has its own special logic
                if (!(this instanceof net.minecraft.world.entity.decoration.HangingEntity) && (forceBoundingBoxUpdate || this.position.x != x || this.position.y != y || this.position.z != z)) {
                    this.setBoundingBox(this.makeBoundingBox());
                }
                // Paper end - Block invalid positions and bounding box
        """);
        source.insert("before Entity/setRemoved(Entity.RemovalReason)/equal_to", """
                // CraftBukkit start - add Bukkit remove cause
                this.setRemoved(removalReason, null);
            }

            @Override
            public final void setRemoved(Entity.RemovalReason removalReason, org.bukkit.event.entity.EntityRemoveEvent.Cause cause) {
                // Paper start - rewrite chunk system
                if (!((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemLevel)this.level).moonrise$getEntityLookup().canRemoveEntity((Entity)(Object)this)) {
                    LOGGER.warn("Entity " + this + " is currently prevented from being removed from the world since it is processing section status updates", new Throwable());
                    return;
                }
                // Paper end - rewrite chunk system
                org.bukkit.craftbukkit.event.CraftEventFactory.callEntityRemoveEvent(this, cause);
                // CraftBukkit end
                final boolean alreadyRemoved = this.removalReason != null; // Paper - Folia schedulers
        """);
        source.replace("Entity/setRemoved(Entity.RemovalReason)/call forEach", """
                if (this.removalReason != Entity.RemovalReason.UNLOADED_TO_CHUNK) { this.getPassengers().forEach(Entity::stopRiding); } // Paper - rewrite chunk system
        """);
        source.insert("tail Entity/setRemoved(Entity.RemovalReason)", """
                // Paper start - Folia schedulers
                if (!(this instanceof ServerPlayer) && removalReason != RemovalReason.CHANGED_DIMENSION && !alreadyRemoved) {
                    // Players need to be special cased, because they are regularly removed from the world
                    this.retireScheduler();
                }
                // Paper end - Folia schedulers
        """);
        source.insert("before Entity/setLevelCallback(EntityInLevelCallback)", """
            // Paper start - Folia schedulers
            /**
             * Invoked only when the entity is truly removed from the server, never to be added to any world.
             */
            public final void retireScheduler() {
                // we need to force create the bukkit entity so that the scheduler can be retired...
                this.getBukkitEntity().taskScheduler.retire();
            }
            // Paper end - Folia schedulers

        """);
        source.replace("before Entity/shouldBeSaved()/call isVehicle", "tail Entity/shouldBeSaved()", """
                    && (!this.isVehicle() || !((ca.spottedleaf.moonrise.patches.chunk_system.entity.ChunkSystemEntity)this).moonrise$hasAnyPlayerPassengers()); // Paper - rewrite chunk system
        """);
        source.insert("tail Entity", """

            // Paper start - Expose entity id counter
            public static int nextEntityId() {
                return ENTITY_COUNTER.incrementAndGet();
            }

            public boolean isTicking() {
                return ((ServerLevel) this.level).isPositionEntityTicking(this.blockPosition());
            }
            // Paper end - Expose entity id counter
        """);
    }
}
