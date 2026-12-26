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
        source.replace("after IChunkLoader/annotation", "after IChunkLoader/a", """
            private volatile PersistentStructureLegacy a; // Paper - async chunk loading

            private final Object persistentDataLock = new Object(); // Paper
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

                if (this.chunkExists(pos)) {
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
                            this.a = PersistentStructureLegacy.a(dimensionmanager.getType(), (WorldPersistentData) supplier.get()); // CraftBukkit - getType
        """);
        source.insert("tail IChunkLoader/getChunkData(DimensionManager, Supplier<WorldPersistentData>, NBTTagCompound)/block [3/5]", """
                        } // Paper - Async chunk loading
        """);
        source.insert("before IChunkLoader/write(ChunkCoordIntPair, NBTTagCompound)/call a", """
                    synchronized (this.persistentDataLock) { // Paper - Async chunk loading
        """);
        source.insert("after IChunkLoader/write(ChunkCoordIntPair, NBTTagCompound)/call a", """
                    } // Paper - Async chunk loading
        """);
    }
}
