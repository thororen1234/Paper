package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Chunk implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access base", """
        import com.destroystokyo.paper.exception.ServerInternalException;
        """);
        source.insert("before Chunk", """
        import com.google.common.collect.Lists; // CraftBukkit
        import org.bukkit.Bukkit; // CraftBukkit
        import org.bukkit.craftbukkit.util.CraftMagicNumbers;

        """);
        source.insert("before Chunk/locX", """
            public final long chunkKey; // Paper
        """);
        source.replace("after Chunk/tileEntities", "before Chunk/done", """
            public final List<Entity>[] entitySlices; // Spigot
            final PaperLightingQueue.LightingQueue lightingQueue = new PaperLightingQueue.LightingQueue(this); // Paper
        """);
        source.replace("after Chunk/y", "after Chunk/d", """
            public boolean d;public void setShouldUnload(boolean unload) { this.d = unload; } public boolean isUnloading() { return d; } // Paper // OBFHELPER
            protected gnu.trove.map.hash.TObjectIntHashMap<Class> entityCount = new gnu.trove.map.hash.TObjectIntHashMap<Class>(); // Spigot

            // Paper start
            // Track the number of minecarts and items
            // Keep this synced with entitySlices.add() and entitySlices.remove()
            private final int[] itemCounts = new int[16];
            private final int[] inventoryEntityCounts = new int[16];
            // Paper end

            // CraftBukkit start - Neighbor loaded cache for chunk lighting and entity ticking
            private int neighbors = 0x1 << 12;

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
        source.replace("Chunk/<init>(World, int, int)/array_type", """
                this.entitySlices = (List[]) (new List[16]); // Spigot
        """);
        source.insert("after Chunk/<init>(World, int, int)/use j", """
                this.chunkKey = org.bukkit.craftbukkit.util.LongHash.toLong(this.locX, this.locZ); // Paper
        """);
        source.replace("after Chunk/<init>(World, int, int)/k", "after Chunk/<init>(World, int, int)/array_access", """
                    this.entitySlices[k] = new org.bukkit.craftbukkit.util.UnsafeList(); // Spigot
        """);
        source.insert("tail Chunk/<init>(World, int, int)", """
                // CraftBukkit start
                this.bukkitChunk = new org.bukkit.craftbukkit.CraftChunk(this);
        """);
        source.insert("after Chunk/<init>(World, int, int)", """

            public org.bukkit.Chunk bukkitChunk;
            public boolean mustSave;
            // CraftBukkit end
        """);
        source.insert("before Chunk/h(boolean)/i", """
                    lightingQueue.add(() -> recheckGaps(flag)); // Paper - Queue light update
                }
            }

            private void recheckGaps(boolean flag) {
                if (true) {
                    // Paper end
        """);
        source.insert("before Chunk/getBlockData(BlockPosition)", """
            // Paper - Optimize getBlockData
        """);
        source.replace("head Chunk/getBlockData(BlockPosition)", "tail Chunk/getBlockData(BlockPosition)", """
                if (blockposition.getY() >= 0 && blockposition.getY() >> 4 < this.sections.length) {
                    ChunkSection chunksection = this.sections[blockposition.getY() >> 4];
                    if (chunksection != null) {
                        return chunksection.getType(blockposition.getX() & 15, blockposition.getY() & 15, blockposition.getZ() & 15);
                    }
                }
                return Blocks.AIR.getBlockData();
        """);
        source.replace("after Chunk/a(BlockPosition, IBlockData)/call initLighting", "before Chunk/a(BlockPosition, IBlockData)/j1", """
                        } else { lightingQueue.add(() -> { // Paper - Queue light update
        """);
        source.insert("after Chunk/a(BlockPosition, IBlockData)/if [12/18]", """
                            }); // Paper
        """);
        source.replace("before Chunk/a(BlockPosition, IBlockData)/if [16/19]", "before Chunk/a(BlockPosition, IBlockData)/call onPlace", """
                        // CraftBukkit - Don't place while processing the BlockPlaceEvent, unless it's a BlockContainer. Prevents blocks such as TNT from activating when cancelled.
                        if (!this.world.isClientSide && block1 != block  && (!this.world.captureBlockStates || block instanceof BlockTileEntity)) {
        """);
        source.replace("Chunk/a(Entity)/plus", """
                    // CraftBukkit start
                    Bukkit.getLogger().warning("Wrong location for " + entity + " in world '" + world.getWorld().getName() + "'!");
                    // Chunk.e.warn("Wrong location! (" + i + ", " + j + ") should be (" + this.locX + ", " + this.locZ + "), " + entity, new Object[] { entity});
                    Bukkit.getLogger().warning("Entity is at " + entity.locX + "," + entity.locZ + " (chunk " + i + "," + j + ") but was stored in chunk " + this.locX + "," + this.locZ);
                    // CraftBukkit end
        """);
        source.insert("before Chunk/a(Entity)/access aa", """
                // Paper start - Try to catch plugins doing indecent things
                boolean ignoreAdd = false;
                if (entity.aa && entity.getChunkX() == this.locX && entity.getChunkY() == k && entity.getChunkZ() == this.locZ) {
                    String chunkName = entity.getWorld().getWorld().getName() + ":" + entity.getChunkX() + "," + entity.getChunkY() + "," + entity.getChunkZ();
                    if (this.entitySlices[k].contains(entity)) {
                        new Throwable("Double Chunk Add to: " + chunkName).printStackTrace();
                        ignoreAdd = true;
                    } else {
                        boolean found = false;
                        for (int i1 = 0; i1 < this.entitySlices.length; i1++) {
                            if (this.entitySlices[i1].contains(entity)) {
                                new Throwable("Entity was found in another slice of this chunk, tried: " + k + ", was in: " + chunkName).printStackTrace();
                                found = true;
                                ignoreAdd = true;
                            }
                        }
                        if (!found) {
                            new Throwable("Improperly detected double chunk add. Was not actually in this chunk.").printStackTrace();
                        }
                    }
                }
                // Paper end

        """);
        source.insert("tail Chunk/a(Entity)", """
                // Paper start - update count
                if (ignoreAdd) return;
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
        source.replace("before Chunk/a(Entity, int)/call remove", "tail Chunk/a(Entity, int)", """
                if (!this.entitySlices[i].remove(entity)) { return; } // Paper
                // Paper start - update counts
                if (entity instanceof EntityItem) {
                    itemCounts[i]--;
                } else if (entity instanceof IInventory) {
                    inventoryEntityCounts[i]--;
                }
                entity.aa = false; // You aren't added to chunk anymore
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
                    // Paper end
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
                               ( (org.bukkit.craftbukkit.entity.CraftHumanEntity) h).getHandle().closeInventory();
                            }
                        }
                    }
                    // Spigot End
        """);
        source.replace("after Chunk/removeEntities()/i", "after Chunk/removeEntities()/call c", """
                    // CraftBukkit start
                    List<Entity> newList = Lists.newArrayList(this.entitySlices[i]);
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
                                   ( (org.bukkit.craftbukkit.entity.CraftHumanEntity) h).getHandle().closeInventory();
                                }
                            }
                        }
                        // Spigot End

                        // Do not pass along players, as doing so can get them stuck outside of time.
                        // (which for example disables inventory icon updates and prevents block breaking)
                        if (entity instanceof EntityPlayer) {
                            iter.remove();
                        }
                    }

                    this.world.c((Collection) newList);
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
        source.replace("after Chunk/a(Class<? extends T>, AxisAlignedBB, List<T>, Predicate<? super T>)/k", "after Chunk/a(Class<? extends T>, AxisAlignedBB, List<T>, Predicate<? super T>)/call c", """
                    if (counts != null && counts[k] <= 0) continue; // Paper - Don't check a chunk if it doesn't have the type we are looking for
                    Iterator iterator = this.entitySlices[k].iterator(); // Spigot
        """);
        source.replace("before Chunk/a(Class<? extends T>, AxisAlignedBB, List<T>, Predicate<? super T>)/if", "after Chunk/a(Class<? extends T>, AxisAlignedBB, List<T>, Predicate<? super T>)/call add", """
                        if (oclass.isInstance(entity) && entity.getBoundingBox().b(axisalignedbb) && (predicate == null || predicate.apply((T) entity))) { // CraftBukkit - fix decompile error // Spigot
                            list.add((T) entity); // Fix decompile error
        """);
        source.replace("Chunk/a(boolean)/plus", """
                } else if (this.t && this.world.getTime() >= this.lastSaved + MinecraftServer.getServer().autosavePeriod * 4) { // Spigot - Only save if we've passed 2 auto save intervals without modification
        """);
        source.replace("head Chunk/loadNearby(IChunkProvider, ChunkGenerator)", "after Chunk/loadNearby(IChunkProvider, ChunkGenerator)/chunk3", """
                world.timings.syncChunkLoadPostTimer.startTiming(); // Spigot
                Chunk chunk = MCUtil.getLoadedChunkWithoutMarkingActive(ichunkprovider,this.locX, this.locZ - 1); // Paper
                Chunk chunk1 = MCUtil.getLoadedChunkWithoutMarkingActive(ichunkprovider,this.locX + 1, this.locZ); // Paper
                Chunk chunk2 = MCUtil.getLoadedChunkWithoutMarkingActive(ichunkprovider,this.locX, this.locZ + 1); // Paper
                Chunk chunk3 = MCUtil.getLoadedChunkWithoutMarkingActive(ichunkprovider,this.locX - 1, this.locZ); // Paper
        """);
        source.replace("before Chunk/loadNearby(IChunkProvider, ChunkGenerator)/if [1/5]", "head Chunk/loadNearby(IChunkProvider, ChunkGenerator)/block [2/6]", """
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
                world.timings.syncChunkLoadPostTimer.stopTiming(); // Spigot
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
        source.replace("after Chunk/b(boolean)/assignment", "before Chunk/b(boolean)/call o", """
                if (!this.lit && this.done && this.world.spigotConfig.randomLightUpdates) { // Spigot - also use random light updates setting to determine if we should relight
        """);
        source.replace("head Chunk/isReady()", "tail Chunk/isReady()", """
                // Spigot Start
                /*
                 * As of 1.7, Mojang added a check to make sure that only chunks which have been lit are sent to the client.
                 * Unfortunately this interferes with our modified chunk ticking algorithm, which will only tick chunks distant from the player on a very infrequent basis.
                 * We cannot unfortunately do this lighting stage during chunk gen as it appears to put a lot more noticeable load on the server, than when it is done at play time.
                 * For now at least we will simply send all chunks, in accordance with pre 1.7 behaviour.
                 */
                return true;
                // Spigot End
        """);
        source.replace("before Chunk/getEntitySlices()", "head Chunk/getEntitySlices()", """
            public List<Entity>[] getEntitySlices() {
        """);
        source.replace("head Chunk/x()", "tail Chunk/x()", """
                return world.paperConfig.useInhabitedTime ? this.w : 0; // Paper
        """);
    }
}
