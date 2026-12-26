package io.papermc.paper.transforms.net.minecraft.world.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Entity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("access spigotmc", "");
        source.replace("before Entity", "after Entity/use Nameable", """
        public abstract class Entity implements SyncedDataHolder, Nameable, EntityAccess, ScoreHolder, ca.spottedleaf.moonrise.patches.chunk_system.entity.ChunkSystemEntity, ca.spottedleaf.moonrise.patches.entity_tracker.EntityTrackerEntity {  // Paper - rewrite chunk system // Paper - optimise entity tracker
        """);
        source.insert("before Entity/isLevelAtLeast(CompoundTag, int)", """
            public boolean preserveMotion = true; // Paper - Fix Entity Teleportation and cancel velocity if teleported; keep initial motion on first setPositionRotation
        """);
        source.insert("before Entity/bukkitEntity", """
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
        """);
        source.replace("Entity/getBukkitEntity()/assignment", """
                    // Paper start - Folia schedulers
                    synchronized (this) {
                        if (this.bukkitEntity == null) {
                            return this.bukkitEntity = CraftEntity.getEntity(this.level.getCraftServer(), this);
                        }
                    }
                    // Paper end - Folia schedulers
        """);
        source.insert("after Entity/getBukkitEntity()", """
            // Paper start
            public CraftEntity getBukkitEntityRaw() {
                return this.bukkitEntity;
            }
            // Paper end
        """);
        source.insert("before Entity/projectileSource", """
            @Nullable // Paper - Refresh ProjectileSource for projectiles
        """);
        source.replace("Entity/tickTimer", "");
        source.replace("head Entity/inactiveTick()", "before Entity/getBukkitYaw()", """
            // Spigot end
            protected int numCollisions = 0; // Paper - Cap entity collisions
            public boolean fromNetherPortal; // Paper - Add option to nerf pigmen from nether portals
            public long activatedImmunityTick = Integer.MIN_VALUE; // Paper - EAR
            public boolean isTemporarilyActive; // Paper - EAR
            public boolean spawnedViaMobSpawner; // Paper - Yes this name is similar to above, upstream took the better one
            // Paper start - Entity origin API
            @javax.annotation.Nullable
            private org.bukkit.util.Vector origin;
            @javax.annotation.Nullable
            private UUID originWorld;
            public boolean freezeLocked = false; // Paper - Freeze Tick Lock API
            public boolean fixedPose = false; // Paper - Expand Pose API
            private final int despawnTime; // Paper - entity despawn time limit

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
        """);
        source.replace("after Entity/isChunkLoaded()", "before Entity/<init>(EntityType<?>, Level)", """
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
        source.insert("before Entity/<init>(EntityType<?>, Level)/call of", """
                this.despawnTime = type == EntityType.PLAYER ? -1 : world.paperConfig().entities.spawning.despawnTime.getOrDefault(type, io.papermc.paper.configuration.type.number.IntOr.Disabled.DISABLED).or(-1); // Paper - entity despawn time limit
        """);
        source.replace("Entity/<init>(EntityType<?>, Level)/call create", """
                this.random = SHARED_RANDOM; // Paper - Share random for entities to make them more random
        """);
        source.replace("head Entity/refreshEntityData(ServerPlayer)", "after Entity/refreshEntityData(ServerPlayer)/list", """
                List<SynchedEntityData.DataValue<?>> list = this.entityData.packAll(); // Paper - Update EVERYTHING not just not default
        """);
        source.replace("before Entity/refreshEntityData(ServerPlayer)/if", "after Entity/refreshEntityData(ServerPlayer)/not_equal_to", """
                if (list != null && to.getBukkitEntity().canSee(this.getBukkitEntity())) { // Paper
        """);
        source.replace("after Entity/refreshEntityData(ServerPlayer)", "before Entity/equals(Object)", """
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

                to.connection.send(new ClientboundSetEntityDataPacket(this.id, values));
            }
            // Paper end

        """);
        source.insert("head Entity/setPose(net.minecraft.world.entity.Pose)", """
                if (this.fixedPose) return; // Paper - Expand Pose API
        """);
        source.replace("Entity/setPose(net.minecraft.world.entity.Pose)/use Pose", """
                // Paper start - Don't fire sync event during generation
                if (!this.generation) {
                    this.level.getCraftServer().getPluginManager().callEvent(new EntityPoseChangeEvent(this.getBukkitEntity(), Pose.values()[pose.ordinal()]));
                }
                // Paper end - Don't fire sync event during generation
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
        source.replace("before Entity/postTick()/if", "after Entity/postTick()/instance_of", """
                if (!(this instanceof ServerPlayer) && this.isAlive()) { // Paper - don't attempt to teleport dead entities
        """);
        source.insert("before Entity/baseTick()/access inBlockState", """
                if (firstTick && this instanceof net.minecraft.world.entity.NeutralMob neutralMob) neutralMob.tickInitialPersistentAnger(level); // Paper - Prevent entity loading causing async lookups
        """);
        source.replace("Entity/baseTick()/call getTicksFrozen", """
                        if (this.getTicksFrozen() > 0 && !freezeLocked) { // Paper - Freeze Tick Lock API
        """);
        source.replace("head Entity/checkBelowWorld()", "after Entity/checkBelowWorld()/minus", """
                if (!this.level.getWorld().isVoidDamageEnabled()) return; // Paper - check if void damage is enabled on the world
                // Paper start - Configurable nether ceiling damage
                if (this.getY() < (double) (this.level.getMinY() + this.level.getWorld().getVoidDamageMinBuildHeightOffset()) || (this.level.getWorld().getEnvironment() == org.bukkit.World.Environment.NETHER // Paper - use configured min build height offset
                    && this.level.paperConfig().environment.netherCeilingVoidDamageHeight.test(v -> this.getY() >= v)
                    && (!(this instanceof Player player) || !player.getAbilities().invulnerable))) {
                    // Paper end - Configurable nether ceiling damage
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
        source.insert("after Entity/move(MoverType, Vec3)/if [4/18]", """
                    // Paper start - ignore movement changes while inactive.
                    if (isTemporarilyActive && !(this instanceof ItemEntity) && movement == getDeltaMovement() && type == MoverType.SELF) {
                        setDeltaMovement(Vec3.ZERO);
                        gameprofilerfiller.pop();
                        return;
                    }
                    // Paper end
        """);
        source.replace("Entity/move(MoverType, Vec3)/event", """
                                VehicleBlockCollisionEvent event = new VehicleBlockCollisionEvent(vehicle, bl, org.bukkit.craftbukkit.util.CraftVector.toBukkit(originalMovement)); // Paper - Expose pre-collision velocity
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
        source.replace("head Entity/getOnPos(float)", "after Entity/getOnPos(float)/call isPresent", """
                if (this.mainSupportingBlockPos.isPresent() && this.level().getChunkIfLoadedImmediately(this.mainSupportingBlockPos.get()) != null) { // Paper - ensure no loads
        """);
        source.replace("head Entity/collide(Vec3)", "after Entity/collide(Vec3)/if [2/3]", """
                // Paper start - optimise collisions
                final boolean xZero = movement.x == 0.0;
                final boolean yZero = movement.y == 0.0;
                final boolean zZero = movement.z == 0.0;
                if (xZero & yZero & zZero) {
                    return movement;
                }
        """);
        source.replace("before Entity/collide(Vec3)/list1", "after Entity/collide(Vec3)/i", """
                final AABB currentBox = this.getBoundingBox();
        """);
        source.replace("before Entity/collide(Vec3)/j", "after Entity/collide(Vec3)/use f1", """
                final List<VoxelShape> potentialCollisionsVoxel = new ArrayList<>();
                final List<AABB> potentialCollisionsBB = new ArrayList<>();
        """);
        source.replace("before Entity/collide(Vec3)/call horizontalDistanceSqr", "after Entity/collide(Vec3)/d0", """
                final AABB initialCollisionBox;
                if (xZero & zZero) {
                    // note: xZero & zZero -> collision on x/z == 0 -> no step height calculation
                    // this specifically optimises entities standing still
                    initialCollisionBox = movement.y < 0.0 ?
                        ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.cutDownwards(currentBox, movement.y) : ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.cutUpwards(currentBox, movement.y);
                } else {
                    initialCollisionBox = currentBox.expandTowards(movement);
                }
        """);
        source.replace("before Entity/collide(Vec3)/use d0", "after Entity/collide(Vec3)/if [3/3]", """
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
        source.insert("tail Entity/absRotateTo(float, float)", """
                this.setYHeadRot(yaw); // Paper - Update head rotation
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
                this.setYHeadRot(yaw); // Paper - Update head rotation
        """);
        source.insert("before Entity/push(Entity)/d0", """
                        if (this.level.paperConfig().collisions.onlyPlayersCollide && !(entity instanceof ServerPlayer || this instanceof ServerPlayer)) return; // Paper - Collision option for requiring a player participant
        """);
        source.replace("head Entity/push(double, double, double)", "after Entity/push(double, double, double)/call add", """
                // Paper start - Add EntityKnockbackByEntityEvent and EntityPushedByEntityAttackEvent
                this.push(deltaX, deltaY, deltaZ, null);
            }

            public void push(double deltaX, double deltaY, double deltaZ, @org.jetbrains.annotations.Nullable Entity pushingEntity) {
                org.bukkit.util.Vector delta = new org.bukkit.util.Vector(deltaX, deltaY, deltaZ);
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
        source.replace("after Entity/load(CompoundTag)/if [9/13]", "before Entity/load(CompoundTag)/call getBukkitEntity", """
                    // CraftBukkit end

                    // CraftBukkit start
                    // Paper - move world parsing/loading to PlayerList#placeNewPlayer
        """);
        source.insert("before Entity/load(CompoundTag)/throwable", """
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
        source.insert("before Entity/spawnAtLocation(ServerLevel, ItemStack, float)/call isEmpty", """
                // Paper start - Restore vanilla drops behavior
                return this.spawnAtLocation(world, stack, yOffset, null);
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
            public ItemEntity spawnAtLocation(ServerLevel world, ItemStack stack, float yOffset, @Nullable java.util.function.Consumer<? super ItemEntity> delayedAddConsumer) {
                // Paper end - Restore vanilla drops behavior
        """);
        source.replace("Entity/spawnAtLocation(ServerLevel, ItemStack, float)/call add", """
                        // Paper start - Restore vanilla drops behavior
                        ((net.minecraft.world.entity.LivingEntity) this).drops.add(new net.minecraft.world.entity.Entity.DefaultDrop(stack, itemStack -> {
                            ItemEntity itemEntity = new ItemEntity(this.level, this.getX(), this.getY() + (double) yOffset, this.getZ(), itemStack); // stack is copied before consumer
                            itemEntity.setDefaultPickUpDelay();
                            this.level.addFreshEntity(itemEntity);
                            if (delayedAddConsumer != null) delayedAddConsumer.accept(itemEntity);
                        }));
                        // Paper end - Restore vanilla drops behavior
        """);
        source.replace("Entity/spawnAtLocation(ServerLevel, ItemStack, float)/plus", """
                    ItemEntity entityitem = new ItemEntity(world, this.getX(), this.getY() + (double) yOffset, this.getZ(), stack.copy()); // Paper - copy so we can destroy original
                    stack.setCount(0); // Paper - destroy this item - if this ever leaks due to game bugs, ensure it doesn't dupe
        """);
        source.replace("Entity/spawnAtLocation(ServerLevel, ItemStack, float)/call setDefaultPickUpDelay", """
                    entityitem.setDefaultPickUpDelay(); // Paper - diff on change (in dropConsumer)
                    // Paper start - Call EntityDropItemEvent
                    return this.spawnAtLocation(world, entityitem);
                }
            }
            @Nullable
            public ItemEntity spawnAtLocation(ServerLevel world, ItemEntity entityitem) {
                {
                    // Paper end - Call EntityDropItemEvent
        """);
        source.insert("head Entity/isInWall()", """
                // Paper start - optimise collisions
        """);
        source.replace("after Entity/isInWall()/boolean_literal", "after Entity/isInWall()/use f", """
                }
        """);
        source.replace("before Entity/isInWall()/use BlockPos", "after Entity/isInWall()/iblockdata", """
                final double reducedWith = (double)(this.dimensions.width() * 0.8F);
                final AABB boundingBox = AABB.ofSize(this.getEyePosition(), reducedWith, 1.0E-6D, reducedWith);
                final Level world = this.level;
        """);
        source.replace("before Entity/isInWall()/call getX", "after Entity/isInWall()/call anyMatch", """
                if (ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.isEmpty(boundingBox)) {
                    return false;
        """);
        source.insert("tail Entity/isInWall()", """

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
                }

                return false;
                // Paper end - optimise collisions
        """);
        source.replace("Entity/interact(Player, InteractionHand)/call callPlayerUnleashEntityEvent", """
                            // Paper start - Expand EntityUnleashEvent
                            org.bukkit.event.player.PlayerUnleashEntityEvent event = CraftEventFactory.callPlayerUnleashEntityEvent(this, player, hand, !player.hasInfiniteMaterials());
                            if (event.isCancelled()) {
                                // Paper end - Expand EntityUnleashEvent
        """);
        source.replace("Entity/interact(Player, InteractionHand)/call dropLeash", """
                            leashable.dropLeash(true, event.isDropLeash()); // Paper - Expand EntityUnleashEvent
        """);
        source.replace("Entity/interact(Player, InteractionHand)/call resendItemInHands", """
                                // ((ServerPlayer) player).resendItemInHands(); // SPIGOT-7615: Resend to fix client desync with used item // Paper - Fix inventory desync
        """);
        source.insert("before Entity/interact(Player, InteractionHand)/return [3/5]", """
                                player.containerMenu.sendAllDataToRemote(); // Paper - Fix inventory desync
        """);
        source.replace("head Entity/startRiding(Entity, boolean)", "after Entity/startRiding(Entity, boolean)/equal_to [1/2]", """
                if (entity == this.vehicle || entity.level != this.level) { // Paper - Ensure entity passenger world matches ridden entity (bad plugins)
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
        source.replace("before Entity/removePassenger(Entity)", "after Entity/removePassenger(Entity)/entity", """
            // Paper start - Force entity dismount during teleportation
            protected boolean removePassenger(Entity entity) { return removePassenger(entity, false);}
            protected boolean removePassenger(Entity entity, boolean suppressCancellation) { // CraftBukkit
                // Paper end - Force entity dismount during teleportation
        """);
        source.replace("Entity/removePassenger(Entity)/type_cast [3/5]", """
                                (LivingEntity) entity.getBukkitEntity(), !suppressCancellation // Paper - Force entity dismount during teleportation
        """);
        source.replace("Entity/removePassenger(Entity)/new EntityDismountEvent", """
                    EntityDismountEvent event = new EntityDismountEvent(entity.getBukkitEntity(), this.getBukkitEntity(), !suppressCancellation); // Paper - Force entity dismount during teleportation
        """);
        source.insert("head Entity/getTeam()/block", """
                if (!this.level().paperConfig().scoreboards.allowNonPlayerEntitiesOnScoreboards && !(this instanceof Player)) { return null; } // Paper - Perf: Disable Scoreboards for non players by default
        """);
        source.insert("after Entity/thunderHit(ServerLevel, LightningBolt)/boolean_literal", """
                    // Paper start - fix EntityCombustEvent cancellation
                    } else {
                        this.setRemainingFireTicks(this.remainingFireTicks - 1);
                    // Paper end - fix EntityCombustEvent cancellation
        """);
        source.replace("Entity/thunderHit(ServerLevel, LightningBolt)/use world", """
                if (!this.hurtServer(world, this.damageSources().lightningBolt().customEventDamager(lightning), 5.0F)) { // Paper - fix DamageSource API
        """);
        source.replace("before Entity/toString()/use s", "tail Entity/toString()", """
                return this.removalReason != null ? String.format(Locale.ROOT, "%s['%s'/%d, uuid='%s', l='%s', x=%.2f, y=%.2f, z=%.2f, cpos=%s, tl=%d, v=%b, removed=%s]", this.getClass().getSimpleName(), this.getName().getString(), this.id, this.uuid, s, this.getX(), this.getY(), this.getZ(), this.chunkPosition(), this.tickCount, this.valid, this.removalReason) : String.format(Locale.ROOT, "%s['%s'/%d, uuid='%s', l='%s', x=%.2f, y=%.2f, z=%.2f, cpos=%s, tl=%d, v=%b]", this.getClass().getSimpleName(), this.getName().getString(), this.id, this.uuid, s, this.getX(), this.getY(), this.getZ(), this.chunkPosition(), this.tickCount, this.valid); // Paper - add more info
        """);
        source.insert("head Entity/restoreFrom(Entity)", """
                // Paper start - Forward CraftEntity in teleport command
                CraftEntity bukkitEntity = original.bukkitEntity;
                if (bukkitEntity != null) {
                    bukkitEntity.setHandle(this);
                    this.bukkitEntity = bukkitEntity;
                }
                // Paper end - Forward CraftEntity in teleport command
        """);
        source.insert("before Entity/teleport(TeleportTransition)/use world", """
                // Paper start - Fix item duplication and teleport issues
                if ((!this.isAlive() || !this.valid) && (teleportTarget.newLevel() != world)) {
                    LOGGER.warn("Illegal Entity Teleport " + this + " to " + teleportTarget.newLevel() + ":" + teleportTarget.position(), new Throwable());
                    return null;
                }
                // Paper end - Fix item duplication and teleport issues
        """);
        source.insert("before Entity/teleport(TeleportTransition)/to", """
                        Vec3 velocity = absolutePosition.deltaMovement(); // Paper
        """);
        source.replace("before Entity/teleport(TeleportTransition)/teleEvent", "after Entity/teleport(TeleportTransition)/call isCancelled", """
                        // Paper start - gateway-specific teleport event
                        final EntityTeleportEvent teleEvent;
                        if (this.portalProcess != null && this.portalProcess.isSamePortal(((net.minecraft.world.level.block.EndGatewayBlock) net.minecraft.world.level.block.Blocks.END_GATEWAY)) && this.level.getBlockEntity(this.portalProcess.getEntryPosition()) instanceof net.minecraft.world.level.block.entity.TheEndGatewayBlockEntity theEndGatewayBlockEntity) {
                            teleEvent = new com.destroystokyo.paper.event.entity.EntityTeleportEndGatewayEvent(this.getBukkitEntity(), this.getBukkitEntity().getLocation(), to, new org.bukkit.craftbukkit.block.CraftEndGateway(to.getWorld(), theEndGatewayBlockEntity));
                            teleEvent.callEvent();
                        } else {
                            teleEvent = CraftEventFactory.callEntityTeleportEvent(this, to);
                        }
                        // Paper end - gateway-specific teleport event
                        if (teleEvent.isCancelled() || teleEvent.getTo() == null) {
        """);
        source.insert("after Entity/teleport(TeleportTransition)/use Set", """
                            // Paper start - Call EntityPortalExitEvent
                            velocity = Vec3.ZERO;
        """);
        source.insert("after Entity/teleport(TeleportTransition)/if [4/6]", """
                        if (this.portalProcess != null) { // if in a portal
                            CraftEntity bukkitEntity = this.getBukkitEntity();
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
                                teleportTarget = new TeleportTransition(((CraftWorld) to.getWorld()).getHandle(), CraftLocation.toVec3D(to), velocity, to.getYaw(), to.getPitch(), teleportTarget.missingRespawnBlock(), teleportTarget.asPassenger(), Set.of(), teleportTarget.postTeleportTransition(), teleportTarget.cause());
                            }
                        }
                        if (this.isRemoved()) {
                            return null;
                        }
                        // Paper end - Call EntityPortalExitEvent
        """);
        source.insert("before Entity/teleportCrossDimension(ServerLevel, TeleportTransition)/call restoreFrom", """
                    // Paper start - Fix item duplication and teleport issues
                    if (this instanceof Leashable leashable) {
                        leashable.dropLeash(true, true); // Paper drop lead
                    }
                    // Paper end - Fix item duplication and teleport issues
        """);
        source.replace("before Entity/teleportCrossDimension(ServerLevel, TeleportTransition)/call setHandle", "after Entity/teleportCrossDimension(ServerLevel, TeleportTransition)/access bukkitEntity", """
                    //this.getBukkitEntity().setHandle(entity);
                    //entity.bukkitEntity = this.getBukkitEntity(); // Paper - forward CraftEntity in teleport command; moved to Entity#restoreFrom
        """);
        source.replace("before Entity/removeAfterChangingDimensions()/if", "after Entity/removeAfterChangingDimensions()/use leashable", """
                if (this instanceof Leashable leashable && leashable.isLeashed()) { // Paper - only call if it is leashed
                    // Paper start - Expand EntityUnleashEvent
                    final EntityUnleashEvent event = new EntityUnleashEvent(this.getBukkitEntity(), UnleashReason.UNKNOWN, false); // CraftBukkit
                    event.callEvent();
                    leashable.dropLeash(true, event.isDropLeash());
                    // Paper end - Expand EntityUnleashEvent
        """);
        source.replace("Entity/callPortalEvent(Entity, Location, PlayerTeleportEvent.TeleportCause, int, int)/event", """
                // Paper start
                final org.bukkit.PortalType portalType = switch (cause) {
                    case END_PORTAL -> org.bukkit.PortalType.ENDER;
                    case NETHER_PORTAL -> org.bukkit.PortalType.NETHER;
                    case END_GATEWAY -> org.bukkit.PortalType.END_GATEWAY; // not actually used yet
                    default -> org.bukkit.PortalType.CUSTOM;
                };
                EntityPortalEvent event = new EntityPortalEvent(bukkitEntity, enter, exit, searchRadius, true, creationRadius, portalType);
                // Paper end
        """);
        source.insert("head Entity/canTeleport(Level, Level)", """
                if (!this.isAlive() || !this.valid) return false; // Paper - Fix item duplication and teleport issues
        """);
        source.replace("tail Entity/stopSeenByPlayer(ServerPlayer)", "after Entity/stopSeenByPlayer(ServerPlayer)", """
            // Paper start - entity tracking events
            public void stopSeenByPlayer(ServerPlayer player) {
                // Since this event cannot be cancelled, we should call it here to catch all "un-tracks"
                if (io.papermc.paper.event.player.PlayerUntrackEntityEvent.getHandlerList().getRegisteredListeners().length > 0) {
                    new io.papermc.paper.event.player.PlayerUntrackEntityEvent(player.getBukkitEntity(), this.getBukkitEntity()).callEvent();
                }
            }
            // Paper end - entity tracking events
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
        source.insert("head Entity/getIndirectPassengers()", """
                // Paper start - optimise entity tracker
                final List<Entity> ret = new ArrayList<>();

                if (this.passengers.isEmpty()) {
                    return ret;
                }

                collectIndirectPassengers(ret, this.passengers);

                return ret;
                // Paper end - optimise entity tracker
            }
            private Iterable<Entity> getIndirectPassengers_old() {
                // Paper end - Optimize indirect passenger iteration
        """);
        source.insert("head Entity/hasExactlyOnePlayerPassenger()", """
                if (this.passengers.isEmpty()) { return false; } // Paper - Optimize indirect passenger iteration
        """);
        source.replace("before Entity/updateFluidHeightAndDoFluidPushing(TagKey<Fluid>, double)", "after Entity/updateFluidHeightAndDoFluidPushing(TagKey<Fluid>, double)/tag", """
            // Paper start - optimise collisions
            public boolean updateFluidHeightAndDoFluidPushing(final TagKey<Fluid> fluid, final double flowScale) {
        """);
        source.replace("tail Entity/updateFluidHeightAndDoFluidPushing(TagKey<Fluid>, double)/block [2/15]", "after Entity/updateFluidHeightAndDoFluidPushing(TagKey<Fluid>, double)/if [5/10]", """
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
        """);
        source.replace("before Entity/updateFluidHeightAndDoFluidPushing(TagKey<Fluid>, double)/call add [1/2]", "tail Entity/updateFluidHeightAndDoFluidPushing(TagKey<Fluid>, double)/block [9/15]", """
                                        if (!isPushable) {
                                            continue;
        """);
        source.replace("after Entity/updateFluidHeightAndDoFluidPushing(TagKey<Fluid>, double)/if [4/10]", "after Entity/updateFluidHeightAndDoFluidPushing(TagKey<Fluid>, double)/call immutable", """

                                        ++totalPushes;

                                        final Vec3 flow = fluidState.getFlow(world, mutablePos);

                                        if (diff < 0.4) {
                                            pushVector = pushVector.add(flow.scale(diff));
                                        } else {
                                            pushVector = pushVector.add(flow);
        """);
        source.replace("after Entity/updateFluidHeightAndDoFluidPushing(TagKey<Fluid>, double)/if [6/10]", "tail Entity/updateFluidHeightAndDoFluidPushing(TagKey<Fluid>, double)/block [8/15]", "");
        source.insert("after Entity/updateFluidHeightAndDoFluidPushing(TagKey<Fluid>, double)/block [4/15]", """
                }
        """);
        source.replace("before Entity/updateFluidHeightAndDoFluidPushing(TagKey<Fluid>, double)/if [7/10]", "after Entity/updateFluidHeightAndDoFluidPushing(TagKey<Fluid>, double)/if [8/10]", """
                this.fluidHeight.put(fluid, maxHeightDiff);
        """);
        source.replace("before Entity/updateFluidHeightAndDoFluidPushing(TagKey<Fluid>, double)/use Player", "after Entity/updateFluidHeightAndDoFluidPushing(TagKey<Fluid>, double)/if [9/10]", """
                if (pushVector.lengthSqr() == 0.0) {
                    return inFluid;
                }
        """);
        source.replace("Entity/updateFluidHeightAndDoFluidPushing(TagKey<Fluid>, double)/vec3d2", """
                // note: totalPushes != 0 as pushVector != 0
                pushVector = pushVector.scale(1.0 / totalPushes);
                final Vec3 currMovement = this.getDeltaMovement();
        """);
        source.replace("before Entity/updateFluidHeightAndDoFluidPushing(TagKey<Fluid>, double)/use speed", "after Entity/updateFluidHeightAndDoFluidPushing(TagKey<Fluid>, double)/d3", """
                if (!((Entity)(Object)this instanceof Player)) {
                    pushVector = pushVector.normalize();
                }
        """);
        source.replace("before Entity/updateFluidHeightAndDoFluidPushing(TagKey<Fluid>, double)/access x", "after Entity/updateFluidHeightAndDoFluidPushing(TagKey<Fluid>, double)/if [10/10]", """
                pushVector = pushVector.scale(flowScale);
                if (Math.abs(currMovement.x) < 0.003 && Math.abs(currMovement.z) < 0.003 && pushVector.length() < 0.0045000000000000005) {
                    pushVector = pushVector.normalize().scale(0.0045000000000000005);
                }
        """);
        source.replace("before Entity/updateFluidHeightAndDoFluidPushing(TagKey<Fluid>, double)/call setDeltaMovement", "after Entity/updateFluidHeightAndDoFluidPushing(TagKey<Fluid>, double)/if [7/10]", """
                this.setDeltaMovement(currMovement.add(pushVector));
        """);
        source.replace("before Entity/updateFluidHeightAndDoFluidPushing(TagKey<Fluid>, double)/call put", "tail Entity/updateFluidHeightAndDoFluidPushing(TagKey<Fluid>, double)", """
                // note: inFluid = true here as pushVector != 0
                return true;
        """);
        source.insert("after Entity/updateFluidHeightAndDoFluidPushing(TagKey<Fluid>, double)", """
            // Paper end - optimise collisions
        """);
        source.insert("head Entity/setDeltaMovement(Vec3)", """
                synchronized (this.posLock) { // Paper
        """);
        source.insert("tail Entity/setDeltaMovement(Vec3)", """
                } // Paper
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
                    synchronized (this.posLock) { // Paper
        """);
        source.insert("before Entity/setPosRaw(double, double, double)/i", """
                    } // Paper
        """);
        source.insert("tail Entity/setPosRaw(double, double, double)", """
                // Paper start - Block invalid positions and bounding box; don't allow desync of pos and AABB
                // hanging has its own special logic
                if (!(this instanceof net.minecraft.world.entity.decoration.HangingEntity) && (forceBoundingBoxUpdate || this.position.x != x || this.position.y != y || this.position.z != z)) {
                    this.setBoundingBox(this.makeBoundingBox());
                }
                // Paper end - Block invalid positions and bounding box
        """);
        source.insert("before Entity/setRemoved(Entity.RemovalReason, EntityRemoveEvent.Cause)/use cause", """
                // Paper start - rewrite chunk system
                if (!((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemLevel)this.level).moonrise$getEntityLookup().canRemoveEntity((Entity)(Object)this)) {
                    LOGGER.warn("Entity " + this + " is currently prevented from being removed from the world since it is processing section status updates", new Throwable());
                    return;
                }
                // Paper end - rewrite chunk system
        """);
        source.insert("before Entity/setRemoved(Entity.RemovalReason, EntityRemoveEvent.Cause)/equal_to", """
                final boolean alreadyRemoved = this.removalReason != null; // Paper - Folia schedulers
        """);
        source.replace("Entity/setRemoved(Entity.RemovalReason, EntityRemoveEvent.Cause)/call forEach", """
                if (this.removalReason != Entity.RemovalReason.UNLOADED_TO_CHUNK) { this.getPassengers().forEach(Entity::stopRiding); } // Paper - rewrite chunk system
        """);
        source.insert("tail Entity/setRemoved(Entity.RemovalReason, EntityRemoveEvent.Cause)", """
                // Paper start - Folia schedulers
                if (!(this instanceof ServerPlayer) && entity_removalreason != RemovalReason.CHANGED_DIMENSION && !alreadyRemoved) {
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
        source.replace("head Entity/shouldBeSaved()/block", "tail Entity/shouldBeSaved()", """
                return this.removalReason != null && !this.removalReason.shouldSave() ? false : (this.isPassenger() ? false : !this.isVehicle() || !((ca.spottedleaf.moonrise.patches.chunk_system.entity.ChunkSystemEntity)this).moonrise$hasAnyPlayerPassengers()); // Paper - rewrite chunk system
        """);
        source.insert("tail Entity", """

            // Paper start - Expose entity id counter
            public static int nextEntityId() {
                return ENTITY_COUNTER.incrementAndGet();
            }

            public boolean isTicking() {
                return ((net.minecraft.server.level.ServerLevel) this.level).isPositionEntityTicking(this.blockPosition());
            }
            // Paper end - Expose entity id counter
        """);
    }
}
