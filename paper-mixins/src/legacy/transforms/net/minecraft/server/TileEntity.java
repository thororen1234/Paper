package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TileEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before TileEntity", """
        import co.aikar.timings.MinecraftTimings; // Paper
        import co.aikar.timings.Timing; // Paper
        import org.bukkit.inventory.InventoryHolder; // CraftBukkit

        """);
        source.insert("before TileEntity/a",
        //? if >= 1.10.2 {
            """
            public Timing tickTimer = MinecraftTimings.getTileEntityTimings(this); // Paper
            boolean isLoadingStructure = false; // Paper
        """);
        //?} else {
        /*    """
            public Timing tickTimer = MinecraftTimings.getTileEntityTimings(this); // Paper
        """);
        *///?}
        source.insert("before TileEntity/getWorld()", """
            static boolean IGNORE_TILE_UPDATES = false; // Paper
        """);
        source.insert("before TileEntity/update()/iblockdata", """
                    if (IGNORE_TILE_UPDATES) return; // Paper
        """);
        source.replace("TileEntity/a(CrashReportSystemDetails)/call u", """
                    // Paper start - Prevent TileEntity and Entity crashes
                    Block block = this.getBlock();
                    if (block != null) {
                        CrashReportSystemDetails.a(crashreportsystemdetails, this.position, block, this.u());
                    }
                    // Paper end
        """);
        source.insert("tail TileEntity", """

            // CraftBukkit start - add method
            public InventoryHolder getOwner() {
                if (world == null) return null;
                // Spigot start
                org.bukkit.block.Block block = world.getWorld().getBlockAt(position.getX(), position.getY(), position.getZ());
                if (block == null) {
                    org.bukkit.Bukkit.getLogger().log(java.util.logging.Level.WARNING, "No block for owner at %s %d %d %d", new Object[]{world.getWorld(), position.getX(), position.getY(), position.getZ()});
                    return null;
                }
                // Spigot end
                org.bukkit.block.BlockState state = block.getState();
                if (state instanceof InventoryHolder) return (InventoryHolder) state;
                return null;
            }
            // CraftBukkit end
        """);
    }
}
