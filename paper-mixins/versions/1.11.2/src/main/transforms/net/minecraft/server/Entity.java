package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Entity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before Entity", """
        // CraftBukkit start
        import org.bukkit.Bukkit;
        import org.bukkit.Location;
        import org.bukkit.Server;
        import org.bukkit.TravelAgent;
        import org.bukkit.block.BlockFace;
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
        import org.bukkit.event.entity.EntityPortalEvent;
        import org.bukkit.plugin.PluginManager;
        // CraftBukkit end

        """);
        source.insert("head Entity", """

            // CraftBukkit start
            private static final int CURRENT_LEVEL = 2;
            public static Random SHARED_RANDOM = new Random(); // Paper
            static boolean isLevelAtLeast(NBTTagCompound tag, int level) {
                return tag.hasKey("Bukkit.updateLevel") && tag.getInt("Bukkit.updateLevel") >= level;
            }

            protected CraftEntity bukkitEntity;

            EntityTrackerEntry tracker; // Paper
            public CraftEntity getBukkitEntity() {
                if (bukkitEntity == null) {
                    bukkitEntity = CraftEntity.getEntity(world.getServer(), this);
                }
                return bukkitEntity;
            }
            // CraftBukikt end
        """);
        source.replace("after Entity/id", "after Entity/i", """
            public boolean i; public boolean blocksEntitySpawning() { return i; } // Paper - OBFHELPER
        """);
        source.replace("after Entity/j", "after Entity/au", """
            private Entity au;public void setVehicle(Entity entity) { this.au = entity; } // Paper // OBFHELPER
        """);
        source.insert("after Entity/locZ", """
            // Paper start - getters to implement HopperPusher
            public double getX() {
                return locX;
            }

            public double getY() {
                return locY;
            }

            public double getZ() {
                return locZ;
            }
            // Paper end
        """);
        source.replace("Entity/inWater", """
            public boolean inWater; // Spigot - protected -> public // PAIL
        """);
        source.replace("after Entity/aD", "after Entity/ad", """
            public boolean aa; public boolean isAddedToChunk() { return aa; } // Paper - OBFHELPER
            public int ab; public int getChunkX() { return ab; } // Paper - OBFHELPER
            public int ac; public int getChunkY() { return ac; } // Paper - OBFHELPER
            public int ad; public int getChunkZ() { return ad; } // Paper - OBFHELPER
        """);
        source.replace("Entity/ak", """
            protected boolean ak; public boolean inPortal() { return ak; } // Paper - OBFHELPER
        """);
        source.insert("after Entity/aJ", """
            public boolean valid; // CraftBukkit
            public org.bukkit.projectiles.ProjectileSource projectileSource; // CraftBukkit - For projectiles only
            public boolean forceExplosionKnockback; // CraftBukkit - SPIGOT-949
            public Timing tickTimer = MinecraftTimings.getEntityTimings(this); // Paper
            public Location origin; // Paper
            // Spigot start
            public final byte activationType = org.spigotmc.ActivationRange.initializeEntityActivationType(this);
            public final boolean defaultActivationState;
            public long activatedTick = Integer.MIN_VALUE;
            public boolean fromMobSpawner;
            protected int numCollisions = 0; // Paper
            public void inactiveTick() { }
            // Spigot end
        """);
        source.replace("Entity/<init>(World)/new Random", """
                this.random = SHARED_RANDOM; // Paper
        """);
        source.insert("after Entity/<init>(World)/call getDimensionID", """
                    // Spigot start
                    this.defaultActivationState = org.spigotmc.ActivationRange.initializeEntityActivationState(this, world.spigotConfig);
                } else {
                    this.defaultActivationState = false;
        """);
        source.insert("after Entity/<init>(World)/if", """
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
                        ((CraftPlayer) this.getBukkitEntity()).kickPlayer("Infinite yaw (Hacking?)"); //Spigot "Nope" -> Descriptive reason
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
                        ((CraftPlayer) this.getBukkitEntity()).kickPlayer("Infinite pitch (Hacking?)"); //Spigot "Nope" -> Descriptive reason
                    }
                    f1 = 0;
                }
                // CraftBukkit end

        """);
        source.replace("before Entity/U()", "before Entity/U()/instance_of", """
            // CraftBukkit start
            public void postTick() {
                // No clean way to break out of ticking once the entity has been copied to a new world, so instead we move the portalling later in the tick cycle
        """);
        source.replace("Entity/U()/call getAllowNether", """
                        if (true || minecraftserver.getAllowNether()) { // CraftBukkit
        """);
        source.insert("after Entity/U()/if [3/17]", """
            }
            // CraftBukkit end

            public void U() {
                this.world.methodProfiler.a("entityBaseTick");
                if (this.isPassenger() && this.bB().dead) {
                    this.stopRiding();
                }

                if (this.j > 0) {
                    --this.j;
                }

                this.I = this.J;
                this.lastX = this.locX;
                this.lastY = this.locY;
                this.lastZ = this.locZ;
                this.lastPitch = this.pitch;
                this.lastYaw = this.yaw;
                // Moved up to postTick
                /*
                if (!this.world.isClientSide && this.world instanceof WorldServer) {
                    this.world.methodProfiler.a("portal");
                    if (this.ak) {
                        MinecraftServer minecraftserver = this.world.getMinecraftServer();

                        if (true || minecraftserver.getAllowNether()) { // CraftBukkit
                            if (!this.isPassenger()) {
                                int i = this.V();

                                if (this.al++ >= i) {
                                    this.al = i;
                                    this.portalCooldown = this.aE();
                                    byte b0;

                                    if (this.world.worldProvider.getDimensionManager().getDimensionID() == -1) {
                                        b0 = 0;
                                    } else {
                                        b0 = -1;
                                    }

                                    this.c(b0);
                                }
                            }

                            this.ak = false;
                        }
                    } else {
                        if (this.al > 0) {
                            this.al -= 4;
                        }

                        if (this.al < 0) {
                            this.al = 0;
                        }
                    }

                    this.H();
                    this.world.methodProfiler.b();
                }
                */
        """);
        source.insert("before Entity/U()/unary_minus", """
                // Paper start - Configurable nether ceiling damage
                // Extracted to own function
                /*
        """);
        source.insert("after Entity/U()/if [16/17]", """
                */
                this.checkAndDoHeightDamage();
                // Paper end
        """);
        source.insert("after Entity/U()", """

            // Paper start - Configurable top of nether void damage
            private boolean paperNetherCheck() {
                return this.world.paperConfig.netherVoidTopDamage && this.world.getWorld().getEnvironment() == org.bukkit.World.Environment.NETHER && this.locY >= 128.0D;
            }

            protected void checkAndDoHeightDamage() {
                if (this.locY < -64.0D || paperNetherCheck()) {
                    this.kill();
                }
            }
            // Paper end
        """);
        source.insert("before Entity/burnFromLava()/int_literal", """

                    // CraftBukkit start - Fallen in lava TODO: this event spams!
                    if (this instanceof EntityLiving) {
                        if (fireTicks <= 0) {
                            // not on fire yet
                            // TODO: shouldn't be sending null for the block
                            org.bukkit.block.Block damager = null; // ((WorldServer) this.l).getWorld().getBlockAt(i, j, k);
                            org.bukkit.entity.Entity damagee = this.getBukkitEntity();
                            EntityCombustEvent combustEvent = new org.bukkit.event.entity.EntityCombustByBlockEvent(damager, damagee, 15);
                            this.world.getServer().getPluginManager().callEvent(combustEvent);

                            if (!combustEvent.isCancelled()) {
                                this.setOnFire(combustEvent.getDuration());
                            }
                        } else {
                            // This will be called every single tick the entity is in lava, so don't throw an event
                            this.setOnFire(15);
                        }
                        return;
                    }
                    // CraftBukkit end - we also don't throw an event unless the object in lava is living, to save on some event calls
        """);
        source.insert("before Entity/Y()", """
            protected final void kill() { this.Y(); } // Paper - OBFHELPER
        """);
        source.insert("before Entity/move(EnumMoveType, double, double, double)/access PISTON", """
                    // CraftBukkit start - Don't do anything if we aren't moving
                    // We need to do this regardless of whether or not we are moving thanks to portals
                    try {
                        this.checkBlockCollisions();
                    } catch (Throwable throwable) {
                        CrashReport crashreport = CrashReport.a(throwable, "Checking entity block collision");
                        CrashReportSystemDetails crashreportsystemdetails = crashreport.a("Entity being checked for collision");

                        this.appendEntityCrashDetails(crashreportsystemdetails);
                        throw new ReportedException(crashreport);
                    }
                    // Check if we're moving
                    if (d0 == 0 && d1 == 0 && d2 == 0 && this.isVehicle() && this.isPassenger()) {
                        return;
                    }
                    // CraftBukkit end
        """);
        source.replace("Entity/move(EnumMoveType, double, double, double)/flag", """
                    boolean flag = this.onGround || d1 != d8 && d1 < 0.0D; // CraftBukkit - decompile error
        """);
        source.replace("after Entity/move(EnumMoveType, double, double, double)/assignment [59/75]", "after Entity/move(EnumMoveType, double, double, double)/assignment [60/75]", """
                    this.B = d1 != d8; // CraftBukkit - decompile error
        """);
        source.insert("before Entity/move(EnumMoveType, double, double, double)/call isPassenger", """
                    // CraftBukkit start
                    if (positionChanged && getBukkitEntity() instanceof Vehicle) {
                        Vehicle vehicle = (Vehicle) this.getBukkitEntity();
                        org.bukkit.block.Block bl = this.world.getWorld().getBlockAt(MathHelper.floor(this.locX), MathHelper.floor(this.locY), MathHelper.floor(this.locZ));

                        if (d6 > d0) {
                            bl = bl.getRelative(BlockFace.EAST);
                        } else if (d6 < d0) {
                            bl = bl.getRelative(BlockFace.WEST);
                        } else if (d8 > d2) {
                            bl = bl.getRelative(BlockFace.SOUTH);
                        } else if (d8 < d2) {
                            bl = bl.getRelative(BlockFace.NORTH);
                        }

                        if (bl.getType() != org.bukkit.Material.AIR) {
                            VehicleBlockCollisionEvent event = new VehicleBlockCollisionEvent(vehicle, bl);
                            world.getServer().getPluginManager().callEvent(event);
                        }
                    }
                    // CraftBukkit end

        """);
        source.insert("before Entity/move(EnumMoveType, double, double, double)/try", """
                    // CraftBukkit start - Move to the top of the method
                    /*
        """);
        source.insert("after Entity/move(EnumMoveType, double, double, double)/try", """
                    */
                    // CraftBukkit end
        """);
        source.replace("Entity/move(EnumMoveType, double, double, double)/call setOnFire", """
                                // CraftBukkit start
                                EntityCombustEvent event = new org.bukkit.event.entity.EntityCombustByBlockEvent(null, getBukkitEntity(), 8);
                                world.getServer().getPluginManager().callEvent(event);

                                if (!event.isCancelled()) {
                                    this.setOnFire(event.getDuration());
                                }
                                // CraftBukkit end
        """);
        source.replace("before Entity/burn(int)", "head Entity/burn(int)", """
            protected void burn(float i) { // CraftBukkit - int -> float
        """);
        source.insert("head Entity/ak()", """
                // Paper start - OBFHELPER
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
        source.insert("head Entity/e(double, double, double)", """
                // Paper start - OBFHELPER
                return this.getDistance(d0, d1, d2);
            }

            public double getDistance(double d0, double d1, double d2) {
                // Paper end
        """);
        source.insert("head Entity/f(double, double, double)", """
                // Paper start - OBFHELPER
                this.addVelocity(d0, d1, d2);
            }

            public void addVelocity(double d0, double d1, double d2) {
        """);
        source.insert("after Entity/e(NBTTagCompound)/access motX", """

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
        source.insert("after Entity/e(NBTTagCompound)/call getUniqueID", """
                    // CraftBukkit start
                    // PAIL: Check above UUID reads 1.8 properly, ie: UUIDMost / UUIDLeast
                    nbttagcompound.setLong("WorldUUIDLeast", this.world.getDataManager().getUUID().getLeastSignificantBits());
                    nbttagcompound.setLong("WorldUUIDMost", this.world.getDataManager().getUUID().getMostSignificantBits());
                    nbttagcompound.setInt("Bukkit.updateLevel", CURRENT_LEVEL);
                    nbttagcompound.setInt("Spigot.ticksLived", this.ticksLived);
                    // CraftBukkit end
        """);
        source.insert("before Entity/e(NBTTagCompound)/return", """
                    // Paper start - Save the entity's origin location
                    if (origin != null) {
                        nbttagcompound.set("Paper.Origin", this.createList(origin.getX(), origin.getY(), origin.getZ()));
                    }
                    // Paper end
        """);
        source.insert("before Entity/f(NBTTagCompound)/if [1/8]", """

                    /* CraftBukkit start - Moved section down
        """);
        source.insert("after Entity/f(NBTTagCompound)/if [3/8]", """
                    // CraftBukkit end */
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

                    // CraftBukkit start - Exempt Vehicles from notch's sanity check
                    if (!(getBukkitEntity() instanceof Vehicle)) {
                        if (Math.abs(this.motX) > 10.0D) {
                            this.motX = 0.0D;
                        }

                        if (Math.abs(this.motY) > 10.0D) {
                            this.motY = 0.0D;
                        }

                        if (Math.abs(this.motZ) > 10.0D) {
                            this.motZ = 0.0D;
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
                            EntityPlayer entityPlayer = (EntityPlayer) this;
                            bworld = ((org.bukkit.craftbukkit.CraftServer) server).getServer().getWorldServer(entityPlayer.dimension).getWorld();
                        }

                        spawnIn(bworld == null? null : ((CraftWorld) bworld).getHandle());
                    }
                    // CraftBukkit end

                    // Paper start - Restore the entity's origin location
                    NBTTagList originTag = nbttagcompound.getList("Paper.Origin", 6);
                    if (!originTag.isEmpty()) {
                        origin = new Location(world.getWorld(), originTag.e(0), originTag.e(1), originTag.e(2));
                    }
                    // Paper end

        """);
        source.insert("before Entity/a(double[])", """
            protected NBTTagList createList(double... adouble) { return a(adouble); } // Paper - OBFHELPER
        """);
        source.insert("before Entity/a(ItemStack, float)/plus", """
                    // CraftBukkit start - Capture drops for death event
                    if (this instanceof EntityLiving && !((EntityLiving) this).forceDrops) {
                        ((EntityLiving) this).drops.add(org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitCopy(itemstack));
                        return null;
                    }
                    // CraftBukkit end
        """);
        source.insert("head Entity/o(Entity)", """
                if (entity == this) throw new IllegalArgumentException("Entities cannot become a passenger of themselves"); // Paper - issue 572
        """);
        source.insert("before Entity/o(Entity)/call bw", """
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
                            return;
                        }
                    }
                    // CraftBukkit end
                    // Spigot start
                    org.spigotmc.event.entity.EntityMountEvent event = new org.spigotmc.event.entity.EntityMountEvent(entity.getBukkitEntity(), this.getBukkitEntity());
                    Bukkit.getPluginManager().callEvent(event);
                    if (event.isCancelled()) {
                        return;
                    }
                    // Spigot end
        """);
        source.insert("before Entity/p(Entity)/call remove", """
                    // CraftBukkit start
                    entity.setVehicle(this); // Paper - Set the vehicle back for the event
                    CraftEntity craft = (CraftEntity) entity.getBukkitEntity().getVehicle();
                    Entity orig = craft == null ? null : craft.getHandle();
                    if (getBukkitEntity() instanceof Vehicle && entity.getBukkitEntity() instanceof LivingEntity) {
                        VehicleExitEvent event = new VehicleExitEvent(
                                (Vehicle) getBukkitEntity(),
                                (LivingEntity) entity.getBukkitEntity()
                        );
                        Bukkit.getPluginManager().callEvent(event);
                        CraftEntity craftn = (CraftEntity) entity.getBukkitEntity().getVehicle();
                        Entity n = craftn == null ? null : craftn.getHandle();
                        if (event.isCancelled() || n != orig) {
                            return;
                        }
                    }
                    // CraftBukkit end
                    // Paper start - make EntityDismountEvent cancellable
                    if (!new org.spigotmc.event.entity.EntityDismountEvent(entity.getBukkitEntity(), this.getBukkitEntity()).callEvent()) {
                        return;
                    }
                    entity.setVehicle(null);
                    // Paper end

        """);
        source.insert("before Entity/aQ()", """
            @Nullable public ScoreboardTeamBase getTeam() { return this.aQ(); } // Paper - OBFHELPER
        """);
        source.insert("head Entity/aQ()/block", """
                if (!this.world.paperConfig.nonPlayerEntitiesOnScoreboards && !(this instanceof EntityHuman)) { return null; } // Paper
        """);
        source.replace("head Entity/setAirTicks(int)", "tail Entity/setAirTicks(int)", """
                // CraftBukkit start
                EntityAirChangeEvent event = new EntityAirChangeEvent(this.getBukkitEntity(), i);
                event.getEntity().getServer().getPluginManager().callEvent(event);
                if (event.isCancelled()) {
                    return;
                }
                this.datawatcher.set(Entity.az, Integer.valueOf(event.getAmount()));
                // CraftBukkit end
        """);
        source.replace("head Entity/onLightningStrike(EntityLightning)", "after Entity/onLightningStrike(EntityLightning)/float_literal", """
                // CraftBukkit start
                final org.bukkit.entity.Entity thisBukkitEntity = this.getBukkitEntity();
                final org.bukkit.entity.Entity stormBukkitEntity = entitylightning.getBukkitEntity();
                final PluginManager pluginManager = Bukkit.getPluginManager();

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
        source.replace("after Entity/onLightningStrike(EntityLightning)/equal_to", "after Entity/onLightningStrike(EntityLightning)/call setOnFire", """
                    // CraftBukkit start - Call a combust event when lightning strikes
                    EntityCombustByEntityEvent entityCombustEvent = new EntityCombustByEntityEvent(stormBukkitEntity, thisBukkitEntity, 8);
                    pluginManager.callEvent(entityCombustEvent);
                    if (!entityCombustEvent.isCancelled()) {
                        this.setOnFire(entityCombustEvent.getDuration());
                    }
                    // CraftBukkit end
        """);
        source.replace("before Entity/c(int)/j", "after Entity/c(int)/worldserver1", """
                    // CraftBukkit start - Move logic into new function "teleportTo(Location,boolean)"
                    // int j = this.dimension;
                    // WorldServer worldserver = minecraftserver.getWorldServer(j);
                    // WorldServer worldserver1 = minecraftserver.getWorldServer(i);
                    WorldServer exitWorld = null;
                    if (this.dimension < CraftWorld.CUSTOM_DIMENSION_OFFSET) { // Plugins must specify exit from custom Bukkit worlds
                        // Only target existing worlds (compensate for allow-nether/allow-end as false)
                        for (WorldServer world : minecraftserver.worlds) {
                            if (world.dimension == i) {
                                exitWorld = world;
                            }
                        }
                    }

                    BlockPosition blockposition = null; // PAIL: CHECK
                    Location enter = this.getBukkitEntity().getLocation();
                    Location exit;
                    if (exitWorld != null) {
                        if (blockposition != null) {
                            exit = new Location(exitWorld.getWorld(), blockposition.getX(), blockposition.getY(), blockposition.getZ());
                        } else {
                            exit = minecraftserver.getPlayerList().calculateTarget(enter, minecraftserver.getWorldServer(i));
                        }
                    }
                    else {
                        exit = null;
                    }
                    boolean useTravelAgent = exitWorld != null && !(this.dimension == 1 && exitWorld.dimension == 1); // don't use agent for custom worlds or return from THE_END

                    TravelAgent agent = exit != null ? (TravelAgent) ((CraftWorld) exit.getWorld()).getHandle().getTravelAgent() : org.bukkit.craftbukkit.CraftTravelAgent.DEFAULT; // return arbitrary TA to compensate for implementation dependent plugins
                    EntityPortalEvent event = new EntityPortalEvent(this.getBukkitEntity(), enter, exit, agent);
                    event.useTravelAgent(useTravelAgent);
                    event.getEntity().getServer().getPluginManager().callEvent(event);
                    if (event.isCancelled() || event.getTo() == null || event.getTo().getWorld() == null || !this.isAlive()) {
                        return null;
                    }
                    exit = event.useTravelAgent() ? event.getPortalTravelAgent().findOrCreate(event.getTo()) : event.getTo();
                    // Need to make sure the profiler state is reset afterwards (but we still want to time the call)
                    Entity entity = this.teleportTo(exit, true);
                    this.world.methodProfiler.b();
                    return entity;
                }
                return null;
            }

            public Entity teleportTo(Location exit, boolean portal) {
                if (!this.dead) { // Paper
                    WorldServer worldserver = ((CraftWorld) getBukkitEntity().getLocation().getWorld()).getHandle();
                    WorldServer worldserver1 = ((CraftWorld) exit.getWorld()).getHandle();
                    int i = worldserver1.dimension;
                    // CraftBukkit end
        """);
        source.insert("before Entity/c(int)/if [2/7]", """
                    /* CraftBukkit start - TODO: Check if we need this
        """);
        source.insert("after Entity/c(int)/if [2/6]", """
                    // CraftBukkit end */
        """);
        source.insert("before Entity/c(int)/blockposition", """
                    /* CraftBukkit start - Handled in calculateTarget
        """);
        source.replace("before Entity/c(int)/boolean_literal [2/5]", "before Entity/c(int)/call c [3/3]", """
                    // CraftBukkit end */
                    // CraftBukkit start - Ensure chunks are loaded in case TravelAgent is not used which would initially cause chunks to load during find/create
                    // minecraftserver.getPlayerList().changeWorld(this, j, worldserver, worldserver1);
                    worldserver1.getMinecraftServer().getPlayerList().repositionEntity(this, exit, portal);
                    // worldserver.entityJoinedWorld(this, false); // Handled in repositionEntity
                    // CraftBukkit end
        """);
        source.insert("before Entity/c(int)/if [7/7]", """
                        /* CraftBukkit start - We need to do this...
        """);
        source.insert("after Entity/c(int)/if [6/6]", """
                        // CraftBukkit end */
        """);
        source.insert("tail Entity/c(int)/block [8/11]", """
                        // CraftBukkit start - Forward the CraftEntity to the new entity
                        this.getBukkitEntity().setHandle(entity);
                        entity.bukkitEntity = this.getBukkitEntity();

                        if (this instanceof EntityInsentient) {
                            ((EntityInsentient)this).unleash(true, false); // Unleash to prevent duping of leads.
                        }
                        // CraftBukkit end
        """);
        source.replace("after Entity/c(int)/call m [2/2]", "after Entity/c(int)/call b [5/5]", """
                    // this.world.methodProfiler.b(); // CraftBukkit: Moved up to keep balanced
        """);
        source.insert("head Entity/bg()", """
                // Paper start - OBFHELPER
                return this.pushedByWater();
            }

            public boolean pushedByWater() {
                // Paper end
        """);
        source.insert("head Entity/setCustomName(String)", """
                // CraftBukkit start - Add a sane limit for name length
                if (s.length() > 256) {
                    s = s.substring(0, 256);
                }
                // CraftBukkit end
        """);
        source.replace("head Entity/a(AxisAlignedBB)", "tail Entity/a(AxisAlignedBB)", """
                // CraftBukkit start - block invalid bounding boxes
                double a = axisalignedbb.a,
                        b = axisalignedbb.b,
                        c = axisalignedbb.c,
                        d = axisalignedbb.d,
                        e = axisalignedbb.e,
                        f = axisalignedbb.f;
                double len = axisalignedbb.d - axisalignedbb.a;
                if (len < 0) d = a;
                if (len > 64) d = a + 64.0;

                len = axisalignedbb.e - axisalignedbb.b;
                if (len < 0) e = b;
                if (len > 64) e = b + 64.0;

                len = axisalignedbb.f - axisalignedbb.c;
                if (len < 0) f = c;
                if (len > 64) f = c + 64.0;
                this.boundingBox = new AxisAlignedBB(a, b, c, d, e, f);
                // CraftBukkit end
        """);
        source.replace("Entity/a(Class<T>, Set<T>)/call add", """
                        set.add((T) entity); // CraftBukkit - decompile error
        """);
    }
}
