package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TileEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before TileEntity", """
        import co.aikar.timings.SpigotTimings; // Spigot
        import co.aikar.timings.Timing; // Spigot
        import org.bukkit.inventory.InventoryHolder; // CraftBukkit
        import org.github.paperspigot.exception.ServerInternalException;

        """);
        source.insert("before TileEntity/a", """
            public Timing tickTimer = SpigotTimings.getTileEntityTimings(this); // Spigot
        """);
        source.insert("after TileEntity/c(NBTTagCompound)/call printStackTrace", """
                    ServerInternalException.reportInternalException(exception); // Paper
        """);
        source.replace("TileEntity/a(CrashReportSystemDetails)/call w", """
                    // PaperSpigot start - Prevent tile entity and entity crashes
                    Block block = this.w();
                    if (block != null) {
                        CrashReportSystemDetails.a(crashreportsystemdetails, this.position, this.w(), this.u());
                    }
                    // PaperSpigot end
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
