package io.papermc.paper.transforms.net.minecraft.world.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Entity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after access Vehicle", "after access spigotmc", "");
        source.replace("before Entity", "head Entity", """
        public abstract class Entity implements SyncedDataHolder, Nameable, EntityAccess, CommandSource, ScoreHolder, ca.spottedleaf.moonrise.patches.chunk_system.entity.ChunkSystemEntity, ca.spottedleaf.moonrise.patches.entity_tracker.EntityTrackerEntity { // Paper - rewrite chunk system // Paper - optimise entity tracker
        """);
        source.insert("after Entity/CURRENT_LEVEL", """
            public boolean preserveMotion = true; // Paper - Fix Entity Teleportation and cancel velocity if teleported; keep initial motion on first setPositionRotation
        """);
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
        source.replace("after Entity/getBukkitEntity()/equal_to", "after Entity/getBukkitEntity()/assignment", """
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
        source.insert("after Entity/maxAirTicks", """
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

        """);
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
        source.replace("Entity/<init>(EntityType<?>, Level)/call create", """
                this.random = SHARED_RANDOM; // Paper - Share random for entities to make them more random
        """);
        source.replace("head Entity/refreshEntityData(ServerPlayer)", "after Entity/refreshEntityData(ServerPlayer)/list", """
                List<SynchedEntityData.DataValue<?>> list = this.entityData.packAll(); // Paper - Update EVERYTHING not just not default
        """);
        source.replace("before Entity/refreshEntityData(ServerPlayer)/if", "before Entity/refreshEntityData(ServerPlayer)/call send", """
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
        source.replace("after Entity/setPose(net.minecraft.world.entity.Pose)/if", "after Entity/setPose(net.minecraft.world.entity.Pose)/call values", """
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
        source.replace("before Entity/postTick()/if", "after Entity/postTick()/instance_of", """
                if (!(this instanceof ServerPlayer) && this.isAlive()) { // Paper - don't attempt to teleport dead entities
        """);
        source.insert("after Entity/baseTick()/call push", """
                if (firstTick && this instanceof net.minecraft.world.entity.NeutralMob neutralMob) neutralMob.tickInitialPersistentAnger(level); // Paper - Prevent entity loading causing async lookups
        """);
        source.replace("Entity/baseTick()/call getTicksFrozen", """
                    if (this.getTicksFrozen() > 0 && !freezeLocked) { // Paper - Freeze Tick Lock API
        """);
        source.replace("head Entity/checkBelowWorld()", "after Entity/checkBelowWorld()/minus", """
                if (!this.level.getWorld().isVoidDamageEnabled()) return; // Paper - check if void damage is enabled on the world

                // Paper start - Configurable nether ceiling damage
                if (this.getY() < (double) (this.level.getMinBuildHeight() + this.level.getWorld().getVoidDamageMinBuildHeightOffset())  || (this.level.getWorld().getEnvironment() == org.bukkit.World.Environment.NETHER // Paper - use configured min build height offset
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
        source.insert("after Entity/move(MoverType, Vec3)/equal_to", """
                        this.activatedTick = Math.max(this.activatedTick, MinecraftServer.currentTick + 20); // Paper
                        this.activatedImmunityTick = Math.max(this.activatedImmunityTick, MinecraftServer.currentTick + 20);   // Paper
        """);
        source.insert("after Entity/move(MoverType, Vec3)/if [4/27]", """
                    // Paper start - ignore movement changes while inactive.
                    if (isTemporarilyActive && !(this instanceof ItemEntity) && movement == getDeltaMovement() && movementType == MoverType.SELF) {
                        setDeltaMovement(Vec3.ZERO);
                        this.level.getProfiler().pop();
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
        source.replace("head Entity/getOnPos(float)", "before Entity/getOnPos(float)/call get", """
                if (this.mainSupportingBlockPos.isPresent() && this.level().getChunkIfLoadedImmediately(this.mainSupportingBlockPos.get()) != null) { // Paper - ensure no loads
        """);
        source.replace("head Entity/collide(Vec3)", "after Entity/collide(Vec3)/flag3", """
                // Paper start - optimise collisions
                final boolean xZero = movement.x == 0.0;
                final boolean yZero = movement.y == 0.0;
                final boolean zZero = movement.z == 0.0;
                if (xZero & yZero & zZero) {
                    return movement;
                }
        """);
        source.replace("before Entity/collide(Vec3)/float_literal", "after Entity/collide(Vec3)/axisalignedbb2", """
                final Level world = this.level;
                final AABB currBoundingBox = this.getBoundingBox();
        """);
        source.replace("before Entity/collide(Vec3)/logical_complement", "after Entity/collide(Vec3)/assignment", """
                if (ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.isEmpty(currBoundingBox)) {
                    return movement;
                }

                final List<AABB> potentialCollisionsBB = new ArrayList<>();
                final List<VoxelShape> potentialCollisionsVoxel = new ArrayList<>();
                final double stepHeight = (double)this.maxUpStep();
                final AABB collisionBox;
                final boolean onGround = this.onGround;

                if (xZero & zZero) {
                    if (movement.y > 0.0) {
                        collisionBox = ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.cutUpwards(currBoundingBox, movement.y);
                    } else {
                        collisionBox = ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.cutDownwards(currBoundingBox, movement.y);
        """);
        source.replace("after Entity/collide(Vec3)/if [2/3]", "after Entity/collide(Vec3)/call add", """
                } else {
                    // note: xZero == false or zZero == false
                    if (stepHeight > 0.0 && (onGround || (movement.y < 0.0))) {
                        // don't bother getting the collisions if we don't need them.
                        if (movement.y <= 0.0) {
                            collisionBox = ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.expandUpwards(currBoundingBox.expandTowards(movement.x, movement.y, movement.z), stepHeight);
                        } else {
                            collisionBox = currBoundingBox.expandTowards(movement.x, Math.max(stepHeight, movement.y), movement.z);
        """);
        source.insert("after Entity/collide(Vec3)/if [3/3]", """
                    } else {
                        collisionBox = currBoundingBox.expandTowards(movement.x, movement.y, movement.z);
        """);
        source.replace("before Entity/collide(Vec3)/return [2/2]", "tail Entity/collide(Vec3)", """
                ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.getCollisions(
                    world, (Entity)(Object)this, collisionBox, potentialCollisionsVoxel, potentialCollisionsBB,
                    ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.COLLISION_FLAG_CHECK_BORDER,
                    null, null
                );

                if (potentialCollisionsVoxel.isEmpty() && potentialCollisionsBB.isEmpty()) {
                    return movement;
                }

                final Vec3 limitedMoveVector = ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.performCollisions(movement, currBoundingBox, potentialCollisionsVoxel, potentialCollisionsBB);

                if (stepHeight > 0.0
                    && (onGround || (limitedMoveVector.y != movement.y && movement.y < 0.0))
                    && (limitedMoveVector.x != movement.x || limitedMoveVector.z != movement.z)) {
                    Vec3 vec3d2 = ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.performCollisions(new Vec3(movement.x, stepHeight, movement.z), currBoundingBox, potentialCollisionsVoxel, potentialCollisionsBB);
                    final Vec3 vec3d3 = ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.performCollisions(new Vec3(0.0, stepHeight, 0.0), currBoundingBox.expandTowards(movement.x, 0.0, movement.z), potentialCollisionsVoxel, potentialCollisionsBB);

                    if (vec3d3.y < stepHeight) {
                        final Vec3 vec3d4 = ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.performCollisions(new Vec3(movement.x, 0.0D, movement.z), currBoundingBox.move(vec3d3), potentialCollisionsVoxel, potentialCollisionsBB).add(vec3d3);

                        if (vec3d4.horizontalDistanceSqr() > vec3d2.horizontalDistanceSqr()) {
                            vec3d2 = vec3d4;
                        }
                    }

                    if (vec3d2.horizontalDistanceSqr() > limitedMoveVector.horizontalDistanceSqr()) {
                        return vec3d2.add(ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.performCollisions(new Vec3(0.0D, -vec3d2.y + movement.y, 0.0D), currBoundingBox.move(vec3d2), potentialCollisionsVoxel, potentialCollisionsBB));
                    }

                    return limitedMoveVector;
                } else {
                    return limitedMoveVector;
                }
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
        source.insert("after Entity/spawnAtLocation(ItemStack, float)/stack", """
                // Paper start - Restore vanilla drops behavior
                return this.spawnAtLocation(stack, yOffset, null);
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
            public ItemEntity spawnAtLocation(ItemStack stack, float yOffset, @Nullable java.util.function.Consumer<? super ItemEntity> delayedAddConsumer) {
                // Paper end - Restore vanilla drops behavior
        """);
        source.replace("Entity/spawnAtLocation(ItemStack, float)/call add", """
                        // Paper start - Restore vanilla drops behavior
                        ((net.minecraft.world.entity.LivingEntity) this).drops.add(new net.minecraft.world.entity.Entity.DefaultDrop(stack, itemStack -> {
                            ItemEntity itemEntity = new ItemEntity(this.level, this.getX(), this.getY() + (double) yOffset, this.getZ(), itemStack); // stack is copied before consumer
                            itemEntity.setDefaultPickUpDelay();
                            this.level.addFreshEntity(itemEntity);
                            if (delayedAddConsumer != null) delayedAddConsumer.accept(itemEntity);
                        }));
                        // Paper end - Restore vanilla drops behavior
        """);
        source.replace("Entity/spawnAtLocation(ItemStack, float)/plus", """
                    ItemEntity entityitem = new ItemEntity(this.level(), this.getX(), this.getY() + (double) yOffset, this.getZ(), stack.copy()); // Paper - copy so we can destroy original
                    stack.setCount(0); // Paper - destroy this item - if this ever leaks due to game bugs, ensure it doesn't dupe
        """);
        source.replace("Entity/spawnAtLocation(ItemStack, float)/call setDefaultPickUpDelay", """
                    entityitem.setDefaultPickUpDelay(); // Paper - diff on change (in dropConsumer)
                    // Paper start - Call EntityDropItemEvent
                    return this.spawnAtLocation(entityitem);
                }
            }
            @Nullable
            public ItemEntity spawnAtLocation(ItemEntity entityitem) {
                {
                    // Paper end - Call EntityDropItemEvent
        """);
        source.insert("head Entity/isInWall()", """
                // Paper start - optimise collisions
        """);
        source.replace("after Entity/isInWall()/boolean_literal", "after Entity/isInWall()/call ofSize", """
                }
        """);
        source.replace("before Entity/isInWall()/call anyMatch", "after Entity/isInWall()/iblockdata", """
                final float reducedWith = this.dimensions.width() * 0.8F;
                final AABB box = AABB.ofSize(this.getEyePosition(), reducedWith, 1.0E-6D, reducedWith);
        """);
        source.replace("before Entity/isInWall()/call move", "after Entity/isInWall()/call anyMatch", """
                if (ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.isEmpty(box)) {
                    return false;
        """);
        source.insert("tail Entity/isInWall()", """

                final BlockPos.MutableBlockPos tempPos = new BlockPos.MutableBlockPos();

                final int minX = Mth.floor(box.minX);
                final int minY = Mth.floor(box.minY);
                final int minZ = Mth.floor(box.minZ);
                final int maxX = Mth.floor(box.maxX);
                final int maxY = Mth.floor(box.maxY);
                final int maxZ = Mth.floor(box.maxZ);

                final net.minecraft.world.level.chunk.ChunkSource chunkProvider = this.level.getChunkSource();

                long lastChunkKey = ChunkPos.INVALID_CHUNK_POS;
                net.minecraft.world.level.chunk.LevelChunk lastChunk = null;
                for (int fz = minZ; fz <= maxZ; ++fz) {
                    tempPos.setZ(fz);
                    for (int fx = minX; fx <= maxX; ++fx) {
                        final int newChunkX = fx >> 4;
                        final int newChunkZ = fz >> 4;
                        final net.minecraft.world.level.chunk.LevelChunk chunk = lastChunkKey == (lastChunkKey = ca.spottedleaf.moonrise.common.util.CoordinateUtils.getChunkKey(newChunkX, newChunkZ)) ?
                            lastChunk : (lastChunk = (net.minecraft.world.level.chunk.LevelChunk)chunkProvider.getChunk(newChunkX, newChunkZ, net.minecraft.world.level.chunk.status.ChunkStatus.FULL, true));
                        tempPos.setX(fx);
                        for (int fy = minY; fy <= maxY; ++fy) {
                            tempPos.setY(fy);

                            final BlockState state = chunk.getBlockState(tempPos);

                            if (((ca.spottedleaf.moonrise.patches.collisions.block.CollisionBlockState)state).moonrise$emptyCollisionShape() || !state.isSuffocating(this.level, tempPos)) {
                                continue;
                            }

                            // Yes, it does not use the Entity context stuff.
                            final VoxelShape collisionShape = state.getCollisionShape(this.level, tempPos);

                            if (collisionShape.isEmpty()) {
                                continue;
                            }

                            final AABB toCollide = box.move(-(double)fx, -(double)fy, -(double)fz);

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
        source.replace("head Entity/startRiding(Entity, boolean)", "head Entity/startRiding(Entity, boolean)/block [2/16]", """
                if (entity == this.vehicle || entity.level != this.level) { // Paper - Ensure entity passenger world matches ridden entity (bad plugins)
        """);
        source.insert("head Entity/removeVehicle()", """
                // Paper start - Force entity dismount during teleportation
                this.removeVehicle(false);
            }
            public void removeVehicle(boolean suppressCancellation) {
                // Paper end - Force entity dismount during teleportation
        """);
        source.replace("Entity/removeVehicle()/logical_complement", """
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
        source.replace("before Entity/removePassenger(Entity)", "head Entity/removePassenger(Entity)", """
            // Paper start - Force entity dismount during teleportation
            protected boolean removePassenger(Entity entity) { return removePassenger(entity, false);}
            protected boolean removePassenger(Entity entity, boolean suppressCancellation) { // CraftBukkit
                // Paper end - Force entity dismount during teleportation
        """);
        source.replace("after Entity/removePassenger(Entity)/type_cast [2/5]", "after Entity/removePassenger(Entity)/type_cast [3/5]", """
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
        source.replace("Entity/thunderHit(ServerLevel, LightningBolt)/call hurt", """
                if (!this.hurt(this.damageSources().lightningBolt().customEventDamager(lightning), 5.0F)) { // Paper - fix DamageSource API
        """);
        source.replace("before Entity/toString()/return", "tail Entity/toString()", """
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
        source.insert("before Entity/changeDimension(DimensionTransition)/instance_of", """
                // Paper start - Fix item duplication and teleport issues
                if (!this.isAlive() || !this.valid) {
                    LOGGER.warn("Illegal Entity Teleport " + this + " to " + teleportTarget.newLevel() + ":" + teleportTarget.pos(), new Throwable());
                    return null;
                }
                // Paper end - Fix item duplication and teleport issues
        """);
        source.replace("before Entity/changeDimension(DimensionTransition)/to", "after Entity/changeDimension(DimensionTransition)/call isCancelled", """
                        Location to = new Location(teleportTarget.newLevel().getWorld(), teleportTarget.pos().x, teleportTarget.pos().y, teleportTarget.pos().z, teleportTarget.yRot(), this.getXRot()); // Paper - use getXRot (doesn't respect DimensionTransition pitch)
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
        source.replace("after Entity/changeDimension(DimensionTransition)/call getTo", "after Entity/changeDimension(DimensionTransition)/call cause", """
                        // Paper start - Call EntityPortalExitEvent
                        if (this.portalProcess != null) { // if in a portal
                            CraftEntity bukkitEntity = this.getBukkitEntity();
                            Vec3 velocity = teleportTarget.speed();
                            org.bukkit.event.entity.EntityPortalExitEvent event = new org.bukkit.event.entity.EntityPortalExitEvent(
                                bukkitEntity,
                                bukkitEntity.getLocation(), to.clone(),
                                bukkitEntity.getVelocity(), org.bukkit.craftbukkit.util.CraftVector.toBukkit(velocity)
                            );
                            event.callEvent();

                            if (!event.isCancelled() && event.getTo() != null) {
                                to = event.getTo().clone();
                                velocity = org.bukkit.craftbukkit.util.CraftVector.toNMS(event.getAfter());
                            }
                            teleportTarget = new DimensionTransition(((CraftWorld) to.getWorld()).getHandle(), CraftLocation.toVec3D(to), velocity, to.getYaw(), to.getPitch(), teleportTarget.missingRespawnBlock(), teleportTarget.postDimensionTransition(), teleportTarget.cause());
                        }
                        if (this.isRemoved()) {
                            return null;
                        }
                        // Paper end - Call EntityPortalExitEvent
        """);
        source.insert("before Entity/changeDimension(DimensionTransition)/call restoreFrom", """
                                // Paper start - Fix item duplication and teleport issues
                                if (this instanceof Leashable leashable) {
                                    leashable.dropLeash(true, true); // Paper drop lead
                                }
                                // Paper end - Fix item duplication and teleport issues
        """);
        source.replace("before Entity/changeDimension(DimensionTransition)/call setHandle", "after Entity/changeDimension(DimensionTransition)/access bukkitEntity", """
                                // this.getBukkitEntity().setHandle(entity2); // Paper - forward CraftEntity in teleport command; moved to Entity#restoreFrom
                                // entity2.bukkitEntity = this.getBukkitEntity();
        """);
        source.replace("before Entity/removeAfterChangingDimensions()/if", "after Entity/removeAfterChangingDimensions()/call dropLeash", """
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
        source.replace("head Entity/canChangeDimensions(Level, Level)", "tail Entity/canChangeDimensions(Level, Level)", """
                return this.isAlive() && this.valid; // Paper - Fix item duplication and teleport issues
        """);
        source.replace("tail Entity/stopSeenByPlayer(ServerPlayer)", "head Entity/stopSeenByPlayer(ServerPlayer)", """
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
        source.insert("after Entity/setRemoved(Entity.RemovalReason, EntityRemoveEvent.Cause)/cause", """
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
        source.insert("after Entity/unsetRemoved()", """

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
                return ((net.minecraft.server.level.ServerChunkCache) level.getChunkSource()).isPositionTicking(this);
            }
            // Paper end - Expose entity id counter
        """);
    }
}
