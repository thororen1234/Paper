package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class World implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before use com", """
        import co.aikar.timings.Timing;
        import co.aikar.timings.Timings;
        import com.destroystokyo.paper.antixray.ChunkPacketBlockController; // Paper - Anti-Xray
        import com.destroystokyo.paper.antixray.ChunkPacketBlockControllerAntiXray; // Paper - Anti-Xray
        import com.destroystokyo.paper.event.server.ServerExceptionEvent;
        import com.destroystokyo.paper.exception.ServerInternalException;
        import com.google.common.base.MoreObjects;
        """);
        source.insert("before World", """
        // CraftBukkit start
        import java.util.HashMap;
        import java.util.Map;
        import org.bukkit.Bukkit;
        import org.bukkit.block.BlockState;
        import org.bukkit.craftbukkit.CraftServer;
        import org.bukkit.craftbukkit.CraftWorld;
        import org.bukkit.craftbukkit.block.CapturedBlockState;
        import org.bukkit.craftbukkit.block.CraftBlockState;
        import org.bukkit.craftbukkit.block.data.CraftBlockData;
        import org.bukkit.event.block.BlockPhysicsEvent;
        // CraftBukkit end

        """);
        source.replace("after World/a", "after World/tileEntityList", """
            //public final List<TileEntity> tileEntityList = Lists.newArrayList(); // Paper - remove unused list
        """);
        source.replace("after World/tileEntityListPending", "before World/serverThread", """
            protected final java.util.Set<TileEntity> tileEntityListUnload = com.google.common.collect.Sets.newHashSet();
        """);
        source.replace("before World/<init>(WorldData, DimensionManager, BiFunction<World, WorldProvider, IChunkProvider>, GameProfilerFiller, boolean)", "head World/<init>(WorldData, DimensionManager, BiFunction<World, WorldProvider, IChunkProvider>, GameProfilerFiller, boolean)", """
            // CraftBukkit start Added the following
            private final CraftWorld world;
            public boolean pvpMode;
            public boolean keepSpawnInMemory = true;
            public org.bukkit.generator.ChunkGenerator generator;
            public static final boolean DEBUG_ENTITIES = Boolean.getBoolean("debug.entities"); // Paper

            public boolean captureBlockStates = false;
            public boolean captureTreeGeneration = false;
            public Map<BlockPosition, org.bukkit.craftbukkit.block.CraftBlockState> capturedBlockStates = new HashMap<>(); // Paper
            public Map<BlockPosition, TileEntity> capturedTileEntities = new HashMap<>();
            public List<EntityItem> captureDrops;
            public long ticksPerAnimalSpawns;
            public long ticksPerMonsterSpawns;
            public long ticksPerWaterSpawns;
            public long ticksPerAmbientSpawns;
            // Paper start
            public int wakeupInactiveRemainingAnimals;
            public int wakeupInactiveRemainingFlying;
            public int wakeupInactiveRemainingMonsters;
            public int wakeupInactiveRemainingVillagers;
            // Paper end
            public boolean populating;
            public final org.spigotmc.SpigotWorldConfig spigotConfig; // Spigot

            public final com.destroystokyo.paper.PaperWorldConfig paperConfig; // Paper
            public final ChunkPacketBlockController chunkPacketBlockController; // Paper - Anti-Xray

            public final co.aikar.timings.WorldTimingsHandler timings; // Paper
            public static BlockPosition lastPhysicsProblem; // Spigot
            private org.spigotmc.TickLimiter entityLimiter;
            private org.spigotmc.TickLimiter tileLimiter;
            private int tileTickPosition;
            public final Map<Explosion.CacheKey, Float> explosionDensityCache = new HashMap<>(); // Paper - Optimize explosions
            public java.util.ArrayDeque<BlockRedstoneTorch.RedstoneUpdateInfo> redstoneUpdateInfos; // Paper - Move from Map in BlockRedstoneTorch to here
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
            List<StructureStart> strongholdStuctures = Lists.newArrayList();
            final java.lang.Object stuctureLock = new Object();
            // Paper end

            public CraftWorld getWorld() {
                return this.world;
            }

            public CraftServer getServer() {
                return (CraftServer) Bukkit.getServer();
            }

            public Chunk getChunkIfLoaded(int x, int z) {
                return ((ChunkProviderServer) this.chunkProvider).getChunkAtIfLoadedImmediately(x, z); // Paper
            }
            // Paper start
            @Override
            public boolean isChunkLoaded(int x, int z) {
                return getChunkIfLoaded(x, z) != null;
            }


            // Paper end

            protected World(WorldData worlddata, DimensionManager dimensionmanager, java.util.concurrent.Executor executor, BiFunction<World, WorldProvider, IChunkProvider> bifunction, GameProfilerFiller gameprofilerfiller, boolean flag, org.bukkit.generator.ChunkGenerator gen, org.bukkit.World.Environment env) { // Paper - executor
                this.spigotConfig = new org.spigotmc.SpigotWorldConfig( worlddata.getName() ); // Spigot
                this.paperConfig = new com.destroystokyo.paper.PaperWorldConfig(worlddata.getName(), this.spigotConfig); // Paper
                this.chunkPacketBlockController = this.paperConfig.antiXray ? new ChunkPacketBlockControllerAntiXray(this.paperConfig, executor) : ChunkPacketBlockController.NO_OPERATION_INSTANCE; // Paper - Anti-Xray
                this.generator = gen;
                if (dimensionmanager.world == null) dimensionmanager.world = (WorldServer) this; // Paper
                this.world = new CraftWorld((WorldServer) this, gen, env);
                this.ticksPerAnimalSpawns = this.getServer().getTicksPerAnimalSpawns(); // CraftBukkit
                this.ticksPerMonsterSpawns = this.getServer().getTicksPerMonsterSpawns(); // CraftBukkit
                this.ticksPerWaterSpawns = this.getServer().getTicksPerWaterSpawns(); // CraftBukkit
                this.ticksPerAmbientSpawns = this.getServer().getTicksPerAmbientSpawns(); // CraftBukkit
                // CraftBukkit end
        """);
        source.insert("tail World/<init>(WorldData, DimensionManager, BiFunction<World, WorldProvider, IChunkProvider>, GameProfilerFiller, boolean)", """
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
                // CraftBukkit end
                timings = new co.aikar.timings.WorldTimingsHandler(this); // Paper - code below can generate new world and access timings
                this.keepSpawnInMemory = this.paperConfig.keepSpawnInMemory; // Paper
                this.entityLimiter = new org.spigotmc.TickLimiter(spigotConfig.entityMaxTickTime);
                this.tileLimiter = new org.spigotmc.TickLimiter(spigotConfig.tileMaxTickTime);
        """);
        source.insert("after World/<init>(WorldData, DimensionManager, BiFunction<World, WorldProvider, IChunkProvider>, GameProfilerFiller, boolean)", """

            // Paper start
            // ret true if no collision
            public final boolean checkEntityCollision(IBlockData data, Entity source, VoxelShapeCollision voxelshapedcollision,
                                                      BlockPosition position, boolean checkCanSee) {
                // Copied from IWorldReader#a(IBlockData, BlockPosition, VoxelShapeCollision) & EntityAccess#a(Entity, VoxelShape)
                VoxelShape voxelshape = data.getCollisionShape(this, position, voxelshapedcollision);
                if (voxelshape.isEmpty()) {
                    return true;
                }

                voxelshape = voxelshape.offset((double) position.getX(), (double) position.getY(), (double) position.getZ());
                if (voxelshape.isEmpty()) {
                    return true;
                }

                List<Entity> entities = this.getEntities(null, voxelshape.getBoundingBox());
                for (int i = 0, len = entities.size(); i < len; ++i) {
                    Entity entity = entities.get(i);

                    if (checkCanSee && source instanceof EntityPlayer && entity instanceof EntityPlayer
                        && !((EntityPlayer) source).getBukkitEntity().canSee(((EntityPlayer) entity).getBukkitEntity())) {
                        continue;
                    }

                    // !entity1.dead && entity1.i && (entity == null || !entity1.x(entity));
                    // elide the last check since vanilla calls with entity = null
                    // only we care about the source for the canSee check
                    if (entity.dead || !entity.blocksEntitySpawning()) {
                        continue;
                    }

                    if (VoxelShapes.applyOperation(voxelshape, VoxelShapes.of(entity.getBoundingBox()), OperatorBoolean.AND)) {
                        return false;
                    }
                }

                return true;
            }
            // Paper end
        """);
        source.replace("head World/isValidLocation(BlockPosition)", "tail World/isValidLocation(BlockPosition)", """
                return blockposition.isValidLocation();
        """);
        source.replace("head World/isOutsideWorld(BlockPosition)", "tail World/isOutsideWorld(BlockPosition)", """
                return blockposition.isInvalidYLocation();
        """);
        source.insert("after World/getChunkAt(int, int)/i", """
                // Paper start - optimise this for loaded chunks
                if (Thread.currentThread() == this.serverThread) {
                    Chunk ifLoaded = ((WorldServer) this).getChunkProvider().getChunkAtIfLoadedMainThread(i, j);
                    if (ifLoaded != null) {
                        return ifLoaded;
                    }
                }
                // Paper end
        """);
        source.insert("after World/getChunkAt(int, int)", """

            // Paper start - if loaded
            @Nullable
            @Override
            public IChunkAccess getChunkIfLoadedImmediately(int x, int z) {
                return ((ChunkProviderServer)this.chunkProvider).getChunkAtIfLoadedImmediately(x, z);
            }

            @Override
            public IBlockData getTypeIfLoaded(BlockPosition blockposition) {
                // CraftBukkit start - tree generation
                if (captureTreeGeneration) {
                    CraftBlockState previous = capturedBlockStates.get(blockposition);
                    if (previous != null) {
                        return previous.getHandle();
                    }
                }
                // CraftBukkit end
                if (!isValidLocation(blockposition)) {
                    return Blocks.AIR.getBlockData();
                }
                IChunkAccess chunk = this.getChunkIfLoadedImmediately(blockposition.getX() >> 4, blockposition.getZ() >> 4);

                return chunk == null ? null : chunk.getType(blockposition);
            }

            @Override
            public Fluid getFluidIfLoaded(BlockPosition blockposition) {
                IChunkAccess chunk = this.getChunkIfLoadedImmediately(blockposition.getX() >> 4, blockposition.getZ() >> 4);

                return chunk == null ? null : chunk.getFluid(blockposition);
            }

            public boolean isLoaded(BlockPosition blockposition) {
                return getChunkIfLoaded(blockposition.getX() >> 4, blockposition.getZ() >> 4) != null; // Paper
            }


            public boolean isLoadedAndInBounds(BlockPosition blockposition) {
                return getWorldBorder().isInBounds(blockposition) && getChunkIfLoadedImmediately(blockposition.getX() >> 4, blockposition.getZ() >> 4) != null;
            }
            public Chunk getChunkIfLoaded(BlockPosition blockposition) {
                return getChunkIfLoaded(blockposition.getX() >> 4, blockposition.getZ() >> 4);
            }

            //  reduces need to do isLoaded before getType
            public IBlockData getTypeIfLoadedAndInBounds(BlockPosition blockposition) {
                return getWorldBorder().isInBounds(blockposition) ? getTypeIfLoaded(blockposition) : null;
            }
            // Paper end
        """);
        source.insert("after World/setTypeAndData(BlockPosition, IBlockData, int)/i", """
                // CraftBukkit start - tree generation
                if (this.captureTreeGeneration) {
                    // Paper start
                    IBlockData type = getType(blockposition);
                    if (!type.isDestroyable()) return false;
                    // Paper end
                    CraftBlockState blockstate = capturedBlockStates.get(blockposition);
                    if (blockstate == null) {
                        blockstate = CapturedBlockState.getTreeBlockState(this, blockposition, i);
                        this.capturedBlockStates.put(blockposition.immutableCopy(), blockstate);
                    }
                    blockstate.setData(iblockdata);
                    return true;
                }
                // CraftBukkit end
        """);
        source.replace("World/setTypeAndData(BlockPosition, IBlockData, int)/iblockdata1", """

                    // CraftBukkit start - capture blockstates
                    boolean captured = false;
                    if (this.captureBlockStates && !this.capturedBlockStates.containsKey(blockposition)) {
                        CraftBlockState blockstate = (CraftBlockState) world.getBlockAt(blockposition.getX(), blockposition.getY(), blockposition.getZ()).getState(); // Paper - use CB getState to get a suitable snapshot
                        this.capturedBlockStates.put(blockposition.immutableCopy(), blockstate);
                        captured = true;
                    }
                    // CraftBukkit end

                    IBlockData iblockdata1 = chunk.setType(blockposition, iblockdata, (i & 64) != 0, (i & 1024) == 0); // CraftBukkit custom NO_PLACE flag
                    this.chunkPacketBlockController.onBlockChange(this, blockposition, iblockdata, iblockdata1, i); // Paper - Anti-Xray
        """);
        source.insert("head World/setTypeAndData(BlockPosition, IBlockData, int)/block [5/13]", """
                        // CraftBukkit start - remove blockstate if failed (or the same)
                        if (this.captureBlockStates && captured) {
                            this.capturedBlockStates.remove(blockposition);
                        }
                        // CraftBukkit end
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
        source.insert("tail World/a(BlockPosition, IBlockData, IBlockData)", """
            // CraftBukkit start - Split off from above in order to directly send client and physic updates
            public void notifyAndUpdatePhysics(BlockPosition blockposition, Chunk chunk, IBlockData oldBlock, IBlockData newBlock, IBlockData actualBlock, int i) {
                IBlockData iblockdata = newBlock;
                IBlockData iblockdata1 = oldBlock;
                IBlockData iblockdata2 = actualBlock;
                if (iblockdata2 == iblockdata) {
                    if (iblockdata1 != iblockdata2) {
                        this.b(blockposition, iblockdata1, iblockdata2);
                    }

                    if ((i & 2) != 0 && (!this.isClientSide || (i & 4) == 0) && (this.isClientSide || chunk == null || (chunk.getState() != null && chunk.getState().isAtLeast(PlayerChunk.State.TICKING)))) { // allow chunk to be null here as chunk.isReady() is false when we send our notification during block placement // Paper - diff on change, see below
                        this.notify(blockposition, iblockdata1, iblockdata, i);
                        // Paper start - per player view distance - allow block updates for non-ticking chunks in player view distance
                        // if copied from above
                    } else if ((i & 2) != 0 && (!this.isClientSide || (i & 4) == 0) && (this.isClientSide || chunk == null || ((WorldServer)this).getChunkProvider().playerChunkMap.playerViewDistanceBroadcastMap.getObjectsInRange(MCUtil.getCoordinateKey(blockposition)) != null)) {
                        ((WorldServer)this).getChunkProvider().flagDirty(blockposition);
                        // Paper end - per player view distance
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
                        iblockdata.a(this, blockposition, j);
                        iblockdata.b(this, blockposition, j);
                    }

                    this.a(blockposition, iblockdata1, iblockdata2);
                }
            }
            // CraftBukkit end

        """);
        source.replace("before World/a(BlockPosition, boolean)", "after World/a(BlockPosition, boolean)/flag", """
            public boolean setAir(BlockPosition blockposition) { return this.a(blockposition, false); } // Paper - OBFHELPER
            public boolean setAir(BlockPosition blockposition, boolean moved) { return this.a(blockposition, moved); } // Paper - OBFHELPER
            @Override public boolean a(BlockPosition blockposition, boolean flag) { // Paper - OBFHELPER
        """);
        source.insert("after World/a(BlockPosition, boolean, Entity)/fluid", """
                    // Paper start - while the above setAir method is named same and looks very similar
                    // they are NOT used with same intent and the above should not fire this event. The above method is more of a BlockSetToAirEvent,
                    // it doesn't imply destruction of a block that plays a sound effect / drops an item.
                    boolean playEffect = true;
                    if (com.destroystokyo.paper.event.block.BlockDestroyEvent.getHandlerList().getRegisteredListeners().length > 0) {
                        com.destroystokyo.paper.event.block.BlockDestroyEvent event = new com.destroystokyo.paper.event.block.BlockDestroyEvent(MCUtil.toBukkitBlock(this, blockposition), fluid.getBlockData().createCraftBlockData(), flag);
                        if (!event.callEvent()) {
                            return false;
                        }
                        playEffect = event.playEffect();
                    }
                    // Paper end
        """);
        source.replace("World/a(BlockPosition, boolean, Entity)/call triggerEffect", """
                    if (playEffect) this.triggerEffect(2001, blockposition, Block.getCombinedId(iblockdata)); // Paper
        """);
        source.insert("after World/update(BlockPosition, Block)/not_equal_to", """
                    // CraftBukkit start
                    if (populating) {
                        return;
                    }
                    // CraftBukkit end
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
                    } catch (StackOverflowError ex) {
                        lastPhysicsProblem = new BlockPosition(blockposition);
                        // Spigot End
        """);
        source.replace("before World/a(HeightMap.Type, int, int)", "after World/a(HeightMap.Type, int, int)/i", """
            public final int getHighestBlockY(final HeightMap.Type heightmap, final int x, final int z) { return this.a(heightmap, x, z); } // Paper - OBFHELPER
            @Override public int a(HeightMap.Type heightmap_type, int i, int j) { // Paper - OBFHELPER
        """);
        source.insert("before World/getType(BlockPosition)/if", """
                // CraftBukkit start - tree generation
                if (captureTreeGeneration) {
                    CraftBlockState previous = capturedBlockStates.get(blockposition); // Paper
                    if (previous != null) {
                        return previous.getHandle();
                    }
                }
                // CraftBukkit end
        """);
        source.replace("head World/isDay()", "tail World/isDay()", """
                return this.worldProvider.getDimensionManager().getType() == DimensionManager.OVERWORLD && this.c < 4; // CraftBukkit
        """);
        source.replace("head World/isNight()", "tail World/isNight()", """
                return this.worldProvider.getDimensionManager().getType() == DimensionManager.OVERWORLD && !this.isDay(); // CraftBukkit
        """);
        source.insert("tail World/playSound(EntityHuman, double, double, double, SoundEffect, SoundCategory, float, float)", """
            // Paper start - OBFHELPER
            public final void sendSoundEffect(@Nullable EntityHuman fromEntity, double x, double y, double z, SoundEffect soundeffect, SoundCategory soundcategory, float volume, float pitch) {
                this.playSound(fromEntity, x, y, z, soundeffect, soundcategory, volume, pitch);
            }
            // Paper end
        """);
        source.replace("World/a(TileEntity)/flag", """
                boolean flag = true; // Paper - remove unused list
        """);
        source.replace("World/a(TileEntity)/instance_of", """
                if (flag && tileentity instanceof ITickable && !this.tileEntityListTick.contains(tileentity)) { // Paper
        """);
        source.insert("after World/tickBlockEntities()/call enter", """
                timings.tileEntityTick.startTiming(); // Spigot
        """);
        source.replace("head World/tickBlockEntities()/block [2/17]", "before World/tickBlockEntities()/call clear [1/2]", """
                    // Paper start - Use alternate implementation with faster contains
                    java.util.Set<TileEntity> toRemove = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
                    toRemove.addAll(tileEntityListUnload);
                    this.tileEntityListTick.removeAll(toRemove);
                    // Paper end
                    //this.tileEntityList.removeAll(this.tileEntityListUnload); // Paper - remove unused list
        """);
        source.replace("before World/tickBlockEntities()/iterator", "after World/tickBlockEntities()/call next", """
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
        source.insert("before World/tickBlockEntities()/call getBlock", """
                                tileentity.tickTimer.startTiming(); // Spigot
        """);
        source.replace("after World/tickBlockEntities()/throwable", "after World/tickBlockEntities()/throw", """
                                if (throwable instanceof ThreadDeath) throw throwable; // Paper
                                // Paper start - Prevent tile entity and entity crashes
                                String msg = "TileEntity threw exception at " + tileentity.world.getWorld().getName() + ":" + tileentity.position.getX() + "," + tileentity.position.getY() + "," + tileentity.position.getZ();
                                System.err.println(msg);
                                throwable.printStackTrace();
                                getServer().getPluginManager().callEvent(new ServerExceptionEvent(new ServerInternalException(msg, throwable)));
                                // Paper end
                                tilesThisCycle--;
                                this.tileEntityListTick.remove(tileTickPosition--);
                                continue;
                                // Paper end
        """);
        source.insert("after World/tickBlockEntities()/try", """
                            // Spigot start
                            finally {
                                tileentity.tickTimer.stopTiming();
                            }
                            // Spigot end
        """);
        source.replace("head World/tickBlockEntities()/block [11/17]", "before World/tickBlockEntities()/if [6/10]", """
                        // Spigot start
                        tilesThisCycle--;
                        this.tileEntityListTick.remove(tileTickPosition--);
                        // Spigot end
                        //this.tileEntityList.remove(tileentity); // Paper - remove unused list
        """);
        source.insert("before World/tickBlockEntities()/assignment [2/2]", """
                timings.tileEntityTick.stopTiming(); // Spigot
                timings.tileEntityPending.startTiming(); // Spigot
        """);
        source.insert("before World/tickBlockEntities()/call contains", """
                            /* CraftBukkit start - Order matters, moved down
        """);
        source.insert("after World/tickBlockEntities()/if [9/10]", """
                            // CraftBukkit end */
        """);
        source.insert("after World/tickBlockEntities()/call notify", """
                                // CraftBukkit start
                                // From above, don't screw this up - SPIGOT-1746
                                if (true) { // Paper - remove unused list
                                    this.a(tileentity1);
                                }
                                // CraftBukkit end
        """);
        source.insert("before World/tickBlockEntities()/call exit [2/2]", """
                timings.tileEntityPending.stopTiming(); // Spigot
                co.aikar.timings.TimingHistory.tileEntityTicks += this.tileEntityListTick.size(); // Paper
        """);
        source.insert("tail World/tickBlockEntities()", """
                spigotConfig.currentPrimedTnt = 0; // Spigot
        """);
        source.replace("after World/a(Consumer<Entity>, Entity)/throwable", "after World/a(Consumer<Entity>, Entity)/throw", """
                    if (throwable instanceof ThreadDeath) throw throwable; // Paper
                    // Paper start - Prevent tile entity and entity crashes
                    String msg = "Entity threw exception at " + entity.world.getWorld().getName() + ":" + entity.locX() + "," + entity.locY() + "," + entity.locZ();
                    System.err.println(msg);
                    throwable.printStackTrace();
                    getServer().getPluginManager().callEvent(new ServerExceptionEvent(new ServerInternalException(msg, throwable)));
                    entity.dead = true;
                    return;
                    // Paper end
        """);
        source.insert("after World/a(Consumer<Entity>, Entity)", """

            // Paper start - Prevent armor stands from doing entity lookups
            @Override
            public boolean getCubes(@Nullable Entity entity, AxisAlignedBB axisAlignedBB) {
                if (entity instanceof EntityArmorStand && !entity.world.paperConfig.armorStandEntityLookups) return false;
                return GeneratorAccess.super.getCubes(entity, axisAlignedBB);
            }
            // Paper end
        """);
        source.insert("before World/getTileEntity(BlockPosition)/blockposition", """
            // CraftBukkit start
        """);
        source.insert("after World/getTileEntity(BlockPosition)/modifiers", """
                return getTileEntity(blockposition, true);
            }

            @Nullable
            protected TileEntity getTileEntity(BlockPosition blockposition, boolean validate) {
                // CraftBukkit end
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
        source.insert("after World/setTileEntity(BlockPosition, TileEntity)/not_equal_to", """
                        // CraftBukkit start
                        if (captureBlockStates) {
                            tileentity.setLocation(this, blockposition);
                            capturedTileEntities.put(blockposition.immutableCopy(), tileentity);
                            return;
                        }
                        // CraftBukkit end
        """);
        source.replace("head World/removeTileEntity(BlockPosition)", "after World/removeTileEntity(BlockPosition)/tileentity", """
                TileEntity tileentity = this.getTileEntity(blockposition, false); // CraftBukkit
        """);
        source.replace("World/removeTileEntity(BlockPosition)/access tileEntityList", """
                        //this.tileEntityList.remove(tileentity); // Paper - remove unused list
        """);
        source.replace("head World/n(BlockPosition)", "tail World/n(BlockPosition)", """
                return isOutsideWorld(blockposition) ? false : isChunkLoaded(blockposition.getX() >> 4, blockposition.getZ() >> 4); // Paper
        """);
        source.replace("World/a(BlockPosition, Entity)/call getX", """
                    IChunkAccess ichunkaccess = this.getChunkIfLoadedImmediately(blockposition.getX() >> 4, blockposition.getZ() >> 4); // Paper
        """);
        source.insert("before World/getEntities(Entity, AxisAlignedBB, Predicate<? super Entity>)", """
            // Paper start - optimise hard collision handling
            @Override
            public List<Entity> getHardCollidingEntities(@Nullable Entity entity, AxisAlignedBB axisalignedbb) {
                // copied from below
                List<Entity> list = Lists.newArrayList();
                int i = MathHelper.floor((axisalignedbb.minX - 2.0D) / 16.0D);
                int j = MathHelper.floor((axisalignedbb.maxX + 2.0D) / 16.0D);
                int k = MathHelper.floor((axisalignedbb.minZ - 2.0D) / 16.0D);
                int l = MathHelper.floor((axisalignedbb.maxZ + 2.0D) / 16.0D);

                ChunkProviderServer chunkProvider = ((ChunkProviderServer)this.chunkProvider);

                for (int i1 = i; i1 <= j; ++i1) {
                    for (int j1 = k; j1 <= l; ++j1) {
                        Chunk chunk = chunkProvider.getChunkAtIfLoadedMainThread(i1, j1);

                        if (chunk != null) {
                            chunk.getHardCollidingEntities(entity, axisalignedbb, list);
                        }
                    }
                }

                return list;
            }
            // Paper end - optimise hard collision handling

        """);
        source.replace("after World/getEntities(Entity, AxisAlignedBB, Predicate<? super Entity>)/j1", "after World/getEntities(Entity, AxisAlignedBB, Predicate<? super Entity>)/chunk", """
                        Chunk chunk = (Chunk)this.getChunkIfLoadedImmediately(i1, j1); // Paper
        """);
        source.replace("after World/a(EntityTypes<T>, AxisAlignedBB, Predicate<? super T>)/j1", "after World/a(EntityTypes<T>, AxisAlignedBB, Predicate<? super T>)/chunk", """
                        Chunk chunk = (Chunk)this.getChunkIfLoadedImmediately(i1, j1); // Paper
        """);
        source.replace("before World/a(Class<? extends T>, AxisAlignedBB, Predicate<? super T>)", "after World/a(Class<? extends T>, AxisAlignedBB, Predicate<? super T>)/oclass", """
            public <T extends Entity> List<T> getEntities(Class<? extends T> oclass, AxisAlignedBB axisalignedbb, @Nullable Predicate<? super T> predicate) { return a(oclass, axisalignedbb, predicate); } // Paper - OBFHELPER
            @Override public <T extends Entity> List<T> a(Class<? extends T> oclass, AxisAlignedBB axisalignedbb, @Nullable Predicate<? super T> predicate) {
        """);
        source.replace("after World/a(Class<? extends T>, AxisAlignedBB, Predicate<? super T>)/j1", "after World/a(Class<? extends T>, AxisAlignedBB, Predicate<? super T>)/chunk", """
                        Chunk chunk = (Chunk)this.getChunkIfLoadedImmediately(i1, j1); // Paper
        """);
        source.replace("after World/b(Class<? extends T>, AxisAlignedBB, Predicate<? super T>)/j1", "after World/b(Class<? extends T>, AxisAlignedBB, Predicate<? super T>)/chunk", """
                        Chunk chunk = (Chunk)this.getChunkIfLoadedImmediately(i1, j1); // Paper
        """);
        source.insert("before World/q(BlockPosition)", """
            public int isBlockIndirectlyGettingPowered(BlockPosition pos) { return this.q(pos); } // Paper - OBFHELPER
        """);
        source.replace("head World/a()", "before World/a()/if", """
                this.a(this.worldData.getTime() + 1L); // Paper - diff on change, we want the below to be ran right after this
                ((TickListServer)this.getBlockTickList()).nextTick(); // Paper
                ((TickListServer)this.getFluidTickList()).nextTick(); // Paper
        """);
        source.insert("head World/a(int, int, int, int)", """
                // Paper start - allow use of mutable pos
                BlockPosition.MutableBlockPosition ret = new BlockPosition.MutableBlockPosition();
                this.getRandomBlockPosition(i, j, k, l, ret);
                return ret.immutableCopy();
            }

            public final BlockPosition.MutableBlockPosition getRandomBlockPosition(int i, int j, int k, int l, BlockPosition.MutableBlockPosition out) {
                // Paper end
        """);
        source.replace("before World/a(int, int, int, int)/and", "tail World/a(int, int, int, int)", """
                out.setValues(i + (i1 & 15), j + (i1 >> 16 & l), k + (i1 >> 8 & 15)); // Paper - change to setValues call
                return out; // Paper
        """);
        source.replace("before World/d()", "head World/d()/block", """
            public BiomeManager getBiomeManager() { return d(); } // Paper - OBFHELPER
            @Override public BiomeManager d() {
        """);
    }
}
