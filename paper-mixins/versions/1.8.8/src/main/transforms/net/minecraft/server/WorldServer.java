package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldServer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before WorldServer", """
        // CraftBukkit start
        import java.util.*;
        import java.util.logging.Level;

        import org.bukkit.WeatherType;
        import org.bukkit.block.BlockState;
        import org.bukkit.craftbukkit.util.LongHash;
        import org.bukkit.craftbukkit.util.HashTreeSet;

        import org.bukkit.event.block.BlockFormEvent;
        import org.bukkit.event.weather.LightningStrikeEvent;
        // CraftBukkit end

        """);
        source.replace("before WorldServer/L", "after WorldServer/M", """
            // private final Set<NextTickListEntry> L = Sets.newHashSet(); // PAIL: Rename nextTickListHash
            private final HashTreeSet<NextTickListEntry> M = new HashTreeSet<NextTickListEntry>(); // CraftBukkit - HashTreeSet // PAIL: Rename nextTickList
        """);
        source.replace("before WorldServer/<init>(MinecraftServer, IDataManager, WorldData, int, MethodProfiler)", "after WorldServer/<init>(MinecraftServer, IDataManager, WorldData, int, MethodProfiler)/call super", """
            // CraftBukkit start
            public final int dimension;

            // Add env and gen to constructor
            public WorldServer(MinecraftServer minecraftserver, IDataManager idatamanager, WorldData worlddata, int i, MethodProfiler methodprofiler, org.bukkit.World.Environment env, org.bukkit.generator.ChunkGenerator gen) {
                super(idatamanager, worlddata, WorldProvider.byDimension(env.getId()), methodprofiler, false, gen, env);
                this.dimension = i;
                this.pvpMode = minecraftserver.getPVP();
                worlddata.world = this;
                // CraftBukkit end
        """);
        source.replace("after WorldServer/<init>(MinecraftServer, IDataManager, WorldData, int, MethodProfiler)/new EntityTracker", "after WorldServer/<init>(MinecraftServer, IDataManager, WorldData, int, MethodProfiler)/new PlayerChunkMap", """
                this.manager = new PlayerChunkMap(this, spigotConfig.viewDistance); // Spigot
        """);
        source.replace("after WorldServer/<init>(MinecraftServer, IDataManager, WorldData, int, MethodProfiler)/call k", "before WorldServer/<init>(MinecraftServer, IDataManager, WorldData, int, MethodProfiler)/call B", """
                this.Q = ((org.bukkit.craftbukkit.CraftTravelAgent) new org.bukkit.craftbukkit.CraftTravelAgent(this).setSearchRadius(paperSpigotConfig.portalSearchRadius)); // CraftBukkit // Paper - configurable search radius
        """);
        source.insert("before WorldServer/b()/new ScoreboardServer", """
                if (getServer().getScoreboardManager() == null) { // CraftBukkit
        """);
        source.insert("before WorldServer/b()/call C", """
                // CraftBukkit start
                } else {
                    this.scoreboard = getServer().getScoreboardManager().getMainScoreboard().getHandle();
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
                }

                return result;
            }

            private TileEntity fixTileEntity(BlockPosition pos, Block type, TileEntity found) {
                this.getServer().getLogger().log(Level.SEVERE, "Block at {0},{1},{2} is {3} but has {4}" + ". "
                        + "Bukkit will attempt to fix this, but there may be additional damage that we cannot recover.", new Object[]{pos.getX(), pos.getY(), pos.getZ(), org.bukkit.Material.getMaterial(Block.getId(type)).toString(), found});

                if (type instanceof IContainer) {
                    TileEntity replacement = ((IContainer) type).a(this, type.toLegacyData(this.getType(pos)));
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
        source.replace("before WorldServer/doTick()/call a [1/6]", "after WorldServer/doTick()/equal_to", """
                // CraftBukkit start - Only call spawner if we have players online and the world allows for mobs or animals
                long time = this.worldData.getTime();
                if (this.getGameRules().getBoolean("doMobSpawning") && this.worldData.getType() != WorldType.DEBUG_ALL_BLOCK_STATES && (this.allowMonsters || this.allowAnimals) && (this instanceof WorldServer && this.players.size() > 0)) {
                    timings.mobSpawn.startTiming(); // Spigot
                    this.R.a(this, this.allowMonsters && (this.ticksPerMonsterSpawns != 0 && time % this.ticksPerMonsterSpawns == 0L), this.allowAnimals && (this.ticksPerAnimalSpawns != 0 && time % this.ticksPerAnimalSpawns == 0L), this.worldData.getTime() % 400L == 0L);
                    timings.mobSpawn.stopTiming(); // Spigot
                    // CraftBukkit end
        """);
        source.replace("after WorldServer/doTick()/if [4/6]", "before WorldServer/doTick()/call c [1/7]", """
                // CraftBukkit end
                timings.doChunkUnload.startTiming(); // Spigot
        """);
        source.insert("before WorldServer/doTick()/call c [3/7]", """
                timings.doChunkUnload.stopTiming(); // Spigot
        """);
        source.insert("before WorldServer/doTick()/boolean_literal", """
                timings.scheduledBlocks.startTiming(); // Spigot
        """);
        source.insert("after WorldServer/doTick()/boolean_literal", """
                timings.scheduledBlocks.stopTiming(); // Spigot
        """);
        source.insert("before WorldServer/doTick()/call h", """
                timings.chunkTicks.startTiming(); // Spigot
        """);
        source.insert("after WorldServer/doTick()/call h", """
                timings.chunkTicks.stopTiming(); // Spigot
                spigotConfig.antiXrayInstance.flushUpdates(this); // PaperSpigot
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
        source.insert("after WorldServer/doTick()/access siegeManager", """
                timings.doVillages.stopTiming(); // Spigot
        """);
        source.insert("before WorldServer/doTick()/access Q", """
                timings.doPortalForcer.startTiming(); // Spigot
        """);
        source.insert("after WorldServer/doTick()/access Q", """
                timings.doPortalForcer.stopTiming(); // Spigot
        """);
        source.insert("before WorldServer/doTick()/call ak", """
                timings.doSounds.startTiming(); // Spigot
        """);
        source.insert("tail WorldServer/doTick()", """

                this.getWorld().processChunkGC(); // CraftBukkit
                timings.doChunkGC.stopTiming(); // Spigot
        """);
        source.replace("WorldServer/everyoneSleeping()/call isSleeping", """
                        } else if (entityhuman.isSleeping() || entityhuman.fauxSleeping) {
        """);
        source.replace("head WorldServer/ag()", "before WorldServer/ag()/call setStorm", "");
        source.replace("after WorldServer/ag()/call setStorm", "before WorldServer/ag()/call setThundering", """
                // CraftBukkit start
                // If we stop due to everyone sleeping we should reset the weather duration to some other random value.
                // Not that everyone ever manages to get the whole server to sleep at the same time....
                if (!this.worldData.hasStorm()) {
                    this.worldData.setWeatherDuration(0);
                }
                // CraftBukkit end
        """);
        source.insert("tail WorldServer/ag()", """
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
        source.replace("WorldServer/h()/iterator", """
                    // Spigot start
                   gnu.trove.iterator.TLongShortIterator iterator = this.chunkTickList.iterator();
        """);
        source.replace("WorldServer/h()/chunkcoordintpair", """
                        iterator.advance();
                        long chunkCoord = iterator.key();
        """);
        source.replace("WorldServer/h()/use chunkcoordintpair", """
                        this.getChunkAt(World.keyToX( chunkCoord ), World.keyToZ( chunkCoord )).b(false);
                        // Spigot end
        """);
        source.replace("before WorldServer/h()/iterator1", "after WorldServer/h()/l", """
                    // CraftBukkit start
                    //for (Iterator iterator1 = this.chunkTickList.iterator(); iterator1.hasNext(); this.methodProfiler.b()) {
                    //    ChunkCoordIntPair chunkcoordintpair1 = (ChunkCoordIntPair) iterator1.next();
                    //    int k = chunkcoordintpair1.x * 16;
                    //    int l = chunkcoordintpair1.z * 16;
                    // Spigot start
                    for (gnu.trove.iterator.TLongShortIterator iter = chunkTickList.iterator(); iter.hasNext(); )
                    {
                        iter.advance();
                        long chunkCoord = iter.key();
                        int chunkX = World.keyToX( chunkCoord );
                        int chunkZ = World.keyToZ( chunkCoord );
                        // If unloaded, or in procedd of being unloaded, drop it
                        if ( ( !this.chunkProvider.isChunkLoaded( chunkX, chunkZ ) ) || ( this.chunkProviderServer.unloadQueue.contains( chunkX, chunkZ ) ) )
                        {
                            iter.remove();
                            continue;
                        }
                        // Spigot end
                        // ChunkCoordIntPair chunkcoordintpair = (ChunkCoordIntPair) iterator.next();
                        int k = chunkX * 16;
                        int l = chunkZ * 16;
        """);
        source.replace("WorldServer/h()/chunk", """
                        Chunk chunk = this.getChunkAt(chunkX, chunkZ);
                        // CraftBukkit end
        """);
        source.replace("WorldServer/h()/call R", """
                        if (!this.paperSpigotConfig.disableThunder && this.random.nextInt(100000) == 0 && this.S() && this.R()) { // PaperSpigot - Disable thunder
        """);
        source.replace("before WorldServer/h()/if [4/10]", "head WorldServer/h()/block [8/16]", """
                        if (!this.paperSpigotConfig.disableIceAndSnow && this.random.nextInt(16) == 0) { // PaperSpigot - Disable ice and snow
        """);
        source.replace("after WorldServer/h()/call w", "after WorldServer/h()/access ICE", """
                                // CraftBukkit start
                                BlockState blockState = this.getWorld().getBlockAt(blockposition1.getX(), blockposition1.getY(), blockposition1.getZ()).getState();
                                blockState.setTypeId(Block.getId(Blocks.ICE));

                                BlockFormEvent iceBlockForm = new BlockFormEvent(blockState.getBlock(), blockState);
                                this.getServer().getPluginManager().callEvent(iceBlockForm);
                                if (!iceBlockForm.isCancelled()) {
                                    blockState.update(true);
                                }
                                // CraftBukkit end
        """);
        source.replace("after WorldServer/h()/call f", "after WorldServer/h()/access SNOW_LAYER", """
                                // CraftBukkit start
                                BlockState blockState = this.getWorld().getBlockAt(blockposition.getX(), blockposition.getY(), blockposition.getZ()).getState();
                                blockState.setTypeId(Block.getId(Blocks.SNOW_LAYER));

                                BlockFormEvent snow = new BlockFormEvent(blockState.getBlock(), blockState);
                                this.getServer().getPluginManager().callEvent(snow);
                                if (!snow.isCancelled()) {
                                    blockState.update(true);
                                }
                                // CraftBukkit end
        """);
        source.insert("before WorldServer/h()/call getGameRules", """
                        timings.chunkTicksBlocks.startTiming(); // Spigot
        """);
        source.insert("after WorldServer/h()/if [8/10]", """
                        timings.chunkTicksBlocks.stopTiming(); // Spigot
        """);
        source.insert("tail WorldServer/h()", """
                // Spigot Start
                if ( spigotConfig.clearChunksOnTick )
                {
                    chunkTickList.clear();
                }
                // Spigot End
        """);
        source.replace("before WorldServer/a(BlockPosition, Block, int, int)/call contains", "before WorldServer/a(BlockPosition, Block, int, int)/access M", """
                    // CraftBukkit - use M, PAIL: Rename nextTickList
                    if (!this.M.contains(nextticklistentry)) {
        """);
        source.replace("before WorldServer/b(BlockPosition, Block, int, int)/call contains", "before WorldServer/b(BlockPosition, Block, int, int)/access M", """
                // CraftBukkit - use M, PAIL: Rename nextTickList
                if (!this.M.contains(nextticklistentry)) {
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
        source.insert("before WorldServer/a(boolean)/if [3/6]", """
                        // PaperSpigot start - No, stop doing this, it affects things like redstone
                        /*
        """);
        source.replace("head WorldServer/a(boolean)/block [6/14]", "tail WorldServer/a(boolean)/block [6/14]", """
                            // CraftBukkit start - If the server has too much to process over time, try to alleviate that
                            if (i > 20 * 1000) {
                                i = i / 20;
                            } else {
                                i = 1000;
                            }
                            // CraftBukkit end
                        */
                        if (i > paperSpigotConfig.tickNextTickCap) {
                            i = paperSpigotConfig.tickNextTickCap;
        """);
        source.insert("after WorldServer/a(boolean)/if [3/6]", """
                        // PaperSpigot end
        """);
        source.insert("before WorldServer/a(boolean)/nextticklistentry", """
                        timings.scheduledBlocksCleanup.startTiming(); // Spigot
        """);
        source.insert("before WorldServer/a(boolean)/call remove [1/3]", """
                            // CraftBukkit - use M, PAIL: Rename nextTickList
        """);
        source.replace("after WorldServer/a(boolean)/call remove [1/3]", "before WorldServer/a(boolean)/call add", "");
        source.insert("after WorldServer/a(boolean)/for_loop", """
                        timings.scheduledBlocksCleanup.stopTiming(); // Spigot

                        // PaperSpigot start - Allow redstone ticks to bypass the tickNextTickListCap
                        if (paperSpigotConfig.tickNextTickListCapIgnoresRedstone) {
                            Iterator<NextTickListEntry> iterator = this.M.iterator();
                            while (iterator.hasNext()) {
                                NextTickListEntry next = iterator.next();
                                if (!flag && next.b > this.worldData.getTime()) {
                                    break;
                                }

                                if (next.a().isPowerSource() || next.a() instanceof IContainer) {
                                    iterator.remove();
                                    this.V.add(next);
                                }
                            }
                        }
                        // PaperSpigot end
        """);
        source.insert("before WorldServer/a(boolean)/iterator", """
                        timings.scheduledBlocksTicking.startTiming(); // Spigot
        """);
        source.insert("after WorldServer/a(boolean)/iblockdata", """
                                co.aikar.timings.Timing timing = iblockdata.getBlock().getTiming(); // Spigot
                                timing.startTiming(); // Spigot
        """);
        source.insert("after WorldServer/a(boolean)/if [6/6]", """
                                timing.stopTiming(); // Spigot
        """);
        source.insert("after WorldServer/a(boolean)/while_loop", """
                        timings.scheduledBlocksTicking.stopTiming(); // Spigot
        """);
        source.replace("after WorldServer/a(StructureBoundingBox, boolean)/use flag", "after WorldServer/a(StructureBoundingBox, boolean)/access L", """
                                // CraftBukkit - use M
        """);
        source.insert("before WorldServer/entityJoinedWorld(Entity, boolean)", """
            /* CraftBukkit start - We prevent spawning in general, so this butchering is not needed
        """);
        source.insert("after WorldServer/entityJoinedWorld(Entity, boolean)", """
            // CraftBukkit end */
        """);
        source.replace("before WorldServer/k()/assignment", "before WorldServer/k()/return", """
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

                this.chunkProviderServer = new ChunkProviderServer(this, ichunkloader, gen);
                // CraftBukkit end
        """);
        source.insert("before WorldServer/getTileEntities(int, int, int, int, int, int)/k1", """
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
        """);
        source.insert("after WorldServer/getTileEntities(int, int, int, int, int, int)/for_loop", """
                */
                // CraftBukkit end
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
        source.insert("after WorldServer/save(boolean, IProgressUpdate)/call canSave", """
                    org.bukkit.Bukkit.getPluginManager().callEvent(new org.bukkit.event.world.WorldSaveEvent(getWorld())); // CraftBukkit
        """);
        source.replace("WorldServer/save(boolean, IProgressUpdate)/arraylist", """
                    // CraftBukkit - ArrayList -> Collection
                    Collection arraylist = this.chunkProviderServer.a();
        """);
        source.insert("after WorldServer/a()/call i", """
                // CraftBukkit start - save worldMaps once, rather than once per shared world
                if (!(this instanceof SecondaryWorldServer)) {
                    this.worldMaps.a();
                }
        """);
        source.replace("after WorldServer/a()/call t", "tail WorldServer/a()", """
                // CraftBukkit end
        """);
        source.insert("head WorldServer/strikeLightning(Entity)", """
                // CraftBukkit start
                LightningStrikeEvent lightning = new LightningStrikeEvent(this.getWorld(), (org.bukkit.entity.LightningStrike) entity.getBukkitEntity());
                this.getServer().getPluginManager().callEvent(lightning);

                if (lightning.isCancelled()) {
                    return false;
                }
        """);
        source.replace("after WorldServer/strikeLightning(Entity)/parenthesized", "after WorldServer/strikeLightning(Entity)/double_literal", """
                    this.server.getPlayerList().sendPacketNearby(entity.locX, entity.locY, entity.locZ, 512.0D, dimension, new PacketPlayOutSpawnEntityWeather(entity));
                    // CraftBukkit end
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
        source.replace("WorldServer/ak()/call d", """
                            // CraftBukkit - this.worldProvider.dimension -> this.dimension
                            this.server.getPlayerList().sendPacketNearby((double) blockactiondata.a().getX(), (double) blockactiondata.a().getY(), (double) blockactiondata.a().getZ(), 64.0D, dimension, new PacketPlayOutBlockAction(blockactiondata.a(), blockactiondata.d(), blockactiondata.b(), blockactiondata.c()));
        """);
        source.insert("after WorldServer/p()/call p", """
                /* CraftBukkit start
        """);
        source.insert("after WorldServer/p()/if [3/4]", """
                // */
                if (flag != this.S()) {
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
        source.insert("head WorldServer/a(EnumParticle, boolean, double, double, double, int, double, double, double, double, int[])", """
                // CraftBukkit - visibility api support
                sendParticles(null, enumparticle, flag, d0, d1, d2, i, d3, d4, d5, d6, aint);
            }

            public void sendParticles(EntityPlayer sender, EnumParticle enumparticle, boolean flag, double d0, double d1, double d2, int i, double d3, double d4, double d5, double d6, int... aint) {
                // CraftBukkit end
        """);
        source.insert("after WorldServer/a(EnumParticle, boolean, double, double, double, int, double, double, double, double, int[])/call get", """
                    if (sender != null && !entityplayer.getBukkitEntity().canSee(sender.getBukkitEntity())) continue; // CraftBukkit
        """);
    }
}
