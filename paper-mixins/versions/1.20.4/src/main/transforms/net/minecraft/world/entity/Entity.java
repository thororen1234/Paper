package io.papermc.paper.transforms.net.minecraft.world.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;
import io.papermc.paper.structural.shared.EntityEdits;

public final class Entity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access ResourceLocation", """
        import io.papermc.paper.util.MCUtil;
        """);
        source.replace("after access Vehicle", "after access spigotmc", "");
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

            public com.destroystokyo.paper.loottable.PaperLootableInventoryData lootableData; // Paper
            public boolean collisionLoadChunks = false; // Paper
        """);
        source.insert("before Entity/getBukkitEntity()", """
            public @org.jetbrains.annotations.Nullable net.minecraft.server.level.ChunkMap.TrackedEntity tracker; // Paper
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
        EntityEdits.addOriginAccessors(source);
        EntityEdits.addBoundingBoxAccess(source);
        source.replace("Entity/<init>(EntityType<?>, Level)/call create", """
                this.random = SHARED_RANDOM; // Paper - Share random for entities to make them more random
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
                // Paper start - Configurable nether ceiling damage
                if (this.getY() < (double) (this.level.getMinBuildHeight() - 64) || (this.level.getWorld().getEnvironment() == org.bukkit.World.Environment.NETHER
                    && this.level.paperConfig().environment.netherCeilingVoidDamageHeight.test(v -> this.getY() >= v)
                    && (!(this instanceof Player player) || !player.getAbilities().invulnerable))) {
                    // Paper end - Configurable nether ceiling damage
        """);
        EntityEdits.addWatchdogDetails(source);
        source.replace("head Entity/move(MoverType, Vec3)", "after Entity/move(MoverType, Vec3)/call startTiming", """
                final Vec3 originalMovement = movement; // Paper - Expose pre-collision velocity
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
        EntityEdits.simplifyMovement(source, "before Entity/move(MoverType, Vec3)/iblockdata2", "before Entity/move(MoverType, Vec3)/int_literal");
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
        source.replace("before Entity/collide(Vec3)/float_literal", "after Entity/collide(Vec3)/vec3d3", """
                final Level world = this.level;
                final AABB currBoundingBox = this.getBoundingBox();
        """);
        EntityEdits.resolveBlockCollisions(source);
        source.replace("before Entity/collide(Vec3)/if [4/4]", "after Entity/collide(Vec3)/plus", """
                    if (vec3d2.horizontalDistanceSqr() > limitedMoveVector.horizontalDistanceSqr()) {
                        return vec3d2.add(io.papermc.paper.util.CollisionUtil.performCollisions(new Vec3(0.0D, -vec3d2.y + movement.y, 0.0D), currBoundingBox.move(vec3d2), potentialCollisionsVoxel, potentialCollisionsBB));
        """);
        source.insert("after Entity/collide(Vec3)/if [4/4]", """

                    return limitedMoveVector;
                } else {
                    return limitedMoveVector;
        """);
        source.replace("after Entity/collide(Vec3)/if [1/4]", "tail Entity/collide(Vec3)", """
                // Paper end - optimise collisions
        """);
        source.insert("tail Entity/absMoveTo(double, double, double, float, float)", """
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
        source.replace("before Entity/push(double, double, double)", "after Entity/push(double, double, double)/call add", """
            public final void push(double deltaX, double deltaY, double deltaZ) { // Paper - override the added overload below
                // Paper start - Add EntityKnockbackByEntityEvent and EntityPushedByEntityAttackEvent
                this.push(deltaX, deltaY, deltaZ, null);
            }

            public void push(double deltaX, double deltaY, double deltaZ, @org.jetbrains.annotations.Nullable Entity pushingEntity) {
                org.bukkit.util.Vector delta = new org.bukkit.util.Vector(deltaX, deltaY, deltaZ);
                if (pushingEntity != null) {
                    io.papermc.paper.event.entity.EntityPushedByEntityAttackEvent event = new io.papermc.paper.event.entity.EntityPushedByEntityAttackEvent(getBukkitEntity(), pushingEntity.getBukkitEntity(), delta);
                    if (!event.callEvent()) {
                        return;
                    }
                    delta = event.getAcceleration();
                }
                this.setDeltaMovement(this.getDeltaMovement().add(delta.getX(), delta.getY(), delta.getZ()));
        """);
        source.insert("tail Entity/push(double, double, double)", """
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
        EntityEdits.saveOrigin(source);
        source.replace("after Entity/load(CompoundTag)/if [9/13]", "before Entity/load(CompoundTag)/call getBukkitEntity", """
                    // CraftBukkit end

                    // CraftBukkit start
                    // Paper - move world parsing/loading to PlayerList#placeNewPlayer
        """);
        EntityEdits.loadOrigin(source);
        source.insert("after Entity/spawnAtLocation(ItemStack, float)/stack", """
                // Paper start - Restore vanilla drops behavior
                return this.spawnAtLocation(stack, yOffset, null);
            }
            public record DefaultDrop(Item item, org.bukkit.inventory.ItemStack stack, @Nullable java.util.function.Consumer<ItemStack> dropConsumer) {
                public DefaultDrop(final ItemStack stack, final java.util.function.Consumer<ItemStack> dropConsumer) {
                    this(stack.getItem(), org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(stack), dropConsumer);
                }

                public void runConsumer(final org.bukkit.World fallbackWorld, final Location fallbackLoc) {
                    if (this.dropConsumer == null || org.bukkit.craftbukkit.inventory.CraftItemType.bukkitToMinecraft(this.stack.getType()) != this.item) {
                        fallbackWorld.dropItem(fallbackLoc, this.stack);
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
        source.replace("before Entity/isInWall()/call anyMatch", "after Entity/isInWall()/iblockdata", """
                    // Paper start - optimise collisions
                    if (io.papermc.paper.util.CollisionUtil.isEmpty(axisalignedbb)) {
                        return false;
                    }
        """);
        EntityEdits.checkWallCollision(source);
        source.replace("before Entity/canCollideWith(Entity)", "head Entity/canCollideWith(Entity)", """
            public boolean canCollideWith(Entity other) { // Paper - diff on change, hard colliding entities override this - TODO CHECK ON UPDATE - AbstractMinecart/Boat override
        """);
        source.replace("before Entity/canBeCollidedWith()", "head Entity/canBeCollidedWith()", """
            public boolean canBeCollidedWith() { // Paper - diff on change, hard colliding entities override this TODO CHECK ON UPDATE - Boat/Shulker override
        """);
        source.replace("head Entity/startRiding(Entity, boolean)", "head Entity/startRiding(Entity, boolean)/block [2/16]", """
                if (entity == this.vehicle || entity.level != this.level) { // Paper - Ensure entity passenger world matches ridden entity (bad plugins)
        """);
        source.insert("head Entity/removeVehicle()", """
                // Paper start - Force entity dismount during teleportation
                stopRiding(false);
            }
            public void stopRiding(boolean suppressCancellation) {
                // Paper end - Force entity dismount during teleportation
        """);
        source.replace("Entity/removeVehicle()/logical_complement", """
                    if (!entity.removePassenger(this, suppressCancellation)) this.vehicle = entity; // CraftBukkit // Paper - Force entity dismount during teleportation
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
        source.insert("before Entity/handleNetherPortal()/call setPortalCooldown", """
                            // Paper start - Add EntityPortalReadyEvent
                            io.papermc.paper.event.entity.EntityPortalReadyEvent event = new io.papermc.paper.event.entity.EntityPortalReadyEvent(this.getBukkitEntity(), worldserver1 == null ? null : worldserver1.getWorld(), org.bukkit.PortalType.NETHER);
                            if (!event.callEvent()) {
                                this.portalTime = 0;
                            } else {
                                worldserver1 = event.getTargetWorld() == null ? null : ((CraftWorld) event.getTargetWorld()).getHandle();
                            // Paper end - Add EntityPortalReadyEvent
        """);
        source.insert("after Entity/handleNetherPortal()/if [4/6]", """
                            } // Paper - Add EntityPortalReadyEvent
        """);
        source.insert("after Entity/handleNetherPortal()/call processPortalCooldown", """
                    if (!io.papermc.paper.configuration.GlobalConfiguration.get().unsupportedSettings.allowUnsafeEndPortalTeleportation) this.tickEndPortal(); // Paper - make end portalling safe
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
        source.insert("before Entity/teleportTo(ServerLevel, Vec3)/call isRemoved", """
                // Paper start - Fix item duplication and teleport issues
                if (!this.isAlive() || !this.valid) {
                    LOGGER.warn("Illegal Entity Teleport " + this + " to " + worldserver + ":" + location, new Throwable());
                    return null;
                }
                // Paper end - Fix item duplication and teleport issues
        """);
        source.insert("after Entity/teleportTo(ServerLevel, Vec3)/access world", """
                        // Paper start - Call EntityPortalExitEvent
                        Vec3 position = shapedetectorshape.pos;
                        float yaw = shapedetectorshape.yRot;
                        float pitch = this.getXRot(); // Keep entity pitch as per moveTo line below
                        Vec3 velocity = shapedetectorshape.speed;
                        CraftEntity bukkitEntity = this.getBukkitEntity();
                        org.bukkit.event.entity.EntityPortalExitEvent event = new org.bukkit.event.entity.EntityPortalExitEvent(bukkitEntity,
                            bukkitEntity.getLocation(), new Location(worldserver.getWorld(), position.x, position.y, position.z, yaw, pitch),
                            bukkitEntity.getVelocity(), org.bukkit.craftbukkit.util.CraftVector.toBukkit(shapedetectorshape.speed));
                        event.callEvent();
                        if (this.isRemoved()) {
                            return null;
                        }

                        if (!event.isCancelled() && event.getTo() != null) {
                            worldserver = ((CraftWorld) event.getTo().getWorld()).getHandle();
                            position = CraftLocation.toVec3D(event.getTo());
                            yaw = event.getTo().getYaw();
                            pitch = event.getTo().getPitch();
                            velocity = org.bukkit.craftbukkit.util.CraftVector.toNMS(event.getAfter());
                        }
                        // Paper end - Call EntityPortalExitEvent
        """);
        source.insert("before Entity/teleportTo(ServerLevel, Vec3)/entity", """
                        // Paper start - Fix item duplication and teleport issues
                        if (this instanceof Mob) {
                            ((Mob) this).dropLeash(true, true); // Paper drop lead
                        }
                        // Paper end - Fix item duplication and teleport issues
        """);
        source.replace("before Entity/teleportTo(ServerLevel, Vec3)/call getXRot", "after Entity/teleportTo(ServerLevel, Vec3)/call setDeltaMovement [2/2]", """
                            entity.moveTo(position.x, position.y, position.z, yaw, pitch); // Paper - EntityPortalExitEvent
                            entity.setDeltaMovement(velocity); // Paper - EntityPortalExitEvent
        """);
        source.replace("after Entity/teleportTo(ServerLevel, Vec3)/if [6/8]", "tail Entity/teleportTo(ServerLevel, Vec3)/block [7/11]", """
                            // CraftBukkit end
                            // // CraftBukkit start - Forward the CraftEntity to the new entity // Paper - Forward CraftEntity in teleport command; moved to Entity#restoreFrom
                            // this.getBukkitEntity().setHandle(entity);
                            // entity.bukkitEntity = this.getBukkitEntity();
                            // // CraftBukkit end
        """);
        source.replace("Entity/findDimensionEntryPoint(ServerLevel)/conditional_expression", """
                        // Paper start - Configurable portal search radius
                        int portalSearchRadius = destination.paperConfig().environment.portalSearchRadius;
                        if (level.paperConfig().environment.portalSearchVanillaDimensionScaling && flag2) { // == THE_NETHER
                            portalSearchRadius = (int) (portalSearchRadius / destination.dimensionType().coordinateScale());
                        }
                        // Paper end - Configurable portal search radius
                        CraftPortalEvent event = this.callPortalEvent(this, destination, new Vec3(blockposition.getX(), blockposition.getY(), blockposition.getZ()), PlayerTeleportEvent.TeleportCause.NETHER_PORTAL, portalSearchRadius, destination.paperConfig().environment.portalCreateRadius); // Paper start - configurable portal radius
        """);
        source.insert("before Entity/findDimensionEntryPoint(ServerLevel)/call getHeightmapPos", """
                        destination.getChunkAt(destination.getSharedSpawnPos()); // Paper - Ensure spawn chunk is always loaded before calculating Y coordinate
        """);
        source.replace("Entity/callPortalEvent(Entity, ServerLevel, Vec3, PlayerTeleportEvent.TeleportCause, int, int)/event", """
                // Paper start
                final org.bukkit.PortalType portalType = switch (cause) {
                    case END_PORTAL -> org.bukkit.PortalType.ENDER;
                    case NETHER_PORTAL -> org.bukkit.PortalType.NETHER;
                    default -> org.bukkit.PortalType.CUSTOM;
                };
                EntityPortalEvent event = new EntityPortalEvent(bukkitEntity, enter, exit, searchRadius, portalType);
                // Paper end
        """);
        source.replace("head Entity/canChangeDimensions()", "tail Entity/canChangeDimensions()", """
                return !this.isPassenger() && !this.isVehicle() && isAlive() && valid; // Paper - Fix item duplication and teleport issues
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
                // Paper start - Optimize indirect passenger iteration
                if (this.passengers.isEmpty()) { return ImmutableList.of(); }
                ImmutableList.Builder<Entity> indirectPassengers = ImmutableList.builder();
                for (Entity passenger : this.passengers) {
                    indirectPassengers.add(passenger);
                    indirectPassengers.addAll(passenger.getIndirectPassengers());
                }
                return indirectPassengers.build();
            }
            private Iterable<Entity> getIndirectPassengers_old() {
                // Paper end - Optimize indirect passenger iteration
        """);
        source.insert("before Entity/hasExactlyOnePlayerPassenger()", """
            // Paper start - rewrite chunk system
            public boolean hasAnyPlayerPassengers() {
                // copied from below
                if (this.passengers.isEmpty()) { return false; }
                return this.getIndirectPassengersStream().anyMatch((entity) -> entity instanceof Player);
            }
            // Paper end - rewrite chunk system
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
        EntityEdits.validatePosition(source);
        source.insert("head Entity/setPosRaw(double, double, double)", """
                this.setPosRaw(x, y, z, false);
            }
            public final void setPosRaw(double x, double y, double z, boolean forceBoundingBoxUpdate) {
                if (!checkPosition(this, x, y, z)) {
                    return;
                }
                // Paper end - Block invalid positions and bounding box
                // Paper start - rewrite chunk system
                if (this.updatingSectionStatus) {
                    LOGGER.error("Refusing to update position for entity {} to position {} since it is processing a section status update", this, new Vec3(x, y, z), new Throwable());
                    return;
                }
                // Paper end - rewrite chunk system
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
                io.papermc.paper.util.TickThread.ensureTickThread(this, "Cannot remove entity off-main");
                if (!((ServerLevel)this.level).getEntityLookup().canRemoveEntity(this)) {
                    LOGGER.warn("Entity " + this + " is currently prevented from being removed from the world since it is processing section status updates", new Throwable());
                    return;
                }
                // Paper end - rewrite chunk system
        """);
        source.insert("before Entity/setRemoved(Entity.RemovalReason, EntityRemoveEvent.Cause)/equal_to", """
                final boolean alreadyRemoved = this.removalReason != null; // Paper - Folia schedulers
        """);
        source.replace("Entity/setRemoved(Entity.RemovalReason, EntityRemoveEvent.Cause)/call forEach", """
                if (entity_removalreason != RemovalReason.UNLOADED_TO_CHUNK) this.getPassengers().forEach(Entity::stopRiding); // Paper - chunk system - don't adjust passenger state when unloading, it's just not safe (and messes with our logic in entity chunk unload)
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
                return this.removalReason != null && !this.removalReason.shouldSave() ? false : (this.isPassenger() ? false : !this.isVehicle() || !this.hasAnyPlayerPassengers()); // Paper - rewrite chunk system - it should check if the entity has ANY player passengers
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
