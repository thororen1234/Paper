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
        public abstract class TileEntity implements KeyedObject { // Paper

            public Timing tickTimer = MinecraftTimings.getTileEntityTimings(this); // Paper
            boolean isLoadingStructure = false; // Paper
        """);
        source.replace("after TileEntity/a", "after TileEntity/e", """
            private final TileEntityTypes<?> e; public TileEntityTypes getTileEntityType() { return e; } // Paper - OBFHELPER
        """);
        source.insert("after TileEntity/<init>(TileEntityTypes<?>)", """

            // Paper start
            private String tileEntityKeyString = null;
            private MinecraftKey tileEntityKey = null;

            @Override
            public MinecraftKey getMinecraftKey() {
                if (tileEntityKey == null) {
                    tileEntityKey = TileEntityTypes.a(this.getTileEntityType());
                    tileEntityKeyString = tileEntityKey != null ? tileEntityKey.toString() : null;
                }
                return tileEntityKey;
            }

            @Override
            public String getMinecraftKeyString() {
                getMinecraftKey(); // Try to load if it doesn't exists.
                return tileEntityKeyString;
            }

            private java.lang.ref.WeakReference<Chunk> currentChunk = null;
            public Chunk getCurrentChunk() {
                final Chunk chunk = currentChunk != null ? currentChunk.get() : null;
                return chunk != null && chunk.isLoaded() ? chunk : null;
            }
            public void setCurrentChunk(Chunk chunk) {
                this.currentChunk = chunk != null ? new java.lang.ref.WeakReference<>(chunk) : null;
            }
            static boolean IGNORE_TILE_UPDATES = false;
            // Paper end
        """);
        source.insert("before TileEntity/create(NBTTagCompound)", """
            // CraftBukkit start
        """);
        source.insert("after TileEntity/create(NBTTagCompound)/modifiers", """
                return create(nbttagcompound, null);
            }

            @Nullable
            public static TileEntity create(NBTTagCompound nbttagcompound, @Nullable World world) {
                // CraftBukkit end
        """);
        source.insert("before TileEntity/create(NBTTagCompound)/call load", """
                        tileentity.setWorld(world); // CraftBukkit
        """);
        source.insert("before TileEntity/update()/assignment", """
                    if (IGNORE_TILE_UPDATES) return; // Paper
        """);
        source.replace("after TileEntity/a(CrashReportSystemDetails)/not_equal_to", "after TileEntity/a(CrashReportSystemDetails)/call getBlock", """
                    // Paper start - Prevent TileEntity and Entity crashes
                    IBlockData block = this.getBlock();
                    if (block != null) {
                        CrashReportSystemDetails.a(crashreportsystemdetails, this.position, block);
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
