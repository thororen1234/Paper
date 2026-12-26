package io.papermc.paper.structural.shared;

import io.papermc.paper.structural.Source;

public final class LegacyEntityEdits {

    private LegacyEntityEdits() {
    }

    public static void fireLavaCombustEvent(final Source source) {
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
    }

    public static void handleLightningStrike(final Source source) {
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
    }

    public static void restoreBukkitState(final Source source) {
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
    }

    public static void sanitizeSavedRotation(final Source source, final String location) {
        source.insert(location, """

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
    }

    public static void trackCurrentChunk(final Source source) {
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
    }

    public static void validateBounds(final Source source) {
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

    public static void validatePlayerRotation(final Source source) {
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
    }

    public static void validateRotation(final Source source) {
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
    }
}
