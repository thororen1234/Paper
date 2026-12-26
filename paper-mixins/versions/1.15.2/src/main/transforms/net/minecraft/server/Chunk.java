package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Chunk implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access Maps", """
        import com.destroystokyo.paper.exception.ServerInternalException;
        """);
        source.replace("Chunk/a", """
            public static final ChunkSection a = null; public static final ChunkSection EMPTY_CHUNK_SECTION = Chunk.a; // Paper - OBFHELPER
        """);
        source.replace("after Chunk/e", "after Chunk/loaded", """
            public boolean loaded; public boolean isLoaded() { return loaded; } // Paper - OBFHELPER
        """);
        source.replace("after Chunk/tileEntities", "before Chunk/l", """
            public final List<Entity>[] entitySlices; // Spigot
        """);
        source.replace("after Chunk/q", "before Chunk/s", """
            public long lastSaved; // Paper
        """);
        source.replace("after Chunk/v", "before Chunk/x", """
            private final ChunkCoordIntPair loc; public final long coordinateKey; // Paper - cache coordinate key
        """);
        source.insert("before Chunk/<init>(World, ChunkCoordIntPair, BiomeStorage, ChunkConverter, TickList<Block>, TickList<FluidType>, long, ChunkSection[], Consumer<Chunk>)", """
            // Paper start
            public final co.aikar.util.Counter<String> entityCounts = new co.aikar.util.Counter<>();
            public final co.aikar.util.Counter<String> tileEntityCounts = new co.aikar.util.Counter<>();
            private class TileEntityHashMap extends java.util.HashMap<BlockPosition, TileEntity> {
                @Override
                public TileEntity put(BlockPosition key, TileEntity value) {
                    TileEntity replaced = super.put(key, value);
                    if (replaced != null) {
                        replaced.setCurrentChunk(null);
                        tileEntityCounts.decrement(replaced.getMinecraftKeyString());
                    }
                    if (value != null) {
                        value.setCurrentChunk(Chunk.this);
                        tileEntityCounts.increment(value.getMinecraftKeyString());
                    }
                    return replaced;
                }

                @Override
                public TileEntity remove(Object key) {
                    TileEntity removed = super.remove(key);
                    if (removed != null) {
                        removed.setCurrentChunk(null);
                        tileEntityCounts.decrement(removed.getMinecraftKeyString());
                    }
                    return removed;
                }
            }
            // Track the number of minecarts and items
            // Keep this synced with entitySlices.add() and entitySlices.remove()
            private final int[] itemCounts = new int[16];
            private final int[] inventoryEntityCounts = new int[16];
            // Paper end

            // Paper start - optimise hard collision handling
            final com.destroystokyo.paper.util.maplist.EntityList[] hardCollidingEntities = new com.destroystokyo.paper.util.maplist.EntityList[16];

            {
                for (int i = 0, len = this.hardCollidingEntities.length; i < len; ++i) {
                    this.hardCollidingEntities[i] = new com.destroystokyo.paper.util.maplist.EntityList();
                }
            }

            public final void getHardCollidingEntities(@Nullable Entity entity, AxisAlignedBB axisalignedbb, List<Entity> into) {
                // copied from getEntities
                int min = MathHelper.floor((axisalignedbb.minY - 2.0D) / 16.0D);
                int max = MathHelper.floor((axisalignedbb.maxY + 2.0D) / 16.0D);

                min = MathHelper.clamp(min, 0, this.hardCollidingEntities.length - 1);
                max = MathHelper.clamp(max, 0, this.hardCollidingEntities.length - 1);

                for (int k = min; k <= max; ++k) {
                    com.destroystokyo.paper.util.maplist.EntityList entityList = this.hardCollidingEntities[k];
                    Entity[] entities = entityList.getRawData();

                    for (int i = 0, len = entityList.size(); i < len; ++i) {
                        Entity entity1 = entities[i];
                        if (entity1.shouldBeRemoved) continue; // Paper

                        if (entity1 != entity && entity1.getBoundingBox().intersects(axisalignedbb)) {
                            into.add(entity1);

                            if (!(entity1 instanceof EntityEnderDragon)) {
                                continue;
                            }

                            EntityComplexPart[] aentitycomplexpart = ((EntityEnderDragon) entity1).getComplexParts();
                            int l = aentitycomplexpart.length;

                            for (int i1 = 0; i1 < l; ++i1) {
                                EntityComplexPart entitycomplexpart = aentitycomplexpart[i1];

                                if (entitycomplexpart != entity && entitycomplexpart.getBoundingBox().intersects(axisalignedbb)) {
                                    into.add(entitycomplexpart);
                                }
                            }
                        }
                    }
                }
            }
            // Paper end - optimise hard collision handling

        """);
        source.replace("after Chunk/<init>(World, ChunkCoordIntPair, BiomeStorage, ChunkConverter, TickList<Block>, TickList<FluidType>, long, ChunkSection[], Consumer<Chunk>)/call newEnumMap", "before Chunk/<init>(World, ChunkCoordIntPair, BiomeStorage, ChunkConverter, TickList<Block>, TickList<FluidType>, long, ChunkSection[], Consumer<Chunk>)/access l", """
                this.tileEntities = new TileEntityHashMap(); // Paper
        """);
        source.replace("Chunk/<init>(World, ChunkCoordIntPair, BiomeStorage, ChunkConverter, TickList<Block>, TickList<FluidType>, long, ChunkSection[], Consumer<Chunk>)/type_cast", """
                this.entitySlices = (List[]) (new List[16]); // Spigot
        """);
        source.replace("after Chunk/<init>(World, ChunkCoordIntPair, BiomeStorage, ChunkConverter, TickList<Block>, TickList<FluidType>, long, ChunkSection[], Consumer<Chunk>)/use world", "before Chunk/<init>(World, ChunkCoordIntPair, BiomeStorage, ChunkConverter, TickList<Block>, TickList<FluidType>, long, ChunkSection[], Consumer<Chunk>)/access i", """
                this.loc = chunkcoordintpair; this.coordinateKey = MCUtil.getCoordinateKey(chunkcoordintpair); // Paper - cache coordinate key
        """);
        source.replace("after Chunk/<init>(World, ChunkCoordIntPair, BiomeStorage, ChunkConverter, TickList<Block>, TickList<FluidType>, long, ChunkSection[], Consumer<Chunk>)/l", "after Chunk/<init>(World, ChunkCoordIntPair, BiomeStorage, ChunkConverter, TickList<Block>, TickList<FluidType>, long, ChunkSection[], Consumer<Chunk>)/new EntitySlice<>", """
                    this.entitySlices[l] = new org.bukkit.craftbukkit.util.UnsafeList(); // Spigot
        """);
        source.insert("tail Chunk/<init>(World, ChunkCoordIntPair, BiomeStorage, ChunkConverter, TickList<Block>, TickList<FluidType>, long, ChunkSection[], Consumer<Chunk>)", """
                // CraftBukkit start
                this.bukkitChunk = new org.bukkit.craftbukkit.CraftChunk(this);
        """);
        source.insert("after Chunk/<init>(World, ChunkCoordIntPair, BiomeStorage, ChunkConverter, TickList<Block>, TickList<FluidType>, long, ChunkSection[], Consumer<Chunk>)", """

            public org.bukkit.Chunk bukkitChunk;
            public org.bukkit.Chunk getBukkitChunk() {
                return bukkitChunk;
            }

            public boolean mustNotSave;
            public boolean needsDecoration;
            // CraftBukkit end

            // Paper start
            public final com.destroystokyo.paper.util.maplist.EntityList entities = new com.destroystokyo.paper.util.maplist.EntityList();
            public PlayerChunk playerChunk;

            static final int NEIGHBOUR_CACHE_RADIUS = 3;
            public static int getNeighbourCacheRadius() {
                return NEIGHBOUR_CACHE_RADIUS;
            }

            boolean loadedTicketLevel;
            private long neighbourChunksLoadedBitset;
            private final Chunk[] loadedNeighbourChunks = new Chunk[(NEIGHBOUR_CACHE_RADIUS * 2 + 1) * (NEIGHBOUR_CACHE_RADIUS * 2 + 1)];

            private static int getNeighbourIndex(final int relativeX, final int relativeZ) {
                // index = (relativeX + NEIGHBOUR_CACHE_RADIUS) + (relativeZ + NEIGHBOUR_CACHE_RADIUS) * (NEIGHBOUR_CACHE_RADIUS * 2 + 1)
                // optimised variant of the above by moving some of the ops to compile time
                return relativeX + (relativeZ * (NEIGHBOUR_CACHE_RADIUS * 2 + 1)) + (NEIGHBOUR_CACHE_RADIUS + NEIGHBOUR_CACHE_RADIUS * ((NEIGHBOUR_CACHE_RADIUS * 2 + 1)));
            }

            public final Chunk getRelativeNeighbourIfLoaded(final int relativeX, final int relativeZ) {
                return this.loadedNeighbourChunks[getNeighbourIndex(relativeX, relativeZ)];
            }

            public final boolean isNeighbourLoaded(final int relativeX, final int relativeZ) {
                return (this.neighbourChunksLoadedBitset & (1L << getNeighbourIndex(relativeX, relativeZ))) != 0;
            }

            public final void setNeighbourLoaded(final int relativeX, final int relativeZ, final Chunk chunk) {
                if (chunk == null) {
                    throw new IllegalArgumentException("Chunk must be non-null, neighbour: (" + relativeX + "," + relativeZ + "), chunk: " + this.loc);
                }
                final long before = this.neighbourChunksLoadedBitset;
                final int index = getNeighbourIndex(relativeX, relativeZ);
                this.loadedNeighbourChunks[index] = chunk;
                this.neighbourChunksLoadedBitset |= (1L << index);
                this.onNeighbourChange(before, this.neighbourChunksLoadedBitset);
            }

            public final void setNeighbourUnloaded(final int relativeX, final int relativeZ) {
                final long before = this.neighbourChunksLoadedBitset;
                final int index = getNeighbourIndex(relativeX, relativeZ);
                this.loadedNeighbourChunks[index] = null;
                this.neighbourChunksLoadedBitset &= ~(1L << index);
                this.onNeighbourChange(before, this.neighbourChunksLoadedBitset);
            }

            public final void resetNeighbours() {
                final long before = this.neighbourChunksLoadedBitset;
                this.neighbourChunksLoadedBitset = 0L;
                java.util.Arrays.fill(this.loadedNeighbourChunks, null);
                this.onNeighbourChange(before, 0L);
            }

            protected void onNeighbourChange(final long bitsetBefore, final long bitsetAfter) {
                // Paper start - no-tick view distance
                ChunkProviderServer chunkProviderServer = ((WorldServer)this.world).getChunkProvider();
                PlayerChunkMap chunkMap = chunkProviderServer.playerChunkMap;
                // this code handles the addition of ticking tickets - the distance map handles the removal
                if (!areNeighboursLoaded(bitsetBefore, 2) && areNeighboursLoaded(bitsetAfter, 2)) {
                    if (chunkMap.playerViewDistanceTickMap.getObjectsInRange(this.coordinateKey) != null) {
                        // now we're ready for entity ticking
                        chunkProviderServer.serverThreadQueue.execute(() -> {
                            // double check that this condition still holds.
                            if (Chunk.this.areNeighboursLoaded(2) && chunkMap.playerViewDistanceTickMap.getObjectsInRange(Chunk.this.coordinateKey) != null) {
                                chunkProviderServer.addTicketAtLevel(TicketType.PLAYER, Chunk.this.loc, 31, Chunk.this.loc); // 31 -> entity ticking, TODO check on update
                            }
                        });
                    }
                }

                // this code handles the chunk sending
                if (!areNeighboursLoaded(bitsetBefore, 1) && areNeighboursLoaded(bitsetAfter, 1)) {
                    if (chunkMap.playerViewDistanceBroadcastMap.getObjectsInRange(this.coordinateKey) != null) {
                        // now we're ready to send
                        chunkMap.mailboxMain.a(ChunkTaskQueueSorter.a(chunkMap.getUpdatingChunk(this.coordinateKey), (() -> { // Copied frm PlayerChunkMap
                            // double check that this condition still holds.
                            if (!Chunk.this.areNeighboursLoaded(1)) {
                                return;
                            }
                            com.destroystokyo.paper.util.misc.PooledLinkedHashSets.PooledObjectLinkedOpenHashSet<EntityPlayer> inRange = chunkMap.playerViewDistanceBroadcastMap.getObjectsInRange(Chunk.this.coordinateKey);
                            if (inRange == null) {
                                return;
                            }

                            // broadcast
                            Object[] backingSet = inRange.getBackingSet();
                            Packet[] chunkPackets = new Packet[10];
                            for (int index = 0, len = backingSet.length; index < len; ++index) {
                                Object temp = backingSet[index];
                                if (!(temp instanceof EntityPlayer)) {
                                    continue;
                                }
                                EntityPlayer player = (EntityPlayer)temp;
                                chunkMap.sendChunk(player, chunkPackets, Chunk.this);
                            }
                        })));
                    }
                }
                // Paper end - no-tick view distance
            }

            public final boolean isAnyNeighborsLoaded() {
                return neighbourChunksLoadedBitset != 0;
            }
            public final boolean areNeighboursLoaded(final int radius) {
                return Chunk.areNeighboursLoaded(this.neighbourChunksLoadedBitset, radius);
            }

            public static boolean areNeighboursLoaded(final long bitset, final int radius) {
                // index = relativeX + (relativeZ * (NEIGHBOUR_CACHE_RADIUS * 2 + 1)) + (NEIGHBOUR_CACHE_RADIUS + NEIGHBOUR_CACHE_RADIUS * ((NEIGHBOUR_CACHE_RADIUS * 2 + 1)))
                switch (radius) {
                    case 0: {
                        return (bitset & (1L << getNeighbourIndex(0, 0))) != 0;
                    }
                    case 1: {
                        long mask = 0L;
                        for (int dx = -1; dx <= 1; ++dx) {
                            for (int dz = -1; dz <= 1; ++dz) {
                                mask |= (1L << getNeighbourIndex(dx, dz));
                            }
                        }
                        return (bitset & mask) == mask;
                    }
                    case 2: {
                        long mask = 0L;
                        for (int dx = -2; dx <= 2; ++dx) {
                            for (int dz = -2; dz <= 2; ++dz) {
                                mask |= (1L << getNeighbourIndex(dx, dz));
                            }
                        }
                        return (bitset & mask) == mask;
                    }
                    case 3: {
                        long mask = 0L;
                        for (int dx = -3; dx <= 3; ++dx) {
                            for (int dz = -3; dz <= 3; ++dz) {
                                mask |= (1L << getNeighbourIndex(dx, dz));
                            }
                        }
                        return (bitset & mask) == mask;
                    }

                    default:
                        throw new IllegalArgumentException("Radius not recognized: " + radius);
                }
            }
            // Paper end
        """);
        source.insert("tail Chunk/<init>(World, ProtoChunk)", """
                this.needsDecoration = true; // CraftBukkit
        """);
        source.replace("before Chunk/getType(BlockPosition)", "head Chunk/getType(BlockPosition)", """
            // Paper start - Optimize getBlockData to reduce instructions
            public final IBlockData getBlockData(BlockPosition pos) { return getBlockData(pos.getX(), pos.getY(), pos.getZ()); } // Paper
        """);
        source.replace("before Chunk/getType(BlockPosition)/i", "after Chunk/getType(BlockPosition)/k", """
                return this.getBlockData(blockposition.getX(), blockposition.getY(), blockposition.getZ());
            }
        """);
        source.insert("before Chunk/getType(BlockPosition)/call P", """
            public IBlockData getType(final int x, final int y, final int z) {
                return getBlockData(x, y, z);
            }
            public final IBlockData getBlockData(final int x, final int y, final int z) {
                // Method body / logic copied from below
                final int i = y >> 4;
                if (y < 0 || i >= this.sections.length || this.sections[i] == null || this.sections[i].nonEmptyBlockCount == 0) {
                    return Blocks.AIR.getBlockData();
                }
                // Inlined ChunkSection.getType() and DataPaletteBlock.a(int,int,int)
                return this.sections[i].blockIds.a((y & 15) << 8 | (z & 15) << 4 | x & 15);
            }

            public IBlockData getBlockData_unused(int i, int j, int k) {
                // Paper end
        """);
        source.insert("before Chunk/getFluid(BlockPosition)", """
            // Paper start - If loaded util
            @Override
            public Fluid getFluidIfLoaded(BlockPosition blockposition) {
                return this.getFluid(blockposition);
            }

            @Override
            public IBlockData getTypeIfLoaded(BlockPosition blockposition) {
                return this.getType(blockposition);
            }
            // Paper end

        """);
        source.replace("head Chunk/a(int, int, int)", "after Chunk/a(int, int, int)/chunksection", """
                //try {  // Paper - remove try catch
                // Paper start - reduce the number of ops in this call
                int index = j >> 4;
                    if (index >= 0 && index < this.sections.length) {
                        ChunkSection chunksection = this.sections[index];
        """);
        source.replace("before Chunk/a(int, int, int)/logical_complement", "after Chunk/a(int, int, int)/and", """
                        if (chunksection != null) {
                            return chunksection.blockIds.a((j & 15) << 8 | (k & 15) << 4 | i & 15).getFluid();
        """);
        source.insert("after Chunk/a(int, int, int)/if [2/2]", """
                        // Paper end
        """);
        source.replace("after Chunk/a(int, int, int)/call h", "after Chunk/a(int, int, int)/throwable", """
                /*} catch (Throwable throwable) { // Paper - remove try catch
        """);
        source.insert("tail Chunk/a(int, int, int)", """
                 */  // Paper - remove try catch
            }

            // CraftBukkit start
            @Nullable
            @Override
            public IBlockData setType(BlockPosition blockposition, IBlockData iblockdata, boolean flag) {
                return this.setType(blockposition, iblockdata, flag, true);
        """);
        source.replace("head Chunk/setType(BlockPosition, IBlockData, boolean)", "before Chunk/setType(BlockPosition, IBlockData, boolean)/i", """
            public IBlockData setType(BlockPosition blockposition, IBlockData iblockdata, boolean flag, boolean doPlace) {
                // CraftBukkit end
        """);
        source.replace("Chunk/setType(BlockPosition, IBlockData, boolean)/left_shift", """
                    chunksection = new ChunkSection(j >> 4 << 4, this, this.world, true); // Paper - Anti-Xray - Add parameters
        """);
        source.replace("before Chunk/setType(BlockPosition, IBlockData, boolean)/if [10/12]", "before Chunk/setType(BlockPosition, IBlockData, boolean)/call onPlace", """
                        // CraftBukkit - Don't place while processing the BlockPlaceEvent, unless it's a BlockContainer. Prevents blocks such as TNT from activating when cancelled.
                        if (!this.world.isClientSide && doPlace && (!this.world.captureBlockStates || block instanceof BlockTileEntity)) {
        """);
        source.insert("after Chunk/a(Entity)/access dead", """
                    return; // Paper
        """);
        source.insert("after Chunk/a(Entity)/if [3/3]", """
                // Paper - remove from any old list if its in one
                List<Entity> nextSlice = this.entitySlices[k]; // the next list to be added to
                List<Entity> currentSlice = entity.entitySlice;
                if (nextSlice == currentSlice) {
                    if (World.DEBUG_ENTITIES) MinecraftServer.LOGGER.warn("Entity was already in this chunk!" + entity, new Throwable());
                    return; // ??? silly plugins
                }
                if (currentSlice != null && currentSlice.contains(entity)) {
                    // Still in an old chunk...
                    if (World.DEBUG_ENTITIES) MinecraftServer.LOGGER.warn("Entity is still in another chunk!" + entity, new Throwable());
                    Chunk chunk = entity.getCurrentChunk();
                    if (chunk != null) {
                        chunk.removeEntity(entity);
                    } else {
                        removeEntity(entity);
                    }
                    currentSlice.remove(entity); // Just incase the above did not remove from the previous slice
                }
                // Paper end
        """);
        source.insert("before Chunk/a(Entity)/access inChunk", """
                if (!entity.inChunk || entity.getCurrentChunk() != this) entityCounts.increment(entity.getMinecraftKeyString()); // Paper
        """);
        source.insert("after Chunk/a(Entity)/access inChunk", """
                entity.setCurrentChunk(this); // Paper
        """);
        source.replace("before Chunk/a(Entity)/call add", "tail Chunk/a(Entity)", """
                this.entities.add(entity); // Paper - per chunk entity list
                this.entitySlices[k].add(entity); if (entity.hardCollides()) this.hardCollidingEntities[k].add(entity); // Paper - optimise hard colliding entities
                // Paper start
                if (entity instanceof EntityItem) {
                    itemCounts[k]++;
                } else if (entity instanceof IInventory) {
                    inventoryEntityCounts[k]++;
                }
                // Paper end
                entity.entitySlice = this.entitySlices[k]; // Paper
                this.markDirty(); // Paper
        """);
        source.insert("before Chunk/b(Entity)", """
            public void removeEntity(Entity entity) { this.b(entity); } // Paper - OBFHELPER
        """);
        source.replace("before Chunk/a(Entity, int)/call remove", "tail Chunk/a(Entity, int)", """
                // Paper start
                if (entity.currentChunk != null && entity.currentChunk.get() == this) entity.setCurrentChunk(null);
                if (entitySlices[i] == entity.entitySlice) {
                    entity.entitySlice = null;
                    entity.inChunk = false;
                }
                if (entity.hardCollides()) this.hardCollidingEntities[i].remove(entity); if (!this.entitySlices[i].remove(entity)) { // Paper - optimise hard colliding entities
                    return;
                }
                if (entity instanceof EntityItem) {
                    itemCounts[i]--;
                } else if (entity instanceof IInventory) {
                    inventoryEntityCounts[i]--;
                }
                entityCounts.decrement(entity.getMinecraftKeyString());
                this.markDirty(); // Paper
                // Paper end
                this.entities.remove(entity); // Paper
        """);
        source.replace("before Chunk/a(HeightMap.Type, int, int)", "after Chunk/a(HeightMap.Type, int, int)/i", """
            public int getHighestBlockY(HeightMap.Type heightmap_type, int i, int j) { return this.a(heightmap_type, i, j) + 1; } // Paper - sort of an obfhelper, but without -1
            @Override public int a(HeightMap.Type heightmap_type, int i, int j) { // Paper
        """);
        source.insert("before Chunk/a(BlockPosition, Chunk.EnumTileEntityState)", """
            @Nullable public final TileEntity getTileEntityImmediately(BlockPosition pos) { return this.a(pos, EnumTileEntityState.IMMEDIATE); } // Paper - OBFHELPER
        """);
        source.replace("after Chunk/a(BlockPosition, Chunk.EnumTileEntityState)/modifiers", "after Chunk/a(BlockPosition, Chunk.EnumTileEntityState)/call get", """
                // CraftBukkit start
                TileEntity tileentity = world.capturedTileEntities.get(blockposition);
                if (tileentity == null) {
                    tileentity = (TileEntity) this.tileEntities.get(blockposition);
                }
                // CraftBukkit end
        """);
        source.insert("tail Chunk/setTileEntity(BlockPosition, TileEntity)/block [2/3]", """
                    // CraftBukkit start
                    // Paper start - Remove invalid mob spawner tile entities
                } else if (tileentity instanceof TileEntityMobSpawner && !(getBlockData(blockposition.getX(), blockposition.getY(), blockposition.getZ()).getBlock() instanceof BlockMobSpawner)) {
                    this.tileEntities.remove(blockposition);
                    // Paper end
                } else {
                    // Paper start
                    ServerInternalException e = new ServerInternalException(
                            "Attempted to place a tile entity (" + tileentity + ") at " + tileentity.position.getX() + ","
                                    + tileentity.position.getY() + "," + tileentity.position.getZ()
                                    + " (" + getType(blockposition) + ") where there was no entity tile!\\n" +
                                    "Chunk coordinates: " + (this.loc.x * 16) + "," + (this.loc.z * 16));
                    e.printStackTrace();
                    ServerInternalException.reportInternalException(e);

                    if (this.world.paperConfig.removeCorruptTEs) {
                        this.removeTileEntity(tileentity.getPosition());
                        this.markDirty();
                        org.bukkit.Bukkit.getLogger().info("Removing corrupt tile entity");
                    }
                    // Paper end
                    // CraftBukkit end
        """);
        source.insert("before Chunk/markDirty()", """
            // CraftBukkit start
            public void loadCallback() {
                // Paper start - neighbour cache
                int chunkX = this.loc.x;
                int chunkZ = this.loc.z;
                ChunkProviderServer chunkProvider = ((WorldServer)this.world).getChunkProvider();
                for (int dx = -NEIGHBOUR_CACHE_RADIUS; dx <= NEIGHBOUR_CACHE_RADIUS; ++dx) {
                    for (int dz = -NEIGHBOUR_CACHE_RADIUS; dz <= NEIGHBOUR_CACHE_RADIUS; ++dz) {
                        Chunk neighbour = chunkProvider.getChunkAtIfLoadedMainThreadNoCache(chunkX + dx, chunkZ + dz);
                        if (neighbour != null) {
                            neighbour.setNeighbourLoaded(-dx, -dz, this);
                            // should be in cached already
                            this.setNeighbourLoaded(dx, dz, neighbour);
                        }
                    }
                }
                this.setNeighbourLoaded(0, 0, this);
                this.loadedTicketLevel = true;
                // Paper end - neighbour cache
                org.bukkit.Server server = this.world.getServer();
                ((WorldServer)this.world).getChunkProvider().addLoadedChunk(this); // Paper
                if (server != null) {
                    /*
                     * If it's a new world, the first few chunks are generated inside
                     * the World constructor. We can't reliably alter that, so we have
                     * no way of creating a CraftWorld/CraftServer at that point.
                     */
                    server.getPluginManager().callEvent(new org.bukkit.event.world.ChunkLoadEvent(this.bukkitChunk, this.needsDecoration));

                    if (this.needsDecoration) {
                        try (co.aikar.timings.Timing ignored = this.world.timings.chunkLoadPopulate.startTiming()) { // Paper
                        this.needsDecoration = false;
                        java.util.Random random = new java.util.Random();
                        random.setSeed(world.getSeed());
                        long xRand = random.nextLong() / 2L * 2L + 1L;
                        long zRand = random.nextLong() / 2L * 2L + 1L;
                        random.setSeed((long) this.loc.x * xRand + (long) this.loc.z * zRand ^ world.getSeed());

                        org.bukkit.World world = this.world.getWorld();
                        if (world != null) {
                            this.world.populating = true;
                            try {
                                for (org.bukkit.generator.BlockPopulator populator : world.getPopulators()) {
                                    populator.populate(world, random, bukkitChunk);
                                }
                            } finally {
                                this.world.populating = false;
                            }
                        }
                        server.getPluginManager().callEvent(new org.bukkit.event.world.ChunkPopulateEvent(bukkitChunk));
                        } // Paper
                    }
                }
            }

            public void unloadCallback() {
                org.bukkit.Server server = this.world.getServer();
                org.bukkit.event.world.ChunkUnloadEvent unloadEvent = new org.bukkit.event.world.ChunkUnloadEvent(this.bukkitChunk, this.isNeedsSaving());
                server.getPluginManager().callEvent(unloadEvent);
                // note: saving can be prevented, but not forced if no saving is actually required
                this.mustNotSave = !unloadEvent.isSaveChunk();
                ((WorldServer)this.world).getChunkProvider().removeLoadedChunk(this); // Paper
                // Paper start - neighbour cache
                int chunkX = this.loc.x;
                int chunkZ = this.loc.z;
                ChunkProviderServer chunkProvider = ((WorldServer)this.world).getChunkProvider();
                for (int dx = -NEIGHBOUR_CACHE_RADIUS; dx <= NEIGHBOUR_CACHE_RADIUS; ++dx) {
                    for (int dz = -NEIGHBOUR_CACHE_RADIUS; dz <= NEIGHBOUR_CACHE_RADIUS; ++dz) {
                        Chunk neighbour = chunkProvider.getChunkAtIfLoadedMainThreadNoCache(chunkX + dx, chunkZ + dz);
                        if (neighbour != null) {
                            neighbour.setNeighbourUnloaded(-dx, -dz);
                        }
                    }
                }
                this.loadedTicketLevel = false;
                this.resetNeighbours();
                // Paper end
            }
            // CraftBukkit end

        """);
        source.insert("after Chunk/a(Entity, AxisAlignedBB, List<Entity>, Predicate<? super Entity>)/entity1", """
                            if (entity1.shouldBeRemoved) continue; // Paper
        """);
        source.replace("after Chunk/a(EntityTypes<?>, AxisAlignedBB, List<? super T>, Predicate<? super T>)/k", "after Chunk/a(EntityTypes<?>, AxisAlignedBB, List<? super T>, Predicate<? super T>)/call a", """
                    Iterator iterator = this.entitySlices[k].iterator(); // Spigot
        """);
        source.insert("before Chunk/a(EntityTypes<?>, AxisAlignedBB, List<? super T>, Predicate<? super T>)/while_loop", """
                    // Paper start - Don't search for inventories if we have none, and that is all we want
                    /*
                     * We check if they want inventories by seeing if it is the static `IEntitySelector.d`
                     *
                     * Make sure the inventory selector stays in sync.
                     * It should be the one that checks `var1 instanceof IInventory && var1.isAlive()`
                     */
                    if (predicate == IEntitySelector.isInventory() && inventoryEntityCounts[k] <= 0) continue;
        """);
        source.replace("Chunk/a(EntityTypes<?>, AxisAlignedBB, List<? super T>, Predicate<? super T>)/entity", """
                        T entity = (T) iterator.next(); // CraftBukkit - decompile error
                        if (entity.shouldBeRemoved) continue; // Paper
        """);
        source.insert("before Chunk/a(Class<? extends T>, AxisAlignedBB, List<T>, Predicate<? super T>)/k", """
                // Paper start
                int[] counts;
                if (EntityItem.class.isAssignableFrom(oclass)) {
                    counts = itemCounts;
                } else if (IInventory.class.isAssignableFrom(oclass)) {
                    counts = inventoryEntityCounts;
                } else {
                    counts = null;
                }
                // Paper end
        """);
        source.replace("after Chunk/a(Class<? extends T>, AxisAlignedBB, List<T>, Predicate<? super T>)/k", "after Chunk/a(Class<? extends T>, AxisAlignedBB, List<T>, Predicate<? super T>)/call a", """
                    if (counts != null && counts[k] <= 0) continue; // Paper - Don't check a chunk if it doesn't have the type we are looking for
                    Iterator iterator = this.entitySlices[k].iterator(); // Spigot
        """);
        source.insert("before Chunk/a(Class<? extends T>, AxisAlignedBB, List<T>, Predicate<? super T>)/while_loop", """
                    // Paper start - Don't search for inventories if we have none, and that is all we want
                    /*
                     * We check if they want inventories by seeing if it is the static `IEntitySelector.d`
                     *
                     * Make sure the inventory selector stays in sync.
                     * It should be the one that checks `var1 instanceof IInventory && var1.isAlive()`
                     */
                    if (predicate == IEntitySelector.isInventory() && inventoryEntityCounts[k] <= 0) continue;
                    // Paper end
        """);
        source.replace("Chunk/a(Class<? extends T>, AxisAlignedBB, List<T>, Predicate<? super T>)/t0", """
                        T t0 = (T) iterator.next(); // CraftBukkit - decompile error
                        if (t0.shouldBeRemoved) continue; // Paper
        """);
        source.replace("before Chunk/a(Class<? extends T>, AxisAlignedBB, List<T>, Predicate<? super T>)/if", "after Chunk/a(Class<? extends T>, AxisAlignedBB, List<T>, Predicate<? super T>)/call c", """
                        if (oclass.isInstance(t0) && t0.getBoundingBox().c(axisalignedbb) && (predicate == null || predicate.test(t0))) { // Spigot - instance check
        """);
        source.replace("before Chunk/getEntitySlices()", "head Chunk/getEntitySlices()", """
            public List<Entity>[] getEntitySlices() { // Spigot
        """);
        source.replace("head Chunk/isNeedsSaving()/block", "tail Chunk/isNeedsSaving()", """
                return (this.s || this.q && this.world.getTime() != this.lastSaved) && !this.mustNotSave; // CraftBukkit
        """);
        source.replace("head Chunk/getInhabitedTime()/block", "tail Chunk/getInhabitedTime()", """
                return world.paperConfig.fixedInhabitedTime < 0 ? this.inhabitedTime : world.paperConfig.fixedInhabitedTime; // Paper
        """);
        source.replace("head Chunk/B()/block [2/7]", "before Chunk/B()/call getBlock", """
                    ((ProtoChunkTickList<Block>) this.o).a(this.world.getBlockTickList(), (blockposition) -> { // CraftBukkit - decompile error
        """);
        source.replace("head Chunk/B()/block [5/7]", "before Chunk/B()/call getFluid", """
                    ((ProtoChunkTickList<FluidType>) this.p).a(this.world.getFluidTickList(), (blockposition) -> { // CraftBukkit - decompile error
        """);
        source.replace("head Chunk/a(WorldServer)", "before Chunk/a(WorldServer)/call getBlockTickList", """
                if (this.o == TickListEmpty.<Block>b()) { // CraftBukkit - decompile error
        """);
        source.replace("before Chunk/a(WorldServer)/if [2/2]", "before Chunk/a(WorldServer)/call getFluidTickList", """
                if (this.p == TickListEmpty.<FluidType>b()) { // CraftBukkit - decompile error
        """);
    }
}
