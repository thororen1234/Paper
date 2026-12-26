package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class IChunkLoader implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access util", """
        // Paper start
        import java.util.concurrent.CompletableFuture;
        import java.util.concurrent.CompletionException;
        // Paper end
        """);
        source.replace("before IChunkLoader", "head IChunkLoader", """
        public class IChunkLoader extends RegionFileCache implements AutoCloseable {
        """);
        source.replace("IChunkLoader/a", """
        //    private final IOWorker a; public IOWorker getIOWorker() { return a; } // Paper - OBFHELPER - nuke IOWorker
        """);
        source.replace("after IChunkLoader/annotation", "after IChunkLoader/c", """
            private volatile PersistentStructureLegacy c; // Paper - async chunk loading

            private final Object persistentDataLock = new Object(); // Paper
        """);
        source.insert("head IChunkLoader/<init>(File, DataFixer)", """
                super(file);
        """);
        source.replace("before IChunkLoader/<init>(File, DataFixer)/new IOWorker", "tail IChunkLoader/<init>(File, DataFixer)", """
        //        this.a = new IOWorker(new RegionFileCache(file), "chunk"); // Paper - nuke IOWorker
        """);
        source.replace("before IChunkLoader/getChunkData(DimensionManager, Supplier<WorldPersistentData>, NBTTagCompound)", "head IChunkLoader/getChunkData(DimensionManager, Supplier<WorldPersistentData>, NBTTagCompound)", """
            // CraftBukkit start
            private boolean check(ChunkProviderServer cps, int x, int z) throws IOException {
                ChunkCoordIntPair pos = new ChunkCoordIntPair(x, z);
                if (cps != null) {
                    //com.google.common.base.Preconditions.checkState(org.bukkit.Bukkit.isPrimaryThread(), "primary thread"); // Paper - this function is now MT-Safe
                    if (cps.getChunkAtIfCachedImmediately(x, z) != null) { // Paper - isLoaded is a ticket level check, not a chunk loaded check!
                        return true;
                    }
                }


                    // Paper start - prioritize
                    NBTTagCompound nbt = cps == null ? read(pos) :
                        com.destroystokyo.paper.io.PaperFileIOThread.Holder.INSTANCE.loadChunkData((WorldServer)cps.getWorld(), x, z,
                            com.destroystokyo.paper.io.PrioritizedTaskQueue.HIGHER_PRIORITY, false, true).chunkData;
                    // Paper end
                    if (nbt != null) {
                        NBTTagCompound level = nbt.getCompound("Level");
                        if (level.getBoolean("TerrainPopulated")) {
                            return true;
                        }

                    ChunkStatus status = ChunkStatus.a(level.getString("Status"));
                    if (status != null && status.b(ChunkStatus.FEATURES)) {
                        return true;
                    }
                }

                return false;
            }
            // CraftBukkit end

            public NBTTagCompound getChunkData(DimensionManager dimensionmanager, Supplier<WorldPersistentData> supplier, NBTTagCompound nbttagcompound, ChunkCoordIntPair pos, @Nullable GeneratorAccess generatoraccess) throws IOException {
        """);
        source.insert("after IChunkLoader/getChunkData(DimensionManager, Supplier<WorldPersistentData>, NBTTagCompound)/flag", """

                // CraftBukkit start
                if (i < 1466) {
                    NBTTagCompound level = nbttagcompound.getCompound("Level");
                    if (level.getBoolean("TerrainPopulated") && !level.getBoolean("LightPopulated")) {
                        ChunkProviderServer cps = (generatoraccess == null) ? null : ((WorldServer) generatoraccess).getChunkProvider();
                        if (check(cps, pos.x - 1, pos.z) && check(cps, pos.x - 1, pos.z - 1) && check(cps, pos.x, pos.z - 1)) {
                            level.setBoolean("LightPopulated", true);
                        }
                    }
                }
                // CraftBukkit end
        """);
        source.insert("before IChunkLoader/getChunkData(DimensionManager, Supplier<WorldPersistentData>, NBTTagCompound)/equal_to", """
                        synchronized (this.persistentDataLock) { // Paper - Async chunk loading
        """);
        source.replace("after IChunkLoader/getChunkData(DimensionManager, Supplier<WorldPersistentData>, NBTTagCompound)/equal_to", "after IChunkLoader/getChunkData(DimensionManager, Supplier<WorldPersistentData>, NBTTagCompound)/call get", """
                            this.c = PersistentStructureLegacy.a(dimensionmanager.getType(), (WorldPersistentData) supplier.get()); // CraftBukkit - getType
        """);
        source.insert("tail IChunkLoader/getChunkData(DimensionManager, Supplier<WorldPersistentData>, NBTTagCompound)/block [3/5]", """
                        } // Paper - Async chunk loading
        """);
        source.replace("before IChunkLoader/read(ChunkCoordIntPair)", "before IChunkLoader/a(ChunkCoordIntPair, NBTTagCompound)/if", """
        //    Paper start - nuke IOWorker
        //    @Nullable
        //    public NBTTagCompound read(ChunkCoordIntPair chunkcoordintpair) throws IOException {
        //        return this.a.a(chunkcoordintpair);
        //    }
        //
            public void a(ChunkCoordIntPair chunkcoordintpair, NBTTagCompound nbttagcompound) throws IOException { write(chunkcoordintpair, nbttagcompound); } // Paper OBFHELPER
            public void write(ChunkCoordIntPair chunkcoordintpair, NBTTagCompound nbttagcompound) throws IOException { // Paper - OBFHELPER - (Switched around for safety)
                // Paper start
                if (!chunkcoordintpair.equals(ChunkRegionLoader.getChunkCoordinate(nbttagcompound))) {
                    String world = (this instanceof PlayerChunkMap) ? ((PlayerChunkMap)this).world.getWorld().getName() : null;
                    throw new IllegalArgumentException("Chunk coordinate and serialized data do not have matching coordinates, trying to serialize coordinate " + chunkcoordintpair.toString()
                        + " but compound says coordinate is " + ChunkRegionLoader.getChunkCoordinate(nbttagcompound).toString() + (world == null ? " for an unknown world" : (" for world: " + world)));
                }
                // Paper end
                super.write(chunkcoordintpair, nbttagcompound);
        """);
        source.replace("IChunkLoader/a(ChunkCoordIntPair, NBTTagCompound)/call pair", """
                    synchronized (this.persistentDataLock) { // Paper - Async chunk loading
                    this.c.a(chunkcoordintpair.pair()); } // Paper - Async chunk loading}
        """);
        source.replace("after IChunkLoader/a(ChunkCoordIntPair, NBTTagCompound)", "tail IChunkLoader", """
        //
        //    public void i() {
        //        this.a.a().join();
        //    }
        //
        //    public void close() throws IOException {
        //        this.a.close();
        //    }
        //    Paper end
        """);
    }
}
