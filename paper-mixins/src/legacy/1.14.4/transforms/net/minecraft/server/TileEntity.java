package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TileEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access util", """
        // CraftBukkit start
        import org.bukkit.craftbukkit.persistence.CraftPersistentDataContainer;
        import org.bukkit.craftbukkit.persistence.CraftPersistentDataTypeRegistry;
        import org.bukkit.inventory.InventoryHolder;
        // CraftBukkit end
        import co.aikar.timings.MinecraftTimings; // Paper
        import co.aikar.timings.Timing; // Paper
        """);
        source.replace("before TileEntity", "head TileEntity", """
        public abstract class TileEntity implements KeyedObject { // Paper
        """);
        source.insert("before TileEntity/LOGGER", """
            public Timing tickTimer = MinecraftTimings.getTileEntityTimings(this); // Paper
            // CraftBukkit start - data containers
            private static final CraftPersistentDataTypeRegistry DATA_TYPE_REGISTRY = new CraftPersistentDataTypeRegistry();
            public CraftPersistentDataContainer persistentDataContainer;
            // CraftBukkit end
        """);
        //? if >= 1.15.2 {
        source.replace("after TileEntity/LOGGER", "before TileEntity/world", """
            boolean isLoadingStructure = false; // Paper
            private final TileEntityTypes<?> tileType; public TileEntityTypes getTileEntityType() { return tileType; } // Paper - OBFHELPER
        """);
        //?} else {
        /*source.replace("TileEntity/b", """
            boolean isLoadingStructure = false; // Paper
            private final TileEntityTypes<?> b; public TileEntityTypes getTileEntityType() { return b; } // Paper - OBFHELPER
        """);
        *///?}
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
        source.insert("tail TileEntity/load(NBTTagCompound)", """
                // CraftBukkit start - read container
                this.persistentDataContainer = new CraftPersistentDataContainer(DATA_TYPE_REGISTRY);

                NBTTagCompound persistentDataTag = nbttagcompound.getCompound("PublicBukkitValues");
                if (persistentDataTag != null) {
                    this.persistentDataContainer.putAll(persistentDataTag);
                }
                // CraftBukkit end
        """);
        source.insert("before TileEntity/d(NBTTagCompound)/return", """
                    // CraftBukkit start - store container
                    if (this.persistentDataContainer != null && !this.persistentDataContainer.isEmpty()) {
                        nbttagcompound.set("PublicBukkitValues", this.persistentDataContainer.toTagCompound());
                    }
                    // CraftBukkit end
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
