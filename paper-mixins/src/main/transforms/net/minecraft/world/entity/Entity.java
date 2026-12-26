package io.papermc.paper.transforms.net.minecraft.world.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Entity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("Entity/use TypedInstance", """
            TypedInstance<EntityType<?>>, ca.spottedleaf.moonrise.patches.chunk_system.entity.ChunkSystemEntity, ca.spottedleaf.moonrise.patches.entity_tracker.EntityTrackerEntity { // Paper - rewrite chunk system // Paper - optimise entity tracker
            // CraftBukkit start
            private static final int CURRENT_LEVEL = 2;
            static boolean isLevelAtLeast(ValueInput input, int level) {
                return input.getIntOr("Bukkit.updateLevel", CURRENT_LEVEL) >= level;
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
            public org.bukkit.event.entity.CreatureSpawnEvent.@Nullable SpawnReason spawnReason; // Paper - Entity#getEntitySpawnReason

            private volatile org.bukkit.craftbukkit.entity.@Nullable CraftEntity bukkitEntity; // Paper - Folia schedulers - volatile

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
            public org.bukkit.craftbukkit.entity.@Nullable CraftEntity getBukkitEntityRaw() {
                return this.bukkitEntity;
            }
            // Paper end
        """);
        source.replace("Entity/call create", "    protected final RandomSource random = SHARED_RANDOM; // Paper - Share random for entities to make them more random\n");
        if (source.version().equals("26.3")) {
            source.replace("Entity/call newHashSet", """
                private final Set<String> tags = new io.papermc.paper.util.SizeLimitedSet<>(new it.unimi.dsi.fastutil.objects.ObjectOpenHashSet<>(), MAX_ENTITY_TAG_COUNT); // Paper - fully limit tag size - replace set impl
            """);
        } else {
            source.replace("Entity/tags", """
                private final Set<String> tags = new io.papermc.paper.util.SizeLimitedSet<>(new it.unimi.dsi.fastutil.objects.ObjectOpenHashSet<>(), MAX_ENTITY_TAG_COUNT); // Paper - fully limit tag size - replace set impl
            """);
        }
        source.insert("before Entity/inBlockState", """
            public net.kyori.adventure.util.TriState visualFire = net.kyori.adventure.util.TriState.NOT_SET; // Paper - improve visual fire API
        """);
        source.insert("after Entity/customData", """
            // CraftBukkit start
            public boolean persist = true;
            public boolean visibleByDefault = true;
            public boolean valid;
            public boolean inWorld = false;
            public boolean generation;
            public int maxAirTicks = this.getDefaultMaxAirSupply(); // CraftBukkit - SPIGOT-6907: re-implement LivingEntity#setMaximumAir()
            public org.bukkit.projectiles.@Nullable ProjectileSource projectileSource; // For projectiles only // Paper - Refresh ProjectileSource for projectiles
            public boolean lastDamageCancelled; // SPIGOT-5339, SPIGOT-6252, SPIGOT-6777: Keep track if the event was canceled
            public boolean persistentInvisibility = false;
            public @Nullable BlockPos lastLavaContact;
            // Marks an entity, that it was removed by a plugin via Entity#remove
            // Main use case currently is for SPIGOT-7487, preventing dropping of leash when leash is removed
            public boolean pluginRemoved = false;
            public org.bukkit.event.entity.EntityRemoveEvent.@Nullable Cause removeEventCause;
            protected int numCollisions = 0; // Paper - Cap entity collisions
            public boolean fromNetherPortal; // Paper - Add option to nerf pigmen from nether portals
            public boolean spawnedViaMobSpawner; // Paper - Yes this name is similar to above, upstream took the better one
            // Paper start
            public @Nullable Vec3 origin;
            public @Nullable UUID originWorld;
            // Paper end
            public boolean freezeLocked = false; // Paper - Freeze Tick Lock API
            public boolean fixedPose = false; // Paper - Expand Pose API
            private final int despawnTime; // Paper - entity despawn time limit
            public int totalEntityAge; // Paper - age-like counter for all entities
            public final io.papermc.paper.entity.activation.ActivationType activationType = io.papermc.paper.entity.activation.ActivationType.activationTypeFor(this); // Paper - EAR 2/tracking ranges
            // Paper start - EAR 2
            public final boolean defaultActivationState;
            public long activatedTick = Integer.MIN_VALUE;
            public boolean isTemporarilyActive;
            public long activatedImmunityTick = Integer.MIN_VALUE;

            public void inactiveTick() {
            }
            // Paper end - EAR 2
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
        if (source.version().equals("26.3")) {
            source.insert("before Entity/<init>(EntityType<?>, Level)/entityDataBuilder", """
                    // Paper start - EAR 2
                    if (level != null) {
                        this.defaultActivationState = io.papermc.paper.entity.activation.ActivationRange.initializeEntityActivationState(this, level.spigotConfig);
                    } else {
                        this.defaultActivationState = false;
                    }
                    // Paper end - EAR 2
            """);
        } else {
            source.insert("before Entity/<init>(EntityType<?>, Level)/entityDataBuilder", """
                    // Paper start - EAR 2
                    if (level != null) {
                        this.defaultActivationState = io.papermc.paper.entity.activation.ActivationRange.initializeEntityActivationState(this, level.paperConfig());
                    } else {
                        this.defaultActivationState = false;
                    }
                    // Paper end - EAR 2
            """);
        }
        source.insert("after Entity/<init>(EntityType<?>, Level)/call eyeHeight", """
                this.despawnTime = level == null || type == EntityTypes.PLAYER ? -1 : level.paperConfig().entities.spawning.despawnTime.getOrDefault(type, io.papermc.paper.configuration.type.number.IntOr.Disabled.DISABLED).or(-1); // Paper - entity despawn time limit
        """);
        source.insert("before Entity/isSpectator()", """
            // CraftBukkit start - SPIGOT-6907: re-implement LivingEntity#setMaximumAir()
            public int getDefaultMaxAirSupply() {
                return Entity.TOTAL_AIR_SUPPLY;
            }
            // CraftBukkit end

        """);
        source.replace("Entity/addTag(String)/call add", "        return this.tags.add(tag); // Paper - fully limit tag size - replace set impl\n");
        source.replace("Entity/kill(ServerLevel)/call remove", """
                this.remove(Entity.RemovalReason.KILLED, org.bukkit.event.entity.EntityRemoveEvent.Cause.DEATH); // CraftBukkit - add Bukkit remove cause
        """);
        source.replace("Entity/discard()/call remove", """
                // CraftBukkit start - add Bukkit remove cause
                this.discard(null);
            }

            public final void discard(org.bukkit.event.entity.EntityRemoveEvent.@Nullable Cause cause) {
                this.remove(Entity.RemovalReason.DISCARDED, cause);
                // CraftBukkit end
        """);
        source.insert("before Entity/equals(Object)", """
            // CraftBukkit start
            public void refreshEntityData(ServerPlayer to) {
                if (this.isRemoved()) return; // Paper - Don't send entity data for removed entities
                List<SynchedEntityData.DataValue<?>> values = this.entityData.packAll(); // Paper - Update EVERYTHING not just not default

                if (to.getBukkitEntity().canSee(this.getBukkitEntity())) { // Paper
                    to.connection.send(new net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket(this.getId(), values));
                }
            }
            // CraftBukkit end
            // Paper start
            // This method should only be used if the data of an entity could have become desynced
            // due to interactions on the client.
            public void resendPossiblyDesyncedEntityData(ServerPlayer player) {
                if (player.getBukkitEntity().canSee(this.getBukkitEntity())) {
                    ServerLevel level = (ServerLevel) this.level();
                    net.minecraft.server.level.ChunkMap.TrackedEntity tracker = level == null ? null : level.getChunkSource().chunkMap.entityMap.get(this.getId());
                    if (tracker == null) {
                        return;
                    }
                    final ServerEntity serverEntity = tracker.serverEntity;
                    final List<Packet<? super ClientGamePacketListener>> list = new ArrayList<>();
                    serverEntity.sendPairingData(player, list::add);
                    player.connection.send(new net.minecraft.network.protocol.game.ClientboundBundlePacket(list));
                }
            }

            // This method allows you to specifically resend certain data accessors to the client
            public void resendPossiblyDesyncedDataValues(List<EntityDataAccessor<?>> accessors, ServerPlayer to) {
                if (!to.getBukkitEntity().canSee(this.getBukkitEntity())) {
                    return;
                }

                final List<SynchedEntityData.DataValue<?>> values = new ArrayList<>(accessors.size());
                for (final EntityDataAccessor<?> accessor : accessors) {
                    final SynchedEntityData.DataItem<?> item = this.entityData.getItem(accessor);
                    values.add(item.value());
                }

                to.connection.send(new net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket(this.id, values));
            }
            // Paper end

        """);
        source.replace("Entity/remove(Entity.RemovalReason)/call setRemoved", """
                // CraftBukkit start - add Bukkit remove cause
                this.remove(reason, null);
            }

            public void remove(final Entity.RemovalReason reason, org.bukkit.event.entity.EntityRemoveEvent.@Nullable Cause eventCause) {
                this.setRemoved(reason, eventCause);
                // CraftBukkit end
        """);
        source.insert("before Entity/setPose(Pose)/call set", """
                if (this.fixedPose) return; // Paper - Expand Pose API
                // CraftBukkit start
                if (pose == this.getPose()) {
                    return;
                }
                if (!this.generation) {
                    this.level.getCraftServer().getPluginManager().callEvent(new org.bukkit.event.entity.EntityPoseChangeEvent(this.getBukkitEntity(), org.bukkit.entity.Pose.values()[pose.ordinal()]));
                }
                // CraftBukkit end
        """);
        source.replace("Entity/setRot(float, float)/yRot", """
            // CraftBukkit start - yaw was sometimes set to NaN, so we need to set it back to 0
            public void setRot(float yRot, float xRot) {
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
        source.replace("before Entity/setPos(double, double, double)/call setPosRaw", "after Entity/setPos(double, double, double)/call setBoundingBox", """
                this.setPosRaw(x, y, z, true); // Paper - Block invalid positions and bounding box; force update
                // this.setBoundingBox(this.makeBoundingBox()); // Paper - Block invalid positions and bounding box; move into setPosRaw
        """);
        source.insert("before Entity/tick()/call baseTick", """
                // Paper start - entity despawn time limit
                if (this.despawnTime >= 0 && this.totalEntityAge >= this.despawnTime) {
                    this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.DESPAWN);
                    return;
                }
                // Paper end - entity despawn time limit
        """);
        if (source.version().equals("26.3")) {
            source.insert("after Entity/commonTick()/postfix_increment", "        this.totalEntityAge++; // Paper - age-like counter for all entities\n");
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
        } else {
            source.insert("after Entity/commonTick()/postfix_increment", """
                    this.totalEntityAge++; // Paper - age-like counter for all entities
                }

                // CraftBukkit start
                public void postTick() {
                    // No clean way to break out of ticking once the entity has been copied to a new world, so instead we move the portalling later in the tick cycle
                    if (!(this instanceof ServerPlayer) && this.isAlive()) { // Paper - don't attempt to teleport dead entities
                        this.handlePortal();
                    }
            """);
            source.insert("after Entity/commonTick()", "    // CraftBukkit end\n");
        }
        source.insert("before Entity/baseTick()/call computeSpeed", """
                if (this.firstTick && this instanceof net.minecraft.world.entity.NeutralMob neutralMob) neutralMob.tickInitialPersistentAnger(this.level); // Paper - Prevent entity loading causing async lookups
        """);
        source.replace("Entity/baseTick()/call handlePortal", "        if (this instanceof ServerPlayer) this.handlePortal(); // CraftBukkit - Moved up to postTick\n");
        if (source.version().equals("26.3")) {
            source.insert("after Entity/baseTick()/double_literal", """
                        // CraftBukkit start
                    } else {
                        this.lastLavaContact = null;
                        // CraftBukkit end
            """);
        }
        source.replace("Entity/setSharedFlagOnFire(boolean)/call setSharedFlag", """
                this.setSharedFlag(FLAG_ONFIRE, this.visualFire.toBooleanOrElse(value)); // Paper - improve visual fire API
        """);
        source.replace("Entity/checkBelowWorld()/call getY", """
                if (!this.level.getWorld().isVoidDamageEnabled()) return; // Paper - check if void damage is enabled on the world
                // Paper start - Configurable nether ceiling damage
                if (this.getY() < (this.level.getMinY() + this.level.getWorld().getVoidDamageMinBuildHeightOffset()) || (this.level.getWorld().getEnvironment() == org.bukkit.World.Environment.NETHER // Paper - use configured min build height offset
                    && this.level.paperConfig().environment.netherCeilingVoidDamageHeight.test(v -> this.getY() >= v)
                    && (!(this instanceof Player player) || !player.getAbilities().invulnerable))) {
                    // Paper end - Configurable nether ceiling damage
        """);
        source.insert("before Entity/lavaIgnite()/call fireImmune", """
                // Paper start - track lava contact
                this.lavaIgnite(this.lastLavaContact); // fallback for minecarts if defined
            }

            public void lavaIgnite(@Nullable BlockPos pos) {
                // Paper end - track lava contact
        """);
        source.replace("Entity/lavaIgnite()/call igniteForSeconds", """
                    // CraftBukkit start - Fallen in lava TODO: this event spams!
                    if (this instanceof net.minecraft.world.entity.LivingEntity && this.remainingFireTicks <= 0) {
                        // not on fire yet
                        org.bukkit.block.Block damager = pos == null ? null : org.bukkit.craftbukkit.block.CraftBlock.at(this.level, pos);
                        org.bukkit.entity.Entity damagee = this.getBukkitEntity();
                        org.bukkit.event.entity.EntityCombustEvent combustEvent = new org.bukkit.event.entity.EntityCombustByBlockEvent(damager, damagee, 15.0F);

                        if (combustEvent.callEvent()) {
                            this.igniteForSeconds(combustEvent.getDuration(), false);
                        }
                    } else {
                        // This will be called every single tick the entity is in lava, so don't throw an event
                        this.igniteForSeconds(15.0F, false);
                    }
                    // CraftBukkit end
        """);
        source.insert("before Entity/lavaHurt()/call fireImmune", """
                // Paper start - track lava contact
                this.lavaHurt(this.lastLavaContact); // fallback for minecarts if defined
            }

            public void lavaHurt(@Nullable BlockPos pos) {
                // Paper end - track lava contact
        """);
        source.replace("Entity/lavaHurt()/call lava", """
                        && this.hurtServer(serverLevel, this.damageSources().lava().eventBlockDamager(this.level, pos), 4.0F) // CraftBukkit - we also don't throw an event unless the object in lava is living, to save on some event calls
        """);
        source.insert("before Entity/igniteForSeconds(float)/call floor", """
                // CraftBukkit start
                this.igniteForSeconds(numberOfSeconds, true);
            }

            public final void igniteForSeconds(float numberOfSeconds, final boolean callEvent) {
                if (callEvent) {
                    org.bukkit.event.entity.EntityCombustEvent event = new org.bukkit.event.entity.EntityCombustEvent(this.getBukkitEntity(), numberOfSeconds);
                    if (!event.callEvent()) {
                        return;
                    }

                    numberOfSeconds = event.getDuration();
                }
                // CraftBukkit end
        """);
        source.replace("Entity/onBelowWorld()/call discard", """
                this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.OUT_OF_WORLD); // CraftBukkit - add Bukkit remove cause
        """);
        source.insert("before Entity/move(MoverType, Vec3)", """
            // Paper start - detailed watchdog information
            public final Object posLock = new Object(); // Paper - log detailed entity tick information

            @Nullable
            private Vec3 moveVector;
            private double moveStartX;
            private double moveStartY;
            private double moveStartZ;
            // Paper end - detailed watchdog information

        """);
        source.insert("before Entity/move(MoverType, Vec3)/access noPhysics", """
                final Vec3 originalMovement = delta; // Paper - Expose pre-collision velocity
                // Paper start - detailed watchdog information
                ca.spottedleaf.moonrise.common.util.TickThread.ensureTickThread("Cannot move an entity off-main");
                synchronized (this.posLock) {
                    this.moveStartX = this.getX();
                    this.moveStartY = this.getY();
                    this.moveStartZ = this.getZ();
                    this.moveVector = delta;
                }
                try {
                // Paper end - detailed watchdog information
        """);
        source.insert("before Entity/move(MoverType, Vec3)/call equals", """
                        // Paper start - EAR 2
                        this.activatedTick = Math.max(this.activatedTick, net.minecraft.server.MinecraftServer.currentTick + 20);
                        this.activatedImmunityTick = Math.max(this.activatedImmunityTick, net.minecraft.server.MinecraftServer.currentTick + 20);
                        // Paper end - EAR 2
        """);
        if (source.version().equals("26.3")) {
            source.insert("after Entity/move(MoverType, Vec3)/if [5/16]", """
                        // Paper start - ignore movement changes while inactive.
                        if (isTemporarilyActive && !(this instanceof ItemEntity) && delta == getDeltaMovement() && moverType == MoverType.SELF) {
                            setDeltaMovement(Vec3.ZERO);
                            profiler.pop();
                            return;
                        }
                        // Paper end
            """);
            source.insert("after Entity/move(MoverType, Vec3)/if [14/16]", """
                            // CraftBukkit start
                            if (this.horizontalCollision && this.getBukkitEntity() instanceof org.bukkit.entity.Vehicle) {
                                org.bukkit.entity.Vehicle vehicle = (org.bukkit.entity.Vehicle) this.getBukkitEntity();
                                org.bukkit.block.Block block = this.level.getWorld().getBlockAt(Mth.floor(this.getX()), Mth.floor(this.getY()), Mth.floor(this.getZ()));

                                if (delta.x > movement.x) {
                                    block = block.getRelative(org.bukkit.block.BlockFace.EAST);
                                } else if (delta.x < movement.x) {
                                    block = block.getRelative(org.bukkit.block.BlockFace.WEST);
                                } else if (delta.z > movement.z) {
                                    block = block.getRelative(org.bukkit.block.BlockFace.SOUTH);
                                } else if (delta.z < movement.z) {
                                    block = block.getRelative(org.bukkit.block.BlockFace.NORTH);
                                }

                                if (!block.getType().isAir()) {
                                    org.bukkit.event.vehicle.VehicleBlockCollisionEvent event = new org.bukkit.event.vehicle.VehicleBlockCollisionEvent(vehicle, block, org.bukkit.craftbukkit.util.CraftVector.toBukkit(originalMovement)); // Paper - Expose pre-collision velocity
                                    event.callEvent();
                                }
                            }
                            // CraftBukkit end
            """);
        } else {
            source.insert("after Entity/move(MoverType, Vec3)/if [5/12]", """
                        // Paper start - ignore movement changes while inactive.
                        if (isTemporarilyActive && !(this instanceof ItemEntity) && delta == getDeltaMovement() && moverType == MoverType.SELF) {
                            setDeltaMovement(Vec3.ZERO);
                            profiler.pop();
                            return;
                        }
                        // Paper end
            """);
            source.insert("before Entity/move(MoverType, Vec3)/call isClientSide", """
                        // CraftBukkit start
                        if (this.horizontalCollision && this.getBukkitEntity() instanceof org.bukkit.entity.Vehicle) {
                            org.bukkit.entity.Vehicle vehicle = (org.bukkit.entity.Vehicle) this.getBukkitEntity();
                            org.bukkit.block.Block block = this.level.getWorld().getBlockAt(Mth.floor(this.getX()), Mth.floor(this.getY()), Mth.floor(this.getZ()));

                            if (delta.x > movement.x) {
                                block = block.getRelative(org.bukkit.block.BlockFace.EAST);
                            } else if (delta.x < movement.x) {
                                block = block.getRelative(org.bukkit.block.BlockFace.WEST);
                            } else if (delta.z > movement.z) {
                                block = block.getRelative(org.bukkit.block.BlockFace.SOUTH);
                            } else if (delta.z < movement.z) {
                                block = block.getRelative(org.bukkit.block.BlockFace.NORTH);
                            }

                            if (!block.getType().isAir()) {
                                org.bukkit.event.vehicle.VehicleBlockCollisionEvent event = new org.bukkit.event.vehicle.VehicleBlockCollisionEvent(vehicle, block, org.bukkit.craftbukkit.util.CraftVector.toBukkit(originalMovement)); // Paper - Expose pre-collision velocity
                                event.callEvent();
                            }
                        }
                        // CraftBukkit end
            """);
        }
        source.insert("tail Entity/move(MoverType, Vec3)", """
                // Paper start - detailed watchdog information
                } finally {
                    synchronized (this.posLock) { // Paper
                        this.moveVector = null;
                    } // Paper
                }
                // Paper end - detailed watchdog information
        """);
        source.replace("Entity/getOnPos(float)/call isPresent", """
                if (this.mainSupportingBlockPos.isPresent() && this.level().getChunkIfLoadedImmediately(this.mainSupportingBlockPos.get()) != null) { // Paper - ensure no loads
        """);
        source.replace("before Entity/collide(Vec3)/call getBoundingBox", "after Entity/collide(Vec3)/if [2/3]", """
                // Paper start - optimise collisions
                final boolean xZero = movement.x == 0.0;
                final boolean yZero = movement.y == 0.0;
                final boolean zZero = movement.z == 0.0;
                if (xZero & yZero & zZero) {
                    return movement;
                }
        """);
        source.replace("before Entity/collide(Vec3)/call collectCollidersIgnoringWorldBorder", "after Entity/collide(Vec3)/call collectCandidateStepUpHeights", """
                final AABB currentBox = this.getBoundingBox();
        """);
        source.replace("before Entity/collide(Vec3)/enhanced_for_loop", "after Entity/collide(Vec3)/if [3/3]", """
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
                // Vanilla expands the entity query by maxUpStep: the step logic below tests raised positions, so
                // entities fully above this entity's hitbox must be fetched for those checks (MC-310289). When
                // there is no horizontal movement the step logic cannot run, so keep the smaller query.
                final AABB entityQueryBox = (xZero & zZero) ? initialCollisionBox
                    : initialCollisionBox.expandTowards(0.0, (double)this.maxUpStep(), 0.0);
                ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.getEntityHardCollisions(
                    this.level, (Entity)(Object)this, entityQueryBox, entityAABBs, 0, null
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

                if ((!collidedDownwards && !this.onGround()) || (!collidedX && !collidedZ) || (stepHeight = (double)this.maxUpStep()) <= 0.0) {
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
        source.replace("Entity/collide(Vec3)/use movementStep [7/7]", """
                return collided;
                // Paper end - optimise collisions
        """);
        source.replace("Entity/checkInsideBlocks(Vec3, Vec3, InsideBlockEffectApplier.StepBasedCollector, LongSet, int)/call advanceStep [1/2]", """
                                        effectCollector.advanceStep(iteration, blockIntersection); // Paper - track position inside effect was triggered on
        """);
        source.replace("Entity/checkInsideBlocks(Vec3, Vec3, InsideBlockEffectApplier.StepBasedCollector, LongSet, int)/call advanceStep [2/2]", """
                                    effectCollector.advanceStep(iteration, blockIntersection); // Paper - track position inside effect was triggered on
        """);
        if (source.version().equals("26.3")) {
            source.replace("Entity/checkFallDamage(double, boolean, BlockState, BlockPos)/call fallOn", """
                            // Paper start - Add EntityLandEvent
                            double distance = org.bukkit.craftbukkit.event.CraftEventFactory.callEntityLandEvent(this.level(), pos, this, this.fallDistance);
                            if (distance > 0) {
                            onState.getBlock().fallOn(this.level(), onState, pos, this, distance);
                            // Paper end - Add EntityLandEvent
            """);
            source.insert("after Entity/checkFallDamage(double, boolean, BlockState, BlockPos)/call gameEvent", "                } // Paper - Add EntityLandEvent\n");
        } else {
            source.replace("Entity/checkFallDamage(boolean, BlockState, BlockPos)/call fallOn", """
                            // Paper start - Add EntityLandEvent
                            double distance = org.bukkit.craftbukkit.event.CraftEventFactory.callEntityLandEvent(this.level(), pos, this, this.fallDistance);
                            if (distance > 0) {
                            onState.getBlock().fallOn(this.level(), onState, pos, this, distance);
                            // Paper end - Add EntityLandEvent
            """);
            source.insert("after Entity/checkFallDamage(boolean, BlockState, BlockPos)/call gameEvent", "                } // Paper - Add EntityLandEvent\n");
            source.insert("after Entity/updateFluidInteraction()/if [2/2]", """
                    if (!isInLava()) this.lastLavaContact = null; // Paper - update last laval contact field
            """);
        }
        source.insert("after Entity/absSnapRotationTo(float, float)/call getXRot", "        this.setYHeadRot(yRot); // Paper - Update head rotation\n");
        source.insert("after Entity/absSnapTo(double, double, double)/call setPos", """
                if (this.valid) this.level.getChunk((int) Math.floor(this.getX()) >> 4, (int) Math.floor(this.getZ()) >> 4); // CraftBukkit
        """);
        source.insert("after Entity/snapTo(double, double, double, float, float)/call reapplyPosition", """
                this.setYHeadRot(yRot); // Paper - Update head rotation
        """);
        source.insert("before Entity/push(Entity)/call getX", """
                        if (this.level.paperConfig().collisions.onlyPlayersCollide && !(entity instanceof ServerPlayer || this instanceof ServerPlayer)) return; // Paper - Collision option for requiring a player participant
                        // Paper start - Add EntityCollideWithEntity Event
                        if (io.papermc.paper.event.entity.EntityCollideWithEntityEvent.getHandlerList().getRegisteredListeners().length != 0 &&
                            !new io.papermc.paper.event.entity.EntityCollideWithEntityEvent(this.getBukkitEntity(), entity.getBukkitEntity()).callEvent()) return;
                        // Paper end - Add EntityCollideWithEntity Event

        """);
        source.insert("before Entity/push(double, double, double)/call isFinite", """
                // Paper start - Add EntityKnockbackByEntityEvent and EntityPushedByEntityAttackEvent
                this.push(xa, ya, za, null);
            }

            public void push(final double xa, final double ya, final double za, @Nullable Entity pushingEntity) {
                // Paper end - Add EntityKnockbackByEntityEvent and EntityPushedByEntityAttackEvent
        """);
        if (source.version().equals("26.3")) {
            source.replace("Entity/push(double, double, double)/call add", """
                        // Paper start - Add EntityKnockbackByEntityEvent and EntityPushedByEntityAttackEvent
                        org.bukkit.util.Vector delta = new org.bukkit.util.Vector(xa, ya, za);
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
        } else {
            source.replace("Entity/push(double, double, double)/call addDeltaMovement", """
                        // Paper start - Add EntityKnockbackByEntityEvent and EntityPushedByEntityAttackEvent
                        org.bukkit.util.Vector delta = new org.bukkit.util.Vector(xa, ya, za);
                        if (pushingEntity != null) {
                            io.papermc.paper.event.entity.EntityPushedByEntityAttackEvent event = new io.papermc.paper.event.entity.EntityPushedByEntityAttackEvent(this.getBukkitEntity(), io.papermc.paper.event.entity.EntityKnockbackEvent.Cause.PUSH, pushingEntity.getBukkitEntity(), delta);
                            if (!event.callEvent()) {
                                return;
                            }
                            delta = event.getKnockback();
                        }
                        this.addDeltaMovement(delta.getX(), delta.getY(), delta.getZ());
                        // Paper end - Add EntityKnockbackByEntityEvent and EntityPushedByEntityAttackEvent
            """);
        }
        source.insert("before Entity/isPushable()/return", """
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
        source.replace("Entity/saveAsPassenger(ValueOutput)/call shouldSave", """
                // CraftBukkit start - allow excluding certain data when saving
                // Paper start - Raw entity serialization API
                return this.saveAsPassenger(output, true, false, false);
            }

            public boolean saveAsPassenger(final ValueOutput output, final boolean includeAll, final boolean includeNonSaveable, final boolean forceSerialization) {
                // Paper end - Raw entity serialization API
                // CraftBukkit end
                if (this.removalReason != null && !this.removalReason.shouldSave() && !forceSerialization) { // Paper - Raw entity serialization API
        """);
        source.replace("before Entity/saveAsPassenger(ValueOutput)/call getEncodeId", "after Entity/saveAsPassenger(ValueOutput)/equal_to", """
                String id = this.getEncodeId(includeNonSaveable); // Paper - Raw entity serialization API
                if ((!this.persist && !forceSerialization) || id == null) { // CraftBukkit - persist flag // Paper - Raw entity serialization API
        """);
        source.replace("Entity/saveAsPassenger(ValueOutput)/call saveWithoutId", """
                this.saveWithoutId(output, includeAll, includeNonSaveable, forceSerialization); // CraftBukkit - pass on includeAll // Paper - Raw entity serialization API
        """);
        source.insert("before Entity/saveWithoutId(ValueOutput)/try", """
                // CraftBukkit start - allow excluding certain data when saving
                // Paper start - Raw entity serialization API
                this.saveWithoutId(output, true, false, false);
            }

            public void saveWithoutId(final ValueOutput output, final boolean includeAll, final boolean includeNonSaveable, final boolean forceSerialization) {
                // Paper end - Raw entity serialization API
                // CraftBukkit end
        """);
        source.insert("before Entity/saveWithoutId(ValueOutput)/not_equal_to", "            if (includeAll) { // CraftBukkit - selectively save position\n");
        source.insert("after Entity/saveWithoutId(ValueOutput)/if [1/13]", "            } // CraftBukkit\n");
        source.insert("before Entity/saveWithoutId(ValueOutput)/call getYRot", """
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
        source.insert("before Entity/saveWithoutId(ValueOutput)/call getUUID", """
                    // CraftBukkit start - selectively save uuid and world
                    if (includeAll) {
        """);
        source.insert("before Entity/saveWithoutId(ValueOutput)/call storeNullable", """
                    // PAIL: Check above UUID reads 1.8 properly, ie: UUIDMost / UUIDLeast
                    output.putLong("WorldUUIDLeast", this.level.getWorld().getUID().getLeastSignificantBits());
                    output.putLong("WorldUUIDMost", this.level.getWorld().getUID().getMostSignificantBits());
                    }
                    output.putInt("Bukkit.updateLevel", Entity.CURRENT_LEVEL);
                    if (!this.persist) {
                        output.putBoolean("Bukkit.persist", this.persist);
                    }
                    if (!this.visibleByDefault) {
                        output.putBoolean("Bukkit.visibleByDefault", this.visibleByDefault);
                    }
                    if (this.persistentInvisibility) {
                        output.putBoolean("Bukkit.invisible", this.persistentInvisibility);
                    }
                    // SPIGOT-6907: re-implement LivingEntity#setMaximumAir()
                    if (this.maxAirTicks != this.getDefaultMaxAirSupply()) {
                        output.putInt("Bukkit.MaxAirSupply", this.getMaxAirSupply());
                    }
                    output.putInt("Spigot.ticksLived", this.totalEntityAge); // Paper
                    // CraftBukkit end
        """);
        if (source.version().equals("26.3")) {
            source.replace("before Entity/saveWithoutId(ValueOutput)/use this [25/34]", "after Entity/saveWithoutId(ValueOutput)/call putBoolean [7/7]", """
                        // Paper start - improve visual fire API
                        if (this.visualFire.equals(net.kyori.adventure.util.TriState.TRUE)) {
                            output.putBoolean("HasVisualFire", true);
                        }
                        if (this.visualFire != net.kyori.adventure.util.TriState.NOT_SET) {
                            output.putString("Paper.FireOverride", visualFire.name());
            """);
            source.insert("after Entity/saveWithoutId(ValueOutput)/if [8/13]", "            // Paper end\n");
        } else {
            source.replace("before Entity/saveWithoutId(ValueOutput)/use this [25/34]", "after Entity/saveWithoutId(ValueOutput)/call putBoolean [7/7]", """
                        // Paper start - improve visual fire API
                        if (this.visualFire.equals(net.kyori.adventure.util.TriState.TRUE)) {
                            output.putBoolean("HasVisualFire", true);
            """);
            source.insert("after Entity/saveWithoutId(ValueOutput)/if [8/13]", """
                        if (this.visualFire != net.kyori.adventure.util.TriState.NOT_SET) {
                            output.putString("Paper.FireOverride", visualFire.name());
                        }
                        // Paper end
            """);
        }
        source.replace("Entity/saveWithoutId(ValueOutput)/call addAdditionalSaveData", """
                    this.addAdditionalSaveData(output, includeAll); // CraftBukkit - pass on includeAll
        """);
        source.replace("Entity/saveWithoutId(ValueOutput)/call saveAsPassenger", """
                            if (!passenger.saveAsPassenger(passengerOutput, includeAll, includeNonSaveable, forceSerialization)) { // CraftBukkit - pass on includeAll // Paper - Raw entity serialization API
        """);
        source.insert("before Entity/saveWithoutId(ValueOutput)/t", """
                    // CraftBukkit start - stores eventually existing bukkit values
                    if (this.bukkitEntity != null) {
                        this.bukkitEntity.storeBukkitValues(output);
                    }
                    // CraftBukkit end
                    // Paper start
                    if (this.origin != null) {
                        UUID originWorld = this.originWorld != null ? this.originWorld : (this.level != null ? this.level.getWorld().getUID() : null);
                        if (originWorld != null) {
                            output.store("Paper.OriginWorld", UUIDUtil.CODEC, originWorld);
                        }
                        output.store("Paper.Origin", Vec3.CODEC, this.origin);
                    }
                    if (this.spawnReason != null) {
                        output.putString("Paper.SpawnReason", this.spawnReason.name());
                    }
                    // Save entity's from mob spawner status
                    if (this.spawnedViaMobSpawner) {
                        output.putBoolean("Paper.FromMobSpawner", true);
                    }
                    if (this.fromNetherPortal) {
                        output.putBoolean("Paper.FromNetherPortal", true);
                    }
                    if (this.freezeLocked) {
                        output.putBoolean("Paper.FreezeLock", true);
                    }
                    // Paper end
        """);
        source.replace("Entity/load(ValueInput)/access hasVisualFire", """
                        // Paper start - improve visual fire API
                        input.getString("Paper.FireOverride").ifPresentOrElse(
                            override -> {
                                try {
                                    this.visualFire = net.kyori.adventure.util.TriState.valueOf(override);
                                } catch (final Exception ignored) {
                                    LOGGER.error("Unknown fire override {} for {}", override, this);
                                }
                            },
                            () -> this.visualFire = input.read("HasVisualFire", Codec.BOOL)
                                .map(net.kyori.adventure.util.TriState::byBoolean)
                                .orElse(net.kyori.adventure.util.TriState.NOT_SET)
                        );
                        // Paper end
        """);
        source.insert("before Entity/load(ValueInput)/call getStringUUID", """
                            if (!this.level().paperConfig().scoreboards.allowNonPlayerEntitiesOnScoreboards && !(this instanceof Player)) team = null; // Paper - Perf: Disable Scoreboards for non players by default
        """);
        source.insert("before Entity/load(ValueInput)/t", """
                    // CraftBukkit start
                    this.totalEntityAge = input.getIntOr("Spigot.ticksLived", 0); // Paper
                    this.persist = input.getBooleanOr("Bukkit.persist", true);
                    this.visibleByDefault = input.getBooleanOr("Bukkit.visibleByDefault", true);
                    // SPIGOT-6907: re-implement LivingEntity#setMaximumAir()
                    this.maxAirTicks = input.getIntOr("Bukkit.MaxAirSupply",this.maxAirTicks);
                    // CraftBukkit end

                    // CraftBukkit start
                    // Paper - move world parsing/loading to PlayerList#placeNewPlayer
                    this.getBukkitEntity().readBukkitValues(input);
                    input.read("Bukkit.invisible", Codec.BOOL).ifPresent(bukkitInvisible -> {
                        this.setInvisible(bukkitInvisible);
                        this.persistentInvisibility = bukkitInvisible;
                    });
                    // CraftBukkit end

                    // Paper start
                    Optional<Vec3> originVec = input.read("Paper.Origin", Vec3.CODEC);
                    if (originVec.isPresent()) {
                        this.originWorld = input.read("Paper.OriginWorld", UUIDUtil.CODEC)
                            .orElse(this.level != null ? this.level.getWorld().getUID() : null);
                        this.origin = originVec.get();
                    }

                    spawnedViaMobSpawner = input.getBooleanOr("Paper.FromMobSpawner", false); // Restore entity's from mob spawner status
                    fromNetherPortal = input.getBooleanOr("Paper.FromNetherPortal", false);
                    input.getString("Paper.SpawnReason").ifPresent(spawnReasonName -> {
                        try {
                            spawnReason = org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.valueOf(spawnReasonName);
                        } catch (Exception ignored) {
                            LOGGER.error("Unknown SpawnReason " + spawnReasonName + " for " + this);
                        }
                    });
                    if (spawnReason == null) {
                        if (spawnedViaMobSpawner) {
                            spawnReason = org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.SPAWNER;
                        } else if (this instanceof Mob && (this instanceof net.minecraft.world.entity.animal.Animal || this instanceof net.minecraft.world.entity.animal.fish.AbstractFish) && !((Mob) this).removeWhenFarAway(0.0)) {
                            if (!input.getBooleanOr("PersistenceRequired", false)) {
                                spawnReason = org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.NATURAL;
                            }
                        }
                    }
                    if (spawnReason == null) {
                        spawnReason = org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.DEFAULT;
                    }
                    freezeLocked = input.getBooleanOr("Paper.FreezeLock", false);
                    // Paper end
        """);
        source.replace("Entity/getEncodeId()/call getType", """
                // Paper start - Raw entity serialization API
                return this.getEncodeId(false);
            }

            public final @Nullable String getEncodeId(final boolean includeNonSaveable) {
                if (!includeNonSaveable && !this.getType().canSerialize()) {
                    // Paper end - Raw entity serialization API
        """);
        source.insert("before Entity/addAdditionalSaveData(ValueOutput)", """
            // CraftBukkit start - allow excluding certain data when saving
            protected void addAdditionalSaveData(ValueOutput output, boolean includeAll) {
                this.addAdditionalSaveData(output);
            }
            // CraftBukkit end

        """);
        source.insert("before Entity/spawnAtLocation(ServerLevel, ItemStack, Vec3)/call isEmpty", """
                // Paper start - Restore vanilla drops behavior
                return this.spawnAtLocation(level, itemStack, offset, null);
            }

            public record DefaultDrop(Item item, org.bukkit.inventory.ItemStack stack, java.util.function.@Nullable Consumer<ItemStack> dropConsumer) {
                public DefaultDrop(final ItemStack stack, final java.util.function.Consumer<ItemStack> dropConsumer) {
                    this(stack.getItem(), org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitMirror(stack), dropConsumer);
                }

                public void runConsumer(final java.util.function.Consumer<org.bukkit.inventory.ItemStack> fallback) {
                    if (this.dropConsumer == null || org.bukkit.craftbukkit.inventory.CraftItemType.bukkitToMinecraft(this.stack.getType()) != this.item) {
                        fallback.accept(this.stack);
                    } else {
                        this.dropConsumer.accept(org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(this.stack));
                    }
                }
            }

            public @Nullable ItemEntity spawnAtLocation(final ServerLevel level, final ItemStack itemStack, final Vec3 offset, java.util.function.@Nullable Consumer<? super ItemEntity> delayedAddConsumer) {
                // Paper end - Restore vanilla drops behavior
        """);
        if (source.version().equals("26.3")) {
            source.replace("after Entity/spawnAtLocation(ServerLevel, ItemStack, Vec3)/if", "before Entity/spawnAtLocation(ServerLevel, ItemStack, Vec3)/call getX", """
                    // CraftBukkit start - Capture drops for death event
                    if (this instanceof LivingEntity livingEntity && livingEntity.deathDropItems != null) {
                        // Paper start - Restore vanilla drops behavior
                        livingEntity.deathDropItems.add(new DefaultDrop(itemStack, dropStack -> {
                            ItemEntity dropEntity = new ItemEntity(this.level, this.getX() + offset.x, this.getY() + offset.y, this.getZ() + offset.z, dropStack); // stack is copied before consumer
                            dropEntity.setDefaultPickUpDelay();
                            this.level.addFreshEntity(dropEntity);
                            if (delayedAddConsumer != null) delayedAddConsumer.accept(dropEntity);
                        }));
                        // Paper end - Restore vanilla drops behavior
                        return null;
                    }
                    // CraftBukkit end
            """);
            source.replace("Entity/spawnAtLocation(ServerLevel, ItemStack, Vec3)/call setDefaultPickUpDelay", """
                    entity.setDefaultPickUpDelay(); // Paper - diff on change (in dropConsumer)
                    // Paper start - Call EntityDropItemEvent
                    return this.spawnAtLocation(level, entity);
                }

                public @Nullable ItemEntity spawnAtLocation(final ServerLevel level, final ItemEntity entity) {
                    // Paper end - Call EntityDropItemEvent
                    // CraftBukkit start
                    org.bukkit.event.entity.EntityDropItemEvent event = new org.bukkit.event.entity.EntityDropItemEvent(this.getBukkitEntity(), (org.bukkit.entity.Item) entity.getBukkitEntity());
                    org.bukkit.Bukkit.getPluginManager().callEvent(event);
                    if (event.isCancelled()) {
                        return null;
                    }
                    // CraftBukkit end
            """);
        } else {
            source.insert("before Entity/spawnAtLocation(ServerLevel, ItemStack, Vec3)/call getX", """
                        // CraftBukkit start - Capture drops for death event
                        if (this instanceof LivingEntity livingEntity && livingEntity.deathDropItems != null) {
                            // Paper start - Restore vanilla drops behavior
                            livingEntity.deathDropItems.add(new DefaultDrop(itemStack, dropStack -> {
                                ItemEntity dropEntity = new ItemEntity(this.level, this.getX() + offset.x, this.getY() + offset.y, this.getZ() + offset.z, dropStack); // stack is copied before consumer
                                dropEntity.setDefaultPickUpDelay();
                                this.level.addFreshEntity(dropEntity);
                                if (delayedAddConsumer != null) delayedAddConsumer.accept(dropEntity);
                            }));
                            // Paper end - Restore vanilla drops behavior
                            return null;
                        }
                        // CraftBukkit end
            """);
            source.replace("before Entity/spawnAtLocation(ServerLevel, ItemStack, Vec3)/call setDefaultPickUpDelay", "after Entity/spawnAtLocation(ServerLevel, ItemStack, Vec3)/use entity [3/3]", """
                        entity.setDefaultPickUpDelay(); // Paper - diff on change (in dropConsumer)
                        // Paper start - Call EntityDropItemEvent
                        return this.spawnAtLocation(level, entity);
                        // Paper end - Call EntityDropItemEvent
            """);
            source.insert("before Entity/spawnAtLocation(ServerLevel, ItemStack, float)", """
                public @Nullable ItemEntity spawnAtLocation(final ServerLevel level, final ItemEntity entity) {
                    // Paper end - Call EntityDropItemEvent
                    // CraftBukkit start
                    org.bukkit.event.entity.EntityDropItemEvent event = new org.bukkit.event.entity.EntityDropItemEvent(this.getBukkitEntity(), (org.bukkit.entity.Item) entity.getBukkitEntity());
                    org.bukkit.Bukkit.getPluginManager().callEvent(event);
                    if (event.isCancelled()) {
                        return null;
                    }
                    // CraftBukkit end
                    level.addFreshEntity(entity);
                    return entity;
                }

            """);
        }
        source.replace("before Entity/isInWall()/call width", "after Entity/isInWall()/call move", """
                // Paper start - optimise collisions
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
                            }
                            final net.minecraft.world.level.chunk.LevelChunkSection section = sections[sectionIdx];
                            if (section.hasOnlyAir()) {
                                // empty
                                continue;
                            }

                            final net.minecraft.world.level.chunk.PalettedContainer<net.minecraft.world.level.block.state.BlockState> blocks = section.getStates();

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
        """);
        source.replace("after Entity/isInWall()/lambda_expression", "after Entity/isInWall()/call anyMatch", """
                    }
                }

                return false;
                // Paper end - optimise collisions
        """);
        source.insert("before Entity/interact(Player, InteractionHand, Vec3)/call setLeashedTo [1/2]", """
                                // Paper start - PlayerLeashEvent
                                final org.bukkit.event.entity.PlayerLeashEntityEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callPlayerLeashEntityEvent(
                                    mob,
                                    this,
                                    player,
                                    hand
                                );
                                if (event != null && event.isCancelled()) continue; // If the event was called and cancelled, skip this.
                                // Paper end - PlayerLeashEvent
        """);
        source.replace("Entity/interact(Player, InteractionHand, Vec3)/call shearOffAllLeashConnections", """
                if (heldItem.is(Items.SHEARS) && this.shearOffAllLeashConnections(player, hand)) { // Paper - PlayerUnleashEntityEvent - pass used hand
        """);
        source.replace("before Entity/interact(Player, InteractionHand, Vec3)/call hasInfiniteMaterials", "after Entity/interact(Player, InteractionHand, Vec3)/call dropLeash [1/2]", """
                                // Paper start - EntityUnleashEvent
                                if (!org.bukkit.craftbukkit.event.CraftEventFactory.handlePlayerUnleashEntityEvent(
                                    leashable, player, hand, !player.hasInfiniteMaterials(), true
                                )) {
                                    return InteractionResult.PASS;
        """);
        source.insert("after Entity/interact(Player, InteractionHand, Vec3)/if [9/13]", "                        // Paper end - EntityUnleashEvent\n");
        source.replace("Entity/interact(Player, InteractionHand, Vec3)/call dropLeash [2/2]", """
                                    // Paper start - EntityUnleashEvent
                                    if (!org.bukkit.craftbukkit.event.CraftEventFactory.handlePlayerUnleashEntityEvent(
                                        leashable, player, hand, true, true
                                    )) {
                                        return InteractionResult.PASS;
                                    }
                                    // Paper end - EntityUnleashEvent
                                    // leashable.dropLeash(); // Paper - EntityUnleashEvent - moved into handlePlayerUnleashEntityEvent
        """);
        source.insert("before Entity/interact(Player, InteractionHand, Vec3)/call setLeashedTo [2/2]", """
                                // Paper start - EntityLeashEvent
                                if (org.bukkit.craftbukkit.event.CraftEventFactory.callPlayerLeashEntityEvent(this, player, player, hand).isCancelled()) {
                                    ((ServerPlayer) player).connection.send(new net.minecraft.network.protocol.game.ClientboundSetEntityLinkPacket(this, leashable.getLeashHolder()));
                                    return InteractionResult.PASS;
                                }
                                // Paper end - EntityLeashEvent
        """);
        source.replace("Entity/shearOffAllLeashConnections(Player)/call dropAllLeashConnections", """
                // Paper start - EntityUnleashEvent - overload
                return this.shearOffAllLeashConnections(player, null);
            }

            public boolean shearOffAllLeashConnections(final @Nullable Player player, final @Nullable InteractionHand hand) {
                // Paper end - EntityUnleashEvent - overload
                boolean dropped = this.dropAllLeashConnections(player, hand); // Paper - EntityUnleashEvent - overload
        """);
        source.insert("before Entity/dropAllLeashConnections(Player)/call leashableLeashedTo", """
                // Paper start - EntityUnleashEvent - overload
                return this.dropAllLeashConnections(player, null);
            }

            public boolean dropAllLeashConnections(final @Nullable Player player, final @Nullable InteractionHand hand) {
                // Paper end - EntityUnleashEvent - overload
        """);
        source.replace("Entity/dropAllLeashConnections(Player)/call isEmpty", """
                boolean dropped = false; // Paper - EntityUnleashEvent - compute flag later, events might prevent unleashing all connected leashables.
        """);
        source.replace("after Entity/dropAllLeashConnections(Player)/call isLeashed", "after Entity/dropAllLeashConnections(Player)/assignment", """
                    // Paper start - EntityUnleashEvent
                    dropped |= org.bukkit.craftbukkit.event.CraftEventFactory.handlePlayerUnleashEntityEvent(
                        this,
                        player,
                        hand,
                        true,
                        true
                    );
                    // Paper end - EntityUnleashEvent
                    // leashableThis.dropLeash(); // Paper - EntityUnleashEvent - moved into handlePlayerUnleashEntityEvent
                    // dropped = true; // Paper - EntityUnleashEvent - moved above
        """);
        source.replace("Entity/dropAllLeashConnections(Player)/use leashable", """
                    // Paper start - EntityUnleashEvent
                    dropped |= org.bukkit.craftbukkit.event.CraftEventFactory.handlePlayerUnleashEntityEvent( // Update flag here, if any entity was unleashed, set to true.
                        leashable,
                        player,
                        hand,
                        true,
                        true
                    );
                    // leashable.dropLeash(); // Paper - EntityUnleashEvent - moved into handlePlayerUnleashEntityEvent
                    // Paper end - EntityUnleashEvent
        """);
        if (source.version().equals("26.3")) {
            source.replace("Entity/startRiding(Entity, boolean, boolean)/equal_to [1/2]", """
                    if (entityToRide == this.vehicle || entityToRide.level != this.level) { // Paper - Ensure entity passenger world matches ridden entity (bad plugins)
            """);
        } else {
            source.replace("Entity/startRiding(Entity, boolean, boolean)/equal_to [1/3]", """
                    if (entityToRide == this.vehicle || entityToRide.level != this.level) { // Paper - Ensure entity passenger world matches ridden entity (bad plugins)
            """);
        }
        source.replace("Entity/startRiding(Entity, boolean, boolean)/call isClientSide", """
                if (!force && !this.level().isClientSide() && !entityToRide.type.canSerialize()) { // SPIGOT-7947: Allow force riding all entities
        """);
        source.insert("before Entity/startRiding(Entity, boolean, boolean)/call isPassenger", """
                    // CraftBukkit start
                    if (entityToRide.getBukkitEntity() instanceof org.bukkit.entity.Vehicle vehicle && this instanceof LivingEntity entered) {
                        org.bukkit.event.vehicle.VehicleEnterEvent event = new org.bukkit.event.vehicle.VehicleEnterEvent(vehicle, entered.getBukkitEntity());
                        // Suppress during worldgen
                        if (this.valid) {
                            org.bukkit.Bukkit.getPluginManager().callEvent(event);
                        }
                        if (event.isCancelled()) {
                            return false;
                        }
                    }

                    org.bukkit.event.entity.EntityMountEvent event = new org.bukkit.event.entity.EntityMountEvent(this.getBukkitEntity(), entityToRide.getBukkitEntity());
                    // Suppress during worldgen
                    if (this.valid) {
                        org.bukkit.Bukkit.getPluginManager().callEvent(event);
                    }
                    if (event.isCancelled()) {
                        return false;
                    }
                    // CraftBukkit end
        """);
        source.insert("before Entity/removeVehicle()/not_equal_to", """
                // Paper start - Force entity dismount during teleportation
                this.removeVehicle(false);
            }

            public void removeVehicle(boolean suppressCancellation) {
                // Paper end - Force entity dismount during teleportation
        """);
        source.replace("Entity/removeVehicle()/call removePassenger", """
                    if (!oldVehicle.removePassenger(this, suppressCancellation)) this.vehicle = oldVehicle; // CraftBukkit // Paper - Force entity dismount during teleportation
        """);
        source.replace("Entity/stopRiding()/call removeVehicle", """
                // Paper start - Force entity dismount during teleportation
                this.stopRiding(false);
            }

            public void stopRiding(boolean suppressCancellation) {
                this.removeVehicle(suppressCancellation);
                // Paper end - Force entity dismount during teleportation
        """);
        source.replace("Entity/removePassenger(Entity)/passenger", """
            // Paper start - Force entity dismount during teleportation
            protected boolean removePassenger(final Entity passenger) {
                return this.removePassenger(passenger, false);
            }

            protected boolean removePassenger(final Entity passenger, final boolean suppressCancellation) {
                // Paper end - Force entity dismount during teleportation
        """);
        source.insert("after Entity/removePassenger(Entity)/if [1/2]", """
                // CraftBukkit start
                org.bukkit.craftbukkit.entity.CraftEntity craft = (org.bukkit.craftbukkit.entity.CraftEntity) passenger.getBukkitEntity().getVehicle();
                Entity orig = craft == null ? null : craft.getHandle();
                if (this.getBukkitEntity() instanceof org.bukkit.entity.Vehicle vehicle && passenger instanceof LivingEntity exited) {
                    org.bukkit.event.vehicle.VehicleExitEvent event = new org.bukkit.event.vehicle.VehicleExitEvent(
                            vehicle, exited.getBukkitEntity(), !suppressCancellation // Paper - Force entity dismount during teleportation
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
        """);
        source.insert("before Entity/removePassenger(Entity)/call get", """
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
        source.insert("after Entity/removePassenger(Entity)/access boardingCooldown", "        return true; // CraftBukkit\n");
        source.replace("Entity/isCrouching()/call hasPose", "        return this.hasPose(net.minecraft.world.entity.Pose.CROUCHING);\n");
        source.replace("Entity/isVisuallySwimming()/call hasPose", "        return this.hasPose(net.minecraft.world.entity.Pose.SWIMMING);\n");
        source.insert("before Entity/setSwimming(boolean)/call setSharedFlag", """
                // CraftBukkit start
                if (this.valid && this.isSwimming() != swimming && this instanceof net.minecraft.world.entity.LivingEntity) {
                    if (org.bukkit.craftbukkit.event.CraftEventFactory.callToggleSwimEvent((net.minecraft.world.entity.LivingEntity) this, swimming).isCancelled()) {
                        return;
                    }
                }
                // CraftBukkit end
        """);
        source.insert("before Entity/getTeam()/call level", """
                if (!this.level().paperConfig().scoreboards.allowNonPlayerEntitiesOnScoreboards && !(this instanceof Player)) { return null; } // Paper - Perf: Disable Scoreboards for non players by default
        """);
        source.replace("Entity/considersEntityAsAlly(Entity)/call getTeam", """
                return this.isAlliedTo(other.getTeam()) || this.getBukkitEntity().considersEntityAsAlly0(other.getBukkitEntity()); // Paper - Allies API
        """);
        source.replace("Entity/setInvisible(boolean)/call setSharedFlag", """
                // CraftBukkit - start
                if (!this.persistentInvisibility) { // Prevent Minecraft from removing our invisibility flag
                    this.setSharedFlag(FLAG_INVISIBLE, invisible);
                }
                // CraftBukkit - end
        """);
        source.replace("Entity/getMaxAirSupply()/return", "        return this.maxAirTicks; // CraftBukkit - SPIGOT-6907: re-implement LivingEntity#setMaximumAir()\n");
        source.replace("Entity/setAirSupply(int)/call set", """
                // Paper start - EntityAirChangeEvent
                int newAmount = supply;
                // Suppress during worldgen
                if (this.valid && org.bukkit.event.entity.EntityAirChangeEvent.getHandlerList().hasListeners() && this.getAirSupply() != supply) {
                    final org.bukkit.event.entity.EntityAirChangeEvent event = new org.bukkit.event.entity.EntityAirChangeEvent(this.getBukkitEntity(), supply);
                    if (!event.callEvent()) {
                        return;
                    }

                    newAmount = event.getAmount();
                }

                this.entityData.set(DATA_AIR_SUPPLY_ID, newAmount);
                // Paper end - EntityAirChangeEvent
        """);
        source.insert("before Entity/clearFreeze()/call setTicksFrozen", "        if (this.freezeLocked) return; // Paper - Freeze Tick Lock API\n");
        if (source.version().equals("26.4.1")) {
            source.insert("before Entity/freezeForTicks(int)/call canFreeze", "        if (this.freezeLocked) return; // Paper - Freeze Tick Lock API\n");
        }
        source.insert("before Entity/thunderHit(ServerLevel, LightningBolt)/equal_to", """
                // CraftBukkit start
                final org.bukkit.entity.Entity thisBukkitEntity = this.getBukkitEntity();
                final org.bukkit.entity.Entity stormBukkitEntity = lightningBolt.getBukkitEntity();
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
                final DamageSource damageSource = this.damageSources().lightningBolt().eventEntityDamager(lightningBolt);
                if (thisBukkitEntity instanceof org.bukkit.entity.Hanging) {
                    org.bukkit.event.hanging.HangingBreakByEntityEvent hangingEvent = new org.bukkit.event.hanging.HangingBreakByEntityEvent((org.bukkit.entity.Hanging) thisBukkitEntity, stormBukkitEntity, new org.bukkit.craftbukkit.damage.CraftDamageSource(damageSource));
                    if (!hangingEvent.callEvent()) {
                        return;
                    }
        """);
        source.replace("Entity/thunderHit(ServerLevel, LightningBolt)/call hurtServer", """
                if (!this.hurtServer(level, damageSource, 5.0F)) { // Paper - fix DamageSource API
                    return;
                }
                // CraftBukkit end
        """);
        source.insert("before Entity/killedEntity(ServerLevel, LivingEntity, DamageSource)", """
            // Paper start
            public boolean killedEntityPreEvent(final ServerLevel level, final LivingEntity entity, final DamageSource source) {
                return true;
            }
            // Paper end

        """);
        source.replace("Entity/toString()/string_literal [2/3]", """
                        "%s['%s'/%d, uuid='%s', l='%s', x=%.2f, y=%.2f, z=%.2f, cpos=%s, tl=%d, v=%b, removed=%s]", // Paper - add more info
        """);
        source.insert("before Entity/toString()/use levelId [1/2]", "                this.uuid, // Paper - add more info\n");
        source.insert("before Entity/toString()/use this [9/15]", "                this.chunkPosition(), this.tickCount, this.valid, // Paper - add more info\n");
        source.replace("Entity/toString()/string_literal [3/3]", """
                        "%s['%s'/%d, uuid='%s', l='%s', x=%.2f, y=%.2f, z=%.2f, cpos=%s, tl=%d, v=%b]", // Paper - add more info
        """);
        source.insert("before Entity/toString()/use levelId [2/2]", "                this.uuid, // Paper - add more info\n");
        source.replace("Entity/toString()/call getZ [2/2]", """
                        this.getZ(),
                        this.chunkPosition(), this.tickCount, this.valid // Paper - add more info
        """);
        source.insert("before Entity/restoreFrom(Entity)/call problemPath", """
                // Paper start - Forward CraftEntity in teleport command
                org.bukkit.craftbukkit.entity.CraftEntity bukkitEntity = oldEntity.bukkitEntity;
                if (bukkitEntity != null) {
                    bukkitEntity.setHandle(this);
                    this.bukkitEntity = bukkitEntity;
                }
                // Paper end - Forward CraftEntity in teleport command
        """);
        source.replace("Entity/teleport(TeleportTransition)/annotation", """
            public @Nullable Entity teleport(TeleportTransition transition) { // Paper - remove param final
                // Paper start - Fix item duplication and teleport issues
                if ((!this.isAlive() || !this.valid) && (transition.newLevel() != this.level)) {
                    LOGGER.warn("Illegal Entity Teleport {} to {}:{}", this, transition.newLevel(), transition.position(), new Throwable());
                    return null;
                }
                // Paper end - Fix item duplication and teleport issues
        """);
        source.insert("before Entity/teleport(TeleportTransition)/call newLevel", """
                    // CraftBukkit start
                    PositionMoveRotation absolutePosition = PositionMoveRotation.calculateAbsolute(PositionMoveRotation.of(this), PositionMoveRotation.of(transition), transition.relatives());
                    Vec3 velocity = absolutePosition.deltaMovement(); // Paper
                    org.bukkit.Location to = org.bukkit.craftbukkit.util.CraftLocation.toBukkit(absolutePosition.position(), transition.newLevel(), absolutePosition.yRot(), absolutePosition.xRot());
                    // Paper start - gateway-specific teleport event
                    final org.bukkit.event.entity.EntityTeleportEvent teleEvent;
                    if (this.portalProcess != null && this.portalProcess.isSamePortal(((net.minecraft.world.level.block.EndGatewayBlock) Blocks.END_GATEWAY)) && this.level.getBlockEntity(this.portalProcess.getEntryPosition()) instanceof net.minecraft.world.level.block.entity.TheEndGatewayBlockEntity theEndGatewayBlockEntity) {
                        teleEvent = new com.destroystokyo.paper.event.entity.EntityTeleportEndGatewayEvent(this.getBukkitEntity(), this.getBukkitEntity().getLocation(), to, new org.bukkit.craftbukkit.block.CraftEndGateway(to.getWorld(), theEndGatewayBlockEntity, true));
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
                        transition = transition.withChangedLocation(to).withVelocity(Vec3.ZERO).withRelatives(Set.of());
                        // Paper start - Call EntityPortalExitEvent
                        velocity = Vec3.ZERO;
                    }
                    if (this.portalProcess != null) { // if in a portal
                        org.bukkit.entity.Entity bukkitEntity = this.getBukkitEntity();
                        org.bukkit.util.Vector before = bukkitEntity.getVelocity();
                        org.bukkit.util.Vector after = org.bukkit.craftbukkit.util.CraftVector.toBukkit(velocity);
                        org.bukkit.event.entity.EntityPortalExitEvent event = new org.bukkit.event.entity.EntityPortalExitEvent(
                            bukkitEntity,
                            bukkitEntity.getLocation(), to.clone(),
                            before, after
                        );
                        event.callEvent();

                        // Only change the target if actually needed, since we reset relative flags
                        if (event.isCancelled() || !to.equals(event.getTo()) || !after.equals(event.getAfter())) {
                            if (event.isCancelled() || event.getTo() == null) {
                                org.bukkit.World toWorld = to.getWorld();
                                to = event.getFrom().clone();
                                to.setWorld(toWorld); // cancelling doesn't cancel the teleport just the position/velocity (old quirk)
                                velocity = org.bukkit.craftbukkit.util.CraftVector.toVec3(event.getBefore());
                            } else {
                                to = event.getTo().clone();
                                velocity = org.bukkit.craftbukkit.util.CraftVector.toVec3(event.getAfter());
                            }
                            transition = transition.withChangedLocation(to).withRelatives(Set.of()).withVelocity(velocity);
                        }
                    }
                    if (this.isRemoved()) {
                        return null;
                    }
                    // Paper end - Call EntityPortalExitEvent
                    // CraftBukkit end
        """);
        source.insert("before Entity/teleportCrossDimension(ServerLevel, ServerLevel, TeleportTransition)/call restoreFrom", """
                // Paper start - Fix item duplication and teleport issues
                if (this instanceof Leashable leashable) {
                    leashable.dropLeash(); // Paper drop lead
                }
                // Paper end - Fix item duplication and teleport issues
        """);
        source.replace("Entity/teleportCrossDimension(ServerLevel, ServerLevel, TeleportTransition)/call addDuringTeleport", """
                if (this.inWorld) newLevel.addDuringTeleport(newEntity); // CraftBukkit - Don't spawn the new entity if the current entity isn't spawned
        """);
        source.insert("before Entity/calculatePassengerTransition(TeleportTransition, Entity)/call subtract", """
                // Paper start - reposition entity as rider when teleporting via API call
                // This change is mostly required for plugins teleporting entities *every* tick with passengers, specifically player passengers.
                // The relative teleport of players, which base their location on the server -> client -> server teleport packet cycle, means player
                // positions can quickly be desynced from their rider position, leading to infinitely growing offsets from their vehicle.
                // The addition to the teleport transition allows existing callers to this method to not accidentally mutate the entity state.
                if (transition.passengerTeleportationMode() == TeleportTransition.PassengerTeleportationMode.POSITION_RIDER) this.positionRider(passenger);
                // Paper end - reposition entity as rider when teleporting via API call
        """);
        if (source.version().equals("26.4.1")) {
            source.insert("after Entity/sendTeleportTransitionToPlayers(ServerLevel, TeleportTransition)/call sendToTrackingPlayersFiltered", """
                    // Paper start - Sync entity tracker on teleport
                    } else {
                        final net.minecraft.server.level.ChunkMap.TrackedEntity tracker = ((ca.spottedleaf.moonrise.patches.entity_tracker.EntityTrackerEntity)this).moonrise$getTrackedEntity();
                        if (tracker != null) {
                            tracker.serverEntity.onTeleport();
                        }
                    // Paper end - Sync entity tracker on teleport
            """);
        }
        source.replace("before Entity/removeAfterChangingDimensions()/call setRemoved", "after Entity/removeAfterChangingDimensions()/call removeLeash", """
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
        source.insert("before Entity/canTeleport(Level, Level)/call dimension", """
                if (!this.isAlive() || !this.valid) return false; // Paper - Fix item duplication and teleport issues
        """);
        source.replace("Entity/teleportTo(ServerLevel, double, double, double, Set<Relative>, float, float, boolean)/modifiers [1/9]", """
            public final boolean teleportTo( // CraftBukkit - final
        """);
        source.insert("before Entity/teleportTo(ServerLevel, double, double, double, Set<Relative>, float, float, boolean)/call teleport", """
                // CraftBukkit start
                return this.teleportTo(level, x, y, z, relatives, newYRot, newXRot, resetCamera, org.bukkit.event.player.PlayerTeleportEvent.TeleportCause.UNKNOWN);
            }

            public boolean teleportTo(
                final ServerLevel level,
                final double x,
                final double y,
                final double z,
                final Set<Relative> relatives,
                final float newYRot,
                final float newXRot,
                final boolean resetCamera,
                final org.bukkit.event.player.PlayerTeleportEvent.TeleportCause cause
            ) {
                // CraftBukkit end
        """);
        source.replace("Entity/teleportTo(ServerLevel, double, double, double, Set<Relative>, float, float, boolean)/new Vec3", """
                    new TeleportTransition(level, new Vec3(x, y, z), Vec3.ZERO, newYRot, newXRot, relatives, TeleportTransition.DO_NOTHING).withCause(cause) // CraftBukkit
        """);
        source.replace("Entity/dismountTo(double, double, double)/call teleportTo", "        this.teleportTo(x, y, z); // Paper - diff on change for override\n");
        source.replace("Entity/setBoundingBox(AABB)/use bb", """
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
        source.insert("after Entity/stopSeenByPlayer(ServerPlayer)/player", """
                // Paper start - entity tracking events
                // Since this event cannot be cancelled, we should call it here to catch all "un-tracks"
                if (io.papermc.paper.event.player.PlayerUntrackEntityEvent.getHandlerList().getRegisteredListeners().length > 0) {
                    new io.papermc.paper.event.player.PlayerUntrackEntityEvent(player.getBukkitEntity(), this.getBukkitEntity()).callEvent();
                }
                // Paper end - entity tracking events
        """);
        source.insert("before Entity/getIndirectPassengersStream()/call stream", """
                if (this.passengers.isEmpty()) { return Stream.of(); } // Paper - Optimize indirect passenger iteration
        """);
        source.insert("before Entity/getSelfAndPassengers()/call of", """
                if (this.passengers.isEmpty()) { return Stream.of(this); } // Paper - Optimize indirect passenger iteration
        """);
        source.insert("before Entity/getPassengersAndSelf()/call of", """
                if (this.passengers.isEmpty()) { return Stream.of(this); } // Paper - Optimize indirect passenger iteration
        """);
        source.replace("Entity/getIndirectPassengers()/call iterator", """
                // Paper start - optimise entity tracker
                final List<Entity> ret = new ArrayList<>();

                if (this.passengers.isEmpty()) {
                    return ret;
                }

                collectIndirectPassengers(ret, this.passengers);

                return ret;
                // Paper end - optimise entity tracker
        """);
        source.insert("before Entity/hasExactlyOnePlayerPassenger()/call countPlayerPassengers", """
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
                    return ((ServerLevel) Entity.this.level()).getGameRules().get(net.minecraft.world.level.gamerules.GameRules.COMMAND_BLOCK_OUTPUT);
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
        source.replace("Entity/createCommandSourceStackForNameResolution(ServerLevel)/call position", """
                    this.commandSource, this.position(), this.getRotationVector(), level, PermissionSet.NO_PERMISSIONS, level.getServer(), this // CraftBukkit
        """);
        source.insert("before Entity/setDeltaMovement(Vec3)/use this", "            synchronized (this.posLock) { // Paper - detailed watchdog information\n");
        source.insert("after Entity/setDeltaMovement(Vec3)/use this", "            } // Paper - detailed watchdog information\n");
        source.insert("before Entity/setPosRaw(double, double, double)/access y", """
                // Paper start - Block invalid positions and bounding box
                this.setPosRaw(x, y, z, false);
            }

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
                LOGGER.error("New entity position is invalid! Tried to set invalid position ({},{},{}) for entity {} located at {}, entity info: {}", newX, newY, newZ, entity.getClass().getName(), entity.position(), entityInfo, new Throwable());
                return false;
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
        """);
        source.insert("before Entity/setPosRaw(double, double, double)/new Vec3", """
                    synchronized (this.posLock) { // Paper - detailed watchdog information
        """);
        source.insert("before Entity/setPosRaw(double, double, double)/fx", "            } // Paper - detailed watchdog information\n");
        source.insert("after Entity/setPosRaw(double, double, double)/if [4/6]", """
                    // Paper start - Fix MC-44654
                    if (!this.getType().hasUpdateInterval()) {
                        this.needsSync = true;
                    }
                    // Paper end - Fix MC-44654
                }
                // Paper start - Block invalid positions and bounding box; don't allow desync of pos and AABB
                // hanging has its own special logic
                if (!(this instanceof net.minecraft.world.entity.decoration.HangingEntity) && (forceBoundingBoxUpdate || this.position.x != x || this.position.y != y || this.position.z != z)) {
                    this.setBoundingBox(this.makeBoundingBox());
        """);
        source.insert("tail Entity/setPosRaw(double, double, double)", "        // Paper end - Block invalid positions and bounding box\n");
        source.insert("before Entity/getYRot()", """
            // CraftBukkit start
            public float getBukkitYaw() {
                return this.yRot;
            }
            // CraftBukkit end

        """);
        source.replace("Entity/setRemoved(Entity.RemovalReason)/reason", """
            public final void setRemoved(final Entity.RemovalReason reason, org.bukkit.event.entity.EntityRemoveEvent.@Nullable Cause cause) { // CraftBukkit - add Bukkit remove cause
                // Paper start - rewrite chunk system
                if (!((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemLevel)this.level).moonrise$getEntityLookup().canRemoveEntity((Entity)(Object)this)) {
                    LOGGER.warn("Entity " + this + " is currently prevented from being removed from the world since it is processing section status updates", new Throwable());
                    return;
                }
                // Paper end - rewrite chunk system
                org.bukkit.craftbukkit.event.CraftEventFactory.callEntityRemoveEvent(this, cause); // CraftBukkit
                final boolean alreadyRemoved = this.removalReason != null; // Paper - Folia schedulers
        """);
        source.insert("after Entity/setRemoved(Entity.RemovalReason)/assignment", "            this.removeEventCause = cause; // Paper\n");
        source.replace("Entity/setRemoved(Entity.RemovalReason)/call forEach", """
                if (this.removalReason != Entity.RemovalReason.UNLOADED_TO_CHUNK) { this.getPassengers().forEach(Entity::stopRiding); } // Paper - rewrite chunk system
        """);
        source.insert("after Entity/setRemoved(Entity.RemovalReason)/call onRemoval", """
                // Paper start - Folia schedulers
                if (!(this instanceof ServerPlayer) && reason != RemovalReason.CHANGED_DIMENSION && !alreadyRemoved) {
                    // Players need to be special cased, because they are regularly removed from the world
                    this.retireScheduler();
                }
                // Paper end - Folia schedulers
        """);
        source.insert("after Entity/unsetRemoved()/use this", """
                // Paper start
                this.removeEventCause = null;
                this.pluginRemoved = false;
                // Paper end
            }

            // Paper start - Folia schedulers
            /**
             * Invoked only when the entity is truly removed from the server, never to be added to any world.
             */
            public final void retireScheduler() {
                // we need to force create the bukkit entity so that the scheduler can be retired...
                this.getBukkitEntity().taskScheduler.retire();
        """);
        source.insert("after Entity/unsetRemoved()", """
            // Paper end - Folia schedulers
            // Paper start - optimise Folia entity scheduler
            public final void registerScheduler() {
                this.getBukkitEntity().taskScheduler.registerTo(net.minecraft.server.MinecraftServer.getServer().entitySchedulerTickList);
            }
            // Paper end - optimise Folia entity scheduler
        """);
        source.replace("Entity/shouldBeSaved()/call isVehicle", """
                    && (!this.isVehicle() || !((ca.spottedleaf.moonrise.patches.chunk_system.entity.ChunkSystemEntity)this).moonrise$hasAnyPlayerPassengers()); // Paper - rewrite chunk system
        """);
        source.insert("after Entity/RemovalReason", """

            // Paper start
            public boolean isTicking() {
                return ((ServerLevel) this.level()).isPositionEntityTicking(this.blockPosition());
            }
            // Paper end
        """);
    }
}
