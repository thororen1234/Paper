package io.papermc.paper.transforms.net.minecraft.world.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class World implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access Lists", """
        import co.aikar.timings.Timing;
        import co.aikar.timings.Timings;
        import com.destroystokyo.paper.antixray.ChunkPacketBlockController; // Paper - Anti-Xray
        import com.destroystokyo.paper.antixray.ChunkPacketBlockControllerAntiXray; // Paper - Anti-Xray
        import com.destroystokyo.paper.event.server.ServerExceptionEvent;
        import com.destroystokyo.paper.exception.ServerInternalException;
        import com.google.common.base.MoreObjects;
        """);
        source.insert("after access ResourceKey", """
        import net.minecraft.server.MCUtil;
        """);
        source.insert("before access PlayerChunk", """
        import net.minecraft.server.level.EntityPlayer;
        """);
        source.insert("before access player", """
        import net.minecraft.world.entity.decoration.EntityArmorStand;
        """);
        source.insert("before access Blocks", """
        import net.minecraft.world.level.block.BlockRedstoneTorch;
        """);
        source.insert("after access phys", """
        import net.minecraft.world.phys.shapes.OperatorBoolean;
        import net.minecraft.world.phys.shapes.VoxelShape;
        import net.minecraft.world.phys.shapes.VoxelShapeCollision;
        import net.minecraft.world.phys.shapes.VoxelShapes;
        """);
        source.insert("after access Logger", """

        // CraftBukkit start
        import java.util.HashMap;
        import java.util.Map;
        import net.minecraft.network.protocol.game.PacketPlayOutWorldBorder;
        import net.minecraft.server.level.WorldServer;
        import net.minecraft.world.entity.item.EntityItem;
        import net.minecraft.world.level.border.IWorldBorderListener;
        import org.bukkit.Bukkit;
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
        source.replace("before World/<init>(WorldDataMutable, ResourceKey<World>, DimensionManager, Supplier<GameProfilerFiller>, boolean, boolean, long)", "head World/<init>(WorldDataMutable, ResourceKey<World>, DimensionManager, Supplier<GameProfilerFiller>, boolean, boolean, long)", """
            // CraftBukkit start Added the following
            private final ResourceKey<DimensionManager> typeKey;
            private final CraftWorld world;
            public boolean pvpMode;
            public boolean keepSpawnInMemory = true;
            public org.bukkit.generator.ChunkGenerator generator;
            public static final boolean DEBUG_ENTITIES = Boolean.getBoolean("debug.entities"); // Paper

            public boolean captureBlockStates = false;
            public boolean captureTreeGeneration = false;
            public Map<BlockPosition, org.bukkit.craftbukkit.block.CraftBlockState> capturedBlockStates = new java.util.LinkedHashMap<>(); // Paper
            public Map<BlockPosition, TileEntity> capturedTileEntities = new java.util.LinkedHashMap<>(); // Paper
            public List<EntityItem> captureDrops;
            public long ticksPerAnimalSpawns;
            public long ticksPerMonsterSpawns;
            public long ticksPerWaterSpawns;
            public long ticksPerWaterAmbientSpawns;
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

            public CraftWorld getWorld() {
                return this.world;
            }

            public CraftServer getServer() {
                return (CraftServer) Bukkit.getServer();
            }

            // Paper start
            @Override
            public boolean isChunkLoaded(int x, int z) {
                return ((WorldServer)this).getChunkIfLoaded(x, z) != null;
            }
            // Paper end

            public ResourceKey<DimensionManager> getTypeKey() {
                return typeKey;
            }

            // Paper start - fix and optimise world upgrading
            // copied from below
            public static ResourceKey<DimensionManager> getDimensionKey(DimensionManager manager) {
                return ((org.bukkit.craftbukkit.CraftServer)org.bukkit.Bukkit.getServer()).getHandle().getServer().customRegistry.a().c(manager).orElseThrow(() -> {
                    return new IllegalStateException("Unregistered dimension type: " + manager);
                });
            }
            // Paper end - fix and optimise world upgrading

            protected World(WorldDataMutable worlddatamutable, ResourceKey<World> resourcekey, final DimensionManager dimensionmanager, Supplier<GameProfilerFiller> supplier, boolean flag, boolean flag1, long i, org.bukkit.generator.ChunkGenerator gen, org.bukkit.World.Environment env, java.util.concurrent.Executor executor) { // Paper
                this.spigotConfig = new org.spigotmc.SpigotWorldConfig(((net.minecraft.world.level.storage.WorldDataServer) worlddatamutable).getName()); // Spigot
                this.paperConfig = new com.destroystokyo.paper.PaperWorldConfig(((net.minecraft.world.level.storage.WorldDataServer) worlddatamutable).getName(), this.spigotConfig); // Paper
                this.chunkPacketBlockController = this.paperConfig.antiXray ? new ChunkPacketBlockControllerAntiXray(this, executor) : ChunkPacketBlockController.NO_OPERATION_INSTANCE; // Paper - Anti-Xray
                this.generator = gen;
                this.world = new CraftWorld((WorldServer) this, gen, env);
                this.ticksPerAnimalSpawns = this.getServer().getTicksPerAnimalSpawns(); // CraftBukkit
                this.ticksPerMonsterSpawns = this.getServer().getTicksPerMonsterSpawns(); // CraftBukkit
                this.ticksPerWaterSpawns = this.getServer().getTicksPerWaterSpawns(); // CraftBukkit
                this.ticksPerWaterAmbientSpawns = this.getServer().getTicksPerWaterAmbientSpawns(); // CraftBukkit
                this.ticksPerAmbientSpawns = this.getServer().getTicksPerAmbientSpawns(); // CraftBukkit
                this.typeKey = (ResourceKey) this.getServer().getHandle().getServer().customRegistry.a().c(dimensionmanager).orElseThrow(() -> {
                    return new IllegalStateException("Unregistered dimension type: " + dimensionmanager);
                });
                // CraftBukkit end
        """);
        source.replace("head World/<init>(WorldDataMutable, ResourceKey<World>, DimensionManager, Supplier<GameProfilerFiller>, boolean, boolean, long)/anonymous/getCenterX()/block", "tail World/<init>(WorldDataMutable, ResourceKey<World>, DimensionManager, Supplier<GameProfilerFiller>, boolean, boolean, long)/anonymous/getCenterX()", """
                            return super.getCenterX(); // CraftBukkit
        """);
        source.replace("head World/<init>(WorldDataMutable, ResourceKey<World>, DimensionManager, Supplier<GameProfilerFiller>, boolean, boolean, long)/anonymous/getCenterZ()/block", "tail World/<init>(WorldDataMutable, ResourceKey<World>, DimensionManager, Supplier<GameProfilerFiller>, boolean, boolean, long)/anonymous/getCenterZ()", """
                            return super.getCenterZ(); // CraftBukkit
        """);
        source.insert("tail World/<init>(WorldDataMutable, ResourceKey<World>, DimensionManager, Supplier<GameProfilerFiller>, boolean, boolean, long)", """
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
        source.insert("before World/s_()", """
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

            // Paper start - moved up from WorldServer
            public BlockPosition getSpawn() {
                BlockPosition blockposition = new BlockPosition(this.worldData.a(), this.worldData.b(), this.worldData.c());

                if (!this.getWorldBorder().a(blockposition)) {
                    blockposition = this.getHighestBlockYAt(HeightMap.Type.MOTION_BLOCKING, new BlockPosition(this.getWorldBorder().getCenterX(), 0.0D, this.getWorldBorder().getCenterZ()));
                }

                return blockposition;
            }
            // Paper end
        """);
        source.replace("head World/isValidLocation(BlockPosition)", "tail World/isValidLocation(BlockPosition)", """
                return blockposition.isValidLocation(); // Paper - use better/optimized check
        """);
        source.replace("before World/getChunkAtWorldCoords(BlockPosition)", "head World/getChunkAtWorldCoords(BlockPosition)", """
            public final Chunk getChunkAtWorldCoords(BlockPosition blockposition) { // Paper - help inline
        """);
        source.replace("head World/getChunkAt(int, int)", "tail World/getChunkAt(int, int)", """
            public final Chunk getChunkAt(int i, int j) { // Paper - final to help inline
                return (Chunk) this.getChunkAt(i, j, ChunkStatus.FULL, true); // Paper - avoid a method jump
            }

            // Paper start - if loaded
            @Nullable
            @Override
            public final IChunkAccess getChunkIfLoadedImmediately(int x, int z) {
                return ((WorldServer)this).chunkProvider.getChunkAtIfLoadedImmediately(x, z);
        """);
        source.replace("head World/getChunkAt(int, int, ChunkStatus, boolean)", "after World/getChunkAt(int, int, ChunkStatus, boolean)/i", """
            public final IBlockData getTypeIfLoaded(BlockPosition blockposition) {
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
            public final Fluid getFluidIfLoaded(BlockPosition blockposition) {
                IChunkAccess chunk = this.getChunkIfLoadedImmediately(blockposition.getX() >> 4, blockposition.getZ() >> 4);

                return chunk == null ? null : chunk.getFluid(blockposition);
            }

            public final boolean isLoaded(BlockPosition blockposition) {
                return getChunkIfLoaded(blockposition.getX() >> 4, blockposition.getZ() >> 4) != null; // Paper
            }

            public final boolean isLoadedAndInBounds(BlockPosition blockposition) { // Paper - final for inline
                return getWorldBorder().isInBounds(blockposition) && getChunkIfLoadedImmediately(blockposition.getX() >> 4, blockposition.getZ() >> 4) != null;
            }

            public Chunk getChunkIfLoaded(int x, int z) { // Overridden in WorldServer for ABI compat which has final
                return ((WorldServer) this).getChunkProvider().getChunkAtIfLoadedImmediately(x, z);
            }
            public final Chunk getChunkIfLoaded(BlockPosition blockposition) {
                return ((WorldServer) this).getChunkProvider().getChunkAtIfLoadedImmediately(blockposition.getX() >> 4, blockposition.getZ() >> 4);
            }

            //  reduces need to do isLoaded before getType
            public final IBlockData getTypeIfLoadedAndInBounds(BlockPosition blockposition) {
                return getWorldBorder().isInBounds(blockposition) ? getTypeIfLoaded(blockposition) : null;
            }
            // Paper end

            @Override
            public final IChunkAccess getChunkAt(int i, int j, ChunkStatus chunkstatus, boolean flag) { // Paper - final for inline
        """);
        source.replace("head World/setTypeAndData(BlockPosition, IBlockData, int)", "after World/setTypeAndData(BlockPosition, IBlockData, int)/i", """
            public final boolean setTypeAndData(BlockPosition blockposition, IBlockData iblockdata, int i) { // Paper - final for inline
        """);
        source.insert("after World/a(BlockPosition, IBlockData, int, int)/i", """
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
        source.replace("World/a(BlockPosition, IBlockData, int, int)/iblockdata1", """

                    // CraftBukkit start - capture blockstates
                    boolean captured = false;
                    if (this.captureBlockStates && !this.capturedBlockStates.containsKey(blockposition)) {
                        CraftBlockState blockstate = (CraftBlockState) world.getBlockAt(blockposition.getX(), blockposition.getY(), blockposition.getZ()).getState(); // Paper - use CB getState to get a suitable snapshot
                        blockstate.setFlag(i); // Paper - set flag
                        this.capturedBlockStates.put(blockposition.immutableCopy(), blockstate);
                        captured = true;
                    }
                    // CraftBukkit end

                    IBlockData iblockdata1 = chunk.setType(blockposition, iblockdata, (i & 64) != 0, (i & 1024) == 0); // CraftBukkit custom NO_PLACE flag
                    this.chunkPacketBlockController.onBlockChange(this, blockposition, iblockdata, iblockdata1, i); // Paper - Anti-Xray
        """);
        source.insert("head World/a(BlockPosition, IBlockData, int, int)/block [5/13]", """
                        // CraftBukkit start - remove blockstate if failed (or the same)
                        if (this.captureBlockStates && captured) {
                            this.capturedBlockStates.remove(blockposition);
                        }
                        // CraftBukkit end
        """);
        source.insert("before World/a(BlockPosition, IBlockData, int, int)/if [5/10]", """
                        /*
        """);
        source.insert("after World/a(BlockPosition, IBlockData, int, int)/if [4/9]", """
                        */

                        // CraftBukkit start
                        if (!this.captureBlockStates) { // Don't notify clients or update physics while capturing blockstates
                            // Modularize client and physic updates
                            // Spigot start
                            try {
                                notifyAndUpdatePhysics(blockposition, chunk, iblockdata1, iblockdata, iblockdata2, i, j);
                            } catch (StackOverflowError ex) {
                                lastPhysicsProblem = new BlockPosition(blockposition);
                            }
                            // Spigot end
                        }
                        // CraftBukkit end
        """);
        source.insert("tail World/a(BlockPosition, IBlockData, IBlockData)", """
            // CraftBukkit start - Split off from above in order to directly send client and physic updates
            public void notifyAndUpdatePhysics(BlockPosition blockposition, Chunk chunk, IBlockData oldBlock, IBlockData newBlock, IBlockData actualBlock, int i, int j) {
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

                    if ((i & 1) != 0) {
                        this.update(blockposition, iblockdata1.getBlock());
                        if (!this.isClientSide && iblockdata.isComplexRedstone()) {
                            this.updateAdjacentComparators(blockposition, newBlock.getBlock());
                        }
                    }

                    if ((i & 16) == 0 && j > 0) {
                        int k = i & -34;

                        // CraftBukkit start
                        iblockdata1.b(this, blockposition, k, j - 1); // Don't call an event for the old block to limit event spam
                        CraftWorld world = ((WorldServer) this).getWorld();
                        if (world != null && ((WorldServer)this).hasPhysicsEvent) { // Paper
                            BlockPhysicsEvent event = new BlockPhysicsEvent(world.getBlockAt(blockposition.getX(), blockposition.getY(), blockposition.getZ()), CraftBlockData.fromData(iblockdata));
                            this.getServer().getPluginManager().callEvent(event);

                            if (event.isCancelled()) {
                                return;
                            }
                        }
                        // CraftBukkit end
                        iblockdata.a((GeneratorAccess) this, blockposition, k, j - 1);
                        iblockdata.b(this, blockposition, k, j - 1);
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
        source.insert("after World/a(BlockPosition, boolean, Entity, int)/fluid", """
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
        source.replace("World/a(BlockPosition, boolean, Entity, int)/instance_of", """
                    if (playEffect && !(iblockdata.getBlock() instanceof BlockFireAbstract)) { // Paper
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
        source.replace("World/getType(BlockPosition)/chunk", """
                    Chunk chunk = (Chunk) this.getChunkProvider().getChunkAt(blockposition.getX() >> 4, blockposition.getZ() >> 4, ChunkStatus.FULL, true); // Paper - manually inline to reduce hops and avoid unnecessary null check to reduce total byte code size, this should never return null and if it does we will see it the next line but the real stack trace will matter in the chunk engine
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
        source.replace("before World/tickBlockEntities()/call getWorldBorder", "before World/tickBlockEntities()/try", """
                        Chunk chunk; PlayerChunk playerChunk; if ((chunk = tileentity.getCurrentChunk()) != null && (playerChunk = chunk.playerChunk) != null && playerChunk.isTickingReady() && this.getWorldBorder().isInBounds(blockposition)) { // Paper - optimized tick ready check by inlining ChunkProviderServer.a(BlockPosition). Chunk lookup is no longer required and we can use the PlayerChunk directly available through the tile entity
        """);
        source.replace("before World/tickBlockEntities()/call getBlock", "before World/tickBlockEntities()/call tick", """
                                tileentity.tickTimer.startTiming(); // Spigot
                                if (tileentity.getTileType().isValidBlock(chunk.getType(blockposition).getBlock())) { // Paper - reuse the chunk from above, do not look it up again
        """);
        source.replace("after World/tickBlockEntities()/throwable", "after World/tickBlockEntities()/throw", """
                                if (throwable instanceof ThreadDeath) throw throwable; // Paper
                                // Paper start - Prevent tile entity and entity crashes
                                String msg = "TileEntity threw exception at " + tileentity.getWorld().getWorld().getName() + ":" + tileentity.getPosition().getX() + "," + tileentity.getPosition().getY() + "," + tileentity.getPosition().getZ();
                                System.err.println(msg);
                                throwable.printStackTrace();
                                getServer().getPluginManager().callEvent(new ServerExceptionEvent(new ServerInternalException(msg, throwable)));
                                // Paper end
                                tilesThisCycle--;
                                this.tileEntityListTick.remove(tileTickPosition--);
                                continue;
                                // Paper end
                                // Spigot start
                            } finally {
                                tileentity.tickTimer.stopTiming();
                                // Spigot end
        """);
        source.replace("head World/tickBlockEntities()/block [11/17]", "after World/tickBlockEntities()/call removeTileEntity", """
                        // Spigot start
                        tilesThisCycle--;
                        this.tileEntityListTick.remove(tileTickPosition--);
                        // Spigot end
                        //this.tileEntityList.remove(tileentity); // Paper - remove unused list
                        // Paper - prevent double chunk lookups
                        Chunk chunk; if ((chunk = this.getChunkIfLoaded(tileentity.getPosition())) != null) { // inlined contents of this.isLoaded(BlockPosition). Reuse the returned chunk instead of looking it up again
                            chunk.removeTileEntity(tileentity.getPosition(), tileentity); // Paper - remove correct TE
        """);
        source.insert("after World/tickBlockEntities()/if [6/10]", """
                        // Paper end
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
        source.replace("before World/tickBlockEntities()/if [10/10]", "after World/tickBlockEntities()/chunk", """
                            Chunk chunk; if ((chunk = this.getChunkIfLoaded(tileentity1.getPosition())) != null) {  // Paper - inlined contents of this.isLoaded(BlockPosition). Reuse the returned chunk instead of looking it up again
                                // Chunk chunk = this.getChunkAtWorldCoords(tileentity1.getPosition()); // Paper - already computed above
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
            public TileEntity getTileEntity(BlockPosition blockposition, boolean validate) {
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
        source.replace("head World/p(BlockPosition)", "tail World/p(BlockPosition)", """
                return isOutsideWorld(blockposition) ? false : isChunkLoaded(blockposition.getX() >> 4, blockposition.getZ() >> 4); // Paper
        """);
        source.replace("World/a(BlockPosition, Entity, EnumDirection)/call getX", """
                    IChunkAccess ichunkaccess = this.getChunkIfLoadedImmediately(blockposition.getX() >> 4, blockposition.getZ() >> 4); // Paper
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
        source.insert("before World/s(BlockPosition)", """
            public int isBlockIndirectlyGettingPowered(BlockPosition pos) { return this.s(pos); } // Paper - OBFHELPER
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
