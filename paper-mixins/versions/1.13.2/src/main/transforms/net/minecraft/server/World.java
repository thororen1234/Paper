package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class World implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("package", """
            package net.minecraft.server;
        """);
        source.insert("before access base", """
        import co.aikar.timings.Timings;
        import com.destroystokyo.paper.antixray.ChunkPacketBlockController; // Paper - Anti-Xray
        import com.destroystokyo.paper.antixray.ChunkPacketBlockControllerAntiXray; // Paper - Anti-Xray
        import com.destroystokyo.paper.event.server.ServerExceptionEvent;
        import com.destroystokyo.paper.exception.ServerInternalException;
        """);
        source.replace("before World", "head World", """
        // CraftBukkit start
        import com.google.common.collect.Maps;
        import java.util.ArrayList;
        import java.util.HashMap; // Paper
        import java.util.Map;
        import org.bukkit.Bukkit;
        import org.bukkit.block.BlockState;
        import org.bukkit.craftbukkit.CraftServer;
        import org.bukkit.craftbukkit.CraftWorld;
        import org.bukkit.craftbukkit.block.CraftBlockState;
        import org.bukkit.craftbukkit.block.data.CraftBlockData;
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.craftbukkit.util.LongHashSet; // Paper
        import org.bukkit.event.block.BlockPhysicsEvent;
        import org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason;
        import org.bukkit.generator.ChunkGenerator;
        // CraftBukkit end

        public abstract class World implements IEntityAccess, GeneratorAccess, IIBlockAccess, AutoCloseable, Cloneable { // Paper
        """);
        source.replace("after World/b", "after World/tileEntityList", """
            // Spigot start - guard entity list from removals
            public final List<Entity> entityList = new com.destroystokyo.paper.PaperWorldEntityList(this);
                /* // Paper start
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
            */ // Paper end
            // Spigot end
            protected final Set<Entity> g = com.google.common.collect.Sets.newHashSet(); public Set<Entity> getEntityUnloadQueue() { return g; };// Paper - OBFHELPER
            //public final List<TileEntity> tileEntityList = Lists.newArrayList(); // Paper - remove unused list
        """);
        source.replace("after World/c", "before World/players", """
            private final Set<TileEntity> tileEntityListUnload = com.google.common.collect.Sets.newHashSet(); // Paper
        """);
        source.insert("before World/k", """
            public final Map<String, EntityHuman> playersByName = Maps.newHashMap(); // Paper - World EntityHuman Lookup Optimizations
        """);
        source.replace("after World/F", "after World/G", """
            private int G; public int getSkylightSubtracted() { return this.G; } public void setSkylightSubtracted(int value) { this.G = value;} // Paper - OBFHELPER
        """);
        source.insert("after World/isClientSide", """
            // Paper start - yes this is hacky as shit
            RegionLimitedWorldAccess regionLimited;
            World originalWorld;
            public World regionLimited(RegionLimitedWorldAccess limitedWorldAccess) {
                try {
                    World clone = (World) super.clone();
                    clone.regionLimited = limitedWorldAccess;
                    clone.originalWorld = this;
                    return clone;
                } catch (CloneNotSupportedException e1) {
                }
                return null;
            }
            ChunkCoordIntPair[] strongholdCoords;
            final java.util.concurrent.atomic.AtomicBoolean
                strongholdInit = new java.util.concurrent.atomic.AtomicBoolean
                (false);
            // Paper end
        """);
        source.replace("before World/<init>(IDataManager, PersistentCollection, WorldData, WorldProvider, MethodProfiler, boolean)", "head World/<init>(IDataManager, PersistentCollection, WorldData, WorldProvider, MethodProfiler, boolean)", """
            // CraftBukkit start Added the following
            private final CraftWorld world;
            public boolean pvpMode;
            public boolean keepSpawnInMemory = true;
            public ChunkGenerator generator;
            public static final boolean DEBUG_ENTITIES = Boolean.getBoolean("debug.entities"); // Paper

            public boolean captureBlockStates = false;
            public boolean captureTreeGeneration = false;
            public ArrayList<CraftBlockState> capturedBlockStates = new ArrayList<CraftBlockState>() {
                @Override
                public boolean add(CraftBlockState blockState) {
                    Iterator<CraftBlockState> blockStateIterator = this.iterator();
                    while (blockStateIterator.hasNext()) {
                        BlockState blockState1 = blockStateIterator.next();
                        if (blockState1.getLocation().equals(blockState.getLocation())) {
                            return false;
                        }
                    }

                    return super.add(blockState);
                }
            };
            public List<EntityItem> captureDrops;
            public long ticksPerAnimalSpawns;
            public long ticksPerMonsterSpawns;
            public boolean populating;
            private int tickPosition;
            public final org.spigotmc.SpigotWorldConfig spigotConfig; // Spigot

            public final com.destroystokyo.paper.PaperWorldConfig paperConfig; // Paper
            public final ChunkPacketBlockController chunkPacketBlockController; // Paper - Anti-Xray

            public final co.aikar.timings.WorldTimingsHandler timings; // Paper
            public boolean guardEntityList; // Spigot // Paper - public
            public static BlockPosition lastPhysicsProblem; // Spigot
            public static boolean haveWeSilencedAPhysicsCrash;
            public static String blockLocation;
            private org.spigotmc.TickLimiter entityLimiter;
            private org.spigotmc.TickLimiter tileLimiter;
            private int tileTickPosition;
            public final Map<Explosion.CacheKey, Float> explosionDensityCache = new HashMap<>(); // Paper - Optimize explosions

            public CraftWorld getWorld() {
                return this.world;
            }

            public CraftServer getServer() {
                return (CraftServer) Bukkit.getServer();
            }

            public Chunk getChunkIfLoaded(int x, int z) {
                return ((ChunkProviderServer) this.chunkProvider).chunks.get(ChunkCoordIntPair.a(x, z)); // Paper - optimize getChunkIfLoaded
            }

            protected World(IDataManager idatamanager, @Nullable PersistentCollection persistentcollection, WorldData worlddata, WorldProvider worldprovider, MethodProfiler methodprofiler, boolean flag, ChunkGenerator gen, org.bukkit.World.Environment env) {
                this.spigotConfig = new org.spigotmc.SpigotWorldConfig( worlddata.getName() ); // Spigot
                this.paperConfig = new com.destroystokyo.paper.PaperWorldConfig(worlddata.getName(), this.spigotConfig); // Paper
                this.chunkPacketBlockController = this.paperConfig.antiXray ? new ChunkPacketBlockControllerAntiXray(this.paperConfig) : ChunkPacketBlockController.NO_OPERATION_INSTANCE; // Paper - Anti-Xray
                this.generator = gen;
                this.world = new CraftWorld((WorldServer) this, gen, env);
                this.ticksPerAnimalSpawns = this.getServer().getTicksPerAnimalSpawns(); // CraftBukkit
                this.ticksPerMonsterSpawns = this.getServer().getTicksPerMonsterSpawns(); // CraftBukkit
                // CraftBukkit end
        """);
        source.insert("tail World/<init>(IDataManager, PersistentCollection, WorldData, WorldProvider, MethodProfiler, boolean)", """
                // CraftBukkit start
                getWorldBorder().world = (WorldServer) this;
                // From PlayerList.setPlayerFileData
                getWorldBorder().a(new IWorldBorderListener() {
                    public void a(WorldBorder worldborder, double d0) {
                        getServer().getHandle().sendAll(new PacketPlayOutWorldBorder(worldborder, PacketPlayOutWorldBorder.EnumWorldBorderAction.SET_SIZE), worldborder.world);
                    }

                    public void a(WorldBorder worldborder, double d0, double d1, long i) {
                        getServer().getHandle().sendAll(new PacketPlayOutWorldBorder(worldborder, PacketPlayOutWorldBorder.EnumWorldBorderAction.LERP_SIZE), worldborder.world);
                    }

                    public void a(WorldBorder worldborder, double d0, double d1) {
                        getServer().getHandle().sendAll(new PacketPlayOutWorldBorder(worldborder, PacketPlayOutWorldBorder.EnumWorldBorderAction.SET_CENTER), worldborder.world);
                    }

                    public void a(WorldBorder worldborder, int i) {
                        getServer().getHandle().sendAll(new PacketPlayOutWorldBorder(worldborder, PacketPlayOutWorldBorder.EnumWorldBorderAction.SET_WARNING_TIME), worldborder.world);
                    }

                    public void b(WorldBorder worldborder, int i) {
                        getServer().getHandle().sendAll(new PacketPlayOutWorldBorder(worldborder, PacketPlayOutWorldBorder.EnumWorldBorderAction.SET_WARNING_BLOCKS), worldborder.world);
                    }

                    public void b(WorldBorder worldborder, double d0) {}

                    public void c(WorldBorder worldborder, double d0) {}
                });
                this.getServer().addWorld(this.world);
                // CraftBukkit end
                timings = new co.aikar.timings.WorldTimingsHandler(this); // Paper - code below can generate new world and access timings
                this.keepSpawnInMemory = this.paperConfig.keepSpawnInMemory; // Paper
                        this.entityLimiter = new org.spigotmc.TickLimiter(spigotConfig.entityMaxTickTime);
                this.tileLimiter = new org.spigotmc.TickLimiter(spigotConfig.tileMaxTickTime);
        """);
        source.replace("head World/isValidLocation(BlockPosition)", "tail World/isValidLocation(BlockPosition)", """
                return blockposition.isValidLocation(); // Paper
        """);
        source.replace("head World/k(BlockPosition)", "tail World/k(BlockPosition)", """
                return blockposition.isInvalidYLocation(); // Paper
        """);
        source.insert("after World/isEmpty(BlockPosition)", """

            public boolean isLoaded(BlockPosition blockposition) {
                return getChunkIfLoaded(blockposition.getX() >> 4, blockposition.getZ() >> 4) != null; // Paper
            }

            // Paper start
            public boolean isLoadedAndInBounds(BlockPosition blockposition) {
                return getWorldBorder().isInBounds(blockposition) && getChunkIfLoaded(blockposition.getX() >> 4, blockposition.getZ() >> 4) != null;
            }
            public Chunk getChunkIfLoaded(BlockPosition blockposition) {
                return getChunkIfLoaded(blockposition.getX() >> 4, blockposition.getZ() >> 4);
            }
            // test if meets light level, return faster
            // logic copied from below
            public boolean isLightLevel(BlockPosition blockposition, int level) {
                if (blockposition.isValidLocation()) {
                    if (this.getType(blockposition).c(this, blockposition)) {
                        int sky = getSkylightSubtracted();
                        if (this.getLightLevel(blockposition.up(), sky) >= level) {
                            return true;
                        }
                        if (this.getLightLevel(blockposition.east(), sky) >= level) {
                            return true;
                        }
                        if (this.getLightLevel(blockposition.west(), sky) >= level) {
                            return true;
                        }
                        if (this.getLightLevel(blockposition.south(), sky) >= level) {
                            return true;
                        }
                        if (this.getLightLevel(blockposition.north(), sky) >= level) {
                            return true;
                        }
                        return false;
                    } else {
                        if (blockposition.getY() >= 256) {
                            blockposition = new BlockPosition(blockposition.getX(), 255, blockposition.getZ());
                        }

                        Chunk chunk = this.getChunkAtWorldCoords(blockposition);
                        return chunk.getLightSubtracted(blockposition, this.getSkylightSubtracted()) >= level;
                    }
                } else {
                    return true;
                }
            }
            //  reduces need to do isLoaded before getType
            public IBlockData getTypeIfLoadedAndInBounds(BlockPosition blockposition) {
                return getWorldBorder().isInBounds(blockposition) ? getTypeIfLoaded(blockposition) : null;
            }
            public IBlockData getTypeIfLoaded(BlockPosition blockposition) {
                // CraftBukkit start - tree generation
                if (captureTreeGeneration) {
                    for (CraftBlockState previous : capturedBlockStates) {
                        if (previous.getX() == blockposition.getX() && previous.getY() == blockposition.getY() && previous.getZ() == blockposition.getZ()) {
                            return previous.getHandle();
                        }
                    }
                }
                // CraftBukkit end
                Chunk chunk = this.getChunkIfLoaded(blockposition);
                if (chunk != null) {
                    return blockposition.isValidLocation() ? chunk.getBlockData(blockposition) : Blocks.AIR.getBlockData(); // Paper
                }
                return null;
            }
            public Block getBlockIfLoaded(BlockPosition blockposition) {
                IBlockData type = getTypeIfLoaded(blockposition);
                if (type == null) {
                    return null;
                }
                return type.getBlock();
            }
            public Material getMaterialIfLoaded(BlockPosition blockposition) {
                IBlockData type = getTypeIfLoaded(blockposition);
                if (type == null) {
                    return null;
                }
                return type.getBlock().material;
            }
            // Paper end
        """);
        source.replace("head World/setTypeAndData(BlockPosition, IBlockData, int)", "after World/setTypeAndData(BlockPosition, IBlockData, int)/call k", """
                // CraftBukkit start - tree generation
                if (this.captureTreeGeneration) {
                    CraftBlockState blockstate = null;
                    Iterator<CraftBlockState> it = capturedBlockStates.iterator();
                    while (it.hasNext()) {
                        CraftBlockState previous = it.next();
                        if (previous.getPosition().equals(blockposition)) {
                            blockstate = previous;
                            it.remove();
                            break;
                        }
                    }
                    if (blockstate == null) {
                        blockstate = org.bukkit.craftbukkit.block.CraftBlockState.getBlockState(this, blockposition, i);
                    }
                    blockstate.setData(iblockdata);
                    this.capturedBlockStates.add(blockstate);
                    return true;
                }
                // CraftBukkit end
                if (blockposition.isInvalidYLocation()) { // Paper
        """);
        source.replace("World/setTypeAndData(BlockPosition, IBlockData, int)/iblockdata1", """

                    // CraftBukkit start - capture blockstates
                    CraftBlockState blockstate = null;
                    if (this.captureBlockStates) {
                        blockstate = (CraftBlockState) world.getBlockAt(blockposition.getX(), blockposition.getY(), blockposition.getZ()).getState(); // Paper - use CB getState to get a suitable snapshot
                        this.capturedBlockStates.add(blockstate);
                    }
                    // CraftBukkit end

                    IBlockData iblockdata1 = chunk.setType(blockposition, iblockdata, (i & 64) != 0, (i & 1024) == 0); // CraftBukkit custom NO_PLACE flag
                    this.chunkPacketBlockController.onBlockChange(this, blockposition, iblockdata, iblockdata1, i); // Paper - Anti-Xray
        """);
        source.insert("after World/setTypeAndData(BlockPosition, IBlockData, int)/null_literal", """
                        // CraftBukkit start - remove blockstate if failed
                        if (this.captureBlockStates) {
                            this.capturedBlockStates.remove(blockstate);
                        }
                        // CraftBukkit end
        """);
        source.replace("World/setTypeAndData(BlockPosition, IBlockData, int)/call r", """
                            chunk.runOrQueueLightUpdate(() -> this.r(blockposition)); // Paper - Queue light update
        """);
        source.insert("before World/setTypeAndData(BlockPosition, IBlockData, int)/if [5/10]", """
                        /*
        """);
        source.insert("after World/setTypeAndData(BlockPosition, IBlockData, int)/if [4/9]", """
                        */

                        // CraftBukkit start
                        if (!this.captureBlockStates) { // Don't notify clients or update physics while capturing blockstates
                            // Modularize client and physic updates
                            // Spigot start
                            try {
                                notifyAndUpdatePhysics(blockposition, chunk, iblockdata1, iblockdata, iblockdata2, i);
                            } catch (StackOverflowError ex) {
                                lastPhysicsProblem = new BlockPosition(blockposition);
                            }
                            // Spigot end
                        }
                        // CraftBukkit end
        """);
        source.insert("after World/setTypeAndData(BlockPosition, IBlockData, int)", """

            // CraftBukkit start - Split off from above in order to directly send client and physic updates
            public void notifyAndUpdatePhysics(BlockPosition blockposition, Chunk chunk, IBlockData oldBlock, IBlockData newBlock, IBlockData actualBlock, int i) {
                IBlockData iblockdata = newBlock;
                IBlockData iblockdata1 = oldBlock;
                IBlockData iblockdata2 = actualBlock;
                if (iblockdata2 == iblockdata) {
                    if (iblockdata1 != iblockdata2) {
                        this.a(blockposition, blockposition);
                    }

                    if ((i & 2) != 0 && (!this.isClientSide || (i & 4) == 0) && (chunk == null || chunk.isReady())) {  // allow chunk to be null here as chunk.isReady() is false when we send our notification during block placement
                        this.notify(blockposition, iblockdata1, iblockdata, i);
                    }

                    if (!this.isClientSide && (i & 1) != 0) {
                        this.update(blockposition, iblockdata1.getBlock());
                        if (iblockdata.isComplexRedstone()) {
                            this.updateAdjacentComparators(blockposition, newBlock.getBlock());
                        }
                    }

                    if ((i & 16) == 0) {
                        int j = i & -2;

                        // CraftBukkit start
                        iblockdata1.b(this, blockposition, j); // Don't call an event for the old block to limit event spam
                        CraftWorld world = ((WorldServer) this).getWorld();
                        if (world != null && ((WorldServer)this).hasPhysicsEvent) { // Paper
                            BlockPhysicsEvent event = new BlockPhysicsEvent(world.getBlockAt(blockposition.getX(), blockposition.getY(), blockposition.getZ()), CraftBlockData.fromData(iblockdata));
                            this.getServer().getPluginManager().callEvent(event);

                            if (event.isCancelled()) {
                                return;
                            }
                        }
                        // CraftBukkit end
                        iblockdata.a((GeneratorAccess) this, blockposition, j);
                        iblockdata.b(this, blockposition, j);
                    }
                }
            }
            // CraftBukkit end
        """);
        source.insert("after World/setAir(BlockPosition, boolean)/fluid", """
                    // Paper start - while the above setAir method is named same and looks very similar
                    // they are NOT used with same intent and the above should not fire this event. The above method is more of a BlockSetToAirEvent,
                    // it doesn't imply destruction of a block that plays a sound effect / drops an item.
                    boolean playEffect = true;
                    if (com.destroystokyo.paper.event.block.BlockDestroyEvent.getHandlerList().getRegisteredListeners().length > 0) {
                        com.destroystokyo.paper.event.block.BlockDestroyEvent event = new com.destroystokyo.paper.event.block.BlockDestroyEvent(MCUtil.toBukkitBlock(this, blockposition), fluid.i().createCraftBlockData(), flag);
                        if (!event.callEvent()) {
                            return false;
                        }
                        playEffect = event.playEffect();
                    }
                    // Paper end
        """);
        source.replace("World/setAir(BlockPosition, boolean)/call triggerEffect", """
                    if (playEffect) this.triggerEffect(2001, blockposition, Block.getCombinedId(iblockdata)); // Paper
        """);
        source.insert("after World/update(BlockPosition, Block)/not_equal_to", """
                    // CraftBukkit start
                    if (populating) {
                        return;
                    }
                    // CraftBukkit end
        """);
        source.replace("after World/a(int, int, int, int)/call g", "after World/a(int, int, int, int)/call c", """
                    Chunk chunk = getChunkIfLoaded(i >> 4, j >> 4); // Paper
                    for (i1 = k; chunk != null && i1 <= l; ++i1) { // Paper
                        this.updateBrightness(EnumSkyBlock.SKY, new BlockPosition(i, i1, j), chunk); // Paper
        """);
        source.insert("head World/applyPhysics(BlockPosition, Block)", """
                if (captureBlockStates) { return; } // Paper - Cancel all physics during placement
        """);
        source.insert("before World/a(BlockPosition, Block, BlockPosition)", """
            public void neighborChanged(BlockPosition pos, Block blockIn, BlockPosition fromPos) { a(pos, blockIn, fromPos); } // Paper - OBFHELPER
        """);
        source.insert("before World/a(BlockPosition, Block, BlockPosition)/call doPhysics", """
                        // CraftBukkit start
                        CraftWorld world = ((WorldServer) this).getWorld();
                        if (world != null && ((WorldServer)this).hasPhysicsEvent) { // Paper
                            BlockPhysicsEvent event = new BlockPhysicsEvent(world.getBlockAt(blockposition.getX(), blockposition.getY(), blockposition.getZ()), CraftBlockData.fromData(iblockdata), world.getBlockAt(blockposition1.getX(), blockposition1.getY(), blockposition1.getZ()));
                            this.getServer().getPluginManager().callEvent(event);

                            if (event.isCancelled()) {
                                return;
                            }
                        }
                        // CraftBukkit end
        """);
        source.insert("before World/a(BlockPosition, Block, BlockPosition)/throwable", """
                    // Spigot Start
                    } catch (StackOverflowError ex) {\s
                        lastPhysicsProblem = new BlockPosition(blockposition);
                        // Spigot End
        """);
        source.insert("after World/getLightLevel(BlockPosition, int)/if [3/3]", """
                        if (!this.isLoaded(blockposition)) return 0; // Paper
        """);
        source.insert("before World/a(HeightMap.Type, int, int)", """
            public final int getHighestBlockY(final HeightMap.Type heightmap, final int x, final int z) { return this.a(heightmap, x, z); } // Paper - OBFHELPER
        """);
        source.replace("before World/getBrightness(EnumSkyBlock, BlockPosition)/return", "tail World/getBrightness(EnumSkyBlock, BlockPosition)", """
                Chunk chunk; // Paper
                return !blockposition.isValidLocation() ? enumskyblock.c : ((chunk = this.getChunkIfLoaded(blockposition)) == null ? enumskyblock.c : chunk.getBrightness(enumskyblock, blockposition)); // Paper - optimize ifChunkLoaded
        """);
        source.replace("head World/a(EnumSkyBlock, BlockPosition, int)", "before World/a(EnumSkyBlock, BlockPosition, int)/call isLoaded", """
                if (blockposition.isValidLocation()) { // Paper
        """);
        source.insert("before World/getType(BlockPosition)", """
            // Paper - async variant
            public java.util.concurrent.CompletableFuture<IBlockData> getTypeAsync(BlockPosition blockposition) {
                int x = blockposition.getX();
                int z = blockposition.getZ();
                if (captureTreeGeneration) {
                    Iterator<CraftBlockState> it = capturedBlockStates.iterator();
                    while (it.hasNext()) {
                        CraftBlockState previous = it.next();
                        if (previous.getX() == x && previous.getY() == blockposition.getY() && previous.getZ() == z) {
                            return java.util.concurrent.CompletableFuture.completedFuture(previous.getHandle());
                        }
                    }
                }
                if (blockposition.isInvalidYLocation()) {
                    return java.util.concurrent.CompletableFuture.completedFuture(Blocks.VOID_AIR.getBlockData());
                } else {
                    java.util.concurrent.CompletableFuture<IBlockData> future = new java.util.concurrent.CompletableFuture<>();
                    ((ChunkProviderServer) chunkProvider).getChunkAt(x << 4, z << 4, true, true, (chunk) -> {
                        future.complete(chunk.getType(blockposition));
                    });
                    return future;
                }
            }
            // Paper end

        """);
        source.replace("head World/getType(BlockPosition)", "after World/getType(BlockPosition)/call k", """
                // CraftBukkit start - tree generation
                if (captureTreeGeneration) { // If any of this logic updates, update async variant above
                    Iterator<CraftBlockState> it = capturedBlockStates.iterator();
                    while (it.hasNext()) { // If any of this logic updates, update async variant above
                        CraftBlockState previous = it.next();
                        if (previous.getX() == blockposition.getX() && previous.getY() == blockposition.getY() && previous.getZ() == blockposition.getZ()) {
                            return previous.getHandle(); // If any of this logic updates, update async variant above
                        }
                    } // If any of this logic updates, update async variant above
                }
                // CraftBukkit end
                if (blockposition.isInvalidYLocation()) { // Paper
        """);
        source.insert("after World/getType(BlockPosition)", """
            // Paper start
            public Fluid getFluidIfLoaded(BlockPosition blockposition) {
                if (blockposition.isInvalidYLocation()) { // Paper
                    return getFluid(blockposition);
                } else {
                    Chunk chunk = this.getChunkIfLoaded(blockposition);
        """);
        source.insert("before World/getFluid(BlockPosition)", """
                    return chunk != null ? chunk.getFluid(blockposition) : null;
                }
            }
            // Paper end
        """);
        source.replace("head World/getFluid(BlockPosition)", "after World/getFluid(BlockPosition)/call k", """
                if (blockposition.isInvalidYLocation()) { // Paper
        """);
        source.insert("before World/L()", """
            public boolean isDayTime() { return L(); } // Paper - OBFHELPER
        """);
        source.replace("before World/rayTrace(Vec3D, Vec3D, FluidCollisionOption, boolean, boolean)/iblockdata", "before World/rayTrace(Vec3D, Vec3D, FluidCollisionOption, boolean, boolean)/fluid", """
                        IBlockData iblockdata = this.getTypeIfLoaded(blockposition); // Paper
                        if (iblockdata == null) return null; // Paper
        """);
        source.replace("before World/rayTrace(Vec3D, Vec3D, FluidCollisionOption, boolean, boolean)/iblockdata1", "before World/rayTrace(Vec3D, Vec3D, FluidCollisionOption, boolean, boolean)/fluid1", """
                            IBlockData iblockdata1 = this.getTypeIfLoaded(blockposition); // Paper
                            if (iblockdata1 == null) return null; // Paper
        """);
        source.insert("before World/a(EntityHuman, double, double, double, SoundEffect, SoundCategory, float, float)", """
            // Paper start - OBFHELPER
            public final void sendSoundEffect(@Nullable EntityHuman fromEntity, double x, double y, double z, SoundEffect soundeffect, SoundCategory soundcategory, float volume, float pitch) {
                this.a(fromEntity, x, y, z, soundeffect, soundcategory, volume, pitch);
            }
            // Paper end

        """);
        source.insert("head World/addEntity(Entity)", """
                // CraftBukkit start - Used for entities other than creatures
                return addEntity(entity, SpawnReason.DEFAULT);
            }

            public boolean addEntity(Entity entity, SpawnReason spawnReason) { // Changed signature, added SpawnReason
                // Paper start
                if (entity.spawnReason == null) entity.spawnReason = spawnReason;
                if (regionLimited != null) {
                    return regionLimited.addEntity(entity, spawnReason);
                }
                // Paper end
                org.spigotmc.AsyncCatcher.catchOp( "entity add"); // Spigot
                if (entity.valid) { MinecraftServer.LOGGER.error("Attempted Double World add on " + entity, new Throwable()); return true; } // Paper
                if (!CraftEventFactory.doEntityAddEventCalling(this, entity, spawnReason)) {
                    return false;
                }
                // CraftBukkit end

        """);
        source.replace("after World/addEntity(Entity)/j", "after World/addEntity(Entity)/flag", """
                boolean flag = true; // Paper - always load chunks for entity adds

                // Paper start - Set origin location when the entity is being added to the world
                if (entity.origin == null) {
                    entity.origin = entity.getBukkitEntity().getLocation();
                }
                // Paper end
        """);
        source.insert("before World/addEntity(Entity)/call everyoneSleeping", """
                        this.playersByName.put(entityhuman.getName(), entityhuman);
                        // Paper end
        """);
        source.insert("after World/addEntity(Entity)/call a", """
                    if (entity.dead) return false; // Paper - don't add dead entities, chunk registration may of killed it
        """);
        source.insert("tail World/b(Entity)", """
                entity.valid = true; // CraftBukkit
                entity.shouldBeRemoved = false; // Paper - shouldn't be removed after being re-added
                new com.destroystokyo.paper.event.entity.EntityAddToWorldEvent(entity.getBukkitEntity()).callEvent(); // Paper - fire while valid
        """);
        source.insert("tail World/c(Entity)", """
                new com.destroystokyo.paper.event.entity.EntityRemoveFromWorldEvent(entity.getBukkitEntity()).callEvent(); // Paper - fire while valid
                entity.valid = false; // CraftBukkit
        """);
        source.insert("head World/kill(Entity)", """
                org.spigotmc.AsyncCatcher.catchOp( "entity kill"); // Spigot
        """);
        source.insert("after World/kill(Entity)/call remove", """
                    this.playersByName.remove(entity.getName()); // Paper - World EntityHuman Lookup Optimizations
                    // Spigot start
                    for ( WorldPersistentData worldData : worldMaps.worldMap.values() )
                    {
                        for (Object o : worldData.data.values() )
                        {
                            if ( o instanceof WorldMap )
                            {
                                WorldMap map = (WorldMap) o;
                                map.humans.remove( (EntityHuman) entity );
                                for ( Iterator<WorldMap.WorldMapHumanTracker> iter = (Iterator<WorldMap.WorldMapHumanTracker>) map.h.iterator(); iter.hasNext(); )
                                {
                                    if ( iter.next().trackee == entity )
                                    {
                                        map.decorations.remove(entity.getDisplayName().getString()); // Paper
                                        iter.remove();
                                    }
                                }
                            }
                        }
                    }
                    // Spigot end
        """);
        source.insert("head World/removeEntity(Entity)", """
                org.spigotmc.AsyncCatcher.catchOp( "entity remove"); // Spigot
        """);
        source.insert("before World/removeEntity(Entity)/call everyoneSleeping", """
                    this.playersByName.remove(entity.getName()); // Paper - World EntityHuman Lookup Optimizations
        """);
        source.insert("before World/removeEntity(Entity)/i", """
                // if (!guardEntityList) { // Spigot - It will get removed after the tick if we are ticking // Paper - move down
        """);
        source.replace("before World/removeEntity(Entity)/conditional_and", "after World/removeEntity(Entity)/call getChunkAt", """
                Chunk chunk = entity.getCurrentChunk(); // Paper
                if (chunk != null) chunk.removeEntity(entity); // Paper
                entity.shouldBeRemoved = true; // Paper
                ((com.destroystokyo.paper.PaperWorldEntityList) entityList).updateEntityCount(entity, -1); // Paper

                if (!guardEntityList) { // Spigot - It will get removed after the tick if we are ticking // Paper - always remove from current chunk above
                // CraftBukkit start - Decrement loop variable field if we've already ticked this entity
                int index = this.entityList.indexOf(entity);
                if (index != -1) {
                    if (index <= this.tickPosition) {
                        this.tickPosition--;
                    }
                    this.entityList.remove(index);
        """);
        source.replace("after World/removeEntity(Entity)/if [2/2]", "before World/removeEntity(Entity)/call c", """
                // CraftBukkit end
                } // Spigot
        """);
        source.insert("after World/tickEntities()/call get [1/5]", """
                    // CraftBukkit start - Fixed an NPE
                    if (entity == null) {
                        continue;
                    }
                    // CraftBukkit end
        """);
        source.insert("after World/tickEntities()/call exitEnter [1/4]", """
                timings.entityRemoval.startTiming(); // Paper
        """);
        source.replace("after World/tickEntities()/j", "before World/tickEntities()/k", """
                // Paper start - Set based removal lists
                for (Iterator<Entity> it = this.g.iterator(); it.hasNext() ; ) {
                    entity = it.next(); // Paper
        """);
        source.replace("World/tickEntities()/if [3/17]", """
                    Chunk chunk = entity.getCurrentChunk(); // Paper
                    if (chunk != null) chunk.removeEntity(entity); // Paper
                //} // Paper - merge

                //for (Entity e : this.g) { // Paper - merge
                    this.c(entity); // Paper use entity
        """);
        source.replace("after World/tickEntities()/block [8/32]", "after World/tickEntities()/block [10/32]", """
                // Paper end
        """);
        source.insert("after World/tickEntities()/call p_", """
                timings.entityRemoval.stopTiming(); // Paper
        """);
        source.replace("before World/tickEntities()/block [11/32]", "before World/tickEntities()/entity1", """
                org.spigotmc.ActivationRange.activateEntities(this); // Spigot
                timings.entityTick.startTiming(); // Spigot
                guardEntityList = true; // Spigot
                // CraftBukkit start - Use field for loop variable
                co.aikar.timings.TimingHistory.entityTicks += this.entityList.size(); // Paper
                int entitiesThisCycle = 0;
                // Paper start - Disable tick limiters
                //if (tickPosition < 0) tickPosition = 0;
                for (tickPosition = 0; tickPosition < entityList.size(); tickPosition++) {
                    // Paper end
                    entity = (Entity) this.entityList.get(this.tickPosition);
                    // CraftBukkit end
        """);
        source.insert("before World/tickEntities()/call g", """
                            entity.tickTimer.startTiming(); // Paper
        """);
        source.insert("after World/tickEntities()/call g", """
                            entity.tickTimer.stopTiming(); // Paper
        """);
        source.replace("after World/tickEntities()/throwable1", "after World/tickEntities()/throw [2/3]", """
                            entity.tickTimer.stopTiming();
                            // Paper start - Prevent tile entity and entity crashes
                            String msg = "Entity threw exception at " + entity.world.getWorld().getName() + ":" + entity.locX + "," + entity.locY + "," + entity.locZ;
                            System.err.println(msg);
                            throwable1.printStackTrace();
                            getServer().getPluginManager().callEvent(new ServerExceptionEvent(new ServerInternalException(msg, throwable1)));
                            entity.dead = true;
                            continue;
                            // Paper end
        """);
        source.replace("World/tickEntities()/if [8/17]", """
                        // Paper start
                        Chunk chunk = entity.getCurrentChunk();
                        if (chunk != null) chunk.removeEntity(entity);
                        // Paper end
        """);
        source.replace("before World/tickEntities()/call remove [2/4]", "before World/tickEntities()/call c [2/2]", """
                        guardEntityList = false; // Spigot
                        this.entityList.remove(this.tickPosition--); // CraftBukkit - Use field for loop variable
                        guardEntityList = true; // Spigot
        """);
        source.insert("after World/tickEntities()/block [11/32]", """
                guardEntityList = false; // Spigot
        """);
        source.insert("before World/tickEntities()/call exitEnter [3/4]", """
                timings.entityTick.stopTiming(); // Spigot
        """);
        source.insert("before World/tickEntities()/if [9/17]", """
                timings.tileEntityTick.startTiming(); // Spigot
        """);
        source.replace("head World/tickEntities()/block [19/32]", "before World/tickEntities()/call clear [2/3]", """
                    // Paper start - Use alternate implementation with faster contains
                    java.util.Set<TileEntity> toRemove = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
                    toRemove.addAll(tileEntityListUnload);
                    this.tileEntityListTick.removeAll(toRemove);
                    // Paper end
                    //this.tileEntityList.removeAll(this.tileEntityListUnload); // Paper - remove unused list
        """);
        source.replace("before World/tickEntities()/iterator", "after World/tickEntities()/call next", """
                // Spigot start
                // Iterator iterator = this.tileEntityListTick.iterator();
                int tilesThisCycle = 0;
                for (tileTickPosition = 0; tileTickPosition < tileEntityListTick.size(); tileTickPosition++) { // Paper - Disable tick limiters
                    tileTickPosition = (tileTickPosition < tileEntityListTick.size()) ? tileTickPosition : 0;
                    TileEntity tileentity = (TileEntity) this.tileEntityListTick.get(tileTickPosition);
                    // Spigot start
                    if (tileentity == null) {
                        getServer().getLogger().severe("Spigot has detected a null entity and has removed it, preventing a crash");
                        tilesThisCycle--;
                        this.tileEntityListTick.remove(tileTickPosition--);
                        continue;
                    }
                    // Spigot end
        """);
        source.replace("World/tickEntities()/access K", """
                        // Paper start - Skip ticking in chunks scheduled for unload
                        net.minecraft.server.Chunk chunk = tileentity.getCurrentChunk();
                        boolean shouldTick = chunk != null;
                        if(this.paperConfig.skipEntityTickingInChunksScheduledForUnload)
                            shouldTick = shouldTick && chunk.scheduledForUnload == null;
                        if (shouldTick && this.K.a(blockposition)) {
                            // Paper end
        """);
        source.insert("after World/tickEntities()/lambda_expression", """
                                tileentity.tickTimer.startTiming(); // Spigot
        """);
        source.replace("after World/tickEntities()/throwable2", "after World/tickEntities()/throw [3/3]", """
                                // Paper start - Prevent tile entity and entity crashes
                                String msg = "TileEntity threw exception at " + tileentity.world.getWorld().getName() + ":" + tileentity.position.getX() + "," + tileentity.position.getY() + "," + tileentity.position.getZ();
                                System.err.println(msg);
                                throwable2.printStackTrace();
                                getServer().getPluginManager().callEvent(new ServerExceptionEvent(new ServerInternalException(msg, throwable2)));
                                tilesThisCycle--;
                                this.tileEntityListTick.remove(tileTickPosition--);
                                continue;
                                // Paper end
        """);
        source.insert("after World/tickEntities()/try [3/3]", """
                            // Spigot start
                            finally {
                                tileentity.tickTimer.stopTiming();
                            }
                            // Spigot end
        """);
        source.replace("head World/tickEntities()/block [26/32]", "after World/tickEntities()/call d", """
                        tilesThisCycle--;
                        this.tileEntityListTick.remove(tileTickPosition--);
                        //this.tileEntityList.remove(tileentity); // Paper - remove unused list
                        // Paper start
                        net.minecraft.server.Chunk chunk = tileentity.getCurrentChunk();
                        if (chunk != null) {
                            chunk.removeTileEntity(tileentity.getPosition());
                            // Paper end
        """);
        source.insert("before World/tickEntities()/assignment [15/15]", """
                timings.tileEntityTick.stopTiming(); // Spigot
                timings.tileEntityPending.startTiming(); // Spigot
        """);
        source.insert("before World/tickEntities()/call contains", """
                            /* CraftBukkit start - Order matters, moved down
        """);
        source.insert("after World/tickEntities()/if [16/17]", """
                            // CraftBukkit end */
        """);
        source.insert("after World/tickEntities()/call notify", """
                                // CraftBukkit start
                                // From above, don't screw this up - SPIGOT-1746
                                if (true) { // Paper - remove unused list
                                    this.a(tileentity1);
                                }
                                // CraftBukkit end
        """);
        source.insert("before World/tickEntities()/call exit [4/5]", """
                timings.tileEntityPending.stopTiming(); // Spigot
                co.aikar.timings.TimingHistory.tileEntityTicks += this.tileEntityListTick.size(); // Paper
        """);
        source.replace("head World/a(TileEntity)", "after World/a(TileEntity)/flag", """
                boolean flag = true; // Paper - remove unused list
        """);
        source.replace("World/a(TileEntity)/instance_of", """
                if (flag && tileentity instanceof ITickable && !this.tileEntityListTick.contains(tileentity)) { // Paper
        """);
        source.replace("before World/entityJoinedWorld(Entity, boolean)/instance_of", "after World/entityJoinedWorld(Entity, boolean)/if [2/14]", """
                // CraftBukkit start - check if chunks are loaded as done in previous versions
                // TODO: Go back to Vanilla behaviour when comfortable
                // Spigot start
                // Chunk startingChunk = this.getChunkIfLoaded(MathHelper.floor(entity.locX) >> 4, MathHelper.floor(entity.locZ) >> 4);
                if (flag && !org.spigotmc.ActivationRange.checkIfActive(entity)) {
                    entity.ticksLived++;
                    entity.inactiveTick();
                    // Spigot end
                    return;
        """);
        source.insert("after World/entityJoinedWorld(Entity, boolean)/if [1/14]", """
                // CraftBukkit end
        """);
        source.insert("after World/entityJoinedWorld(Entity, boolean)/prefix_increment", """
                    ++co.aikar.timings.TimingHistory.activatedEntityTicks; // Paper
        """);
        source.insert("after World/entityJoinedWorld(Entity, boolean)/call tick", """
                        entity.postTick(); // CraftBukkit
        """);
        source.replace("after World/entityJoinedWorld(Entity, boolean)/divide [1/3]", "before World/entityJoinedWorld(Entity, boolean)/k", """
                j = Math.min(15, Math.max(0, MathHelper.floor(entity.locY / 16.0D))); // Paper - stay consistent with chunk add/remove behavior
        """);
        source.replace("World/entityJoinedWorld(Entity, boolean)/call bN", """
                    if (!entity.valid && !entity.bN() && !this.isChunkLoaded(i, k, true)) { // Paper - always load chunks to register valid entities location
        """);
        source.insert("after World/entityJoinedWorld(Entity, boolean)/if [13/14]", """
            }
        """);
        source.insert("tail World/entityJoinedWorld(Entity, boolean)", """
            // Paper start - Based on method below
            /**
             * @param entity causing the action ex. block placer
             * @param voxelshape area to search within
             * @return if there are no visible players colliding
             */
            public boolean checkNoVisiblePlayerCollisions(@Nullable Entity entity, VoxelShape voxelshape) {
                if (voxelshape.isEmpty()) {
                    return true;
                } else {
                    List list = this.getEntities((Entity) null, voxelshape.getBoundingBox());

                    for (int i = 0; i < list.size(); ++i) {
                        Entity entity1 = (Entity) list.get(i);

                        if (entity instanceof EntityPlayer && entity1 instanceof EntityPlayer) {
                            if (!((EntityPlayer) entity).getBukkitEntity().canSee(((EntityPlayer) entity1).getBukkitEntity())) {
                                continue;
                            }
                        }

                        if (!entity1.dead && entity1.blocksEntitySpawning()) {
                            return false;
                        }
                    }

                    return true;
                }
        """);
        source.insert("after World/entityJoinedWorld(Entity, boolean)", """
            // Paper end
        """);
        source.insert("after World/a(Entity, VoxelShape)", """

            // Paper start - Prevent armor stands from doing entity lookups
            @Override
            public boolean getCubes(@Nullable Entity entity, AxisAlignedBB axisAlignedBB) {
                if (entity instanceof EntityArmorStand && !entity.world.paperConfig.armorStandEntityLookups) return false;
                return GeneratorAccess.super.getCubes(entity, axisAlignedBB);
            }
            // Paper end
        """);
        source.insert("before World/getTileEntity(BlockPosition)", """
            public Map<BlockPosition, TileEntity> capturedTileEntities = Maps.newHashMap();
        """);
        source.replace("World/getTileEntity(BlockPosition)/call k", """
                if (blockposition.isInvalidYLocation()) { // Paper
        """);
        source.replace("World/getTileEntity(BlockPosition)/tileentity", """
                    // CraftBukkit start
                    TileEntity tileentity = null; // Paper
                    if (!capturedTileEntities.isEmpty() && (tileentity = capturedTileEntities.get(blockposition)) != null) { // Paper
                        return tileentity; // Paper
                    }
                    // CraftBukkit end

                    //TileEntity tileentity = null; // Paper - move up
        """);
        source.replace("head World/setTileEntity(BlockPosition, TileEntity)", "after World/setTileEntity(BlockPosition, TileEntity)/call k", """
                if (!blockposition.isInvalidYLocation()) { // Paper
        """);
        source.insert("after World/setTileEntity(BlockPosition, TileEntity)/call x", """
                        // CraftBukkit start
                        if (captureBlockStates) {
                            tileentity.setWorld(this);
                            tileentity.setPosition(blockposition);
                            capturedTileEntities.put(blockposition, tileentity);
                            return;
                        }
                        // CraftBukkit end
        """);
        source.insert("before World/setTileEntity(BlockPosition, TileEntity)/call add", """
                            tileentity.setWorld(this); // Spigot - No null worlds
        """);
        source.replace("World/n(BlockPosition)/access tileEntityList", """
                        //this.tileEntityList.remove(tileentity); // Paper - remove unused list
        """);
        source.replace("head World/p(BlockPosition)", "after World/p(BlockPosition)/call k", """
                if (blockposition.isInvalidYLocation()) { // Paper
        """);
        source.replace("World/p(BlockPosition)/chunk", """
                    Chunk chunk = this.getChunkIfLoaded(blockposition.getX() >> 4, blockposition.getZ() >> 4); // Paper - optimize ifLoaded
        """);
        source.insert("tail World/w()/block [3/19]", """

                        // CraftBukkit start
                        for (int idx = 0; idx < this.players.size(); ++idx) {
                            if (((EntityPlayer) this.players.get(idx)).world == this) {
                                ((EntityPlayer) this.players.get(idx)).tickWeather();
                            }
                        }
                        // CraftBukkit end
        """);
        source.replace("head World/c(EnumSkyBlock, BlockPosition)", "after World/c(EnumSkyBlock, BlockPosition)/logical_complement", """
                // CraftBukkit start - Use neighbor cache instead of looking up
                Chunk chunk = this.getChunkIfLoaded(blockposition.getX() >> 4, blockposition.getZ() >> 4);
                // Paper start - optimize light updates where chunk is known
                return updateBrightness(enumskyblock, blockposition, chunk);
            }
            public boolean updateBrightness(EnumSkyBlock enumskyblock, BlockPosition blockposition, Chunk chunk) {
                // Paper end
                if (chunk == null || !chunk.areNeighborsLoaded(1) /*!this.areChunksLoaded(blockposition, 17, false)*/) {
                    // CraftBukkit end
        """);
        source.insert("before World/a(Entity, VoxelShape, VoxelShape, Set<Entity>)", """
            // Paper start - Use lists instead of streams
        """);
        source.replace("head World/a(Entity, VoxelShape, VoxelShape, Set<Entity>)", "after World/a(Entity, VoxelShape, VoxelShape, Set<Entity>)/stream", """
                return a_list(entity, voxelshape, voxelshape1, set).stream();
            }
        """);
        source.replace("before World/a(Entity, VoxelShape, VoxelShape, Set<Entity>)/return", "tail World/a(Entity, VoxelShape, VoxelShape, Set<Entity>)", """
            public List<VoxelShape> a_list(@Nullable Entity entity, VoxelShape voxelshape, VoxelShape voxelshape1, Set<Entity> set) {
                List<VoxelShape> shapes = IIBlockAccess.super.a_list(entity, voxelshape, voxelshape1, set); // CraftBukkit - decompile error // Paper - Use list impl
                if (entity == null) {
                    return shapes;
                } else {
                    shapes.addAll(this.getEmptyCollisionShapes(entity, voxelshape, set));
                    return shapes;
                }
                // Paper end
        """);
        source.insert("after World/a(Class<? extends T>, Predicate<? super T>)/entity", """
                    if (entity.shouldBeRemoved) continue; // Paper
        """);
        source.replace("before World/a(Class<? extends T>, Predicate<? super T>)/if", "after World/a(Class<? extends T>, Predicate<? super T>)/call add", """
                    if (oclass.isAssignableFrom(entity.getClass()) && predicate.test((T) entity)) { // CraftBukkit - decompile error
                        list.add((T) entity); // CraftBukkit - decompile error
        """);
        source.replace("before World/b(Class<? extends T>, Predicate<? super T>)/if", "after World/b(Class<? extends T>, Predicate<? super T>)/call add", """
                    if (oclass.isAssignableFrom(entity.getClass()) && predicate.test((T) entity)) { // CraftBukkit - decompile error
                        list.add((T) entity); // CraftBukkit - decompile error
        """);
        source.replace("after World/a(Class<? extends T>, AxisAlignedBB, T)/i", "after World/a(Class<? extends T>, AxisAlignedBB, T)/t2", """
                    T t2 = (T) list.get(i); // CraftBukkit - decompile error
        """);
        source.insert("after World/a(Class<?>, int)/entity", """
                    if (entity.shouldBeRemoved) continue; // Paper
                    // CraftBukkit start - Split out persistent check, don't apply it to special persistent mobs
                    if (entity instanceof EntityInsentient) {
                        EntityInsentient entityinsentient = (EntityInsentient) entity;
                        if (entityinsentient.isTypeNotPersistent() && entityinsentient.isPersistent()) {
                            continue;
                        }
                    }
        """);
        source.replace("World/a(Class<?>, int)/instance_of", """
                    if (true || !(entity instanceof EntityInsentient) || !((EntityInsentient) entity).isPersistent()) {
                        // CraftBukkit end
        """);
        source.insert("before World/a(Stream<Entity>)", """
            public void addChunkEntities(Stream<Entity> collection) { a(collection); } // Paper - OBFHELPER
        """);
        source.insert("head World/a(Stream<Entity>)", """
                org.spigotmc.AsyncCatcher.catchOp( "entity world add"); // Spigot
        """);
        source.insert("after World/a(Stream<Entity>)/entity", """
                    if (entity == null || entity.dead || entity.valid) { // Paper - prevent adding already added or dead entities
                        return;
                    }
        """);
        source.insert("before World/u(BlockPosition)", """
            public int isBlockIndirectlyGettingPowered(BlockPosition pos) { return u(pos); } // Paper - OBFHELPER
        """);
        source.insert("after World/a(double, double, double, double, Predicate<Entity>)/call get", """
                    // CraftBukkit start - Fixed an NPE
                    if (entityhuman1 == null || entityhuman1.dead) {
                        continue;
                    }
                    // CraftBukkit end
        """);
        source.replace("before World/isPlayerNearby(double, double, double, double)/call test", "before World/isPlayerNearby(double, double, double, double)/d4", """
                    if (IEntitySelector.f.test(entityhuman) && entityhuman.affectsSpawning) { // Paper - Affects Spawning API
        """);
        source.insert("before World/a(double, double, double, double, double, Function<EntityHuman, Double>, Predicate<EntityHuman>)/call test", """
                    // Paper start
                    // move distance check up, if set, check distance^2 is less than XZlimit^2, continue
                    // 4th method param is XZlimit (at least at the time of commit)
                    double d6 = entityhuman1.d(d0, entityhuman1.locY, d2);
                    if (d3 < 0.0D || d6 < d3 * d3)
        """);
        source.replace("World/a(double, double, double, double, double, Function<EntityHuman, Double>, Predicate<EntityHuman>)/d6", """
                        // Paper end
        """);
        source.insert("after World/a(String)/s", """
                // Paper start - World EntityHuman Lookup Optimizations
                /*
        """);
        source.insert("tail World/a(String)", """
                */
                return this.playersByName.get(s);
                // Paper end
        """);
        source.insert("before World/b(UUID)/i", """
                // Paper start - World EntityHuman Lookup Optimizations
                /*
        """);
        source.insert("tail World/b(UUID)", """
                */
                Entity entity = ((WorldServer)this).entitiesByUUID.get(uuid);
                return entity instanceof EntityHuman ? (EntityHuman) entity : null;
                // Paper end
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
        source.insert("before World/e(int, int)", """
            public boolean isSpawnChunk(int i,  int j) { return e(i, j); } // Paper - OBFHELPER
        """);
        source.insert("after World/e(int, int)/flag", """
                short keepLoadedRange = paperConfig.keepLoadedRange; // Paper
        """);
        source.replace("before World/e(int, int)/return", "tail World/e(int, int)", """
                return k >= -keepLoadedRange && k <= keepLoadedRange && l >= -keepLoadedRange && l <= keepLoadedRange && this.keepSpawnInMemory; // CraftBukkit - Added 'this.keepSpawnInMemory' // Paper - Re-add range var
        """);
    }
}
