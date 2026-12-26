package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TileEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access BlockPosition", """
        import net.minecraft.ResourceKeyInvalidException;
        """);
        source.insert("after access state", """
        import net.minecraft.world.level.chunk.Chunk;
        """);
        source.replace("before TileEntity", "head TileEntity", """
        // CraftBukkit start
        import org.bukkit.craftbukkit.persistence.CraftPersistentDataContainer;
        import org.bukkit.craftbukkit.persistence.CraftPersistentDataTypeRegistry;
        import org.bukkit.inventory.InventoryHolder;
        // CraftBukkit end
        """);
        source.insert("before TileEntity/LOGGER", """
        import org.spigotmc.CustomTimingsHandler; // Spigot
        import co.aikar.timings.MinecraftTimings; // Paper
        import co.aikar.timings.Timing; // Paper

        public abstract class TileEntity implements net.minecraft.server.KeyedObject { // Paper

            public Timing tickTimer = MinecraftTimings.getTileEntityTimings(this); // Paper
            // CraftBukkit start - data containers
            private static final CraftPersistentDataTypeRegistry DATA_TYPE_REGISTRY = new CraftPersistentDataTypeRegistry();
            public CraftPersistentDataContainer persistentDataContainer;
            // CraftBukkit end
        """);
        source.replace("after TileEntity/LOGGER", "before TileEntity/world", """
            public boolean isLoadingStructure = false; // Paper
            private final TileEntityTypes<?> tileType; public TileEntityTypes getTileEntityType() { return tileType; } // Paper - OBFHELPER
        """);
        source.insert("tail TileEntity/<init>(TileEntityTypes<?>)", """
                persistentDataContainer = new CraftPersistentDataContainer(DATA_TYPE_REGISTRY); // Paper - always init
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
                return chunk != null && chunk.loaded ? chunk : null;
            }
            public void setCurrentChunk(Chunk chunk) {
                this.currentChunk = chunk != null ? new java.lang.ref.WeakReference<>(chunk) : null;
            }
            static boolean IGNORE_TILE_UPDATES = false;
            // Paper end
        """);
        source.insert("tail TileEntity/load(IBlockData, NBTTagCompound)", """
                // CraftBukkit start - read container
                this.persistentDataContainer.clear(); // Paper - clear instead of reinit

                net.minecraft.nbt.NBTBase persistentDataTag = nbttagcompound.get("PublicBukkitValues");
                if (persistentDataTag instanceof NBTTagCompound) {
                    this.persistentDataContainer.putAll((NBTTagCompound) persistentDataTag);
                }
                // CraftBukkit end
        """);
        source.insert("before TileEntity/b(NBTTagCompound)/return", """
                    // CraftBukkit start - store container
                    if (this.persistentDataContainer != null && !this.persistentDataContainer.isEmpty()) {
                        nbttagcompound.set("PublicBukkitValues", this.persistentDataContainer.toTagCompound());
                    }
                    // CraftBukkit end
        """);
        source.replace("before TileEntity/create(IBlockData, NBTTagCompound)/call map", "after TileEntity/create(IBlockData, NBTTagCompound)/tileentitytypes", """
                // Paper
                MinecraftKey minecraftKey = null;
                try {
                    minecraftKey = new MinecraftKey(s);
                } catch (ResourceKeyInvalidException ex) {}
                // Paper end
                return (TileEntity) IRegistry.BLOCK_ENTITY_TYPE.getOptional(minecraftKey).map((tileentitytypes) -> {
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
