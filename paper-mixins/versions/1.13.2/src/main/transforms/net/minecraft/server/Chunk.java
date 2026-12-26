package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Chunk implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access Maps", """
        // Paper start
        import com.destroystokyo.paper.PaperWorldConfig.DuplicateUUIDMode;

        import java.util.Arrays;
        import java.util.HashMap;
        import java.util.UUID;
        // Paper end
        import com.destroystokyo.paper.exception.ServerInternalException;
        """);
        source.insert("before Chunk", """
        // CraftBukkit start
        import com.google.common.collect.Lists;
        import java.util.LinkedList;
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.event.entity.CreatureSpawnEvent;
        // CraftBukkit end

        """);
        source.replace("after Chunk/d", "after Chunk/a", """
            public static final ChunkSection a = null; public static final ChunkSection EMPTY_CHUNK_SECTION = Chunk.a; // Paper - OBFHELPER
        """);
        source.replace("after Chunk/h", "after Chunk/i", """
            private boolean i;public boolean isLoaded() { return i; } // Paper - OBFHELPER
        """);
        source.insert("before Chunk/locX", """
            public Long scheduledForUnload; // Paper - delay chunk unloads
            private static final Logger logger = LogManager.getLogger(); // Paper
        """);
        source.replace("after Chunk/tileEntities", "before Chunk/p", """
            public final List<Entity>[] entitySlices; // Spigot
        """);
        source.replace("after Chunk/u", "after Chunk/v", """
            private boolean v;public boolean hasEntities() { return v; } // Paper - OBFHELPER
        """);
        source.replace("Chunk/x", """
            private boolean x; public boolean isModified() { return x; } // Paper - OBFHELPER
        """);
        source.insert("before Chunk/<init>(World, int, int, BiomeBase[], ChunkConverter, TickList<Block>, TickList<FluidType>, long)", """
            // CraftBukkit start - Neighbor loaded cache for chunk lighting and entity ticking
            private int neighbors = 0x1 << 12;
            public long chunkKey;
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
            final PaperLightingQueue.LightingQueue lightingQueue = new PaperLightingQueue.LightingQueue(this);
            // Track the number of minecarts and items
            // Keep this synced with entitySlices.add() and entitySlices.remove()
            private final int[] itemCounts = new int[16];
            private final int[] inventoryEntityCounts = new int[16];
            // Paper end
            public boolean areNeighborsLoaded(final int radius) {
                switch (radius) {
                    case 2:
                        return this.neighbors == Integer.MAX_VALUE >> 6;
                    case 1:
                        final int mask =
                                //       x        z   offset          x        z   offset          x         z   offset
                                (0x1 << (1 * 5 +  1 + 12)) | (0x1 << (0 * 5 +  1 + 12)) | (0x1 << (-1 * 5 +  1 + 12)) |
                                (0x1 << (1 * 5 +  0 + 12)) | (0x1 << (0 * 5 +  0 + 12)) | (0x1 << (-1 * 5 +  0 + 12)) |
                                (0x1 << (1 * 5 + -1 + 12)) | (0x1 << (0 * 5 + -1 + 12)) | (0x1 << (-1 * 5 + -1 + 12));
                        return (this.neighbors & mask) == mask;
                    default:
                        throw new UnsupportedOperationException(String.valueOf(radius));
                }
            }

            public void setNeighborLoaded(final int x, final int z) {
                this.neighbors |= 0x1 << (x * 5 + 12 + z);
            }

            public void setNeighborUnloaded(final int x, final int z) {
                this.neighbors &= ~(0x1 << (x * 5 + 12 + z));
            }
            // CraftBukkit end

        """);
        source.replace("after Chunk/<init>(World, int, int, BiomeBase[], ChunkConverter, TickList<Block>, TickList<FluidType>, long)/call newEnumMap", "before Chunk/<init>(World, int, int, BiomeBase[], ChunkConverter, TickList<Block>, TickList<FluidType>, long)/access p", """
                this.tileEntities = new TileEntityHashMap(); // Paper
        """);
        source.replace("Chunk/<init>(World, int, int, BiomeBase[], ChunkConverter, TickList<Block>, TickList<FluidType>, long)/type_cast", """
                this.entitySlices = (List[]) (new List[16]); // Spigot
        """);
        source.replace("after Chunk/<init>(World, int, int, BiomeBase[], ChunkConverter, TickList<Block>, TickList<FluidType>, long)/j1", "after Chunk/<init>(World, int, int, BiomeBase[], ChunkConverter, TickList<Block>, TickList<FluidType>, long)/new EntitySlice<>", """
                    this.entitySlices[j1] = new org.bukkit.craftbukkit.util.UnsafeList(); // Spigot
        """);
        source.insert("tail Chunk/<init>(World, int, int, BiomeBase[], ChunkConverter, TickList<Block>, TickList<FluidType>, long)", """
                // CraftBukkit start
                this.bukkitChunk = new org.bukkit.craftbukkit.CraftChunk(this);
                this.chunkKey = ChunkCoordIntPair.a(this.locX, this.locZ);
        """);
        source.insert("after Chunk/<init>(World, int, int, BiomeBase[], ChunkConverter, TickList<Block>, TickList<FluidType>, long)", """

            public org.bukkit.Chunk bukkitChunk;
            public boolean mustSave;
            private boolean needsDecoration;
            // CraftBukkit end
        """);
        source.insert("after Chunk/<init>(World, ProtoChunk, int, int)/call getSections", """
                    if (this.sections[k] != null) this.sections[k].disableLocks(); // Paper - Async Chunks - disable locks used during world gen
        """);
        source.insert("tail Chunk/<init>(World, ProtoChunk, int, int)", """
                this.needsDecoration = true; // CraftBukkit
        """);
        source.replace("after Chunk/g(boolean)/call enter", "before Chunk/g(boolean)/i", """
                if (this.areNeighborsLoaded(1)) { // Paper
        """);
        source.replace("head Chunk/a(int, int, int, int)", "before Chunk/a(int, int, int, int)/i1", """
                if (l > k && this.areNeighborsLoaded(1)) { // Paper
        """);
        source.replace("after Chunk/a(int, int, int, int)/i1", "after Chunk/a(int, int, int, int)/call c", """
                        this.world.updateBrightness(EnumSkyBlock.SKY, new BlockPosition(i, i1, j), this); // Paper
        """);
        source.replace("before Chunk/getType(BlockPosition)", "head Chunk/getType(BlockPosition)", """
            // Paper start - Optimize getBlockData to reduce instructions
            public final IBlockData getBlockData(BlockPosition pos) { return getBlockData(pos.getX(), pos.getY(), pos.getZ()); } // Paper
            public final IBlockData getType(BlockPosition blockposition) {
        """);
        source.replace("before Chunk/getBlockData(int, int, int)", "head Chunk/getBlockData(int, int, int)", """
            public final IBlockData getBlockData(final int x, final int y, final int z) {
                // Method body / logic copied from below
                final int i = y >> 4;
                if (y >= 0 && i < this.sections.length && this.sections[i] != null) {
                    // Inlined ChunkSection.getType() and DataPaletteBlock.a(int,int,int)
                    return this.sections[i].blockIds.a((y & 15) << 8 | (z & 15) << 4 | x & 15);
                }
                return Blocks.AIR.getBlockData();
            }

            public IBlockData getBlockData_unused(int i, int j, int k) {
                // Paper end
        """);
        source.insert("before Chunk/setType(BlockPosition, IBlockData, boolean)", """
            // CraftBukkit start
        """);
        source.insert("before Chunk/setType(BlockPosition, IBlockData, boolean)/i", """
                return this.setType(blockposition, iblockdata, flag, true);
            }

            @Nullable
            public IBlockData setType(BlockPosition blockposition, IBlockData iblockdata, boolean flag, boolean doPlace) {
                // CraftBukkit end
        """);
        source.replace("Chunk/setType(BlockPosition, IBlockData, boolean)/call g", """
                        chunksection = new ChunkSection(j >> 4 << 4, this.world.worldProvider.g(), this, this.world, true); // Paper - Anti-Xray
        """);
        source.insert("before Chunk/setType(BlockPosition, IBlockData, boolean)/i1", """
                            this.runOrQueueLightUpdate(() -> { // Paper - Queue light update
        """);
        source.insert("after Chunk/setType(BlockPosition, IBlockData, boolean)/if [7/12]", """
                            }); // Paper
        """);
        source.replace("before Chunk/setType(BlockPosition, IBlockData, boolean)/if [11/13]", "before Chunk/setType(BlockPosition, IBlockData, boolean)/call onPlace", """
                        // CraftBukkit - Don't place while processing the BlockPlaceEvent, unless it's a BlockContainer. Prevents blocks such as TNT from activating when cancelled.
                        if (!this.world.isClientSide && doPlace && (!this.world.captureBlockStates || block instanceof BlockTileEntity)) {
        """);
        source.replace("Chunk/a(EnumSkyBlock, boolean, BlockPosition, int)/left_shift", """
                        chunksection = new ChunkSection(i1 << 4, flag, this, this.world, true); // Paper - Anti-Xray
        """);
        source.insert("before Chunk/a(BlockPosition, int)", """
            public final int getLightSubtracted(BlockPosition blockposition, int i) { return this.a(blockposition, i); } // Paper - OBFHELPER
        """);
        source.insert("after Chunk/a(Entity)/call die", """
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
        source.insert("tail Chunk/a(Entity)", """
                // Paper start
                entity.entitySlice = this.entitySlices[k]; // Paper
                this.markDirty();
                if (entity instanceof EntityItem) {
                    itemCounts[k]++;
                } else if (entity instanceof IInventory) {
                    inventoryEntityCounts[k]++;
                }
                // Paper end
        """);
        source.insert("before Chunk/b(Entity)", """
            public void removeEntity(Entity entity) { this.b(entity); } // Paper - OBFHELPER
        """);
        source.replace("after Chunk/a(Entity, int)/if [2/2]", "tail Chunk/a(Entity, int)", """
                // Paper start
                if (entity.currentChunk != null && entity.currentChunk.get() == this) entity.setCurrentChunk(null);
                if (entitySlices[i] == entity.entitySlice) {
                    entity.entitySlice = null;
                }
                if (!this.entitySlices[i].remove(entity)) {
                    return;
                }
                this.markDirty();
                if (entity instanceof EntityItem) {
                    itemCounts[i]--;
                } else if (entity instanceof IInventory) {
                    inventoryEntityCounts[i]--;
                }
                entityCounts.decrement(entity.getMinecraftKeyString());
                // Paper end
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
        source.insert("after Chunk/a(BlockPosition, TileEntity)/call h", """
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
                                    + " (" + getBlockData(blockposition) + ") where there was no entity tile!\\n" +
                                    "Chunk coordinates: " + (this.locX * 16) + "," + (this.locZ * 16));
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
        source.insert("before Chunk/d(BlockPosition)", """
            public void removeTileEntity(BlockPosition blockposition) { this.d(blockposition); } // Paper - OBFHELPER
        """);
        source.replace("after Chunk/addEntities()/call values", "before Chunk/addEntities()/i", """
                List[] aentityslice = this.entitySlices; // Spigot
        """);
        source.replace("after Chunk/addEntities()/j", "after Chunk/addEntities()/entityslice", """
                    List<Entity> entityslice = aentityslice[j]; // Spigot
                    // Paper start
                    DuplicateUUIDMode mode = world.paperConfig.duplicateUUIDMode;
                    if (mode == DuplicateUUIDMode.WARN || mode == DuplicateUUIDMode.DELETE || mode == DuplicateUUIDMode.SAFE_REGEN) {
                        Map<UUID, Entity> thisChunk = new HashMap<>();
                        for (Iterator<Entity> iterator = ((List<Entity>) entityslice).iterator(); iterator.hasNext(); ) {
                            Entity entity = iterator.next();
                            if (entity.dead || entity.valid) continue;
                            Entity other = ((WorldServer) world).entitiesByUUID.get(entity.uniqueID);
                            if (other == null || other.dead || world.getEntityUnloadQueue().contains(other)) {
                                other = thisChunk.get(entity.uniqueID);
                            }
        """);
        source.replace("before Chunk/addEntities()/entity", "after Chunk/addEntities()/call filter", """
                            if (mode == DuplicateUUIDMode.SAFE_REGEN && other != null && !other.dead &&
                                !world.getEntityUnloadQueue().contains(other)
                                && java.util.Objects.equals(other.getSaveID(), entity.getSaveID())
                                && entity.getBukkitEntity().getLocation().distance(other.getBukkitEntity().getLocation()) < world.paperConfig.duplicateUUIDDeleteRange
                            ) {
                                if (World.DEBUG_ENTITIES) logger.warn("[DUPE-UUID] Duplicate UUID found used by " + other + ", deleted entity " + entity + " because it was near the duplicate and likely an actual duplicate. See https://github.com/PaperMC/Paper/issues/1223 for discussion on what this is about.");
                                entity.die();
                                iterator.remove();
                                continue;
                            }
                            if (other != null && !other.dead) {
                                switch (mode) {
                                    case SAFE_REGEN: {
                                        entity.setUUID(UUID.randomUUID());
                                        if (World.DEBUG_ENTITIES) logger.warn("[DUPE-UUID] Duplicate UUID found used by " + other + ", regenerated UUID for " + entity + ". See https://github.com/PaperMC/Paper/issues/1223 for discussion on what this is about.");
                                        break;
                                    }
                                    case DELETE: {
                                        if (World.DEBUG_ENTITIES) logger.warn("[DUPE-UUID] Duplicate UUID found used by " + other + ", deleted entity " + entity + ". See https://github.com/PaperMC/Paper/issues/1223 for discussion on what this is about.");
                                        entity.die();
                                        iterator.remove();
                                        break;
                                    }
                                    default:
                                        if (World.DEBUG_ENTITIES) logger.warn("[DUPE-UUID] Duplicate UUID found used by " + other + ", doing nothing to " + entity + ". See https://github.com/PaperMC/Paper/issues/1223 for discussion on what this is about.");
                                        break;
                                }
                            }
                            thisChunk.put(entity.uniqueID, entity);
                        }
                    }
                    // Paper end

                    // CraftBukkit start
                    this.world.addChunkEntities(entityslice.stream() // Paper - add all at same time to avoid entities adding to world modifying slice state, skip already added entities (not normal, but can happen)
                        // Paper start - Inline event into stream
                        .filter((entity) -> {
                            if (!this.needsDecoration) {
                                return true;
                            }
                            return CraftEventFactory.doEntityAddEventCalling(this.world, entity, CreatureSpawnEvent.SpawnReason.CHUNK_GEN);
                        })
                        // Paper end - Inline event into stream
                        .filter((entity) -> !(entity instanceof EntityHuman || entity.valid))); // Paper - add all at same time to avoid entities adding to world modifying slice state, skip already added entities (not normal, but can happen)
                    // CraftBukkit end
        """);
        source.insert("tail Chunk/addEntities()", """
                // CraftBukkit start
                org.bukkit.Server server = this.world.getServer();
                if (server != null) {
                    /*
                     * If it's a new world, the first few chunks are generated inside
                     * the World constructor. We can't reliably alter that, so we have
                     * no way of creating a CraftWorld/CraftServer at that point.
                     */
                    server.getPluginManager().callEvent(new org.bukkit.event.world.ChunkLoadEvent(this.bukkitChunk, this.needsDecoration));

                    if (this.needsDecoration) {
                        this.world.timings.syncChunkLoadPopulateTimer.startTiming(); // Paper
                        BlockSand.instaFall = true;
                        java.util.Random random = new java.util.Random();
                        random.setSeed(world.getSeed());
                        long xRand = random.nextLong() / 2L * 2L + 1L;
                        long zRand = random.nextLong() / 2L * 2L + 1L;
                        random.setSeed((long) locX * xRand + (long) locZ * zRand ^ world.getSeed());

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
                        BlockSand.instaFall = false;
                        server.getPluginManager().callEvent(new org.bukkit.event.world.ChunkPopulateEvent(bukkitChunk));
                        this.world.timings.syncChunkLoadPopulateTimer.stopTiming(); // Paper
                    }
                }
                // CraftBukkit end
        """);
        source.insert("after Chunk/removeEntities()/call next", """
                    // Spigot Start
                    if ( tileentity instanceof IInventory )
                    {
                        for ( org.bukkit.entity.HumanEntity h : Lists.<org.bukkit.entity.HumanEntity>newArrayList((List<org.bukkit.entity.HumanEntity>) ( (IInventory) tileentity ).getViewers() ) )
                        {
                            if ( h instanceof org.bukkit.craftbukkit.entity.CraftHumanEntity )
                            {
                               ( (org.bukkit.craftbukkit.entity.CraftHumanEntity) h).getHandle().closeInventory(org.bukkit.event.inventory.InventoryCloseEvent.Reason.UNLOADED); // Paper
                            }
                        }
                    }
                    // Spigot End
        """);
        source.replace("before Chunk/removeEntities()/array_type", "before Chunk/removeEntities()/i", """
                List[] aentityslice = this.entitySlices; // Spigot
        """);
        source.replace("after Chunk/removeEntities()/j", "after Chunk/removeEntities()/entityslice", """
                    // CraftBukkit start
                    List<Entity> newList = Lists.newArrayList(aentityslice[j]);
                    java.util.Iterator<Entity> iter = newList.iterator();
                    while (iter.hasNext()) {
                        Entity entity = iter.next();
                        // Spigot Start
                        if ( entity instanceof IInventory )
                        {
                            for ( org.bukkit.entity.HumanEntity h : Lists.<org.bukkit.entity.HumanEntity>newArrayList( (List<org.bukkit.entity.HumanEntity>) ( (IInventory) entity ).getViewers() ) )
                            {
                                if ( h instanceof org.bukkit.craftbukkit.entity.CraftHumanEntity )
                                {
                                   ( (org.bukkit.craftbukkit.entity.CraftHumanEntity) h).getHandle().closeInventory(org.bukkit.event.inventory.InventoryCloseEvent.Reason.UNLOADED); // Paper
                                }
                            }
                        }
                        // Spigot End
        """);
        source.replace("Chunk/removeEntities()/use Collection", """
                        // Do not pass along players, as doing so can get them stuck outside of time.
                        // (which for example disables inventory icon updates and prevents block breaking)
                        if (entity instanceof EntityPlayer) {
                            iter.remove();
                        }
                    }

                    this.world.b((Collection) newList);
                    // CraftBukkit end
        """);
        source.insert("before Chunk/a(Entity, AxisAlignedBB, List<Entity>, Predicate<? super Entity>)/while_loop", """
                        // Paper start - Don't search for inventories if we have none, and that is all we want
                        /*
                        * We check if they want inventories by seeing if it is the static `IEntitySelector.c`
                        *
                        * Make sure the inventory selector stays in sync.
                        * It should be the one that checks `var1 instanceof IInventory && var1.isAlive()`
                        */
                        if (predicate == IEntitySelector.isInventory() && inventoryEntityCounts[k] <= 0) continue;
                        // Paper end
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
        source.replace("after Chunk/a(Class<? extends T>, AxisAlignedBB, List<T>, Predicate<? super T>)/k", "after Chunk/a(Class<? extends T>, AxisAlignedBB, List<T>, Predicate<? super T>)/iterator", """
                    if (counts != null && counts[k] <= 0) continue; // Paper - Don't check a chunk if it doesn't have the type we are looking for
                    Iterator iterator = this.entitySlices[k].iterator(); // Spigot
        """);
        source.replace("Chunk/a(Class<? extends T>, AxisAlignedBB, List<T>, Predicate<? super T>)/t0", """
                        T t0 = (T) iterator.next(); // CraftBukkit - decompile error
        """);
        source.replace("before Chunk/a(Class<? extends T>, AxisAlignedBB, List<T>, Predicate<? super T>)/if", "after Chunk/a(Class<? extends T>, AxisAlignedBB, List<T>, Predicate<? super T>)/equal_to", """
                        if (oclass.isInstance(t0) && t0.getBoundingBox().c(axisalignedbb) && (predicate == null || predicate.test(t0))) { // Spigot - instance check
        """);
        source.replace("before Chunk/c(boolean)/plus", "tail Chunk/c(boolean)/block [4/4]", "");
        source.replace("after Chunk/c(boolean)/if [1/3]", "tail Chunk/c(boolean)", """
                // Paper start - Make world configurable and incremental
                // This !flag section should say if isModified or hasEntities, then check auto save
                return ((isModified() || hasEntities()) && this.world.getTime() >= this.lastSaved + world.paperConfig.autoSavePeriod);
                // Paper end
        """);
        source.replace("head Chunk/isReady()", "tail Chunk/isReady()", """
                return true; // Paper - Always send chunks
        """);
        source.replace("before Chunk/getEntitySlices()", "head Chunk/getEntitySlices()", """
            public List<Entity>[] getEntitySlices() { // Spigot
        """);
        source.replace("head Chunk/m()", "tail Chunk/m()", """
                return world.paperConfig.fixedInhabitedTime < 0 ? this.z : world.paperConfig.fixedInhabitedTime; // Paper
        """);
        source.replace("before Chunk/E()/call getBlockTickList", "before Chunk/E()/call getBlock", """
                        ((ProtoChunkTickList<Block>) this.s).a(this.world.getBlockTickList(), (blockposition1) -> { // CraftBukkit - decompile error
        """);
        source.replace("before Chunk/E()/call getFluidTickList", "before Chunk/E()/call c", """
                        ((ProtoChunkTickList<FluidType>) this.t).a(this.world.getFluidTickList(), (blockposition1) -> { // CraftBukkit - decompile error
        """);
        source.insert("after Chunk/E()/access m", """
                    // Paper start - resend chunk after post process
                    PlayerChunk playerChunk = ((WorldServer) world).getPlayerChunkMap().getChunk(locX, locZ);
                    if (playerChunk != null) {
                        playerChunk.done = false;
                        playerChunk.sendAll();
                    }
                    // Paper end
        """);
        source.insert("before Chunk/EnumTileEntityState", """
            // Paper start
            public void runOrQueueLightUpdate(Runnable runnable) {
                if (this.world.paperConfig.queueLightUpdates) {
                    lightingQueue.add(runnable);
                } else {
                    runnable.run();
                }
            }
            // Paper end

        """);
    }
}
