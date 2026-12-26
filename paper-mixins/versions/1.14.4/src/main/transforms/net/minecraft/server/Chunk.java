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
        source.insert("before Chunk/<init>(World, ChunkCoordIntPair, BiomeBase[], ChunkConverter, TickList<Block>, TickList<FluidType>, long, ChunkSection[], Consumer<Chunk>)", """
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

        """);
        source.replace("after Chunk/<init>(World, ChunkCoordIntPair, BiomeBase[], ChunkConverter, TickList<Block>, TickList<FluidType>, long, ChunkSection[], Consumer<Chunk>)/call newEnumMap", "before Chunk/<init>(World, ChunkCoordIntPair, BiomeBase[], ChunkConverter, TickList<Block>, TickList<FluidType>, long, ChunkSection[], Consumer<Chunk>)/access l", """
                this.tileEntities = new TileEntityHashMap(); // Paper
        """);
        source.replace("Chunk/<init>(World, ChunkCoordIntPair, BiomeBase[], ChunkConverter, TickList<Block>, TickList<FluidType>, long, ChunkSection[], Consumer<Chunk>)/type_cast", """
                this.entitySlices = (List[]) (new List[16]); // Spigot
        """);
        source.replace("after Chunk/<init>(World, ChunkCoordIntPair, BiomeBase[], ChunkConverter, TickList<Block>, TickList<FluidType>, long, ChunkSection[], Consumer<Chunk>)/l", "after Chunk/<init>(World, ChunkCoordIntPair, BiomeBase[], ChunkConverter, TickList<Block>, TickList<FluidType>, long, ChunkSection[], Consumer<Chunk>)/new EntitySlice<>", """
                    this.entitySlices[l] = new org.bukkit.craftbukkit.util.UnsafeList(); // Spigot
        """);
        source.insert("tail Chunk/<init>(World, ChunkCoordIntPair, BiomeBase[], ChunkConverter, TickList<Block>, TickList<FluidType>, long, ChunkSection[], Consumer<Chunk>)", """
                // CraftBukkit start
                this.bukkitChunk = new org.bukkit.craftbukkit.CraftChunk(this);
        """);
        source.insert("after Chunk/<init>(World, ChunkCoordIntPair, BiomeBase[], ChunkConverter, TickList<Block>, TickList<FluidType>, long, ChunkSection[], Consumer<Chunk>)", """

            public org.bukkit.Chunk bukkitChunk;
            public org.bukkit.Chunk getBukkitChunk() {
                return bukkitChunk;
            }

            public boolean mustNotSave;
            public boolean needsDecoration;
            // CraftBukkit end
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
        source.replace("Chunk/setType(BlockPosition, IBlockData, boolean)/left_shift", """
                    chunksection = new ChunkSection(j >> 4 << 4, this, this.world, true); // Paper - Anti-Xray
        """);
        source.replace("before Chunk/setType(BlockPosition, IBlockData, boolean)/if [10/12]", "before Chunk/setType(BlockPosition, IBlockData, boolean)/call onPlace", """
                        // CraftBukkit - Don't place while processing the BlockPlaceEvent, unless it's a BlockContainer. Prevents blocks such as TNT from activating when cancelled.
                        if (!this.world.isClientSide && doPlace && (!this.world.captureBlockStates || block instanceof BlockTileEntity)) {
        """);
        source.insert("before Chunk/a(BlockPosition, int)", """
            public final int getLightSubtracted(BlockPosition blockposition, int i) { return this.a(blockposition, i); } // Paper - OBFHELPER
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
        source.insert("tail Chunk/a(Entity)", """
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
        source.replace("after Chunk/a(Entity, int)/if [2/2]", "tail Chunk/a(Entity, int)", """
                // Paper start
                if (entity.currentChunk != null && entity.currentChunk.get() == this) entity.setCurrentChunk(null);
                if (entitySlices[i] == entity.entitySlice) {
                    entity.entitySlice = null;
                }
                if (!this.entitySlices[i].remove(entity)) {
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
                org.bukkit.Server server = this.world.getServer();
                if (server != null) {
                    /*
                     * If it's a new world, the first few chunks are generated inside
                     * the World constructor. We can't reliably alter that, so we have
                     * no way of creating a CraftWorld/CraftServer at that point.
                     */
                    server.getPluginManager().callEvent(new org.bukkit.event.world.ChunkLoadEvent(this.bukkitChunk, this.needsDecoration));

                    if (this.needsDecoration) {
                        try (co.aikar.timings.Timing ignored = this.world.timings.syncChunkLoadPopulateTimer.startTiming()) { // Paper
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
            }
            // CraftBukkit end

        """);
        source.insert("after Chunk/a(Entity, AxisAlignedBB, List<Entity>, Predicate<? super Entity>)/entity1", """
                            if (entity1.shouldBeRemoved) continue; // Paper
        """);
        source.replace("after Chunk/a(EntityTypes<?>, AxisAlignedBB, List<Entity>, Predicate<? super Entity>)/k", "after Chunk/a(EntityTypes<?>, AxisAlignedBB, List<Entity>, Predicate<? super Entity>)/call a", """
                    Iterator iterator = this.entitySlices[k].iterator(); // Spigot
        """);
        source.insert("before Chunk/a(EntityTypes<?>, AxisAlignedBB, List<Entity>, Predicate<? super Entity>)/while_loop", """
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
        source.insert("after Chunk/a(EntityTypes<?>, AxisAlignedBB, List<Entity>, Predicate<? super Entity>)/entity", """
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
        source.replace("head Chunk/q()/block", "tail Chunk/q()", """
                return world.paperConfig.fixedInhabitedTime < 0 ? this.t : world.paperConfig.fixedInhabitedTime; // Paper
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
