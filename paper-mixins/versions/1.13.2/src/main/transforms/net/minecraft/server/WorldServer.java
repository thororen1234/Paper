package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldServer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access Lists", """
        import co.aikar.timings.Timings;
        """);
        source.insert("before WorldServer", """
        // CraftBukkit start
        import java.util.logging.Level;

        import org.bukkit.WeatherType;
        import org.bukkit.block.BlockState;
        import org.bukkit.craftbukkit.util.HashTreeSet;

        import org.bukkit.event.block.BlockFormEvent;
        import org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason;
        import org.bukkit.event.weather.LightningStrikeEvent;
        // CraftBukkit end

        """);
        source.insert("after WorldServer/a", """
            boolean hasPhysicsEvent = true; // Paper
        """);
        source.replace("after WorldServer/manager", "after WorldServer/entitiesByUUID", """
            public final Map<UUID, Entity> entitiesByUUID = Maps.newHashMap(); // Paper
        """);
        source.replace("before WorldServer/<init>(MinecraftServer, IDataManager, PersistentCollection, WorldData, DimensionManager, MethodProfiler)", "after WorldServer/<init>(MinecraftServer, IDataManager, PersistentCollection, WorldData, DimensionManager, MethodProfiler)/call e", """
            // CraftBukkit start
            public final DimensionManager dimension;
            private static Throwable getAddToWorldStackTrace(Entity entity) {
                return new Throwable(entity + " Added to world at " + new java.util.Date());
            }

            // Add env and gen to constructor
            public WorldServer(MinecraftServer minecraftserver, IDataManager idatamanager, PersistentCollection persistentcollection, WorldData worlddata, DimensionManager dimensionmanager, MethodProfiler methodprofiler, org.bukkit.World.Environment env, org.bukkit.generator.ChunkGenerator gen) {
                super(idatamanager, persistentcollection, worlddata, DimensionManager.a(env.getId()).e(), methodprofiler, false, gen, env);
                this.dimension = dimensionmanager;
                this.pvpMode = minecraftserver.getPVP();
                worlddata.world = this;
                // CraftBukkit end
        """);
        source.replace("after WorldServer/<init>(MinecraftServer, IDataManager, PersistentCollection, WorldData, DimensionManager, MethodProfiler)/call isAir", "before WorldServer/<init>(MinecraftServer, IDataManager, PersistentCollection, WorldData, DimensionManager, MethodProfiler)/fluidtype", """
                }, IRegistry.BLOCK::getKey, IRegistry.BLOCK::getOrDefault, this::b, "Blocks"); // Paper - timings

        """);
        source.replace("after WorldServer/<init>(MinecraftServer, IDataManager, PersistentCollection, WorldData, DimensionManager, MethodProfiler)/access EMPTY", "before WorldServer/<init>(MinecraftServer, IDataManager, PersistentCollection, WorldData, DimensionManager, MethodProfiler)/new VillageSiege", """
                }, IRegistry.FLUID::getKey, IRegistry.FLUID::getOrDefault, this::a, "Fluids"); // Paper - timings
        """);
        source.replace("after WorldServer/<init>(MinecraftServer, IDataManager, PersistentCollection, WorldData, DimensionManager, MethodProfiler)/call r", "before WorldServer/<init>(MinecraftServer, IDataManager, PersistentCollection, WorldData, DimensionManager, MethodProfiler)/call P", """
                this.portalTravelAgent = new org.bukkit.craftbukkit.CraftTravelAgent(this); // CraftBukkit
        """);
        source.insert("tail WorldServer/<init>(MinecraftServer, IDataManager, PersistentCollection, WorldData, DimensionManager, MethodProfiler)", """
                MCUtil.scheduleAsyncTask(() -> this.getChunkProvider().chunkLoader.getPersistentStructureLegacy(worldProvider.getDimensionManager(), worldMaps)); // Paper
        """);
        source.insert("before WorldServer/i_()/persistentscoreboard", """
                if (getServer().getScoreboardManager() == null) { // CraftBukkit
        """);
        source.insert("before WorldServer/i_()/call B", """
                } // CraftBukkit
        """);
        source.insert("before WorldServer/i_()/return", """
                // CraftBukkit start
                if (generator != null) {
                    getWorld().getPopulators().addAll(generator.getDefaultPopulators(getWorld()));
                }
                // CraftBukkit end

        """);
        source.insert("after WorldServer/i_()", """

            // CraftBukkit start
            @Override
            public TileEntity getTileEntity(BlockPosition pos) {
                TileEntity result = super.getTileEntity(pos);
                Block type = getType(pos).getBlock();

                if (type == Blocks.CHEST || type == Blocks.TRAPPED_CHEST) { // Spigot
                    if (!(result instanceof TileEntityChest)) {
                        result = fixTileEntity(pos, type, result);
                    }
                } else if (type == Blocks.FURNACE) {
                    if (!(result instanceof TileEntityFurnace)) {
                        result = fixTileEntity(pos, type, result);
                    }
                } else if (type == Blocks.DROPPER) {
                    if (!(result instanceof TileEntityDropper)) {
                        result = fixTileEntity(pos, type, result);
                    }
                } else if (type == Blocks.DISPENSER) {
                    if (!(result instanceof TileEntityDispenser)) {
                        result = fixTileEntity(pos, type, result);
                    }
                } else if (type == Blocks.JUKEBOX) {
                    if (!(result instanceof TileEntityJukeBox)) {
                        result = fixTileEntity(pos, type, result);
                    }
                } else if (type == Blocks.SPAWNER) {
                    if (!(result instanceof TileEntityMobSpawner)) {
                        result = fixTileEntity(pos, type, result);
                    }
                } else if ((type == Blocks.SIGN) || (type == Blocks.WALL_SIGN)) {
                    if (!(result instanceof TileEntitySign)) {
                        result = fixTileEntity(pos, type, result);
                    }
                } else if (type == Blocks.ENDER_CHEST) {
                    if (!(result instanceof TileEntityEnderChest)) {
                        result = fixTileEntity(pos, type, result);
                    }
                } else if (type == Blocks.BREWING_STAND) {
                    if (!(result instanceof TileEntityBrewingStand)) {
                        result = fixTileEntity(pos, type, result);
                    }
                } else if (type == Blocks.BEACON) {
                    if (!(result instanceof TileEntityBeacon)) {
                        result = fixTileEntity(pos, type, result);
                    }
                } else if (type == Blocks.HOPPER) {
                    if (!(result instanceof TileEntityHopper)) {
                        result = fixTileEntity(pos, type, result);
                    }
                } else if (type == Blocks.ENCHANTING_TABLE) {
                    if (!(result instanceof TileEntityEnchantTable)) {
                        result = fixTileEntity(pos, type, result);
                    }
                } else if (type == Blocks.END_PORTAL) {
                    if (!(result instanceof TileEntityEnderPortal)) {
                        result = fixTileEntity(pos, type, result);
                    }
                } else if (type instanceof BlockSkullAbstract) {
                    if (!(result instanceof TileEntitySkull)) {
                        result = fixTileEntity(pos, type, result);
                    }
                } else if (type == Blocks.DAYLIGHT_DETECTOR) {
                    if (!(result instanceof TileEntityLightDetector)) {
                        result = fixTileEntity(pos, type, result);
                    }
                } else if (type == Blocks.COMPARATOR) {
                    if (!(result instanceof TileEntityComparator)) {
                        result = fixTileEntity(pos, type, result);
                    }
                }else if (type instanceof BlockBannerAbstract) {
                    if (!(result instanceof TileEntityBanner)) {
                        result = fixTileEntity(pos, type, result);
                    }
                } else if (type == Blocks.STRUCTURE_BLOCK) {
                    if (!(result instanceof TileEntityStructure)) {
                        result = fixTileEntity(pos, type, result);
                    }
                } else if (type == Blocks.END_GATEWAY) {
                    if (!(result instanceof TileEntityEndGateway)) {
                        result = fixTileEntity(pos, type, result);
                    }
                } else if (type == Blocks.COMMAND_BLOCK) {
                    if (!(result instanceof TileEntityCommand)) {
                        result = fixTileEntity(pos, type, result);
                    }
                } else if (type == Blocks.STRUCTURE_BLOCK) {
                    if (!(result instanceof TileEntityStructure)) {
                        result = fixTileEntity(pos, type, result);
                    }
                } else if (type instanceof BlockBed) {
                    if (!(result instanceof TileEntityBed)) {
                        result = fixTileEntity(pos, type, result);
                    }
                }
                // Paper Start - add TE fix checks for shulkers, see nms.BlockShulkerBox
                else if (type instanceof BlockShulkerBox) {
                    if (!(result instanceof TileEntityShulkerBox)) {
                        result = fixTileEntity(pos, type, result);
                    }
                }
                // Paper end

                return result;
            }

            private TileEntity fixTileEntity(BlockPosition pos, Block type, TileEntity found) {
                this.getServer().getLogger().log(Level.SEVERE, "Block at {0},{1},{2} is {3} but has {4}" + ". "
                        + "Bukkit will attempt to fix this, but there may be additional damage that we cannot recover.", new Object[]{pos.getX(), pos.getY(), pos.getZ(), type, found});

                if (type instanceof ITileEntity) {
                    TileEntity replacement = ((ITileEntity) type).a(this);
                    replacement.world = this;
                    this.setTileEntity(pos, replacement);
                    return replacement;
                } else {
                    this.getServer().getLogger().severe("Don't know how to fix for this type... Can't do anything! :(");
                    return found;
                }
            }
            // CraftBukkit end
        """);
        source.replace("after WorldServer/doTick(BooleanSupplier)/call enter", "after WorldServer/doTick(BooleanSupplier)/call getChunkProvider", """
                // CraftBukkit start - Only call spawner if we have players online and the world allows for mobs or animals
                long time = this.worldData.getTime();
                if (this.getGameRules().getBoolean("doMobSpawning") && this.worldData.getType() != WorldType.DEBUG_ALL_BLOCK_STATES && (this.allowMonsters || this.allowAnimals) && (this instanceof WorldServer && this.players.size() > 0)) {
                    timings.mobSpawn.startTiming(); // Spigot
                    this.spawnerCreature.a(this, this.allowMonsters && (this.ticksPerMonsterSpawns != 0 && time % this.ticksPerMonsterSpawns == 0L), this.allowAnimals && (this.ticksPerAnimalSpawns != 0 && time % this.ticksPerAnimalSpawns == 0L), this.worldData.getTime() % 400L == 0L);
                    this.getChunkProvider().a(this, this.allowMonsters && (this.ticksPerMonsterSpawns != 0 && time % this.ticksPerMonsterSpawns == 0L), this.allowAnimals && (this.ticksPerAnimalSpawns != 0 && time % this.ticksPerAnimalSpawns == 0L));
                    timings.mobSpawn.stopTiming(); // Spigot
                    // CraftBukkit end
        """);
        source.insert("before WorldServer/doTick(BooleanSupplier)/call exitEnter [1/6]", """
                timings.doChunkUnload.startTiming(); // Spigot
        """);
        source.insert("before WorldServer/doTick(BooleanSupplier)/call exitEnter [2/6]", """
                timings.doChunkUnload.stopTiming(); // Spigot
        """);
        source.insert("before WorldServer/doTick(BooleanSupplier)/call q", """
                timings.scheduledBlocks.startTiming(); // Paper
        """);
        source.insert("after WorldServer/doTick(BooleanSupplier)/call q", """
                timings.scheduledBlocks.stopTiming(); // Paper
        """);
        source.insert("before WorldServer/doTick(BooleanSupplier)/call n_", """
                timings.chunkTicks.startTiming(); // Paper
        """);
        source.insert("after WorldServer/doTick(BooleanSupplier)/call n_", """
                timings.chunkTicks.stopTiming(); // Paper
        """);
        source.insert("before WorldServer/doTick(BooleanSupplier)/call flush", """
                timings.doChunkMap.startTiming(); // Spigot
        """);
        source.insert("after WorldServer/doTick(BooleanSupplier)/call flush", """
                timings.doChunkMap.stopTiming(); // Spigot
        """);
        source.insert("before WorldServer/doTick(BooleanSupplier)/access villages", """
                timings.doVillages.startTiming(); // Spigot
        """);
        source.insert("after WorldServer/doTick(BooleanSupplier)/access siegeManager", """
                timings.doVillages.stopTiming(); // Spigot
        """);
        source.insert("before WorldServer/doTick(BooleanSupplier)/access portalTravelAgent", """
                timings.doPortalForcer.startTiming(); // Spigot
        """);
        source.insert("before WorldServer/doTick(BooleanSupplier)/call exit", """
                timings.doPortalForcer.stopTiming(); // Spigot
        """);
        source.insert("before WorldServer/doTick(BooleanSupplier)/call an", """
                timings.doSounds.startTiming(); // Spigot
        """);
        source.insert("after WorldServer/doTick(BooleanSupplier)/call an", """
                timings.doSounds.stopTiming(); // Spigot
        """);
        source.insert("tail WorldServer/doTick(BooleanSupplier)", """

                timings.doChunkGC.startTiming();// Spigot
                this.getWorld().processChunkGC(); // CraftBukkit
                timings.doChunkGC.stopTiming(); // Spigot
        """);
        source.replace("WorldServer/everyoneSleeping()/call isSleeping", """
                        } else if (entityhuman.isSleeping() || entityhuman.fauxSleeping) {
        """);
        source.replace("head WorldServer/b()", "before WorldServer/b()/call setStorm", """
                // CraftBukkit start
        """);
        source.replace("after WorldServer/b()/call setStorm", "before WorldServer/b()/call setThundering", """
                // If we stop due to everyone sleeping we should reset the weather duration to some other random value.
                // Not that everyone ever manages to get the whole server to sleep at the same time....
                if (!this.worldData.hasStorm()) {
                    this.worldData.setWeatherDuration(0);
                }
                // CraftBukkit end
        """);
        source.insert("tail WorldServer/b()", """
                // CraftBukkit start
                // If we stop due to everyone sleeping we should reset the weather duration to some other random value.
                // Not that everyone ever manages to get the whole server to sleep at the same time....
                if (!this.worldData.isThundering()) {
                    this.worldData.setThunderDuration(0);
                }
                // CraftBukkit end
        """);
        source.insert("before WorldServer/everyoneDeeplySleeping()/entityhuman", """
                    // CraftBukkit - This allows us to assume that some people are in bed but not really, allowing time to pass in spite of AFKers
                    boolean foundActualSleepers = false;

        """);
        source.replace("after WorldServer/everyoneDeeplySleeping()/call hasNext", "tail WorldServer/everyoneDeeplySleeping()/block [4/5]", """
                            return foundActualSleepers;
        """);
        source.replace("after WorldServer/everyoneDeeplySleeping()/type_cast", "after WorldServer/everyoneDeeplySleeping()/do_while_loop", """

                        // CraftBukkit start
                        if (entityhuman.isDeeplySleeping()) {
                            foundActualSleepers = true;
                        }
                    } while (!entityhuman.isSpectator() || entityhuman.isDeeplySleeping() || entityhuman.fauxSleeping);
                    // CraftBukkit end
        """);
        source.replace("before WorldServer/l()/if", "before WorldServer/l()/i", """
                if (spigotConfig.randomLightUpdates && !this.players.isEmpty()) { // Spigot
        """);
        source.insert("after WorldServer/n_()/call d [2/2]", """
                        if ( !chunk.areNeighborsLoaded( 1 ) ) continue; // Spigot
        """);
        source.replace("WorldServer/n_()/use flag1", """
                        if (!this.paperConfig.disableThunder && flag && flag1 && this.random.nextInt(100000) == 0) { // Paper - Disable thunder
        """);
        source.replace("WorldServer/n_()/flag2", """
                                boolean flag2 = this.getGameRules().getBoolean("doMobSpawning") && this.random.nextDouble() < (double) difficultydamagescaler.b() * paperConfig.skeleHorseSpawnChance; // Paper
        """);
        source.replace("WorldServer/n_()/entityhorseskeleton", """
                                    EntityHorseSkeleton entityhorseskeleton = EntityTypes.SKELETON_HORSE.create(this); // Paper
        """);
        source.replace("WorldServer/n_()/call addEntity", """
                                    this.addEntity(entityhorseskeleton, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.LIGHTNING); // CraftBukkit
        """);
        source.replace("WorldServer/n_()/new EntityLightning", """
                                this.strikeLightning(new EntityLightning(this, (double) blockposition.getX() + 0.5D, (double) blockposition.getY(), (double) blockposition.getZ() + 0.5D, flag2), org.bukkit.event.weather.LightningStrikeEvent.Cause.WEATHER); // CraftBukkit
        """);
        source.replace("before WorldServer/n_()/if [5/12]", "head WorldServer/n_()/block [9/18]", """
                        if (!this.paperConfig.disableIceAndSnow && this.random.nextInt(16) == 0) { // Paper - Disable ice and snow
        """);
        source.replace("WorldServer/n_()/access ICE", """
                                org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockFormEvent(this, blockposition1, Blocks.ICE.getBlockData(), null); // CraftBukkit
        """);
        source.replace("WorldServer/n_()/access SNOW", """
                                org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockFormEvent(this, blockposition, Blocks.SNOW.getBlockData(), null); // CraftBukkit
        """);
        source.insert("before WorldServer/n_()/greater_than", """
                        timings.chunkTicksBlocks.startTiming(); // Paper
        """);
        source.insert("after WorldServer/n_()/if [9/12]", """
                        timings.chunkTicksBlocks.stopTiming(); // Paper
        """);
        source.replace("before WorldServer/a(BlockPosition)/list", "before WorldServer/a(BlockPosition)/call e", """
                List<EntityLiving> list = this.a(EntityLiving.class, axisalignedbb, (java.util.function.Predicate<EntityLiving>) (entityliving) -> { // CraftBukkit - decompile error
        """);
        source.replace("head WorldServer/tickEntities()", "after WorldServer/tickEntities()/call isEmpty", """
                if (false && this.players.isEmpty()) { // CraftBukkit - this prevents entity cleanup, other issues on servers with no players
        """);
        source.insert("tail WorldServer/tickEntities()", """
                spigotConfig.currentPrimedTnt = 0; // Spigot
        """);
        source.insert("before WorldServer/entityJoinedWorld(Entity, boolean)", """
            /* CraftBukkit start - We prevent spawning in general, so this butchering is not needed
        """);
        source.insert("after WorldServer/entityJoinedWorld(Entity, boolean)", """
            // CraftBukkit end */
        """);
        source.replace("before WorldServer/r()/return", "tail WorldServer/r()", """
                // CraftBukkit start
                org.bukkit.craftbukkit.generator.InternalChunkGenerator gen;

                if (this.generator != null) {
                    gen = new org.bukkit.craftbukkit.generator.CustomChunkGenerator(this, this.getSeed(), this.generator);
                } else if (this.worldProvider instanceof WorldProviderHell) {
                    gen = new org.bukkit.craftbukkit.generator.NetherChunkGenerator(this, this.getSeed());
                } else if (this.worldProvider instanceof WorldProviderTheEnd) {
                    gen = new org.bukkit.craftbukkit.generator.SkyLandsChunkGenerator(this, this.getSeed());
                } else {
                    gen = new org.bukkit.craftbukkit.generator.NormalChunkGenerator(this, this.getSeed());
                }

                return com.destroystokyo.paper.PaperConfig.asyncChunks ? new PaperAsyncChunkProvider(this, ichunkloader, gen, this.server) : new ChunkProviderServer(this, ichunkloader, gen, this.server); // Paper - async chunks
                // CraftBukkit end
        """);
        source.insert("before WorldServer/b(WorldSettings)/worldchunkmanager", """
                    // CraftBukkit start
                    if (this.generator != null) {
                        Random rand = new Random(this.getSeed());
                        org.bukkit.Location spawn = this.generator.getFixedSpawnLocation(((WorldServer) this).getWorld(), rand);

                        if (spawn != null) {
                            if (spawn.getWorld() != ((WorldServer) this).getWorld()) {
                                throw new IllegalStateException("Cannot set spawn point for " + this.worldData.getName() + " to be in another world (" + spawn.getWorld().getName() + ")");
                            } else {
                                this.worldData.setSpawn(new BlockPosition(spawn.getBlockX(), spawn.getBlockY(), spawn.getBlockZ()));
                                return;
                            }
                        }
                    }
                    // CraftBukkit end

                    // Paper start - this is useless if craftbukkit returns early
        """);
        source.insert("after WorldServer/b(WorldSettings)/chunkcoordintpair", """
                    // Paper end
        """);
        source.insert("after WorldServer/save(boolean, IProgressUpdate)/call d", """
                    if (flag) org.bukkit.Bukkit.getPluginManager().callEvent(new org.bukkit.event.world.WorldSaveEvent(getWorld())); // CraftBukkit // Paper - Incremental Auto Saving - Only fire event on full save
                    timings.worldSave.startTiming(); // Paper
                    if (flag || server.serverAutoSave) { // Paper
        """);
        source.insert("after WorldServer/save(boolean, IProgressUpdate)/if [3/4]", """
                    } // Paper
        """);
        source.insert("before WorldServer/save(boolean, IProgressUpdate)/use flag", """
                    timings.worldSaveChunks.startTiming(); // Paper
        """);
        source.replace("WorldServer/save(boolean, IProgressUpdate)/list", """
                    timings.worldSaveChunks.stopTiming(); // Paper
                    // CraftBukkit - ArrayList -> Collection
                    /* //Paper start - disable vanilla chunk GC
                    java.util.Collection<Chunk> list = chunkproviderserver.a();
        """);
        source.replace("after WorldServer/save(boolean, IProgressUpdate)/if [4/4]", "tail WorldServer/save(boolean, IProgressUpdate)/block [2/6]", """
                    }*/
                    // Paper end
                    timings.worldSave.stopTiming(); // Paper
        """);
        source.insert("head WorldServer/a()", """
                timings.worldSaveLevel.startTiming(); // Paper
        """);
        source.insert("tail WorldServer/a()", """
                timings.worldSaveLevel.stopTiming(); // Paper
        """);
        source.replace("before WorldServer/addEntity(Entity)", "tail WorldServer/addEntity(Entity)", """
            // CraftBukkit start
            public boolean addEntity(Entity entity, SpawnReason spawnReason) { // Changed signature, added SpawnReason
                // World.addEntity(Entity) will call this, and we still want to perform
                // existing entity checking when it's called with a SpawnReason
                return this.j(entity) ? super.addEntity(entity, spawnReason) : false;
        """);
        source.insert("after WorldServer/addEntity(Entity)", """
            // CraftBukkit end
        """);
        source.replace("after WorldServer/j(Entity)/access dead", "after WorldServer/j(Entity)/call P [1/2]", """
                    // Paper start
                    if (DEBUG_ENTITIES) {
                        new Throwable("Tried to add entity " + entity + " but it was marked as removed already").printStackTrace(); // CraftBukkit
                        getAddToWorldStackTrace(entity).printStackTrace();
                    }
                    // Paper end
        """);
        source.replace("before WorldServer/j(Entity)/call contains", "before WorldServer/j(Entity)/call remove", """
                        if (this.g.contains(entity1) || entity1.dead) { // Paper - if dupe is dead, overwrite
        """);
        source.replace("after WorldServer/j(Entity)/instance_of", "after WorldServer/j(Entity)/call P [2/2]", """
                                if (DEBUG_ENTITIES && entity.world.paperConfig.duplicateUUIDMode != com.destroystokyo.paper.PaperWorldConfig.DuplicateUUIDMode.NOTHING) {
                                    WorldServer.a.error("Keeping entity {} that already exists with UUID {}", entity1, uuid.toString()); // CraftBukkit // Paper
                                    WorldServer.a.error("Deleting duplicate entity {}", entity); // Paper

                                    if (entity1.addedToWorldStack != null) {
                                        entity1.addedToWorldStack.printStackTrace();
                                    }
                                    getAddToWorldStackTrace(entity).printStackTrace();
                                }
        """);
        source.replace("WorldServer/b(Entity)/call put", """
                // Paper start
                if (DEBUG_ENTITIES) {
                    entity.addedToWorldStack = getAddToWorldStackTrace(entity);
                }

                Entity old = this.entitiesByUUID.put(entity.getUniqueID(), entity);
                if (old != null && old.getId() != entity.getId() && old.valid && entity.world.paperConfig.duplicateUUIDMode != com.destroystokyo.paper.PaperWorldConfig.DuplicateUUIDMode.NOTHING) {
                    Logger logger = LogManager.getLogger();
                    logger.error("Overwrote an existing entity " + old + " with " + entity);
                    if (DEBUG_ENTITIES) {
                        if (old.addedToWorldStack != null) {
                            old.addedToWorldStack.printStackTrace();
                        } else {
                            logger.error("Oddly, the old entity was not added to the world in the normal way. Plugins?");
                        }
                        entity.addedToWorldStack.printStackTrace();
                    }
                }
                // Paper end
        """);
        source.insert("head WorldServer/c(Entity)", """
                if (!this.entitiesByUUID.containsKey(entity.getUniqueID()) && !entity.valid) return; // Paper - Already removed, dont fire twice - this looks like it can happen even without our changes
        """);
        source.insert("before WorldServer/strikeLightning(Entity)", """
            // CraftBukkit start
        """);
        source.insert("head WorldServer/strikeLightning(Entity)", """
                return this.strikeLightning(entity, LightningStrikeEvent.Cause.UNKNOWN);
            }

            public boolean strikeLightning(Entity entity, LightningStrikeEvent.Cause cause) {
                LightningStrikeEvent lightning = new LightningStrikeEvent(this.getWorld(), (org.bukkit.entity.LightningStrike) entity.getBukkitEntity(), cause);
                this.getServer().getPluginManager().callEvent(lightning);

                if (lightning.isCancelled()) {
                    return false;
                }
                // CraftBukkit end
        """);
        source.replace("WorldServer/strikeLightning(Entity)/type_cast", """
                    this.server.getPlayerList().sendPacketNearby((EntityHuman) null, entity.locX, entity.locY, entity.locZ, this.paperConfig.maxLightningFlashDistance, this, new PacketPlayOutSpawnEntityWeather(entity)); // CraftBukkit - Use dimension, // Paper - use world instead of dimension, limit lightning strike effect distance
        """);
        source.insert("head WorldServer/createExplosion(Entity, DamageSource, double, double, double, float, boolean, boolean)", """
                // CraftBukkit start
                Explosion explosion = super.createExplosion(entity, damagesource, d0, d1, d2, f, flag, flag1);

                if (explosion.wasCanceled) {
                    return explosion;
                }

                /* Remove
        """);
        source.insert("after WorldServer/createExplosion(Entity, DamageSource, double, double, double, float, boolean, boolean)/boolean_literal", """
                */
                // CraftBukkit end - TODO: Check if explosions are still properly implemented
        """);
        source.replace("WorldServer/an()/call b", """
                        // CraftBukkit - this.worldProvider.dimension -> this.dimension, // Paper - dimension -> world
                        this.server.getPlayerList().sendPacketNearby((EntityHuman) null, (double) blockactiondata.a().getX(), (double) blockactiondata.a().getY(), (double) blockactiondata.a().getZ(), 64.0D, this, new PacketPlayOutBlockAction(blockactiondata.a(), blockactiondata.b(), blockactiondata.c(), blockactiondata.d()));
        """);
        source.insert("after WorldServer/w()/call w", """
                /* CraftBukkit start
        """);
        source.insert("after WorldServer/w()/if [3/4]", """
                // */
                if (flag != this.isRaining()) {
                    // Only send weather packets to those affected
                    for (int i = 0; i < this.players.size(); ++i) {
                        if (((EntityPlayer) this.players.get(i)).world == this) {
                            ((EntityPlayer) this.players.get(i)).setPlayerWeather((!flag ? WeatherType.DOWNFALL : WeatherType.CLEAR), false);
                        }
                    }
                }
                for (int i = 0; i < this.players.size(); ++i) {
                    if (((EntityPlayer) this.players.get(i)).world == this) {
                        ((EntityPlayer) this.players.get(i)).updateWeather(this.o, this.p, this.q, this.r);
                    }
                }
                // CraftBukkit end
        """);
        source.replace("head WorldServer/a(T, double, double, double, int, double, double, double, double)", "before WorldServer/a(T, double, double, double, int, double, double, double, double)/j", """
                // CraftBukkit - visibility api support
                return sendParticles(null, t0, d0, d1, d2, i, d3, d4, d5, d6, false);
            }

            public <T extends ParticleParam> int sendParticles(EntityPlayer sender, T t0, double d0, double d1, double d2, int i, double d3, double d4, double d5, double d6, boolean force) {
                // Paper start - Particle API Expansion
                return sendParticles(players, sender, t0, d0, d1, d2, i, d3, d4, d5, d6, force);
            }
            public <T extends ParticleParam> int sendParticles(List<EntityHuman> receivers, EntityPlayer sender, T t0, double d0, double d1, double d2, int i, double d3, double d4, double d5, double d6, boolean force) {
                // Paper end
                PacketPlayOutWorldParticles packetplayoutworldparticles = new PacketPlayOutWorldParticles(t0, force, (float) d0, (float) d1, (float) d2, (float) d3, (float) d4, (float) d5, (float) d6, i);
                // CraftBukkit end
        """);
        source.replace("before WorldServer/a(T, double, double, double, int, double, double, double, double)/k", "after WorldServer/a(T, double, double, double, int, double, double, double, double)/call get", """
                for (EntityHuman entityhuman : receivers) { // Paper - Particle API Expansion
                    EntityPlayer entityplayer = (EntityPlayer) entityhuman; // Paper - Particle API Expansion
                    if (sender != null && !entityplayer.getBukkitEntity().canSee(sender.getBukkitEntity())) continue; // CraftBukkit
        """);
        source.replace("before WorldServer/a(T, double, double, double, int, double, double, double, double)/if", "after WorldServer/a(T, double, double, double, int, double, double, double, double)/call a", """
                    if (this.a(entityplayer, force, d0, d1, d2, packetplayoutworldparticles)) { // CraftBukkit
        """);
    }
}
