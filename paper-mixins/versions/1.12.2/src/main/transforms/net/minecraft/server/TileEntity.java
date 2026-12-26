package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TileEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before TileEntity", "head TileEntity", """
        import co.aikar.timings.MinecraftTimings; // Paper
        import co.aikar.timings.Timing; // Paper
        import org.bukkit.inventory.InventoryHolder; // CraftBukkit
        """);
        source.insert("before TileEntity/a", """
        public abstract class TileEntity implements KeyedObject {

            public Timing tickTimer = MinecraftTimings.getTileEntityTimings(this); // Paper
            boolean isLoadingStructure = false; // Paper
        """);
        source.replace("before TileEntity/a(Class<? extends TileEntity>)", "head TileEntity/a(Class<? extends TileEntity>)/block", """
            // Paper start
            private java.lang.ref.WeakReference<Chunk> currentChunk = null;
            public Chunk getCurrentChunk() {
                final Chunk chunk = currentChunk != null ? currentChunk.get() : world.getChunkIfLoaded(position.getX() >> 4, position.getZ() >> 4);
                return chunk != null && chunk.isLoaded() ? chunk : null;
            }
            public void setCurrentChunk(Chunk chunk) {
                this.currentChunk = chunk != null ? new java.lang.ref.WeakReference<>(chunk) : null;
            }
            private String tileEntityKeyString = null;
            private MinecraftKey tileEntityKey = getMinecraftKey();

            @Override
            public MinecraftKey getMinecraftKey() {
                if (tileEntityKey == null) {
                    tileEntityKey = getKey(this.getClass());
                    tileEntityKeyString = tileEntityKey != null ? tileEntityKey.toString() : null;
                }
                return tileEntityKey;
            }

            @Override
            public String getMinecraftKeyString() {
                getMinecraftKey(); // Try to load if it doesn't exists.
                return tileEntityKeyString;
            }
            @Nullable public static MinecraftKey getKey(Class<? extends TileEntity> oclass) { return a(oclass); } // Paper - OBFHELPER
            @Nullable public static MinecraftKey a(Class<? extends TileEntity> oclass) {
        """);
        source.insert("before TileEntity/getWorld()", """
            static boolean IGNORE_TILE_UPDATES = false; // Paper
        """);
        source.insert("before TileEntity/update()/iblockdata", """
                    if (IGNORE_TILE_UPDATES) return; // Paper
        """);
        source.replace("TileEntity/a(CrashReportSystemDetails)/call v", """
                    // Paper start - Prevent TileEntity and Entity crashes
                    Block block = this.getBlock();
                    if (block != null) {
                        CrashReportSystemDetails.a(crashreportsystemdetails, this.position, this.getBlock(), this.v());
                    }
                    // Paper end
        """);
        source.insert("tail TileEntity", """

            // CraftBukkit start - add method
            // Paper start
            public InventoryHolder getOwner() {
                return getOwner(true);
            }
            public InventoryHolder getOwner(boolean useSnapshot) {
                // Paper end
                if (world == null) return null;
                // Spigot start
                org.bukkit.block.Block block = world.getWorld().getBlockAt(position.getX(), position.getY(), position.getZ());
                if (block == null) {
                    org.bukkit.Bukkit.getLogger().log(java.util.logging.Level.WARNING, "No block for owner at %s %d %d %d", new Object[]{world.getWorld(), position.getX(), position.getY(), position.getZ()});
                    return null;
                }
                // Spigot end
                org.bukkit.block.BlockState state = block.getState(useSnapshot); // Paper
                if (state instanceof InventoryHolder) return (InventoryHolder) state;
                return null;
            }
            // CraftBukkit end
        """);
    }
}
