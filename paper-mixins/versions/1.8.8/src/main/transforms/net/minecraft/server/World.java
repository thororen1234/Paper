package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class World implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access Lists", """
        import com.google.common.collect.Maps;
        """);
        source.replace("after access Sets", "after access UUID", """
        import org.bukkit.Bukkit;
        import org.bukkit.block.BlockState;
        import org.bukkit.craftbukkit.CraftServer;
        import org.bukkit.craftbukkit.CraftWorld;
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.craftbukkit.util.CraftMagicNumbers;
        import org.bukkit.craftbukkit.util.LongHashSet;
        import org.bukkit.event.block.BlockCanBuildEvent;
        import org.bukkit.event.block.BlockPhysicsEvent;
        import org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason;
        import org.bukkit.generator.ChunkGenerator;
        import co.aikar.timings.SpigotTimings;

        import java.util.*;
        """);
        source.insert("after access Callable", """

        // PaperSpigot start
        import java.util.concurrent.ExecutorService;
        import java.util.concurrent.Executors;
        import com.google.common.util.concurrent.ThreadFactoryBuilder;
        import org.github.paperspigot.event.ServerExceptionEvent;
        import org.github.paperspigot.exception.ServerInternalException;
        // PaperSpigot end

        // CraftBukkit start
        // CraftBukkit end
        """);
        source.replace("after World/e", "after World/h", """
            // Spigot start - guard entity list from removals
            public final List<Entity> entityList = new java.util.ArrayList<Entity>()
            {
                @Override
                public Entity remove(int index)
                {
                    guard();
                    return super.remove( index );
                }

                @Override
                public boolean remove(Object o)
                {
                    guard();
                    return super.remove( o );
                }

                private void guard()
                {
                    if ( guardEntityList )
                    {
                        throw new java.util.ConcurrentModificationException();
                    }
                }
            };
            // Spigot end
            protected final Set<Entity> g = Sets.newHashSet(); // Paper
            //public final List<TileEntity> h = Lists.newArrayList(); // PaperSpigot - Remove unused list
        """);
        source.replace("after World/b", "after World/c", """
            private final Set<TileEntity> c = Sets.newHashSet(); // Paper
        """);
        source.replace("after World/random", "before World/u", """
            public WorldProvider worldProvider; // CraftBukkit - remove final
        """);
        source.replace("World/worldData", """
            public WorldData worldData; // CraftBukkit - public
        """);
        source.replace("after World/isLoading", "after World/worldMaps", """
            public PersistentCollection worldMaps; // CraftBukkit - public
        """);
        source.replace("after World/K", "after World/scoreboard", """
            public Scoreboard scoreboard = new Scoreboard(); // CraftBukkit - public
        """);
        source.replace("after World/isClientSide", "before World/L", """
            // CraftBukkit - longhashset
            // protected LongHashSet chunkTickList = new LongHashSet(); // Spigot
        """);
        source.replace("after World/L", "before World/M", """
            public boolean allowMonsters; // CraftBukkit - public
            public boolean allowAnimals; // CraftBukkit - public
        """);
        source.replace("before World/<init>(IDataManager, WorldData, WorldProvider, MethodProfiler, boolean)", "head World/<init>(IDataManager, WorldData, WorldProvider, MethodProfiler, boolean)", """
            // CraftBukkit start Added the following
            private final CraftWorld world;
            public boolean pvpMode;
            public boolean keepSpawnInMemory = true;
            public ChunkGenerator generator;

            public boolean captureBlockStates = false;
            public boolean captureTreeGeneration = false;
            public ArrayList<BlockState> capturedBlockStates= new ArrayList<BlockState>(){
                @Override
                public boolean add( BlockState blockState ) {
                    Iterator<BlockState> blockStateIterator = this.iterator();
                    while( blockStateIterator.hasNext() ) {
                        BlockState blockState1 = blockStateIterator.next();
                        if ( blockState1.getLocation().equals( blockState.getLocation() ) ) {
                            return false;
                        }
                    }

                    return super.add( blockState );
                }
            };
            public long ticksPerAnimalSpawns;
            public long ticksPerMonsterSpawns;
            public boolean populating;
            private int tickPosition;

            // Spigot start
            private boolean guardEntityList;
            protected final gnu.trove.map.hash.TLongShortHashMap chunkTickList;
            protected float growthOdds = 100;
            protected float modifiedOdds = 100;
            private final byte chunkTickRadius;
            public static boolean haveWeSilencedAPhysicsCrash;
            public static String blockLocation;
            private org.spigotmc.TickLimiter entityLimiter;
            private org.spigotmc.TickLimiter tileLimiter;
            private int tileTickPosition;
            public ExecutorService lightingExecutor = Executors.newSingleThreadExecutor(new ThreadFactoryBuilder().setNameFormat("PaperSpigot - Lighting Thread").build()); // PaperSpigot - Asynchronous lighting updates
            public final Map<Explosion.CacheKey, Float> explosionDensityCache = new HashMap<Explosion.CacheKey, Float>(); // PaperSpigot - Optimize explosions

            public static long chunkToKey(int x, int z)
            {
                long k = ( ( ( (long) x ) & 0xFFFF0000L ) << 16 ) | ( ( ( (long) x ) & 0x0000FFFFL ) << 0 );
                k |= ( ( ( (long) z ) & 0xFFFF0000L ) << 32 ) | ( ( ( (long) z ) & 0x0000FFFFL ) << 16 );
                return k;
            }

            public static int keyToX(long k)
            {
                return (int) ( ( ( k >> 16 ) & 0xFFFF0000 ) | ( k & 0x0000FFFF ) );
            }

            public static int keyToZ(long k)
            {
                return (int) ( ( ( k >> 32 ) & 0xFFFF0000L ) | ( ( k >> 16 ) & 0x0000FFFF ) );
            }
            // Spigot end

            public final org.spigotmc.SpigotWorldConfig spigotConfig; // Spigot

            public final org.github.paperspigot.PaperSpigotWorldConfig paperSpigotConfig; // PaperSpigot

            public final co.aikar.timings.WorldTimingsHandler timings; // Spigot

            public CraftWorld getWorld() {
                return this.world;
            }

            public CraftServer getServer() {
                return (CraftServer) Bukkit.getServer();
            }

            public Chunk getChunkIfLoaded(int x, int z) {
                return ((ChunkProviderServer) this.chunkProvider).getChunkIfLoaded(x, z);
            }

            protected World(IDataManager idatamanager, WorldData worlddata, WorldProvider worldprovider, MethodProfiler methodprofiler, boolean flag, ChunkGenerator gen, org.bukkit.World.Environment env) {
                this.spigotConfig = new org.spigotmc.SpigotWorldConfig( worlddata.getName() ); // Spigot
                this.paperSpigotConfig = new org.github.paperspigot.PaperSpigotWorldConfig( worlddata.getName() ); // PaperSpigot
                this.generator = gen;
                this.world = new CraftWorld((WorldServer) this, gen, env);
                this.ticksPerAnimalSpawns = this.getServer().getTicksPerAnimalSpawns(); // CraftBukkit
                this.ticksPerMonsterSpawns = this.getServer().getTicksPerMonsterSpawns(); // CraftBukkit
                // CraftBukkit end
                // Spigot start
                this.chunkTickRadius = (byte) ( ( this.getServer().getViewDistance() < 7 ) ? this.getServer().getViewDistance() : 7 );
                this.chunkTickList = new gnu.trove.map.hash.TLongShortHashMap( spigotConfig.chunksPerTick * 5, 0.7f, Long.MIN_VALUE, Short.MIN_VALUE );
                this.chunkTickList.setAutoCompactionFactor( 0 );
                // Spigot end

        """);
        source.insert("tail World/<init>(IDataManager, WorldData, WorldProvider, MethodProfiler, boolean)", """
                // CraftBukkit start
                // Moved from PlayerList
                this.N.a(new IWorldBorderListener() {
                    public void a(WorldBorder worldborder, double d0) {
                        getServer().getHandle().sendAll(new PacketPlayOutWorldBorder(worldborder, PacketPlayOutWorldBorder.EnumWorldBorderAction.SET_SIZE), World.this);
                    }

                    public void a(WorldBorder worldborder, double d0, double d1, long i) {
                        getServer().getHandle().sendAll(new PacketPlayOutWorldBorder(worldborder, PacketPlayOutWorldBorder.EnumWorldBorderAction.LERP_SIZE), World.this);
                    }

                    public void a(WorldBorder worldborder, double d0, double d1) {
                        getServer().getHandle().sendAll(new PacketPlayOutWorldBorder(worldborder, PacketPlayOutWorldBorder.EnumWorldBorderAction.SET_CENTER), World.this);
                    }

                    public void a(WorldBorder worldborder, int i) {
                        getServer().getHandle().sendAll(new PacketPlayOutWorldBorder(worldborder, PacketPlayOutWorldBorder.EnumWorldBorderAction.SET_WARNING_TIME), World.this);
                    }

                    public void b(WorldBorder worldborder, int i) {
                        getServer().getHandle().sendAll(new PacketPlayOutWorldBorder(worldborder, PacketPlayOutWorldBorder.EnumWorldBorderAction.SET_WARNING_BLOCKS), World.this);
                    }

                    public void b(WorldBorder worldborder, double d0) {}

                    public void c(WorldBorder worldborder, double d0) {}
                });\s
                this.getServer().addWorld(this.world);\s
                // CraftBukkit end
                this.keepSpawnInMemory = this.paperSpigotConfig.keepSpawnInMemory; // PaperSpigot
                timings = new co.aikar.timings.WorldTimingsHandler(this); // Spigot - code below can generate new world and access timings
                this.entityLimiter = new org.spigotmc.TickLimiter(spigotConfig.entityMaxTickTime);
                this.tileLimiter = new org.spigotmc.TickLimiter(spigotConfig.tileMaxTickTime);
        """);
        source.insert("head World/setTypeAndData(BlockPosition, IBlockData, int)", """
                // CraftBukkit start - tree generation
                if (this.captureTreeGeneration) {
                    BlockState blockstate = null;
                    Iterator<BlockState> it = capturedBlockStates.iterator();
                    while (it.hasNext()) {
                        BlockState previous = it.next();
                        if (previous.getX() == blockposition.getX() && previous.getY() == blockposition.getY() && previous.getZ() == blockposition.getZ()) {
                            blockstate = previous;
                            it.remove();
                            break;
                        }
                    }
                    if (blockstate == null) {
                        blockstate = org.bukkit.craftbukkit.block.CraftBlockState.getBlockState(this, blockposition.getX(), blockposition.getY(), blockposition.getZ(), i);
                    }
                    blockstate.setTypeId(CraftMagicNumbers.getId(iblockdata.getBlock()));
                    blockstate.setRawData((byte) iblockdata.getBlock().toLegacyData(iblockdata));
                    this.capturedBlockStates.add(blockstate);
                    return true;
                }
                // CraftBukkit end
        """);
        source.insert("before World/setTypeAndData(BlockPosition, IBlockData, int)/iblockdata1", """

                    // CraftBukkit start - capture blockstates
                    BlockState blockstate = null;
                    if (this.captureBlockStates) {
                        blockstate = org.bukkit.craftbukkit.block.CraftBlockState.getBlockState(this, blockposition.getX(), blockposition.getY(), blockposition.getZ(), i);
                        this.capturedBlockStates.add(blockstate);
                    }
                    // CraftBukkit end

        """);
        source.insert("after World/setTypeAndData(BlockPosition, IBlockData, int)/null_literal", """
                        // CraftBukkit start - remove blockstate if failed
                        if (this.captureBlockStates) {
                            this.capturedBlockStates.remove(blockstate);
                        }
                        // CraftBukkit end
        """);
        source.insert("before World/setTypeAndData(BlockPosition, IBlockData, int)/call isReady", """
                        /*
        """);
        source.insert("after World/setTypeAndData(BlockPosition, IBlockData, int)/if [5/6]", """
                        */

                        // CraftBukkit start
                        if (!this.captureBlockStates) { // Don't notify clients or update physics while capturing blockstates
                            // Modularize client and physic updates
                            notifyAndUpdatePhysics(blockposition, chunk, block1, block, i);
                        }
                        // CraftBukkit end
        """);
        source.insert("after World/setTypeAndData(BlockPosition, IBlockData, int)", """

            // CraftBukkit start - Split off from original setTypeAndData(int i, int j, int k, Block block, int l, int i1) method in order to directly send client and physic updates
            public void notifyAndUpdatePhysics(BlockPosition blockposition, Chunk chunk, Block oldBlock, Block newBLock, int flag) {
                if ((flag & 2) != 0 && (chunk == null || chunk.isReady())) {  // allow chunk to be null here as chunk.isReady() is false when we send our notification during block placement
                    this.notify(blockposition);
                }

                if (!this.isClientSide && (flag & 1) != 0) {
                    this.update(blockposition, oldBlock);
                    if (newBLock.isComplexRedstone()) {
                        this.updateAdjacentComparators(blockposition, newBLock);
                    }
                }
            }
            // CraftBukkit end
        """);
        source.insert("after World/update(BlockPosition, Block)/not_equal_to", """
                    // CraftBukkit start
                    if (populating) {
                        return;
                    }
                    // CraftBukkit end
        """);
        source.replace("World/a(int, int, int, int)/call c", """
                        this.updateLight(EnumSkyBlock.SKY, new BlockPosition(i, i1, j)); // PaperSpigot - Asynchronous lighting updates
        """);
        source.insert("tail World/applyPhysics(BlockPosition, Block)", """
                spigotConfig.antiXrayInstance.updateNearbyBlocks(this, blockposition); // Spigot
        """);
        source.insert("before World/d(BlockPosition, Block)/call getBlock", """
                        // CraftBukkit start
                        CraftWorld world = ((WorldServer) this).getWorld();
                        if (world != null) {
                            BlockPhysicsEvent event = new BlockPhysicsEvent(world.getBlockAt(blockposition.getX(), blockposition.getY(), blockposition.getZ()), CraftMagicNumbers.getId(block));
                            this.getServer().getPluginManager().callEvent(event);

                            if (event.isCancelled()) {
                                return;
                            }
                        }
                        // CraftBukkit end
        """);
        source.insert("before World/d(BlockPosition, Block)/catch", """
                    } catch (StackOverflowError stackoverflowerror) { // Spigot Start
                        haveWeSilencedAPhysicsCrash = true;
                        blockLocation = blockposition.getX() + ", " + blockposition.getY() + ", " + blockposition.getZ(); // Spigot End
        """);
        source.replace("before World/getType(BlockPosition)", "head World/getType(BlockPosition)", """
            // Spigot start
            public IBlockData getType(BlockPosition blockposition)
            {
                return getType( blockposition, true );
            }
        \s\s\s\s
            public IBlockData getType(BlockPosition blockposition, boolean useCaptured) {
                // CraftBukkit start - tree generation
                if (captureTreeGeneration && useCaptured) {
            // Spigot end
                    Iterator<BlockState> it = capturedBlockStates.iterator();
                    while (it.hasNext()) {
                        BlockState previous = it.next();
                        if (previous.getX() == blockposition.getX() && previous.getY() == blockposition.getY() && previous.getZ() == blockposition.getZ()) {
                            return CraftMagicNumbers.getBlock(previous.getTypeId()).fromLegacyData(previous.getRawData());
                        }
                    }
                }
                // CraftBukkit end
        """);
        source.insert("head World/addEntity(Entity)", """
                // CraftBukkit start - Used for entities other than creatures
                return addEntity(entity, SpawnReason.DEFAULT);
            }

            public boolean addEntity(Entity entity, SpawnReason spawnReason) { // Changed signature, added SpawnReason
                org.spigotmc.AsyncCatcher.catchOp( "entity add"); // Spigot
                if (entity == null) return false;
                // CraftBukkit end
        """);
        source.insert("before World/addEntity(Entity)/conditional_and", """
                // CraftBukkit start
                org.bukkit.event.Cancellable event = null;
                if (entity instanceof EntityLiving && !(entity instanceof EntityPlayer)) {
                    boolean isAnimal = entity instanceof EntityAnimal || entity instanceof EntityWaterAnimal || entity instanceof EntityGolem;
                    boolean isMonster = entity instanceof EntityMonster || entity instanceof EntityGhast || entity instanceof EntitySlime;

                    if (spawnReason != SpawnReason.CUSTOM) {
                        if (isAnimal && !allowAnimals || isMonster && !allowMonsters) {
                            entity.dead = true;
                            return false;
                        }
                    }

                    event = CraftEventFactory.callCreatureSpawnEvent((EntityLiving) entity, spawnReason);
                } else if (entity instanceof EntityItem) {
                    event = CraftEventFactory.callItemSpawnEvent((EntityItem) entity);
                } else if (entity.getBukkitEntity() instanceof org.bukkit.entity.Projectile) {
                    // Not all projectiles extend EntityProjectile, so check for Bukkit interface instead
                    event = CraftEventFactory.callProjectileLaunchEvent(entity);
                }
                // Spigot start
                else if (entity instanceof EntityExperienceOrb) {
                    EntityExperienceOrb xp = (EntityExperienceOrb) entity;
                    double radius = spigotConfig.expMerge;
                    if (radius > 0) {
                        List<Entity> entities = this.getEntities(entity, entity.getBoundingBox().grow(radius, radius, radius));
                        for (Entity e : entities) {
                            if (e instanceof EntityExperienceOrb) {
                                EntityExperienceOrb loopItem = (EntityExperienceOrb) e;
                                if (!loopItem.dead) {
                                    xp.value += loopItem.value;
                                    loopItem.die();
                                }
                            }
                        }
                    }
                } // Spigot end

                if (event != null && (event.isCancelled() || entity.dead)) {
                    entity.dead = true;
                    return false;
                }
                // CraftBukkit end

        """);
        source.insert("after World/addEntity(Entity)/conditional_and", """
                    entity.dead = true;
        """);
        source.insert("tail World/a(Entity)", """
                entity.valid = true; // CraftBukkit
        """);
        source.insert("tail World/b(Entity)", """
                entity.valid = false; // CraftBukkit
        """);
        source.insert("after World/kill(Entity)/call remove", """
                    // Spigot start
                    for ( Object o : worldMaps.c )
                    {
                        if ( o instanceof WorldMap )
                        {
                            WorldMap map = (WorldMap) o;
                            map.i.remove( entity );
                            for ( Iterator<WorldMap.WorldMapHumanTracker> iter = (Iterator<WorldMap.WorldMapHumanTracker>) map.g.iterator(); iter.hasNext(); )
                            {
                                if ( iter.next().trackee == entity )
                                {
                                    iter.remove();
                                }
                            }
                        }
                    }
                    // Spigot end
        """);
        source.insert("head World/removeEntity(Entity)", """
                org.spigotmc.AsyncCatcher.catchOp( "entity remove"); // Spigot
        """);
        source.insert("before World/removeEntity(Entity)/i", """
                if (!guardEntityList) { // Spigot - It will get removed after the tick if we are ticking
        """);
        source.replace("World/removeEntity(Entity)/access entityList", """
                // CraftBukkit start - Decrement loop variable field if we've already ticked this entity
                int index = this.entityList.indexOf(entity);
                if (index != -1) {
                    if (index <= this.tickPosition) {
                        this.tickPosition--;
                    }
                    this.entityList.remove(index);
                }
                // CraftBukkit end
                } // Spigot
        """);
        source.replace("before World/getCubes(Entity, AxisAlignedBB)/k1", "tail World/getCubes(Entity, AxisAlignedBB)/block [7/12]", """
                // Spigot start
                int ystart = ( ( k - 1 ) < 0 ) ? 0 : ( k - 1 );
                for ( int chunkx = ( i >> 4 ); chunkx <= ( ( j - 1 ) >> 4 ); chunkx++ )
                {
                    int cx = chunkx << 4;
                    for ( int chunkz = ( i1 >> 4 ); chunkz <= ( ( j1 - 1 ) >> 4 ); chunkz++ )
                    {
                        Chunk chunk = this.getChunkIfLoaded( chunkx, chunkz );
                        if ( chunk == null )
                        {
                            // PaperSpigot start
                            if (entity.loadChunks) {
                                chunk = ((ChunkProviderServer) entity.world.chunkProvider).getChunkAt(chunkx, chunkz);
                            } else {
                                entity.inUnloadedChunk = true; // PaperSpigot - Remove entities in unloaded chunks
                                continue;
                            }
                            // PaperSpigot end
                        }
                        int cz = chunkz << 4;
                        // Compute ranges within chunk
                        int xstart = ( i < cx ) ? cx : i;
                        int xend = ( j < ( cx + 16 ) ) ? j : ( cx + 16 );
                        int zstart = ( i1 < cz ) ? cz : i1;
                        int zend = ( j1 < ( cz + 16 ) ) ? j1 : ( cz + 16 );
                        // Loop through blocks within chunk
                        for ( int x = xstart; x < xend; x++ )
                        {
                            for ( int z = zstart; z < zend; z++ )
                            {
                                for ( int y = ystart; y < l; y++ )
                                {
                                    BlockPosition blockposition = new BlockPosition( x, y, z );

                                    if (flag && flag1) {
                                        entity.h(false);
                                    } else if (!flag && !flag1) {
                                        entity.h(true);
                                    }

                                    IBlockData block;\s
                                    if (!this.getWorldBorder().a(blockposition) && flag1) {
                                        block = Blocks.STONE.getBlockData();
                                    } else\s
                                    {
                                        block = chunk.getBlockData( blockposition );
                                    }
                                    if ( block != null )
                                    {
                                        // PaperSpigot start - FallingBlocks and TNT collide with specific non-collidable blocks
                                        Block b = block.getBlock();
                                        if (entity.world.paperSpigotConfig.fallingBlocksCollideWithSigns && (entity instanceof EntityTNTPrimed || entity instanceof EntityFallingBlock) && (b instanceof BlockSign || b instanceof BlockFenceGate || b instanceof BlockTorch || b instanceof BlockButtonAbstract || b instanceof BlockLever || b instanceof BlockTripwireHook || b instanceof BlockTripwire || b instanceof BlockChest || b instanceof BlockSlowSand || b instanceof BlockBed || b instanceof BlockEnderChest || b instanceof BlockEnchantmentTable || b instanceof BlockBrewingStand)) {
                                            AxisAlignedBB aabb = AxisAlignedBB.a(x, y, z, x + 1.0, y + 1.0, z + 1.0);
                                            if (axisalignedbb.b(aabb)) arraylist.add(aabb);
                                        } else {
                                            b.a(this, blockposition, block, axisalignedbb, arraylist, entity);
                                        }
                                        // PaperSpigot end
                                    }
        """);
        source.replace("after World/getCubes(Entity, AxisAlignedBB)/if [2/6]", "after World/getCubes(Entity, AxisAlignedBB)/call getBlock", "");
        source.insert("after World/getCubes(Entity, AxisAlignedBB)/block [2/12]", """
                // Spigot end

                if (entity instanceof EntityItem) return arraylist; // PaperSpigot - Optimize item movement
        """);
        source.insert("after World/tickEntities()/call get [1/5]", """
                    // CraftBukkit start - Fixed an NPE
                    if (entity == null) {
                        continue;
                    }
                    // CraftBukkit end
        """);
        source.insert("after World/tickEntities()/call c [1/5]", """
                timings.entityRemoval.startTiming(); // Spigot
        """);
        source.replace("before World/tickEntities()/block [8/31]", "tail World/tickEntities()/block [9/31]", """
                // Paper start - Set based removal lists
                for (Entity e : this.g) {
                    j = e.ae;
                    k = e.ag;
                    if (e.ad && this.isChunkLoaded(j, k, true)) {
                        this.getChunkAt(j, k).b(e);
        """);
        source.replace("before World/tickEntities()/block [10/31]", "tail World/tickEntities()/block [10/31]", """
                for (Entity e : this.g) {
                    this.b(e);
        """);
        source.insert("after World/tickEntities()/block [10/31]", """
                // Paper end
        """);
        source.insert("before World/tickEntities()/call c [2/5]", """
                timings.entityRemoval.stopTiming(); // Spigot
        """);
        source.replace("before World/tickEntities()/block [11/31]", "before World/tickEntities()/not_equal_to", """
                org.spigotmc.ActivationRange.activateEntities(this); // Spigot
                timings.entityTick.startTiming(); // Spigot
                guardEntityList = true; // Spigot
                // CraftBukkit start - Use field for loop variable
                co.aikar.timings.TimingHistory.entityTicks += this.entityList.size(); // Spigot
                int entitiesThisCycle = 0;
                // PaperSpigot start - Disable tick limiters
                //if (tickPosition < 0) tickPosition = 0;
                for (tickPosition = 0; tickPosition < entityList.size(); tickPosition++) {
                    // PaperSpigot end
                    tickPosition = (tickPosition < entityList.size()) ? tickPosition : 0;
                    entity = (Entity) this.entityList.get(this.tickPosition);
                    // CraftBukkit end
        """);
        source.insert("before World/tickEntities()/call g", """
                            entity.tickTimer.startTiming(); // Spigot
        """);
        source.insert("after World/tickEntities()/call g", """
                            entity.tickTimer.stopTiming(); // Spigot
        """);
        source.replace("after World/tickEntities()/throwable1", "after World/tickEntities()/throw [2/3]", """
                            // PaperSpigot start - Prevent tile entity and entity crashes
                            entity.tickTimer.stopTiming();
                            String msg = "Entity threw exception at " + entity.world.getWorld().getName() + ":" + entity.locX + "," + entity.locY + "," + entity.locZ;
                            System.err.println(msg);
                            throwable1.printStackTrace();
                            getServer().getPluginManager().callEvent(new ServerExceptionEvent(new ServerInternalException(msg, throwable1)));
                            entity.dead = true;
                            continue;
                            // PaperSpigot end
        """);
        source.replace("before World/tickEntities()/call remove [2/4]", "before World/tickEntities()/call b [5/8]", """
                        guardEntityList = false; // Spigot
                        this.entityList.remove(this.tickPosition--); // CraftBukkit - Use field for loop variable
                        guardEntityList = true; // Spigot
        """);
        source.insert("after World/tickEntities()/block [11/31]", """
                guardEntityList = false; // Spigot
        """);
        source.insert("before World/tickEntities()/call c [3/5]", """
                timings.entityTick.stopTiming(); // Spigot
        """);
        source.insert("after World/tickEntities()/call c [3/5]", """
                timings.tileEntityTick.startTiming(); // Spigot
        """);
        source.replace("World/tickEntities()/iterator", """
                // CraftBukkit start - From below, clean up tile entities before ticking them
                if (!this.c.isEmpty()) {
                    this.tileEntityList.removeAll(this.c);
                    //this.h.removeAll(this.c); // PaperSpigot - Remove unused list
                    this.c.clear();
                }
                // CraftBukkit end
        """);
        source.replace("before World/tickEntities()/while_loop", "after World/tickEntities()/call next", """
                // Spigot start
                int tilesThisCycle = 0;
                for (tileTickPosition = 0; tileTickPosition < tileEntityList.size(); tileTickPosition++) { // PaperSpigot - Disable tick limiters
                    tileTickPosition = (tileTickPosition < tileEntityList.size()) ? tileTickPosition : 0;
                    TileEntity tileentity = (TileEntity) this.tileEntityList.get(tileTickPosition);
                    // Spigot start
                    if (tileentity == null) {
                        getServer().getLogger().severe("Spigot has detected a null entity and has removed it, preventing a crash");
                        tilesThisCycle--;
                        this.tileEntityList.remove(tileTickPosition--);
                        continue;
                    }
                    // Spigot end
        """);
        source.insert("before World/tickEntities()/use IUpdatePlayerListBox", """
                                tileentity.tickTimer.startTiming(); // Spigot
        """);
        source.replace("after World/tickEntities()/throwable2", "after World/tickEntities()/throw [3/3]", """
                                // PaperSpigot start - Prevent tile entity and entity crashes
                                tileentity.tickTimer.stopTiming();
                                String msg = "TileEntity threw exception at " + tileentity.world.getWorld().getName() + ":" + tileentity.position.getX() + "," + tileentity.position.getY() + "," + tileentity.position.getZ();
                                System.err.println(msg);
                                throwable2.printStackTrace();
                                getServer().getPluginManager().callEvent(new ServerExceptionEvent(new ServerInternalException(msg, throwable2)));
                                tilesThisCycle--;
                                this.tileEntityList.remove(tileTickPosition--);
                                continue;
                                // PaperSpigot end
        """);
        source.insert("after World/tickEntities()/try [3/3]", """
                            // Spigot start
                            finally {
                                tileentity.tickTimer.stopTiming();
                            }
                            // Spigot end
        """);
        source.replace("head World/tickEntities()/block [24/31]", "before World/tickEntities()/if [12/17]", """
                        tilesThisCycle--;
                        this.tileEntityList.remove(tileTickPosition--);
                        //this.h.remove(tileentity); // PaperSpigot - Remove unused list
        """);
        source.insert("before World/tickEntities()/assignment [19/19]", """
                timings.tileEntityTick.stopTiming(); // Spigot
                timings.tileEntityPending.startTiming(); // Spigot
        """);
        source.insert("before World/tickEntities()/if [13/17]", """
                /* CraftBukkit start - Moved up
        """);
        source.insert("after World/tickEntities()/if [13/17]", """
                // CraftBukkit end */
        """);
        source.insert("before World/tickEntities()/call contains", """
                            /* CraftBukkit start - Order matters, moved down
        """);
        source.insert("after World/tickEntities()/if [16/17]", """
                            // CraftBukkit end */
        """);
        source.insert("before World/tickEntities()/call b [7/8]", """
                timings.tileEntityPending.stopTiming(); // Spigot
                co.aikar.timings.TimingHistory.tileEntityTicks += this.tileEntityList.size(); // Spigot

        """);
        source.replace("head World/a(TileEntity)", "after World/a(TileEntity)/flag", """
                boolean flag = true; // PaperSpigot - Remove unused list
        """);
        source.replace("before World/a(Collection<TileEntity>)/access h", "before World/a(Collection<TileEntity>)/instance_of", """
                        //this.h.add(tileentity); // PaperSpigot - Remove unused list
        """);
        source.replace("World/entityJoinedWorld(Entity, boolean)/plus", """
                // Spigot start
                if (!org.spigotmc.ActivationRange.checkIfActive(entity)) {
                    entity.ticksLived++;
                    entity.inactiveTick();
                    // PaperSpigot start - Remove entities in unloaded chunks
                    if (!this.isChunkLoaded(i, j, true) && ((entity instanceof EntityEnderPearl && this.paperSpigotConfig.removeUnloadedEnderPearls) ||
                            (entity instanceof EntityFallingBlock && this.paperSpigotConfig.removeUnloadedFallingBlocks) ||
                            (entity instanceof EntityTNTPrimed && this.paperSpigotConfig.removeUnloadedTNTEntities))) {
                        entity.inUnloadedChunk = true;
                        entity.die();
                    }
                    // PaperSpigot end
                } else {
                    // CraftBukkit end
        """);
        source.insert("after World/entityJoinedWorld(Entity, boolean)/prefix_increment", """
                        ++co.aikar.timings.TimingHistory.activatedEntityTicks; // Spigot
        """);
        source.insert("after World/entityJoinedWorld(Entity, boolean)/use l", """
                        if (entity.loadChunks) entity.loadChunks(); // PaperSpigot - Force load chunks
        """);
        source.insert("after World/a(AxisAlignedBB, Entity)/entity1", """

                    // PaperSpigot start - Allow block placement if the placer cannot see the vanished blocker
                    if (entity instanceof EntityPlayer && entity1 instanceof EntityPlayer) {
                        if (!((EntityPlayer) entity).getBukkitEntity().canSee(((EntityPlayer) entity1).getBukkitEntity())) {
                            continue;
                        }
                    }
        """);
        source.insert("before World/getTileEntity(BlockPosition)", """
            public Map<BlockPosition, TileEntity> capturedTileEntities = Maps.newHashMap();

        """);
        source.insert("before World/getTileEntity(BlockPosition)/tileentity", """
                    // CraftBukkit start
                    if (capturedTileEntities.containsKey(blockposition)) {
                        return capturedTileEntities.get(blockposition);
                    }
                    // CraftBukkit end

        """);
        source.insert("after World/setTileEntity(BlockPosition, TileEntity)/call x", """
                    // CraftBukkit start
                    if (captureBlockStates) {
                        tileentity.a(this);
                        tileentity.a(blockposition);
                        capturedTileEntities.put(blockposition, tileentity);
                        return;
                    }
                    // CraftBukkit end
        """);
        source.insert("before World/setTileEntity(BlockPosition, TileEntity)/call add", """
                        tileentity.a(this); // Spigot - No null worlds
        """);
        source.replace("World/t(BlockPosition)/access h", """
                        //this.h.remove(tileentity); // PaperSpigot - Remove unused list
        """);
        source.insert("tail World/p()/block [3/18]", """

                        // CraftBukkit start
                        for (int idx = 0; idx < this.players.size(); ++idx) {
                            if (((EntityPlayer) this.players.get(idx)).world == this) {
                                ((EntityPlayer) this.players.get(idx)).tickWeather();
                            }
                        }
                        // CraftBukkit end
        """);
        source.replace("head World/D()", "after World/D()/call clear", """
                // this.chunkTickList.clear(); // CraftBukkit - removed
        """);
        source.insert("before World/D()/less_than", """
                // Spigot start
                int optimalChunks = spigotConfig.chunksPerTick;
                // Quick conditions to allow us to exist early
                if ( optimalChunks > 0  ) {
                // Keep chunks with growth inside of the optimal chunk range
                int chunksPerPlayer = Math.min( 200, Math.max( 1, (int) ( ( ( optimalChunks - players.size() ) / (double) players.size() ) + 0.5 ) ) );
                int randRange = 3 + chunksPerPlayer / 30;
                // Limit to normal tick radius - including view distance
                randRange = ( randRange > chunkTickRadius ) ? chunkTickRadius : randRange;
                // odds of growth happening vs growth happening in vanilla
                this.growthOdds = this.modifiedOdds = Math.max( 35, Math.min( 100, ( ( chunksPerPlayer + 1 ) * 100F ) / 15F ) );
                // Spigot end
        """);
        source.replace("before World/D()/i1", "after World/D()/call add", """
                    // Spigot start - Always update the chunk the player is on
                    long key = chunkToKey( j, k );
                    int existingPlayers = Math.max( 0, chunkTickList.get( key ) ); // filter out -1
                    chunkTickList.put( key, (short) ( existingPlayers + 1 ) );

                    // Check and see if we update the chunks surrounding the player this tick
                    for ( int chunk = 0; chunk < chunksPerPlayer; chunk++ )
                    {
                        int dx = ( random.nextBoolean() ? 1 : -1 ) * random.nextInt( randRange );
                        int dz = ( random.nextBoolean() ? 1 : -1 ) * random.nextInt( randRange );
                        long hash = chunkToKey( dx + j, dz + k );
                        if ( !chunkTickList.contains( hash ) && this.chunkProvider.isChunkLoaded(dx + j, dz + k ) )
                        {
                            chunkTickList.put( hash, (short) -1 ); // no players
        """);
        source.insert("tail World/D()/block [2/6]", """
                }
                    // Spigot End
        """);
        source.replace("World/D()/call isEmpty", """
                if (spigotConfig.randomLightUpdates && !this.players.isEmpty()) { // Spigot
        """);
        source.replace("World/a(int, int, Chunk)/logical_complement", """
                if (!this.paperSpigotConfig.disableMoodSounds && this.L == 0 && !this.isClientSide) { // PaperSpigot - Disable mood sounds
        """);
        source.replace("after World/x(BlockPosition)/call o", "after World/x(BlockPosition)/access SKY", """
                    flag |= this.updateLight(EnumSkyBlock.SKY, blockposition); // PaperSpigot - Asynchronous lighting updates
        """);
        source.replace("before World/x(BlockPosition)/access BLOCK", "before World/x(BlockPosition)/return", """
                flag |= this.updateLight(EnumSkyBlock.BLOCK, blockposition); // PaperSpigot - Asynchronous lighting updates
        """);
        source.replace("before World/c(EnumSkyBlock, BlockPosition)", "after World/c(EnumSkyBlock, BlockPosition)/logical_complement", """
            public boolean c(EnumSkyBlock enumskyblock, BlockPosition blockposition, Chunk chunk, List<Chunk> neighbors) { // PaperSpigot
                // CraftBukkit start - Use neighbor cache instead of looking up
                //Chunk chunk = this.getChunkIfLoaded(blockposition.getX() >> 4, blockposition.getZ() >> 4);
                if (chunk == null /*|| !chunk.areNeighborsLoaded(1)*/ /*!this.areChunksLoaded(blockposition, 17, false)*/) {
                    // CraftBukkit end
        """);
        source.insert("before World/c(EnumSkyBlock, BlockPosition)/call b [12/12]", """
                    // PaperSpigot start - Asynchronous light updates
                    if (chunk.world.paperSpigotConfig.useAsyncLighting) {
                        chunk.pendingLightUpdates.decrementAndGet();
                        if (neighbors != null) {
                            for (Chunk neighbor : neighbors) {
                                neighbor.pendingLightUpdates.decrementAndGet();
                            }
                        }
                    }
                    // PaperSpigot end
        """);
        source.insert("tail World/c(EnumSkyBlock, BlockPosition)", """
            }

            /**
             * PaperSpigot - Asynchronous lighting updates
             */
            public boolean updateLight(final EnumSkyBlock enumskyblock, final BlockPosition position) {
                int x = position.getX();
                int z = position.getZ();
                final Chunk chunk = this.getChunkIfLoaded(x >> 4, z >> 4);
                if (chunk == null || !chunk.areNeighborsLoaded(1)) {
                    return false;
                }

                if (!chunk.world.paperSpigotConfig.useAsyncLighting) {
                    return this.c(enumskyblock, position, chunk, null);
                }

                chunk.pendingLightUpdates.incrementAndGet();
                chunk.lightUpdateTime = chunk.world.getTime();

                final List<Chunk> neighbors = new ArrayList<Chunk>();
                for (int cx = (x >> 4) - 1; cx <= (x >> 4) + 1; ++cx) {
                    for (int cz = (z >> 4) - 1; cz <= (z >> 4) + 1; ++cz) {
                        if (cx != x >> 4 && cz != z >> 4) {
                            Chunk neighbor = this.getChunkIfLoaded(cx, cz);
                            if (neighbor != null) {
                                neighbor.pendingLightUpdates.incrementAndGet();
                                neighbor.lightUpdateTime = chunk.world.getTime();
                                neighbors.add(neighbor);
                            }
                        }
                    }
                }

                if (!Bukkit.isPrimaryThread()) {
                    return this.c(enumskyblock, position, chunk, neighbors);
                }

                lightingExecutor.submit(new Runnable() {
                    @Override
                    public void run() {
                        World.this.c(enumskyblock, position, chunk, neighbors);
                    }
                });
                return true;
        """);
        source.replace("before World/a(Class<? extends T>, Predicate<? super T>)/if", "before World/a(Class<? extends T>, Predicate<? super T>)/call add", """
                    if (oclass.isAssignableFrom(entity.getClass()) && predicate.apply((T) entity)) { // CraftBukkit - fix decompile error
        """);
        source.replace("before World/b(Class<? extends T>, Predicate<? super T>)/if", "before World/b(Class<? extends T>, Predicate<? super T>)/call add", """
                    if (oclass.isAssignableFrom(entity.getClass()) && predicate.apply((T) entity)) { // CraftBukkit - fix decompile error
        """);
        source.replace("before World/a(Class<? extends T>, AxisAlignedBB, T)/return", "tail World/a(Class<? extends T>, AxisAlignedBB, T)", """
                return (T) entity; // CraftBukkit fix decompile error
        """);
        source.replace("after World/a(Class<?>)/entity", "after World/a(Class<?>)/instance_of", """
                    // CraftBukkit start - Split out persistent check, don't apply it to special persistent mobs
                    if (entity instanceof EntityInsentient) {
                        EntityInsentient entityinsentient = (EntityInsentient) entity;
                        if (entityinsentient.isTypeNotPersistent() && entityinsentient.isPersistent()) {
                            continue;
                        }
                    }
        \s\s\s\s\s\s\s\s\s\s\s\s
                    if (oclass.isAssignableFrom(entity.getClass())) {
                    // if ((!(entity instanceof EntityInsentient) || !((EntityInsentient) entity).isPersistent()) && oclass.isAssignableFrom(entity.getClass())) {
                        // CraftBukkit end
        """);
        source.replace("head World/b(Collection<Entity>)", "before World/b(Collection<Entity>)/iterator", """
                org.spigotmc.AsyncCatcher.catchOp( "entity world add"); // Spigot
                // CraftBukkit start
                // this.entityList.addAll(collection);
        """);
        source.insert("before World/b(Collection<Entity>)/call a", """
                    if (entity == null) {
                        continue;
                    }
                    this.entityList.add(entity);
                    // CraftBukkit end
        """);
        source.replace("before World/a(Block, BlockPosition, boolean, EnumDirection, Entity, ItemStack)/return", "tail World/a(Block, BlockPosition, boolean, EnumDirection, Entity, ItemStack)", """
                // CraftBukkit start - store default return
                boolean defaultReturn = axisalignedbb != null && !this.a(axisalignedbb, entity) ? false : (block1.getMaterial() == Material.ORIENTABLE && block == Blocks.ANVIL ? true : block1.getMaterial().isReplaceable() && block.canPlace(this, blockposition, enumdirection, itemstack));
                BlockCanBuildEvent event = new BlockCanBuildEvent(this.getWorld().getBlockAt(blockposition.getX(), blockposition.getY(), blockposition.getZ()), CraftMagicNumbers.getId(block), defaultReturn);
                this.getServer().getPluginManager().callEvent(event);

                return event.isBuildable();
                // CraftBukkit end
        """);
        source.insert("after World/findNearbyPlayer(double, double, double, double)/call get", """
                    // CraftBukkit start - Fixed an NPE
                    if (entityhuman1 == null || entityhuman1.dead) {
                        continue;
                    }
                    // CraftBukkit end
        """);
        source.insert("after World/isPlayerNearby(double, double, double, double)", """

            // PaperSpigot start - Modified methods for affects spawning
            public EntityHuman findNearbyPlayerWhoAffectsSpawning(Entity entity, double d0) {
                return this.findNearbyPlayerWhoAffectsSpawning(entity.locX, entity.locY, entity.locZ, d0);
            }

            public EntityHuman findNearbyPlayerWhoAffectsSpawning(double d0, double d1, double d2, double d3) {
                double d4 = -1.0D;
                EntityHuman entityhuman = null;

                for (int i = 0; i < this.players.size(); ++i) {
                    EntityHuman entityhuman1 = (EntityHuman) this.players.get(i);
                    // CraftBukkit start - Fixed an NPE
                    if (entityhuman1 == null || entityhuman1.dead || !entityhuman1.affectsSpawning) {
                        continue;
                    }
                    // CraftBukkit end

                    if (IEntitySelector.d.apply(entityhuman1)) {
                        double d5 = entityhuman1.e(d0, d1, d2);

                        if ((d3 < 0.0D || d5 < d3 * d3) && (d4 == -1.0D || d5 < d4)) {
                            d4 = d5;
                            entityhuman = entityhuman1;
                        }
                    }
                }

                return entityhuman;
            }

            public boolean isPlayerNearbyWhoAffectsSpawning(double d0, double d1, double d2, double d3) {
                for (int i = 0; i < this.players.size(); ++i) {
                    EntityHuman entityhuman = (EntityHuman) this.players.get(i);

                    if (IEntitySelector.d.apply(entityhuman)) {
                        double d4 = entityhuman.e(d0, d1, d2);

                        if (d3 < 0.0D || d4 < d3 * d3 && entityhuman.affectsSpawning) {
                            return true;
                        }
                    }
                }

                return false;
            }
            // PaperSpigot end
        """);
        source.insert("head World/everyoneSleeping()", """

            // CraftBukkit start
            // Calls the method that checks to see if players are sleeping
            // Called by CraftPlayer.setPermanentSleeping()
            public void checkSleepStatus() {
                if (!this.isClientSide) {
                    this.everyoneSleeping();
                }
            }
            // CraftBukkit end
        """);
        source.replace("before World/c(int, int)/return", "tail World/c(int, int)", """
                return k >= -short0 && k <= short0 && l >= -short0 && l <= short0 && this.keepSpawnInMemory; // CraftBukkit - Added 'this.keepSpawnInMemory'
        """);
    }
}
