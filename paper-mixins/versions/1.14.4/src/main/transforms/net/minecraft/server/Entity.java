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
        import org.bukkit.entity.Pose;
        import org.bukkit.event.entity.EntityAirChangeEvent;
        import org.bukkit.event.entity.EntityCombustEvent;
        import org.bukkit.event.entity.EntityDropItemEvent;
        import org.bukkit.event.entity.EntityPortalEvent;
        import org.bukkit.event.entity.EntityPoseChangeEvent;
        import org.bukkit.event.player.PlayerTeleportEvent;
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
            private CraftEntity bukkitEntity;

            PlayerChunkMap.EntityTracker tracker; // Paper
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
        source.replace("after Entity/LOGGER", "before Entity/c", """
            private static final AtomicInteger entityCount = new AtomicInteger(1); // paper - start entity count from 1
        """);
        source.replace("after Entity/id", "after Entity/i", """
            public boolean i; public final boolean blocksEntitySpawning() { return this.i; } // Paper - OBFHELPER
        """);
        source.insert("after Entity/F", """
            public boolean shouldBeRemoved; // Paper
        """);
        source.replace("after Entity/POSE", "before Entity/af", """
            public boolean inChunk; public boolean isAddedToChunk() { return inChunk; } // Paper - OBFHELPER
            public int chunkX; public int getChunkX() { return chunkX; } // Paper - OBFHELPER
            public int chunkY; public int getChunkY() { return chunkY; } // Paper - OBFHELPER
            public int chunkZ; public int getChunkZ() { return chunkZ; } // Paper - OBFHELPER
        """);
        source.replace("Entity/ai", """
            protected boolean ai; public final boolean inPortal() { return this.ai; } // Paper - OBFHELPER
        """);
        source.insert("after Entity/headHeight", """
            // CraftBukkit start
            public boolean persist = true;
            public boolean valid;
            public org.bukkit.projectiles.ProjectileSource projectileSource; // For projectiles only
            public boolean forceExplosionKnockback; // SPIGOT-949
            public Timing tickTimer = MinecraftTimings.getEntityTimings(this); // Paper
            public Location origin; // Paper
            // Spigot start
            public final org.spigotmc.ActivationRange.ActivationType activationType = org.spigotmc.ActivationRange.initializeEntityActivationType(this);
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

            public boolean isChunkLoaded() {
                return world.getChunkIfLoadedImmediately((int) Math.floor(this.locX) >> 4, (int) Math.floor(this.locZ) >> 4) != null; // Paper
            }
            // CraftBukkit end
        """);
        source.replace("Entity/<init>(EntityTypes<?>, World)/new Random", """
                this.random = SHARED_RANDOM; // Paper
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
        source.insert("before Entity/<init>(EntityTypes<?>, World)/call getHeadHeight", """
                this.datawatcher.registrationLocked = true; // Spigot
        """);
        source.insert("head Entity/setPose(EntityPose)", """
                // CraftBukkit start
                if (entitypose == this.getPose()) {
                    return;
                }
                this.world.getServer().getPluginManager().callEvent(new EntityPoseChangeEvent(this.getBukkitEntity(), Pose.values()[entitypose.ordinal()]));
                // CraftBukkit end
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
                if (valid) ((WorldServer) world).chunkCheck(this); // CraftBukkit
        """);
        source.insert("after Entity/tick()", """

            // CraftBukkit start
            public void postTick() {
                // No clean way to break out of ticking once the entity has been copied to a new world, so instead we move the portalling later in the tick cycle
                if (!(this instanceof EntityPlayer)) {
                    this.doPortalTick();
                }
            }
            // CraftBukkit end
        """);
        source.replace("before Entity/entityBaseTick()/call doPortalTick", "before Entity/entityBaseTick()/call aA", """
                if (this instanceof EntityPlayer) this.doPortalTick(); // CraftBukkit - // Moved up to postTick
        """);
        source.insert("before Entity/entityBaseTick()/unary_minus", """
                // Paper start - Configurable nether ceiling damage
                // Extracted to own function
                /*
        """);
        source.insert("after Entity/entityBaseTick()/if [8/9]", """
                */
                this.performVoidDamage();
                // Paper end
        """);
        source.insert("after Entity/entityBaseTick()", """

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
        source.insert("before Entity/af()", """
            protected final void doVoidDamage() { this.af(); } // Paper - OBFHELPER
        """);
        source.insert("before Entity/move(EnumMoveType, Vec3D)/call isSneaking", """
                    // CraftBukkit start
                    if (positionChanged && getBukkitEntity() instanceof Vehicle) {
                        Vehicle vehicle = (Vehicle) this.getBukkitEntity();
                        org.bukkit.block.Block bl = this.world.getWorld().getBlockAt(MathHelper.floor(this.locX), MathHelper.floor(this.locY), MathHelper.floor(this.locZ));

                        if (vec3d1.x > vec3d.x) {
                            bl = bl.getRelative(BlockFace.EAST);
                        } else if (vec3d.x < vec3d.x) {
                            bl = bl.getRelative(BlockFace.WEST);
                        } else if (vec3d1.z > vec3d.z) {
                            bl = bl.getRelative(BlockFace.SOUTH);
                        } else if (vec3d1.z < vec3d.z) {
                            bl = bl.getRelative(BlockFace.NORTH);
                        }

                        if (bl.getType() != org.bukkit.Material.AIR) {
                            VehicleBlockCollisionEvent event = new VehicleBlockCollisionEvent(vehicle, bl);
                            world.getServer().getPluginManager().callEvent(event);
                        }
                    }
                    // CraftBukkit end

        """);
        source.replace("Entity/move(EnumMoveType, Vec3D)/call setOnFire", """
                                // CraftBukkit start
                                EntityCombustEvent event = new org.bukkit.event.entity.EntityCombustByBlockEvent(null, getBukkitEntity(), 8);
                                world.getServer().getPluginManager().callEvent(event);

                                if (!event.isCancelled()) {
                                    this.setOnFire(event.getDuration(), false);
                                }
                                // CraftBukkit end
        """);
        source.insert("tail Entity/recalcPosition()", """
                if (valid) ((WorldServer) world).chunkCheck(this); // CraftBukkit
        """);
        source.replace("before Entity/burn(int)", "head Entity/burn(int)", """
            protected void burn(float i) { // CraftBukkit - int -> float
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
        source.insert("before Entity/j(float)", """
            public final Vec3D getEyePosition(float partialTicks) { return j(partialTicks); } // Paper - OBFHELPER
        """);
        source.insert("before Entity/a(Entity, int, DamageSource)", """
            public void runKillTrigger(Entity entity, int kills, DamageSource damageSource) { this.a(entity, kills, damageSource); } // Paper - OBFHELPER
        """);
        source.replace("before Entity/c(NBTTagCompound)/if", "after Entity/c(NBTTagCompound)/not_equal_to", """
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
        source.replace("Entity/save(NBTTagCompound)/call getDimensionID", """
                    nbttagcompound.setInt("Dimension", this.dimension.getType().getDimensionID()); // CraftBukkit - preserve Vanilla compat
        """);
        source.insert("after Entity/save(NBTTagCompound)/call getUniqueID", """
                    // CraftBukkit start
                    // PAIL: Check above UUID reads 1.8 properly, ie: UUIDMost / UUIDLeast
                    nbttagcompound.setLong("WorldUUIDLeast", ((WorldServer) this.world).getDataManager().getUUID().getLeastSignificantBits());
                    nbttagcompound.setLong("WorldUUIDMost", ((WorldServer) this.world).getDataManager().getUUID().getMostSignificantBits());
                    nbttagcompound.setInt("Bukkit.updateLevel", CURRENT_LEVEL);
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
        source.replace("after Entity/f(NBTTagCompound)/call hasKey", "after Entity/f(NBTTagCompound)/access dimension", """
                        // this.dimension = DimensionManager.a(nbttagcompound.getInt("Dimension")); // CraftBukkit - redundant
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
                            entityinsentient.persistent = !entityinsentient.isTypeNotPersistent(0);
                        }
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

                        spawnIn(bworld == null ? null : ((CraftWorld) bworld).getHandle());
                    }
                    this.getBukkitEntity().readBukkitValues(nbttagcompound);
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
        source.replace("before Entity/getSaveID()/return", "tail Entity/getSaveID()", """
                return entitytypes != null && entitytypes.isPersistable() ? getMinecraftKeyString() : null;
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
        source.insert("before Entity/a(ItemStack, float)/call addEntity", """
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
        source.insert("before Entity/aS()", """
            public final float getCollisionBorderSize() { return aS(); } // Paper - OBFHELPER
        """);
        source.replace("before Entity/doPortalTick()/conditional_and", "before Entity/doPortalTick()/call enter", """
                        if ((true || this.world.getMinecraftServer().getAllowNether()) && !this.isPassenger() && this.aj++ >= i) { // CraftBukkit
        """);
        source.replace("after Entity/doPortalTick()/call aX", "after Entity/doPortalTick()/call a", """
                            // CraftBukkit start
                            if (this instanceof EntityPlayer) {
                                ((EntityPlayer) this).a(this.world.worldProvider.getDimensionManager().getType() == DimensionManager.NETHER ? DimensionManager.OVERWORLD : DimensionManager.NETHER, PlayerTeleportEvent.TeleportCause.NETHER_PORTAL);
                            } else {
                                this.a(this.world.worldProvider.getDimensionManager().getType() == DimensionManager.NETHER ? DimensionManager.OVERWORLD : DimensionManager.NETHER);
                            }
                            // CraftBukkit end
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
        source.insert("before Entity/bp()", """
            public int getMaxAirTicks() { return bp(); } // Paper - OBFHELPER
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
        source.insert("tail Entity/b(EntityLiving)", """
            public void onKill(EntityLiving entityLiving) { this.b(entityLiving); } // Paper - OBFHELPER
        """);
        source.replace("head Entity/toString()", "tail Entity/toString()", """
                return String.format(Locale.ROOT, "%s[\\'%s\\'/%d, uuid=\\'%s\\', l=\\'%s\\', x=%.2f, y=%.2f, z=%.2f, cx=%d, cz=%d, tl=%d, v=%b, d=%b]", new Object[] { this.getClass().getSimpleName(), this.getDisplayName().getText(), Integer.valueOf(this.id), this.uniqueID.toString(), this.world == null ? "~NULL~" : this.world.getWorldData().getName(), Double.valueOf(this.locX), Double.valueOf(this.locY), Double.valueOf(this.locZ), getChunkX(), getChunkZ(), this.ticksLived, this.valid, this.dead}); // Paper - add more information
        """);
        source.insert("after Entity/a(DimensionManager)/modifiers", """
                // CraftBukkit start
                return teleportTo(dimensionmanager, null);
            }

            @Nullable
            public Entity teleportTo(DimensionManager dimensionmanager, BlockPosition location) {
                // CraftBukkit end
        """);
        source.insert("after Entity/a(DimensionManager)/worldserver1", """
                    // CraftBukkit start
                    if (worldserver1 == null){
                        return null;
                    }
        """);
        source.replace("before Entity/a(DimensionManager)/assignment [1/10]", "after Entity/a(DimensionManager)/call decouple", """
                    // this.dimension = dimensionmanager;
                    // this.decouple();
                    // CraftBukkit end
        """);
        source.replace("after Entity/a(DimensionManager)/f", "after Entity/a(DimensionManager)/blockposition", """
                    BlockPosition blockposition = location; // CraftBukkit
        """);
        source.replace("before Entity/a(DimensionManager)/if [2/7]", "before Entity/a(DimensionManager)/call getSpawn", """
                if (blockposition == null) { // CraftBukkit
                    if (dimensionmanager1.getType() == DimensionManager.THE_END && dimensionmanager == DimensionManager.OVERWORLD) { // CraftBukkit
                        // Paper start - Ensure spawn chunk is always loaded before calculating Y coordinate
                        if (!worldserver1.isLoaded(worldserver1.getSpawn())) {
                            worldserver1.getChunkAtWorldCoords(worldserver1.getSpawn());
                        }
                        // Paper end
        """);
        source.replace("after Entity/a(DimensionManager)/call getSpawn", "before Entity/a(DimensionManager)/call getDimensionSpawn", """
                    } else if (dimensionmanager.getType() == DimensionManager.THE_END) { // CraftBukkit
        """);
        source.replace("before Entity/a(DimensionManager)/if [4/7]", "head Entity/a(DimensionManager)/block [6/10]", """
                        if (dimensionmanager1.getType() == DimensionManager.OVERWORLD && dimensionmanager.getType() == DimensionManager.NETHER) { // CraftBukkit
        """);
        source.replace("before Entity/a(DimensionManager)/if [5/7]", "head Entity/a(DimensionManager)/block [7/10]", """
                        } else if (dimensionmanager1.getType() == DimensionManager.NETHER && dimensionmanager.getType() == DimensionManager.OVERWORLD) { // CraftBukkit
        """);
        source.insert("after Entity/a(DimensionManager)/if [2/5]", """
                } // CraftBukkit

                    // CraftBukkit start
                    // SPIGOT-5136 - don't fire event for CraftEntity.teleport
                    if (location == null) {
                        Location enter = this.getBukkitEntity().getLocation();
                        Location exit = new Location(worldserver1.getWorld(), blockposition.getX(), blockposition.getY(), blockposition.getZ());

                        EntityPortalEvent event = new EntityPortalEvent(this.getBukkitEntity(), enter, exit);
                        event.getEntity().getServer().getPluginManager().callEvent(event);
                        if (event.isCancelled() || event.getTo() == null || event.getTo().getWorld() == null || !this.isAlive()) {
                            return null;
                        }

                        exit = event.getTo();
                        worldserver1 = ((CraftWorld) exit.getWorld()).getHandle();
                        blockposition = new BlockPosition(exit.getX(), exit.getY(), exit.getZ());
                    }

                    this.dimension = dimensionmanager;
                    this.decouple();
                    // CraftBukkit end
        """);
        source.insert("after Entity/a(DimensionManager)/call addEntityTeleport", """
                        // CraftBukkit start - Forward the CraftEntity to the new entity
                        this.getBukkitEntity().setHandle(entity);
                        entity.bukkitEntity = this.getBukkitEntity();

                        if (this instanceof EntityInsentient) {
                            ((EntityInsentient)this).unleash(true, false); // Unleash to prevent duping of leads.
                        }
                        // CraftBukkit end
        """);
        source.insert("before Entity/a(UUID)", """
            public void setUUID(UUID uuid) { a(uuid); } // Paper - OBFHELPER
        """);
        source.insert("head Entity/bE()", """
                // Paper start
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
    }
}
