package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Entity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before Entity", "head Entity", """
        // CraftBukkit start
        import org.bukkit.Bukkit;
        import org.bukkit.Location;
        import org.bukkit.Server;
        import org.bukkit.TravelAgent;
        import org.bukkit.block.BlockFace;
        import org.bukkit.command.CommandSender;
        import org.bukkit.entity.Hanging;
        import org.bukkit.entity.LivingEntity;
        import org.bukkit.entity.Vehicle;
        import co.aikar.timings.MinecraftTimings; // Paper
        import co.aikar.timings.Timing; // Paper
        import org.bukkit.event.entity.EntityCombustByEntityEvent;
        import org.bukkit.event.hanging.HangingBreakByEntityEvent;
        import org.bukkit.event.vehicle.VehicleBlockCollisionEvent;
        import org.bukkit.event.vehicle.VehicleEnterEvent;
        import org.bukkit.event.vehicle.VehicleExitEvent;
        import org.bukkit.craftbukkit.CraftWorld;
        import org.bukkit.craftbukkit.entity.CraftEntity;
        import org.bukkit.craftbukkit.entity.CraftPlayer;
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.event.entity.EntityAirChangeEvent;
        import org.bukkit.event.entity.EntityCombustEvent;
        import org.bukkit.event.entity.EntityDropItemEvent;
        import org.bukkit.event.entity.EntityPortalEvent;
        import org.bukkit.plugin.PluginManager;
        // CraftBukkit end

        public abstract class Entity implements INamableTileEntity, ICommandListener, KeyedObject { // Paper

            // CraftBukkit start
            private static final int CURRENT_LEVEL = 2;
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
            List<Entity> entitySlice = null;
            public org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason spawnReason;
            // Paper end
            static boolean isLevelAtLeast(NBTTagCompound tag, int level) {
                return tag.hasKey("Bukkit.updateLevel") && tag.getInt("Bukkit.updateLevel") >= level;
            }

            public com.destroystokyo.paper.loottable.PaperLootableInventoryData lootableData; // Paper
            protected CraftEntity bukkitEntity;

            EntityTrackerEntry tracker; // Paper
            Throwable addedToWorldStack; // Paper - entity debug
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
        source.replace("after Entity/c", "after Entity/g", """
            private static int entityCount = 1; // Paper - MC-111480 - ID 0 is treated as special for DataWatchers, start 1
            private final EntityTypes<?> g; public EntityTypes<?> getEntityType() { return g; } // Paper - OBFHELPER
        """);
        source.replace("after Entity/id", "after Entity/j", """
            public boolean j; public boolean blocksEntitySpawning() { return j; } // Paper - OBFHELPER
        """);
        source.insert("after Entity/dead", """
            public boolean shouldBeRemoved; // Paper
            public boolean hasBeenCounted = false; // Paper
        """);
        source.replace("after Entity/aH", "before Entity/ak", """
            public boolean inChunk; public boolean isAddedToChunk() { return inChunk; } // Paper - OBFHELPER
            public int chunkX; public int getChunkX() { return chunkX; } // Paper - OBFHELPER
            public int chunkY; public int getChunkY() { return chunkY; } // Paper - OBFHELPER
            public int chunkZ; public int getChunkZ() { return chunkZ; } // Paper - OBFHELPER
        """);
        source.replace("Entity/an", """
            protected boolean an; public boolean inPortal() { return an; } // Paper - OBFHELPER
        """);
        source.insert("after Entity/aM", """
            // CraftBukkit start
            public boolean persist = true;
            public boolean valid;
            public org.bukkit.projectiles.ProjectileSource projectileSource; // For projectiles only
            public boolean forceExplosionKnockback; // SPIGOT-949
            public Timing tickTimer = MinecraftTimings.getEntityTimings(this); // Paper
            public Location origin; // Paper
            // Spigot start
            public final byte activationType = org.spigotmc.ActivationRange.initializeEntityActivationType(this);
            public final boolean defaultActivationState;
            public long activatedTick = Integer.MIN_VALUE;
            public boolean fromMobSpawner;
            public boolean spawnedViaMobSpawner; // Paper - Yes this name is similar to above, upstream took the better one
            protected int numCollisions = 0; // Paper
            public void inactiveTick() { }
            // Spigot end

            public float getBukkitYaw() {
                return this.yaw;
            }
            // CraftBukkit end
        """);
        source.replace("Entity/<init>(EntityTypes<?>, World)/new Random", """
                this.random = SHARED_RANDOM; // Paper
        """);
        source.replace("Entity/<init>(EntityTypes<?>, World)/call a", """
                this.uniqueID = MathHelper.a(java.util.concurrent.ThreadLocalRandom.current()); // Paper
        """);
        source.insert("after Entity/<init>(EntityTypes<?>, World)/call getDimensionManager", """
                    // Spigot start
                    this.defaultActivationState = org.spigotmc.ActivationRange.initializeEntityActivationState(this, world.spigotConfig);
                } else {
                    this.defaultActivationState = false;
        """);
        source.insert("after Entity/<init>(EntityTypes<?>, World)/if", """
                // Spigot end
        """);
        source.insert("head Entity/setYawPitch(float, float)", """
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
        source.insert("tail Entity/setPosition(double, double, double)", """
                if (valid) world.entityJoinedWorld(this, false); // CraftBukkit
        """);
        source.insert("after Entity/tick()", """

            // CraftBukkit start
            public void postTick() {
                // No clean way to break out of ticking once the entity has been copied to a new world, so instead we move the portalling later in the tick cycle
                if (!this.world.isClientSide && this.world instanceof WorldServer) {
                    this.world.methodProfiler.enter("portal");
                    if (this.an) {
                        MinecraftServer minecraftserver = this.world.getMinecraftServer();

                        if (true || minecraftserver.getAllowNether()) { // CraftBukkit
                            if (!this.isPassenger()) {
                                int i = this.X();

                                if (this.ao++ >= i) {
                                    this.ao = i;
                                    this.portalCooldown = this.aQ();
                                    DimensionManager dimensionmanager;

                                    if (this.world.worldProvider.getDimensionManager() == DimensionManager.NETHER) {
                                        dimensionmanager = DimensionManager.OVERWORLD;
                                    } else {
                                        dimensionmanager = DimensionManager.NETHER;
                                    }

                                    this.a(dimensionmanager);
                                }
                            }

                            this.an = false;
                        }
                    } else {
                        if (this.ao > 0) {
                            this.ao -= 4;
                        }

                        if (this.ao < 0) {
                            this.ao = 0;
                        }
                    }

                    this.E();
                    this.world.methodProfiler.exit();
                }
            }
            // CraftBukkit end
        """);
        source.insert("before Entity/W()/instance_of", """
                // Moved up to postTick
                /*
        """);
        source.insert("after Entity/W()/if [3/17]", """
                */
        """);
        source.insert("before Entity/W()/unary_minus", """
                // Paper start - Configurable nether ceiling damage
                // Extracted to own function
                /*
        """);
        source.insert("after Entity/W()/if [16/17]", """
                */
                this.performVoidDamage();
                // Paper end
        """);
        source.insert("after Entity/W()", """

            // Paper start
            protected void performVoidDamage() {
                if (this.locY < -64.0D || (this.world.getWorld().getEnvironment() == org.bukkit.World.Environment.NETHER
                    && world.paperConfig.doNetherTopVoidDamage()
                    && this.locY >= world.paperConfig.netherVoidTopDamageHeight)) {

                    this.doVoidDamage();
                }
            }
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
        source.insert("before Entity/aa()", """
            protected final void doVoidDamage() { this.aa(); } // Paper - OBFHELPER
        """);
        source.insert("before Entity/move(EnumMoveType, double, double, double)/i", """
                        this.activatedTick = MinecraftServer.currentTick + 20; // Paper
        """);
        source.replace("Entity/move(EnumMoveType, double, double, double)/streamaccumulator", """
                        List<VoxelShape> shapes = this.world.a_list(this, this.getBoundingBox(), d0, d1, d2); // Paper - Use list impl
        """);
        source.replace("head Entity/move(EnumMoveType, double, double, double)/block [31/67]", "after Entity/move(EnumMoveType, double, double, double)/call a [6/30]", """
                            d1 = VoxelShapes.a(EnumDirection.EnumAxis.Y, this.getBoundingBox(), shapes, d1); // Paper - Use list impl
        """);
        source.replace("head Entity/move(EnumMoveType, double, double, double)/block [32/67]", "before Entity/move(EnumMoveType, double, double, double)/if [23/53]", """
                            d0 = VoxelShapes.a(EnumDirection.EnumAxis.X, this.getBoundingBox(), shapes, d0); // Paper - Use list impl
        """);
        source.replace("head Entity/move(EnumMoveType, double, double, double)/block [34/67]", "before Entity/move(EnumMoveType, double, double, double)/if [25/53]", """
                            d2 = VoxelShapes.a(EnumDirection.EnumAxis.Z, this.getBoundingBox(), shapes, d2); // Paper - Use list impl
        """);
        source.replace("Entity/move(EnumMoveType, double, double, double)/flag", """
                    boolean flag = this.onGround || d1 != d8 && d1 < 0.0D; // CraftBukkit - decompile error
        """);
        source.replace("before Entity/move(EnumMoveType, double, double, double)/streamaccumulator1", "before Entity/move(EnumMoveType, double, double, double)/axisalignedbb2", """
                            List<VoxelShape> shapes = this.world.a_list(this, this.getBoundingBox(), d7, d1, d9); // Paper - Use list impl
        """);
        source.replace("Entity/move(EnumMoveType, double, double, double)/use axisalignedbb3", """
                            d11 = VoxelShapes.a(EnumDirection.EnumAxis.Y, axisalignedbb3, shapes, d1); // Paper - Use list impl
        """);
        source.replace("Entity/move(EnumMoveType, double, double, double)/d15", """
                            double d15 = VoxelShapes.a(EnumDirection.EnumAxis.X, axisalignedbb2, shapes, d7); // Paper - Use list impl
        """);
        source.replace("Entity/move(EnumMoveType, double, double, double)/d16", """
                            double d16 = VoxelShapes.a(EnumDirection.EnumAxis.Z, axisalignedbb2, shapes, d9); // Paper - Use list impl
        """);
        source.replace("Entity/move(EnumMoveType, double, double, double)/d17", """
                            double d17 = VoxelShapes.a(EnumDirection.EnumAxis.Y, axisalignedbb4, shapes, d1); // Paper - Use list impl
        """);
        source.replace("Entity/move(EnumMoveType, double, double, double)/d18", """
                            double d18 = VoxelShapes.a(EnumDirection.EnumAxis.X, axisalignedbb4, shapes, d7); // Paper - Use list impl
        """);
        source.replace("Entity/move(EnumMoveType, double, double, double)/d19", """
                            double d19 = VoxelShapes.a(EnumDirection.EnumAxis.Z, axisalignedbb4, shapes, d9); // Paper - Use list impl
        """);
        source.replace("before Entity/move(EnumMoveType, double, double, double)/call a [22/30]", "before Entity/move(EnumMoveType, double, double, double)/if [35/53]", """
                            d1 = VoxelShapes.a(EnumDirection.EnumAxis.Y, this.getBoundingBox(), shapes, d1); // Paper - Use list impl
        """);
        source.replace("after Entity/move(EnumMoveType, double, double, double)/assignment [49/65]", "before Entity/move(EnumMoveType, double, double, double)/less_than [6/6]", """
                    this.C = d1 != d8; // CraftBukkit - decompile error
        """);
        source.insert("after Entity/move(EnumMoveType, double, double, double)/if [37/49]", """

                    // CraftBukkit start
                    if (positionChanged && getBukkitEntity() instanceof Vehicle) {
                        Vehicle vehicle = (Vehicle) this.getBukkitEntity();
                        org.bukkit.block.Block bl = this.world.getWorld().getBlockAt(MathHelper.floor(this.locX), MathHelper.floor(this.locY), MathHelper.floor(this.locZ));

                        if (d7 > d0) {
                            bl = bl.getRelative(BlockFace.EAST);
                        } else if (d7 < d0) {
                            bl = bl.getRelative(BlockFace.WEST);
                        } else if (d9 > d2) {
                            bl = bl.getRelative(BlockFace.SOUTH);
                        } else if (d9 < d2) {
                            bl = bl.getRelative(BlockFace.NORTH);
                        }

                        if (bl.getType() != org.bukkit.Material.AIR) {
                            VehicleBlockCollisionEvent event = new VehicleBlockCollisionEvent(vehicle, bl);
                            world.getServer().getPluginManager().callEvent(event);
                        }
                    }
                    // CraftBukkit end
        """);
        source.replace("Entity/move(EnumMoveType, double, double, double)/call setOnFire", """
                                // CraftBukkit start
                                EntityCombustEvent event = new org.bukkit.event.entity.EntityCombustByBlockEvent(null, getBukkitEntity(), 8);
                                world.getServer().getPluginManager().callEvent(event);

                                if (!event.isCancelled()) {
                                    this.setOnFire(event.getDuration(), false);
                                }
                                // CraftBukkit end
        """);
        source.insert("tail Entity/recalcPosition()", """
                if (valid) world.entityJoinedWorld(this, false); // CraftBukkit
        """);
        source.replace("before Entity/burn(int)", "head Entity/burn(int)", """
            protected void burn(float i) { // CraftBukkit - int -> float
        """);
        source.insert("head Entity/aq()", """
                // Paper start
                return this.doWaterMovement();
            }

            public boolean doWaterMovement() {
                // Paper end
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
        source.insert("before Entity/setLocation(double, double, double, float, float)/call setPosition", """
                world.getChunkAt((int) Math.floor(this.locX) >> 4, (int) Math.floor(this.locZ) >> 4); // CraftBukkit
        """);
        source.insert("before Entity/i(float)", """
            public Vec3D getEyePosition(float partialTicks) { return i(partialTicks); } // Paper - OBFHELPER
        """);
        source.insert("before Entity/a(Entity, int, DamageSource)", """
            public void runKillTrigger(Entity entity, int kills, DamageSource damageSource) { this.a(entity, kills, damageSource); } // Paper - OBFHELPER
        """);
        source.replace("before Entity/c(NBTTagCompound)/if", "after Entity/c(NBTTagCompound)/not_equal_to", """
                if (this.persist && !this.dead && s != null) { // CraftBukkit - persist flag
        """);
        source.insert("after Entity/save(NBTTagCompound)/access motX", """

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
                    nbttagcompound.setLong("WorldUUIDLeast", this.world.getDataManager().getUUID().getLeastSignificantBits());
                    nbttagcompound.setLong("WorldUUIDMost", this.world.getDataManager().getUUID().getMostSignificantBits());
                    nbttagcompound.setInt("Bukkit.updateLevel", CURRENT_LEVEL);
                    nbttagcompound.setInt("Spigot.ticksLived", this.ticksLived);
                    // CraftBukkit end
        """);
        source.insert("before Entity/save(NBTTagCompound)/return", """
                    // Paper start - Save the entity's origin location
                    if (origin != null) {
                        nbttagcompound.set("Paper.Origin", this.createList(origin.getX(), origin.getY(), origin.getZ()));
                    }
                    if (spawnReason != null) {
                        nbttagcompound.setString("Paper.SpawnReason", spawnReason.name());
                    }
                    // Save entity's from mob spawner status
                    if (spawnedViaMobSpawner) {
                        nbttagcompound.setBoolean("Paper.FromMobSpawner", true);
                    }
                    // Paper end
        """);
        source.insert("before Entity/f(NBTTagCompound)/if [1/8]", """

                    /* CraftBukkit start - Moved section down
        """);
        source.insert("after Entity/f(NBTTagCompound)/if [3/8]", """
                    // CraftBukkit end */
        """);
        source.replace("after Entity/f(NBTTagCompound)/call hasKey", "after Entity/f(NBTTagCompound)/access dimension", """
                        //this.dimension = DimensionManager.a(nbttagcompound.getInt("Dimension")); // Paper - always controlled by world
        """);
        source.replace("Entity/f(NBTTagCompound)/call setCustomName", """
                        this.setCustomName(MCUtil.getBaseComponentFromNbt("CustomName", nbttagcompound)); // Paper - Catch ParseException
        """);
        source.insert("before Entity/f(NBTTagCompound)/catch", """
                    // CraftBukkit start
                    if (this instanceof EntityLiving) {
                        EntityLiving entity = (EntityLiving) this;

                        this.ticksLived = nbttagcompound.getInt("Spigot.ticksLived");

                        // Reset the persistence for tamed animals
                        if (entity instanceof EntityTameableAnimal && !isLevelAtLeast(nbttagcompound, 2) && !nbttagcompound.getBoolean("PersistenceRequired")) {
                            EntityInsentient entityinsentient = (EntityInsentient) entity;
                            entityinsentient.persistent = !entityinsentient.isTypeNotPersistent();
                        }
                    }
                    // CraftBukkit end

                    // CraftBukkit start
                    double limit = getBukkitEntity() instanceof Vehicle ? 100.0D : 10.0D;
                    if (Math.abs(this.motX) > limit) {
                        this.motX = 0.0D;
                    }

                    if (Math.abs(this.motY) > limit) {
                        this.motY = 0.0D;
                    }

                    if (Math.abs(this.motZ) > limit) {
                        this.motZ = 0.0D;
                    }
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

                        if (bworld == null) {
                            bworld = ((org.bukkit.craftbukkit.CraftServer) server).getServer().getWorldServer(DimensionManager.OVERWORLD).getWorld();
                        }

                        spawnIn(bworld == null? null : ((CraftWorld) bworld).getHandle());
                    }
                    // CraftBukkit end

                    // Paper start - Restore the entity's origin location
                    NBTTagList originTag = nbttagcompound.getList("Paper.Origin", 6);
                    if (!originTag.isEmpty()) {
                        origin = new Location(world.getWorld(), originTag.getDoubleAt(0), originTag.getDoubleAt(1), originTag.getDoubleAt(2));
                    }

                    spawnedViaMobSpawner = nbttagcompound.getBoolean("Paper.FromMobSpawner"); // Restore entity's from mob spawner status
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
                        } else if (this instanceof EntityInsentient && this instanceof IAnimal && !((EntityInsentient) this).isTypeNotPersistent()) {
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
            java.lang.ref.WeakReference<Chunk> currentChunk = null;

            public void setCurrentChunk(Chunk chunk) {
                this.currentChunk = chunk != null ? new java.lang.ref.WeakReference<>(chunk) : null;
            }
            /**
             * Returns the entities current registered chunk. If the entity is not added to a chunk yet, it will return null
             */
            public Chunk getCurrentChunk() {
                final Chunk chunk = currentChunk != null ? currentChunk.get() : null;
                return chunk != null && chunk.isLoaded() ? chunk : (isAddedToChunk() ? world.getChunkIfLoaded(getChunkX(), getChunkZ()) : null);
            }
            /**
             * Returns the chunk at the location, using the entities local cache if avail
             * Will only return null if the location specified is not loaded
             */
            public Chunk getCurrentChunkAt(int x, int z) {
                if (getChunkX() == x && getChunkZ() == z) {
                    Chunk chunk = getCurrentChunk();
                    if (chunk != null) {
                        return chunk;
                    }
                }
                return world.getChunkIfLoaded(x, z);
            }
            /**
             * Returns the chunk at the entities current location, using the entities local cache if avail
             * Will only return null if the location specified is not loaded
             */
            public Chunk getChunkAtLocation() {
                return getCurrentChunkAt((int)Math.floor(locX) >> 4, (int)Math.floor(locZ) >> 4);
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
        source.replace("head Entity/getSaveID()/block", "tail Entity/getSaveID()", """
                EntityTypes type = this.getEntityType();
                return type != null && type.isPersistable() ? getMinecraftKeyString() : null;
                // Paper end
        """);
        source.insert("before Entity/a(double[])", """
            protected NBTTagList createList(double... adouble) { return a(adouble); } // Paper - OBFHELPER
        """);
        source.insert("before Entity/a(ItemStack, float)", """
            @Nullable public final EntityItem dropItem(ItemStack itemstack, float offset) { return this.a(itemstack, offset); } // Paper - OBFHELPER
        """);
        source.insert("before Entity/a(ItemStack, float)/plus", """
                    // CraftBukkit start - Capture drops for death event
                    if (this instanceof EntityLiving && !((EntityLiving) this).forceDrops) {
                        ((EntityLiving) this).drops.add(org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitCopy(itemstack));
                        return null;
                    }
                    // CraftBukkit end
        """);
        source.insert("after Entity/a(ItemStack, float)/call n", """
                    // CraftBukkit start
                    EntityDropItemEvent event = new EntityDropItemEvent(this.getBukkitEntity(), (org.bukkit.entity.Item) entityitem.getBukkitEntity());
                    Bukkit.getPluginManager().callEvent(event);
                    if (event.isCancelled()) {
                        return null;
                    }
                    // CraftBukkit end
        """);
        source.replace("Entity/a(Entity, boolean)/call addPassenger", """
                    if (!this.vehicle.addPassenger(this)) this.vehicle = null; // CraftBukkit
        """);
        source.replace("before Entity/stopRiding()", "head Entity/stopRiding()", """
            // Paper start
            public void stopRiding() { stopRiding(false); }
            public void stopRiding(boolean suppressCancellation) {
            // Paper end
        """);
        source.replace("after Entity/stopRiding()/assignment", "after Entity/stopRiding()/call removePassenger", """
                    if (!entity.removePassenger(this, suppressCancellation)) this.vehicle = entity; // CraftBukkit // Paper
        """);
        source.replace("before Entity/addPassenger(Entity)", "head Entity/addPassenger(Entity)", """
            protected boolean addPassenger(Entity entity) { // CraftBukkit
                if (entity == this) throw new IllegalArgumentException("Entities cannot become a passenger of themselves"); // Paper - issue 572
        """);
        source.insert("before Entity/addPassenger(Entity)/call bO", """
                    // CraftBukkit start
                    com.google.common.base.Preconditions.checkState(!entity.passengers.contains(this), "Circular entity riding! %s %s", this, entity);

                    CraftEntity craft = (CraftEntity) entity.getBukkitEntity().getVehicle();
                    Entity orig = craft == null ? null : craft.getHandle();
                    if (getBukkitEntity() instanceof Vehicle && entity.getBukkitEntity() instanceof LivingEntity && entity.world.isChunkLoaded((int) entity.locX >> 4, (int) entity.locZ >> 4, false)) { // Boolean not used
                        VehicleEnterEvent event = new VehicleEnterEvent(
                                (Vehicle) getBukkitEntity(),
                                 entity.getBukkitEntity()
                        );
                        Bukkit.getPluginManager().callEvent(event);
                        CraftEntity craftn = (CraftEntity) entity.getBukkitEntity().getVehicle();
                        Entity n = craftn == null ? null : craftn.getHandle();
                        if (event.isCancelled() || n != orig) {
                            return false;
                        }
                    }
                    // CraftBukkit end
                    // Spigot start
                    org.spigotmc.event.entity.EntityMountEvent event = new org.spigotmc.event.entity.EntityMountEvent(entity.getBukkitEntity(), this.getBukkitEntity());
                    Bukkit.getPluginManager().callEvent(event);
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
                        Bukkit.getPluginManager().callEvent(event);
                        CraftEntity craftn = (CraftEntity) entity.getBukkitEntity().getVehicle();
                        Entity n = craftn == null ? null : craftn.getHandle();
                        if (event.isCancelled() || n != orig) {
                            return false;
                        }
                    }
                    // CraftBukkit end
                    // Spigot start
                    org.spigotmc.event.entity.EntityDismountEvent event = new org.spigotmc.event.entity.EntityDismountEvent(entity.getBukkitEntity(), this.getBukkitEntity(), !suppressCancellation); // Paper
                    Bukkit.getPluginManager().callEvent(event);
                    if (event.isCancelled()) {
                        return false;
                    }
                    // Spigot end
        """);
        source.insert("tail Entity/removePassenger(Entity)", """
                return true; // CraftBukkit
        """);
        source.insert("before Entity/aM()", """
            public float getCollisionBorderSize() { return aM(); } // Paper - OBFHELPER
        """);
        source.insert("before Entity/aN()", """
            public Vec3D getLookVec() { return aN(); } // Paper - OBFHELPER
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
        source.replace("before Entity/bf()", "head Entity/bf()", """
            public int getMaxAirTicks() { return bf(); } public int bf() { // Paper - OBF HELPER
        """);
        source.replace("head Entity/setAirTicks(int)", "tail Entity/setAirTicks(int)", """
                // CraftBukkit start
                EntityAirChangeEvent event = new EntityAirChangeEvent(this.getBukkitEntity(), i);
                event.getEntity().getServer().getPluginManager().callEvent(event);
                if (event.isCancelled()) {
                    return;
                }
                this.datawatcher.set(Entity.aD, event.getAmount());
                // CraftBukkit end
        """);
        source.insert("before Entity/onLightningStrike(EntityLightning)/if", """
                // CraftBukkit start
                final org.bukkit.entity.Entity thisBukkitEntity = this.getBukkitEntity();
                final org.bukkit.entity.Entity stormBukkitEntity = entitylightning.getBukkitEntity();
                final PluginManager pluginManager = Bukkit.getPluginManager();
                // CraftBukkit end

        """);
        source.replace("after Entity/onLightningStrike(EntityLightning)/equal_to", "after Entity/onLightningStrike(EntityLightning)/call setOnFire", """
                    // CraftBukkit start - Call a combust event when lightning strikes
                    EntityCombustByEntityEvent entityCombustEvent = new EntityCombustByEntityEvent(stormBukkitEntity, thisBukkitEntity, 8);
                    pluginManager.callEvent(entityCombustEvent);
                    if (!entityCombustEvent.isCancelled()) {
                        this.setOnFire(entityCombustEvent.getDuration(), false);
                    }
                    // CraftBukkit end
        """);
        source.replace("before Entity/onLightningStrike(EntityLightning)/float_literal", "tail Entity/onLightningStrike(EntityLightning)", """
                // CraftBukkit start
                if (thisBukkitEntity instanceof Hanging) {
                    HangingBreakByEntityEvent hangingEvent = new HangingBreakByEntityEvent((Hanging) thisBukkitEntity, stormBukkitEntity);
                    pluginManager.callEvent(hangingEvent);

                    if (hangingEvent.isCancelled()) {
                        return;
                    }
                }

                if (this.fireProof) {
                    return;
                }
                CraftEventFactory.entityDamage = entitylightning;
                if (!this.damageEntity(DamageSource.LIGHTNING, 5.0F)) {
                    CraftEventFactory.entityDamage = null;
                    return;
                }
                // CraftBukkit end
        """);
        source.insert("tail Entity/b(EntityLiving)", """
            public void onKill(EntityLiving entityLiving) { this.b(entityLiving); } // Paper - OBFHELPER
        """);
        source.replace("head Entity/toString()", "tail Entity/toString()", """
                return String.format(Locale.ROOT, "%s[\\'%s\\'/%d, uuid=\\'%s\\', l=\\'%s\\', x=%.2f, y=%.2f, z=%.2f, cx=%d, cz=%d, tl=%d, v=%b, d=%b]", new Object[] { this.getClass().getSimpleName(), this.getDisplayName().getText(), Integer.valueOf(this.id), this.uniqueID.toString(), this.world == null ? "~NULL~" : this.world.getWorldData().getName(), Double.valueOf(this.locX), Double.valueOf(this.locY), Double.valueOf(this.locZ), getChunkX(), getChunkZ(), this.ticksLived, this.valid, this.dead}); // Paper - add more information
        """);
        source.replace("after Entity/a(DimensionManager)/call bK", "after Entity/a(DimensionManager)/worldserver1", """
                    // CraftBukkit start - Move logic into new function "teleportTo(Location,boolean)"
                    // DimensionManager dimensionmanager1 = this.dimension;
                    // WorldServer worldserver = minecraftserver.getWorldServer(dimensionmanager1);
                    // WorldServer worldserver1 = minecraftserver.getWorldServer(dimensionmanager);
                    WorldServer exitWorld = null;
                    if (this.dimension.getDimensionID() < CraftWorld.CUSTOM_DIMENSION_OFFSET) { // Plugins must specify exit from custom Bukkit worlds
                        exitWorld = minecraftserver.getWorldServer(dimensionmanager);
                    }

                    BlockPosition blockposition = null; // PAIL: CHECK
                    Location enter = this.getBukkitEntity().getLocation();
                    Location exit;
                    if (exitWorld != null) {
                        if (blockposition != null) {
                            exit = new Location(exitWorld.getWorld(), blockposition.getX(), blockposition.getY(), blockposition.getZ());
                        } else {
                            exit = minecraftserver.getPlayerList().calculateTarget(enter, exitWorld);
                        }
                    }
                    else {
                        exit = null;
                    }
                    boolean useTravelAgent = exitWorld != null && !(this.dimension == DimensionManager.THE_END && exitWorld.dimension == DimensionManager.THE_END); // don't use agent for custom worlds or return from THE_END

                    TravelAgent agent = exit != null ? (TravelAgent) ((CraftWorld) exit.getWorld()).getHandle().getTravelAgent() : org.bukkit.craftbukkit.CraftTravelAgent.DEFAULT; // return arbitrary TA to compensate for implementation dependent plugins
                    boolean oldCanCreate = agent.getCanCreatePortal();
                    agent.setCanCreatePortal(false); // General entities cannot create portals

                    EntityPortalEvent event = new EntityPortalEvent(this.getBukkitEntity(), enter, exit, agent);
                    event.useTravelAgent(useTravelAgent);
                    event.getEntity().getServer().getPluginManager().callEvent(event);
                    if (event.isCancelled() || event.getTo() == null || event.getTo().getWorld() == null || !this.isAlive()) {
                        agent.setCanCreatePortal(oldCanCreate);
                        return null;
                    }
                    exit = event.useTravelAgent() ? event.getPortalTravelAgent().findOrCreate(event.getTo()) : event.getTo();
                    agent.setCanCreatePortal(oldCanCreate);

                    // Need to make sure the profiler state is reset afterwards (but we still want to time the call)
                    Entity entity = this.teleportTo(exit, true);
                    this.world.methodProfiler.exit();
                    return entity;
                } else {
                    return null;
                }
            }

            public Entity teleportTo(Location exit, boolean portal) {
                if (!this.dead) { // Paper
                    WorldServer worldserver = ((CraftWorld) getBukkitEntity().getLocation().getWorld()).getHandle();
                    WorldServer worldserver1 = ((CraftWorld) exit.getWorld()).getHandle();
                    DimensionManager dimensionmanager = worldserver1.dimension;
                    // CraftBukkit end
        """);
        source.insert("before Entity/a(DimensionManager)/if [2/7]", """
                    /* CraftBukkit start - TODO: Check if we need this
        """);
        source.insert("after Entity/a(DimensionManager)/if [2/6]", """
                    // CraftBukkit end */
        """);
        source.replace("Entity/a(DimensionManager)/call kill", """
                    this.world.removeEntity(this); // Paper - Fully remove entity, can't have dupes in the UUID map
        """);
        source.insert("before Entity/a(DimensionManager)/blockposition", """
                    /* CraftBukkit start - Handled in calculateTarget
        """);
        source.replace("before Entity/a(DimensionManager)/boolean_literal [2/5]", "before Entity/a(DimensionManager)/call exitEnter", """
                    // CraftBukkit end */
                    // CraftBukkit start - Ensure chunks are loaded in case TravelAgent is not used which would initially cause chunks to load during find/create
                    // minecraftserver.getPlayerList().changeWorld(this, j, worldserver, worldserver1);
                    worldserver1.getMinecraftServer().getPlayerList().repositionEntity(this, exit, portal);
                    // worldserver.entityJoinedWorld(this, false); // Handled in repositionEntity
                    // CraftBukkit end
        """);
        source.insert("after Entity/a(DimensionManager)/call v", """
                        /* CraftBukkit start - We need to do this...
        """);
        source.insert("after Entity/a(DimensionManager)/if [6/6]", """
                        // CraftBukkit end */
        """);
        source.insert("tail Entity/a(DimensionManager)/block [8/11]", """
                        // CraftBukkit start - Forward the CraftEntity to the new entity
                        this.getBukkitEntity().setHandle(entity);
                        entity.bukkitEntity = this.getBukkitEntity();

                        if (this instanceof EntityInsentient) {
                            ((EntityInsentient)this).unleash(true, false); // Unleash to prevent duping of leads.
                        }
                        // CraftBukkit end
        """);
        source.replace("after Entity/a(DimensionManager)/call p [2/2]", "before Entity/a(DimensionManager)/return [1/2]", """
                    // this.world.methodProfiler.exit(); // CraftBukkit: Moved up to keep balanced
        """);
        source.insert("before Entity/a(UUID)", """
            public void setUUID(UUID uuid) { a(uuid); } // Paper - OBFHELPER
        """);
        source.insert("head Entity/bw()", """
                return this.pushedByWater();
            }

            public boolean pushedByWater() {
                // Paper end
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
        source.insert("before Entity/bV()", """
            public SoundCategory getDeathSoundCategory() { return bV();} // Paper - OBFHELPER
        """);
    }
}
