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
        import org.bukkit.entity.Painting;
        import org.bukkit.entity.Vehicle;
        import co.aikar.timings.SpigotTimings; // Spigot
        import co.aikar.timings.Timing; // Spigot
        import org.bukkit.event.entity.EntityCombustByEntityEvent;
        import org.bukkit.event.hanging.HangingBreakByEntityEvent;
        import org.bukkit.event.painting.PaintingBreakByEntityEvent;
        import org.bukkit.event.vehicle.VehicleBlockCollisionEvent;
        import org.bukkit.event.vehicle.VehicleEnterEvent;
        import org.bukkit.event.vehicle.VehicleExitEvent;
        import org.bukkit.craftbukkit.CraftWorld;
        import org.bukkit.craftbukkit.entity.CraftEntity;
        import org.bukkit.craftbukkit.entity.CraftPlayer;
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.event.entity.EntityCombustEvent;
        import org.bukkit.event.entity.EntityPortalEvent;
        import org.bukkit.plugin.PluginManager;
        // CraftBukkit end

        // PaperSpigot start
        import org.spigotmc.event.entity.EntityDismountEvent;
        // PaperSpigot end

        """);
        source.insert("head Entity", """

            // CraftBukkit start
            private static final int CURRENT_LEVEL = 2;
            static boolean isLevelAtLeast(NBTTagCompound tag, int level) {
                return tag.hasKey("Bukkit.updateLevel") && tag.getInt("Bukkit.updateLevel") >= level;
            }
            // CraftBukikt end
        """);
        source.replace("Entity/inWater", """
            public boolean inWater; // Spigot - protected -> public // PAIL
        """);
        source.replace("after Entity/ad", "after Entity/ag", """
            // PaperSpigot start - EAR: Fix bug with teleporting entities
            public boolean isAddedToChunk() {
                int chunkX = MathHelper.floor(locX / 16.0D);
                int chunkY = MathHelper.floor(locY / 16.0D);
                int chunkZ = MathHelper.floor(locZ / 16.0D);

                return ad && getChunkX() == chunkX && getChunkY() == chunkY || getChunkZ() == chunkZ;
            }
            public int ae; public int getChunkX() { return ae; } // PAIL
            public int af; public int getChunkY() { return af; } // PAIL
            public int ag; public int getChunkZ() { return ag; } // PAIL
            // PaperSpigot end
        """);
        source.insert("after Entity/au", """
            public boolean valid; // CraftBukkit
            public org.bukkit.projectiles.ProjectileSource projectileSource; // CraftBukkit - For projectiles only
            public boolean forceExplosionKnockback; // CraftBukkit - SPIGOT-949
            public boolean inUnloadedChunk = false; // PaperSpigot - Remove entities in unloaded chunks
            public boolean loadChunks = false; // PaperSpigot - Entities can load chunks they move through and keep them loaded

            // Spigot start
            public Timing tickTimer = SpigotTimings.getEntityTimings(this); // Spigot
            public final byte activationType = org.spigotmc.ActivationRange.initializeEntityActivationType(this);
            public final boolean defaultActivationState;
            public long activatedTick = Integer.MIN_VALUE;
            public boolean fromMobSpawner;
            public void inactiveTick() { }
            // Spigot end
        """);
        source.insert("after Entity/<init>(World)/call getDimension", """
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
        source.insert("tail Entity/t_()", """
            }

            /**
             * PaperSpigot - Checks if the feature is enabled and the entity is above the nether world bedrock height
             */
            private boolean paperNetherCheck() {
                return this.world.paperSpigotConfig.netherVoidTopDamage && this.world.getWorld().getEnvironment() == org.bukkit.World.Environment.NETHER && this.locY >= 128.0D;
        """);
        source.replace("before Entity/K()/call getAllowNether", "before Entity/K()/postfix_increment", """
                        if (true || minecraftserver.getAllowNether()) { // CraftBukkit
        """);
        source.replace("before Entity/K()/unary_minus", "before Entity/K()/call O", """
                if (this.locY < -64.0D || paperNetherCheck()) { // PaperSpigot - Configurable top-of-nether void damage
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
        source.insert("before Entity/move(double, double, double)", """
            /**
             * PaperSpigot - Load surrounding chunks the entity is moving through
             */
            public void loadChunks() {
                for (int cx = (int) locX >> 4; cx <= (int) (locX + motX) >> 4; ++cx) {
                    for (int cz = (int) locZ >> 4; cz <= (int) (locZ + motZ) >> 4; ++cz) {
                        ((ChunkProviderServer) world.chunkProvider).getChunkAt(cx, cz);
                    }
                }
            }


        """);
        source.insert("head Entity/move(double, double, double)", """
                if (this.loadChunks) loadChunks(); // PaperSpigot - Load chunks
        """);
        source.insert("head Entity/move(double, double, double)/block [3/52]", """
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
                    if (d0 == 0 && d1 == 0 && d2 == 0 && this.vehicle == null && this.passenger == null) {
                        return;
                    }
                    // CraftBukkit end
        """);
        source.insert("before Entity/move(double, double, double)/call s_", """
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

                        VehicleBlockCollisionEvent event = new VehicleBlockCollisionEvent(vehicle, bl);
                        world.getServer().getPluginManager().callEvent(event);
                    }
                    // CraftBukkit end

        """);
        source.replace("head Entity/move(double, double, double)/block [42/52]", "tail Entity/move(double, double, double)/block [42/52]", """
                            // block.a(this.world, blockposition, this); // CraftBukkit moved down
        """);
        source.insert("tail Entity/move(double, double, double)/block [43/52]", """
                            block.a(this.world, blockposition, this); // CraftBukkit moved from above
        """);
        source.insert("before Entity/move(double, double, double)/try", """
                    // CraftBukkit start - Move to the top of the method
                    /*
        """);
        source.insert("after Entity/move(double, double, double)/try", """
                    */
                    // CraftBukkit end
        """);
        source.replace("after Entity/move(double, double, double)/prefix_increment", "before Entity/move(double, double, double)/call setOnFire", """
                            // CraftBukkit start - Not on fire yet
                            if (this.fireTicks <= 0) { // Only throw events on the first combust, otherwise it spams
                                EntityCombustEvent event = new EntityCombustEvent(getBukkitEntity(), 8);
                                world.getServer().getPluginManager().callEvent(event);

                                if (!event.isCancelled()) {
                                    setOnFire(event.getDuration());
                                }
                            } else {
                                // CraftBukkit end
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
        source.insert("before Entity/collide(Entity)", """
            int numCollisions = 0; // Spigot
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
        source.insert("before Entity/e(NBTTagCompound)/call length", """
                    // CraftBukkit start
                    nbttagcompound.setLong("WorldUUIDLeast", this.world.getDataManager().getUUID().getLeastSignificantBits());
                    nbttagcompound.setLong("WorldUUIDMost", this.world.getDataManager().getUUID().getMostSignificantBits());
                    nbttagcompound.setInt("Bukkit.updateLevel", CURRENT_LEVEL);
                    nbttagcompound.setInt("Spigot.ticksLived", this.ticksLived);
                    // CraftBukkit end
        """);
        source.insert("before Entity/f(NBTTagCompound)/if [1/7]", """

                    /* CraftBukkit start - Moved section down
        """);
        source.insert("after Entity/f(NBTTagCompound)/if [3/6]", """
                    // CraftBukkit end */
        """);
        source.insert("after Entity/f(NBTTagCompound)/if [6/6]", """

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
        """);
        source.insert("before Entity/a(ItemStack, float)/plus", """
                    // CraftBukkit start - Capture drops for death event
                    if (this instanceof EntityLiving && ((EntityLiving) this).drops != null) {
                        ((EntityLiving) this).drops.add(org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitCopy(itemstack));
                        return null;
                    }
                    // CraftBukkit end
        """);
        source.insert("before Entity/mount(Entity)", """
            // CraftBukkit start
            protected CraftEntity bukkitEntity;

            public CraftEntity getBukkitEntity() {
                if (bukkitEntity == null) {
                    bukkitEntity = CraftEntity.getEntity(world.getServer(), this);
                }
                return bukkitEntity;
            }

        """);
        source.insert("head Entity/mount(Entity)", """
                Entity originalVehicle = this.vehicle;
                Entity originalPassenger = this.vehicle == null ? null : this.vehicle.passenger;
                PluginManager pluginManager = Bukkit.getPluginManager();
                getBukkitEntity(); // make sure bukkitEntity is initialised
                // CraftBukkit end
        """);
        source.insert("before Entity/mount(Entity)/plus", """
                        // CraftBukkit start
                        if ((this.bukkitEntity instanceof LivingEntity) && (this.vehicle.getBukkitEntity() instanceof Vehicle)) {
                            VehicleExitEvent event = new VehicleExitEvent((Vehicle) this.vehicle.getBukkitEntity(), (LivingEntity) this.bukkitEntity);
                            pluginManager.callEvent(event);

                            if (event.isCancelled() || vehicle != originalVehicle) {
                                return;
                            }
                        }
                        // CraftBukkit end
                        // PaperSpigot start - make EntityDismountEvent cancellable
                        EntityDismountEvent dismountEvent = new EntityDismountEvent(this.getBukkitEntity(), this.vehicle.getBukkitEntity()); // Spigot
                        pluginManager.callEvent(dismountEvent);
                        if (dismountEvent.isCancelled()) return;
                        // PaperSpigot end
        """);
        source.insert("before Entity/mount(Entity)/if [3/5]", """
                    // CraftBukkit start
                    if ((this.bukkitEntity instanceof LivingEntity) && (entity.getBukkitEntity() instanceof Vehicle) && entity.world.isChunkLoaded((int) entity.locX >> 4, (int) entity.locZ >> 4, true)) {
                        // It's possible to move from one vehicle to another.  We need to check if they're already in a vehicle, and fire an exit event if they are.
                        VehicleExitEvent exitEvent = null;
                        if (this.vehicle != null && this.vehicle.getBukkitEntity() instanceof Vehicle) {
                            exitEvent = new VehicleExitEvent((Vehicle) this.vehicle.getBukkitEntity(), (LivingEntity) this.bukkitEntity);
                            pluginManager.callEvent(exitEvent);

                            if (exitEvent.isCancelled() || this.vehicle != originalVehicle || (this.vehicle != null && this.vehicle.passenger != originalPassenger)) {
                                return;
                            }
                        }

                        VehicleEnterEvent event = new VehicleEnterEvent((Vehicle) entity.getBukkitEntity(), this.bukkitEntity);
                        pluginManager.callEvent(event);

                        // If a plugin messes with the vehicle or the vehicle's passenger
                        if (event.isCancelled() || this.vehicle != originalVehicle || (this.vehicle != null && this.vehicle.passenger != originalPassenger)) {
                            // If we only cancelled the enterevent then we need to put the player in a decent position.
                            if (exitEvent != null && this.vehicle == originalVehicle && this.vehicle != null && this.vehicle.passenger == originalPassenger) {
                                this.setPositionRotation(this.vehicle.locX, this.vehicle.getBoundingBox().b + (double) this.vehicle.length, this.vehicle.locZ, this.yaw, this.pitch);
                                this.vehicle.passenger = null;
                                this.vehicle = null;
                            }
                            return;
                        }
                    }
                    // CraftBukkit end
                    // Spigot Start
                    if ( entity.world.isChunkLoaded( (int) entity.locX >> 4, (int) entity.locZ >> 4, true ) )
                    {
                        org.spigotmc.event.entity.EntityMountEvent event = new org.spigotmc.event.entity.EntityMountEvent( this.getBukkitEntity(), entity.getBukkitEntity() );
                        pluginManager.callEvent( event );
                        if ( event.isCancelled() )
                        {
                            return;
                        }
                    }
                    // Spigot End

        """);
        source.replace("head Entity/onLightningStrike(EntityLightning)", "after Entity/onLightningStrike(EntityLightning)/float_literal", """
                // CraftBukkit start
                final org.bukkit.entity.Entity thisBukkitEntity = this.getBukkitEntity();
                final org.bukkit.entity.Entity stormBukkitEntity = entitylightning.getBukkitEntity();
                final PluginManager pluginManager = Bukkit.getPluginManager();

                if (thisBukkitEntity instanceof Hanging) {
                    HangingBreakByEntityEvent hangingEvent = new HangingBreakByEntityEvent((Hanging) thisBukkitEntity, stormBukkitEntity);
                    PaintingBreakByEntityEvent paintingEvent = null;

                    if (thisBukkitEntity instanceof Painting) {
                        paintingEvent = new PaintingBreakByEntityEvent((Painting) thisBukkitEntity, stormBukkitEntity);
                    }

                    pluginManager.callEvent(hangingEvent);

                    if (paintingEvent != null) {
                        paintingEvent.setCancelled(hangingEvent.isCancelled());
                        pluginManager.callEvent(paintingEvent);
                    }

                    if (hangingEvent.isCancelled() || (paintingEvent != null && paintingEvent.isCancelled())) {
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
                    // CraftBukkit start - Move logic into new function "teleportToLocation"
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

                    Location enter = this.getBukkitEntity().getLocation();
                    Location exit = exitWorld != null ? minecraftserver.getPlayerList().calculateTarget(enter, minecraftserver.getWorldServer(i)) : null;
                    boolean useTravelAgent = exitWorld != null && !(this.dimension == 1 && exitWorld.dimension == 1); // don't use agent for custom worlds or return from THE_END

                    TravelAgent agent = exit != null ? (TravelAgent) ((CraftWorld) exit.getWorld()).getHandle().getTravelAgent() : org.bukkit.craftbukkit.CraftTravelAgent.DEFAULT; // return arbitrary TA to compensate for implementation dependent plugins
                    EntityPortalEvent event = new EntityPortalEvent(this.getBukkitEntity(), enter, exit, agent);
                    event.useTravelAgent(useTravelAgent);
                    event.getEntity().getServer().getPluginManager().callEvent(event);
                    if (event.isCancelled() || event.getTo() == null || event.getTo().getWorld() == null || !this.isAlive()) {
                        return;
                    }
                    exit = event.useTravelAgent() ? event.getPortalTravelAgent().findOrCreate(event.getTo()) : event.getTo();
                    this.teleportTo(exit, true);
                }
            }

            public void teleportTo(Location exit, boolean portal) {
                if (true) {
                    WorldServer worldserver = ((CraftWorld) getBukkitEntity().getLocation().getWorld()).getHandle();
                    WorldServer worldserver1 = ((CraftWorld) exit.getWorld()).getHandle();
                    int i = worldserver1.dimension;
                    // CraftBukkit end
        """);
        source.insert("before Entity/c(int)/if [2/4]", """
                    /* CraftBukkit start - TODO: Check if we need this
        """);
        source.insert("after Entity/c(int)/if [2/4]", """
                    // CraftBukkit end */
        """);
        source.replace("before Entity/c(int)/call changeWorld", "before Entity/c(int)/call c", """
                    // CraftBukkit start - Ensure chunks are loaded in case TravelAgent is not used which would initially cause chunks to load during find/create
                    // minecraftserver.getPlayerList().changeWorld(this, j, worldserver, worldserver1);
                    boolean before = worldserver1.chunkProviderServer.forceChunkLoad;
                    worldserver1.chunkProviderServer.forceChunkLoad = true;
                    worldserver1.getMinecraftServer().getPlayerList().repositionEntity(this, exit, portal);
                    worldserver1.chunkProviderServer.forceChunkLoad = before;
                    // CraftBukkit end
        """);
        source.insert("after Entity/c(int)/call n", """
                        /* CraftBukkit start - We need to do this...
        """);
        source.insert("after Entity/c(int)/if [4/4]", """
                        // CraftBukkit end */
        """);
        source.insert("after Entity/c(int)/call addEntity", """
                        // CraftBukkit start - Forward the CraftEntity to the new entity
                        this.getBukkitEntity().setHandle(entity);
                        entity.bukkitEntity = this.getBukkitEntity();

                        if (this instanceof EntityInsentient) {
                            ((EntityInsentient)this).unleash(true, false); // Unleash to prevent duping of leads.
                        }
                        // CraftBukkit end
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
    }
}
