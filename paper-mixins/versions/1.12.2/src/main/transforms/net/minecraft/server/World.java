package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class World implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("package", """
            package net.minecraft.server;
        """);
        source.insert("before access Function", """
        import com.destroystokyo.paper.event.server.ServerExceptionEvent;
        import com.destroystokyo.paper.exception.ServerInternalException;
        """);
        source.insert("before World", """
        // CraftBukkit start
        import com.google.common.collect.Maps;
        import java.util.HashMap; // Paper
        import java.util.Map;
        import org.bukkit.Bukkit;
        import org.bukkit.block.BlockState;
        import org.bukkit.craftbukkit.CraftServer;
        import org.bukkit.craftbukkit.CraftWorld;
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.craftbukkit.util.CraftMagicNumbers;
        import org.bukkit.craftbukkit.util.LongHashSet; // Paper
        import org.bukkit.event.block.BlockCanBuildEvent;
        import org.bukkit.event.block.BlockPhysicsEvent;
        import org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason;
        import org.bukkit.generator.ChunkGenerator;
        // CraftBukkit end

        // Paper start
        import java.util.Set;
        import com.destroystokyo.paper.antixray.ChunkPacketBlockController; // Anti-Xray
        import com.destroystokyo.paper.antixray.ChunkPacketBlockControllerAntiXray; // Anti-Xray
        import com.google.common.collect.Sets;
        // Paper end

        """);
        source.replace("after World/d", "after World/tileEntityList", """
            // Spigot start - guard entity list from removals
            public static final boolean DEBUG_ENTITIES = Boolean.getBoolean("debug.entities"); // Paper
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
            protected final Set<Entity> f = Sets.newHashSet(); public Set<Entity> getEntityUnloadQueue() { return f; };// Paper - OBFHELPER
            //public final List<TileEntity> tileEntityList = Lists.newArrayList(); // Paper - remove unused list
        """);
        source.replace("after World/b", "before World/players", """
            private final Set<TileEntity> tileEntityListUnload = Sets.newHashSet(); // Paper
        """);
        source.replace("after World/K", "after World/L", """
            private int L; private int getSkylightSubtracted() { return this.L; } // Paper - OBFHELPER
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
            public List<EntityItem> captureDrops;
            public long ticksPerAnimalSpawns;
            public long ticksPerMonsterSpawns;
            public boolean populating;
            private int tickPosition;
            public final org.spigotmc.SpigotWorldConfig spigotConfig; // Spigot

            public final com.destroystokyo.paper.PaperWorldConfig paperConfig; // Paper
            public final ChunkPacketBlockController chunkPacketBlockController; // Paper - Anti-Xray

            public final co.aikar.timings.WorldTimingsHandler timings; // Paper
            private boolean guardEntityList; // Spigot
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

            // Paper start
            public Chunk getChunkIfLoaded(BlockPosition blockposition) {
                return ((ChunkProviderServer) this.chunkProvider).getChunkIfLoaded(blockposition.getX() >> 4, blockposition.getZ() >> 4);
            }
            // Paper end

            public Chunk getChunkIfLoaded(int x, int z) {
                return ((ChunkProviderServer) this.chunkProvider).getChunkIfLoaded(x, z);
            }

            protected World(IDataManager idatamanager, WorldData worlddata, WorldProvider worldprovider, MethodProfiler methodprofiler, boolean flag, ChunkGenerator gen, org.bukkit.World.Environment env) {
                this.spigotConfig = new org.spigotmc.SpigotWorldConfig( worlddata.getName() ); // Spigot
                this.paperConfig = new com.destroystokyo.paper.PaperWorldConfig(worlddata.getName(), this.spigotConfig); // Paper
                this.chunkPacketBlockController = this.paperConfig.antiXray ? new ChunkPacketBlockControllerAntiXray(this.paperConfig) : ChunkPacketBlockController.NO_OPERATION_INSTANCE; // Paper - Anti-Xray
                this.generator = gen;
                this.world = new CraftWorld((WorldServer) this, gen, env);
                this.ticksPerAnimalSpawns = this.getServer().getTicksPerAnimalSpawns(); // CraftBukkit
                this.ticksPerMonsterSpawns = this.getServer().getTicksPerMonsterSpawns(); // CraftBukkit
                // CraftBukkit end
        """);
        source.insert("tail World/<init>(IDataManager, WorldData, WorldProvider, MethodProfiler, boolean)", """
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
        source.replace("before World/isValidLocation(BlockPosition)", "tail World/isValidLocation(BlockPosition)", """
            private static boolean isValidLocation(BlockPosition blockposition) { // Paper - unused but incase reflection / future uses
                return blockposition.isValidLocation(); // Paper
        """);
        source.replace("before World/E(BlockPosition)", "tail World/E(BlockPosition)", """
            private static boolean E(BlockPosition blockposition) { // Paper - unused but incase reflection / future uses
                return blockposition.isInvalidYLocation(); // Paper
        """);
        source.replace("head World/isLoaded(BlockPosition)", "tail World/isLoaded(BlockPosition)", """
                return getChunkIfLoaded(blockposition.getX() >> 4, blockposition.getZ() >> 4) != null; // Paper
        """);
        source.replace("head World/setTypeAndData(BlockPosition, IBlockData, int)", "after World/setTypeAndData(BlockPosition, IBlockData, int)/call E", """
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
                if (blockposition.isInvalidYLocation()) { // Paper
        """);
        source.insert("before World/setTypeAndData(BlockPosition, IBlockData, int)/iblockdata1", """

                    // CraftBukkit start - capture blockstates
                    BlockState blockstate = null;
                    if (this.captureBlockStates) {
                        //blockstate = org.bukkit.craftbukkit.block.CraftBlockState.getBlockState(this, blockposition.getX(), blockposition.getY(), blockposition.getZ(), i); // Paper
                        blockstate = world.getBlockAt(blockposition.getX(), blockposition.getY(), blockposition.getZ()).getState(); // Paper - use CB getState to get a suitable snapshot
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
        source.replace("World/setTypeAndData(BlockPosition, IBlockData, int)/call w", """
                            chunk.runOrQueueLightUpdate(() -> this.w(blockposition)); // Paper - Queue light update
        """);
        source.insert("before World/setTypeAndData(BlockPosition, IBlockData, int)/call isReady", """
                        /*
        """);
        source.insert("after World/setTypeAndData(BlockPosition, IBlockData, int)/if [5/7]", """
                        */

                        // CraftBukkit start
                        if (!this.captureBlockStates) { // Don't notify clients or update physics while capturing blockstates
                            // Modularize client and physic updates
                            notifyAndUpdatePhysics(blockposition, chunk, iblockdata1, iblockdata, i);
                        }
                        // CraftBukkit end
        """);
        source.insert("after World/setTypeAndData(BlockPosition, IBlockData, int)", """

            // CraftBukkit start - Split off from above in order to directly send client and physic updates
            public void notifyAndUpdatePhysics(BlockPosition blockposition, Chunk chunk, IBlockData oldBlock, IBlockData newBlock, int i) {
                if ((i & 2) != 0 && (!this.isClientSide || (i & 4) == 0) && (chunk == null || chunk.isReady())) { // allow chunk to be null here as chunk.isReady() is false when we send our notification during block placement
                    this.notify(blockposition, oldBlock, newBlock, i);
                }

                if (!this.isClientSide && (i & 1) != 0) {
                    this.update(blockposition, oldBlock.getBlock(), true);
                    if (newBlock.n()) {
                        this.updateAdjacentComparators(blockposition, newBlock.getBlock());
                    }
                } else if (!this.isClientSide && (i & 16) == 0) {
                    this.c(blockposition, newBlock.getBlock());
                }
            }
            // CraftBukkit end
        """);
        source.insert("after World/update(BlockPosition, Block, boolean)/not_equal_to", """
                    // CraftBukkit start
                    if (populating) {
                        return;
                    }
                    // CraftBukkit end
        """);
        source.insert("head World/applyPhysics(BlockPosition, Block, boolean)", """
                if (captureBlockStates) { return; } // Paper - Cancel all physics during placement
        """);
        source.insert("tail World/applyPhysics(BlockPosition, Block, boolean)", """
                this.chunkPacketBlockController.updateNearbyBlocks(this, blockposition); // Paper - Anti-Xray
        """);
        source.insert("before World/a(BlockPosition, Block, BlockPosition)/call doPhysics", """
                        // CraftBukkit start
                        CraftWorld world = ((WorldServer) this).getWorld();
                        if (world != null && !((WorldServer)this).stopPhysicsEvent) { // Paper
                            BlockPhysicsEvent event = new BlockPhysicsEvent(world.getBlockAt(blockposition.getX(), blockposition.getY(), blockposition.getZ()), CraftMagicNumbers.getId(block), blockposition1.getX(), blockposition1.getY(), blockposition1.getZ()); // Paper - add source block
                            this.getServer().getPluginManager().callEvent(event);

                            if (event.isCancelled()) {
                                return;
                            }
                        }
                        // CraftBukkit end
        """);
        source.insert("before World/a(BlockPosition, Block, BlockPosition)/catch", """
                    } catch (StackOverflowError stackoverflowerror) { // Spigot Start
                        haveWeSilencedAPhysicsCrash = true;
                        blockLocation = blockposition.getX() + ", " + blockposition.getY() + ", " + blockposition.getZ();
                        // Spigot End
        """);
        source.insert("before World/getLightLevel(BlockPosition)", """
            // Paper start - test if meets light level, return faster
            // logic copied from below
            public boolean isLightLevel(BlockPosition blockposition, int level) {
                if (blockposition.isValidLocation()) {
                    if (this.getType(blockposition).f()) {
                        if (this.c(blockposition.up(), false) >= level) {
                            return true;
                        }
                        if (this.c(blockposition.east(), false) >= level) {
                            return true;
                        }
                        if (this.c(blockposition.west(), false) >= level) {
                            return true;
                        }
                        if (this.c(blockposition.south(), false) >= level) {
                            return true;
                        }
                        if (this.c(blockposition.north(), false) >= level) {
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
            // Paper end

        """);
        source.insert("before World/c(BlockPosition, boolean)", """
            public final int getLight(BlockPosition blockposition, boolean checkNeighbors) { return this.c(blockposition, checkNeighbors); } // Paper - OBFHELPER
        """);
        source.insert("after World/c(BlockPosition, boolean)/if [8/8]", """
                        if (!this.isLoaded(blockposition)) return 0; // Paper
        """);
        source.replace("World/getBrightness(EnumSkyBlock, BlockPosition)/call isValidLocation", """
                if (!blockposition.isValidLocation()) { // Paper
        """);
        source.replace("head World/a(EnumSkyBlock, BlockPosition, int)", "before World/a(EnumSkyBlock, BlockPosition, int)/call isLoaded", """
                if (blockposition.isValidLocation()) { // Paper
        """);
        source.insert("before World/getType(BlockPosition)", """
            // Paper start - reduces need to do isLoaded before getType
            public IBlockData getTypeIfLoaded(BlockPosition blockposition) {
                // CraftBukkit start - tree generation
                final int x = blockposition.getX();
                final int y = blockposition.getY();
                final int z = blockposition.getZ();
                if (captureTreeGeneration) {
                    final IBlockData previous = getCapturedBlockType(x, y, z);
                    if (previous != null) {
                        return previous;
                    }
                }
                // CraftBukkit end
                Chunk chunk = ((ChunkProviderServer) this.chunkProvider).getChunkIfLoaded(x >> 4, z >> 4);
                if (chunk != null) {
                    return chunk.getBlockData(x, y, z);
                }
                return null;
            }
            // Paper end

        """);
        source.replace("head World/getType(BlockPosition)", "after World/getType(BlockPosition)/chunk", """
                // CraftBukkit start - tree generation
                // Paper start - optimize getType lookup to reduce instructions - getBlockData already enforces valid Y, move tree out
                final int x = blockposition.getX();
                final int y = blockposition.getY();
                final int z = blockposition.getZ();
                if (captureTreeGeneration) {
                    final IBlockData previous = getCapturedBlockType(x, y, z);
                    if (previous != null) {
                        return previous;
                    }
                }
                // CraftBukkit end
                return this.chunkProvider.getChunkAt(x >> 4, z >> 4).getBlockData(x, y, z);
                // Paper end
            }
        """);
        source.replace("World/getType(BlockPosition)/use chunk", """
            // Paper start
            private IBlockData getCapturedBlockType(int x, int y, int z) {
                Iterator<BlockState> it = capturedBlockStates.iterator();
                while (it.hasNext()) {
                    BlockState previous = it.next();
                    if (previous.getX() == x && previous.getY() == y && previous.getZ() == z) {
                        return CraftMagicNumbers.getBlock(previous.getTypeId()).fromLegacyData(previous.getRawData());
                    }
        """);
        source.insert("tail World/getType(BlockPosition)", """
                return null;
        """);
        source.insert("after World/getType(BlockPosition)", """
            // Paper end
        """);
        source.replace("World/rayTrace(Vec3D, Vec3D, boolean, boolean, boolean)/iblockdata", """
                        IBlockData iblockdata = this.getTypeIfLoaded(blockposition); // Paper
                        if (iblockdata == null) return null; // Paper
        """);
        source.replace("before World/rayTrace(Vec3D, Vec3D, boolean, boolean, boolean)/iblockdata1", "before World/rayTrace(Vec3D, Vec3D, boolean, boolean, boolean)/block1", """
                            IBlockData iblockdata1 = this.getTypeIfLoaded(blockposition); // Paper
                            if (iblockdata1 == null) return null; // Paper
        """);
        source.insert("after World/a(EntityHuman, BlockPosition, SoundEffect, SoundCategory, float, float)", """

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
                org.spigotmc.AsyncCatcher.catchOp( "entity add"); // Spigot
                if (entity == null) return false;
                if (entity.valid) { MinecraftServer.LOGGER.error("Attempted Double World add on " + entity, new Throwable()); return true; } // Paper

                org.bukkit.event.Cancellable event = null;
                if (entity instanceof EntityLiving && !(entity instanceof EntityPlayer)) {
                    boolean isAnimal = entity instanceof EntityAnimal || entity instanceof EntityWaterAnimal || entity instanceof EntityGolem;
                    boolean isMonster = entity instanceof EntityMonster || entity instanceof EntityGhast || entity instanceof EntitySlime;
                    boolean isNpc = entity instanceof NPC;

                    if (spawnReason != SpawnReason.CUSTOM) {
                        if (isAnimal && !allowAnimals || isMonster && !allowMonsters || isNpc && !getServer().getServer().getSpawnNPCs()) {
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
                } else if (entity.getBukkitEntity() instanceof org.bukkit.entity.Vehicle){
                    event = CraftEventFactory.callVehicleCreateEvent(entity);
                }
                // Spigot start
                else if (entity instanceof EntityExperienceOrb) {
                    EntityExperienceOrb xp = (EntityExperienceOrb) entity;
                    double radius = spigotConfig.expMerge;
                    if (radius > 0) {
                        // Paper start - Maximum exp value when merging - Whole section has been tweaked, see comments for specifics
                        final int maxValue = paperConfig.expMergeMaxValue;
                        final boolean mergeUnconditionally = paperConfig.expMergeMaxValue <= 0;
                        if (mergeUnconditionally || xp.value < maxValue) { // Paper - Skip iteration if unnecessary

                        List<Entity> entities = this.getEntities(entity, entity.getBoundingBox().grow(radius, radius, radius));
                        for (Entity e : entities) {
                            if (e instanceof EntityExperienceOrb) {
                                EntityExperienceOrb loopItem = (EntityExperienceOrb) e;
                                // Paper start
                                if (!loopItem.dead && !(maxValue > 0 && loopItem.value >= maxValue) && new com.destroystokyo.paper.event.entity.ExperienceOrbMergeEvent((org.bukkit.entity.ExperienceOrb) entity.getBukkitEntity(), (org.bukkit.entity.ExperienceOrb) loopItem.getBukkitEntity()).callEvent()) {
                                    long newTotal = (long)xp.value + (long)loopItem.value;
                                    if ((int) newTotal < 0) continue; // Overflow
                                    if (maxValue > 0 && newTotal > (long)maxValue) {
                                        loopItem.value = (int) (newTotal - maxValue);
                                        xp.value = maxValue;
                                    } else {
                                        xp.value += loopItem.value;
                                        loopItem.die();
                                    }
                                    // Paper end
                                }
                            }
                        }

                        } // Paper end - End iteration skip check - All tweaking ends here
                    }
                } // Spigot end

                if (event != null && (event.isCancelled() || entity.dead)) {
                    entity.dead = true;
                    return false;
                }
                // CraftBukkit end

        """);
        source.replace("after World/addEntity(Entity)/j", "after World/addEntity(Entity)/flag", """
                boolean flag = true; // Paper - always load chunks

                // Paper start - Set origin location when the entity is being added to the world
                if (entity.origin == null) {
                    entity.origin = entity.getBukkitEntity().getLocation();
                }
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
                    // Spigot start
                    for ( Object o : worldMaps.c )
                    {
                        if ( o instanceof WorldMap )
                        {
                            WorldMap map = (WorldMap) o;
                            map.k.remove( entity );
                            for ( Iterator<WorldMap.WorldMapHumanTracker> iter = (Iterator<WorldMap.WorldMapHumanTracker>) map.i.iterator(); iter.hasNext(); )
                            {
                                if ( iter.next().trackee == entity )
                                {
                                    map.decorations.remove(entity.getUniqueID()); // Paper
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
                // if (!guardEntityList) { // Spigot - It will get removed after the tick if we are ticking // Paper - move down
        """);
        source.insert("after World/removeEntity(Entity)/if [2/2]", """
                entity.shouldBeRemoved = true; // Paper
        """);
        source.replace("before World/removeEntity(Entity)/access entityList", "before World/removeEntity(Entity)/call c", """
                if (!guardEntityList) { // Spigot - It will get removed after the tick if we are ticking // Paper - always remove from current chunk above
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
        source.insert("before World/getCubes(Entity, AxisAlignedBB)/list", """
                    if (entity instanceof EntityArmorStand && !entity.world.paperConfig.armorStandEntityLookups) return arraylist; // Paper
        """);
        source.replace("head World/a(AxisAlignedBB)", "tail World/a(AxisAlignedBB)", """
                return this.a((Entity) null, axisalignedbb, true, Lists.<AxisAlignedBB>newArrayList()); // CraftBukkit - decompile error
        """);
        source.insert("after World/tickEntities()/call get [1/5]", """
                    // CraftBukkit start - Fixed an NPE
                    if (entity == null) {
                        continue;
                    }
                    // CraftBukkit end
        """);
        source.insert("after World/tickEntities()/call c [1/6]", """
                timings.entityRemoval.startTiming(); // Paper
        """);
        source.insert("after World/tickEntities()/j", """
                // Paper start - Set based removal lists
                for (Entity e : this.f) {
                    /*
                    j = e.getChunkZ();
                    int k = e.getChunkX();
        """);
        source.replace("before World/tickEntities()/block [8/32]", "after World/tickEntities()/if [3/17]", """
                    if (e.isAddedToChunk() && this.isChunkLoaded(k, j, true)) {
                        this.getChunkAt(k, j).b(e);
                    }*/
                    Chunk chunk = e.isAddedToChunk() ? e.getCurrentChunk() : null;
                    if (chunk != null) chunk.removeEntity(e);
        """);
        source.replace("before World/tickEntities()/block [10/32]", "tail World/tickEntities()/block [10/32]", """
                for (Entity e : this.f) {
                    this.c(e);
        """);
        source.insert("after World/tickEntities()/block [10/32]", """
                // Paper end
        """);
        source.insert("after World/tickEntities()/call l", """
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
                    tickPosition = (tickPosition < entityList.size()) ? tickPosition : 0;
                    entity = (Entity) this.entityList.get(this.tickPosition);
                    // CraftBukkit end
        """);
        source.insert("before World/tickEntities()/call h", """
                            entity.tickTimer.startTiming(); // Paper
        """);
        source.insert("after World/tickEntities()/call h", """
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
        source.insert("head World/tickEntities()/block [17/32]", """
                        // Paper start
                        /*
        """);
        source.replace("before World/tickEntities()/if [8/17]", "head World/tickEntities()/block [18/32]", """
                        /*if (entity.aa && this.isChunkLoaded(j, l, true)) {
        """);
        source.replace("tail World/tickEntities()/block [18/32]", "after World/tickEntities()/if [8/17]", """
                        }*/
                        Chunk chunk = entity.isAddedToChunk() ? entity.getCurrentChunk() : null;
                        if (chunk != null) chunk.removeEntity(entity);
                        // Paper end
        """);
        source.replace("before World/tickEntities()/call remove [2/4]", "before World/tickEntities()/call c [4/6]", """
                        guardEntityList = false; // Spigot
                        this.entityList.remove(this.tickPosition--); // CraftBukkit - Use field for loop variable
                        guardEntityList = true; // Spigot
        """);
        source.insert("after World/tickEntities()/block [11/32]", """
                guardEntityList = false; // Spigot
        """);
        source.insert("before World/tickEntities()/call c [5/6]", """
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
        source.replace("World/tickEntities()/access P", """
                        // Paper start - Skip ticking in chunks scheduled for unload
                        net.minecraft.server.Chunk chunk = tileentity.getCurrentChunk();
                        boolean shouldTick = chunk != null;
                        if(this.paperConfig.skipEntityTickingInChunksScheduledForUnload)
                            shouldTick = shouldTick && !chunk.isUnloading() && chunk.scheduledForUnload == null;
                        if (shouldTick && this.P.a(blockposition)) {
                            // Paper end
        """);
        source.insert("before World/tickEntities()/call e", """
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
        source.insert("before World/tickEntities()/call b [6/7]", """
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
        source.insert("after World/entityJoinedWorld(Entity, boolean)/call B_", """
                        entity.postTick(); // CraftBukkit
        """);
        source.replace("after World/entityJoinedWorld(Entity, boolean)/divide [1/3]", "before World/entityJoinedWorld(Entity, boolean)/k", """
                j = Math.min(15, Math.max(0, MathHelper.floor(entity.locY / 16.0D))); // Paper - stay consistent with chunk add/remove behavior
        """);
        source.replace("World/entityJoinedWorld(Entity, boolean)/call bD", """
                    if (!entity.valid && !entity.bD() && !this.isChunkLoaded(i, k, true)) { // Paper - always load to new chunk if valid
        """);
        source.replace("after World/entityJoinedWorld(Entity, boolean)/if [13/14]", "tail World/entityJoinedWorld(Entity, boolean)", "");
        source.insert("after World/b(AxisAlignedBB)", """

            // Paper start - Based on method below
            /**
             * @param axisalignedbb area to search within
             * @param entity causing the action ex. block placer
             * @return if there are no visible players colliding
             */
            public boolean checkNoVisiblePlayerCollisions(AxisAlignedBB axisalignedbb, @Nullable Entity entity) {
                List list = this.getEntities((Entity) null, axisalignedbb);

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
            // Paper end
        """);
        source.insert("before World/getTileEntity(BlockPosition)", """
            public Map<BlockPosition, TileEntity> capturedTileEntities = Maps.newHashMap();
        """);
        source.replace("World/getTileEntity(BlockPosition)/call E", """
                if (blockposition.isInvalidYLocation()) { // Paper
        """);
        source.insert("before World/getTileEntity(BlockPosition)/tileentity", """
                    // CraftBukkit start
                    if (capturedTileEntities.containsKey(blockposition)) {
                        return capturedTileEntities.get(blockposition);
                    }
                    // CraftBukkit end

        """);
        source.replace("head World/setTileEntity(BlockPosition, TileEntity)", "after World/setTileEntity(BlockPosition, TileEntity)/call E", """
                if (!blockposition.isInvalidYLocation()) {
        """);
        source.insert("after World/setTileEntity(BlockPosition, TileEntity)/call y", """
                    // CraftBukkit start
                    if (captureBlockStates) {
                        tileentity.a(this);
                        tileentity.setPosition(blockposition);
                        capturedTileEntities.put(blockposition, tileentity);
                        return;
                    }
                    // CraftBukkit end
        """);
        source.insert("before World/setTileEntity(BlockPosition, TileEntity)/call add", """
                            tileentity.a(this); // Spigot - No null worlds
        """);
        source.replace("World/s(BlockPosition)/access tileEntityList", """
                        //this.tileEntityList.remove(tileentity); // Paper - remove unused list
        """);
        source.replace("head World/d(BlockPosition, boolean)", "after World/d(BlockPosition, boolean)/call E", """
                if (blockposition.isInvalidYLocation()) { // Paper
        """);
        source.insert("tail World/t()/block [3/19]", """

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
                if (chunk == null || !chunk.areNeighborsLoaded(1) /*!this.areChunksLoaded(blockposition, 17, false)*/) {
                    // CraftBukkit end
        """);
        source.insert("after World/a(Class<? extends T>, Predicate<? super T>)/entity", """
                    if (entity.shouldBeRemoved) continue; // Paper
        """);
        source.replace("before World/a(Class<? extends T>, Predicate<? super T>)/if", "before World/a(Class<? extends T>, Predicate<? super T>)/call add", """
                    if (oclass.isAssignableFrom(entity.getClass()) && predicate.apply((T) entity)) {
        """);
        source.replace("before World/b(Class<? extends T>, Predicate<? super T>)/if", "before World/b(Class<? extends T>, Predicate<? super T>)/call add", """
                    if (oclass.isAssignableFrom(entity.getClass()) && predicate.apply((T) entity)) { // CraftBukkit - fix decompile error
        """);
        source.replace("before World/a(Class<? extends T>, AxisAlignedBB, T)/return", "tail World/a(Class<? extends T>, AxisAlignedBB, T)", """
                return (T) entity; // CraftBukkit fix decompile error
        """);
        source.insert("after World/a(Class<?>)/entity", """
                    if (entity.shouldBeRemoved) continue; // Paper
                    // CraftBukkit start - Split out persistent check, don't apply it to special persistent mobs
                    if (entity instanceof EntityInsentient) {
                        EntityInsentient entityinsentient = (EntityInsentient) entity;
                        if (entityinsentient.isTypeNotPersistent() && entityinsentient.isPersistent()) {
                            continue;
                        }
                    }
        """);
        source.replace("before World/a(Class<?>)/if", "after World/a(Class<?>)/instance_of", """
                    if (oclass.isAssignableFrom(entity.getClass())) {
                    // if ((!(entity instanceof EntityInsentient) || !((EntityInsentient) entity).isPersistent()) && oclass.isAssignableFrom(entity.getClass())) {
                        // CraftBukkit end
        """);
        source.insert("before World/a(Collection<Entity>)", """
            public void addChunkEntities(Collection<Entity> collection) { a(collection); } // Paper - OBFHELPER
        """);
        source.replace("head World/a(Collection<Entity>)", "before World/a(Collection<Entity>)/iterator", """
                org.spigotmc.AsyncCatcher.catchOp( "entity world add"); // Spigot
                // CraftBukkit start
                // this.entityList.addAll(collection);
        """);
        source.insert("before World/a(Collection<Entity>)/call b", """
                    if (entity == null || entity.dead || entity.valid) { // Paper - prevent adding already added or dead entities
                        continue;
                    }
                    this.entityList.add(entity);
                    // CraftBukkit end
        """);
        source.replace("before World/a(Block, BlockPosition, boolean, EnumDirection, Entity)/return", "tail World/a(Block, BlockPosition, boolean, EnumDirection, Entity)", """
                // CraftBukkit start - store default return
                boolean defaultReturn = axisalignedbb != Block.k && !this.checkNoVisiblePlayerCollisions(axisalignedbb.a(blockposition), entity) ? false : (iblockdata.getMaterial() == Material.ORIENTABLE && block == Blocks.ANVIL ? true : iblockdata.getMaterial().isReplaceable() && block.canPlace(this, blockposition, enumdirection)); // Paper - Use our entity search
                BlockCanBuildEvent event = new BlockCanBuildEvent(this.getWorld().getBlockAt(blockposition.getX(), blockposition.getY(), blockposition.getZ()), CraftMagicNumbers.getId(block), defaultReturn);
                this.getServer().getPluginManager().callEvent(event);

                return event.isBuildable();
                // CraftBukkit end
        """);
        source.insert("after World/a(double, double, double, double, Predicate<Entity>)/call get", """
                    // CraftBukkit start - Fixed an NPE
                    if (entityhuman1 == null || entityhuman1.dead) {
                        continue;
                    }
                    // CraftBukkit end
        """);
        source.replace("before World/isPlayerNearby(double, double, double, double)/call apply", "before World/isPlayerNearby(double, double, double, double)/d4", """
                    if (IEntitySelector.e.apply(entityhuman) && entityhuman.affectsSpawning) { // Paper - Affects Spawning API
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
            public boolean shouldStayLoaded(int i,  int j) { return e(i, j); } // Paper - OBFHELPER
        """);
        source.insert("after World/e(int, int)/flag", """
                short keepLoadedRange = paperConfig.keepLoadedRange; // Paper
        """);
        source.replace("before World/e(int, int)/return", "tail World/e(int, int)", """
                return k >= -keepLoadedRange && k <= keepLoadedRange && l >= -keepLoadedRange && l <= keepLoadedRange && this.keepSpawnInMemory; // CraftBukkit - Added 'this.keepSpawnInMemory' // Paper - Re-add range var
        """);
    }
}
