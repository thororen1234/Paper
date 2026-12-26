package io.papermc.paper.transforms.net.minecraft.world.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Entity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access ResourceKey", """
        import net.minecraft.server.MCUtil;
        """);
        source.insert("before access EntityPlayer", """
        import net.minecraft.server.level.ChunkProviderServer;
        """);
        source.insert("before access TicketType", """
        import net.minecraft.server.level.PlayerChunkMap;
        """);
        source.insert("before access EntityItem", """
        import net.minecraft.world.entity.animal.EntityAnimal;
        import net.minecraft.world.entity.animal.EntityFish;
        import net.minecraft.world.entity.decoration.EntityHanging;
        """);
        source.insert("after access vehicle", """
        import net.minecraft.world.entity.vehicle.EntityMinecartAbstract;
        """);
        source.replace("before Entity", "head Entity", """
        // CraftBukkit start
        import org.bukkit.Bukkit;
        import org.bukkit.Location;
        import org.bukkit.Server;
        import org.bukkit.block.BlockFace;
        import org.bukkit.command.CommandSender;
        import org.bukkit.craftbukkit.event.CraftPortalEvent;
        import org.bukkit.entity.Hanging;
        import org.bukkit.entity.LivingEntity;
        import org.bukkit.entity.Vehicle;
        import org.bukkit.event.entity.EntityCombustByEntityEvent;
        import org.bukkit.event.hanging.HangingBreakByEntityEvent;
        import org.bukkit.event.vehicle.VehicleBlockCollisionEvent;
        import org.bukkit.event.vehicle.VehicleEnterEvent;
        import org.bukkit.event.vehicle.VehicleExitEvent;
        import org.bukkit.craftbukkit.CraftWorld;
        import org.bukkit.craftbukkit.entity.CraftEntity;
        import org.bukkit.craftbukkit.entity.CraftPlayer;
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.entity.Pose;
        import org.bukkit.event.entity.EntityAirChangeEvent;
        import org.bukkit.event.entity.EntityCombustEvent;
        import org.bukkit.event.entity.EntityDropItemEvent;
        import org.bukkit.event.entity.EntityPortalEvent;
        import org.bukkit.event.entity.EntityPoseChangeEvent;
        import org.bukkit.event.player.PlayerTeleportEvent;
        import org.bukkit.plugin.PluginManager;
        // CraftBukkit end

        public abstract class Entity implements INamableTileEntity, ICommandListener, net.minecraft.server.KeyedObject { // Paper

            // CraftBukkit start
            private static final int CURRENT_LEVEL = 2;
            public boolean preserveMotion = true; // Paper - keep initial motion on first setPositionRotation
            static boolean isLevelAtLeast(NBTTagCompound tag, int level) {
                return tag.hasKey("Bukkit.updateLevel") && tag.getInt("Bukkit.updateLevel") >= level;
            }

            // Paper start
            public boolean isQueuedForRegister = false;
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
            public List<Entity> entitySlice = null;
            public org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason spawnReason;
            // Paper end

            public com.destroystokyo.paper.loottable.PaperLootableInventoryData lootableData; // Paper
            private CraftEntity bukkitEntity;

            public PlayerChunkMap.EntityTracker tracker; // Paper package private -> public
            public boolean collisionLoadChunks = false; // Paper
            public Throwable addedToWorldStack; // Paper - entity debug
            public CraftEntity getBukkitEntity() {
                if (bukkitEntity == null) {
                    bukkitEntity = CraftEntity.getEntity(world.getServer(), this);
                }
                return bukkitEntity;
            }

            @Override
            public CommandSender getBukkitSender(CommandListenerWrapper wrapper) {
                return getBukkitEntity();
            }
            // CraftBukkit end
        """);
        source.replace("after Entity/id", "after Entity/i", """
            public boolean i; public final boolean blocksEntitySpawning() { return this.i; } // Paper - OBFHELPER
        """);
        source.replace("Entity/inPortal", """
            public boolean inPortal; // Paper - public
        """);
        source.insert("after Entity/headHeight", """
            // CraftBukkit start
            public boolean persist = true;
            public boolean valid;
            public org.bukkit.projectiles.ProjectileSource projectileSource; // For projectiles only
            public boolean forceExplosionKnockback; // SPIGOT-949
            public boolean persistentInvisibility = false;
            public org.bukkit.Location origin; // Paper
            private @Nullable UUID originWorldId; // Paper
            // Spigot start
            public final org.spigotmc.ActivationRange.ActivationType activationType = org.spigotmc.ActivationRange.initializeEntityActivationType(this);
            public final boolean defaultActivationState;
            public long activatedTick = Integer.MIN_VALUE;
            public boolean isTemporarilyActive = false; // Paper
            public boolean spawnedViaMobSpawner; // Paper - Yes this name is similar to above, upstream took the better one
            public boolean fromNetherPortal; // Paper
            protected int numCollisions = 0; // Paper
            public void inactiveTick() { }
            // Spigot end
            public boolean shouldBeRemoved; // Paper

            public float getBukkitYaw() {
                return this.yaw;
            }

            public boolean isChunkLoaded() {
                return getCurrentChunk() != null;
            }
            // CraftBukkit end

            // Paper start - optimise entity tracking
            final org.spigotmc.TrackingRange.TrackingRangeType trackingRangeType = org.spigotmc.TrackingRange.getTrackingRangeType(this);

            public boolean isLegacyTrackingEntity = false;

            public final void setLegacyTrackingEntity(final boolean isLegacyTrackingEntity) {
                this.isLegacyTrackingEntity = isLegacyTrackingEntity;
            }

            public final com.destroystokyo.paper.util.misc.PooledLinkedHashSets.PooledObjectLinkedOpenHashSet<EntityPlayer> getPlayersInTrackRange() {
                return ((WorldServer)this.world).getChunkProvider().playerChunkMap.playerEntityTrackerTrackMaps[this.trackingRangeType.ordinal()]
                    .getObjectsInRange(MCUtil.getCoordinateKey(this));
            }
            // Paper end - optimise entity tracking

            // Paper start - make end portalling safe
            public BlockPosition portalBlock;
            public WorldServer portalWorld;
            public void tickEndPortal() {
                BlockPosition pos = this.portalBlock;
                WorldServer world = this.portalWorld;
                this.portalBlock = null;
                this.portalWorld = null;

                if (pos == null || world == null || world != this.world) {
                    return;
                }

                if (this.isPassenger() || this.isVehicle() || !this.canPortal() || this.dead || !this.valid || !this.isAlive()) {
                    return;
                }

                ResourceKey<World> resourcekey = world.getTypeKey() == DimensionManager.THE_END ? World.OVERWORLD : World.THE_END; // CraftBukkit - SPIGOT-6152: send back to main overworld in custom ends
                WorldServer worldserver = world.getMinecraftServer().getWorldServer(resourcekey);

                org.bukkit.event.entity.EntityPortalEnterEvent event = new org.bukkit.event.entity.EntityPortalEnterEvent(this.getBukkitEntity(), new org.bukkit.Location(world.getWorld(), pos.getX(), pos.getY(), pos.getZ()));
                event.callEvent();

                if (this instanceof EntityPlayer) {
                    ((EntityPlayer)this).changeDimension(worldserver, PlayerTeleportEvent.TeleportCause.END_PORTAL);
                    return;
                }
                this.teleportTo(worldserver, null);
            }
            // Paper end - make end portalling safe
        """);
        source.replace("Entity/<init>(EntityTypes<?>, World)/new Random", """
                this.random = SHARED_RANDOM; // Paper
        """);
        source.insert("after Entity/<init>(EntityTypes<?>, World)/call setPosition", """
                // Spigot start
                if (world != null) {
                    this.defaultActivationState = org.spigotmc.ActivationRange.initializeEntityActivationState(this, world.spigotConfig);
                } else {
                    this.defaultActivationState = false;
                }
                // Spigot end
        """);
        source.insert("before Entity/<init>(EntityTypes<?>, World)/call getHeadHeight", """
                this.getDataWatcher().registrationLocked = true; // Spigot
        """);
        source.insert("head Entity/setPose(EntityPose)", """
                // CraftBukkit start
                if (entitypose == this.getPose()) {
                    return;
                }
                this.world.getServer().getPluginManager().callEvent(new EntityPoseChangeEvent(this.getBukkitEntity(), Pose.values()[entitypose.ordinal()]));
                // CraftBukkit end
        """);
        source.replace("before Entity/setYawPitch(float, float)", "head Entity/setYawPitch(float, float)", """
            public void setYawPitch(float f, float f1) { // Paper - protected -> public
                // CraftBukkit start - yaw was sometimes set to NaN, so we need to set it back to 0
                if (Float.isNaN(f)) {
                    f = 0;
                }

                if (f == Float.POSITIVE_INFINITY || f == Float.NEGATIVE_INFINITY) {
                    if (this instanceof EntityPlayer) {
                        this.world.getServer().getLogger().warning(this.getName() + " was caught trying to crash the server with an invalid yaw");
                        ((CraftPlayer) this.getBukkitEntity()).kickPlayer("Infinite yaw (Hacking?)");
                    }
                    f = 0;
                }

                // pitch was sometimes set to NaN, so we need to set it back to 0
                if (Float.isNaN(f1)) {
                    f1 = 0;
                }

                if (f1 == Float.POSITIVE_INFINITY || f1 == Float.NEGATIVE_INFINITY) {
                    if (this instanceof EntityPlayer) {
                        this.world.getServer().getLogger().warning(this.getName() + " was caught trying to crash the server with an invalid pitch");
                        ((CraftPlayer) this.getBukkitEntity()).kickPlayer("Infinite pitch (Hacking?)");
                    }
                    f1 = 0;
                }
                // CraftBukkit end

        """);
        source.replace("before Entity/setPosition(double, double, double)/call a", "tail Entity/setPosition(double, double, double)", """
                //this.a(this.size.a(d0, d1, d2)); // Paper - move into setPositionRaw
                if (valid) ((WorldServer) world).chunkCheck(this); // CraftBukkit
        """);
        source.insert("before Entity/entityBaseTick()", """
            // CraftBukkit start
            public void postTick() {
                // No clean way to break out of ticking once the entity has been copied to a new world, so instead we move the portalling later in the tick cycle
                if (!(this instanceof EntityPlayer)) {
                    this.doPortalTick();
                }
            }
            // CraftBukkit end

        """);
        source.replace("before Entity/entityBaseTick()/call doPortalTick", "before Entity/entityBaseTick()/call aO", """
                if (this instanceof EntityPlayer) this.doPortalTick(); // CraftBukkit - // Moved up to postTick
        """);
        source.insert("before Entity/entityBaseTick()/call locY", """
                // Paper start - Configurable nether ceiling damage

                // Extracted to own function
                /*
        """);
        source.insert("after Entity/entityBaseTick()/if [9/10]", """
                */
                this.performVoidDamage();
                // Paper end
        """);
        source.replace("Entity/burnFromLava()/int_literal", """
                    // CraftBukkit start - Fallen in lava TODO: this event spams!
                    if (this instanceof EntityLiving && fireTicks <= 0) {
                        // not on fire yet
                        // TODO: shouldn't be sending null for the block
                        org.bukkit.block.Block damager = null; // ((WorldServer) this.l).getWorld().getBlockAt(i, j, k);
                        org.bukkit.entity.Entity damagee = this.getBukkitEntity();
                        EntityCombustEvent combustEvent = new org.bukkit.event.entity.EntityCombustByBlockEvent(damager, damagee, 15);
                        this.world.getServer().getPluginManager().callEvent(combustEvent);

                        if (!combustEvent.isCancelled()) {
                            this.setOnFire(combustEvent.getDuration(), false);
                        }
                    } else {
                        // This will be called every single tick the entity is in lava, so don't throw an event
                        this.setOnFire(15, false);
                    }
                    // CraftBukkit end - we also don't throw an event unless the object in lava is living, to save on some event calls
        """);
        source.insert("head Entity/setOnFire(int)", """
                // CraftBukkit start
                this.setOnFire(i, true);
            }

            public void setOnFire(int i, boolean callEvent) {
                if (callEvent) {
                    EntityCombustEvent event = new EntityCombustEvent(this.getBukkitEntity(), i);
                    this.world.getServer().getPluginManager().callEvent(event);

                    if (event.isCancelled()) {
                        return;
                    }

                    i = event.getDuration();
                }
                // CraftBukkit end
        """);
        source.insert("before Entity/an()", """
            // Paper start
            protected void performVoidDamage() {
                if (this.locY() < -64.0D || (this.world.getWorld().getEnvironment() == org.bukkit.World.Environment.NETHER
                    && world.paperConfig.doNetherTopVoidDamage()
                    && this.locY() >= world.paperConfig.netherVoidTopDamageHeight)) {
                    this.doVoidDamage();
                }
            }
            // Paper end

            protected final void doVoidDamage() { this.an(); } // Paper - OBFHELPER
        """);
        source.insert("after Entity/move(EnumMoveType, Vec3D)/access PISTON", """
                        this.activatedTick = MinecraftServer.currentTick + 20; // Paper
        """);
        source.insert("after Entity/move(EnumMoveType, Vec3D)/if [4/17]", """
                    // Paper start - ignore movement changes while inactive.
                    if (isTemporarilyActive && !(this instanceof EntityItem || this instanceof EntityMinecartAbstract) && vec3d == getMot() && enummovetype == EnumMoveType.SELF) {
                        setMot(Vec3D.ORIGIN);
                        this.world.getMethodProfiler().exit();
                        return;
                    }
                    // Paper end
        """);
        source.insert("after Entity/move(EnumMoveType, Vec3D)/if [8/17]", """

                    // CraftBukkit start
                    if (positionChanged && getBukkitEntity() instanceof Vehicle) {
                        Vehicle vehicle = (Vehicle) this.getBukkitEntity();
                        org.bukkit.block.Block bl = this.world.getWorld().getBlockAt(MathHelper.floor(this.locX()), MathHelper.floor(this.locY()), MathHelper.floor(this.locZ()));

                        if (vec3d.x > vec3d1.x) {
                            bl = bl.getRelative(BlockFace.EAST);
                        } else if (vec3d.x < vec3d1.x) {
                            bl = bl.getRelative(BlockFace.WEST);
                        } else if (vec3d.z > vec3d1.z) {
                            bl = bl.getRelative(BlockFace.SOUTH);
                        } else if (vec3d.z < vec3d1.z) {
                            bl = bl.getRelative(BlockFace.NORTH);
                        }

                        if (!bl.getType().isAir()) {
                            VehicleBlockCollisionEvent event = new VehicleBlockCollisionEvent(vehicle, bl);
                            world.getServer().getPluginManager().callEvent(event);
                        }
                    }
                    // CraftBukkit end
        """);
        source.replace("Entity/g(Vec3D)/stream", """
                Stream<VoxelShape> stream = !this.world.getWorldBorder().isInBounds(axisalignedbb) ? Stream.empty() : Stream.of(voxelshape); // Paper
        """);
        source.insert("tail Entity/recalcPosition()", """
                if (valid) ((WorldServer) world).chunkCheck(this); // CraftBukkit
        """);
        source.replace("before Entity/isInRain()", "head Entity/isInRain()", """
            public boolean isInRain() { // Paper - private -> public
        """);
        source.insert("before Entity/k()", """
            public final boolean isInBubbleColumn() { return k(); } // Paper - OBFHELPER
        """);
        source.insert("before Entity/aG()", """
            public final boolean isInWaterOrRainOrBubble() { return aG(); } // Paper - OBFHELPER
        """);
        source.insert("before Entity/aH()", """
            public final boolean isInWaterOrBubbleColumn() { return aH(); } // Paper - OBFHELPER
        """);
        source.insert("before Entity/aQ()", """
            public final boolean isInLava() { return aQ(); } // Paper - OBFHELPER
        """);
        source.insert("head Entity/spawnIn(World)", """
                // CraftBukkit start
                if (world == null) {
                    die();
                    this.world = ((CraftWorld) Bukkit.getServer().getWorlds().get(0)).getHandle();
                    return;
                }
                // CraftBukkit end
        """);
        source.insert("tail Entity/f(double, double, double)", """
                if (valid) world.getChunkAt((int) Math.floor(this.locX()) >> 4, (int) Math.floor(this.locZ()) >> 4); // CraftBukkit // Paper
        """);
        source.insert("head Entity/setPositionRotation(double, double, double, float, float)", """
                // Paper - cancel entity velocity if teleported
                if (!preserveMotion) {
                    this.mot = Vec3D.ORIGIN;
                } else {
                    this.preserveMotion = false;
                }
                // Paper end
        """);
        source.insert("before Entity/h(double, double, double)", """
            public double getDistanceSquared(double x, double y, double z) { return h(x, y, z); } // Paper - OBFHELPER
        """);
        source.insert("before Entity/collide(Entity)/d0", """
                        if (this.world.paperConfig.onlyPlayersCollide && !(entity instanceof EntityPlayer || this instanceof EntityPlayer)) return; // Paper
        """);
        source.insert("before Entity/j(float)", """
            public final Vec3D getEyePosition(float partialTicks) { return j(partialTicks); } // Paper - OBFHELPER
        """);
        source.insert("head Entity/isCollidable()", """
                // Paper start
                return isCollidable(false);
            }

            public boolean isCollidable(boolean ignoreClimbing) {
                // Paper end
        """);
        source.insert("before Entity/a(Entity, int, DamageSource)", """
            // CraftBukkit start - collidable API
            public boolean canCollideWith(Entity entity) {
                return isCollidable();
            }
            // CraftBukkit end

            public final void runKillTrigger(Entity entity, int kills, DamageSource damageSource) { this.a(entity, kills, damageSource); } // Paper - OBFHELPER
        """);
        source.replace("before Entity/a_(NBTTagCompound)/if", "after Entity/a_(NBTTagCompound)/not_equal_to", """
                if (this.persist && !this.dead && s != null) { // CraftBukkit - persist flag
        """);
        source.insert("after Entity/save(NBTTagCompound)/access x", """

                    // CraftBukkit start - Checking for NaN pitch/yaw and resetting to zero
                    // TODO: make sure this is the best way to address this.
                    if (Float.isNaN(this.yaw)) {
                        this.yaw = 0;
                    }

                    if (Float.isNaN(this.pitch)) {
                        this.pitch = 0;
                    }
                    // CraftBukkit end

        """);
        source.insert("after Entity/save(NBTTagCompound)/call getUniqueID", """
                    // CraftBukkit start
                    // PAIL: Check above UUID reads 1.8 properly, ie: UUIDMost / UUIDLeast
                    nbttagcompound.setLong("WorldUUIDLeast", ((WorldServer) this.world).getWorld().getUID().getLeastSignificantBits());
                    nbttagcompound.setLong("WorldUUIDMost", ((WorldServer) this.world).getWorld().getUID().getMostSignificantBits());
                    nbttagcompound.setInt("Bukkit.updateLevel", CURRENT_LEVEL);
                    if (!this.persist) {
                        nbttagcompound.setBoolean("Bukkit.persist", this.persist);
                    }
                    if (this.persistentInvisibility) {
                        nbttagcompound.setBoolean("Bukkit.invisible", this.persistentInvisibility);
                    }
                    nbttagcompound.setInt("Spigot.ticksLived", this.ticksLived);
                    // CraftBukkit end
        """);
        source.insert("before Entity/save(NBTTagCompound)/return", """
                    // CraftBukkit start - stores eventually existing bukkit values
                    if (this.bukkitEntity != null) {
                        this.bukkitEntity.storeBukkitValues(nbttagcompound);
                    }
                    // CraftBukkit end
                    // Paper start - Save the entity's origin location
                    if (this.origin != null) {
                        if (this.originWorldId != null) {
                            // Technically it is legal to no longer know the origin world... so that's fun.
                            nbttagcompound.setUUID("Paper.OriginWorld", this.originWorldId);
                        }
                        nbttagcompound.set("Paper.Origin", this.createList(origin.getX(), origin.getY(), origin.getZ()));
                    }
                    if (spawnReason != null) {
                        nbttagcompound.setString("Paper.SpawnReason", spawnReason.name());
                    }
                    // Save entity's from mob spawner status
                    if (spawnedViaMobSpawner) {
                        nbttagcompound.setBoolean("Paper.FromMobSpawner", true);
                    }
                    if (fromNetherPortal) {
                        nbttagcompound.setBoolean("Paper.FromNetherPortal", true);
                    }
                    // Paper end
        """);
        source.insert("before Entity/load(NBTTagCompound)/throwable", """

                    // CraftBukkit start
                    if (this instanceof EntityLiving) {
                        EntityLiving entity = (EntityLiving) this;

                        this.ticksLived = nbttagcompound.getInt("Spigot.ticksLived");

                        // Reset the persistence for tamed animals
                        if (entity instanceof EntityTameableAnimal && !isLevelAtLeast(nbttagcompound, 2) && !nbttagcompound.getBoolean("PersistenceRequired")) {
                            EntityInsentient entityinsentient = (EntityInsentient) entity;
                            entityinsentient.persistent = !entityinsentient.isTypeNotPersistent(0);
                        }
                    }
                    this.persist = !nbttagcompound.hasKey("Bukkit.persist") || nbttagcompound.getBoolean("Bukkit.persist");
                    // CraftBukkit end

                    // CraftBukkit start - Reset world
                    if (this instanceof EntityPlayer) {
                        Server server = Bukkit.getServer();
                        org.bukkit.World bworld = null;

                        // TODO: Remove World related checks, replaced with WorldUID
                        String worldName = nbttagcompound.getString("world");

                        if (nbttagcompound.hasKey("WorldUUIDMost") && nbttagcompound.hasKey("WorldUUIDLeast")) {
                            UUID uid = new UUID(nbttagcompound.getLong("WorldUUIDMost"), nbttagcompound.getLong("WorldUUIDLeast"));
                            bworld = server.getWorld(uid);
                        } else {
                            bworld = server.getWorld(worldName);
                        }

                        // Paper start - Move player to spawn point if spawn in unloaded world
        //                if (bworld == null) {
        //                    bworld = ((org.bukkit.craftbukkit.CraftServer) server).getServer().getWorldServer(World.OVERWORLD).getWorld();
        //                }
                        // Paper end - Move player to spawn point if spawn in unloaded world

                        spawnIn(bworld == null ? null : ((CraftWorld) bworld).getHandle());
                    }
                    this.getBukkitEntity().readBukkitValues(nbttagcompound);
                    if (nbttagcompound.hasKey("Bukkit.invisible")) {
                        boolean bukkitInvisible = nbttagcompound.getBoolean("Bukkit.invisible");
                        this.setInvisible(bukkitInvisible);
                        this.persistentInvisibility = bukkitInvisible;
                    }
                    // CraftBukkit end

                    // Paper start - Restore the entity's origin location
                    NBTTagList originTag = nbttagcompound.getList("Paper.Origin", 6);
                    if (!originTag.isEmpty()) {
                        org.bukkit.World originWorld = world.getWorld();
                        if (nbttagcompound.hasKey("Paper.OriginWorld")) {
                            originWorld = Bukkit.getWorld(nbttagcompound.getUUID("Paper.OriginWorld"));
                        }
                        this.originWorldId = originWorld == null ? null : originWorld.getUID();
                        origin = new org.bukkit.Location(originWorld, originTag.getDoubleAt(0), originTag.getDoubleAt(1), originTag.getDoubleAt(2));
                    }

                    spawnedViaMobSpawner = nbttagcompound.getBoolean("Paper.FromMobSpawner"); // Restore entity's from mob spawner status
                    fromNetherPortal = nbttagcompound.getBoolean("Paper.FromNetherPortal");
                    if (nbttagcompound.hasKey("Paper.SpawnReason")) {
                        String spawnReasonName = nbttagcompound.getString("Paper.SpawnReason");
                        try {
                            spawnReason = org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.valueOf(spawnReasonName);
                        } catch (Exception ignored) {
                            LogManager.getLogger().error("Unknown SpawnReason " + spawnReasonName + " for " + this);
                        }
                    }
                    if (spawnReason == null) {
                        if (spawnedViaMobSpawner) {
                            spawnReason = org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.SPAWNER;
                        } else if (this instanceof EntityInsentient && (this instanceof EntityAnimal || this instanceof EntityFish) && !((EntityInsentient) this).isTypeNotPersistent(0.0)) {
                            if (!nbttagcompound.getBoolean("PersistenceRequired")) {
                                spawnReason = org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.NATURAL;
                            }
                        }
                    }
                    if (spawnReason == null) {
                        spawnReason = org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.DEFAULT;
                    }
                    // Paper end

        """);
        source.insert("before Entity/getSaveID()", """
            // Paper start
            public java.lang.ref.WeakReference<net.minecraft.world.level.chunk.Chunk> currentChunk = null;

            public void setCurrentChunk(net.minecraft.world.level.chunk.Chunk chunk) {
                this.currentChunk = chunk != null ? new java.lang.ref.WeakReference<>(chunk) : null;
            }
            /**
             * Returns the entities current registered chunk. If the entity is not added to a chunk yet, it will return null
             */
            public net.minecraft.world.level.chunk.Chunk getCurrentChunk() {
                final net.minecraft.world.level.chunk.Chunk chunk = currentChunk != null ? currentChunk.get() : null;
                if (chunk != null && chunk.loaded) {
                    return chunk;
                }

                return !inChunk ? null : ((WorldServer)world).getChunkProvider().getChunkAtIfLoadedMainThreadNoCache(chunkX, chunkZ);
            }

            private MinecraftKey entityKey;
            private String entityKeyString;

            @Override
            public MinecraftKey getMinecraftKey() {
                if (entityKey == null) {
                    this.entityKey = EntityTypes.getName(this.getEntityType());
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
        source.replace("before Entity/getSaveID()/return", "tail Entity/getSaveID()", """
                return entitytypes != null && entitytypes.isPersistable() ? getMinecraftKeyString() : null;
                // Paper end
        """);
        source.insert("before Entity/a(double[])", """
            protected final NBTTagList createList(double... adouble) { return a(adouble); } // Paper - OBFHELPER
        """);
        source.insert("before Entity/a(ItemStack, float)", """
            @Nullable public final EntityItem dropItem(ItemStack itemstack, float offset) { return this.a(itemstack, offset); } // Paper - OBFHELPER
        """);
        source.replace("Entity/a(ItemStack, float)/plus", """
                    // CraftBukkit start - Capture drops for death event
                    if (this instanceof EntityLiving && !((EntityLiving) this).forceDrops) {
                        ((EntityLiving) this).drops.add(org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(itemstack)); // Paper - mirror so we can destroy it later
                        return null;
                    }
                    // CraftBukkit end
                    EntityItem entityitem = new EntityItem(this.world, this.locX(), this.locY() + (double) f, this.locZ(), itemstack.cloneItemStack()); // Paper - clone so we can destroy original
                    itemstack.setCount(0); // Paper - destroy this item - if this ever leaks due to game bugs, ensure it doesn't dupe
        """);
        source.insert("before Entity/a(ItemStack, float)/call addEntity", """
                    // CraftBukkit start
                    EntityDropItemEvent event = new EntityDropItemEvent(this.getBukkitEntity(), (org.bukkit.entity.Item) entityitem.getBukkitEntity());
                    Bukkit.getPluginManager().callEvent(event);
                    if (event.isCancelled()) {
                        return null;
                    }
                    // CraftBukkit end
        """);
        source.insert("before Entity/k(Entity)", """
            public void syncPositionOf(Entity entity) { k(entity); } // Paper - OBFHELPER
        """);
        source.replace("Entity/a(Entity, boolean)/call addPassenger", """
                    if (!this.vehicle.addPassenger(this)) this.vehicle = null; // CraftBukkit
        """);
        source.replace("before Entity/bf()", "head Entity/bf()", """
            // Paper start
            public void bf() { stopRiding(false); }
            public void stopRiding(boolean suppressCancellation) {
            // Paper end
        """);
        source.replace("after Entity/bf()/assignment", "after Entity/bf()/call removePassenger", """
                    if (!entity.removePassenger(this, suppressCancellation)) this.vehicle = entity; // CraftBukkit // Paper
        """);
        source.replace("before Entity/addPassenger(Entity)", "head Entity/addPassenger(Entity)", """
            protected boolean addPassenger(Entity entity) { // CraftBukkit
                if (entity == this) throw new IllegalArgumentException("Entities cannot become a passenger of themselves"); // Paper - issue 572
        """);
        source.insert("before Entity/addPassenger(Entity)/instance_of", """
                    // CraftBukkit start
                    com.google.common.base.Preconditions.checkState(!entity.passengers.contains(this), "Circular entity riding! %s %s", this, entity);

                    CraftEntity craft = (CraftEntity) entity.getBukkitEntity().getVehicle();
                    Entity orig = craft == null ? null : craft.getHandle();
                    if (getBukkitEntity() instanceof Vehicle && entity.getBukkitEntity() instanceof LivingEntity) {
                        VehicleEnterEvent event = new VehicleEnterEvent(
                                (Vehicle) getBukkitEntity(),
                                 entity.getBukkitEntity()
                        );
                        // Suppress during worldgen
                        if (this.valid) {
                            Bukkit.getPluginManager().callEvent(event);
                        }
                        CraftEntity craftn = (CraftEntity) entity.getBukkitEntity().getVehicle();
                        Entity n = craftn == null ? null : craftn.getHandle();
                        if (event.isCancelled() || n != orig) {
                            return false;
                        }
                    }
                    // CraftBukkit end
                    // Spigot start
                    org.spigotmc.event.entity.EntityMountEvent event = new org.spigotmc.event.entity.EntityMountEvent(entity.getBukkitEntity(), this.getBukkitEntity());
                    // Suppress during worldgen
                    if (this.valid) {
                        Bukkit.getPluginManager().callEvent(event);
                    }
                    if (event.isCancelled()) {
                        return false;
                    }
                    // Spigot end
        """);
        source.insert("tail Entity/addPassenger(Entity)", """
                return true; // CraftBukkit
        """);
        source.replace("before Entity/removePassenger(Entity)", "head Entity/removePassenger(Entity)", """
            // Paper start
            protected boolean removePassenger(Entity entity) { return removePassenger(entity, false);}
            protected boolean removePassenger(Entity entity, boolean suppressCancellation) { // CraftBukkit
                // Paper end
        """);
        source.insert("before Entity/removePassenger(Entity)/call remove", """
                    // CraftBukkit start
                    CraftEntity craft = (CraftEntity) entity.getBukkitEntity().getVehicle();
                    Entity orig = craft == null ? null : craft.getHandle();
                    if (getBukkitEntity() instanceof Vehicle && entity.getBukkitEntity() instanceof LivingEntity) {
                        VehicleExitEvent event = new VehicleExitEvent(
                                (Vehicle) getBukkitEntity(),
                                (LivingEntity) entity.getBukkitEntity(), !suppressCancellation // Paper
                        );
                        // Suppress during worldgen
                        if (this.valid) {
                            Bukkit.getPluginManager().callEvent(event);
                        }
                        CraftEntity craftn = (CraftEntity) entity.getBukkitEntity().getVehicle();
                        Entity n = craftn == null ? null : craftn.getHandle();
                        if (event.isCancelled() || n != orig) {
                            return false;
                        }
                    }
                    // CraftBukkit end
                    // Spigot start
                    org.spigotmc.event.entity.EntityDismountEvent event = new org.spigotmc.event.entity.EntityDismountEvent(entity.getBukkitEntity(), this.getBukkitEntity(), !suppressCancellation); // Paper
                    // Suppress during worldgen
                    if (this.valid) {
                        Bukkit.getPluginManager().callEvent(event);
                    }
                    if (event.isCancelled()) {
                        return false;
                    }
                    // Spigot end
        """);
        source.insert("tail Entity/removePassenger(Entity)", """
                return true; // CraftBukkit
        """);
        source.replace("head Entity/q(Entity)", "tail Entity/q(Entity)", """
                return this.passengers.size() < 1; // Paper - do not copy list
        """);
        source.insert("before Entity/bg()", """
            public final float getCollisionBorderSize() { return bg(); } // Paper - OBFHELPER
        """);
        source.replace("Entity/doPortalTick()/equal_to", """
                        ResourceKey<World> resourcekey = this.world.getTypeKey() == DimensionManager.THE_NETHER ? World.OVERWORLD : World.THE_NETHER; // CraftBukkit
        """);
        source.replace("before Entity/doPortalTick()/not_equal_to", "before Entity/doPortalTick()/call enter", """
                        if (true && !this.isPassenger() && this.portalTicks++ >= i) { // CraftBukkit
        """);
        source.replace("Entity/doPortalTick()/call b", """
                            // CraftBukkit start
                            if (this instanceof EntityPlayer) {
                                ((EntityPlayer) this).b(worldserver1, PlayerTeleportEvent.TeleportCause.NETHER_PORTAL);
                            } else {
                                this.b(worldserver1);
                            }
                            // CraftBukkit end
        """);
        source.insert("after Entity/doPortalTick()/call E", """
                    this.tickEndPortal(); // Paper - make end portalling safe
        """);
        source.replace("head Entity/isVehicle()", "tail Entity/isVehicle()", """
                return !this.passengers.isEmpty(); // Paper - do not copy list
        """);
        source.insert("head Entity/setSwimming(boolean)", """
                // CraftBukkit start
                if (this.isSwimming() != flag && this instanceof EntityLiving) {
                    if (CraftEventFactory.callToggleSwimEvent((EntityLiving) this, flag).isCancelled()) {
                        return;
                    }
                }
                // CraftBukkit end
        """);
        source.insert("head Entity/getScoreboardTeam()/block", """
                if (!this.world.paperConfig.nonPlayerEntitiesOnScoreboards && !(this instanceof EntityHuman)) { return null; } // Paper
        """);
        source.insert("before Entity/setInvisible(boolean)", """
            // CraftBukkit - start
        """);
        source.replace("head Entity/setInvisible(boolean)", "tail Entity/setInvisible(boolean)", """
                if (!this.persistentInvisibility) { // Prevent Minecraft from removing our invisibility flag
                    this.setFlag(5, flag);
                }
                // CraftBukkit - end
        """);
        source.insert("before Entity/bH()", """
            public final int getMaxAirTicks() { return bH(); } // Paper - OBFHELPER
        """);
        source.replace("head Entity/setAirTicks(int)", "tail Entity/setAirTicks(int)", """
                // CraftBukkit start
                EntityAirChangeEvent event = new EntityAirChangeEvent(this.getBukkitEntity(), i);
                // Suppress during worldgen
                if (this.valid) {
                    event.getEntity().getServer().getPluginManager().callEvent(event);
                }
                if (event.isCancelled()) {
                    return;
                }
                this.datawatcher.set(Entity.AIR_TICKS, event.getAmount());
                // CraftBukkit end
        """);
        source.insert("before Entity/onLightningStrike(WorldServer, EntityLightning)/if", """
                // CraftBukkit start
                final org.bukkit.entity.Entity thisBukkitEntity = this.getBukkitEntity();
                final org.bukkit.entity.Entity stormBukkitEntity = entitylightning.getBukkitEntity();
                final PluginManager pluginManager = Bukkit.getPluginManager();
                // CraftBukkit end

        """);
        source.replace("after Entity/onLightningStrike(WorldServer, EntityLightning)/equal_to", "after Entity/onLightningStrike(WorldServer, EntityLightning)/call setOnFire", """
                    // CraftBukkit start - Call a combust event when lightning strikes
                    EntityCombustByEntityEvent entityCombustEvent = new EntityCombustByEntityEvent(stormBukkitEntity, thisBukkitEntity, 8);
                    pluginManager.callEvent(entityCombustEvent);
                    if (!entityCombustEvent.isCancelled()) {
                        this.setOnFire(entityCombustEvent.getDuration(), false);
                    }
                    // CraftBukkit end
        """);
        source.replace("before Entity/onLightningStrike(WorldServer, EntityLightning)/float_literal", "tail Entity/onLightningStrike(WorldServer, EntityLightning)", """
                // CraftBukkit start
                if (thisBukkitEntity instanceof Hanging) {
                    HangingBreakByEntityEvent hangingEvent = new HangingBreakByEntityEvent((Hanging) thisBukkitEntity, stormBukkitEntity);
                    pluginManager.callEvent(hangingEvent);

                    if (hangingEvent.isCancelled()) {
                        return;
                    }
                }

                if (this.isFireProof()) {
                    return;
                }
                CraftEventFactory.entityDamage = entitylightning;
                if (!this.damageEntity(DamageSource.LIGHTNING, 5.0F)) {
                    CraftEventFactory.entityDamage = null;
                    return;
                }
                // CraftBukkit end
        """);
        source.insert("tail Entity/a(WorldServer, EntityLiving)", """
            public final void onKill(WorldServer worldserver, EntityLiving entityLiving) { this.a(worldserver, entityLiving); } // Paper - OBFHELPER
        """);
        source.replace("head Entity/toString()", "tail Entity/toString()", """
                return String.format(Locale.ROOT, "%s['%s'/%d, uuid='%s', l='%s', x=%.2f, y=%.2f, z=%.2f, cx=%d, cz=%d, tl=%d, v=%b, d=%b]", new Object[] { this.getClass().getSimpleName(), this.getDisplayName().getString(), Integer.valueOf(this.id), this.uniqueID.toString(), this.world == null ? "~NULL~" : this.world.toString(), Double.valueOf(this.locX()), Double.valueOf(this.locY()), Double.valueOf(this.locZ()), chunkX, chunkZ, this.ticksLived, this.valid, this.dead}); // Paper - add more information
        """);
        source.insert("after Entity/b(WorldServer)/modifiers", """
                // CraftBukkit start
                return teleportTo(worldserver, null);
            }

            @Nullable
            public Entity teleportTo(WorldServer worldserver, BlockPosition location) {
                // CraftBukkit end
                // Paper start - fix bad state entities causing dupes
                if (!isAlive() || !valid) {
                    LOGGER.warn("Illegal Entity Teleport " + this + " to " + worldserver + ":" + location, new Throwable());
                    return null;
                }
                // Paper end
        """);
        source.replace("Entity/b(WorldServer)/call decouple", """
                    // CraftBukkit start
                    // this.decouple();
                    if (worldserver == null) {
                        return null;
                    }
                    // CraftBukkit end
        """);
        source.replace("Entity/b(WorldServer)/shapedetectorshape", """
                    ShapeDetectorShape shapedetectorshape = (location == null) ? this.a(worldserver) : new ShapeDetectorShape(new Vec3D(location.getX(), location.getY(), location.getZ()), Vec3D.ORIGIN, this.yaw, this.pitch, worldserver, null); // CraftBukkit
        """);
        source.insert("before Entity/b(WorldServer)/call exitEnter", """
                        // CraftBukkit start
                        worldserver = shapedetectorshape.world;
                        this.decouple();
                        // CraftBukkit end

        """);
        source.insert("before Entity/b(WorldServer)/entity", """
                        // Paper start - Change lead drop timing to prevent dupe
                        if (this instanceof EntityInsentient) {
                            ((EntityInsentient) this).unleash(true, true); // Paper drop lead
                        }
                        // Paper end
        """);
        source.replace("before Entity/b(WorldServer)/call getDimensionKey", "tail Entity/b(WorldServer)/block [6/7]", """
                            if (worldserver.getTypeKey() == DimensionManager.THE_END) { // CraftBukkit
                                WorldServer.a(worldserver, this); // CraftBukkit
        """);
        source.insert("after Entity/b(WorldServer)/if [4/4]", """
                            // CraftBukkit start - Forward the CraftEntity to the new entity
                            this.getBukkitEntity().setHandle(entity);
                            entity.bukkitEntity = this.getBukkitEntity();
                            // CraftBukkit end
        """);
        source.replace("before Entity/a(WorldServer)/flag", "after Entity/a(WorldServer)/flag1", """
                // CraftBukkit start
                if (worldserver == null) {
                    return null;
                }
                boolean flag = this.world.getTypeKey() == DimensionManager.THE_END && worldserver.getTypeKey() == DimensionManager.OVERWORLD; // fromEndToOverworld
                boolean flag1 = worldserver.getTypeKey() == DimensionManager.THE_END; // targetIsEnd
                // CraftBukkit end
        """);
        source.replace("Entity/a(WorldServer)/flag2", """
                    boolean flag2 = worldserver.getTypeKey() == DimensionManager.THE_NETHER; // CraftBukkit
        """);
        source.replace("Entity/a(WorldServer)/not_equal_to", """
                    if (this.world.getTypeKey() != DimensionManager.THE_NETHER && !flag2) {
        """);
        source.insert("after Entity/a(WorldServer)/multiply", """
                        // CraftBukkit start
                        // Paper start
                        int portalSearchRadius = worldserver.paperConfig.portalSearchRadius;
                        if (world.paperConfig.portalSearchVanillaDimensionScaling && flag2) { // == THE_NETHER
                            portalSearchRadius = (int) (portalSearchRadius / worldserver.getDimensionManager().getCoordinateScale());
                        }
                        // Paper end
                        CraftPortalEvent event = callPortalEvent(this, worldserver, blockposition, PlayerTeleportEvent.TeleportCause.NETHER_PORTAL, portalSearchRadius, worldserver.paperConfig.portalCreateRadius); // Paper start - configurable portal radius
                        if (event == null) {
                            return null;
                        }
                        final WorldServer worldserverFinal = worldserver = ((CraftWorld) event.getTo().getWorld()).getHandle();
                        blockposition = new BlockPosition(event.getTo().getX(), event.getTo().getY(), event.getTo().getZ());
        """);
        source.replace("before Entity/a(WorldServer)/call map", "before Entity/a(WorldServer)/iblockdata", """
                        return (ShapeDetectorShape) this.findOrCreatePortal(worldserver, blockposition, flag2, event.getSearchRadius(), event.getCanCreatePortal(), event.getCreationRadius()).map((blockutil_rectangle) -> {
                            // CraftBukkit end
        """);
        source.replace("before Entity/a(WorldServer)/call getPose", "after Entity/a(WorldServer)/call map", """
                            return BlockPortalShape.a(worldserverFinal, blockutil_rectangle, enumdirection_enumaxis, vec3d, this.a(this.getPose()), this.getMot(), this.yaw, this.pitch, event); // CraftBukkit
                        }).orElse(null); // CraftBuukkit - decompile error
        """);
        source.insert("head Entity/a(WorldServer)/block [10/11]", """
                        // Paper start - Ensure spawn chunk is always loaded before calculating Y coordinate
                        this.world.getChunkAtWorldCoords(this.world.getSpawn());
                        // Paper end
        """);
        source.insert("after Entity/a(WorldServer)/if [4/4]", """
                    // CraftBukkit start
                    CraftPortalEvent event = callPortalEvent(this, worldserver, blockposition1, PlayerTeleportEvent.TeleportCause.END_PORTAL, 0, 0);
                    if (event == null) {
                        return null;
                    }
                    blockposition1 = new BlockPosition(event.getTo().getX(), event.getTo().getY(), event.getTo().getZ());
        """);
        source.replace("Entity/a(WorldServer)/call getX", """
                    return new ShapeDetectorShape(new Vec3D((double) blockposition1.getX() + 0.5D, (double) blockposition1.getY(), (double) blockposition1.getZ() + 0.5D), this.getMot(), this.yaw, this.pitch, ((CraftWorld) event.getTo().getWorld()).getHandle(), event);
                    // CraftBukkit end
        """);
        source.replace("before Entity/findOrCreatePortal(WorldServer, BlockPosition, boolean)", "tail Entity/findOrCreatePortal(WorldServer, BlockPosition, boolean)", """
            // CraftBukkit start
            protected CraftPortalEvent callPortalEvent(Entity entity, WorldServer exitWorldServer, BlockPosition exitPosition, PlayerTeleportEvent.TeleportCause cause, int searchRadius, int creationRadius) {
                org.bukkit.entity.Entity bukkitEntity = entity.getBukkitEntity();
                Location enter = bukkitEntity.getLocation();
                Location exit = new Location(exitWorldServer.getWorld(), exitPosition.getX(), exitPosition.getY(), exitPosition.getZ());

                EntityPortalEvent event = new EntityPortalEvent(bukkitEntity, enter, exit, searchRadius);
                event.getEntity().getServer().getPluginManager().callEvent(event);
                if (event.isCancelled() || event.getTo() == null || event.getTo().getWorld() == null || !entity.isAlive()) {
                    return null;
                }
                return new CraftPortalEvent(event);
            }

            protected Optional<BlockUtil.Rectangle> findOrCreatePortal(WorldServer worldserver, BlockPosition blockposition, boolean flag, int searchRadius, boolean canCreatePortal, int createRadius) {
                return worldserver.getTravelAgent().findPortal(blockposition, searchRadius);
                // CraftBukkit end
        """);
        source.replace("head Entity/canPortal()", "tail Entity/canPortal()", """
                return isAlive() && valid; // Paper
        """);
        source.insert("before Entity/a_(UUID)", """
            public final void setUUID(UUID uuid) { a_(uuid); } // Paper - OBFHELPER
        """);
        source.insert("before Entity/bV()", """
            public final boolean isPushedByWater() { return this.bV(); } // Paper - OBFHELPER - the below is not an obfhelper, don't use it!
        """);
        source.insert("head Entity/bV()", """
                // Paper start
                return this.pushedByWater();
            }
            public boolean pushedByWater() {
                // Paper end
        """);
        source.insert("before Entity/a(AxisAlignedBB)", """
            public final void setBoundingBox(AxisAlignedBB axisalignedbb) { a(axisalignedbb); } // Paper - OBFHELPER
        """);
        source.replace("head Entity/a(AxisAlignedBB)", "tail Entity/a(AxisAlignedBB)", """
                // CraftBukkit start - block invalid bounding boxes
                double minX = axisalignedbb.minX,
                        minY = axisalignedbb.minY,
                        minZ = axisalignedbb.minZ,
                        maxX = axisalignedbb.maxX,
                        maxY = axisalignedbb.maxY,
                        maxZ = axisalignedbb.maxZ;
                double len = axisalignedbb.maxX - axisalignedbb.minX;
                if (len < 0) maxX = minX;
                if (len > 64) maxX = minX + 64.0;

                len = axisalignedbb.maxY - axisalignedbb.minY;
                if (len < 0) maxY = minY;
                if (len > 64) maxY = minY + 64.0;

                len = axisalignedbb.maxZ - axisalignedbb.minZ;
                if (len < 0) maxZ = minZ;
                if (len > 64) maxZ = minZ + 64.0;
                this.boundingBox = new AxisAlignedBB(minX, minY, minZ, maxX, maxY, maxZ);
                // CraftBukkit end
        """);
        source.replace("head Entity/w(Entity)", "after Entity/w(Entity)/iterator", """
                Iterator iterator = this.passengers.iterator(); // Paper - do not copy list
        """);
        source.replace("head Entity/a(Class<? extends Entity>)", "after Entity/a(Class<? extends Entity>)/iterator", """
                Iterator iterator = this.passengers.iterator(); // Paper - do not copy list
        """);
        source.replace("after Entity/getAllPassengers()/set", "after Entity/getAllPassengers()/iterator", """
                Iterator iterator = this.passengers.iterator(); // Paper - do not copy list
        """);
        source.replace("head Entity/recursiveStream()", "tail Entity/recursiveStream()", """
                return Stream.concat(Stream.of(this), com.google.common.collect.ImmutableList.copyOf(this.passengers).stream().flatMap(Entity::recursiveStream)); // Paper
        """);
        source.replace("Entity/a(boolean, Set<Entity>)/call a", """
                for (Iterator iterator = this.passengers.iterator(); iterator.hasNext(); entity.a(flag, set)) { // Paper - do not copy list
        """);
        source.insert("head Entity/setPositionRaw(double, double, double)", """
                // Paper start - never allow AABB to become desynced from position
                // hanging has its own special logic
                if (!(this instanceof EntityHanging) && (this.loc.x != d0 || this.loc.y != d1 || this.loc.z != d2)) {
                    this.setBoundingBox(this.size.a(d0, d1, d2));
                }
                // Paper end
        """);
        source.insert("tail Entity", """

            // Paper start
            public static int nextEntityId() {
                return entityCount.incrementAndGet();
            }

            public boolean isTicking() {
                return ((ChunkProviderServer) world.getChunkProvider()).isInEntityTickingChunk(this);
            }
            // Paper end
        """);
    }
}
