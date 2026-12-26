package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Chunk implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access LogManager", """
        import java.util.concurrent.atomic.AtomicInteger; // PaperSpigot

        """);
        source.insert("after access Logger", """

        import com.google.common.collect.Lists; // CraftBukkit
        import org.bukkit.Bukkit; // CraftBukkit
        import org.bukkit.craftbukkit.util.CraftMagicNumbers;
        import org.github.paperspigot.event.ServerExceptionEvent;
        import org.github.paperspigot.exception.ServerInternalException;
        """);
        source.replace("after Chunk/tileEntities", "before Chunk/done", """
            public final List<Entity>[] entitySlices; // Spigot
            // PaperSpigot start - track the number of minecarts and items
            // Keep this synced with entitySlices.add() and entitySlices.remove()
            private final int[] itemCounts = new int[16];
            private final int[] inventoryEntityCounts = new int[16];
            // PaperSpigot end
        """);
        source.insert("after Chunk/w", """
            protected gnu.trove.map.hash.TObjectIntHashMap<Class> entityCount = new gnu.trove.map.hash.TObjectIntHashMap<Class>(); // Spigot
            // PaperSpigot start - Asynchronous light updates
            public AtomicInteger pendingLightUpdates = new AtomicInteger();
            public long lightUpdateTime;
            // PaperSpigot end

            // PaperSpigot start - ChunkMap caching
            private PacketPlayOutMapChunk.ChunkMap chunkMap;
            private int emptySectionBits;

            public PacketPlayOutMapChunk.ChunkMap getChunkMap(boolean groundUpContinuous, int primaryBitMask) {
                if (!world.paperSpigotConfig.cacheChunkMaps || !groundUpContinuous || (primaryBitMask != 0 && primaryBitMask != '\\uffff')) {
                    return PacketPlayOutMapChunk.a(this, groundUpContinuous, !world.worldProvider.o(), primaryBitMask);
                }

                if (primaryBitMask == 0) {
                    PacketPlayOutMapChunk.ChunkMap chunkMap = new PacketPlayOutMapChunk.ChunkMap();
                    chunkMap.a = new byte[0];
                    return chunkMap;
                }

                boolean isDirty = false;
                for (int i = 0; i < sections.length; ++i) {
                    ChunkSection section = sections[i];
                    if (section == null) {
                        if ((emptySectionBits & (1 << i)) == 0) {
                            isDirty = true;
                            emptySectionBits |= (1 << i);
                        }
                    } else {
                        if ((emptySectionBits & (1 << i)) == 1) {
                            isDirty = true;
                            emptySectionBits &= ~(1 << i);
                            section.isDirty = false;
                        } else if (section.isDirty) {
                            isDirty = true;
                            section.isDirty = false;
                        }
                    }
                }

                if (isDirty || chunkMap == null) {
                    chunkMap = PacketPlayOutMapChunk.a(this, true, !world.worldProvider.o(), '\\uffff');
                }

                return chunkMap;
            }
            // PaperSpigot end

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
        source.replace("after Chunk/<init>(World, int, int)/k", "after Chunk/<init>(World, int, int)/array_access", """
                    this.entitySlices[k] = new org.bukkit.craftbukkit.util.UnsafeList(); // Spigot
        """);
        source.insert("tail Chunk/<init>(World, int, int)", """

                // CraftBukkit start
                if (!(this instanceof EmptyChunk)) {
                    this.bukkitChunk = new org.bukkit.craftbukkit.CraftChunk(this);
                }
        """);
        source.insert("after Chunk/<init>(World, int, int)", """

            public org.bukkit.Chunk bukkitChunk;
            public boolean mustSave;
            // CraftBukkit end
        """);
        source.replace("after Chunk/a(int, int, int, int)/i1", "after Chunk/a(int, int, int, int)/call c", """
                        this.world.updateLight(EnumSkyBlock.SKY, new BlockPosition(i, i1, j)); // PaperSpigot - Asynchronous lighting updates
        """);
        source.insert("before Chunk/getBlockData(BlockPosition)", """
            // PaperSpigot start - Optimize getBlockData
        """);
        source.insert("head Chunk/getBlockData(BlockPosition)", """
                if (blockposition.getY() >= 0 && blockposition.getY() >> 4 < this.sections.length) {
                    ChunkSection chunksection = this.sections[blockposition.getY() >> 4];
                    if (chunksection != null) {
                        return chunksection.getType(blockposition.getX() & 15, blockposition.getY() & 15, blockposition.getZ() & 15);
                    }
                }
                return Blocks.AIR.getBlockData();
            }
            public IBlockData getBlockDataSlow(final BlockPosition blockposition) {
                // PaperSpigot end
        """);
        source.replace("before Chunk/a(BlockPosition, IBlockData)/if [16/19]", "before Chunk/a(BlockPosition, IBlockData)/call onPlace", """
                        // CraftBukkit - Don't place while processing the BlockPlaceEvent, unless it's a BlockContainer. Prevents blocks such as TNT from activating when cancelled.
                        if (!this.world.isClientSide && block1 != block  && (!this.world.captureBlockStates || block instanceof BlockContainer)) {
        """);
        source.replace("Chunk/a(Entity)/plus", """
                    // CraftBukkit start
                    Bukkit.getLogger().warning("Wrong location for " + entity + " in world '" + world.getWorld().getName() + "'!");
                    // Chunk.c.warn("Wrong location! (" + i + ", " + j + ") should be (" + this.locX + ", " + this.locZ + "), " + entity, new Object[] { entity});
                    Bukkit.getLogger().warning("Entity is at " + entity.locX + "," + entity.locZ + " (chunk " + i + "," + j + ") but was stored in chunk " + this.locX + "," + this.locZ);
                    // CraftBukkit end
        """);
        source.insert("tail Chunk/a(Entity)", """
                // PaperSpigot start - update counts
                if (entity instanceof EntityItem) {
                    itemCounts[k]++;
                } else if (entity instanceof IInventory) {
                    inventoryEntityCounts[k]++;
                }
                // PaperSpigot end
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
        source.insert("tail Chunk/a(Entity, int)", """
                // PaperSpigot start - update counts
                if (entity instanceof EntityItem) {
                    itemCounts[i]--;
                } else if (entity instanceof IInventory) {
                    inventoryEntityCounts[i]--;
                }
                // PaperSpigot end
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
        source.replace("head Chunk/a(BlockPosition, Chunk.EnumTileEntityState)", "after Chunk/a(BlockPosition, Chunk.EnumTileEntityState)/call get", """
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
                    // PaperSpigot start - Remove invalid mob spawner tile entities
                } else if (this.world.paperSpigotConfig.removeInvalidMobSpawnerTEs && tileentity instanceof TileEntityMobSpawner &&
                        org.bukkit.craftbukkit.util.CraftMagicNumbers.getMaterial(getType(blockposition)) != org.bukkit.Material.MOB_SPAWNER) {
                    this.tileEntities.remove(blockposition);
                    // PaperSpigot end
                } else {
                    // Paper start
                    ServerInternalException e = new ServerInternalException(
                            "Attempted to place a tile entity (" + tileentity + ") at " + tileentity.position.getX() + ","
                            + tileentity.position.getY() + "," + tileentity.position.getZ()
                            + " (" + CraftMagicNumbers.getMaterial(getType(blockposition)) + ") where there was no entity tile!\\n" +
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
        source.replace("after Chunk/a(Entity, AxisAlignedBB, List<Entity>, Predicate<? super Entity>)/iterator", "before Chunk/a(Entity, AxisAlignedBB, List<Entity>, Predicate<? super Entity>)/while_loop", """
                        // PaperSpigot start - Don't search for inventories if we have none, and that is all we want
                        /*
                         * We check if they want inventories by seeing if it is the static `IEntitySelector.c`
                         *
                         * Make sure the inventory selector stays in sync.
                         * It should be the one that checks `var1 instanceof IInventory && var1.isAlive()`
                         */
                        if (predicate == IEntitySelector.c && inventoryEntityCounts[k] <= 0) continue;
                        // PaperSpigot end
        """);
        source.insert("before Chunk/a(Class<? extends T>, AxisAlignedBB, List<T>, Predicate<? super T>)/k", """
                // PaperSpigot start
                int[] counts;
                if (ItemStack.class.isAssignableFrom(oclass)) {
                    counts = itemCounts;
                } else if (IInventory.class.isAssignableFrom(oclass)) {
                    counts = inventoryEntityCounts;
                } else {
                    counts = null;
                }
                // PaperSpigot end
        """);
        source.replace("after Chunk/a(Class<? extends T>, AxisAlignedBB, List<T>, Predicate<? super T>)/k", "after Chunk/a(Class<? extends T>, AxisAlignedBB, List<T>, Predicate<? super T>)/call c", """
                    if (counts != null && counts[k] <= 0) continue; // PaperSpigot - Don't check a chunk if it doesn't have the type we are looking for
                    Iterator iterator = this.entitySlices[k].iterator(); // Spigot
        """);
        source.replace("before Chunk/a(Class<? extends T>, AxisAlignedBB, List<T>, Predicate<? super T>)/if", "after Chunk/a(Class<? extends T>, AxisAlignedBB, List<T>, Predicate<? super T>)/call add", """
                        if (oclass.isInstance(entity) && entity.getBoundingBox().b(axisalignedbb) && (predicate == null || predicate.apply((T) entity))) { // CraftBukkit - fix decompile error // Spigot
                            list.add((T) entity); // Fix decompile error
        """);
        source.replace("Chunk/a(boolean)/plus", """
                } else if (this.r && this.world.getTime() >= this.lastSaved + MinecraftServer.getServer().autosavePeriod * 4) { // Spigot - Only save if we've passed 2 auto save intervals without modification
        """);
        source.insert("head Chunk/loadNearby(IChunkProvider, IChunkProvider, int, int)", """
                world.timings.syncChunkLoadPostTimer.startTiming(); // Spigot
        """);
        source.insert("tail Chunk/loadNearby(IChunkProvider, IChunkProvider, int, int)", """
                world.timings.syncChunkLoadPostTimer.stopTiming(); // Spigot
        """);
        source.replace("after Chunk/b(boolean)/call o", "after Chunk/b(boolean)/call h", """
                    this.recheckGaps(this.world.isClientSide); // PaperSpigot - Asynchronous lighting updates
        """);
        source.replace("after Chunk/b(boolean)/assignment", "before Chunk/b(boolean)/call n", """
                if (!this.lit && this.done && this.world.spigotConfig.randomLightUpdates) { // Spigot - also use random light updates setting to determine if we should relight
        """);
        source.insert("before Chunk/isReady()", """
            /**
             * PaperSpigot - Recheck gaps asynchronously.
             */
            public void recheckGaps(final boolean isClientSide) {
                if (!world.paperSpigotConfig.useAsyncLighting) {
                    this.h(isClientSide);
                    return;
                }

                world.lightingExecutor.submit(new Runnable() {
                    @Override
                    public void run() {
                        Chunk.this.h(isClientSide);
                    }
                });
            }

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
    }
}
