package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Chunk implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access base", """
        // Paper start
        import com.destroystokyo.paper.PaperWorldConfig.DuplicateUUIDMode;
        import java.util.HashMap;
        import java.util.UUID;
        // Paper end
        import com.destroystokyo.paper.exception.ServerInternalException;
        """);
        source.insert("before Chunk", """
        import com.google.common.collect.Lists; // CraftBukkit
        import org.bukkit.Server; // CraftBukkit
        import org.bukkit.craftbukkit.util.CraftMagicNumbers; // Paper

        """);
        source.replace("after Chunk/e", "after Chunk/a", """
            public static final ChunkSection a = null; public static final ChunkSection EMPTY_CHUNK_SECTION = Chunk.a; // Paper - OBFHELPER
        """);
        source.replace("after Chunk/i", "after Chunk/j", """
            private boolean j; public boolean isLoaded() { return j; } // Paper - OBFHELPER
        """);
        source.insert("before Chunk/locX", """
            public Long scheduledForUnload; // Paper - delay chunk unloads
            private static final Logger logger = LogManager.getLogger(); // Paper
        """);
        source.replace("after Chunk/tileEntities", "before Chunk/done", """
            public final List<Entity>[] entitySlices; // Spigot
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
            // Paper end
        """);
        source.replace("Chunk/r", """
            private boolean r; private boolean isTicked() { return r; }; // Paper - OBFHELPER
        """);
        source.replace("after Chunk/y", "after Chunk/d", """
            public boolean d; public void setShouldUnload(boolean unload) { this.d = unload; } public boolean isUnloading() { return d; } // Paper - OBFHELPER
            protected gnu.trove.map.hash.TObjectIntHashMap<Class> entityCount = new gnu.trove.map.hash.TObjectIntHashMap<Class>(); // Spigot

            // Paper start
            // Track the number of minecarts and items
            // Keep this synced with entitySlices.add() and entitySlices.remove()
            private final int[] itemCounts = new int[16];
            private final int[] inventoryEntityCounts = new int[16];
            // Paper end

            // CraftBukkit start - Neighbor loaded cache for chunk lighting and entity ticking
            private int neighbors = 0x1 << 12;
            public long chunkKey;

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
        source.replace("Chunk/<init>(World, int, int)/call newHashMap", """
                this.tileEntities = new TileEntityHashMap(); // Paper
        """);
        source.replace("Chunk/<init>(World, int, int)/array_type", """
                this.entitySlices = (List[]) (new List[16]); // Spigot
        """);
        source.replace("after Chunk/<init>(World, int, int)/k", "after Chunk/<init>(World, int, int)/array_access", """
                    this.entitySlices[k] = new org.bukkit.craftbukkit.util.UnsafeList(); // Spigot
        """);
        source.insert("tail Chunk/<init>(World, int, int)", """
                // CraftBukkit start
                this.bukkitChunk = new org.bukkit.craftbukkit.CraftChunk(this);
                this.chunkKey = ChunkCoordIntPair.a(this.locX, this.locZ);
        """);
        source.insert("after Chunk/<init>(World, int, int)", """

            public org.bukkit.Chunk bukkitChunk;
            public boolean mustSave;
            // CraftBukkit end
        """);
        source.replace("after Chunk/<init>(World, ChunkSnapshot, int, int)/equal_to", "after Chunk/<init>(World, ChunkSnapshot, int, int)/assignment", """
                                    this.sections[j1] = new ChunkSection(j1 << 4, flag1, world.chunkPacketBlockController.getPredefinedBlockData(this, j1)); // Paper - Anti-Xray - Add predefined block data
        """);
        source.replace("after Chunk/h(boolean)/call a", "before Chunk/h(boolean)/i", """
                if (this.areNeighborsLoaded(1)) { // Paper
        """);
        source.replace("head Chunk/a(int, int, int, int)", "before Chunk/a(int, int, int, int)/i1", """
                if (l > k && this.areNeighborsLoaded(1)) { // Paper
        """);
        source.replace("before Chunk/getBlockData(BlockPosition)", "tail Chunk/getBlockData(BlockPosition)", """
            // Paper start - Optimize getBlockData to reduce instructions
            public final IBlockData getBlockData(final BlockPosition pos) {
                return getBlockData(pos.getX(), pos.getY(), pos.getZ());
            }

            public final IBlockData getBlockData(final int x, final int y, final int z) {
                // Method body / logic copied from below
                final int i = y >> 4;
                if (y >= 0 && i < this.sections.length && this.sections[i] != null) {
                    // Inlined ChunkSection.getType() and DataPaletteBlock.a(int,int,int)
                    return this.sections[i].blockIds.a((y & 15) << 8 | (z & 15) << 4 | x & 15);
                }
                return Blocks.AIR.getBlockData();
        """);
        source.insert("head Chunk/a(int, int, int)", """
                return getBlockData(i, j, k);
            }

            public IBlockData unused(final int i, final int j, final int k) {
            // Paper end
        """);
        source.replace("Chunk/a(BlockPosition, IBlockData)/call m", """
                        chunksection = new ChunkSection(j >> 4 << 4, this.world.worldProvider.m(), this.world.chunkPacketBlockController.getPredefinedBlockData(this, j >> 4)); // Paper - Anti-Xray - Add predefined block data
        """);
        source.insert("before Chunk/a(BlockPosition, IBlockData)/j1", """
                            this.runOrQueueLightUpdate(() -> { // Paper - Queue light update
        """);
        source.insert("after Chunk/a(BlockPosition, IBlockData)/if [12/18]", """
                            }); // Paper
        """);
        source.replace("before Chunk/a(BlockPosition, IBlockData)/if [16/19]", "before Chunk/a(BlockPosition, IBlockData)/call onPlace", """
                        // CraftBukkit - Don't place while processing the BlockPlaceEvent, unless it's a BlockContainer. Prevents blocks such as TNT from activating when cancelled.
                        if (!this.world.isClientSide && block1 != block  && (!this.world.captureBlockStates || block instanceof BlockTileEntity)) {
        """);
        source.replace("Chunk/a(EnumSkyBlock, BlockPosition, int)/left_shift", """
                    chunksection = new ChunkSection(k >> 4 << 4, this.world.worldProvider.m(), this.world.chunkPacketBlockController.getPredefinedBlockData(this, k >> 4)); // Paper - Anti-Xray - Add predefined block data
        """);
        source.insert("before Chunk/a(BlockPosition, int)", """
            public final int getLightSubtracted(BlockPosition blockposition, int i) { return this.a(blockposition, i); } // Paper - OBFHELPER
        """);
        source.insert("after Chunk/a(Entity)/call die", """
                    return; // Paper
        """);
        source.replace("before Chunk/a(Entity)/call add", "tail Chunk/a(Entity)", """

                // Paper start
                List<Entity> entitySlice = this.entitySlices[k];
                boolean inThis = entitySlice.contains(entity);
                List<Entity> currentSlice = entity.entitySlice;
                if (inThis || (currentSlice != null && currentSlice.contains(entity))) {
                    if (currentSlice == entitySlice || inThis) {
                        return;
                    } else {
                        Chunk chunk = entity.getCurrentChunk();
                        if (chunk != null) {
                            chunk.removeEntity(entity);
                        } else {
                            removeEntity(entity);
                        }
                        currentSlice.remove(entity); // Just incase the above did not remove from this target slice
                    }
                }
                entity.entitySlice = entitySlice;
                entitySlice.add(entity);

                this.markDirty();
                entity.setCurrentChunk(this);
                entityCounts.increment(entity.getMinecraftKeyString());
                if (entity instanceof EntityItem) {
                    itemCounts[k]++;
                } else if (entity instanceof IInventory) {
                    inventoryEntityCounts[k]++;
                }
                // Paper end
                // Spigot start - increment creature type count
                // Keep this synced up with World.a(Class)
                if (entity instanceof EntityInsentient) {
                    EntityInsentient entityinsentient = (EntityInsentient) entity;
                    if (entityinsentient.isTypeNotPersistent() && entityinsentient.isPersistent()) {
                        return;
                    }
                }
                for ( EnumCreatureType creatureType : EnumCreatureType.values() )
                {
                    if ( creatureType.a().isAssignableFrom( entity.getClass() ) )
                    {
                        this.entityCount.adjustOrPutValue( creatureType.a(), 1, 1 );
                    }
                }
                // Spigot end
        """);
        source.insert("before Chunk/b(Entity)", """
            public void removeEntity(Entity entity) { b(entity); } // Paper - OBFHELPER
        """);
        source.replace("before Chunk/a(Entity, int)/call remove", "tail Chunk/a(Entity, int)", """
                // Paper start
                if (entity.entitySlice == null || !entity.entitySlice.contains(entity) || entitySlices[i] == entity.entitySlice) {
                    entity.entitySlice = null;
                }
                if (!this.entitySlices[i].remove(entity)) { return; }
                this.markDirty();
                entity.setCurrentChunk(null);
                entityCounts.decrement(entity.getMinecraftKeyString());
                if (entity instanceof EntityItem) {
                    itemCounts[i]--;
                } else if (entity instanceof IInventory) {
                    inventoryEntityCounts[i]--;
                }
                // Paper end
                // Spigot start - decrement creature type count
                // Keep this synced up with World.a(Class)
                if (entity instanceof EntityInsentient) {
                    EntityInsentient entityinsentient = (EntityInsentient) entity;
                    if (entityinsentient.isTypeNotPersistent() && entityinsentient.isPersistent()) {
                        return;
                    }
                }
                for ( EnumCreatureType creatureType : EnumCreatureType.values() )
                {
                    if ( creatureType.a().isAssignableFrom( entity.getClass() ) )
                    {
                        this.entityCount.adjustValue( creatureType.a(), -1 );
                    }
                }
                // Spigot end
        """);
        source.insert("before Chunk/a(BlockPosition, Chunk.EnumTileEntityState)", """
            @Nullable public final TileEntity getTileEntityImmediately(BlockPosition pos) { return this.a(pos, EnumTileEntityState.IMMEDIATE); } // Paper - OBFHELPER
        """);
        source.replace("after Chunk/a(BlockPosition, Chunk.EnumTileEntityState)/modifiers", "after Chunk/a(BlockPosition, Chunk.EnumTileEntityState)/call get", """
                // CraftBukkit start
                TileEntity tileentity = null;
                if (world.captureBlockStates) {
                    tileentity = world.capturedTileEntities.get(blockposition);
                }
                if (tileentity == null) {
                    tileentity = (TileEntity) this.tileEntities.get(blockposition);
                }
                // CraftBukkit end
        """);
        source.insert("after Chunk/a(BlockPosition, TileEntity)/call put", """
                    // CraftBukkit start
                    // Paper start - Remove invalid mob spawner tile entities
                } else if (tileentity instanceof TileEntityMobSpawner && org.bukkit.craftbukkit.util.CraftMagicNumbers.getMaterial(getBlockData(blockposition).getBlock()) != org.bukkit.Material.MOB_SPAWNER) {
                    this.tileEntities.remove(blockposition);
                    // Paper end
                } else {
                    // Paper start
                    ServerInternalException e = new ServerInternalException(
                            "Attempted to place a tile entity (" + tileentity + ") at " + tileentity.position.getX() + ","
                                    + tileentity.position.getY() + "," + tileentity.position.getZ()
                                    + " (" + CraftMagicNumbers.getMaterial(getBlockData(blockposition).getBlock()) + ") where there was no entity tile!\\n" +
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
        source.replace("after Chunk/addEntities()/call b", "before Chunk/addEntities()/i", """
                List[] aentityslice = this.entitySlices; // Spigot
        """);
        source.insert("after Chunk/addEntities()/i", """
                List<Entity> toAdd = new java.util.ArrayList<>(32); // Paper
        """);
        source.replace("after Chunk/addEntities()/j", "after Chunk/addEntities()/entityslice", """
                    List entityslice = aentityslice[j]; // Spigot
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
        source.replace("Chunk/addEntities()/call a", """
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

                    //this.world.a((Collection) entityslice); // Move down, add all entities at same time
                    toAdd.addAll(entityslice);
                    // Paper end
        """);
        source.insert("after Chunk/addEntities()/for_loop", """
                this.world.addChunkEntities(toAdd); // Paper - add all at same time to avoid entities adding to world modifying slice state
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
                        entity.setCurrentChunk(null); // Paper
                        entity.entitySlice = null; // Paper
        """);
        source.replace("Chunk/removeEntities()/call c", """
                        // Do not pass along players, as doing so can get them stuck outside of time.
                        // (which for example disables inventory icon updates and prevents block breaking)
                        if (entity instanceof EntityPlayer) {
                            iter.remove();
                        }
                    }

                    this.world.c(newList);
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
                        if (predicate == IEntitySelector.c && inventoryEntityCounts[k] <= 0) continue;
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
        source.replace("before Chunk/a(Class<? extends T>, AxisAlignedBB, List<T>, Predicate<? super T>)/if", "after Chunk/a(Class<? extends T>, AxisAlignedBB, List<T>, Predicate<? super T>)/call add", """
                        if (oclass.isInstance(entity) && entity.getBoundingBox().c(axisalignedbb) && (predicate == null || predicate.apply((T) entity))) { // CraftBukkit - fix decompile error // Spigot - instance check
                            list.add((T) entity); // Fix decompile error
        """);
        source.replace("before Chunk/a(boolean)/plus", "tail Chunk/a(boolean)/block [4/4]", "");
        source.replace("after Chunk/a(boolean)/if [1/3]", "tail Chunk/a(boolean)", """
                // This !flag section should say if s(isModified) or t(hasEntities), then check auto save
                return ((this.s || this.t) && this.world.getTime() >= this.lastSaved + world.paperConfig.autoSavePeriod); // Paper - Make world configurable and incremental
        """);
        source.replace("before Chunk/loadNearby(IChunkProvider, ChunkGenerator)", "after Chunk/loadNearby(IChunkProvider, ChunkGenerator)/chunk3", """
            // CraftBukkit start
            public void loadNearby(IChunkProvider ichunkprovider, ChunkGenerator chunkgenerator, boolean newChunk) {
                world.timings.syncChunkLoadPostTimer.startTiming(); // Paper
                Server server = world.getServer();
                if (server != null) {
                    /*
                     * If it's a new world, the first few chunks are generated inside
                     * the World constructor. We can't reliably alter that, so we have
                     * no way of creating a CraftWorld/CraftServer at that point.
                     */
                    server.getPluginManager().callEvent(new org.bukkit.event.world.ChunkLoadEvent(bukkitChunk, newChunk));
                }
        """);
        source.replace("before Chunk/loadNearby(IChunkProvider, ChunkGenerator)/if [1/5]", "head Chunk/loadNearby(IChunkProvider, ChunkGenerator)/block [2/6]", """
                // Update neighbor counts
                for (int x = -2; x < 3; x++) {
                    for (int z = -2; z < 3; z++) {
                        if (x == 0 && z == 0) {
                            continue;
                        }

                        Chunk neighbor = getWorld().getChunkIfLoaded(locX + x, locZ + z);
                        if (neighbor != null) {
                            neighbor.setNeighborLoaded(-x, -z);
                            setNeighborLoaded(x, z);
                        }
                    }
                }
                // CraftBukkit end
                world.timings.syncChunkLoadPostTimer.stopTiming(); // Paper
                world.timings.syncChunkLoadPopulateNeighbors.startTiming(); // Paper
                Chunk chunk = MCUtil.getLoadedChunkWithoutMarkingActive(ichunkprovider,this.locX, this.locZ - 1); // Paper
                Chunk chunk1 = MCUtil.getLoadedChunkWithoutMarkingActive(ichunkprovider,this.locX + 1, this.locZ); // Paper
                Chunk chunk2 = MCUtil.getLoadedChunkWithoutMarkingActive(ichunkprovider,this.locX, this.locZ + 1); // Paper
                Chunk chunk3 = MCUtil.getLoadedChunkWithoutMarkingActive(ichunkprovider,this.locX - 1, this.locZ); // Paper

                if (chunk1 != null && chunk2 != null && MCUtil.getLoadedChunkWithoutMarkingActive(ichunkprovider,this.locX + 1, this.locZ + 1) != null) { // Paper
        """);
        source.replace("before Chunk/loadNearby(IChunkProvider, ChunkGenerator)/if [2/5]", "head Chunk/loadNearby(IChunkProvider, ChunkGenerator)/block [3/6]", """
                if (chunk3 != null && chunk2 != null && MCUtil.getLoadedChunkWithoutMarkingActive(ichunkprovider,this.locX - 1, this.locZ + 1) != null) { // Paper
        """);
        source.replace("before Chunk/loadNearby(IChunkProvider, ChunkGenerator)/if [3/5]", "head Chunk/loadNearby(IChunkProvider, ChunkGenerator)/block [4/6]", """
                if (chunk != null && chunk1 != null && MCUtil.getLoadedChunkWithoutMarkingActive(ichunkprovider,this.locX + 1, this.locZ - 1) != null) { // Paper
        """);
        source.replace("Chunk/loadNearby(IChunkProvider, ChunkGenerator)/chunk4", """
                    Chunk chunk4 = MCUtil.getLoadedChunkWithoutMarkingActive(ichunkprovider,this.locX - 1, this.locZ - 1); // Paper
        """);
        source.insert("after Chunk/loadNearby(IChunkProvider, ChunkGenerator)/if [4/5]", """
                world.timings.syncChunkLoadPopulateNeighbors.stopTiming(); // Paper
        """);
        source.insert("after Chunk/a(ChunkGenerator)/call recreateStructures", """

                    // CraftBukkit start
                    BlockSand.instaFall = true;
                    Random random = new Random();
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
                    this.world.getServer().getPluginManager().callEvent(new org.bukkit.event.world.ChunkPopulateEvent(bukkitChunk));
                    // CraftBukkit end
        """);
        source.replace("head Chunk/isReady()", "tail Chunk/isReady()", """
                // Spigot Start
                /*
                 * As of 1.7, Mojang added a check to make sure that only chunks which have been lit are sent to the client.
                 * Unfortunately this interferes with our modified chunk ticking algorithm, which will only tick chunks distant from the player on a very infrequent basis.
                 * We cannot unfortunately do this lighting stage during chunk gen as it appears to put a lot more noticeable load on the server, than when it is done at play time.
                 * For now at least we will simply send all chunks, in accordance with pre 1.7 behaviour.
                 */
                // Paper Start
                // if randomLightUpdates are disabled, we should always return true, otherwise chunks may never send
                // to the client due to not being lit, otherwise retain standard behavior and only send properly lit chunks.
                return !this.world.spigotConfig.randomLightUpdates || (this.isTicked() && this.done && this.lit);
                // Paper End
                // Spigot End
        """);
        source.insert("head Chunk/o()", """
                world.timings.lightChunk.startTiming(); // Paper
        """);
        source.insert("tail Chunk/o()", """
                world.timings.lightChunk.stopTiming(); // Paper
        """);
        source.replace("before Chunk/getEntitySlices()", "head Chunk/getEntitySlices()", """
            public List<Entity>[] getEntitySlices() {
        """);
        source.replace("head Chunk/x()", "tail Chunk/x()", """
                return world.paperConfig.useInhabitedTime ? this.w : 0; // Paper
        """);
        source.insert("after Chunk/c(long)", """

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
