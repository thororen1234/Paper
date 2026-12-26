package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldServer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access Iterator", """
        import java.util.Date;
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
            boolean stopPhysicsEvent = false; // Paper
        """);
        source.replace("after WorldServer/manager", "after WorldServer/entitiesByUUID", """
            // private final Set<NextTickListEntry> nextTickListHash = Sets.newHashSet();
            private final HashTreeSet<NextTickListEntry> nextTickList = new HashTreeSet<NextTickListEntry>(); // CraftBukkit - HashTreeSet
            public final Map<UUID, Entity> entitiesByUUID = Maps.newHashMap(); // Paper
        """);
        source.replace("before WorldServer/<init>(MinecraftServer, IDataManager, WorldData, int, MethodProfiler)", "after WorldServer/<init>(MinecraftServer, IDataManager, WorldData, int, MethodProfiler)/call d", """
            // CraftBukkit start
            private static Throwable getAddToWorldStackTrace(Entity entity) {
                return new Throwable(entity + " Added to world at " + new Date());
            }
            public final int dimension;

            // Add env and gen to constructor
            public WorldServer(MinecraftServer minecraftserver, IDataManager idatamanager, WorldData worlddata, int i, MethodProfiler methodprofiler, org.bukkit.World.Environment env, org.bukkit.generator.ChunkGenerator gen) {
                super(idatamanager, worlddata, DimensionManager.a(env.getId()).d(), methodprofiler, false, gen, env);
                this.dimension = i;
                this.pvpMode = minecraftserver.getPVP();
                worlddata.world = this;
                // CraftBukkit end
        """);
        source.replace("after WorldServer/<init>(MinecraftServer, IDataManager, WorldData, int, MethodProfiler)/call n", "before WorldServer/<init>(MinecraftServer, IDataManager, WorldData, int, MethodProfiler)/call J", """
                this.portalTravelAgent = new org.bukkit.craftbukkit.CraftTravelAgent(this); // CraftBukkit
        """);
        source.insert("before WorldServer/b()/new ScoreboardServer", """
                if (getServer().getScoreboardManager() == null) { // CraftBukkit
        """);
        source.insert("before WorldServer/b()/new LootTableRegistry", """
                // CraftBukkit start
                } else {
                    this.scoreboard = getServer().getScoreboardManager().getMainScoreboard().getHandle();
                }
                // CraftBukkit end

        """);
        source.replace("after WorldServer/b()/new LootTableRegistry", "before WorldServer/b()/call B", """
                // CraftBukkit start
                if (this.dimension != 0) { // SPIGOT-3899 multiple worlds of advancements not supported
                    this.C = this.server.getAdvancementData();
                }
                if (this.C == null) {
                    this.C = new AdvancementDataWorld(new File(new File(this.dataManager.getDirectory(), "data"), "advancements"));
                }
                if (this.D == null) {
                    this.D = new CustomFunctionData(new File(new File(this.dataManager.getDirectory(), "data"), "functions"), this.server);
                }
                // CraftBukkit end
        """);
        source.insert("before WorldServer/b()/return", """
                // CraftBukkit start
                if (generator != null) {
                    getWorld().getPopulators().addAll(generator.getDefaultPopulators(getWorld()));
                }
                // CraftBukkit end

        """);
        source.insert("after WorldServer/b()", """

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
                    if (!(result instanceof BlockJukeBox.TileEntityRecordPlayer)) {
                        result = fixTileEntity(pos, type, result);
                    }
                } else if (type == Blocks.NOTEBLOCK) {
                    if (!(result instanceof TileEntityNote)) {
                        result = fixTileEntity(pos, type, result);
                    }
                } else if (type == Blocks.MOB_SPAWNER) {
                    if (!(result instanceof TileEntityMobSpawner)) {
                        result = fixTileEntity(pos, type, result);
                    }
                } else if ((type == Blocks.STANDING_SIGN) || (type == Blocks.WALL_SIGN)) {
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
                } else if (type == Blocks.SKULL) {
                    if (!(result instanceof TileEntitySkull)) {
                        result = fixTileEntity(pos, type, result);
                    }
                } else if (type == Blocks.DAYLIGHT_DETECTOR || type == Blocks.DAYLIGHT_DETECTOR_INVERTED) {
                    if (!(result instanceof TileEntityLightDetector)) {
                        result = fixTileEntity(pos, type, result);
                    }
                } else if (type == Blocks.POWERED_COMPARATOR || type == Blocks.UNPOWERED_COMPARATOR) {
                    if (!(result instanceof TileEntityComparator)) {
                        result = fixTileEntity(pos, type, result);
                    }
                } else if (type == Blocks.FLOWER_POT) {
                    if (!(result instanceof TileEntityFlowerPot)) {
                        result = fixTileEntity(pos, type, result);
                    }
                } else if (type == Blocks.STANDING_BANNER || type == Blocks.WALL_BANNER) {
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
                } else if (type == Blocks.BED) {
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
                        + "Bukkit will attempt to fix this, but there may be additional damage that we cannot recover.", new Object[]{pos.getX(), pos.getY(), pos.getZ(), org.bukkit.Material.getMaterial(Block.getId(type)).toString(), found});

                if (type instanceof ITileEntity) {
                    TileEntity replacement = ((ITileEntity) type).a(this, type.toLegacyData(this.getType(pos)));
                    replacement.world = this;
                    this.setTileEntity(pos, replacement);
                    return replacement;
                } else {
                    this.getServer().getLogger().severe("Don't know how to fix for this type... Can't do anything! :(");
                    return found;
                }
            }

            private boolean canSpawn(int x, int z) {
                if (this.generator != null) {
                    return this.generator.canSpawn(this.getWorld(), x, z);
                } else {
                    return this.worldProvider.canSpawn(x, z);
                }
            }
            // CraftBukkit end
        """);
        source.replace("before WorldServer/doTick()/call getType", "after WorldServer/doTick()/equal_to", """
                // CraftBukkit start - Only call spawner if we have players online and the world allows for mobs or animals
                long time = this.worldData.getTime();
                if (this.getGameRules().getBoolean("doMobSpawning") && this.worldData.getType() != WorldType.DEBUG_ALL_BLOCK_STATES && (this.allowMonsters || this.allowAnimals) && (this instanceof WorldServer && this.players.size() > 0)) {
                    timings.mobSpawn.startTiming(); // Spigot
                    this.spawnerCreature.a(this, this.allowMonsters && (this.ticksPerMonsterSpawns != 0 && time % this.ticksPerMonsterSpawns == 0L), this.allowAnimals && (this.ticksPerAnimalSpawns != 0 && time % this.ticksPerAnimalSpawns == 0L), this.worldData.getTime() % 400L == 0L);
                    timings.mobSpawn.stopTiming(); // Spigot
                    // CraftBukkit end
        """);
        source.insert("before WorldServer/doTick()/call c [1/7]", """
                timings.doChunkUnload.startTiming(); // Spigot
        """);
        source.insert("before WorldServer/doTick()/call c [3/7]", """
                timings.doChunkUnload.stopTiming(); // Spigot
        """);
        source.insert("before WorldServer/doTick()/boolean_literal", """
                timings.scheduledBlocks.startTiming(); // Paper
        """);
        source.insert("after WorldServer/doTick()/boolean_literal", """
                timings.scheduledBlocks.stopTiming(); // Paper
        """);
        source.insert("before WorldServer/doTick()/call j", """
                timings.chunkTicks.startTiming(); // Paper
        """);
        source.insert("after WorldServer/doTick()/call j", """
                timings.chunkTicks.stopTiming(); // Paper
        """);
        source.insert("before WorldServer/doTick()/call flush", """
                timings.doChunkMap.startTiming(); // Spigot
        """);
        source.insert("after WorldServer/doTick()/call flush", """
                timings.doChunkMap.stopTiming(); // Spigot
        """);
        source.insert("before WorldServer/doTick()/call tick", """
                timings.doVillages.startTiming(); // Spigot
        """);
        source.replace("after WorldServer/doTick()/call tick", "after WorldServer/doTick()/access siegeManager", """
                if (paperConfig.villageSiegesEnabled) { this.siegeManager.a(); } // Paper - Allow disabling village sieges
                timings.doVillages.stopTiming(); // Spigot
        """);
        source.insert("before WorldServer/doTick()/access portalTravelAgent", """
                timings.doPortalForcer.startTiming(); // Spigot
        """);
        source.insert("after WorldServer/doTick()/access portalTravelAgent", """
                timings.doPortalForcer.stopTiming(); // Spigot
        """);
        source.insert("before WorldServer/doTick()/call aq", """
                timings.doSounds.startTiming(); // Spigot
        """);
        source.insert("tail WorldServer/doTick()", """
                timings.doSounds.stopTiming(); // Spigot

                timings.doChunkGC.startTiming();// Spigot
                this.getWorld().processChunkGC(); // CraftBukkit
                timings.doChunkGC.stopTiming(); // Spigot
        """);
        source.replace("WorldServer/everyoneSleeping()/call isSleeping", """
                        } else if (entityhuman.isSleeping() || entityhuman.fauxSleeping) {
        """);
        source.replace("head WorldServer/c()", "before WorldServer/c()/call setStorm", "");
        source.replace("after WorldServer/c()/call setStorm", "before WorldServer/c()/call setThundering", """
                // CraftBukkit start
                // If we stop due to everyone sleeping we should reset the weather duration to some other random value.
                // Not that everyone ever manages to get the whole server to sleep at the same time....
                if (!this.worldData.hasStorm()) {
                    this.worldData.setWeatherDuration(0);
                }
                // CraftBukkit end
        """);
        source.insert("tail WorldServer/c()", """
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
        source.replace("before WorldServer/i()/if", "before WorldServer/i()/i", """
                if (spigotConfig.randomLightUpdates && !this.players.isEmpty()) { // Spigot
        """);
        source.insert("after WorldServer/j()/call b [4/7]", """
                        if ( !chunk.areNeighborsLoaded( 1 ) ) continue; // Spigot
        """);
        source.replace("WorldServer/j()/use flag1", """
                        // Paper - Disable thunder
                        if (!this.paperConfig.disableThunder && flag && flag1 && this.random.nextInt(100000) == 0) {
        """);
        source.replace("WorldServer/j()/double_literal", """
                                if (this.getGameRules().getBoolean("doMobSpawning") && this.random.nextDouble() < (double) difficultydamagescaler.b() * paperConfig.skeleHorseSpawnChance) {
        """);
        source.replace("WorldServer/j()/call addEntity", """
                                    this.addEntity(entityhorseskeleton, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.LIGHTNING); // CraftBukkit
        """);
        source.replace("before WorldServer/j()/if [5/11]", "before WorldServer/j()/plus [3/6]", """
                        if (!this.paperConfig.disableIceAndSnow && this.random.nextInt(16) == 0) { // Paper - Disable ice and snow
        """);
        source.replace("after WorldServer/j()/call v", "after WorldServer/j()/access ICE", """
                                org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockFormEvent(this, blockposition1, Blocks.ICE.getBlockData(), null); // CraftBukkit
        """);
        source.replace("after WorldServer/j()/call f", "after WorldServer/j()/access SNOW_LAYER", """
                                org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockFormEvent(this, blockposition, Blocks.SNOW_LAYER.getBlockData(), null); // CraftBukkit
        """);
        source.replace("before WorldServer/j()/call c [6/6]", "before WorldServer/j()/greater_than", """
                        timings.chunkTicksBlocks.startTiming(); // Paper
        """);
        source.insert("after WorldServer/j()/if [9/11]", """
                        timings.chunkTicksBlocks.stopTiming(); // Paper
        """);
        source.replace("before WorldServer/b(BlockPosition, Block)/return", "tail WorldServer/b(BlockPosition, Block)", """
                return this.nextTickList.contains(nextticklistentry); // CraftBukkit
        """);
        source.replace("before WorldServer/a(BlockPosition, Block, int, int)/call contains", "before WorldServer/a(BlockPosition, Block, int, int)/access nextTickList", """
                    // CraftBukkit - use nextTickList
                    if (!this.nextTickList.contains(nextticklistentry)) {
        """);
        source.replace("before WorldServer/b(BlockPosition, Block, int, int)/call contains", "before WorldServer/b(BlockPosition, Block, int, int)/access nextTickList", """
                // CraftBukkit - use nextTickList
                if (!this.nextTickList.contains(nextticklistentry)) {
        """);
        source.replace("head WorldServer/tickEntities()", "after WorldServer/tickEntities()/call isEmpty", """
                if (false && this.players.isEmpty()) { // CraftBukkit - this prevents entity cleanup, other issues on servers with no players
        """);
        source.insert("tail WorldServer/tickEntities()", """
                spigotConfig.currentPrimedTnt = 0; // Spigot
        """);
        source.replace("before WorldServer/a(boolean)/if [2/6]", "before WorldServer/a(boolean)/new IllegalStateException", """
                    if (false) { // CraftBukkit
        """);
        source.replace("head WorldServer/a(boolean)/block [6/14]", "tail WorldServer/a(boolean)/block [6/14]", """
                            // CraftBukkit start - If the server has too much to process over time, try to alleviate that
                            if (i > 20 * 65536) {
                                i = i / 20;
                            } else {
                                i = 65536;
                            }
                            // CraftBukkit end
        """);
        source.insert("before WorldServer/a(boolean)/nextticklistentry", """
                        timings.scheduledBlocksCleanup.startTiming(); // Paper
        """);
        source.insert("before WorldServer/a(boolean)/call remove [1/3]", """
                            // CraftBukkit - use nextTickList
        """);
        source.replace("after WorldServer/a(boolean)/call remove [1/3]", "before WorldServer/a(boolean)/call add", """
                            // this.nextTickListHash.remove(nextticklistentry);
        """);
        source.insert("after WorldServer/a(boolean)/for_loop", """
                        timings.scheduledBlocksCleanup.stopTiming(); // Paper
        """);
        source.insert("after WorldServer/a(boolean)/iterator", """
                        timings.scheduledBlocksTicking.startTiming(); // Paper
        """);
        source.insert("after WorldServer/a(boolean)/iblockdata", """
                                co.aikar.timings.Timing timing = iblockdata.getBlock().getTiming(); // Paper
                                timing.startTiming(); // Paper
        """);
        source.insert("before WorldServer/a(boolean)/use World", """
                                        stopPhysicsEvent = !paperConfig.firePhysicsEventForRedstone && (iblockdata.getBlock() instanceof BlockDiodeAbstract || iblockdata.getBlock() instanceof BlockRedstoneTorch); // Paper
        """);
        source.replace("after WorldServer/a(boolean)/new ReportedException", "after WorldServer/a(boolean)/try", """
                                    } finally { stopPhysicsEvent = false; } // Paper
        """);
        source.insert("after WorldServer/a(boolean)/if [6/6]", """
                                timing.stopTiming(); // Paper
        """);
        source.insert("after WorldServer/a(boolean)/while_loop", """
                        timings.scheduledBlocksTicking.stopTiming(); // Paper
        """);
        source.replace("WorldServer/a(StructureBoundingBox, boolean)/access nextTickListHash", """
                                    // this.nextTickListHash.remove(nextticklistentry); // CraftBukkit - removed
        """);
        source.insert("before WorldServer/entityJoinedWorld(Entity, boolean)", """
            /* CraftBukkit start - We prevent spawning in general, so this butchering is not needed
        """);
        source.insert("after WorldServer/entityJoinedWorld(Entity, boolean)", """
            // CraftBukkit end */
        """);
        source.replace("before WorldServer/n()/return", "tail WorldServer/n()", """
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

                return new ChunkProviderServer(this, ichunkloader, new co.aikar.timings.TimedChunkGenerator(this, gen)); // Paper
                // CraftBukkit end
            }

            public List<TileEntity> getTileEntities(int i, int j, int k, int l, int i1, int j1) {
                ArrayList arraylist = Lists.newArrayList();

                // CraftBukkit start - Get tile entities from chunks instead of world
                for (int chunkX = (i >> 4); chunkX <= ((l - 1) >> 4); chunkX++) {
                    for (int chunkZ = (k >> 4); chunkZ <= ((j1 - 1) >> 4); chunkZ++) {
                        Chunk chunk = getChunkAt(chunkX, chunkZ);
                        if (chunk == null) {
                            continue;
                        }
                        for (Object te : chunk.tileEntities.values()) {
                            TileEntity tileentity = (TileEntity) te;
                            if ((tileentity.position.getX() >= i) && (tileentity.position.getY() >= j) && (tileentity.position.getZ() >= k) && (tileentity.position.getX() < l) && (tileentity.position.getY() < i1) && (tileentity.position.getZ() < j1)) {
                                arraylist.add(tileentity);
                            }
                        }
                    }
                }
                /*
                for (int k1 = 0; k1 < this.tileEntityList.size(); ++k1) {
                    TileEntity tileentity = (TileEntity) this.tileEntityList.get(k1);
                    BlockPosition blockposition = tileentity.getPosition();

                    if (blockposition.getX() >= i && blockposition.getY() >= j && blockposition.getZ() >= k && blockposition.getX() < l && blockposition.getY() < i1 && blockposition.getZ() < j1) {
                        arraylist.add(tileentity);
                    }
                }
                */
                // CraftBukkit end

                return arraylist;
        """);
        source.insert("before WorldServer/b(WorldSettings)/not_equal_to", """
                    // CraftBukkit start
                    if (this.generator != null) {
                        Random rand = new Random(this.getSeed());
                        org.bukkit.Location spawn = this.generator.getFixedSpawnLocation(((WorldServer) this).getWorld(), rand);

                        if (spawn != null) {
                            if (spawn.getWorld() != ((WorldServer) this).getWorld()) {
                                throw new IllegalStateException("Cannot set spawn point for " + this.worldData.getName() + " to be in another world (" + spawn.getWorld().getName() + ")");
                            } else {
                                this.worldData.setSpawn(new BlockPosition(spawn.getBlockX(), spawn.getBlockY(), spawn.getBlockZ()));
                                this.isLoading = false;
                                return;
                            }
                        }
                    }
                    // CraftBukkit end

        """);
        source.replace("before WorldServer/b(WorldSettings)/while_loop", "after WorldServer/b(WorldSettings)/call canSpawn", """
                    while (!this.canSpawn(i, k)) { // CraftBukkit - use our own canSpawn
        """);
        source.insert("after WorldServer/save(boolean, IProgressUpdate)/call e", """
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
        source.replace("WorldServer/save(boolean, IProgressUpdate)/arraylist", """
                    timings.worldSaveChunks.stopTiming(); // Paper
                    // CraftBukkit - ArrayList -> Collection
                    /* //Paper start Collection arraylist = chunkproviderserver.a();
        """);
        source.replace("after WorldServer/save(boolean, IProgressUpdate)/if [4/4]", "tail WorldServer/save(boolean, IProgressUpdate)/block [2/6]", """
                    }*/
                    // Paper end
                    timings.worldSave.stopTiming(); // Paper
        """);
        source.insert("head WorldServer/a()", """
                timings.worldSaveLevel.startTiming(); // Paper
        """);
        source.insert("before WorldServer/a()/call getSize", """
                // CraftBukkit start - Save secondary data for nether/end
                if (this instanceof SecondaryWorldServer) {
                    ((SecondaryWorldServer) this).c();
                }
                // CraftBukkit end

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
        source.replace("after WorldServer/j(Entity)/access dead", "after WorldServer/j(Entity)/call a [1/2]", """
                    if (DEBUG_ENTITIES) {
                        WorldServer.a.warn("Tried to add entity {} but it was marked as removed already", EntityTypes.a(entity)); // CraftBukkit // Paper
                        getAddToWorldStackTrace(entity).printStackTrace();
                    }
        """);
        source.replace("before WorldServer/j(Entity)/call contains", "before WorldServer/j(Entity)/call remove", """
                        if (this.f.contains(entity1) || entity1.dead) { // Paper - if dupe is dead, overwrite
        """);
        source.replace("after WorldServer/j(Entity)/instance_of", "after WorldServer/j(Entity)/call a [2/2]", """
                                if (entity.world.paperConfig.duplicateUUIDMode != com.destroystokyo.paper.PaperWorldConfig.DuplicateUUIDMode.NOTHING) {
                                    if (DEBUG_ENTITIES) {
                                        WorldServer.a.error("Keeping entity {} that already exists with UUID {}", entity1, uuid.toString()); // CraftBukkit // Paper
                                        WorldServer.a.error("Duplicate entity {} will not be added to the world. See paper.yml duplicate-uuid-resolver and set this to either regen, delete or nothing to get rid of this message", entity); // Paper

                                        if (entity1.addedToWorldStack != null) {
                                            entity1.addedToWorldStack.printStackTrace();
                                        }
                                        getAddToWorldStackTrace(entity).printStackTrace();
                                    }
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
                    if (DEBUG_ENTITIES) {
                        logger.error("Overwrote an existing entity " + old + " with " + entity);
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
        source.insert("head WorldServer/strikeLightning(Entity)", """
                // CraftBukkit start
                LightningStrikeEvent lightning = new LightningStrikeEvent(this.getWorld(), (org.bukkit.entity.LightningStrike) entity.getBukkitEntity());
                this.getServer().getPluginManager().callEvent(lightning);

                if (lightning.isCancelled()) {
                    return false;
                }
                // CraftBukkit end
        """);
        source.replace("WorldServer/strikeLightning(Entity)/type_cast", """
                    this.server.getPlayerList().sendPacketNearby((EntityHuman) null, entity.locX, entity.locY, entity.locZ, 512.0D, this, new PacketPlayOutSpawnEntityWeather(entity)); // CraftBukkit - Use dimension, // Paper - use world instead of dimension
        """);
        source.insert("head WorldServer/createExplosion(Entity, double, double, double, float, boolean, boolean)", """
                // CraftBukkit start
                Explosion explosion = super.createExplosion(entity, d0, d1, d2, f, flag, flag1);

                if (explosion.wasCanceled) {
                    return explosion;
                }

                /* Remove
        """);
        source.insert("after WorldServer/createExplosion(Entity, double, double, double, float, boolean, boolean)/boolean_literal", """
                */
                // CraftBukkit end - TODO: Check if explosions are still properly implemented
        """);
        source.replace("WorldServer/aq()/call d", """
                            // CraftBukkit - this.worldProvider.dimension -> this.dimension, // Paper - dimension -> world
                            this.server.getPlayerList().sendPacketNearby((EntityHuman) null, (double) blockactiondata.a().getX(), (double) blockactiondata.a().getY(), (double) blockactiondata.a().getZ(), 64.0D, this, new PacketPlayOutBlockAction(blockactiondata.a(), blockactiondata.d(), blockactiondata.b(), blockactiondata.c()));
        """);
        source.insert("after WorldServer/t()/call t", """
                /* CraftBukkit start
        """);
        source.insert("after WorldServer/t()/if [3/4]", """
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
                        ((EntityPlayer) this.players.get(i)).updateWeather(this.n, this.o, this.p, this.q);
                    }
                }
                // CraftBukkit end
        """);
        source.insert("head WorldServer/a(EnumParticle, boolean, double, double, double, int, double, double, double, double, int[])", """
                // CraftBukkit - visibility api support
                sendParticles(null, enumparticle, flag, d0, d1, d2, i, d3, d4, d5, d6, aint);
            }

            // Paper start - Particle API Expansion
            public void sendParticles(EntityPlayer sender, EnumParticle enumparticle, boolean flag, double d0, double d1, double d2, int i, double d3, double d4, double d5, double d6, int... aint) {
                sendParticles(this.players, sender, enumparticle, flag, d0, d1, d2, i, d3, d4, d5, d6, aint);
            }
            public void sendParticles(List<? extends EntityHuman> receivers, EntityPlayer sender, EnumParticle enumparticle, boolean flag, double d0, double d1, double d2, int i, double d3, double d4, double d5, double d6, int... aint) {
                // Paper end
                // CraftBukkit end
        """);
        source.replace("before WorldServer/a(EnumParticle, boolean, double, double, double, int, double, double, double, double, int[])/j", "after WorldServer/a(EnumParticle, boolean, double, double, double, int, double, double, double, double, int[])/call get", """
                for (EntityHuman entityhuman : receivers) { // Paper - Particle API Expansion
                    EntityPlayer entityplayer = (EntityPlayer) entityhuman; // Paper - Particle API Expansion
                    if (sender != null && !entityplayer.getBukkitEntity().canSee(sender.getBukkitEntity())) continue; // CraftBukkit
                    BlockPosition blockposition = entityplayer.getChunkCoordinates();
                    double d7 = blockposition.distanceSquared(d0, d1, d2);

        """);
    }
}
